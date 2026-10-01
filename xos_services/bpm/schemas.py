"""BPM — Stage Gate verification Pydantic schemas."""

from __future__ import annotations

from typing import Literal

from pydantic import BaseModel, ConfigDict, Field

from xos_services.contracts_qa import QA_WEIGHTS

_QA_RANGE = dict(ge=0, le=100)


class QaScores(BaseModel):
    """4-layer QA inputs for GATE-08 (Technical/Creative/Brand/Business)."""

    model_config = ConfigDict(extra="forbid")

    technical: float = Field(**_QA_RANGE)
    creative: float = Field(**_QA_RANGE)
    brand: float = Field(**_QA_RANGE)
    business: float = Field(**_QA_RANGE)


class QaResult(BaseModel):
    score: float
    parts: dict[str, float]
    band: dict[str, str]
    passed: bool


class GateVerifyRequest(BaseModel):
    """POST /api/v1/bpm/projects/{id}/gates/{gate_id}/verify body."""

    model_config = ConfigDict(extra="forbid")

    decision: Literal["approved", "rejected"] = "approved"
    approver: str = Field(min_length=2, max_length=120,
                          description="تأییدکننده (کاربر انسانی یا کد عامل AGT-…)")
    note: str | None = Field(default=None, max_length=2000)
    qa_scores: QaScores | None = Field(
        default=None,
        description="برای GATE-08 (QA Approval) الزامی؛ سایر گیت‌ها نادیده گرفته می‌شوند.",
    )


class GateRecord(BaseModel):
    """Persisted gate decision (mirrors gate_approvals DDL row)."""

    project_id: str
    gate: int
    decision: Literal["approved", "rejected"]
    approver: str
    note: str | None = None
    qa_score: float | None = None
    decided_at: str


class GateVerifyResponse(BaseModel):
    """Verification outcome + updated project gate position."""

    gate: int
    code: str
    nameEn: str
    nameFa: str
    automationLevel: str
    criteria: str
    record: GateRecord
    qa: QaResult | None = None
    current_gate: int = Field(description="گیت بعدی باز ( projects.current_gate )")
    status: str
    policy: str


class ProjectCreateRequest(BaseModel):
    """POST /api/v1/bpm/projects — seed a project at gate 1."""

    model_config = ConfigDict(extra="forbid")

    name: str = Field(min_length=3, max_length=200)
    client_id: str | None = Field(default=None, max_length=64)
    hub: str = Field(default="X Studio", max_length=80)
    service_level: Literal["essential", "pro", "enterprise"] = "essential"


class ProjectResponse(BaseModel):
    id: str
    name: str
    client_id: str | None = None
    hub: str
    service_level: str
    status: str
    current_gate: int
    created_at: str
    gate_history: list[GateRecord] = []


class QaWeightsResponse(BaseModel):
    """Exposes QA_WEIGHTS so clients can pre-validate GATE-08 inputs."""

    weights: dict[str, float]
    passThreshold: int
    formula: str


def qa_weights() -> dict[str, float]:
    return dict(QA_WEIGHTS)
