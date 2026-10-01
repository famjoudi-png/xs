"""Contract checks for the X OS architecture contract files."""

from xos_services.contracts_5d import FIVE_D_WEIGHT_PERCENT, PARTNERSHIP_TIERS
from xos_services.contracts_ids import METADATA_SCHEMA, RAG_PIPELINE
from xos_services.contracts_qa import STAGE_GATES, compute_qa_score
from xos_services.contracts_workflow import XOS_WORKFLOW


def test_five_d_weights_and_tiers_contract():
    assert sum(FIVE_D_WEIGHT_PERCENT.values()) == 100
    assert [t["code"] for t in PARTNERSHIP_TIERS] == [
        "EXPLORER", "CERTIFIED", "PREFERRED", "ELITE", "STRATEGIC"
    ]
    assert PARTNERSHIP_TIERS[0]["minScore"] == 0
    assert PARTNERSHIP_TIERS[-1]["maxScore"] == 100


def test_qa_contract_and_gate_count():
    assert len(STAGE_GATES) == 10
    assert compute_qa_score({"technical": 100, "creative": 100, "brand": 100, "business": 100})["score"] == 100
    assert compute_qa_score({"technical": 80, "creative": 80, "brand": 80, "business": 80})["passed"] is True


def test_metadata_and_rag_contracts():
    assert METADATA_SCHEMA["metadataKeys"] == [
        "operational_metadata", "knowledge_metadata", "contextual_metadata", "governance_metadata"
    ]
    assert len(RAG_PIPELINE["steps"]) == 6
    assert RAG_PIPELINE["vectorStore"]["embeddingModel"] == "Xenova/bge-m3"


def test_lifecycle_contract():
    assert XOS_WORKFLOW["cycleLength"] == 14
    assert [p["phase"] for p in XOS_WORKFLOW["phases"]] == list(range(14))
    assert XOS_WORKFLOW["phases"][13]["nameEn"] == "Knowledge Capture & Evolution"
