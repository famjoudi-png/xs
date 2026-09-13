package com.example.remixstudio.data.model

import java.util.UUID

enum class StudioHub(val titleEn: String, val titleFa: String, val iconName: String) {
    X_ARCHITECTURY("X Architectury", "ایکس آرکیتکچری (معماری برند)", "account_tree"),
    X_CREATIVE("X Creative", "ایکس کریتیو (استراتژی خلاق)", "palette"),
    X_MEDIA("X Media", "ایکس مدیا (شبکه رسانه)", "podcasts"),
    X_PRODUCTION("X Production", "ایکس پروداکشن (تولید ویدیو AI)", "movie"),
    X_DIGITAL("X Digital", "ایکس دیجیتال (محصولات دیجیتال)", "devices"),
    X_EXPERIENCE("X Experience", "ایکس اکسپرینس (طراحی تجربه)", "touch_app"),
    X_ADVERTISING("X Advertising", "ایکس ادورتایزینگ (کمپین‌ها)", "campaign"),
    X_AI_LAB("X AI Lab", "ایکس آزمایشگاه AI", "auto_awesome")
}

enum class ProjectStatus(val labelEn: String, val labelFa: String) {
    DRAFT("Draft", "پیش‌نویس"),
    IN_PROGRESS("In Progress", "در حال اجرا"),
    COMPLETED("Completed", "تکمیل شده"),
    REMIXED("Remixed", "ریمیکس شده"),
    PUBLISHED("Published", "منتشر شده"),
    ARCHIVED("Archived", "آرشیو شده")
}

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val hubRole: String = "Creative Director",
    val isGuest: Boolean = false,
    val isAdmin: Boolean = true,
    val roles: List<String> = if (isAdmin) listOf("admin", "cms_admin", "editor") else listOf("client"),
    val customClaims: Map<String, Any> = if (isAdmin) mapOf("admin" to true, "cms_portal" to true) else emptyMap(),
    val createdAt: Long = System.currentTimeMillis()
) {
    fun hasAdminAccess(): Boolean {
        return isAdmin || 
               roles.contains("admin") || 
               roles.contains("cms_admin") || 
               customClaims["admin"] == true || 
               customClaims["cms_portal"] == true ||
               hubRole.contains("Admin", ignoreCase = true)
    }
}

data class ProjectComment(
    val id: String = UUID.randomUUID().toString(),
    val authorName: String = "Creative Director",
    val authorRole: String = "Team Lead",
    val milestoneTag: String = "General",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

enum class ActivityType {
    EDIT,
    STATUS_CHANGE,
    COMMENT_ADDED,
    MILESTONE_UPDATED,
    CREATED,
    FILE_ADDED
}

enum class TaskPriority(val labelEn: String, val labelFa: String, val colorHex: Long) {
    HIGH("High Priority", "اولویت بالا", 0xFFFF5252),
    MEDIUM("Medium Priority", "اولویت متوسط", 0xFFFFB74D),
    LOW("Low Priority", "اولویت پایین", 0xFF66BB6A)
}

enum class TaskStatus(val labelEn: String, val labelFa: String) {
    TODO("To Do", "در انتظار انجام"),
    IN_PROGRESS("In Progress", "در حال انجام"),
    IN_REVIEW("In Review", "در حال بررسی"),
    DONE("Done", "تکمیل شده")
}

data class ProjectTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val description: String = "",
    val assigneeName: String = "Creative Director",
    val assigneeRole: String = "Lead",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val status: TaskStatus = TaskStatus.TODO,
    val dueDate: String = "2026-08-30",
    val estimatedHours: Double = 8.0,
    val loggedHours: Double = 0.0
)

fun ProjectTask.isOverdue(): Boolean {
    if (status == TaskStatus.DONE) return false
    if (dueDate.isBlank()) return false
    return try {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val dueTime = sdf.parse(dueDate)?.time ?: return false
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        dueTime < cal.timeInMillis
    } catch (_: Exception) {
        false
    }
}

