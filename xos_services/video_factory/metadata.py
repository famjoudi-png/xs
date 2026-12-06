"""Metadata & Tags Expansion Contract (MTE v1) — X Studio Content Factory.

Governing documents
-------------------
* ``Scripts/COS.md`` — Studio X v12 (Conscious Organization OS): the seven
  layers (Purpose → Values → Identity → Knowledge → Intelligence → Operations
  → Learning), the three permanent flows (Work / Knowledge / Intelligence),
  the Consciousness-Layer engines (Purpose, Identity, Knowledge, Decision,
  Experience, Evolution), the data ladder (Data → Information → Knowledge →
  Insight → Wisdom → Organizational Intelligence → Collective Learning) and the
  agent maturity levels (Execution → Understanding → Collaboration →
  Improvement).
* ``PROJECT_DEVELOPMENT_REPORT.md`` — the X OS five-layer architecture and the
  Knowledge Store metadata buckets used by ``/api/v1/knowledge/capture``:
  ``operational`` / ``knowledge`` / ``contextual`` / ``governance``.

Why this module exists
----------------------
Before this contract every stage invented its own metadata: the discovery
stage hard-coded ``target_audience``/``funnel_layer``, the content stage
guessed its own tag list and the publish stage rebuilt the SEO payload from
scratch. Nothing declared *which* fields are required, which are optional,
what their defaults are or where a pre-filled value comes from — so the UI
could not offer a fillable form and two runs could not be compared.

What this module provides
--------------------------
* ``METADATA_FIELDS``   — the field registry: required/optional, default,
  pre-fill source, editable/locked, validation rules and the COS layer each
  field belongs to.
* ``TAG_TAXONOMY``      — tag groups, their defaults, the locked brand tags
  and the YouTube limits (minimum/maximum count, total character budget).
* ``METADATA_WORKFLOW`` — the seven-step workflow (contract → discovery →
  prefill → review → decision gate → publish → learn).
* ``prefill_metadata()``— resolves a run context into a complete profile.
* ``validate_metadata()``— runs the Decision-Engine gate (the five questions
  of COS.md) and reports required/optional problems.
* ``resolve_profile()`` — prefill + operator overrides, with required/locked
  fields protected, plus the merged tag list.
* ``profile_to_buckets()`` — maps the flat profile back onto the four
  Knowledge Store metadata buckets.

The module is dependency-free (stdlib only) so the FastAPI layer, the CLI
(``python -m xos_services.video_factory.metadata --export``) and the tests can
all import it without pulling the heavy factory stack.
"""

from __future__ import annotations

import argparse
import json
import re
from dataclasses import asdict, dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

CONTRACT_VERSION = "mte-v1"

# ---------------------------------------------------------------------------
# COS.md vocabulary
# ---------------------------------------------------------------------------

COS_LAYERS = [
    "purpose", "values", "identity", "knowledge",
    "intelligence", "operations", "learning",
]

FIELD_GROUPS = [
    {"key": "identity", "nameFa": "هویت و هدف", "nameEn": "Identity & Purpose",
     "cosLayer": "identity", "engine": "Identity Engine"},
    {"key": "contextual", "nameFa": "زمینه و مخاطب", "nameEn": "Contextual",
     "cosLayer": "operations", "engine": "Knowledge Engine"},
    {"key": "knowledge", "nameFa": "دانش و منبع", "nameEn": "Knowledge",
     "cosLayer": "knowledge", "engine": "Knowledge Engine"},
    {"key": "operational", "nameFa": "عملیات و اجرا", "nameEn": "Operational",
     "cosLayer": "intelligence", "engine": "Experience Engine"},
    {"key": "governance", "nameFa": "حاکمیتی و تأیید", "nameEn": "Governance",
     "cosLayer": "values", "engine": "Decision Engine"},
    {"key": "publish", "nameFa": "بستهٔ انتشار", "nameEn": "Publish package",
     "cosLayer": "purpose", "engine": "Purpose Engine"},
]

# The five permanent questions of the Decision Engine (COS.md §Decision Engine).
DECISION_QUESTIONS = [
    {"key": "correct", "questionFa": "آیا درست است؟",
     "checkFa": "همهٔ فیلدهای لازم پر و معتبرند."},
    {"key": "useful", "questionFa": "آیا مفید است؟",
     "checkFa": "عنوان، توضیح و تگ‌ها برای کشف و سئو کافی‌اند."},
    {"key": "sustainable", "questionFa": "آیا پایدار است؟",
     "checkFa": "منبع، حقوق نشر و نسخه مشخص است."},
    {"key": "aligned", "questionFa": "آیا با ارزش‌ها هماهنگ است؟",
     "checkFa": "فیلدهای قفل‌شده و تگ‌های برند دست‌نخورده مانده‌اند."},
    {"key": "learning", "questionFa": "آیا باعث یادگیری سازمان می‌شود؟",
     "checkFa": "بازخورد یا امتیاز کیفیت ثبت شده است."},
]


# ---------------------------------------------------------------------------
# Tag taxonomy
# ---------------------------------------------------------------------------

