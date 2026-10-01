"""Video Factory router — SLA tiers, cost estimation, product packages."""

from __future__ import annotations

from fastapi import APIRouter, HTTPException, Request

from xos_services.video_factory.schemas import (
    CostEstimateRequest,
    CostEstimateResponse,
    SLATier,
    VIDEO_FACTORY_TIERS,
    PRODUCT_PACKAGES,
)

router = APIRouter(prefix="/api/v1/video-factory", tags=["Video Factory"])

_SLA_BASE = {t.level: t.base_cost_factor for t in VIDEO_FACTORY_TIERS}
_SLA_REVISIONS = {t.level: t.revisions for t in VIDEO_FACTORY_TIERS}


def _estimate_total(req: CostEstimateRequest) -> tuple[float, float, float | None]:
    base = _SLA_BASE[req.sla] * 1_000_000  # یک واحد پایهٔ یک میلیون ریالی تقریبی
    total = base * req.complexity_factor + req.ai_compute_cost + req.addons
    savings = None
    if req.sla == "Enterprise":
        savings = round(total * 0.30, 0)
    elif req.sla == "Professional":
        savings = round(total * 0.15, 0)
    return base, total, savings


@router.get("/tiers", response_model=list[SLATier])
def list_tiers() -> list[SLATier]:
    return VIDEO_FACTORY_TIERS


@router.post("/estimate", response_model=CostEstimateResponse)
def estimate(body: CostEstimateRequest, request: Request) -> CostEstimateResponse:
    base, total, savings = _estimate_total(body)
    return CostEstimateResponse(base_cost=base, total=total,
                                savings_vs_traditional=savings)


@router.get("/packages")
def list_packages() -> dict:
    return {"packages": PRODUCT_PACKAGES,
            "rule": "هر پروژه همزمان ۴ خروجی تولید می‌کند: "
                    "ارزش مشتری، دارایی قابل استفاده مجدد، دانش جدید، بهبود سیستم"}


@router.get("/revisions/{sla}")
def revision_policy(sla: str) -> dict:
    if sla not in _SLA_REVISIONS:
        raise HTTPException(status_code=404, detail="سطح SLA یافت نشد.")
    return {"sla": sla, "standard_revisions": _SLA_REVISIONS[sla]}
