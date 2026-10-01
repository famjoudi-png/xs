"""HRM router — POST /api/v1/hrm/evaluations, GET /api/v1/hrm/tiers."""

from __future__ import annotations

import datetime as _dt

from fastapi import APIRouter, HTTPException, Request

from xos_services.hrm.scoring import (
    calculate_5d_score,
    determine_partnership_tier,
    formula,
    tier_catalog,
)
from xos_services.hrm.schemas import EvaluationRequest, EvaluationResponse, TierCatalogResponse
from xos_services.store import new_id

router = APIRouter(prefix="/api/v1/hrm", tags=["HRM"])


def _now_iso() -> str:
    return _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds")


@router.post("/evaluations", response_model=EvaluationResponse, status_code=201)
def create_evaluation(body: EvaluationRequest, request: Request) -> EvaluationResponse:
    """Run the weighted 5D score and resolve the partnership tier.

    Invalid dimension values raise ValueError → 400 (parity with Node
    POST /api/os/qa-framework/score error handling).
    """
    try:
        total, dimensions = calculate_5d_score(body.scores.as_weighted_input())
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc

    tier = determine_partnership_tier(total)
    evaluation_id = new_id()
    record = {
        "id": evaluation_id,
        "period": body.period,
        "subject_id": body.subject_id,
        "evaluator_id": body.evaluator_id,
        "total": total,
        "tier": tier.model_dump(),
        "notes": body.notes,
        "created_at": _now_iso(),
    }
    request.app.state.store.add_evaluation(record)

    return EvaluationResponse(
        formula=formula(),
        total=total,
        dimensions=dimensions,
        tier=tier,
        thresholdProvenance=record_tier_provenance(),
        evaluation_id=evaluation_id,
        period=body.period,
        subject_id=body.subject_id,
        evaluator_id=body.evaluator_id,
        created_at=record["created_at"],
    )


def record_tier_provenance() -> str:
    from xos_services.contracts_5d import TIER_THRESHOLD_PROVENANCE
    return TIER_THRESHOLD_PROVENANCE


@router.get("/tiers", response_model=TierCatalogResponse)
def list_tiers() -> TierCatalogResponse:
    """5-tier ladder (Explorer → Strategic) + membership path + provenance."""
    return TierCatalogResponse(**tier_catalog())


@router.get("/evaluations/{evaluation_id}")
def get_evaluation(evaluation_id: str, request: Request) -> dict:
    record = request.app.state.store.get_evaluation(evaluation_id)
    if record is None:
        raise HTTPException(status_code=404, detail="ارزیابی مورد نظر یافت نشد.")
    return record
