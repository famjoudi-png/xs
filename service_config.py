"""Runtime configuration for the FastAPI X OS services.

Loads values from environment variables when present so the service can be
deployed to Docker/Kubernetes without rebuilding. The process-local Store
is the dev default; production swaps to PostgreSQL via xos_services/db.py.
"""

from __future__ import annotations

import os

APP_NAME = os.environ.get("XOS_SERVICE_NAME", "xos-fastapi-services")
APP_VERSION = os.environ.get("XOS_SERVICE_VERSION", "0.1.0")
STORE_BACKEND = os.environ.get("XOS_STORE_BACKEND", "process-local")
DATABASE_URL = os.environ.get("DATABASE_URL", "")
AI_EMBED_ENDPOINT = os.environ.get("AI_EMBED_ENDPOINT", "/ai/embed")
AI_GENERATE_ENDPOINT = os.environ.get("AI_GENERATE_ENDPOINT", "/ai/generate")
REDIS_URL = os.environ.get("REDIS_URL", "")
SERVER_HOST = os.environ.get("SERVER_HOST", "0.0.0.0")
SERVER_PORT = int(os.environ.get("SERVER_PORT", "8000"))
DEBUG = os.environ.get("XOS_DEBUG", "0") == "1"


def get_config() -> dict:
    """Serialize the active configuration for introspection endpoints."""
    return {
        "appName": APP_NAME,
        "version": APP_VERSION,
        "storeBackend": STORE_BACKEND,
        "databaseUrlSet": bool(DATABASE_URL),
        "server": {"host": SERVER_HOST, "port": SERVER_PORT},
    }