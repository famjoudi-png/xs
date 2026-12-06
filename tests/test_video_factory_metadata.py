"""Metadata & Tags Expansion Contract (MTE v1) tests.

Covers the field registry, the pre-fill rules, the tag taxonomy, the
Decision-Engine gate (the five questions of ``Scripts/COS.md``) and the three
new HTTP endpoints of the Content Factory.
"""

import json
from pathlib import Path

import pytest
from fastapi.testclient import TestClient

from main import create_app
from xos_services.video_factory import metadata as m

REPO_ROOT = Path(__file__).resolve().parents[1]
TS_SCHEMA_COPY = REPO_ROOT / "ai-studio-web" / "src" / "lib" / "content" / "metadataSchema.json"


# ---------------------------------------------------------------------------
# Registry integrity
# ---------------------------------------------------------------------------

def test_registry_is_consistent():
    keys = [f.key for f in m.METADATA_FIELDS]
    assert len(keys) == len(set(keys)), "field keys must be unique"
    groups = {g["key"] for g in m.FIELD_GROUPS}
    for field in m.METADATA_FIELDS:
        assert field.group in groups, f"{field.key} has an unknown group"
        assert field.cos_layer in m.COS_LAYERS, f"{field.key} has an unknown COS layer"
        if field.required:
            assert not m._is_empty(field.default), f"{field.key} is required but has no default"
        if field.locked:
            assert not field.editable, f"{field.key} is locked but editable"
        if field.type == "select":
            assert field.choices, f"{field.key} is a select without choices"


def test_contract_covers_the_cos_layers_and_the_decision_questions():
    schema = m.metadata_schema()
    assert schema["version"] == m.CONTRACT_VERSION
    assert len(schema["fields"]) == len(m.METADATA_FIELDS)
    assert len(schema["decision_questions"]) == 5
    assert {q["key"] for q in schema["decision_questions"]} == {
        "correct", "useful", "sustainable", "aligned", "learning"}
    assert schema["counts"]["required"] > 0
    assert schema["counts"]["optional"] > 0
    assert schema["counts"]["locked"] > 0
    assert len(schema["workflow"]) == 7
    assert schema["workflow"][0]["key"] == "contract"
    assert schema["workflow"][-1]["key"] == "learn"


# ---------------------------------------------------------------------------
# Pre-fill rules
# ---------------------------------------------------------------------------

def test_prefill_prefers_context_over_default():
    context = m.build_context(
        run={"id": "run_test", "keywords": ["مولانا غزل", "رومی"]},
        content={"title_suggested": "عشق در نگاه مولانا"},
    )
    result = m.prefill_metadata(context)
    assert result["values"]["title"] == "عشق در نگاه مولانا"
    assert result["sources"]["title"] == "content.title_suggested"
    assert result["values"]["content_theme"] == "مولانا غزل"
    assert result["sources"]["content_theme"] == "run.keywords[0]"
    # a field without context falls back to its declared default
    assert result["values"]["source_corpus"] == "دیوان شمس"
    assert result["sources"]["source_corpus"] == "default"


def test_prefill_protects_locked_fields_and_reports_unknown_keys():
    result = m.prefill_metadata(
        m.build_context(),
        overrides={"brand_name": "hack", "not_a_field": "x", "target_audience": "مخاطب نو"},
    )
    assert result["values"]["brand_name"] == "XStudio-AntiGravity"
    assert result["values"]["target_audience"] == "مخاطب نو"
    assert result["sources"]["target_audience"] == "operator"
    assert len(result["warnings"]) == 2


# ---------------------------------------------------------------------------
# Tag taxonomy
# ---------------------------------------------------------------------------

def test_tags_keep_locked_brand_tags_and_are_deduplicated():
    merged = m.merge_tags(["#مولانا", "مولانا", "  غزل  ", "تگ تازه"], m.default_tags())
    assert merged.count("مولانا") == 1
    assert "غزل" in merged
    assert not any(tag.startswith("#") for tag in merged)
    for locked in m.locked_tags():
        assert locked in merged


def test_tag_list_is_capped_at_the_youtube_limit():
    many = [f"تگ-{i}" for i in range(40)]
    merged = m.merge_tags(many)
    assert len(merged) == m.TAG_TAXONOMY["rules"]["maxTags"]


def test_validation_flags_too_few_tags():
    report = m.validate_metadata(
        {f.key: f.default for f in m.METADATA_FIELDS if f.key != "description"},
        ["مولانا"],
    )
    assert not report["ok"]
    assert any(error["field"] == "tags" for error in report["errors"])
    assert report["gate"]["status"] == "rejected"


# ---------------------------------------------------------------------------
# Decision Engine gate
# ---------------------------------------------------------------------------

def test_gate_answers_the_five_questions_and_approves_a_complete_profile():
    context = m.build_context(
        run={"id": "run_test", "keywords": ["مولانا غزل"]},
        content={
            "title_suggested": "عشق در نگاه مولانا",
            "verse": ["بمیرید بمیرید در این عشق بمیرید"],
            "verse_reference": "دیوان شمس، غزل ۶۳۶",
        },
    )
    profile = m.resolve_profile(context)
    gate = profile["validation"]["gate"]
    assert [q["key"] for q in gate["questions"]] == [
        "correct", "useful", "sustainable", "aligned", "learning"]
    assert gate["status"] == "approved"
    assert gate["score"] >= 0.8
    assert profile["values"]["qa_score"] == gate["score"]
    assert profile["values"]["end_card_slogan"] == "بمیرید بمیرید در این عشق بمیرید"
    assert "منبع شعر" in profile["values"]["description"]


