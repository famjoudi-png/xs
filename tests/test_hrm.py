"""HRM 5D scoring and tier boundary tests."""

import pytest

from xos_services.hrm.scoring import calculate_5d_score, determine_partnership_tier
from xos_services.contracts_5d import PARTNERSHIP_TIERS


def test_calculate_5d_score_all_perfect():
    score, parts = calculate_5d_score({
        "delivery": 100,
        "collaboration": 100,
        "innovation": 100,
        "knowledge_contribution": 100,
        "growth": 100,
    })
    assert score == 100
    assert [p.weighted for p in parts] == [30.0, 20.0, 15.0, 20.0, 15.0]


def test_calculate_5d_score_rejects_invalid_dimension():
    with pytest.raises(ValueError):
        calculate_5d_score({
            "delivery": -1,
            "collaboration": 20,
            "innovation": 15,
            "knowledge_contribution": 20,
            "growth": 15,
        })


def test_determine_partnership_tier_boundaries():
    assert determine_partnership_tier(59.99).code == "EXPLORER"
    assert determine_partnership_tier(60).code == "CERTIFIED"
    assert determine_partnership_tier(74.99).code == "CERTIFIED"
    assert determine_partnership_tier(75).code == "PREFERRED"
    assert determine_partnership_tier(84.99).code == "PREFERRED"
    assert determine_partnership_tier(85).code == "ELITE"
    assert determine_partnership_tier(94.99).code == "ELITE"
    assert determine_partnership_tier(95).code == "STRATEGIC"
