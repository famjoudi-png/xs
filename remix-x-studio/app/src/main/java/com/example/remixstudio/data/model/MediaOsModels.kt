package com.example.remixstudio.data.model

import java.util.UUID

enum class MediaOsStage(
    val stageNumber: Int,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val iconName: String
) {
    DISCOVERY(
        stageNumber = 1,
        titleEn = "Lead Intake & Discovery",
        titleFa = "۱. پذیرش سرنخ و بریف دیسکاوری",
        descriptionEn = "Business intake, problem definition, client persona & discovery brief.",
        descriptionFa = "شناخت مسئله واقعی، بریف اولیه و کشف اهداف کسب‌وکار",
        iconName = "travel_explore"
    ),
    BRAND_INTELLIGENCE(
        stageNumber = 2,
        titleEn = "Brand Intelligence & Strategy",
        titleFa = "۲. هوش برند و معماری استراتژی",
        descriptionEn = "Brand audit, Content Pillars, Funnel mapping & Media Architecture Blueprint.",
        descriptionFa = "کالبدشکافی برند، تدوین قیف محتوایی و نقشه معماری رسانه",
        iconName = "psychology"
    ),
    CREATIVE_PREPROD(
        stageNumber = 3,
        titleEn = "Creative Brief & Storyboard",
        titleFa = "۳. سناریونویسی و پیش‌تولید",
        descriptionEn = "Scriptwriting, 6-frame storyboard, camera language & AI prompt design.",
        descriptionFa = "طراحی کانسپت خلاق، استوری‌بورد، زبان دوربین و پرامپت‌نویسی",
        iconName = "movie_filter"
    ),
    PRODUCTION(
        stageNumber = 4,
        titleEn = "AI Production & Post-Render",
        titleFa = "۴. تولید AI و پس‌تولید",
        descriptionEn = "Multi-modal AI generation, video synthesis, motion, voice & subtitle grading.",
        descriptionFa = "تولید تصویر/ویدیو هوشمند، تدوین، موشن‌گرافیک و صداگذاری",
        iconName = "auto_awesome"
    ),
    QA_STAGE_GATES(
        stageNumber = 5,
        titleEn = "4-Layer QA & Stage Gates",
        titleFa = "۵. کنترل کیفیت ۴ لایه‌ای و استیج گیت‌ها",
        descriptionEn = "Technical, Creative, Brand & Business QA scorecard with Gate 1-10 approvals.",
        descriptionFa = "ارزیابی ۴ لایه‌ای کیفیت و اخذ تاییدیه‌های ۱۰ گانه استیج گیت",
        iconName = "verified"
    ),
    SLA_DELIVERY(
        stageNumber = 6,
        titleEn = "SLA Commitment & Delivery",
        titleFa = "۶. توافق SLA و بسته تحویل",
        descriptionEn = "Service level tier tracking, Change Control log & master package delivery.",
        descriptionFa = "پایش SLAهای زمانی و کیفیت، مدیریت تغییرات و تحویل بسته نهایی",
        iconName = "local_shipping"
    ),
    PUBLISHING_ANALYTICS(
        stageNumber = 7,
        titleEn = "Publishing & KPI Analytics",
        titleFa = "۷. انتشار و پایش KPI",
        descriptionEn = "Marketing calendar distribution, Reach, Engagement & Lead conversion tracking.",
        descriptionFa = "زمان‌بندی انتشار، سنجش تعامل، نرخ تبدیل و ROI کمپین",
        iconName = "analytics"
    ),
    KNOWLEDGE_CAPTURE(
        stageNumber = 8,
        titleEn = "Knowledge Capture & IP Output",
        titleFa = "۸. ثبت دانش، تولید SOP و X IP",
        descriptionEn = "Lessons learned extraction, SOP generation, prompt registry & case study export.",
        descriptionFa = "استخراج درس‌آموخته‌ها، تولید SOP جدید و ثبت دارایی در X IP",
        iconName = "menu_book"
    )
}

enum class QaLayer(val titleEn: String, val titleFa: String, val weightPercent: Int) {
    TECHNICAL("Technical Quality", "کیفیت فنی و خروجی", 25),
    CREATIVE("Creative Quality", "کیفیت خلاقه و داستان‌سرایی", 30),
    BRAND("Brand Alignment", "انطباق با هویت برند", 25),
    BUSINESS("Business Impact", "ارزش تجاری و اثربخشی", 20)
}

data class QaCheckitem(
    val id: String = UUID.randomUUID().toString(),
    val layer: QaLayer,
    val titleEn: String,
    val titleFa: String,
    val isPassed: Boolean = false,
    val notes: String = ""
)

enum class StageGateStatus(val labelEn: String, val labelFa: String) {
    APPROVED("Approved", "تایید شده"),
    PENDING("Pending Review", "در انتظار بررسی"),
    REVISION_REQUIRED("Revision Required", "نیازمند اصلاح")
}

data class MediaOsStageGate(
    val gateNumber: Int,
    val titleEn: String,
    val titleFa: String,
    val requiredOutputEn: String,
    val requiredOutputFa: String,
    val status: StageGateStatus = StageGateStatus.PENDING,
    val approverRole: String = "Creative Director"
)

enum class SlaTier(val titleEn: String, val titleFa: String, val responseHours: Int, val resolutionDays: Int) {
    ESSENTIAL("Essential Tier", "سطح پایه (Essential)", 24, 5),
    PROFESSIONAL("Professional Tier", "سطح حرفه‌ای (Professional)", 8, 3),
    RETAINER("Strategic Retainer", "سطح اختصاصی (Retainer)", 4, 2),
    ENTERPRISE("Enterprise OS", "سطح سازمانی (Enterprise)", 2, 1)
}

data class SlaCommitmentData(
    val tier: SlaTier = SlaTier.PROFESSIONAL,
    val responseTimeHours: Int = 4,
    val resolutionTimeDays: Int = 2,
    val clientCsatScore: Float = 4.8f,
    val changeRequestsCount: Int = 1,
    val onTimeDeliveryRate: Int = 98
)

data class KnowledgeCaptureData(
    val lessonsLearnedEn: String = "",
    val lessonsLearnedFa: String = "",
    val generatedSopTitle: String = "",
    val generatedSopContent: String = "",
    val registeredPrompt: String = "",
    val caseStudySummary: String = "",
    val reusabilityScore: Int = 92
)

data class DiscoveryBriefData(
    val clientName: String = "",
    val brandIndustry: String = "",
    val coreBusinessProblem: String = "",
    val targetAudiencePersona: String = "",
    val primaryKpi: String = "Brand Awareness & Lead Gen",
    val budgetTier: String = "Professional ($$)",
    val deadlineDate: String = "2026-09-15"
)

data class BrandStrategyData(
    val brandPositioning: String = "",
    val toneOfVoice: String = "Premium, Visionary, Strategic",
    val contentPillars: List<String> = listOf("Product Intelligence", "Customer Stories", "Technical Authority", "Lifestyle"),
    val funnelStageFocus: String = "Trust & Conversion",
    val mediaBlueprintArchitecture: String = ""
)