TAG_TAXONOMY = {
    "rules": {
        "minTags": 5,
        "maxTags": 15,
        "maxTotalChars": 480,          # YouTube snippet budget
        "dedupeCaseInsensitive": True,
        "stripHash": True,
        "normalizeWhitespace": True,
    },
    "groups": [
        {"key": "theme", "nameFa": "موضوع و شخصیت", "nameEn": "Theme & People",
         "defaults": ["مولانا", "رومی"], "maxTags": 4, "locked": False,
         "ruleFa": "از کلیدواژه‌ها و نام غزل استخراج می‌شود."},
        {"key": "form", "nameFa": "قالب اثر", "nameEn": "Form",
         "defaults": ["غزل", "شعر فارسی"], "maxTags": 3, "locked": False,
         "ruleFa": "قالب محتوا را مشخص می‌کند."},
        {"key": "source", "nameFa": "منبع", "nameEn": "Source",
         "defaults": ["دیوان شمس"], "maxTags": 3, "locked": True,
         "ruleFa": "منبع رسمی شعر؛ همیشه درج می‌شود."},
        {"key": "mood", "nameFa": "حال‌وهوا", "nameEn": "Mood",
         "defaults": ["موسیقی ایرانی"], "maxTags": 3, "locked": False,
         "ruleFa": "حس بصری/شنیداری ویدیو."},
        {"key": "platform", "nameFa": "پلتفرم", "nameEn": "Platform",
         "defaults": [], "maxTags": 2, "locked": False,
         "ruleFa": "پلتفرم انتشار هدف."},
        {"key": "brand", "nameFa": "برند", "nameEn": "Brand",
         "defaults": ["XStudio AntiGravity", "کارخانه محتوا"], "maxTags": 3,
         "locked": True, "ruleFa": "تگ‌های برند قفل‌شده‌اند و حذف نمی‌شوند."},
    ],
}

# ---------------------------------------------------------------------------
# The seven-step workflow
# ---------------------------------------------------------------------------

METADATA_WORKFLOW = [
    {"order": 1, "key": "contract", "nameFa": "بارگذاری قرارداد متادیتا",
     "nameEn": "Load metadata contract", "flow": "work", "engine": "Identity Engine",
     "stage": None, "gate": None,
     "descriptionFa": "رجیستری فیلدها، تاکسونومی تگ و قواعد دروازهٔ تصمیم بارگذاری می‌شود."},
    {"order": 2, "key": "discover", "nameFa": "کشف ایده و کلیدواژه",
     "nameEn": "Discover idea & keywords", "flow": "knowledge", "engine": "Knowledge Engine",
     "stage": "discovery", "gate": None,
     "descriptionFa": "ایده‌های کشف‌شده کلیدواژه‌های اولیهٔ تگ و فیلد موضوع را می‌دهند."},
    {"order": 3, "key": "prefill", "nameFa": "پیش‌پرش خودکار فیلدها و تگ‌ها",
     "nameEn": "Prefill fields & tags", "flow": "information", "engine": "Experience Engine",
     "stage": "content", "gate": None,
     "descriptionFa": "هر فیلد از منبع پیش‌فرض خود پر می‌شود؛ هیچ فیلدی خالی نمی‌ماند."},
    {"order": 4, "key": "review", "nameFa": "بازبینی انسانی فیلدهای پرشونده",
     "nameEn": "Human review of fillable fields", "flow": "work", "engine": "Collaboration",
     "stage": "content", "gate": None,
     "descriptionFa": "فیلدهای اختیاری قابل ویرایش‌اند؛ فیلدهای لازم/قفل‌شده محافظت می‌شوند."},
    {"order": 5, "key": "gate", "nameFa": "دروازهٔ تصمیم (پنج پرسش)",
     "nameEn": "Decision gate (five questions)", "flow": "decision", "engine": "Decision Engine",
     "stage": "publish", "gate": "approved",
     "descriptionFa": "پنج پرسش COS.md پاسخ داده می‌شود؛ امتیاز زیر ۰٫۸ یعنی توقف."},
    {"order": 6, "key": "publish", "nameFa": "تولید بستهٔ انتشار",
     "nameEn": "Build publish package", "flow": "work", "engine": "Purpose Engine",
     "stage": "publish", "gate": None,
     "descriptionFa": "متادیتا، تگ نهایی و شعار پایانی در بستهٔ انتشار نوشته می‌شود."},
    {"order": 7, "key": "learn", "nameFa": "ثبت یادگیری و تکامل",
     "nameEn": "Record learning & evolution", "flow": "knowledge", "engine": "Evolution Engine",
     "stage": None, "gate": None,
     "descriptionFa": "امتیاز کیفیت و بازخورد به Knowledge Store بازگردانده می‌شود."},
]


# ---------------------------------------------------------------------------
# Field registry
# ---------------------------------------------------------------------------


@dataclass(frozen=True)
class MetadataField:
    """One metadata field of the expansion contract."""

    key: str
    label_fa: str
    label_en: str
    type: str = "text"                 # text|textarea|select|multiselect|tags|number|bool
    group: str = "contextual"
    stage: str = "publish"
    required: bool = False
    default: Any = None
    prefill: str | None = None         # dotted path inside the prefill context
    editable: bool = True              # may the operator change it?
    locked: bool = False               # protected value (never overridable)
    choices: tuple[str, ...] = ()
    max_length: int | None = None
    min_value: float | None = None
    max_value: float | None = None
    cos_layer: str = "knowledge"
    engine: str = "Knowledge Engine"
    description_fa: str = ""
    example: str = ""

    def to_dict(self) -> dict[str, Any]:
        data = asdict(self)
        data["choices"] = list(self.choices)
        return data


def _f(key: str, label_fa: str, label_en: str, **kwargs: Any) -> MetadataField:
    return MetadataField(key=key, label_fa=label_fa, label_en=label_en, **kwargs)


AUDIENCE_DEFAULT = "علاقه‌مندان به ادبیات کلاسیک ایرانی"

