"""Video Factory router — the backend for the X OS "Video Factory" app.

Endpoints
---------
``GET  /api/v1/video-factory/pipeline``  — the 6-stage manifest
``GET  /api/v1/video-factory/runs``      — list runs
``POST /api/v1/video-factory/runs``      — start a run
``GET  /api/v1/video-factory/runs/{id}`` — run detail
``GET  /api/v1/video-factory/discovery`` — discovery-only probe
``GET  /api/v1/video-factory/health``    — dependency capability probe
``POST /api/v1/video-factory/estimate``  — SLA cost estimate
``GET  /api/v1/video-factory/tiers``     — SLA tiers + product packages
``GET  /api/v1/video-factory/metadata-schema`` — the MTE v1 metadata & tags contract
``POST /api/v1/video-factory/metadata/prefill`` — pre-filled profile for a context
``POST /api/v1/video-factory/metadata/validate`` — Decision-Engine gate (5 questions)
``GET  /api/v1/video-factory/runs/{id}/metadata`` — resolved profile of a run

The router also exposes ``GET /`` (list of records) for backwards
compatibility with ``Scripts/content_agent.py``, which calls
``GET /api/v1/knowledge/?query=...``.
"""

from __future__ import annotations

import os
import shutil
from typing import Any

from fastapi import APIRouter, HTTPException, Query

from .discovery import capability_probe, discover
from .engine import get_engine
from .metadata import (
    build_context,
    metadata_schema,
    resolve_profile,
    validate_metadata,
)
from .schemas import (
    PIPELINE_STAGES,
    PRODUCT_PACKAGES,
    VIDEO_FACTORY_TIERS,
    CostEstimateRequest,
    CostEstimateResponse,
    DiscoveryResponse,
    HealthResponse,
    MetadataPrefillRequest,
    MetadataValidateRequest,
    PipelineManifest,
    RunRequest,
    RunResponse,
    RunSummary,
)

router = APIRouter(prefix="/api/v1/video-factory", tags=["video-factory"])


# ---------------------------------------------------------------------------
# Pipeline manifest
# ---------------------------------------------------------------------------

@router.get("/pipeline", response_model=PipelineManifest)
def get_pipeline() -> PipelineManifest:
    """The six-stage factory pipeline, as data — the UI renders from this."""
    stages = []
    for stage in PIPELINE_STAGES:
        stages.append({
            **stage,
            "status": "pending",
            "duration_ms": None,
            "output": {},
            "error": None,
            "started_at": None,
            "finished_at": None,
        })
    return PipelineManifest(
        nameFa="کارخانه تولید محتوای یوتوب",
        nameEn="YouTube Content Factory",
        stageCount=len(stages),
        stages=stages,
        engine="Python 3.14 + FastAPI + Crawlee/Playwright + Ollama",
        notes="۶ مرحله: کشف ایده → اسکریپت → موزیک → بصری → مونتاژ → انتشار",
    )


# ---------------------------------------------------------------------------
# Runs
# ---------------------------------------------------------------------------

@router.get("/runs", response_model=list[RunSummary])
def list_runs() -> list[RunSummary]:
    """Recent factory runs, newest first."""
    return [RunSummary(**row) for row in get_engine().list_runs()]


@router.post("/runs", response_model=RunResponse, status_code=201)
def create_run(payload: RunRequest) -> RunResponse:
    """Start a factory run.

    ``async_run=true`` returns immediately with ``status=running``; poll
    ``GET /runs/{id}`` for progress.
    """
    engine = get_engine()
    request: dict[str, Any] = payload.model_dump()
    request["max_results"] = payload.max_results
    run = engine.start(request)
    return _to_response(run)


@router.get("/runs/{run_id}", response_model=RunResponse)
def get_run(run_id: str) -> RunResponse:
    run = get_engine().get_run(run_id)
    if not run:
        raise HTTPException(status_code=404, detail=f"run not found: {run_id}")
    return _to_response(run)


def _to_response(run: dict[str, Any]) -> RunResponse:
    return RunResponse(**{
        "id": run["id"],
        "status": run.get("status", "running"),
        "keywords": run.get("keywords", []),
        "style": run.get("style", ""),
        "source": run.get("source", ""),
        "stages": run.get("stages", []),
        "started_at": run.get("started_at"),
        "finished_at": run.get("finished_at"),
        "duration_ms": run.get("duration_ms"),
        "error": run.get("error"),
        "metadata_profile": run.get("metadata_profile"),
    })


# ---------------------------------------------------------------------------
# Metadata & tags contract (MTE v1 — Scripts/COS.md)
# ---------------------------------------------------------------------------

@router.get("/metadata-schema")
def get_metadata_schema() -> dict[str, Any]:
    """The metadata & tags contract: fields, defaults, taxonomy, workflow."""
    return metadata_schema()


@router.post("/metadata/prefill")
def prefill_metadata_endpoint(payload: MetadataPrefillRequest) -> dict[str, Any]:
    """Resolve a complete, pre-filled metadata profile for a run context.

    Every declared field gets a value (context → default), operator overrides
    are applied where the contract allows it, and the Decision-Engine gate is
    evaluated on the result.
    """
    context = build_context(
        run={
            "id": payload.run_id,
            "keywords": payload.keywords,
            "style": payload.style,
        },
        brand=payload.brand,
        content=payload.content,
        quality=payload.quality,
        platform=payload.platform,
        knowledge=payload.knowledge,
    )
    return resolve_profile(context, overrides=payload.overrides, tags=payload.tags)


