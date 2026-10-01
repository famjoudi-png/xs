"""Smoke test for the X OS FastAPI service (run: python tests/smoke_test.py)."""
import sys
from pathlib import Path

# Allow running as a plain script from anywhere (repo root on sys.path).
_ROOT = Path(__file__).resolve().parents[1]
if str(_ROOT) not in sys.path:
    sys.path.insert(0, str(_ROOT))

from fastapi.testclient import TestClient

import xos_services.main as m

c = TestClient(m.app)
passed, failed = [], []


def check(name, cond, detail=""):
    (passed if cond else failed).append(name)
    print(("PASS " if cond else "FAIL ") + name + (f" -> {detail}" if detail else ""))


r = c.get("/health")
check("health", r.status_code == 200 and r.json().get("status") == "healthy", r.json())

r = c.get("/api/v1/hubs")
check("hubs list = 8", r.status_code == 200 and len(r.json()) == 8, f"count={len(r.json())}")

r = c.get("/api/v1/hubs/X Creative")
check("hub detail", r.status_code == 200 and r.json()["code"] == "X Creative")

r = c.post("/api/v1/hubs/X Creative/projects", json={"name": "Smoke Project"})
check("hub project create", r.status_code == 200 and "id" in r.json(), r.json().get("id"))

r = c.get("/api/v1/intelligence/engines")
check("engines list = 12", r.status_code == 200 and len(r.json()) == 12, f"count={len(r.json())}")

r = c.post(
    "/api/v1/intelligence/engines/brand_intelligence/query",
    json={"engine_key": "brand_intelligence", "query": "audit brand tone"},
)
check("engine query", r.status_code == 200 and r.json()["confidence"] > 0)

r = c.post(
    "/api/v1/knowledge/",
    json={"title": "Smoke SOP", "content": "x" * 50, "category": "sop"},
)
kid = r.json().get("id") if r.status_code == 201 else None
check("knowledge create", r.status_code == 201 and kid, f"id={kid}")

r = c.get(f"/api/v1/knowledge/{kid}")
check("knowledge get by id", r.status_code == 200 and r.json()["title"] == "Smoke SOP")

r = c.put(f"/api/v1/knowledge/{kid}", json={"title": "Smoke SOP v2"})
check("knowledge update", r.status_code == 200 and r.json()["title"] == "Smoke SOP v2")

r = c.get("/api/v1/knowledge/")
check("knowledge list", r.status_code == 200 and len(r.json()) >= 1)

# knowledge_capture router must NOT be shadowed by knowledge_router's /{item_id}
r = c.get("/api/v1/knowledge/records")
check("capture /records not shadowed", r.status_code == 200, r.status_code)

r = c.get("/api/v1/knowledge/metadata-schema")
check("capture /metadata-schema", r.status_code == 200)

r = c.get("/api/v1/knowledge/rag-pipeline")
check("capture /rag-pipeline", r.status_code == 200)

r = c.post(
    "/api/v1/knowledge/capture",
    json={"title": "Doc", "content": "line one.\n\nline two.", "source_type": "sop"},
)
check("capture post", r.status_code == 201, r.status_code)

r = c.get("/api/v1/production/phases")
check("production phases", r.status_code == 200, r.status_code)

r = c.post("/api/v1/production/projects", json={"name": "Prod Smoke", "hub": "X Production"})
check("production project create", r.status_code in (200, 201), r.status_code)

if r.status_code in (200, 201):
    pid = r.json()["id"]
    r = c.post(
        f"/api/v1/production/projects/{pid}/phases/0",
        json={"phase": 0, "inputs": {"lead_source": "smoke"}},
    )
    check("production phase execute", r.status_code == 200, r.status_code)

r = c.get("/api/v1/hrm/tiers")
check("hrm tiers", r.status_code == 200, r.status_code)

r = c.get("/api/v1/video-factory/tiers")
check("video-factory tiers", r.status_code == 200, r.status_code)

r = c.get("/api/v1/knowledge/stats/summary")
check("knowledge stats", r.status_code == 200, r.status_code)

print(f"\n{len(passed)} passed, {len(failed)} failed")
if failed:
    raise SystemExit(f"FAILED: {failed}")