METADATA_FIELDS: list[MetadataField] = [
    # -- identity (COS: Identity / Purpose / Values) ------------------------
    _f("brand_name", "نام برند", "Brand name", group="identity", stage="discovery",
       required=True, default="XStudio-AntiGravity", prefill="brand.brand_name",
       editable=False, locked=True, cos_layer="identity", engine="Identity Engine",
       description_fa="نام رسمی برند؛ قفل‌شده و از پروندهٔ برند خوانده می‌شود.",
       example="XStudio-AntiGravity"),
    _f("channel_name", "نام کانال", "Channel name", group="identity", stage="discovery",
       default="کانال XStudio-AntiGravity", prefill="brand.channel_name",
       cos_layer="identity", engine="Identity Engine",
       description_fa="نام کانال انتشار؛ در بستهٔ انتشار درج می‌شود."),
    _f("purpose_statement", "بیانیهٔ هدف", "Purpose statement", type="textarea",
       group="identity", stage="discovery", max_length=400,
       default="اشاعهٔ ادبیات کلاسیک ایرانی با تولید خودکار و قابل ردیابی محتوا",
       prefill="brand.purpose", cos_layer="purpose", engine="Purpose Engine",
       description_fa="چرا این محتوا ساخته می‌شود؟ (COS: Purpose Engine)"),
    _f("core_values", "ارزش‌های محوری", "Core values", type="multiselect",
       group="identity", stage="discovery",
       choices=("زیبایی‌شناسی", "صداقت", "اصالت", "همدلی", "آزادی"),
       default=["زیبایی‌شناسی", "صداقت", "اصالت"], prefill="brand.values",
       cos_layer="values", engine="Identity Engine",
       description_fa="ارزش‌هایی که محتوا نباید نقض کند."),

    # -- contextual (COS: Operations / Knowledge flow) ----------------------
    _f("target_audience", "مخاطب هدف", "Target audience", group="contextual",
       stage="discovery", required=True, default=AUDIENCE_DEFAULT,
       prefill="brand.audience", cos_layer="operations", engine="Knowledge Engine",
       description_fa="مخاطب اصلی؛ پیش‌فرض از پروندهٔ برند، قابل ویرایش.",
       example=AUDIENCE_DEFAULT),
    _f("target_platform", "پلتفرم هدف", "Target platform", type="select",
       group="contextual", stage="discovery", required=True,
       choices=("youtube", "youtube_short", "instagram", "linkedin"),
       default="youtube", prefill="platform.target_platform", editable=False,
       locked=True, cos_layer="operations", engine="Knowledge Engine",
       description_fa="پلتفرم انتشار؛ قفل‌شده چون ساختار بستهٔ انتشار به آن وابسته است."),
    _f("funnel_layer", "لایهٔ قیف", "Funnel layer", type="select", group="contextual",
       stage="discovery", required=True,
       choices=("discovery", "content", "audio", "video", "assembly", "publish"),
       default="publish", prefill="run.funnel_layer",
       cos_layer="operations", engine="Knowledge Engine",
       description_fa="مرحله‌ای که این محتوا در آن ساخته می‌شود."),
    _f("business_goal", "هدف کسب‌وکار", "Business goal", group="contextual",
       stage="discovery", max_length=240,
       default="افزایش دیده‌شدن محتوای ادبی کلاسیک ایرانی",
       prefill="brand.business_goal", cos_layer="purpose", engine="Purpose Engine",
       description_fa="هدفی که این محتوا باید به آن کمک کند."),
    _f("language", "زبان", "Language", type="select", group="contextual",
       stage="content", required=True, choices=("fa", "en", "fa+en"),
       default="fa", prefill="content.language", editable=False, locked=True,
       cos_layer="operations", engine="Knowledge Engine",
       description_fa="زبان خروجی؛ قفل‌شده تا با دیوان و صدای تولیدشده هم‌خوان بماند."),
    _f("content_theme", "موضوع محتوا", "Content theme", group="contextual",
       stage="discovery", max_length=160, prefill="run.keywords[0]",
       cos_layer="knowledge", engine="Knowledge Engine",
       description_fa="موضوع اصلی؛ از کلیدواژه‌های کشف ایده پیش‌پرش می‌شود."),
    _f("keywords", "کلیدواژه‌ها", "Keywords", type="tags", group="contextual",
       stage="discovery", prefill="run.keywords",
       cos_layer="knowledge", engine="Knowledge Engine",
       description_fa="کلیدواژه‌های Discovery؛ ورودی تگ‌سازی هم هستند."),
]


