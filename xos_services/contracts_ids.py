"""Universal ID standards, 4-layer METADATA_SCHEMA, RAG pipeline and the
FASTAPI_ORCHESTRATOR interface contract — transcribed 1:1 from
web/server/xosArchitecture.js (ID_STANDARDS / UNIVERSAL_ID_GENERATOR /
METADATA_SCHEMA / RAG_PIPELINE / FASTAPI_ORCHESTRATOR).
"""

import re

# ---------------------------------------------------------------------------
# Universal ID — SX-[Type]-[Domain]-[Year]-[ID] (legacy form omits [Year]).
# ---------------------------------------------------------------------------

ID_STANDARDS = {
    "nameEn": "Universal ID Standards",
    "nameFa": "شناسه یکتای سازمانی X OS",
    "formula": "SX-[Type]-[Domain]-[Year]-[ID]",
    "types": [
        {"code": "SOP", "nameFa": "رویه عملیاتی استاندارد"},
        {"code": "PRM", "nameFa": "پرامپت ثبت‌شده در بانک دانش"},
        {"code": "AGT", "nameFa": "عامل هوشمند"},
        {"code": "AST", "nameFa": "دارایی خروجی (تصویر/ویدیو/سند)"},
        {"code": "PRJ", "nameFa": "پروژه"},
    ],
    "domains": [
        {"code": "SLS", "nameFa": "فروش و دیسکاوری"},
        {"code": "STR", "nameFa": "استراتژی و برند"},
        {"code": "CRE", "nameFa": "خلاقیت"},
        {"code": "PRD", "nameFa": "تولید"},
        {"code": "PROP", "nameFa": "پروپوزال"},
        {"code": "QA", "nameFa": "تضمین کیفیت"},
        {"code": "KNO", "nameFa": "دانش و تکامل"},
        {"code": "AI", "nameFa": "هوش مصنوعی"},
        {"code": "IMG", "nameFa": "دارایی تصویری"},
        {"code": "VID", "nameFa": "دارایی ویدیویی"},
    ],
    "examples": ["SX-SOP-AI-008", "SX-PRM-STR-0021", "SX-AGT-PROP-001", "SX-AST-IMG-00041"],
    "legacyNote": "نمونه‌های سند منبع بخش [Year] را ندارند؛ generateXosId با includeYear:false دقیقاً همان قالب legacy را تولید می‌کند.",
}

UNIVERSAL_ID_GENERATOR = {
    "docId": "SX-XOS-UNIVERSAL-ID-GENERATOR-v1.0",
    "nameEn": "Universal ID Generator (SQL + JS parity)",
    "nameFa": "مولّد شناسه یکتای سازمانی — هم‌سان SQL و JavaScript",
    "formula": "SX-[Type]-[Domain]-[Year]-[ID]",
    "legacyFormula": "SX-[Type]-[Domain]-[ID]",
    "types": ["SOP", "PRM", "AGT", "AST", "PRJ", "CL"],
    "padRules": {"SOP": 3, "PRM": 4, "AGT": 3, "AST": 5, "default": 5},
    "validationRegex": r"^SX-(SOP|PRM|AGT|AST|PRJ|CL)-[A-Z0-9]{1,8}-(\d{4}-)?\d{3,5}$",
    "examples": ["SX-AST-IMG-00041", "SX-PRM-STR-0021", "SX-SOP-AI-008"],
}

_ID_REGEX = re.compile(r"^SX-([A-Z]{2,4})-([A-Z0-9]{1,8})-(?:(\d{4})-)?(\d{3,5})$")


def generate_xos_id(type_: str, domain: str, seq: int,
                    include_year: bool = True, pad: int | None = None,
                    year: int | None = None) -> str:
    """Port of generateXosId(type, domain, seq, options) — JS parity."""
    import datetime as _dt

    t = str(type_ or "").upper()
    d = str(domain or "").upper()
    if not t or not d:
        raise ValueError("نوع (Type) و دامنه (Domain) برای تولید شناسه الزامی است.")
    if not isinstance(seq, int) or isinstance(seq, bool) or seq < 0:
        raise ValueError("شماره شناسه (seq) باید عدد صحیح نامنفی باشد.")
    pad = pad if isinstance(pad, int) and pad > 0 else UNIVERSAL_ID_GENERATOR["padRules"].get(t, 5)
    id_part = str(seq).zfill(pad)
    segments = ["SX", t, d]
    if include_year:
        segments.append(str(year if year is not None else _dt.date.today().year))
    segments.append(id_part)
    return "-".join(segments)


