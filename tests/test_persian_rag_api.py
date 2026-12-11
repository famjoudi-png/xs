"""HTTP contract tests for the Persian RAG (Hezhi) adapter in main.py."""
import sys
import types

from fastapi.testclient import TestClient

from main import create_app


def test_rag_answer_uses_agent_and_returns_path(monkeypatch):
    calls = {}

    def fake_ask(query, history=None):
        calls["query"] = query
        calls["history"] = history
        return "پاسخ آزمایشی هِژی", ["بازیابی انجام شد"]

    monkeypatch.setitem(sys.modules, "agent", types.SimpleNamespace(ask=fake_ask))
    client = TestClient(create_app())
    history = [{"role": "user", "content": "سؤال قبلی"}]
    response = client.post(
        "/api/v1/rag/answer",
        json={"query": "چانکینگ چیه؟", "history": history, "model": "test-agent"},
    )

    assert response.status_code == 200
    body = response.json()
    assert body["answer"] == "پاسخ آزمایشی هِژی"
    assert body["path"] == ["بازیابی انجام شد"]
    assert body["provider"] == "persian-rag"
    assert body["model"] == "test-agent"
    assert calls == {"query": "چانکینگ چیه؟", "history": history}


def test_rag_answer_rejects_empty_query():
    client = TestClient(create_app())
    response = client.post("/api/v1/rag/answer", json={"query": "   "})
    assert response.status_code == 400
    assert response.json()["detail"] == "query is required"


def test_rag_answer_returns_503_when_agent_unavailable(monkeypatch):
    # Importing a module whose sys.modules entry is None raises ImportError.
    monkeypatch.setitem(sys.modules, "agent", None)
    client = TestClient(create_app())
    response = client.post("/api/v1/rag/answer", json={"query": "سلام"})
    assert response.status_code == 503
    assert "dependencies unavailable" in response.json()["detail"]


def test_rag_health_exposes_endpoint_and_index_state():
    client = TestClient(create_app())
    response = client.get("/api/v1/rag/health")
    assert response.status_code == 200
    body = response.json()
    assert body["status"] == "ok"
    assert body["agent"] == "persian-rag"
    assert body["endpoint"] == "/api/v1/rag/answer"
    assert isinstance(body["index_present"], bool)
