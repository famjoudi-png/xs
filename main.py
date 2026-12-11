"""FastAPI application factory — the canonical X OS service on :8000.

Wires every X OS router (HRM, BPM, Knowledge, Video Factory, Scraper, Hub,
Intelligence, Production) plus the platform-level contract registry and the
HeyGen Hyperframes proxy. This app is a strict superset of
``xos_services.main:app`` (which stays importable for the factory scripts) and
is the one served on port 8000 — see ``start-all.bat``.
"""

from __future__ import annotations

import os
from pathlib import Path

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

from xos_services.store import Store
from xos_services import hub_router, intelligence_router, production_router
from xos_services.bpm.router import router as bpm_router
from xos_services.hrm.router import router as hrm_router
from xos_services.knowledge.router import router as knowledge_router
from xos_services.knowledge_router import router as knowledge_items_router
from xos_services.video_factory.router import router as video_factory_router
from xos_services.scraper.router import router as scraper_router
from xos_services.contracts_ids import FASTAPI_ORCHESTRATOR


class RagAnswerRequest(BaseModel):
    """Payload accepted by the Persian RAG HTTP adapter."""

    query: str
    history: list[dict] | None = None
    messages: list[dict] | None = None
    model: str | None = None
    temperature: float | None = None
    stream: bool | None = False


def create_app() -> FastAPI:
    """Construct the FastAPI app with the shared process-local store."""
    app = FastAPI(
        title=FASTAPI_ORCHESTRATOR["nameFa"],
        description=FASTAPI_ORCHESTRATOR["role"],
        version="0.1.0",
    )
    # The Next.js site calls :8000 straight from the browser (e.g. the HeyGen
    # Hyperframes section), so cross-origin calls must be allowed.
    app.add_middleware(
        CORSMiddleware,
        allow_origins=["*"],
        allow_credentials=True,
        allow_methods=["*"],
        allow_headers=["*"],
    )
    app.state.store = Store()
    app.include_router(hrm_router)
    app.include_router(bpm_router)
    app.include_router(hub_router.router)
    app.include_router(intelligence_router.router)
    app.include_router(production_router.router)
    # knowledge_capture (static paths like /records, /metadata-schema) MUST be
    # registered BEFORE knowledge_items_router, whose GET /{item_id} catch-all
    # would otherwise shadow them (Starlette matches routes in registration
    # order).
    app.include_router(knowledge_router)
    app.include_router(knowledge_items_router)
    app.include_router(video_factory_router)
    app.include_router(scraper_router)

    @app.get("/health")
    def health() -> dict:
        return {"status": "ok", "service": "xos-fastapi-services",
                "store": "process-local", "version": "0.1.0"}

    @app.get("/api/v1/contracts")
    def contracts() -> dict:
        """Top-level contract registry (mirrors Node GET /api/os/contracts)."""
        from xos_services.contracts_5d import FIVE_D_FORMULA, FIVE_D_WEIGHT_PERCENT, PARTNERSHIP_TIERS
        from xos_services.contracts_qa import STAGE_GATES, QA_FRAMEWORK
        from xos_services.contracts_workflow import XOS_WORKFLOW
        from xos_services.contracts_ids import METADATA_SCHEMA, RAG_PIPELINE
        from xos_services.video_factory.schemas import (
            PRODUCT_PACKAGES,
            VIDEO_FACTORY_TIERS,
        )
        return {
            "fiveD": {"formula": FIVE_D_FORMULA, "weights": FIVE_D_WEIGHT_PERCENT,
                      "tiers": PARTNERSHIP_TIERS},
            "stageGates": STAGE_GATES,
            "qa": QA_FRAMEWORK,
            "lifecycle": XOS_WORKFLOW,
            "metadataSchema": METADATA_SCHEMA,
            "ragPipeline": RAG_PIPELINE,
            "videoFactory": {
                "tiers": [t.model_dump() for t in VIDEO_FACTORY_TIERS],
                "packages": PRODUCT_PACKAGES,
            },
        }

    # ── Persian RAG «هِژی» — HTTP adapter used by Next.js PersianRagProvider ──
    # Imported lazily so the core X OS app still boots when the optional
    # LangGraph/Chroma dependencies are not installed.
    @app.get("/api/v1/rag/health")
    def rag_health() -> dict:
        return {
            "status": "ok",
            "agent": "persian-rag",
            "endpoint": "/api/v1/rag/answer",
            "index_present": Path("chroma_db").exists(),
        }

    @app.post("/api/v1/rag/answer")
    def rag_answer(req: RagAnswerRequest) -> dict:
        query = req.query.strip()
        if not query:
            raise HTTPException(status_code=400, detail="query is required")
        try:
            from agent import ask
        except ImportError as exc:
            raise HTTPException(
                status_code=503,
                detail=f"Persian RAG dependencies unavailable: {exc}",
            )
        try:
            answer, path = ask(query, req.history or [])
            return {
                "answer": answer,
                "path": path,
                "provider": "persian-rag",
                "model": req.model or "persian-rag-agent",
            }
        except SystemExit as exc:
            # agent.store() uses SystemExit for a missing/empty Chroma index.
            raise HTTPException(status_code=503, detail=str(exc))
        except Exception as exc:  # noqa: BLE001
            raise HTTPException(
                status_code=502,
                detail=f"Persian RAG agent failed: {type(exc).__name__}: {exc}",
            )

    return app


