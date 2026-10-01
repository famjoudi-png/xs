"""QA Scorecard + Stage Gates — mirrors web/server/xosArchitecture.js
(QA_FRAMEWORK / STAGE_GATES / computeQaScore) so the FastAPI stack and
the Node stack stay byte-for-byte in lockstep on scoring semantics."""

QA_WEIGHTS = {
    "technical": 0.25,
    "creative": 0.30,
    "brand": 0.25,
    "business": 0.20,
}

QA_FRAMEWORK = {
    "nameEn": "X OS 4-Layer QA Scorecard",
    "nameFa": "نظام کنترل کیفیت ۴ لایه‌ای X OS",
    "sop": "SOP-019",
    "ownerAgent": "AGT-QA-001",
    "formula": "Final QA Score = (Technical × 0.25) + (Creative × 0.30) + (Brand × 0.25) + (Business × 0.20)",
    "passThreshold": 80,
    "layers": [
        {
            "key": "technical", "nameFa": "فنی", "nameEn": "Technical", "weight": 0.25,
            "criteria": ["Resolution", "Frame rate", "Audio loudness (-16 LUFS)", "Color profile",
                         "Aspect ratio compliance",
                         "AI Artifacts Check: zero anatomy distortions, zero text glitches, zero unwanted flicker"],
        },
        {
            "key": "creative", "nameFa": "خلاق", "nameEn": "Creative", "weight": 0.30,
            "criteria": ["Hook strength (first 3 seconds)", "Narrative arc", "Visual composition",
                         "Camera movement", "Rhythm/Pacing"],
        },
        {
            "key": "brand", "nameFa": "برند", "nameEn": "Brand", "weight": 0.25,
            "criteria": ["Color palette (70/20/10 rule)", "Typography", "Logo usage", "Tone of voice"],
        },
        {
            "key": "business", "nameFa": "کسب‌وکار", "nameEn": "Business", "weight": 0.20,
            "criteria": ["Alignment with Project Brief", "Clear Call to Action (CTA)",
                         "Suitability for target persona and platform"],
        },
    ],
    "bands": [
        {"min": 95, "max": 100, "code": "X_PLATINUM", "nameFa": "X Platinum — خروجی شاهکار",
         "action": "تبدیل به کیس‌استادی مرجع و ثبت در بانک دانش", "decisionEn": "PASS",
         "routing": "Auto-route to Asset Library for Case Study conversion"},
        {"min": 90, "max": 94.99, "code": "X_GOLD", "nameFa": "X Gold — کیفیت عالی",
         "action": "آماده تحویل مستقیم به مشتری", "decisionEn": "PASS",
         "routing": "Approve for Client Review"},
        {"min": 80, "max": 89.99, "code": "X_STANDARD", "nameFa": "X Standard — کیفیت استاندارد",
         "action": "تحویل با اعمال اصلاحات جزئی", "decisionEn": "PASS WITH REVISION",
         "routing": "Issue minor revision tickets to Editor/Designer"},
        {"min": 0, "max": 79.99, "code": "REJECTED", "nameFa": "Rejected — عدم عبور از فیلتر کیفیت",
         "action": "بازگشت اجباری به فاز تولید", "decisionEn": "REJECT",
         "routing": "Halt workflow, issue mandatory rewrite/regenerate order to Production Agent"},
    ],
    "auditOutputSchema": [
        "Asset_ID & Project_ID",
        "Sub-scores for Technical, Creative, Brand, Business",
        "Final_Score & Decision_Status (Platinum / Gold / Standard / Rejected)",
        "Specific Failure Log (if any) with exact timestamp/frame/line references",
    ],
}

