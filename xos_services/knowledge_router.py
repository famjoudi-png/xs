"""
Knowledge Engine Router — manages SOPs, Prompts, Case Studies, Lessons Learned
"""
from __future__ import annotations

from fastapi import APIRouter, HTTPException, Request
from pydantic import BaseModel, ConfigDict, Field
from typing import Optional, List, Dict, Any, Literal
import datetime as _dt

from xos_services.store import new_id

router = APIRouter(prefix="/api/v1/knowledge", tags=["Knowledge"])

class KnowledgeCategory(str):
    SOP = "sop"
    PROMPT = "prompt"
    CASE_STUDY = "case_study"
    LESSON = "lesson"
    SPEC = "spec"

class KnowledgeItemCreate(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    title: str = Field(min_length=3, max_length=300)
    content: str = Field(min_length=20, max_length=500_000)
    category: Literal["sop", "prompt", "case_study", "lesson", "spec"] = "sop"
    source_ref: Optional[str] = Field(default=None, max_length=120)
    tags: List[str] = Field(default_factory=list, max_length=20)
    related_project_id: Optional[str] = Field(default=None, max_length=64)
    version: str = "v1.0"

class KnowledgeItemResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    id: str
    title: str
    content: str
    category: str
    source_ref: Optional[str]
    tags: List[str]
    related_project_id: Optional[str]
    version: str
    reusability_score: float = Field(ge=0, le=1, default=0.5)
    ai_generated: bool = False
    approval_status: Literal["Pending", "Approved", "Rejected"] = "Pending"
    qa_score: Optional[float] = Field(default=None, ge=0, le=100)
    created_at: str
    updated_at: str

class KnowledgeStatsResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    total_items: int
    by_category: Dict[str, int]
    avg_reusability_score: float
    top_tags: List[str]

def _normalize_record(record: dict) -> dict:
    """Coerce any stored knowledge record into the SOP item shape.

    The Knowledge Store is shared between two schemas: SOP items carry
    category/tags/reusability fields, while records created through
    ``/api/v1/knowledge/capture`` carry a capture schema (source_type,
    chunk_count, metadata, rag_step). Serializing a capture record with
    ``KnowledgeItemResponse`` raises a ValidationError (extra="forbid"),
    which used to turn every list/get call into a 500. Normalizing here
    keeps both endpoints working regardless of which schema produced the
    record.
    """
    metadata = record.get("metadata") or {}
    governance = metadata.get("governance") or {}
    contextual = metadata.get("contextual") or {}

    def _as_bool(value, default=False):
        if isinstance(value, bool):
            return value
        if isinstance(value, str):
            return value.strip().lower() in {"true", "1", "yes"}
        return default

    try:
        score = float(record.get("reusability_score", 0.5))
    except (TypeError, ValueError):
        score = 0.5
    score = max(0.0, min(1.0, score))

    approval = record.get("approval_status") or governance.get("approval_status") or "Pending"
    if approval not in {"Pending", "Approved", "Rejected"}:
        approval = "Pending"

    tags = record.get("tags")
    if not isinstance(tags, list):
        tags = []
    funnel = contextual.get("funnel_layer") if isinstance(contextual, dict) else None
    if funnel and funnel not in tags:
        tags = [*tags, str(funnel)]

    created = record.get("created_at") or _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds")
    updated = record.get("updated_at") or created

    return {
        "id": record.get("id", ""),
        "title": record.get("title", ""),
        "content": record.get("content", ""),
        "category": record.get("category") or "spec",
        "source_ref": record.get("source_ref"),
        "tags": tags,
        "related_project_id": record.get("related_project_id"),
        "version": record.get("version") or "v1.0",
        "reusability_score": score,
        "ai_generated": _as_bool(record.get("ai_generated"), _as_bool(governance.get("ai_generated_flag"), False)),
        "approval_status": approval,
        "qa_score": record.get("qa_score"),
        "created_at": created,
        "updated_at": updated,
    }


@router.post("", include_in_schema=False)
@router.post("/", response_model=KnowledgeItemResponse, status_code=201)
def create_knowledge_item(body: KnowledgeItemCreate, request: Request):
    """Create a new knowledge item (SOP, Prompt, Case Study, Lesson, Spec)"""
    item_id = new_id()
    now = _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds")
    
    record = {
        "id": item_id,
        "title": body.title,
        "content": body.content,
        "category": body.category,
        "source_ref": body.source_ref,
        "tags": body.tags,
        "related_project_id": body.related_project_id,
        "version": body.version,
        "reusability_score": 0.5,
        "ai_generated": False,
        "approval_status": "Approved",
        "qa_score": None,
        "created_at": now,
        "updated_at": now
    }
    
    request.app.state.store.add_knowledge_record(record)
    
    return KnowledgeItemResponse(**record)

@router.get("", include_in_schema=False)
@router.get("/", response_model=List[KnowledgeItemResponse])
def list_knowledge_items(
    request: Request,
    category: Optional[str] = None,
    query: Optional[str] = None,
    limit: int = 50,
):
    """List knowledge items with optional category / free-text filters."""
    limit = max(1, min(limit, 200))
    # A query may target a record outside the newest-N window, so scan wider.
    scan = 1000 if query else limit
    records = request.app.state.store.list_knowledge_records(limit=scan)

    items = [_normalize_record(r) for r in records]

    if category:
        items = [i for i in items if i["category"] == category]

    if query:
        needle = query.strip().lower()
        exact = [i for i in items if (i.get("source_ref") or "").lower() == needle]
        rest = [
            i for i in items
            if i not in exact
            and (
                needle in (i.get("source_ref") or "").lower()
                or needle in i["title"].lower()
                or needle in i["content"].lower()
            )
        ]
        items = exact + rest

    return [KnowledgeItemResponse(**i) for i in items[:limit]]

@router.get("/{item_id}", response_model=KnowledgeItemResponse)
def get_knowledge_item(item_id: str, request: Request):
    """Get a single knowledge item by ID"""
    record = request.app.state.store.get_knowledge_record(item_id)
    if record is None:
        raise HTTPException(status_code=404, detail="سند یافت نشد.")
    return KnowledgeItemResponse(**_normalize_record(record))

class KnowledgeItemUpdate(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    title: Optional[str] = Field(default=None, min_length=3, max_length=300)
    content: Optional[str] = Field(default=None, min_length=20, max_length=500_000)
    tags: Optional[List[str]] = Field(default=None, max_length=20)
    reusability_score: Optional[float] = Field(default=None, ge=0, le=1)
    approval_status: Optional[Literal["Pending", "Approved", "Rejected"]] = None
    qa_score: Optional[float] = Field(default=None, ge=0, le=100)
    version: Optional[str] = Field(default=None)

@router.put("/{item_id}", response_model=KnowledgeItemResponse)
def update_knowledge_item(item_id: str, body: KnowledgeItemUpdate, request: Request):
    """Update a knowledge item"""
    record = request.app.state.store.get_knowledge_record(item_id)
    if record is None:
        raise HTTPException(status_code=404, detail="سند یافت نشد.")
    
    update_data = body.model_dump(exclude_unset=True)
    now = _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds")
    
    record.update(update_data)
    record["updated_at"] = now
    
    return KnowledgeItemResponse(**record)

@router.get("/stats/summary", response_model=KnowledgeStatsResponse)
def get_knowledge_stats(request: Request):
    """Get knowledge repository statistics"""
    records = request.app.state.store.list_knowledge_records(limit=1000)
    
    by_category: Dict[str, int] = {}
    tag_counts: Dict[str, int] = {}
    total_score = 0.0
    scored_count = 0
    
    for record in records:
        cat = record.get("category", "unknown")
        by_category[cat] = by_category.get(cat, 0) + 1
        
        for tag in record.get("tags", []):
            tag_counts[tag] = tag_counts.get(tag, 0) + 1
        
        score = record.get("reusability_score")
        if score is not None:
            total_score += score
            scored_count += 1
    
    top_tags = sorted(tag_counts.keys(), key=lambda t: tag_counts[t], reverse=True)[:10]
    avg_score = total_score / scored_count if scored_count > 0 else 0.0
    
    return KnowledgeStatsResponse(
        total_items=len(records),
        by_category=by_category,
        avg_reusability_score=round(avg_score, 2),
        top_tags=top_tags
    )

