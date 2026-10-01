"""Knowledge Capture router + chunking.

Chunking mirrors RAG_PIPELINE step 2 ("Chunking & Metadata") with the
conventions already proven in this repo's ingest.py (CHUNK_SIZE=900,
CHUNK_OVERLAP=150, Persian-aware separators). Embedding itself is the
orchestrator's job (POST /ai/embed per FASTAPI_ORCHESTRATOR) — this module
stops at `awaiting_embed`, exactly where Express hands off to FastAPI.
"""

from __future__ import annotations

import datetime as _dt

from fastapi import APIRouter, HTTPException, Request

from xos_services.contracts_ids import METADATA_SCHEMA, RAG_PIPELINE
from xos_services.knowledge.schemas import (
    CaptureRequest,
    CaptureResponse,
    ChunkInfo,
)
from xos_services.store import new_id

router = APIRouter(prefix="/api/v1/knowledge", tags=["Knowledge"])

# Same policy as ingest.py — one chunk ≈ one minute of speech.
CHUNK_SIZE = 900
CHUNK_OVERLAP = 150
SEPARATORS = ["\n\n", "\n", "؟ ", ". ", "، ", " ", ""]


def chunk_text(text: str,
               chunk_size: int = CHUNK_SIZE,
               overlap: int = CHUNK_OVERLAP) -> list[str]:
    """Greedy recursive split honoring the repo's chunking policy.

    Falls back to fixed windows with overlap when no separator fits,
    guaranteeing progress even on separator-free input.
    """
    text = text.strip()
    if not text:
        return []
    if len(text) <= chunk_size:
        return [text]

    for sep in SEPARATORS:
        if sep and sep in text:
            pieces = text.split(sep)
            chunks: list[str] = []
            buf = ""
            for piece in pieces:
                candidate = piece if not buf else buf + sep + piece
                if len(candidate) <= chunk_size:
                    buf = candidate
                    continue
                if buf:
                    chunks.append(buf)
                if len(piece) > chunk_size:
                    chunks.extend(chunk_text(piece, chunk_size, overlap))
                    buf = ""
                else:
                    buf = piece
            if buf:
                chunks.append(buf)
            if chunks:
                return chunks

    # No usable separator — fixed windows with overlap (always terminates).
    step = max(chunk_size - overlap, 1)
    return [text[i:i + chunk_size] for i in range(0, len(text), step)]


def _now_iso() -> str:
    return _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds")


@router.post("/capture", response_model=CaptureResponse, status_code=201)
def capture(body: CaptureRequest, request: Request) -> CaptureResponse:
    """Ingest one knowledge document with its 4-layer metadata.

    Steps 1–2 of RAG_PIPELINE (ingest → chunking & metadata) run here;
    steps 3–6 (embed/store/retrieve/generate) belong to the orchestrator,
    so the response reports `rag_step: awaiting_embed`.
    """
    chunks = chunk_text(body.content)
    if not chunks:
        raise HTTPException(status_code=400, detail="محتوای ارسالی پس از خردسازی خالی شد.")

    record_id = new_id()
    record = {
        "id": record_id,
        "title": body.title,
        "source_type": body.source_type,
        "source_ref": body.source_ref,
        "content": body.content,
        "chunk_count": len(chunks),
        "metadata": body.metadata.model_dump(by_alias=True),
        "rag_step": "awaiting_embed",
        "created_at": _now_iso(),
    }
    request.app.state.store.add_knowledge_record(record)

    return CaptureResponse(
        id=record_id,
        title=body.title,
        source_type=body.source_type,
        source_ref=body.source_ref,
        chunk_count=len(chunks),
        chunks=[ChunkInfo(index=i, char_count=len(c), text=c)
                for i, c in enumerate(chunks)],
        embedding_model=RAG_PIPELINE["vectorStore"]["embeddingModel"],
        embedding_dimensions=RAG_PIPELINE["vectorStore"]["dimensions"],
        metadata=body.metadata,
        rag_step="awaiting_embed",
        created_at=record["created_at"],
    )


@router.get("/records/{record_id}")
def get_record(record_id: str, request: Request) -> dict:
    record = request.app.state.store.get_knowledge_record(record_id)
    if record is None:
        raise HTTPException(status_code=404, detail="رکورد دانش یافت نشد.")
    return record


@router.get("/records")
def list_records(request: Request, limit: int = 50) -> dict:
    limit = max(1, min(limit, 200))
    return {"records": request.app.state.store.list_knowledge_records(limit)}


@router.get("/metadata-schema")
def metadata_schema() -> dict:
    """The 4-layer METADATA_SCHEMA contract (mirrors Node GET /api/os/metadata-schema)."""
    return METADATA_SCHEMA


@router.get("/rag-pipeline")
def rag_pipeline() -> dict:
    """The 6-step RAG pipeline contract (mirrors Node GET /api/os/rag-pipeline)."""
    return RAG_PIPELINE