app = create_app()


# ══════════════════════════════════════════════════════════════════════
# HeyGen Hyperframes — Zende shode baraye faal kardane dokmeye "Tolid Frame"
# ══════════════════════════════════════════════════════════════════════
def _load_env_local() -> None:
    """Baraye development: variables az .env.local khandagi shavad (agar python-dotenv nasthanbasd)."""
    env_file = Path(__file__).resolve().parent / ".env.local"
    if not env_file.exists():
        return
    for line in env_file.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, _, value = line.partition("=")
        os.environ.setdefault(key.strip(), value.strip())


_load_env_local()


class HeyGenHyperframeRequest(BaseModel):
    aspect_ratio: str = "16:9"
    duration: int = 5
    locale: str = "en-US"


@app.post("/api/heygen/hyperframe")
def heygen_hyperframe(req: HeyGenHyperframeRequest):
    """
    Tolide frame/video via HeyGen API.
    Varedi: aspect_ratio, duration, locale
    Khoroji: {"url": "https://..."}
    """
    api_key = os.environ.get("HEYGEN_API_KEY")
    if not api_key:
        raise HTTPException(status_code=500, detail="HEYGEN_API_KEY morphayesh nashode ast")

    headers = {
        "X-Api-Key": api_key,
        "Content-Type": "application/json",
        "Accept": "application/json",
    }

    # HeyGen API v1 — video.generate
    payload = {
        "video_inputs": [
            {
                "character": {
                    "type": "avatar",
                    "avatar_id": "default",
                    "avatar_style": "normal",
                },
                "voice": {
                    "type": "text",
                    "input_text": "Salam! In yeki az frame-haye AI-i ast ke dar X Studio tolide shode.",
                    "locale": req.locale,
                },
                "background": {"type": "color", "value": "#0A0D14"},
            }
        ],
        "dimension": {"width": 1280, "height": 720},
        "aspect_ratio": req.aspect_ratio,
    }

    try:
        import requests

        heygen_endpoint = os.environ.get("HEYGEN_API_ENDPOINT", "https://api.heygen.com/v2/video/generate")

        resp = requests.post(
            heygen_endpoint,
            json=payload,
            headers=headers,
            timeout=30,
        )
        if resp.status_code != 200:
            raise HTTPException(
                status_code=resp.status_code,
                detail=f"HeyGen API error: {resp.text[:200]}",
            )
        data = resp.json()
        video_url = (
            data.get("data", {}).get("video_url")
            or data.get("video_url")
            or ""
        )
        return {"url": video_url, "status": "ok", "heyGenData": data}
    except HTTPException:
        raise
    except Exception as exc:  # noqa: BLE001
        raise HTTPException(status_code=502, detail=f"HeyGen connection failed: {exc}")