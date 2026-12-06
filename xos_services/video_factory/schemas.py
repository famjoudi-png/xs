"""Video Factory service schemas — SLA tiers, cost estimation, product packages,
plus the 6-stage content pipeline contract (Discovery → Content → Audio → Video
→ Assembly → Publish).

Pipeline contracts live here so both the FastAPI orchestrator and the Node/UI
layer share one vocabulary: every stage reports the same shape, so a run can be
replayed, diffed or audited stage-by-stage.
"""

from __future__ import annotations

from typing import Literal

from pydantic import BaseModel, ConfigDict, Field


class SLATier(BaseModel):
    model_config = ConfigDict(extra="forbid")

    level: Literal["Essential", "Professional", "Enterprise"]
    nameFa: str
    response_time: str = Field(description="پاسخگویی تقریبی")
    delivery_time: str = Field(description="تحویل تقریبی")
    revisions: int = Field(description="تعداد دورهٔ اصلاح استاندارد")
    team: str
    qa_layers: int
    base_cost_factor: float = Field(ge=0, description="ضریب پایهٔ قیمت‌گذاری")


class CostEstimateRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    sla: Literal["Essential", "Professional", "Enterprise"]
    complexity_factor: float = Field(ge=0.5, le=5.0, default=1.0,
        description="ضریب پچیدگی و حجم")
    ai_compute_cost: float = Field(ge=0, default=0, description="هزینهٔ پردازش AI")
    addons: float = Field(ge=0, default=0, description="خدمات مکمل")


class CostEstimateResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")

    base_cost: float
    total: float
    currency: str = "IRR"
    savings_vs_traditional: float | None = Field(
        default=None, description="صرفه‌جویی تقریبی نسبت به تولید سنتی")


# ---------------------------------------------------------------------------
# Pipeline contracts
# ---------------------------------------------------------------------------

StageKey = Literal["discovery", "content", "audio", "video", "assembly", "publish"]
StageStatus = Literal["pending", "running", "succeeded", "failed", "skipped"]


class StageInfo(BaseModel):
    """One of the six pipeline stages, as declared by the pipeline manifest."""

    model_config = ConfigDict(extra="forbid")

    key: StageKey
    order: int = Field(ge=1, le=6)
    nameFa: str
    nameEn: str
    agent: str
    script: str
    note: str = ""
    status: StageStatus = "pending"
    duration_ms: int | None = None
    output: dict = Field(default_factory=dict)
    error: str | None = None
    started_at: str | None = None
    finished_at: str | None = None


class PipelineManifest(BaseModel):
    """The declared shape of the factory pipeline (GET /api/v1/video-factory/pipeline)."""

    model_config = ConfigDict(extra="forbid")

    nameFa: str
    nameEn: str
    stageCount: int
    stages: list[StageInfo]
    engine: str
    notes: str


class RunRequest(BaseModel):
    """POST /api/v1/video-factory/runs body."""

    model_config = ConfigDict(extra="forbid")

    keywords: list[str] = Field(
        default_factory=lambda: ["مولانا غزل", "رومی شعر"],
        min_length=1, max_length=20,
        description="کلمات کلیدی مرحلهٔ Discovery")
    style: str = Field(default="شعر و غزل", max_length=120)
    max_results: int = Field(default=5, ge=1, le=50)
    source: Literal["auto", "apify", "crawlee", "mock"] = Field(
        default="auto",
        description="auto: Apify → Crawlee → mock. crawlee: local Playwright scraper.")
    content_id: str | None = Field(
        default=None, max_length=64,
        description="شروع از مرحلهٔ مشخص با شناسهٔ محتوای موجود")
    start_stage: StageKey | None = Field(
        default=None,
        description="شروع از این مرحله (پیش‌فرض: discovery)")
    async_run: bool = Field(
        default=False,
        description="اجرای غیرمسدودکننده در پس‌زمینه؛ پیشرفت با GET /runs/{id} خوانده می‌شود")
    metadata: dict = Field(
        default_factory=dict,
        description="بازنویسی فیلدهای متادیتا (قرارداد MTE v1)؛ فیلدهای قفل‌شده محافظت می‌شوند")
    tags: list[str] = Field(
        default_factory=list, max_length=30,
        description="تگ‌های افزودهٔ اپراتور؛ تگ‌های قفل‌شدهٔ برند/منبع حفظ می‌شوند")