def test_gate_rejects_an_empty_required_field():
    context = m.build_context()
    profile = m.resolve_profile(context, overrides={"target_audience": ""})
    assert not profile["validation"]["ok"]
    assert profile["validation"]["gate"]["status"] == "rejected"
    assert any(error["field"] == "target_audience"
               for error in profile["validation"]["errors"])


def test_profile_maps_onto_the_knowledge_store_buckets():
    from xos_services.knowledge.schemas import FourLayerMetadata

    profile = m.resolve_profile(m.build_context(run={"id": "run_test"}))
    buckets = m.profile_to_buckets(profile)
    assert set(buckets) == {"operational", "knowledge", "contextual", "governance"}
    assert buckets["operational"]["project_id"] == "run_test"
    assert buckets["contextual"]["target_platform"] == "youtube"
    # the Knowledge Store contract forbids unknown keys in every bucket
    validated = FourLayerMetadata(**buckets)
    assert validated.governance.qa_score is not None
    assert validated.governance.approval_status in {"Pending", "Approved", "Rejected"}
    assert validated.contextual.target_audience


def test_publish_is_blocked_until_the_metadata_decision_gate_is_approved(tmp_path, monkeypatch):
    from xos_services.video_factory.engine import PipelineEngine, StageFailure

    engine = PipelineEngine(tmp_path)
    engine.runs["run_gate"] = {
        "metadata_profile": {"validation": {"gate": {"status": "pending"}}},
    }
    monkeypatch.setattr(
        engine, "_agent",
        lambda _script: pytest.fail("publish must not start before metadata approval"),
    )
    with pytest.raises(StageFailure, match="metadata decision gate"):
        engine._stage_publish({"run_id": "run_gate", "content_id": "script:gate"})


# ---------------------------------------------------------------------------
# HTTP surface
# ---------------------------------------------------------------------------

def test_metadata_schema_endpoint():
    client = TestClient(create_app())
    response = client.get("/api/v1/video-factory/metadata-schema")
    assert response.status_code == 200
    body = response.json()
    assert body["version"] == m.CONTRACT_VERSION
    assert len(body["fields"]) == len(m.METADATA_FIELDS)
    assert body["tags"]["groups"]


def test_metadata_prefill_endpoint():
    client = TestClient(create_app())
    response = client.post("/api/v1/video-factory/metadata/prefill", json={
        "keywords": ["مولانا غزل"],
        "run_id": "run_api",
        "content": {"title_suggested": "غزل آفتاب"},
        "overrides": {"target_audience": "مخاطب API"},
    })
    assert response.status_code == 200
    body = response.json()
    assert body["values"]["title"] == "غزل آفتاب"
    assert body["values"]["target_audience"] == "مخاطب API"
    assert body["values"]["run_id"] == "run_api"
    assert body["tags"]
    assert body["validation"]["gate"]["questions"]


def test_metadata_validate_endpoint():
    client = TestClient(create_app())
    response = client.post("/api/v1/video-factory/metadata/validate", json={
        "values": {},
        "tags": [],
    })
    assert response.status_code == 200
    body = response.json()
    assert not body["ok"]
    assert body["gate"]["status"] == "rejected"
    assert len(body["gate"]["questions"]) == 5


def test_run_metadata_endpoint_and_run_profile():
    from xos_services.video_factory.engine import get_engine

    client = TestClient(create_app())
    missing = client.get("/api/v1/video-factory/runs/run_unknown/metadata")
    assert missing.status_code == 404

    engine = get_engine()
    original_execute = engine._execute
    engine._execute = lambda *args, **kwargs: None   # no real pipeline in tests
    try:
        created = client.post("/api/v1/video-factory/runs", json={
            "keywords": ["مولانا غزل"],
            "style": "شعر و غزل",
            "source": "mock",
            "metadata": {"target_audience": "مخاطب اجرا", "brand_name": "hack"},
            "tags": ["تگ-ویژه"],
        })
    finally:
        engine._execute = original_execute

    assert created.status_code == 201
    body = created.json()
    profile = body["metadata_profile"]
    assert profile is not None
    assert profile["values"]["target_audience"] == "مخاطب اجرا"
    assert profile["values"]["brand_name"] == "XStudio-AntiGravity"
    assert "تگ-ویژه" in profile["tags"]

    fetched = client.get(f"/api/v1/video-factory/runs/{body['id']}/metadata")
    assert fetched.status_code == 200
    assert fetched.json()["values"]["target_audience"] == "مخاطب اجرا"


def test_metadata_capture_round_trip_into_the_knowledge_store():
    client = TestClient(create_app())
    profile = m.resolve_profile(m.build_context(run={"id": "run_capture"}))
    response = client.post("/api/v1/knowledge/capture", json={
        "title": "متادیتای کارخانه محتوا: run_capture",
        "content": json.dumps(profile, ensure_ascii=False, indent=2),
        "source_type": "report",
        "source_ref": "metadata:run_capture",
        "metadata": m.profile_to_buckets(profile),
    })
    assert response.status_code == 201, response.text
    body = response.json()
    assert body["id"]
    assert body["metadata"]["governance"]["ai_generated_flag"] is True


# ---------------------------------------------------------------------------
# The generated copy shipped with the Next.js app
# ---------------------------------------------------------------------------

def test_nextjs_schema_copy_matches_the_canonical_contract():
    if not TS_SCHEMA_COPY.exists():
        raise AssertionError(
            "ai-studio-web/src/lib/content/metadataSchema.json is missing — "
            "regenerate it with: python xos_services/video_factory/metadata.py "
            "--export ai-studio-web/src/lib/content/metadataSchema.json")
    expected = m.metadata_schema()
    expected.pop("generated_at", None)
    actual = json.loads(TS_SCHEMA_COPY.read_text(encoding="utf-8"))
    assert actual == expected

