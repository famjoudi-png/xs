"""Knowledge capture and chunking tests."""

from fastapi.testclient import TestClient

from main import create_app


def test_knowledge_capture_stores_four_layer_metadata():
    app = create_app()
    client = TestClient(app)

    content = " ".join([f"chunk {i} " * 80 for i in range(8)])
    response = client.post("/api/v1/knowledge/capture", json={
        "title": "Test Knowledge Capture",
        "content": content,
        "source_type": "sop",
        "source_ref": "SOP-TEST-001",
        "metadata": {
            "operational": {
                "asset_id": "SX-TEST-001",
                "project_id": "PRJ-TEST-001",
                "client_id": "CL-TEST-001",
                "creator_agent": "AGT-KNOW-001",
                "created_date": "2026-09-24",
                "version": "v1.0",
            },
            "knowledge": {
                "related_sop_id": "SOP-TEST-001",
                "related_prompt_id": "PROMPT-TEST-001",
                "prompt_formula": "Subject + Environment + Action + Camera/Lens + Lighting/Mood + Style/Model",
                "lessons_learned_id": "LL-TEST-001",
                "reusability_score": 0.92,
            },
            "contextual": {
                "business_goal": "Knowledge Capture Test",
                "target_audience": "X Studio team",
                "target_platform": "Internal",
                "ai_model": "Xenova/bge-m3",
                "funnel_layer": "Knowledge",
                "prompt_text": "Example prompt text",
            },
            "governance": {
                "confidentiality_level": "Internal",
                "license": "Internal Use Only",
                "qa_score": 94,
                "approval_status": "Pending",
                "ai_generated_flag": True,
            },
        },
    })

    assert response.status_code == 201
    body = response.json()
    assert body["rag_step"] == "awaiting_embed"
    assert body["embedding_model"] == "Xenova/bge-m3"
    assert body["embedding_dimensions"] == 1024
    assert body["chunk_count"] == len(body["chunks"])
    assert body["metadata"]["governance"]["qa_score"] == 94

    record = client.get(f"/api/v1/knowledge/records/{body['id']}")
    assert record.status_code == 200
    assert record.json()["chunk_count"] == body["chunk_count"]


def test_knowledge_capture_accepts_sx_dos_ids():
    app = create_app()
    client = TestClient(app)

    ok = client.post("/api/v1/knowledge/capture", json={
        "title": "SX-DOS Asset Test",
        "content": "مستند استاندارد تولید ویدئو با شناسه یکتا و طبقه‌بندی SX-DOS برای RAG.",
        "source_type": "sop",
        "metadata": {
            "operational": {"sx_id": "AST-VID-00041_v02"},
            "governance": {"sx_classification": "L5"},
        },
    })
    assert ok.status_code == 201
    assert ok.json()["metadata"]["operational"]["sx_id"] == "AST-VID-00041_v02"

    bad = client.post("/api/v1/knowledge/capture", json={
        "title": "Invalid SX-DOS Asset",
        "content": "این مقدار باید به‌عنوان شناسه نامعتبر رد شود و خطای ۴۲۲ برگردد.",
        "source_type": "sop",
        "metadata": {"operational": {"sx_id": "not-a-valid-id"}},
    })
    assert bad.status_code == 422
