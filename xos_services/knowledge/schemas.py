"""Knowledge Capture schemas — 4-layer metadata (operational / knowledge /
contextual / governance) per METADATA_SCHEMA, plus chunking contract."""

from __future__ import annotations

import re

from pydantic import BaseModel, ConfigDict, Field, field_validator

from typing import Literal

ConfidentialityLevel = Literal["Public", "Internal", "Confidential", "Restricted"]
# Accepts both the full X OS form (SX-AST-IMG-00041_v02) and the
# short SX-DOS form used in the Video Factory proposal (AST-IMG-00041).
SX_ID_PATTERN = re.compile(r"^(?:SX-)?[A-Z]+-[\w]+-\d{4,}(_v\d+)?$")
SX_CLASSIFICATION = Literal["L1", "L2", "L3", "L4", "L5"]


class OperationalMetadata(BaseModel):
    model_config = ConfigDict(extra="forbid")

    asset_id: str | None = Field(default=None, max_length=64)
    project_id: str | None = Field(default=None, max_length=64)
    client_id: str | None = Field(default=None, max_length=64)
    creator_agent: str | None = Field(default=None, max_length=64)
    created_date: str | None = Field(default=None, max_length=32)
    version: str = "v1.0"
    sx_id: str | None = Field(default=None, max_length=120,
                               description="شناسه SX-DOS مثلاً AST-IMG-00041_v02")

    @field_validator("sx_id", mode="before")
    @classmethod
    def validate_sx_id(cls, v: str | None) -> str | None:
        if v is None:
            return v
        if not SX_ID_PATTERN.match(v):
            raise ValueError(
                f"شناسه SX-DOS باید الگوی [Type]_[Client]_[Project]_[Description]_v[XX] داشته باشد، مقدار دریافتی: {v}")
        return v


class KnowledgeMetadata(BaseModel):
    model_config = ConfigDict(extra="forbid")

    related_sop_id: str | None = Field(default=None, max_length=64)
    related_prompt_id: str | None = Field(default=None, max_length=64)
    prompt_formula: str | None = Field(default=None, max_length=500)
    lessons_learned_id: str | None = Field(default=None, max_length=64)
    reusability_score: float | None = Field(default=None, ge=0, le=1)


class ContextualMetadata(BaseModel):
    model_config = ConfigDict(extra="forbid")

    business_goal: str | None = Field(default=None, max_length=500)
    target_audience: str | None = Field(default=None, max_length=300)
    target_platform: str | None = Field(default=None, max_length=200)
    ai_model: str | None = Field(default=None, max_length=120)
    funnel_layer: str | None = Field(default=None, max_length=120)
    prompt_text: str | None = Field(default=None, max_length=8000)


class GovernanceMetadata(BaseModel):
    model_config = ConfigDict(extra="forbid")

    confidentiality_level: ConfidentialityLevel = "Internal"
    license_: str | None = Field(default=None, alias="license", max_length=200)
    qa_score: float | None = Field(default=None, ge=0, le=100)
    approval_status: Literal["Pending", "Approved", "Rejected"] = "Pending"
    ai_generated_flag: bool = False
    sx_classification: SX_CLASSIFICATION | None = Field(
        default=None,
        description="طبقه‌بندی SX-DOS: L1 حاکمیتی تا L5 محصولات")

    model_config = ConfigDict(extra="forbid", populate_by_name=True)


class FourLayerMetadata(BaseModel):
    """All four layers travel together — RAG ingestion rejects partial sets."""

    operational: OperationalMetadata = Field(default_factory=OperationalMetadata)
    knowledge: KnowledgeMetadata = Field(default_factory=KnowledgeMetadata)
    contextual: ContextualMetadata = Field(default_factory=ContextualMetadata)
    governance: GovernanceMetadata = Field(default_factory=GovernanceMetadata)


class CaptureRequest(BaseModel):
    """POST /api/v1/knowledge/capture body."""

    model_config = ConfigDict(extra="forbid")

    title: str = Field(min_length=3, max_length=300)
    content: str = Field(min_length=20, max_length=200_000,
                         description="متن سند خام (SOP، Prompt، گزارش، درس‌آموخته)")
    source_type: Literal["sop", "prompt", "report", "lesson", "spec"] = "report"
    source_ref: str | None = Field(default=None, max_length=120,
                                   description="ارجع مثلاً SOP-018 یا SX-PRM-STR-0021")
    metadata: FourLayerMetadata = Field(default_factory=FourLayerMetadata)


class ChunkInfo(BaseModel):
    index: int
    char_count: int
    text: str


class CaptureResponse(BaseModel):
    """Capture outcome — record id + chunking preview (pre-embedding)."""

    id: str
    title: str
    source_type: str
    source_ref: str | None = None
    chunk_count: int
    chunks: list[ChunkInfo]
    embedding_model: str
    embedding_dimensions: int
    metadata: FourLayerMetadata
    rag_step: Literal["stored", "awaiting_embed"]
    created_at: str