# -- knowledge (COS: Knowledge Engine) ------------------------------------
METADATA_FIELDS.extend([
    _f("content_type", "نوع محتوا", "Content type", type="select", group="knowledge",
       stage="content", choices=("ghazal", "short_poem", "story", "music_clip"),
       default="ghazal", prefill="content.content_type",
       cos_layer="knowledge", engine="Knowledge Engine",
       description_fa="قالب محتوا؛ پیش‌فرض غزل مولانا."),
    _f("source_corpus", "منبع اصلی", "Source corpus", group="knowledge",
       stage="content", required=True, default="دیوان شمس",
       prefill="content.source_corpus", editable=False, locked=True,
       cos_layer="knowledge", engine="Knowledge Engine",
       description_fa="مرجع رسمی شعر؛ قفل‌شده تا انتساب اشتباه رخ ندهد."),
    _f("verse_reference", "ارجاع غزل", "Verse reference", group="knowledge",
       stage="content", max_length=160, prefill="content.verse_reference",
       cos_layer="knowledge", engine="Knowledge Engine",
       description_fa="ارجاع دقیق مصرع‌ها (مثلاً دیوان شمس، غزل ۶۳۶)."),
    _f("end_card_slogan", "شعار پایانی", "End-card slogan", group="knowledge",
       stage="publish", max_length=140, prefill="content.verse[0]",
       cos_layer="purpose", engine="Purpose Engine",
       description_fa="شعار پایانی ویدیو؛ از مصرع منتخب غزل پیش‌پرش می‌شود.",
       example="بمیرید بمیرید در این عشق بمیرید"),
    _f("rights_note", "یادداشت حقوق", "Rights note", type="textarea",
       group="knowledge", stage="publish", max_length=400,
       default="متن شعر: پروانهٔ عمومی (دیوان شمس)؛ تصویر و موسیقی: تولیدشده توسط کارخانهٔ محتوا",
       prefill="content.rights_note", cos_layer="values", engine="Decision Engine",
       description_fa="وضعیت حقوقی محتوا؛ برای انتشار عمومی لازم است."),
    _f("reuse_score", "امتیاز قابلیت استفادهٔ مجدد", "Reusability score", type="number",
       group="knowledge", stage="publish", default=0.8, min_value=0, max_value=1,
       prefill="knowledge.reuse_score", cos_layer="knowledge", engine="Knowledge Engine",
       description_fa="چقدر این محتوا برای اجراهای بعدی قابل استفاده است."),
    _f("knowledge_layer", "لایهٔ دانش", "Knowledge layer", type="select",
       group="knowledge", stage="publish",
       choices=("Data", "Information", "Knowledge", "Insight", "Wisdom"),
       default="Insight", cos_layer="knowledge", engine="Knowledge Engine",
       description_fa="جایگاه محتوا در نردبان دادهٔ COS.md."),

    # -- operational (COS: Experience / Intelligence) -----------------------
    _f("creator_agent", "عامل سازنده", "Creator agent", group="operational",
       stage="publish", required=True, default="publish-agent", editable=False,
       locked=True, cos_layer="intelligence", engine="Experience Engine",
       description_fa="عاملی که خروجی را ساخته؛ قفل‌شده برای ردیابی."),
    _f("version", "نسخه", "Version", group="operational", stage="publish",
       required=True, default="v1.0", editable=False, locked=True,
       cos_layer="intelligence", engine="Evolution Engine",
       description_fa="نسخهٔ قرارداد؛ برای مقایسهٔ اجراها استفاده می‌شود."),
    _f("pipeline_stage", "مرحلهٔ خط لوله", "Pipeline stage", type="select",
       group="operational", stage="publish", required=True,
       choices=("discovery", "content", "audio", "video", "assembly", "publish"),
       default="publish", editable=False, locked=True,
       cos_layer="operations", engine="Experience Engine",
       description_fa="مرحله‌ای که این پروفایل در آن تولید شده."),
    _f("ai_model", "مدل تولید", "AI model", group="operational", stage="content",
       max_length=120, default="ollama/hermes3:3b", prefill="content.ai_model",
       cos_layer="intelligence", engine="Experience Engine",
       description_fa="مدلی که متن را ساخته؛ برای تکرارپذیری ثبت می‌شود."),
    _f("render_preset", "پیش‌تنظیم خروجی", "Render preset", type="select",
       group="operational", stage="video",
       choices=("720p", "1080p", "vertical_1080"), default="720p",
       prefill="content.render_preset", cos_layer="operations", engine="Experience Engine",
       description_fa="رزولوشن خروجی ویدیو."),
    _f("duration_estimate_sec", "مدت تخمینی (ثانیه)", "Duration estimate (s)",
       type="number", group="operational", stage="content", default=30,
       min_value=5, max_value=600, prefill="content.duration_estimate",
       cos_layer="operations", engine="Experience Engine",
       description_fa="مدت هدف ویدیو؛ با صوت تولیدشده هم‌راستا می‌شود."),
    _f("run_id", "شناسهٔ اجرا", "Run id", group="operational", stage="discovery",
       prefill="run.id", editable=False, locked=True,
       cos_layer="intelligence", engine="Evolution Engine",
       description_fa="شناسهٔ اجرای کارخانه؛ ردیابی کامل."),
])