def validate_xos_id(identifier: str) -> dict:
    """Port of validateXosId(id) — returns {valid, parts?, reason?} (JS parity)."""
    value = str(identifier or "").strip().upper()
    m = _ID_REGEX.match(value)
    if not m:
        return {"valid": False,
                "reason": "قالب شناسه با SX-[Type]-[Domain]-[Year]-[ID] یا قالب legacy مطابقت ندارد."}
    type_, domain, year, seq = m.group(1), m.group(2), m.group(3), m.group(4)
    if type_ not in UNIVERSAL_ID_GENERATOR["types"]:
        return {"valid": False, "reason": f"نوع (Type) ناشناخته: {type_}"}
    pad = UNIVERSAL_ID_GENERATOR["padRules"].get(type_, UNIVERSAL_ID_GENERATOR["padRules"]["default"])
    if len(seq) != pad and len(seq.lstrip("0")) > pad:
        return {"valid": False, "reason": f"طول شناسه برای نوع {type_} باید {pad} رقم باشد."}
    return {"valid": True, "parts": {"type": type_, "domain": domain, "year": year or None, "seq": seq}}


# ---------------------------------------------------------------------------
# METADATA_SCHEMA — the 4 metadata layers every captured record must carry.
# ---------------------------------------------------------------------------

METADATA_SCHEMA = {
    "nameEn": "X OS Enterprise Metadata Schema",
    "nameFa": "معماری متادیتای ۴گانه سازمانی",
    "purpose": "بردارگذاری هر فایل با ۴ دسته متادیتا جهت بازیابی معنایی بدون توهم در RAG",
    "vectorDb": {
        "engine": "Chroma",
        "collection": "xstudio_knowledge",
        "embeddingModel": "Xenova/bge-m3",
        "note": "مقادیر از web/server/config.js (زیرساخت واقعی RAG مخزن) برداشته شده است.",
    },
    "vectorDbIntegrationExample": {
        "operational_metadata": {
            "asset_id": "SX-PRM-STR-0021", "project_id": "PRJ-2026-054",
            "client_id": "CL-2026-001", "creator_agent": "AGT-PROPOSAL-001",
            "created_date": "2026-09-19", "version": "v1.0",
        },
        "knowledge_metadata": {
            "related_sop_id": "SOP-018",
            "prompt_formula": "Subject + Environment + Action + Camera/Lens + Lighting/Mood + Style/Model",
            "lessons_learned_id": "LL-2026-012", "reusability_score": 0.92,
        },
        "contextual_metadata": {
            "business_goal": "Lead Generation & Premium Positioning",
            "target_platform": "Instagram / LinkedIn", "ai_model": "ChatGPT / Midjourney v6.0",
            "funnel_layer": "Trust & Conversion",
        },
        "governance_metadata": {
            "confidentiality_level": "Confidential", "qa_score": 94, "qa_status": "X Gold",
            "ai_generated_flag": True, "approval_status": "Approved",
        },
    },
    "categories": [
        {"key": "operational", "nameFa": "متادیتای اجرایی", "nameEn": "Operational Metadata",
         "dbFields": ["Asset ID", "Title", "Description", "Owner", "Creator", "Created Date",
                      "Updated Date", "Version", "Status", "File Format", "Resolution"],
         "backendUsage": "مدیریت فایل‌ها، کنترل نسخه (Version Control) و جست‌وجوی ساختاریافته"},
        {"key": "knowledge", "nameFa": "متادیتای دانشی", "nameEn": "Knowledge Metadata",
         "dbFields": ["Related SOP ID", "Related Prompt ID", "Lessons Learned ID",
                      "Reusability Score", "Knowledge Score"],
         "backendUsage": "اتصال دارایی به گراف دانش، ارزیابی میزان بازاستفاده و تغذیه RAG"},
        {"key": "contextual", "nameFa": "متادیتای زمینه‌ای", "nameEn": "Contextual Metadata",
         "dbFields": ["Business Goal", "Target Audience", "Target Platform", "AI Model",
                      "Seed", "Temperature", "Prompt Text"],
         "backendUsage": "بازتولید دقیق دارایی‌ها، تحلیل پارامترهای AI و درک بافت پروژه توسط ایجنت‌ها"},
        {"key": "governance", "nameFa": "متادیتای حاکمیتی", "nameEn": "Governance Metadata",
         "dbFields": ["Confidentiality Level (Public/Internal/Confidential/Restricted)",
                      "License", "QA Score", "Approval Status", "AI Generated Flag"],
         "backendUsage": "ممیزی سطح دسترسی، کنترل محرمانگی، ممیزی حقوقی و ارزیابی کیفی"},
    ],
    "metadataKeys": ["operational_metadata", "knowledge_metadata",
                     "contextual_metadata", "governance_metadata"],
}

"""RAG pipeline + FastAPI orchestrator contract (5 interfaces)."""