# STAGE_GATES — 10 in-cycle gates (gates 8–10 close QA, client acceptance and knowledge).
STAGE_GATES = [
    {"gate": 1, "code": "GATE-01", "automationLevel": "Human", "nameEn": "Discovery Approval",
     "nameFa": "تأیید دیسکاوری", "criteria": "ثبت کامل بریف و صدور کد موقت",
     "legacyGateRef": "Gate 1 (Discovery Approval)", "ownerAgent": "AGT-SALES-001"},
    {"gate": 2, "code": "GATE-02", "automationLevel": "Hybrid", "nameEn": "Strategy Approval",
     "nameFa": "تأیید استراتژی", "criteria": "تصویب اهداف، قیف محتوا و KPIها",
     "legacyGateRef": "Gate 2 (Strategy Signoff)", "ownerAgent": "AGT-STRAT-001"},
    {"gate": 3, "code": "GATE-03", "automationLevel": "Hybrid", "nameEn": "Creative Approval",
     "nameFa": "تأیید خلاقیت", "criteria": "تأیید کانسپت مرکزی، Moodboard و بریف خلاق",
     "legacyGateRef": "Gate 3 (Creative Concept Gate)", "ownerAgent": "AGT-CREAT-001"},
    {"gate": 4, "code": "GATE-04", "automationLevel": "Hybrid", "nameEn": "Script Approval",
     "nameFa": "تأیید سناریو", "criteria": "تصویب سناریو، استوری‌بورد و Shot List",
     "legacyGateRef": "Gate 4 (Pre-Production Readiness)", "ownerAgent": "AGT-CREAT-001"},
    {"gate": 5, "code": "GATE-05", "automationLevel": "AI Assisted", "nameEn": "Production Ready",
     "nameFa": "آمادگی تولید", "criteria": "بسته‌بندی کامل پرامپت‌ها و آماده‌سازی ابزارهای AI",
     "legacyGateRef": "Gate 5 (Production Wrap)", "ownerAgent": "AGT-PROD-001"},
    {"gate": 6, "code": "GATE-06", "automationLevel": "AI Assisted", "nameEn": "Production Review",
     "nameFa": "بازبینی تولید", "criteria": "تأیید کیفی دارایی‌های خام بصری و صوتی",
     "legacyGateRef": "Gate 6 (Post-Production Polish)", "ownerAgent": "AGT-PROD-001"},
    {"gate": 7, "code": "GATE-07", "automationLevel": "AI Assisted", "nameEn": "Post-Production Review",
     "nameFa": "بازبینی پس‌تولید", "criteria": "تأیید نسخه تدوین‌شده Master",
     "legacyGateRef": "Gate 7 (QA Signoff)", "ownerAgent": "AGT-PROD-001"},
    {"gate": 8, "code": "GATE-08", "automationLevel": "Hybrid", "nameEn": "QA Approval",
     "nameFa": "تأیید تضمین کیفیت", "criteria": "کسب امتیاز بالای ۸۰ در QA Scorecard چهارلایه‌ای",
     "legacyGateRef": "Gate 8 (Client Acceptance)", "ownerAgent": "AGT-QA-001"},
    {"gate": 9, "code": "GATE-09", "automationLevel": "Human", "nameEn": "Client Approval",
     "nameFa": "تأیید مشتری", "criteria": "اخذ تأییدیه نهایی کلاینت روی فایل‌ها",
     "legacyGateRef": None, "ownerAgent": None},
    {"gate": 10, "code": "GATE-10", "automationLevel": "Hybrid", "nameEn": "Knowledge Approval",
     "nameFa": "تأیید دانش",
     "criteria": "ثبت Knowledge Package، ذخیره پرامپت‌ها در Vector DB و بسته شدن رسمی پروژه",
     "legacyGateRef": "Gate 10 (Project Close Gate)", "ownerAgent": "AGT-KNOW-001"},
]

# AUTOMATION_MAP levels referenced by STAGE_GATES.automationLevel (gateLinkage in source).
AUTOMATION_LEVELS = ["human", "ai_assisted", "ai_automated", "hybrid", "system"]


def round2(value: float) -> float:
    """JS Math.round parity for non-negative scores (banker's rounding avoided)."""
    return float(int(value * 100 + 0.5)) / 100


def compute_qa_score(scores: dict) -> dict:
    """4-layer QA score — 1:1 port of computeQaScore() from xosArchitecture.js.

    Raises ValueError with the source's Persian message when a layer is
    missing or outside 0..100 (Node: `throw new Error(...)` → HTTP 400).
    """
    parts: dict = {}
    total = 0.0
    for key, weight in QA_WEIGHTS.items():
        raw = scores.get(key)
        try:
            raw = float(raw)
        except (TypeError, ValueError):
            raw = float("nan")
        if raw != raw or raw < 0 or raw > 100:  # NaN check mirrors Number.isNaN
            raise ValueError(f"امتیاز لایه «{key}» باید عددی بین ۰ تا ۱۰۰ باشد.")
        parts[key] = round2(raw * weight)
        total += parts[key]
    score = round2(total)
    band = next(
        (b for b in QA_FRAMEWORK["bands"] if b["min"] <= score <= b["max"]),
        QA_FRAMEWORK["bands"][-1],
    )
    return {
        "score": score,
        "parts": parts,
        "band": {k: band[k] for k in ("code", "nameFa", "action", "decisionEn", "routing")},
        "passed": score >= QA_FRAMEWORK["passThreshold"],
    }


def get_gate(gate_id: int) -> dict | None:
    """Lookup a STAGE_GATES entry by its 1..10 gate number."""
    return next((g for g in STAGE_GATES if g["gate"] == gate_id), None)