# -- governance (COS: Decision Engine) -----------------------------------
METADATA_FIELDS.extend([
    _f("confidentiality_level", "سطح محرمانگی", "Confidentiality level", type="select",
       group="governance", stage="publish", required=True,
       choices=("Public", "Internal", "Confidential"), default="Public",
       cos_layer="values", engine="Decision Engine",
       description_fa="سطح دسترسی محتوا."),
    _f("approval_status", "وضعیت تأیید", "Approval status", type="select",
       group="governance", stage="publish", required=True,
       choices=("Draft", "Pending", "Approved"), default="Pending",
       cos_layer="values", engine="Decision Engine",
       description_fa="وضعیت تأیید انسانی؛ بدون تأیید، انتشار عمومی متوقف می‌شود."),
    _f("ai_generated_flag", "پرچم تولید با AI", "AI-generated flag", type="bool",
       group="governance", stage="publish", required=True, default=True,
       editable=False, locked=True, cos_layer="values", engine="Decision Engine",
       description_fa="الزام شفافیت محتوای AI؛ قفل‌شده."),
    _f("human_reviewed", "بازبینی انسانی شده", "Human reviewed", type="bool",
       group="governance", stage="publish", default=False,
       cos_layer="values", engine="Decision Engine",
       description_fa="آیا اپراتور فیلدهای اختیاری را بازبینی کرده است؟"),
    _f("qa_score", "امتیاز کیفیت", "QA score", type="number", group="governance",
       stage="publish", min_value=0, max_value=1, prefill="quality.gate_score",
       cos_layer="learning", engine="Evolution Engine",
       description_fa="امتیاز دروازهٔ تصمیم؛ برای یادگیری سازمان ثبت می‌شود."),
    _f("decision_gate", "نتیجهٔ دروازهٔ تصمیم", "Decision gate", type="select",
       group="governance", stage="publish",
       choices=("approved", "rejected", "pending"), default="pending",
       prefill="quality.gate_status", cos_layer="values", engine="Decision Engine",
       description_fa="نتیجهٔ پنج پرسش COS.md."),

    # -- publish package (YouTube snippet) --------------------------------
    _f("title", "عنوان", "Title", group="publish", stage="publish", required=True,
       max_length=100, default="غزل مولانا — کارخانهٔ محتوای X Studio",
       prefill="content.title_suggested", cos_layer="purpose", engine="Purpose Engine",
       description_fa="عنوان انتشار؛ حداکثر ۱۰۰ کاراکتر."),
    _f("description", "توضیحات", "Description", type="textarea", group="publish",
       stage="publish", required=True, max_length=5000,
       default="غزل مولانا — کارخانهٔ محتوای X Studio\n\n"
               "غزلی از دیوان شمس با موسیقی ایرانی و تصویرسازی اختصاصی.",
       prefill="content.description", cos_layer="purpose", engine="Purpose Engine",
       description_fa="توضیحات انتشار شامل ارجاع غزل و شعار پایانی."),
    _f("category_id", "دستهٔ یوتیوب", "YouTube category", type="select", group="publish",
       stage="publish", required=True,
       choices=("10|Music", "1|Film & Animation", "22|People & Blogs",
                "24|Entertainment", "27|Education"),
       default="10|Music", editable=False, locked=True,
       cos_layer="operations", engine="Experience Engine",
       description_fa="دستهٔ یوتیوب؛ قفل‌شده (پیش‌فرض: موسیقی)."),
    _f("privacy_status", "وضعیت انتشار", "Privacy status", type="select",
       group="publish", stage="publish", required=True,
       choices=("public", "unlisted", "private"), default="public",
       cos_layer="values", engine="Decision Engine",
       description_fa="سطح دسترسی ویدیو در یوتیوب."),
    _f("made_for_kids", "ساخته‌شده برای کودکان", "Made for kids", type="bool",
       group="publish", stage="publish", required=True, default=False,
       editable=False, locked=True, cos_layer="values", engine="Decision Engine",
       description_fa="الزام سیاست یوتیوب؛ قفل‌شده."),
    _f("publish_at", "زمان انتشار", "Publish at", group="publish", stage="publish",
       prefill="run.publish_at", cos_layer="operations", engine="Experience Engine",
       description_fa="زمان‌بندی انتشار (ISO-8601)؛ خالی یعنی فوری."),
])

FIELDS_BY_KEY: dict[str, MetadataField] = {f.key: f for f in METADATA_FIELDS}


# ---------------------------------------------------------------------------
# Prefill / resolve helpers
# ---------------------------------------------------------------------------

_PATH_PART = re.compile(r"^([A-Za-z_][A-Za-z0-9_]*)(?:\[(\d+)\])?$")


def _resolve_path(context: dict[str, Any], path: str | None) -> Any:
    """Resolve a dotted path such as ``run.keywords[0]`` inside a context."""
    if not path:
        return None
    current: Any = context
    for part in path.split("."):
        match = _PATH_PART.match(part)
        if not match or not isinstance(current, dict):
            return None
        name, index = match.group(1), match.group(2)
        if name not in current:
            return None
        current = current[name]
        if index is not None:
            if not isinstance(current, list):
                return None
            position = int(index)
            if position >= len(current):
                return None
            current = current[position]
    return current


def _is_empty(value: Any) -> bool:
    if value is None:
        return True
    if isinstance(value, str):
        return not value.strip()
    if isinstance(value, (list, tuple, dict, set)):
        return len(value) == 0
    return False


def build_context(
    run: dict[str, Any] | None = None,
    brand: dict[str, Any] | None = None,
    content: dict[str, Any] | None = None,
    quality: dict[str, Any] | None = None,
    platform: dict[str, Any] | None = None,
    knowledge: dict[str, Any] | None = None,
) -> dict[str, Any]:
    """Build the canonical pre-fill context (one shape for API and engine)."""
    return {
        "run": dict(run or {}),
        "brand": dict(brand or {}),
        "content": dict(content or {}),
        "quality": dict(quality or {}),
        "platform": dict(platform or {}),
        "knowledge": dict(knowledge or {}),
    }


def prefill_metadata(
    context: dict[str, Any] | None = None,
    overrides: dict[str, Any] | None = None,
) -> dict[str, Any]:
    """Resolve defaults + context values into a complete profile.

    Every field of the registry ends up with a value: the context wins when it
    carries something, otherwise the declared default is used. Locked fields
    ignore operator overrides (they are protected by contract).
    """
    context = context or {}
    values: dict[str, Any] = {}
    sources: dict[str, str] = {}
    warnings: list[str] = []

    for field in METADATA_FIELDS:
        resolved = _resolve_path(context, field.prefill) if field.prefill else None
        if _is_empty(resolved):
            values[field.key] = field.default
            sources[field.key] = "default"
        else:
            values[field.key] = resolved
            sources[field.key] = field.prefill or "context"

    for key, value in (overrides or {}).items():
        field = FIELDS_BY_KEY.get(key)
        if field is None:
            warnings.append(f"فیلد ناشناخته نادیده گرفته شد: {key}")
            continue
        if field.locked or not field.editable:
            warnings.append(f"فیلد قفل‌شده قابل تغییر نیست: {key}")
            continue
        values[key] = value
        sources[key] = "operator"

    return {"values": values, "sources": sources, "warnings": warnings}


# ---------------------------------------------------------------------------
# Tags
# ---------------------------------------------------------------------------


def normalize_tag(tag: Any) -> str:
    """Normalise one tag: strip '#', collapse whitespace, trim."""
    text = str(tag or "").strip().lstrip("##")
    text = re.sub(r"\s+", " ", text)
    return text


