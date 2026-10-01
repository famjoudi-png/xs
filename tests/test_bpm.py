"""BPM gate verification tests."""

from fastapi.testclient import TestClient

from main import create_app


def test_bpm_gate_sequence_and_qa_floor():
    app = create_app()
    client = TestClient(app)

    created = client.post("/api/v1/bpm/projects", json={
        "name": "Contract Test Project",
        "client_id": "CL-TEST-001",
        "hub": "X Studio",
        "service_level": "pro",
    })
    assert created.status_code == 201
    project_id = created.json()["id"]

    skipped = client.post(
        f"/api/v1/bpm/projects/{project_id}/gates/2/verify",
        json={"decision": "approved", "approver": "AGT-STRAT-001"},
    )
    assert skipped.status_code == 409

    first = client.post(
        f"/api/v1/bpm/projects/{project_id}/gates/1/verify",
        json={"decision": "approved", "approver": "AGT-SALES-001"},
    )
    assert first.status_code == 201
    assert first.json()["current_gate"] == 2

    for gate in range(2, 8):
        ok = client.post(
            f"/api/v1/bpm/projects/{project_id}/gates/{gate}/verify",
            json={"decision": "approved", "approver": f"AGT-GATE-{gate:02d}"},
        )
        assert ok.status_code == 201, f"gate {gate} should advance sequentially"

    missing_qa = client.post(
        f"/api/v1/bpm/projects/{project_id}/gates/8/verify",
        json={"decision": "approved", "approver": "AGT-QA-001"},
    )
    assert missing_qa.status_code == 400

    low_qa = client.post(
        f"/api/v1/bpm/projects/{project_id}/gates/8/verify",
        json={
            "decision": "approved",
            "approver": "AGT-QA-001",
            "qa_scores": {
                "technical": 70,
                "creative": 70,
                "brand": 70,
                "business": 70,
            },
        },
    )
    assert low_qa.status_code == 400

    passing = client.post(
        f"/api/v1/bpm/projects/{project_id}/gates/8/verify",
        json={
            "decision": "approved",
            "approver": "AGT-QA-001",
            "qa_scores": {
                "technical": 90,
                "creative": 90,
                "brand": 90,
                "business": 90,
            },
        },
    )
    assert passing.status_code == 201
    assert passing.json()["qa"]["score"] == 90
    assert passing.json()["current_gate"] == 9


def test_bpm_get_project_includes_gate_history():
    app = create_app()
    client = TestClient(app)

    project_id = client.post("/api/v1/bpm/projects", json={
        "name": "History Test Project",
        "hub": "X Studio",
    }).json()["id"]

    client.post(
        f"/api/v1/bpm/projects/{project_id}/gates/1/verify",
        json={"decision": "approved", "approver": "AGT-SALES-001"},
    )

    fetched = client.get(f"/api/v1/bpm/projects/{project_id}")
    assert fetched.status_code == 200
    assert len(fetched.json()["gate_history"]) == 1