class MetadataPrefillRequest(BaseModel):
    """POST /api/v1/video-factory/metadata/prefill body."""

    model_config = ConfigDict(extra="forbid")

    keywords: list[str] = Field(default_factory=list, max_length=20)
    style: str = Field(default="شعر و غزل", max_length=120)
    run_id: str | None = None
    content: dict = Field(default_factory=dict)
    brand: dict = Field(default_factory=dict)
    quality: dict = Field(default_factory=dict)
    platform: dict = Field(default_factory=dict)
    knowledge: dict = Field(default_factory=dict)
    overrides: dict = Field(default_factory=dict)
    tags: list[str] = Field(default_factory=list, max_length=30)


class MetadataValidateRequest(BaseModel):
    """POST /api/v1/video-factory/metadata/validate body."""

    model_config = ConfigDict(extra="forbid")

    values: dict = Field(default_factory=dict)
    tags: list[str] = Field(default_factory=list, max_length=30)


class StageResult(BaseModel):
    """Outcome of a single executed stage."""

    model_config = ConfigDict(extra="forbid")

    key: StageKey
    status: StageStatus
    duration_ms: int
    output: dict = Field(default_factory=dict)
    error: str | None = None
    record_id: str | None = Field(
        default=None, description="شناسهٔ رکورد ذخیره‌شده در Knowledge Store")


class RunResponse(BaseModel):
    """A full or partial factory run."""

    model_config = ConfigDict(extra="forbid")

    id: str
    status: Literal["running", "succeeded", "failed", "partial"]
    keywords: list[str]
    style: str
    source: str
    stages: list[StageResult]
    started_at: str
    finished_at: str | None = None
    duration_ms: int | None = None
    error: str | None = None
    metadata_profile: dict | None = Field(
        default=None,
        description="پروفایل متادیتای حل‌شده (قرارداد MTE v1) برای این اجرا")


class RunSummary(BaseModel):
    """Compact run row for the UI list."""

    model_config = ConfigDict(extra="forbid")

    id: str
    status: str
    keywords: list[str]
    style: str
    source: str
    stage_count: int
    succeeded: int
    failed: int
    started_at: str
    finished_at: str | None = None
    duration_ms: int | None = None


class DiscoveryItem(BaseModel):
    """A candidate video discovered for the factory."""

    model_config = ConfigDict(extra="forbid")

    id: str
    keyword: str
    title: str
    channel: str = ""
    channel_id: str = ""
    video_id: str = ""
    url: str = ""
    views: int = 0
    likes: int = 0
    duration: str = ""
    published_at: str = ""
    description: str = ""
    source: str = "mock-fallback"
    discovered_at: str


class DiscoveryResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")

    items: list[DiscoveryItem]
    count: int
    source: str
    provider_status: dict = Field(default_factory=dict)


class HealthResponse(BaseModel):
    """Capability probe for the factory's external dependencies."""

    model_config = ConfigDict(extra="forbid")

    status: str
    apify_token: bool
    crawlee: bool
    playwright: bool
    ollama: bool
    ffmpeg: bool
    youtube_api: bool
    details: dict = Field(default_factory=dict)


