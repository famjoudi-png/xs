"""Video Factory service schemas — SLA tiers, cost estimation, product packages."""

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
        description="ضریب پیچیدگی و حجم")
    ai_compute_cost: float = Field(ge=0, default=0, description="هزینه پردازش AI")
    addons: float = Field(ge=0, default=0, description="خدمات مکمل")


class CostEstimateResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")

    base_cost: float
    total: float
    currency: str = "IRR"
    savings_vs_traditional: float | None = Field(
        default=None, description="صرفه‌جویی تقریبی نسبت به تولید سنتی")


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
     "outputs": "استراتژی کامل + ۸–۱۲ ویدئو حرفه‌ای + موشن‌دیزاین + نریشن + گزارش تحلیلی",
     "pricing": "ریتینر ماهانه/سالانه با تخفیف حجم"},
    {"code": "X_AI_CONTENT_FACTORY", "tier": "Enterprise",
     "outputs": "استقرار کامل کارخانه محتوا + Production Bible + کتابخانه دارایی + SOP + آموزش تیم",
     "pricing": "لایسنس اولیه + اشتراک ماهانه پلتفرمی (MRR/ARR)"},
]
