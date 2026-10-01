"""Video Factory service tests."""

from fastapi.testclient import TestClient

from main import create_app


def test_video_factory_tiers():
    app = create_app()
    client = TestClient(app)
    response = client.get("/api/v1/video-factory/tiers")
    assert response.status_code == 200
    tiers = response.json()
    levels = [t["level"] for t in tiers]
    assert levels == ["Essential", "Professional", "Enterprise"]
    assert tiers[0]["qa_layers"] == 2
    assert tiers[2]["qa_layers"] == 4


def test_video_factory_cost_estimate():
    app = create_app()
    client = TestClient(app)
    response = client.post("/api/v1/video-factory/estimate", json={
        "sla": "Professional",
        "complexity_factor": 1.5,
        "ai_compute_cost": 500000,
        "addons": 200000,
    })
    assert response.status_code == 200
    body = response.json()
    assert body["total"] > 0
    assert body["savings_vs_traditional"] is not None
    assert body["currency"] == "IRR"


def test_video_factory_packages_rule():
    app = create_app()
    client = TestClient(app)
    response = client.get("/api/v1/video-factory/packages")
    assert response.status_code == 200
    assert "four outputs" in response.json()["rule"].lower() or "۴ خروجی" in response.json()["rule"]


def test_video_factory_revision_policy():
    app = create_app()
    client = TestClient(app)
    response = client.get("/api/v1/video-factory/revisions/Essential")
    assert response.status_code == 200
    assert response.json()["standard_revisions"] == 1

    missing = client.get("/api/v1/video-factory/revisions/Unknown")
    assert missing.status_code == 404