def locked_tags() -> list[str]:
    """Tags of the locked taxonomy groups (brand + source) — always present."""
    tags: list[str] = []
    for group in TAG_TAXONOMY["groups"]:
        if group.get("locked"):
            tags.extend(normalize_tag(t) for t in group.get("defaults", []))
    return [t for t in tags if t]


def default_tags() -> list[str]:
    """All taxonomy defaults (locked groups included)."""
    tags: list[str] = []
    for group in TAG_TAXONOMY["groups"]:
        tags.extend(normalize_tag(t) for t in group.get("defaults", []))
    return [t for t in tags if t]


def merge_tags(*sources: Any) -> list[str]:
    """Merge tag lists: normalise, de-duplicate, keep locked tags, cap length."""
    rules = TAG_TAXONOMY["rules"]
    locked = {t.casefold() for t in locked_tags()}
    seen: set[str] = set()
    locked_first: list[str] = []
    others: list[str] = []
    for source in sources:
        items = source if isinstance(source, (list, tuple, set)) else []
        for raw in items:
            tag = normalize_tag(raw)
            if not tag:
                continue
            key = tag.casefold()
            if key in seen:
                continue
            seen.add(key)
            (locked_first if key in locked else others).append(tag)
    merged = locked_first + others
    return merged[: int(rules["maxTags"])]


# ---------------------------------------------------------------------------
# Validation — the Decision Engine gate (five questions of COS.md)
# ---------------------------------------------------------------------------


def _choice_matches(field: MetadataField, value: Any) -> bool:
    for choice in field.choices:
        if value == choice:
            return True
        if "|" in choice and str(value) == choice.split("|", 1)[0]:
            return True
    return False


def validate_metadata(
    values: dict[str, Any] | None = None,
    tags: list[str] | None = None,
) -> dict[str, Any]:
    """Validate a profile and answer the five Decision-Engine questions."""
    values = dict(values or {})
    tags = list(tags or [])
    rules = TAG_TAXONOMY["rules"]
    errors: list[dict[str, str]] = []
    warnings: list[dict[str, str]] = []

    for field in METADATA_FIELDS:
        value = values.get(field.key, None)
        if field.required and _is_empty(value):
            errors.append({"field": field.key,
                           "message": f"فیلد لازم «{field.label_fa}» خالی است."})
            continue
        if _is_empty(value):
            if not field.required:
                warnings.append({"field": field.key,
                                 "message": f"فیلد اختیاری «{field.label_fa}» خالی است."})
            continue
        if field.type == "number":
            try:
                number = float(value)
            except (TypeError, ValueError):
                errors.append({"field": field.key,
                               "message": f"«{field.label_fa}» باید عدد باشد."})
                continue
            if field.min_value is not None and number < field.min_value:
                errors.append({"field": field.key,
                               "message": f"«{field.label_fa}» نباید کمتر از {field.min_value} باشد."})
            if field.max_value is not None and number > field.max_value:
                errors.append({"field": field.key,
                               "message": f"«{field.label_fa}» نباید بیشتر از {field.max_value} باشد."})
        elif field.type == "bool":
            if not isinstance(value, bool):
                errors.append({"field": field.key,
                               "message": f"«{field.label_fa}» باید true/false باشد."})
        elif field.type in ("text", "textarea"):
            if field.max_length and len(str(value)) > field.max_length:
                errors.append({"field": field.key,
                               "message": f"«{field.label_fa}» حداکثر {field.max_length} کاراکتر است."})
        elif field.type == "select":
            if field.choices and not _choice_matches(field, value):
                errors.append({"field": field.key,
                               "message": f"«{field.label_fa}» مقدار مجاز ندارد."})
        elif field.type == "multiselect":
            if not isinstance(value, list):
                errors.append({"field": field.key,
                               "message": f"«{field.label_fa}» باید فهرست باشد."})
            elif field.choices:
                unknown = [v for v in value if v not in field.choices]
                if unknown:
                    warnings.append({"field": field.key,
                                     "message": f"مقدار ناشناخته در «{field.label_fa}»: {', '.join(map(str, unknown))}"})
        elif field.type == "tags":
            if not isinstance(value, list):
                errors.append({"field": field.key,
                               "message": f"«{field.label_fa}» باید فهرست باشد."})

    normalised_tags = merge_tags(tags)
    total_chars = sum(len(t) for t in normalised_tags)
    missing_locked = [t for t in locked_tags()
                      if t.casefold() not in {n.casefold() for n in normalised_tags}]
    if len(normalised_tags) < int(rules["minTags"]):
        errors.append({"field": "tags",
                       "message": f"حداقل {rules['minTags']} تگ لازم است."})
    if len(normalised_tags) > int(rules["maxTags"]):
        errors.append({"field": "tags",
                       "message": f"حداکثر {rules['maxTags']} تگ مجاز است."})
    if total_chars > int(rules["maxTotalChars"]):
        errors.append({"field": "tags",
                       "message": f"مجموع حروف تگ‌ها از {rules['maxTotalChars']} بیشتر است."})
    if missing_locked:
        errors.append({"field": "tags",
                       "message": f"تگ‌های قفل‌شدهٔ برند/منبع حذف شده‌اند: {', '.join(missing_locked)}"})


    title = str(values.get("title") or "")
    description = str(values.get("description") or "")
    correct_ok = not errors
    useful_ok = (len(title) >= 10 and len(description) >= 30
                 and len(normalised_tags) >= int(rules["minTags"]))
    sustainable_ok = all(
        not _is_empty(values.get(key))
        for key in ("source_corpus", "rights_note", "version")
    )
    # A locked field is "intact" when it still carries the value the contract
    # declares. Locked fields without a declared default (run_id) are filled by
    # the system, so there is nothing an operator could have changed.
    locked_intact = all(
        (values.get(field.key) == field.default) or field.default is None
        for field in METADATA_FIELDS if field.locked
    )
    aligned_ok = (locked_intact and not missing_locked
                  and not _is_empty(values.get("core_values")))
    learning_ok = (bool(values.get("human_reviewed"))
                   or not _is_empty(values.get("qa_score")))

    checks = {
        "correct": correct_ok,
        "useful": useful_ok,
        "sustainable": sustainable_ok,
        "aligned": aligned_ok,
        "learning": learning_ok,
    }
    questions = [
        {**question, "passed": checks.get(question["key"], False)}
        for question in DECISION_QUESTIONS
    ]
    score = round(sum(1 for q in questions if q["passed"]) / len(questions), 3)
    if errors:
        status = "rejected"
    elif score >= 0.8:
        status = "approved"
    else:
        status = "pending"

    return {
        "ok": not errors,
        "errors": errors,
        "warnings": warnings,
        "gate": {"score": score, "status": status, "questions": questions},
        "tags": {
            "count": len(normalised_tags),
            "min": int(rules["minTags"]),
            "max": int(rules["maxTags"]),
            "totalChars": total_chars,
            "maxTotalChars": int(rules["maxTotalChars"]),
            "locked": locked_tags(),
            "missingLocked": missing_locked,
        },
    }