RAG_PIPELINE = {
    "docId": "SX-XOS-RAG-PIPELINE-v1.0",
    "nameEn": "Knowledge Retrieval (RAG) Pipeline",
    "nameFa": "لوله بازیابی دانش برای پاسخ‌های بومی X OS",
    "vectorStore": {
        "production": "pgvector (افزونه PostgreSQL / Supabase)",
        "repository": "Chroma — collection: xstudio_knowledge (مقدار web/server/config.js)",
        "embeddingModel": "Xenova/bge-m3",
        "dimensions": 1024,
    },
    "steps": [
        {"order": 1, "key": "ingest", "nameEn": "Raw Files / Text",
         "nameFa": "ورود اسناد خام (SOP، Prompt، گزارش، درس‌آموخته)"},
        {"order": 2, "key": "chunking", "nameEn": "Chunking & Metadata",
         "nameFa": "خردسازی استاندارد و افزودن متادیتای ۴گانه (operational / knowledge / contextual / governance)"},
        {"order": 3, "key": "embed", "nameEn": "Embeddings",
         "nameFa": "بردارسازی با مدل bge-m3"},
        {"order": 4, "key": "store", "nameEn": "Vector DB",
         "nameFa": "ذخیره بردار + متادیتا در پایگاه برداری"},
        {"order": 5, "key": "retrieve", "nameEn": "RAG Engine Retrieval",
         "nameFa": "بازیابی معنایی بر اساس پرسش کاربر/ایجنت"},
        {"order": 6, "key": "generate", "nameEn": "AI Agents / User",
         "nameFa": "پاسخ‌دهی استنادی به عامل‌های هوشمند یا کاربر"},
    ],
    "chunkingPolicy": "تمامی اسناد، رویه‌های SOP، پرامپت‌ها و گزارش‌های دیسکاوری به قطعات متنی استاندارد خرد می‌شوند.",
    "guardrail": "پاسخ بدون هواینده‌سازی؛ هر ادعا باید به رکورد بازیابی‌شده از Vector DB استناد دهد.",
    "feedsAgents": ["AGT-QA-001", "AGT-PROP-001", "AGT-KNOW-001"],
}

FASTAPI_ORCHESTRATOR = {
    "docId": "SX-XOS-FASTAPI-ORCHESTRATOR-v1.0",
    "nameEn": "FastAPI AI Orchestrator Service",
    "nameFa": "سرویس اورکستراسیون FastAPI لایه هوش X OS",
    "role": "واسط سبک و ناهمگام بین X OS (Express) و مدل‌های AI: صف‌بندی نوبت‌ها، فراخوانی Embedding/Generation، بازگشت نتایج با ارجاع شناسه یکتا.",
    "framework": {"name": "FastAPI", "language": "Python 3.11+", "server": "Uvicorn", "containers": "Docker"},
    "interfaces": [
        {"method": "POST", "path": "/ai/embed", "nameFa": "بردارسازی دسته‌ای اسناد خردشده", "auth": "Service JWT"},
        {"method": "POST", "path": "/ai/generate", "nameFa": "تولید خروجی (تصویر/متن/کپشن) در صف", "auth": "Service JWT + Redis Queue"},
        {"method": "POST", "path": "/ai/rag/query", "nameFa": "پرسش-و-پاسخ استنادی روی Vector DB", "auth": "Service JWT"},
        {"method": "GET", "path": "/ai/jobs/{id}", "nameFa": "وضعیت نوبت اجرا", "auth": "Service JWT"},
        {"method": "GET", "path": "/health", "nameFa": "سلامت سرویس", "auth": "—"},
    ],
    "bindings": {
        "queue": "Redis (Pub/Sub) — نوبت‌دهی نسل محتوا",
        "rdbms": "PostgreSQL + Supabase — احراز هویت و داده ساختاریافته",
        "vectorDb": "pgvector / Chroma — بازیابی دانش",
        "objectStorage": "Cloud Object Storage — آرشیو دارایی‌های خام و Master",
        "gateway": "Cloudflare + JWT + TLS — ورودی امن",
    },
    "orchestrationPattern": "Express (سیاست‌گذاری دامنه) → Redis Queue → FastAPI (اجرا) → callback با Universal ID → Gate/QA طبق STAGE_GATES",
    "maturityTags": {"mvp": "MVP-NOW: صف تولید + فراخوانی Embedding",
                     "phase2": "PHASE-2: عامل‌های نیمه‌خودکار",
                     "phase3": "PHASE-3: اورکستراسیون چندعاملی"},
}

# SX-DOS document classification and universal ID contract.
SX_DOC_CLASSIFICATION = ["L1", "L2", "L3", "L4", "L5"]
SX_DOC_ID_PATTERN = r"^(?:SX-)?[A-Z]+-[\w]+-\d{4,}(_v\d+)?$"