data class ProjectProposal(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String = "",
    val projectTitle: String = "",
    val clientName: String = "Enterprise Partner",
    val executiveSummary: String = "",
    val proposedScope: String = "",
    val timelineWeeks: Int = 4,
    val estimatedCostUsd: Double = 5000.0,
    val deliverables: List<String> = emptyList(),
    val generatedAt: Long = System.currentTimeMillis()
)

fun defaultProjectTasks(): List<ProjectTask> = listOf(
    ProjectTask(
        title = "Client Discovery Brief & Scope Alignment",
        description = "Extract core business goals and document initial project constraints",
        assigneeName = "Lead Producer",
        priority = TaskPriority.HIGH,
        status = TaskStatus.DONE,
        estimatedHours = 10.0,
        loggedHours = 10.0
    ),
    ProjectTask(
        title = "AI Model Prompting & Creative Storyboard",
        description = "Render 6-frame visual storyboard using Higgsfield & Midjourney prompts",
        assigneeName = "Creative Director",
        priority = TaskPriority.HIGH,
        status = TaskStatus.IN_PROGRESS,
        estimatedHours = 16.0,
        loggedHours = 8.0
    ),
    ProjectTask(
        title = "Jetpack Compose UI & Firestore Wiring",
        description = "Connect real-time state management and cloud Firestore sync",
        assigneeName = "Motion Designer",
        priority = TaskPriority.MEDIUM,
        status = TaskStatus.TODO,
        estimatedHours = 20.0,
        loggedHours = 0.0
    )
)