# ---------------------------------------------------------------------------
# Profile resolution
# ---------------------------------------------------------------------------


def _compose_description(values: dict[str, Any], tags: list[str]) -> str:
    """Build a publishable description when the operator left it empty."""
    parts: list[str] = [str(values.get("title") or "غزل مولانا"), ""]
    body = str(values.get("description") or "").strip()
    if body:
        parts += [body, ""]
    verse = str(values.get("verse_reference") or "").strip()
    if verse:
        parts += [f"منبع شعر: {verse}", ""]
    slogan = str(values.get("end_card_slogan") or "").strip()
    if slogan:
        parts += [f"«{slogan}»", ""]
    channel = str(values.get("channel_name") or values.get("brand_name") or "").strip()
    if channel:
        parts += [f"{channel} — کارخانهٔ محتوای خودکار X Studio", ""]
    if tags:
        parts.append(" ".join(f"#{t}" for t in tags))
    return "\n".join(parts).strip()


def resolve_profile(
    context: dict[str, Any] | None = None,
    overrides: dict[str, Any] | None = None,
    tags: list[str] | None = None,
) -> dict[str, Any]:
    """Prefill + operator overrides + tag merge + validation → one profile."""
    prefill = prefill_metadata(context, overrides)
    values: dict[str, Any] = prefill["values"]

    content = (context or {}).get("content") or {}
    merged_tags = merge_tags(
        default_tags(),
        values.get("keywords"),
        content.get("tags"),
        tags,
    )
    if prefill["sources"].get("description") == "default":
        # The operator/context did not bring a description — compose one from
        # the title, the verse reference, the end-card slogan and the tags.
        base = dict(values)
        base["description"] = ""
        values["description"] = _compose_description(base, merged_tags)
        prefill["sources"]["description"] = "composed"

    validation = validate_metadata(values, merged_tags)
    if validation["gate"]["status"] == "approved":
        values["qa_score"] = validation["gate"]["score"]
        values["decision_gate"] = "approved"
    elif validation["errors"]:
        values["decision_gate"] = "rejected"

    return {
        "version": CONTRACT_VERSION,
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "values": values,
        "sources": prefill["sources"],
        "tags": merged_tags,
        "validation": validation,
        "warnings": prefill["warnings"],
        "workflow": METADATA_WORKFLOW,
    }


# ---------------------------------------------------------------------------
# Knowledge Store integration + schema export
# ---------------------------------------------------------------------------


# The Knowledge Store contract (``xos_services/knowledge/schemas.py``) forbids
# unknown keys in every bucket, so the mapping below only emits fields the
# capture endpoint accepts. The full profile travels in the document body.
_KNOWLEDGE_BUCKET_FIELDS = {
    "operational": {
        "asset_id", "project_id", "client_id", "creator_agent",
        "created_date", "version", "sx_id",
    },
    "knowledge": {
        "related_sop_id", "related_prompt_id", "prompt_formula",
        "lessons_learned_id", "reusability_score",
    },
    "contextual": {
        "business_goal", "target_audience", "target_platform",
        "ai_model", "funnel_layer", "prompt_text",
    },
    "governance": {
        "confidentiality_level", "license", "qa_score",
        "approval_status", "ai_generated_flag", "sx_classification",
    },
}

_APPROVAL_MAP = {"Draft": "Pending", "Pending": "Pending", "Approved": "Approved"}