@router.post("/metadata/validate")
def validate_metadata_endpoint(payload: MetadataValidateRequest) -> dict[str, Any]:
    """Validate a profile and answer the five questions of the Decision Engine."""
    return validate_metadata(payload.values, payload.tags)


@router.get("/runs/{run_id}/metadata")
def get_run_metadata(run_id: str) -> dict[str, Any]:
    """The resolved metadata profile of one run (MTE v1)."""
    profile = get_engine().get_metadata(run_id)
    if not profile:
        raise HTTPException(status_code=404, detail=f"metadata profile not found: {run_id}")
    return profile


# ---------------------------------------------------------------------------
# Discovery (standalone)
# ---------------------------------------------------------------------------

@router.get("/discovery", response_model=DiscoveryResponse)
def run_discovery(
    keywords: str = Query("مولانا غزل,رومی شعر", description="کلمات کلیدی، جدا شده با کاما"),
    max_results: int = Query(5, ge=1, le=50),
    source: str = Query("auto", pattern="^(auto|apify|crawlee|mock)$"),
) -> DiscoveryResponse:
    """Run only the discovery stage and return the candidates."""
    kws = [k.strip() for k in keywords.split(",") if k.strip()] or ["مولانا غزل"]
    result = discover(keywords=kws, max_results=max_results, source=source)
    return DiscoveryResponse(
        items=result["items"],
        count=result["count"],
        source=result["source"],
        provider_status=result["provider_status"],
    )


# ---------------------------------------------------------------------------
# Health / capability probe
# ---------------------------------------------------------------------------

@router.get("/health", response_model=HealthResponse)
def factory_health() -> HealthResponse:
    """Probe every external dependency the factory can use."""
    probe = capability_probe()

    ollama = False
    ollama_models: list[str] = []
    try:
        import requests
        resp = requests.get("http://127.0.0.1:11434/api/tags", timeout=3)
        if resp.status_code == 200:
            ollama = True
            ollama_models = [m.get("name", "") for m in resp.json().get("models", [])]
    except Exception:  # noqa: BLE001
        ollama = False

    youtube_api = bool(os.environ.get("YOUTUBE_API_KEY") or
                       os.environ.get("YOUTUBE_DATA_API_KEY"))

    details: dict[str, Any] = {
        "browsers": probe.get("browsers", []),
        "ffmpeg_path": probe.get("ffmpeg"),
        "ollama_models": ollama_models,
        "apify_actor": "streamers/youtube-scraper",
        "output_dir": str(get_engine().output_dir),
    }
    ready = (probe["crawlee"] and probe["playwright"]) or probe["apify_token"] or ollama
    return HealthResponse(
        status="ready" if ready else "degraded",
        apify_token=probe["apify_token"],
        crawlee=probe["crawlee"],
        playwright=probe["playwright"],
        ollama=ollama,
        ffmpeg=bool(probe.get("ffmpeg")),
        youtube_api=youtube_api,
        details=details,
    )


# ---------------------------------------------------------------------------
# Cost estimation (SLA tiers)
# ---------------------------------------------------------------------------

@router.get("/tiers")
def get_tiers() -> list[dict[str, Any]]:
    """The three SLA tiers (Essential / Professional / Enterprise)."""
    return [t.model_dump() for t in VIDEO_FACTORY_TIERS]


@router.get("/packages")
def get_packages() -> dict[str, Any]:
    """The four standard product packages and the rule that governs them."""
    return {
        "rule": "هر بستهٔ استاندارد باید دقیقاً ۴ خروجی مشخص داشته باشد "
                "(four outputs per standard package).",
        "count": len(PRODUCT_PACKAGES),
        "packages": PRODUCT_PACKAGES,
    }


@router.get("/revisions/{tier}")
def get_revisions(tier: str) -> dict[str, Any]:
    """Standard revision count for a tier — drives the SLA contract."""
    found = next((t for t in VIDEO_FACTORY_TIERS if t.level.lower() == tier.lower()), None)
    if found is None:
        raise HTTPException(status_code=404, detail=f"unknown SLA tier: {tier}")
    return {
        "tier": found.level,
        "standard_revisions": found.revisions,
        "qa_layers": found.qa_layers,
        "team": found.team,
        "delivery_time": found.delivery_time,
    }


@router.post("/estimate", response_model=CostEstimateResponse)
def estimate_cost(payload: CostEstimateRequest) -> CostEstimateResponse:
    """Estimate project cost from the SLA tier and complexity factors."""
    tier = next((t for t in VIDEO_FACTORY_TIERS if t.level == payload.sla), None)
    if tier is None:
        raise HTTPException(status_code=400, detail=f"unknown SLA tier: {payload.sla}")

    base = 12_000_000 * tier.base_cost_factor  # IRR, base project price
    complexity = base * (payload.complexity_factor - 1.0)
    total = base + complexity + payload.ai_compute_cost + payload.addons
    traditional = base * 1.8 * payload.complexity_factor
    return CostEstimateResponse(
        base_cost=round(base),
        total=round(total),
        currency="IRR",
        savings_vs_traditional=round(max(0, traditional - total)),
    )