data class ActivityItem(
    val id: String = UUID.randomUUID().toString(),
    val actorName: String = "System",
    val type: ActivityType = ActivityType.EDIT,
    val descriptionEn: String = "",
    val descriptionFa: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

enum class AccessRole(val labelEn: String, val labelFa: String, val colorHex: Long) {
    OWNER("Owner", "مالک پروژه", 0xFF00E5FF),
    ADMIN("Admin", "مدیر ارشد", 0xFFAB47BC),
    WRITE("Write", "ویرایش‌گر", 0xFFFFB74D),
    READ("Read", "مشاهده‌گر", 0xFF66BB6A)
}

data class ProjectMemberAccess(
    val userId: String = "",
    val userEmail: String = "",
    val displayName: String = "Team Member",
    val role: AccessRole = AccessRole.WRITE,
    val assignedAt: Long = System.currentTimeMillis()
)

data class ErpFinancials(
    val estimatedBudgetUsd: Double = 5000.0,
    val actualSpentUsd: Double = 2350.0,
    val allocatedHours: Double = 120.0,
    val loggedHours: Double = 42.5,
    val hourlyRateUsd: Double = 75.0,
    val currencySymbol: String = "$"
)

data class ErpResourceAllocation(
    val memberName: String,
    val roleTitle: String,
    val assignedTasksCount: Int,
    val workloadPercentage: Int,
    val avatarColorHex: Long
)

data class ProjectMilestone(
    val id: String = UUID.randomUUID().toString(),
    val titleEn: String = "",
    val titleFa: String = "",
    val isCompleted: Boolean = false,
    val orderIndex: Int = 0,
    val comments: List<ProjectComment> = emptyList(),
    val timeSpentSeconds: Long = 0L,
    val isTimerRunning: Boolean = false,
    val timerStartTimeMillis: Long = 0L,
    val dueDateString: String = "2026-08-15"
)

data class TaskReminder(
    val id: String = UUID.randomUUID().toString(),
    val taskId: String = "",
    val taskTitle: String = "",
    val projectTitle: String = "",
    val triggerTimeMillis: Long = System.currentTimeMillis() + 10 * 60 * 1000L,
    val reminderNote: String = "",
    val isTriggered: Boolean = false
)

data class ProjectTemplate(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val hub: StudioHub,
    val defaultTags: List<String>,
    val defaultContent: String,
    val defaultMilestones: List<ProjectMilestone>
)

data class ProjectVersion(
    val versionId: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = "",
    val description: String = "",
    val authorName: String = "Director",
    val timestamp: Long = System.currentTimeMillis()
)

enum class StrategyPhase(val titleEn: String, val titleFa: String, val descriptionEn: String, val descriptionFa: String) {
    DISCOVERY("Discovery", "کشف و شناسایی", "Define business goals, client brief, and problem statement", "تعریف اهداف کسب‌وکار، بریف مشتری و بیانیه مسئله"),
    RESEARCH("Research", "تحقیق و تحلیل", "Market analysis, audience persona audit, and competitor mapping", "تحلیل بازار، بررسی پرسونای مخاطب و تحلیل رقبا"),
    IDEATION("Ideation", "ایده‌پردازی و سناریو", "Brainstorm concepts, scriptwriting, and visual storyboarding", "طراحی کانسپت، سناریونویسی و استوری‌بورد بصری"),
    EXECUTION("Execution", "اجرا و انتشار", "AI production asset rendering, post-production, and delivery", "تولید دارایی‌های AI، تدوین نهایی و انتشار")
}

data class StrategyCheckitem(
    val id: String = UUID.randomUUID().toString(),
    val phase: StrategyPhase = StrategyPhase.DISCOVERY,
    val titleEn: String = "",
    val titleFa: String = "",
    val isCompleted: Boolean = false,
    val linkedTaskId: String = "",
    val comments: List<ProjectComment> = emptyList(),
    val timeSpentSeconds: Long = 0L,
    val isTimerRunning: Boolean = false,
    val timerStartTimeMillis: Long = 0L
)

fun defaultStrategyCheckitems(): List<StrategyCheckitem> = listOf(
    // Discovery Phase
    StrategyCheckitem(phase = StrategyPhase.DISCOVERY, titleEn = "Client Discovery Brief & Questionnaire Intake", titleFa = "تکمیل بریف کشف و پرسش‌نامه نیازمندی‌های مشتری", isCompleted = true, linkedTaskId = "m1"),
    StrategyCheckitem(phase = StrategyPhase.DISCOVERY, titleEn = "Business Goals & Primary KPI Alignment", titleFa = "تطبیق اهداف کلیدی کسب‌وکار و شاخص‌های عملکرد", isCompleted = true, linkedTaskId = "m1"),
    StrategyCheckitem(phase = StrategyPhase.DISCOVERY, titleEn = "Core Problem Statement & Budget Scope Definition", titleFa = "تعریف بیانیه مسئله اصلی و محدوده بودجه", isCompleted = false, linkedTaskId = "m1"),
    
    // Research Phase
    StrategyCheckitem(phase = StrategyPhase.RESEARCH, titleEn = "Target Persona Audit & Demographic Analysis", titleFa = "بررسی عمیق پرسونای مخاطب هدف و دموگرافی", isCompleted = true, linkedTaskId = "m2"),
    StrategyCheckitem(phase = StrategyPhase.RESEARCH, titleEn = "Competitor Landscape & Market Benchmark Mapping", titleFa = "تحلیل رقبا و بنچ‌مارک بازارهای همتا", isCompleted = false, linkedTaskId = "m2"),
    StrategyCheckitem(phase = StrategyPhase.RESEARCH, titleEn = "Cultural Context & Regional Trend Audit", titleFa = "تحلیل بافت فرهنگی و ترندهای منطقه‌ای", isCompleted = false, linkedTaskId = "m2"),
    
    // Ideation Phase
    StrategyCheckitem(phase = StrategyPhase.IDEATION, titleEn = "Strategic Positioning & Messaging Matrix", titleFa = "تدوین ماتریس جایگاه‌یابی استراتژیک و پیام", isCompleted = true, linkedTaskId = "m3"),
    StrategyCheckitem(phase = StrategyPhase.IDEATION, titleEn = "Creative Scriptwriting & Narrative Arc Definition", titleFa = "سناریونویسی خلاق و ساختار روایت سینمایی", isCompleted = false, linkedTaskId = "m3"),
    StrategyCheckitem(phase = StrategyPhase.IDEATION, titleEn = "6-Frame AI Storyboard & Visual Style Guide", titleFa = "استوری‌بورد شش فریمی و راهنمای استایل بصری", isCompleted = false, linkedTaskId = "m3"),
    
    // Execution Phase
    StrategyCheckitem(phase = StrategyPhase.EXECUTION, titleEn = "AI Camera Stack & Generative Asset Render", titleFa = "تولید رندرهای اولیه توسط موتورهای مولد AI", isCompleted = false, linkedTaskId = "m4"),
    StrategyCheckitem(phase = StrategyPhase.EXECUTION, titleEn = "Post-Production Editing & Audio Mix Normalization", titleFa = "تدوین نهایی، صداگذاری و نرمال‌سازی صوتی", isCompleted = false, linkedTaskId = "m4"),
    StrategyCheckitem(phase = StrategyPhase.EXECUTION, titleEn = "4-Layer QA Scorecard & Final Delivery Sign-Off", titleFa = "ارزیابی ۴ لایه‌ای کیفی و تاییدیه تحویل نهایی", isCompleted = false, linkedTaskId = "m4")
)

data class CreativeProject(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val hub: StudioHub = StudioHub.X_CREATIVE,
    val category: String = "Brand Strategy",
    val status: ProjectStatus = ProjectStatus.DRAFT,
    val tags: List<String> = emptyList(),
    val content: String = "",
    val aiPromptUsed: String = "",
    val coverStylePrompt: String = "",
    val iconUrl: String = "",
    val completionProgress: Int = 78,
    val healthScore: Int = 94,
    val comments: List<ProjectComment> = emptyList(),
    val activities: List<ActivityItem> = emptyList(),
    val milestones: List<ProjectMilestone> = emptyList(),
    val reminders: List<TaskReminder> = emptyList(),
    val versions: List<ProjectVersion> = emptyList(),
    val templateId: String = "",
    val deadline: String = "2026-09-01",
    val isStarred: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val cloudSynced: Boolean = true,
    val currentPhaseNumber: Int = 1,
    val gateApprovalRecords: List<GateApprovalRecord> = emptyList(),
    val activeMediaOsStage: MediaOsStage = MediaOsStage.DISCOVERY,
    val discoveryBrief: DiscoveryBriefData = DiscoveryBriefData(),
    val brandStrategy: BrandStrategyData = BrandStrategyData(),
    val qaCheckitems: List<QaCheckitem> = defaultQaItems(),
    val stageGates: List<MediaOsStageGate> = defaultStageGates(),
    val slaCommitment: SlaCommitmentData = SlaCommitmentData(),
    val knowledgeCapture: KnowledgeCaptureData = KnowledgeCaptureData(),
    val strategyCheckitems: List<StrategyCheckitem> = defaultStrategyCheckitems(),
    val accessControlList: List<ProjectMemberAccess> = listOf(
        ProjectMemberAccess(displayName = "Creative Director (Owner)", role = AccessRole.OWNER),
        ProjectMemberAccess(userEmail = "lead@xstudio.ai", displayName = "Lead Producer", role = AccessRole.ADMIN),
        ProjectMemberAccess(userEmail = "editor@xstudio.ai", displayName = "Motion Designer", role = AccessRole.WRITE)
    ),
    val collaborators: List<String> = listOf("lead@xstudio.ai", "editor@xstudio.ai"),
    val erpFinancials: ErpFinancials = ErpFinancials(),
    val teamWorkload: List<ErpResourceAllocation> = listOf(
        ErpResourceAllocation("Creative Director", "Director", 5, 85, 0xFF00E5FF),
        ErpResourceAllocation("Lead Producer", "Admin", 4, 70, 0xFFAB47BC),
        ErpResourceAllocation("Motion Designer", "Editor", 6, 92, 0xFFFFB74D)
    ),
    val tasks: List<ProjectTask> = defaultProjectTasks(),
    val proposals: List<ProjectProposal> = emptyList()
)

fun defaultProjectTemplates(): List<ProjectTemplate> = listOf(
    ProjectTemplate(
        id = "tpl_cinematic_video",
        titleEn = "Cinematic AI Video Campaign",
        titleFa = "کمپین ویدیویی سینمایی AI",
        descriptionEn = "Complete 8K generative video workflow: AI Camera Stack, Higgsfield motion, color grading & 4K delivery",
        descriptionFa = "ورک‌فلوی کامل تولید ویدیوی مولد AI شامل شات‌لیست دوربین، موشن و تدوین سینمایی",
        hub = StudioHub.X_PRODUCTION,
        defaultTags = listOf("Video", "AI Motion", "Cinematic", "X Production"),
        defaultContent = "# Cinematic AI Video Campaign\n\n## Narrative Arc\n1. Hook (First 3 seconds)\n2. World Building & Atmosphere\n3. Core Climax & Emotional Twist\n4. Brand Resolution & CTA\n\n## Camera Stack\n- Lens: 35mm Anamorphic\n- Movement: Dolly Zoom / Orbit Orbiting Slow\n- Lighting: Midnight Cyberpunk Cyber-Turquoise",
        defaultMilestones = listOf(
            ProjectMilestone(titleEn = "Scriptwriting & Narrative Arc", titleFa = "سناریونویسی و ساختار روایت", dueDateString = "2026-08-10"),
            ProjectMilestone(titleEn = "6-Frame AI Storyboard Render", titleFa = "استوری‌بورد ۶ فریمی AI", dueDateString = "2026-08-14"),
            ProjectMilestone(titleEn = "Raw Generative Assets & Voiceover", titleFa = "رندر دارایی‌های مولد و صداگذاری", dueDateString = "2026-08-18"),
            ProjectMilestone(titleEn = "Master 4K Edit & Sound Design", titleFa = "تدوین ۴K نهایی و صداگذاری استودیو", dueDateString = "2026-08-22")
        )
    ),
    ProjectTemplate(
        id = "tpl_saas_launch",
        titleEn = "SaaS AI Product Launch OS",
        titleFa = "سیستم راه‌اندازی محصول دیجیتال AI",
        descriptionEn = "End-to-end launch system: UI/UX, landing page, conversion funnel & automated onboarding",
        descriptionFa = "سیستم کامل لانچ محصول دیجیتال شامل طراحی UI/UX، لندینگ پیج، قیف فروش و آنبوردینگ",
        hub = StudioHub.X_DIGITAL,
        defaultTags = listOf("SaaS", "Digital Product", "UI/UX", "Launch"),
        defaultContent = "# SaaS AI Product Launch OS\n\n## System Architecture\n- Core Engine: AI Workflow Processing\n- UI Framework: Jetpack Compose / M3 Dark Mode\n- Data Layer: Firestore Cloud Sync\n\n## Conversion Funnel\n1. Hero Call to Action\n2. Interactive Product Demo\n3. Social Proof & Case Studies\n4. Enterprise Pricing Calculator",
        defaultMilestones = listOf(
            ProjectMilestone(titleEn = "Product Wireframes & System Architecture", titleFa = "وایرفریم‌های محصول و معماری سیستم", dueDateString = "2026-08-12"),
            ProjectMilestone(titleEn = "High-Fidelity UI Design & Design Tokens", titleFa = "طراحی رابط کاربری و توکن‌های بصری", dueDateString = "2026-08-16"),
            ProjectMilestone(titleEn = "Front-End Integration & API Wiring", titleFa = "پیاده‌سازی فرانت‌اند و اتصال API", dueDateString = "2026-08-20"),
            ProjectMilestone(titleEn = "QA Testing & Global Launch", titleFa = "ارزیابی کیفی و انتشار جهانی", dueDateString = "2026-08-25")
        )
    ),
    ProjectTemplate(
        id = "tpl_brand_identity",
        titleEn = "Brand Identity & Architecture OS",
        titleFa = "سیستم معماری و هویت بصری برند",
        descriptionEn = "Comprehensive brand guidelines, typography scale, tone of voice & messaging matrix",
        descriptionFa = "دفترچه برند جامع، مقیاس تایپوگرافی، ماتریس پیام‌رسانی و هویت بصری یکپارچه",
        hub = StudioHub.X_ARCHITECTURY,
        defaultTags = listOf("Brand Identity", "Design System", "Architecture"),
        defaultContent = "# Brand Identity & Architecture OS\n\n## Brand DNA\n- Vision: Leading the AI Creative Revolution\n- Primary Palette: Midnight Space Navy & Copper\n- Tone of Voice: Strategic, Visionary, Calm, Premium\n\n## Messaging Matrix\n- B2B Enterprise: Strategic Efficiency & Unmatched Craft\n- B2C Audience: Empowering Creative Freedom",
        defaultMilestones = listOf(
            ProjectMilestone(titleEn = "Brand Audit & Discovery Brief", titleFa = "کالبدشکافی برند و بریف اولیه", dueDateString = "2026-08-11"),
            ProjectMilestone(titleEn = "Visual Identity Concepts & Logo System", titleFa = "کانسپت‌های هویت بصری و لوگومارک", dueDateString = "2026-08-15"),
            ProjectMilestone(titleEn = "Brand Guidelines Book & Design Tokens", titleFa = "کتاب هویت برند و توکن‌های طراحی", dueDateString = "2026-08-19"),
            ProjectMilestone(titleEn = "Brand Kit Handoff & Assets Export", titleFa = "تحویل پکیج کامل برند به کارفرما", dueDateString = "2026-08-24")
        )
    ),
    ProjectTemplate(
        id = "tpl_social_growth",
        titleEn = "Social Media Omni-Channel Growth",
        titleFa = "کمپین رشد همه‌جانبه شبکه‌های اجتماعی",
        descriptionEn = "Omni-channel viral content strategy, short-form reels scripts & publishing schedule",
        descriptionFa = "استراتژی محتوای ویروسی، سناریوهای ریلز کوتاه‌مدت و تقویم انتشار خودکار",
        hub = StudioHub.X_ADVERTISING,
        defaultTags = listOf("Social Media", "Reels", "Growth", "Marketing"),
        defaultContent = "# Social Media Growth Campaign\n\n## Content Pillars\n1. Educational AI Hacks (40%)\n2. Case Studies & Behind The Scenes (30%)\n3. Visionary Thought Leadership (20%)\n4. Direct Product CTA (10%)\n\n## Production Rhythm\n- 15 Short-form Reels per month\n- 4 Carousel Knowledge Guides",
        defaultMilestones = listOf(
            ProjectMilestone(titleEn = "Content Strategy & Audience Audit", titleFa = "استراتژی محتوا و بررسی مخاطبان", dueDateString = "2026-08-09"),
            ProjectMilestone(titleEn = "15 Short-Form Reels Scripts Writing", titleFa = "سناریونویسی ۱۵ ریلز کوتاه‌مدت", dueDateString = "2026-08-13"),
            ProjectMilestone(titleEn = "Batch Video Production & AI Voiceover", titleFa = "تولید دسته‌ای ویدیوها و صداگذاری", dueDateString = "2026-08-17"),
            ProjectMilestone(titleEn = "Publishing Calendar & Ad Campaign Launch", titleFa = "تقویم انتشار و شروع کمپین تبلیغاتی", dueDateString = "2026-08-21")
        )
    )
)

fun defaultQaItems(): List<QaCheckitem> = listOf(
    QaCheckitem(layer = QaLayer.TECHNICAL, titleEn = "4K Render & Bitrate Integrity", titleFa = "رزولوشن 4K و بیت‌ریت خروجی استاندارد", isPassed = true),
    QaCheckitem(layer = QaLayer.TECHNICAL, titleEn = "Audio Loudness & Studio Mix Normalized (-14 LUFS)", titleFa = "نرمال‌سازی صدای استودیو و نویزگیری (-14 LUFS)", isPassed = true),
    QaCheckitem(layer = QaLayer.CREATIVE, titleEn = "Story Arc & Hook (First 3 Seconds Rule)", titleFa = "قلاب اولیه ۳ ثانیه‌ای و کشش روایت", isPassed = true),
    QaCheckitem(layer = QaLayer.CREATIVE, titleEn = "Dynamic Pacing & Emotional Resonance", titleFa = "ریتم حرکتی و برانگیختگی احساسی مخاطب", isPassed = false),
    QaCheckitem(layer = QaLayer.BRAND, titleEn = "Visual Identity & M3 Color Hierarchy", titleFa = "انطباق هویت بصری و رنگ‌بندی برند", isPassed = true),
    QaCheckitem(layer = QaLayer.BRAND, titleEn = "Tone of Voice & Messaging Consistency", titleFa = "انطباق لحن گفتار و پیام کلیدی برند", isPassed = true),
    QaCheckitem(layer = QaLayer.BUSINESS, titleEn = "Call to Action (CTA) Clarity & Funnel Link", titleFa = "وضوح دعوت به اقدام (CTA) و اتصال به قیف فروش", isPassed = true),
    QaCheckitem(layer = QaLayer.BUSINESS, titleEn = "ROI Potential & Lead Conversion Score", titleFa = "سنجش بازگشت سرمایه و نرخ تبدیل سرنخ", isPassed = false)
)

fun defaultStageGates(): List<MediaOsStageGate> = listOf(
    MediaOsStageGate(1, "Discovery Approval", "تاییدیه فاز دیسکاوری", "Discovery Brief & Client Persona", "بریف دیسکاوری و پرسونا", StageGateStatus.APPROVED),
    MediaOsStageGate(2, "Brand Strategy Gate", "تاییدیه استراتژی برند", "Brand Audit & Content Pillars", "کالبدشکافی برند و ستون‌های محتوا", StageGateStatus.APPROVED),
    MediaOsStageGate(3, "Creative Direction Gate", "تاییدیه ایده و سناریو", "Scriptwriting & 6-Frame Storyboard", "سناریو و استوری‌بورد شش فریمی", StageGateStatus.APPROVED),
    MediaOsStageGate(4, "Pre-Production Package Gate", "پکیج پیش‌تولید", "Shot List & AI Prompt Registry", "شات‌لیست و ثبت پرامپت‌ها", StageGateStatus.APPROVED),
    MediaOsStageGate(5, "Raw AI Asset Review Gate", "تاییدیه دارایی‌های اولیه AI", "Raw Upscaled Renders & Voice Over", "رندرهای باکیفیت و صداگذاری اولیه", StageGateStatus.APPROVED),
    MediaOsStageGate(6, "Post-Production Master Render", "تاییدیه رندر نهایی پس‌تولید", "Edited Video with Subtitles & Motion", "تدوین نهایی همراه با زیرنویس و موشن", StageGateStatus.PENDING),
    MediaOsStageGate(7, "4-Layer QA Scorecard Gate", "تاییدیه چک‌لیست ۴ لایه‌ای QA", "QA Score > 90%", "امتیاز کیفی بالای ۹۰٪", StageGateStatus.PENDING),
    MediaOsStageGate(8, "Client SLA Approval Gate", "تاییدیه نهایی کارفرما (SLA)", "Signed Acceptance & Change Log", "فرم تحویل کارفرما و لاگ تغییرات", StageGateStatus.PENDING),
    MediaOsStageGate(9, "Distribution & Marketing Calendar Gate", "تاییدیه زمان‌بندی انتشار", "Social Captions & Scheduled Posts", "کپشن‌های سوشال و تقویم انتشار", StageGateStatus.PENDING),
    MediaOsStageGate(10, "Knowledge & SOP Generation Gate", "تاییدیه ثبت دانش و SOP", "Lessons Learned & Case Study Export", "ثبت درس‌آموخته‌ها و خروجی Case Study", StageGateStatus.PENDING)
)

enum class ErrorType {
    NETWORK_TIMEOUT,
    AI_SERVICE_FAILURE,
    AUTH_FAILURE,
    PERSISTENCE_ERROR,
    UNKNOWN
}

data class StudioError(
    val type: ErrorType,
    val messageEn: String,
    val messageFa: String,
    val code: String = "ERR_500",
    val isRetryable: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