def profile_to_buckets(profile: dict[str, Any]) -> dict[str, Any]:
    """Map a resolved profile onto the four Knowledge Store metadata buckets.

    The result is accepted verbatim by ``POST /api/v1/knowledge/capture``
    (``FourLayerMetadata`` forbids unknown keys), so every value is mapped onto
    a declared field of its bucket and dropped otherwise. The complete profile
    travels as the document content, not as metadata.
    """
    values = (profile or {}).get("values") or {}
    validation = (profile or {}).get("validation") or {}
    gate = validation.get("gate") or {}
    score = gate.get("score")

    buckets: dict[str, dict[str, Any]] = {
        "operational": {
            "asset_id": values.get("content_id") or None,
            "project_id": values.get("run_id") or None,
            "client_id": values.get("channel_name") or None,
            "creator_agent": values.get("creator_agent"),
            "created_date": datetime.now(timezone.utc).isoformat(),
            "version": values.get("version"),
            "sx_id": None,
        },
        "knowledge": {
            "related_sop_id": values.get("source_corpus") or None,
            "related_prompt_id": None,
            "prompt_formula": values.get("end_card_slogan") or None,
            "lessons_learned_id": values.get("verse_reference") or None,
            "reusability_score": values.get("reuse_score"),
        },
        "contextual": {
            "business_goal": values.get("business_goal") or values.get("purpose_statement"),
            "target_audience": values.get("target_audience"),
            "target_platform": values.get("target_platform"),
            "ai_model": values.get("ai_model"),
            "funnel_layer": values.get("funnel_layer"),
            "prompt_text": values.get("verse_reference") or None,
        },
        "governance": {
            "confidentiality_level": values.get("confidentiality_level") or "Internal",
            "license": values.get("rights_note") or None,
            # The Knowledge Store scores 0–100; the Decision-Engine gate scores 0–1.
            "qa_score": round(float(score) * 100, 2) if isinstance(score, (int, float)) else None,
            "approval_status": _APPROVAL_MAP.get(values.get("approval_status"), "Pending"),
            "ai_generated_flag": bool(values.get("ai_generated_flag", True)),
            "sx_classification": None,
        },
    }

    # Defensive: never emit a key the capture schema does not declare.
    for bucket, allowed in _KNOWLEDGE_BUCKET_FIELDS.items():
        buckets[bucket] = {k: v for k, v in buckets[bucket].items() if k in allowed}
    return buckets


def metadata_schema() -> dict[str, Any]:
    """The full contract — served by GET /api/v1/video-factory/metadata-schema."""
    required = [f for f in METADATA_FIELDS if f.required]
    optional = [f for f in METADATA_FIELDS if not f.required]
    editable = [f for f in METADATA_FIELDS if f.editable and not f.locked]
    locked = [f for f in METADATA_FIELDS if f.locked]
    return {
        "version": CONTRACT_VERSION,
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "fields": [f.to_dict() for f in METADATA_FIELDS],
        "groups": FIELD_GROUPS,
        "tags": TAG_TAXONOMY,
        "workflow": METADATA_WORKFLOW,
        "decision_questions": DECISION_QUESTIONS,
        "cos_layers": COS_LAYERS,
        "counts": {
            "fields": len(METADATA_FIELDS),
            "required": len(required),
            "optional": len(optional),
            "editable": len(editable),
            "locked": len(locked),
            "tagGroups": len(TAG_TAXONOMY["groups"]),
        },
        "defaults": {
            "tags": default_tags(),
            "lockedTags": locked_tags(),
        },
    }


def export_schema_json(path: str | Path) -> Path:
    """Write the contract as JSON (the Next.js app ships a generated copy)."""
    target = Path(path)
    target.parent.mkdir(parents=True, exist_ok=True)
    payload = metadata_schema()
    payload.pop("generated_at", None)
    target.write_text(
        json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    return target


def render_markdown_tables() -> str:
    """Render the contract tables (field matrix, taxonomy, workflow) as Markdown.

    Used to keep ``METADATA_CONTRACT.md`` in sync with the registry — the
    document carries ``<!-- FIELD_TABLE -->`` / ``<!-- TAG_TABLE -->`` /
    ``<!-- WORKFLOW_TABLE -->`` placeholders that this output replaces.
    """
    lines: list[str] = []

    lines.append("| گروه | کلید | برچسب | نوع | وضعیت | پیش‌فرض | منبع پیش‌پرش | قفل | لایهٔ COS |")
    lines.append("|---|---|---|---|---|---|---|---|---|")
    for field in METADATA_FIELDS:
        status = "لازم" if field.required else "اختیاری"
        default = field.default
        if isinstance(default, list):
            default_text = "، ".join(str(item) for item in default) or "—"
        else:
            default_text = str(default) if default not in (None, "") else "—"
        default_text = default_text.replace("|", "\\|").replace("\n", " ")
        prefill = field.prefill or "—"
        lock = "بله" if field.locked else "خیر"
        lines.append(
            f"| {field.group} | `{field.key}` | {field.label_fa} | {field.type} | {status} | "
            f"{default_text} | `{prefill}` | {lock} | {field.cos_layer} |"
        )

    lines.append("")
    lines.append("| گروه تگ | پیش‌فرض | حداکثر | قفل‌شده | قاعده |")
    lines.append("|---|---|---|---|---|")
    for group in TAG_TAXONOMY["groups"]:
        defaults = "، ".join(group["defaults"]) or "—"
        lines.append(
            f"| {group['nameFa']} (`{group['key']}`) | {defaults} | {group['maxTags']} | "
            f"{'بله' if group.get('locked') else 'خیر'} | {group['ruleFa']} |"
        )

    lines.append("")
    lines.append("| # | گام | جریان | موتور COS | مرحله | دروازه |")
    lines.append("|---|---|---|---|---|---|")
    for step in METADATA_WORKFLOW:
        lines.append(
            f"| {step['order']} | {step['nameFa']} | {step['flow']} | {step['engine']} | "
            f"{step['stage'] or '—'} | {step['gate'] or '—'} |"
        )

    return "\n".join(lines)


def main() -> int:
    parser = argparse.ArgumentParser(
        description="X Studio Content Factory — metadata & tags contract (MTE v1)")
    parser.add_argument("--export", metavar="PATH",
                        help="write the contract JSON to PATH")
    parser.add_argument("--print", action="store_true",
                        help="print the contract JSON to stdout")
    parser.add_argument("--markdown", action="store_true",
                        help="print the contract tables as Markdown")
    args = parser.parse_args()

    if args.export:
        written = export_schema_json(args.export)
        print(f"metadata schema written: {written}")
    elif args.markdown:
        print(render_markdown_tables())
    elif args.print:
        print(json.dumps(metadata_schema(), ensure_ascii=False, indent=2))
    else:
        parser.print_help()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())








