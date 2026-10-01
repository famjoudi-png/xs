"""Live HTTP smoke test against a running uvicorn instance.

Usage: python tests/live_test.py [base_url]
Default base_url: http://127.0.0.1:8010
Requires trust_env=False to bypass any system proxy intercepting localhost.
"""
import sys

import httpx

base = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8010"
results = []


def ck(name, r, want=200):
    ok = r.status_code == want
    results.append(ok)
    print(("PASS " if ok else "FAIL ") + name + f" -> {r.status_code}")


def main() -> None:
    c = httpx.Client(trust_env=False, base_url=base, timeout=10)

    ck("health", c.get("/health"))
    ck("hubs", c.get("/api/v1/hubs"))
    ck("hub detail", c.get("/api/v1/hubs/X Creative"))
    ck("engines", c.get("/api/v1/intelligence/engines"))
    ck("phases", c.get("/api/v1/production/phases"))
    ck("hrm tiers", c.get("/api/v1/hrm/tiers"))
    ck("video-factory tiers", c.get("/api/v1/video-factory/tiers"))
    ck("knowledge list", c.get("/api/v1/knowledge/"))
    ck("capture records", c.get("/api/v1/knowledge/records"))
    ck("metadata-schema", c.get("/api/v1/knowledge/metadata-schema"))
    ck("rag-pipeline", c.get("/api/v1/knowledge/rag-pipeline"))
    ck("knowledge stats", c.get("/api/v1/knowledge/stats/summary"))
    ck("openapi", c.get("/openapi.json"))

    # POST flows
    r = c.post("/api/v1/hubs/X Media/projects", json={"name": "Live Smoke"})
    ck("create hub project", r, 200)
    r = c.post(
        "/api/v1/knowledge/",
        json={"title": "Live SOP", "content": "y" * 50, "category": "sop"},
    )
    ck("create knowledge", r, 201)
    r = c.post(
        "/api/v1/production/projects",
        json={"name": "Live Prod", "hub": "X Production"},
    )
    ck("create production project", r, 201)
    if r.status_code == 201:
        pid = r.json()["id"]
        r = c.post(
            f"/api/v1/production/projects/{pid}/phases/0",
            json={"phase": 0, "inputs": {"source": "live"}},
        )
        ck("execute phase 0", r, 200)

    print(f"\n{sum(results)}/{len(results)} passed")
    if not all(results):
        raise SystemExit(1)


if __name__ == "__main__":
    main()
