"""HRM — 5D Performance Evaluation Pydantic schemas."""

from __future__ import annotations

from pydantic import BaseModel, ConfigDict, Field

from xos_services.contracts_5d import FIVE_D_DIMENSIONS

_DIMENSION_KEYS = tuple(d["key"] for d in FIVE_D_DIMENSIONS)
_DIMENSION_RANGE = dict(ge=0, le=100)


class FiveDScores(BaseModel):
    """Raw 0..100 score per dimension (Handbook 5D model)."""

    model_config = ConfigDict(extra="forbid")

    delivery: float = Field(**_DIMENSION_RANGE, description="تحویل و کیفیت اجرا — 30%")
    collaboration: float = Field(**_DIMENSION_RANGE, description="همکاری و فرهنگ — 20%")
    innovation: float = Field(**_DIMENSION_RANGE, description="نوآوری و حل مسئله — 15%")
    knowledge_contribution: float = Field(**_DIMENSION_RANGE, description="مشارکت دانشی — 20%")
    growth: float = Field(**_DIMENSION_RANGE, description="یادگیری و توسعه فردی — 15%")

    def as_weighted_input(self) -> dict[str, float]:
        return {k: float(getattr(self, k)) for k in _DIMENSION_KEYS}


class EvaluationRequest(BaseModel):
    """POST /api/v1/hrm/evaluations body."""

    model_config = ConfigDict(extra="forbid")

    period: str = Field(min_length=4, max_length=32,
                        description="دوره ارزیابی، مثلاً 2026-Q3 یا 2026-09")
    subject_id: str = Field(min_length=2, max_length=64,
                            description="شناسه فرد/شریک ارزیابی‌شده")
    evaluator_id: str | None = Field(default=None, max_length=64,
                                     description="شناسه ارزیاب؛ None یعنی self-assessment")
    scores: FiveDScores
    notes: str | None = Field(default=None, max_length=2000)

    def dimension_keys(self) -> tuple[str, ...]:
        return _DIMENSION_KEYS


class DimensionScore(BaseModel):
    """Per-dimension weighted contribution inside the 100-point total."""

    order: int
    key: str
    nameEn: str
    nameFa: str
    weight: int
    raw: float
    weighted: float


class TierInfo(BaseModel):
    """Resolved partnership tier (level 1..5)."""

    level: int
    code: str
    nameEn: str
    nameFa: str
    minScore: float
    maxScore: float
    summary: str


class EvaluationResponse(BaseModel):
    """POST /api/v1/hrm/evaluations response — score + tier snapshot."""

    formula: str
    total: float = Field(ge=0, le=100)
    dimensions: list[DimensionScore]
    tier: TierInfo
    thresholdProvenance: str
    evaluation_id: str
    period: str
    subject_id: str
    evaluator_id: str | None = None
    created_at: str


class TierCatalogResponse(BaseModel):
    """GET /api/v1/hrm/tiers — ladder + provenance for UI/admin."""

    tiers: list[TierInfo]
    membershipPath: list[str]
    entitlements: list[str]
    thresholdProvenance: str
