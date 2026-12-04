"""
X OS FastAPI Service — unified entry point for all X Studio services
"""
from __future__ import annotations

import logging
import os
from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from xos_services.store import Store
from xos_services import hub_router, intelligence_router, knowledge_router, production_router
from xos_services.hrm import router as hrm_router
from xos_services.bpm import router as bpm_router
from xos_services.video_factory import router as video_factory_router
from xos_services.knowledge.router import router as knowledge_capture_router
from xos_services.scraper.router import router as scraper_router

# cognitive_router pulls heavy optional deps (numpy, chonkie, crawl4ai,
# qdrant-client, instructor, openai). Skip it gracefully when missing so the
# core API still boots; see requirements.txt for the full install.
try:
    from xos_services import cognitive_router
except ImportError as _exc:  # pragma: no cover - environment dependent
    cognitive_router = None
    _COGNITIVE_IMPORT_ERROR = str(_exc)
else:
    _COGNITIVE_IMPORT_ERROR = None

logger = logging.getLogger("xos.main")


@asynccontextmanager
async def _lifespan(_app: FastAPI):
    """Optional DB migration on startup.

    Runs only when XOS_DATABASE_URL is set (see xos_services/migrate.py).
    Failure is logged but never blocks boot — the in-memory Store keeps
    serving; run `python -m xos_services.migrate` manually to migrate.
    """
    dsn = os.getenv("XOS_DATABASE_URL", "").strip()
    if dsn:
        try:
            from xos_services.migrate import run as run_migration

            result = run_migration(dsn)
            logger.info(
                "DB migration complete (%s): tables=%s hubs_seeded=%s",
                result["dsn"], ",".join(result["tables"]), result["hubs_seeded"],
            )
        except Exception as exc:  # pragma: no cover - environment dependent
            logger.warning("DB migration skipped: %s", exc)
    yield

app = FastAPI(
    title="X OS Media Architecture API",
    description="API Gateway for Studio X Media OS",
    version="1.0.0",
    lifespan=_lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Initialize shared store
store = Store()
app.state.store = store

# Include routers
app.include_router(hub_router.router)
app.include_router(intelligence_router.router)
# knowledge_capture (static paths like /records, /metadata-schema) MUST be
# registered BEFORE knowledge_router, whose GET /{item_id} catch-all would
# otherwise shadow them (Starlette matches routes in registration order).
app.include_router(knowledge_capture_router)
app.include_router(knowledge_router.router)
app.include_router(production_router.router)
app.include_router(hrm_router.router)
app.include_router(bpm_router.router)
app.include_router(video_factory_router.router)
app.include_router(scraper_router)
if cognitive_router is not None:
    app.include_router(cognitive_router.router)

@app.get("/health")
def health():
    payload = {"status": "healthy", "service": "xos-services"}
    if cognitive_router is None:
        payload["cognitive_router"] = "disabled"
        payload["cognitive_router_error"] = _COGNITIVE_IMPORT_ERROR
    return payload

if __name__ == "__main__":
    import uvicorn
    uvicorn.run("xos_services.main:app", host="0.0.0.0", port=8000, reload=True)
