"""FastAPI application factory — wires Store + HRM/BPM/Knowledge routers."""

from __future__ import annotations

from fastapi import FastAPI

from xos_services.store import Store
from xos_services.bpm.router import router as bpm_router
from xos_services.hrm.router import router as hrm_router
from xos_services.knowledge.router import router as knowledge_router
from xos_services.video_factory.router import router as video_factory_router
from xos_services.contracts_ids import FASTAPI_ORCHESTRATOR


def create_app() -> FastAPI:
    """Construct the FastAPI app with the shared process-local store."""
    app = FastAPI(
        title=FASTAPI_ORCHESTRATOR["nameFa"],
        description=FASTAPI_ORCHESTRATOR["role"],
        version="0.1.0",
    )
    app.state.store = Store()
    app.include_router(hrm_router)
    app.include_router(bpm_router)
    app.include_router(knowledge_router)
    app.include_router(video_factory_router)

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

    return app


app = create_app()