"""HRM — 5D evaluation scoring logic.

calculate_5d_score / determine_partnership_tier are the two service-level
functions requested by the contract; the router exposes them over HTTP.
"""

from __future__ import annotations

import math

from xos_services.contracts_5d import (
    FIVE_D_DIMENSIONS,
    FIVE_D_FORMULA,
    FIVE_D_WEIGHT_PERCENT,
    PARTNERSHIP_ENTITLEMENTS,
    PARTNERSHIP_MEMBERSHIP_PATH,
    PARTNERSHIP_TIERS,
    TIER_THRESHOLD_PROVENANCE,
)
from xos_services.hrm.schemas import DimensionScore, TierInfo
from xos_services.contracts_qa import round2


def calculate_5d_score(scores: dict[str, float]) -> tuple[float, list[DimensionScore]]:
    """Weighted 5D total (Handbook weights 30/20/15/20/15).

    Mirrors computeQaScore()'s rounding discipline: each weighted part is
    rounded to 2 decimals first, then summed and rounded again — so FastAPI
    and Node produce identical totals for identical inputs.

    Raises ValueError when a dimension is missing or outside 0..100
    (mirrors the Node `throw new Error(...)` → HTTP 400 behaviour).
    """
    parts: list[DimensionScore] = []
    total = 0.0
    for dim in FIVE_D_DIMENSIONS:
        key = dim["key"]
        if key not in scores:
            raise ValueError(f"بُعد «{key}» در ورودی ارزیابی وجود ندارد.")
        try:
            raw = float(scores[key])
        except (TypeError, ValueError):
            raw = float("nan")
        if math.isnan(raw) or raw < 0 or raw > 100:
            raise ValueError(f"امتیاز بُعد «{key}» باید عددی بین ۰ تا ۱۰۰ باشد.")
        weight = FIVE_D_WEIGHT_PERCENT[key]
        weighted = round2(raw * weight / 100)
        total += weighted
        parts.append(DimensionScore(
            order=dim["order"], key=key, nameEn=dim["nameEn"], nameFa=dim["nameFa"],
            weight=weight, raw=round2(raw), weighted=weighted,
        ))
    return round2(total), parts


def determine_partnership_tier(total: float) -> TierInfo:
    """Map a 5D total (0..100) onto the 5-tier partnership ladder.

    Tier names/levels come verbatim from the Partnership Handbook; the
    numeric cutoffs are derived defaults (see TIER_THRESHOLD_PROVENANCE).
    """
    if math.isnan(total):
        raise ValueError("امتیاز کل نمی‌تواند NaN باشد.")
    for tier in PARTNERSHIP_TIERS:
        if tier["minScore"] <= total <= tier["maxScore"]:
            return TierInfo(**tier)
    # totals >100 or with float drift clamp to the top tier
    if total > PARTNERSHIP_TIERS[-1]["maxScore"]:
        return TierInfo(**PARTNERSHIP_TIERS[-1])
    return TierInfo(**PARTNERSHIP_TIERS[0])


def formula() -> str:
    return FIVE_D_FORMULA


def tier_catalog() -> dict:
    return {
        "tiers": [TierInfo(**t) for t in PARTNERSHIP_TIERS],
        "membershipPath": list(PARTNERSHIP_MEMBERSHIP_PATH),
        "entitlements": list(PARTNERSHIP_ENTITLEMENTS),
        "thresholdProvenance": TIER_THRESHOLD_PROVENANCE,
    }