# Catalog mirrors the proposal's three SLA layers and four standard packages.
VIDEO_FACTORY_TIERS = [
    SLATier(
        level="Essential",
        nameFa="Essential — پایه و سریع",
        response_time="24–48 ساعت کاری",
        delivery_time="۳–۵ روز کاری",
        revisions=1,
        team="AI Artist + تدوین‌گر",
        qa_layers=2,
        base_cost_factor=1.0,
    ),
    SLATier(
        level="Professional",
        nameFa="Professional — حرفه‌ای و رشد",
        response_time="4–24 ساعت کاری",
        delivery_time="۵–۱۰ روز کاری",
        revisions=2,
        team="Creative Director + تیم کامل تولید",
        qa_layers=4,
        base_cost_factor=2.0,
    ),
    SLATier(
        level="Enterprise",
        nameFa="Enterprise — سازمانی و تحول",
        response_time="2–4 ساعت (پاسخگویی فوری)",
        delivery_time="جدول زمان‌بندی اختصاصی / سفارشی",
        revisions=0,
        team="تیم اختصاصی + Customer Success Manager",
        qa_layers=4,
        base_cost_factor=4.0,
    ),
]

PRODUCT_PACKAGES = [
    {"code": "X_LAUNCH", "tier": "Essential",
     "outputs": "Discovery + هویت بصری اینستاگرام + ۹–۱۲ تصویر AI + ۲ کاروسل + ۱۲ استوری + تقویم انتشار",
     "pricing": "ثابت پروژه‌ای"},
    {"code": "X_VIDEO_ESSENTIAL", "tier": "Essential",
     "outputs": "Essential + سناریو/استوری‌بورد + ۴ ویدئوی کوتاه AI + ۴ تیزر + کاور",
     "pricing": "ماهانه یا پروژه‌ای بر اساس تعداد ویدئو"},
    {"code": "X_VIDEO_PRO", "tier": "Professional",
     "outputs": "استراتژی کامل + ۸–۱۲ ویدئوی حرفه‌ای + موشن‌دیزاین + نریشن + گزارش تحلیلی",
     "pricing": "ریتینر ماهانه/سالانه با تخفیف حجم"},
    {"code": "X_AI_CONTENT_FACTORY", "tier": "Enterprise",
     "outputs": "استقرار کامل کارخانه محتوا + Production Bible + کتابخانه دارایی + SOP + آموزش تیم",
     "pricing": "لایسنس اولیه + اشتراک ماهانه پلتفرمی (MRR/ARR)"},
]

# The six-stage pipeline manifest — the single source of truth for stage order,
# labels and agent wiring. Both the orchestrator and the UI read this.
PIPELINE_STAGES = [
    {"key": "discovery", "order": 1, "nameFa": "کشف ایده", "nameEn": "Discovery",
     "agent": "discovery-agent", "script": "Scripts/discovery_agent.py",
     "note": "Apify MCP → Crawlee/Playwright محلی → mock"},
    {"key": "content", "order": 2, "nameFa": "تولید اسکریپت", "nameEn": "Content",
     "agent": "content-agent", "script": "Scripts/content_agent.py",
     "note": "Ollama /api/chat با مدل hermes3:3b"},
    {"key": "audio", "order": 3, "nameFa": "تولید موزیک", "nameEn": "Audio",
     "agent": "audio-agent", "script": "Scripts/audio_agent.py",
     "note": "melody غزل مولانا — prompt + مسیر خروجی"},
    {"key": "video", "order": 4, "nameFa": "تولید بصری", "nameEn": "Video",
     "agent": "video-agent", "script": "Scripts/video_agent.py",
     "note": "طرح صحنه + استوری‌بورد"},
    {"key": "assembly", "order": 5, "nameFa": "مونتاژ نهایی", "nameEn": "Assembly",
     "agent": "assembly-agent", "script": "Scripts/assembly_agent.py",
     "note": "video + audio + captions → فایل نهایی"},
    {"key": "publish", "order": 6, "nameFa": "انتشار", "nameEn": "Publish",
     "agent": "publish-agent", "script": "Scripts/publish_agent.py",
     "note": "متادیتای سئو + لینک یوتوب"},
]
