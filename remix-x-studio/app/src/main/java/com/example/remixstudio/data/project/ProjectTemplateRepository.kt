package com.example.remixstudio.data.project

import com.example.remixstudio.data.model.ProjectMilestone
import com.example.remixstudio.data.model.ProjectTemplate
import com.example.remixstudio.data.model.StudioHub

/**
 * Provider repository for default starter templates across all 8 Studio Hubs.
 * Used in the /project new command flow, template selection dialogs, and workspace initialization.
 */
object ProjectTemplateRepository {

    val templates: List<ProjectTemplate> = listOf(
        // 1. X ARCHITECTURY
        ProjectTemplate(
            id = "template_architectury_1",
            titleEn = "X Brand Architecture & Design Tokens",
            titleFa = "معماری برند ایکس و توکن‌های دیزاین",
            descriptionEn = "RTL layout grids, color matrices, glassmorphism UI tokens, and visual identity guidelines.",
            descriptionFa = "شبکه‌های چیدمان راست‌چین، ماتریس رنگی، توکن‌های گلاسمورفیسم و دستورالعمل هویت بصری.",
            hub = StudioHub.X_ARCHITECTURY,
            defaultTags = listOf("Architecture", "DesignTokens", "RTLGrid", "Glassmorphism"),
            defaultContent = """
                # X ARCHITECTURY BRAND MATRIX
                
                ## 1. Visual DNA Design Tokens
                - Base Canvas: Midnight Black (`#090A0F`)
                - Secondary Panel: Deep Space Navy (`#0E1117`)
                - Primary Accent: Turquoise Glow (`#00D2FF`)
                - Secondary Accent: Copper (`#D48C46`)
                - Glass Surface: `#1A1E29` with 16dp blur & 1.5dp border opacity
                
                ## 2. RTL Grid & Spacing
                - 8dp Spacing System: 8dp, 16dp, 24dp, 32dp, 48dp
                - Persian Baseline Alignment: Preferred line-height multiplier 1.6x
                - Touch Targets: Minimum 48dp x 48dp accessibility standard
            """.trimIndent(),
            defaultMilestones = listOf(
                ProjectMilestone(id = "m_arch_1", titleEn = "Design Token Audit", titleFa = "ممیزی توکن‌های دیزاین", isCompleted = false, orderIndex = 0),
                ProjectMilestone(id = "m_arch_2", titleEn = "RTL Layout Grid Matrix", titleFa = "ماتریس گرید چیدمان راست‌چین", isCompleted = false, orderIndex = 1),
                ProjectMilestone(id = "m_arch_3", titleEn = "Glassmorphism Component Library", titleFa = "کتابخانه کامپوننت‌های گلاسمورفیسم", isCompleted = false, orderIndex = 2)
            )
        ),

        // 2. X CREATIVE
        ProjectTemplate(
            id = "template_creative_1",
            titleEn = "Persian Brand Identity & Storytelling",
            titleFa = "هویت برند و روایت‌گری معمارانه فارسی",
            descriptionEn = "Strategic brand positioning, Persian typography rules, and narrative frameworks.",
            descriptionFa = "جایگاه‌یابی استراتژیک برند، قوانین تایپوگرافی فارسی و چارچوب‌های روایت‌گری.",
            hub = StudioHub.X_CREATIVE,
            defaultTags = listOf("BrandStrategy", "PersianTypography", "Storytelling", "Identity"),
            defaultContent = """
                # X CREATIVE STRATEGY BLUEPRINT
                
                ## 1. Brand Mission & Identity
                - Identity: Creative Civilization Operating System
                - Tone: Strategic, Intelligent, Calm, Premium, Visionary
                - Language: Persian-First (RTL-native) with bilingual compatibility
                
                ## 2. Narrative Structure
                - Hook: High-impact opening statement respecting cultural context.
                - Value Proposition: Modular AI capabilities solving workflow bottlenecks.
                - Call to Action: Conversion pathway to X Studio ecosystem.
            """.trimIndent(),
            defaultMilestones = listOf(
                ProjectMilestone(id = "m_crea_1", titleEn = "Brand Strategy Definition", titleFa = "تعریف استراتژی اصلی برند", isCompleted = false, orderIndex = 0),
                ProjectMilestone(id = "m_crea_2", titleEn = "Persian Typography Scale", titleFa = "مقیاس تایپوگرافی معمارانه فارسی", isCompleted = false, orderIndex = 1),
                ProjectMilestone(id = "m_crea_3", titleEn = "Brand Book Release", titleFa = "انتشار کتابچه راهنمای برند", isCompleted = false, orderIndex = 2)
            )
        ),

        // 3. X MEDIA
        ProjectTemplate(
            id = "template_media_1",
            titleEn = "Media Network & Editorial Publishing OS",
            titleFa = "شبکه رسانه‌ای و سیستم نشر سرمقاله‌ای",
            descriptionEn = "Digital publishing engine, social storytelling carousels, and news distribution system.",
            descriptionFa = "موتور تولید و نشر دیجیتال، کاروسل‌های داستان‌سرایی شبکه‌های اجتماعی و توزیع خبر.",
            hub = StudioHub.X_MEDIA,
            defaultTags = listOf("MediaOS", "Publishing", "ContentDistribution", "Editorial"),
            defaultContent = """
                # X MEDIA EDITORIAL CALENDAR & CONTENT PIPELINE
                
                ## 1. Content Taxonomy
                - Executive Analysis Reports
                - Social Storytelling Carousels
                - Tech Founder Interviews
                - Interactive Infographics
                
                ## 2. Distribution Channels
                - X Studio Portal & Journal
                - Telegram Broadcast Network
                - LinkedIn Professional Articles
            """.trimIndent(),
            defaultMilestones = listOf(
                ProjectMilestone(id = "m_med_1", titleEn = "Editorial Calendar Setup", titleFa = "تنظیم تقویم محتوایی سرمقاله‌ای", isCompleted = false, orderIndex = 0),
                ProjectMilestone(id = "m_med_2", titleEn = "Social Carousel Templates", titleFa = "قالب‌های داستان‌سرایی شبکه‌های اجتماعی", isCompleted = false, orderIndex = 1),
                ProjectMilestone(id = "m_med_3", titleEn = "Journal Article Release", titleFa = "انتشار مقالات تحلیل استراتژیک", isCompleted = false, orderIndex = 2)
            )
        ),

        // 4. X PRODUCTION
        ProjectTemplate(
            id = "template_production_1",
            titleEn = "AI Video Production & Director Brief",
            titleFa = "تولید ویدیوی AI و بریف کارگردانی سینمایی",
            descriptionEn = "Higgsfield camera stacks, prompt sequences, scene shot lists, and audio directions.",
            descriptionFa = "استک‌های دوربین هگزفیلد، پرامپت‌های تسلسلی، استوری‌بورد و مدیریت صدا.",
            hub = StudioHub.X_PRODUCTION,
            defaultTags = listOf("AIVideo", "DirectorBrief", "Higgsfield", "CameraStack"),
            defaultContent = """
                # X PRODUCTION DIRECTOR BRIEF
                
                ## 1. Cinematic Camera Stack
                - Lens: 35mm Anamorphic Prime, F/1.4 aperture
                - Movement: Slow linear dolly zoom in, 60fps high speed
                - Lighting: High-contrast neon turquoise (#00D2FF) key light with copper rim light
                - Environment: Atmospheric volumetric haze over futuristic architectural structure
                
                ## 2. Audio & Sound Direction
                - Score: Ambient analogue synthesizer pads with deep sub-bass frequencies
                - Voiceover: Calm, authoritative Persian narrator
            """.trimIndent(),
            defaultMilestones = listOf(
                ProjectMilestone(id = "m_prod_1", titleEn = "Director Concept & Storyboard", titleFa = "استوری‌بورد و کانسپت کارگردانی", isCompleted = false, orderIndex = 0),
                ProjectMilestone(id = "m_prod_2", titleEn = "Higgsfield Prompt Stack", titleFa = "پرامپت‌های استک دوربین AI", isCompleted = false, orderIndex = 1),
                ProjectMilestone(id = "m_prod_3", titleEn = "Final Video & Sound Edit", titleFa = "تدوین نهایی ویدیو و صداگذاری", isCompleted = false, orderIndex = 2)
            )
        ),

        // 5. X DIGITAL
        ProjectTemplate(
            id = "template_digital_1",
            titleEn = "Web & Mobile Product Architecture",
            titleFa = "معماری محصول دیجیتال وب و موبایل",
            descriptionEn = "Jetpack Compose UI patterns, MVVM state flows, Room DB persistence, and offline sync.",
            descriptionFa = "الگوهای Jetpack Compose، جریان‌های حالت MVVM، پایگاه داده Room و همگام‌سازی آفلاین.",
            hub = StudioHub.X_DIGITAL,
            defaultTags = listOf("JetpackCompose", "Kotlin", "CleanArchitecture", "OfflineFirst"),
            defaultContent = """
                # X DIGITAL PRODUCT BLUEPRINT
                
                ## 1. System Architecture
                - Framework: Jetpack Compose + Material Design 3
                - Pattern: MVVM + Clean Architecture
                - State Management: MutableStateFlow + collectAsStateWithLifecycle
                - Database: Local Room DB + Firebase Cloud Sync
                
                ## 2. User Experience Guidelines
                - RTL-Native layout layout structures
                - Glassmorphic navigation containers
                - Dynamic color scheme with dynamic theme switching
            """.trimIndent(),
            defaultMilestones = listOf(
                ProjectMilestone(id = "m_dig_1", titleEn = "Data Domain & ViewModel Architecture", titleFa = "معماری لایه داده و ViewModel", isCompleted = false, orderIndex = 0),
                ProjectMilestone(id = "m_dig_2", titleEn = "Jetpack Compose UI Screen Layouts", titleFa = "پیاده‌سازی صفحه‌های Jetpack Compose", isCompleted = false, orderIndex = 1),
                ProjectMilestone(id = "m_dig_3", titleEn = "Room Database & Cloud Sync Integration", titleFa = "اتصال پایگاه داده Room و همگام‌سازی ابری", isCompleted = false, orderIndex = 2)
            )
        ),

        // 6. X EXPERIENCE
        ProjectTemplate(
            id = "template_experience_1",
            titleEn = "Spatial UX & Interactive Experience Design",
            titleFa = "طراحی تجربه تعاملی و رابط‌های فضایی",
            descriptionEn = "User journey mapping, touch interactions, micro-animations, and spatial UX rules.",
            descriptionFa = "نقشه‌برداری سفر کاربر، بازخوردهای لمسی تعاملی، انیمیشن‌های خرد و UX فضایی.",
            hub = StudioHub.X_EXPERIENCE,
            defaultTags = listOf("UXDesign", "UserJourney", "Interactive", "MicroAnimations"),
            defaultContent = """
                # X EXPERIENCE USER JOURNEY SPECIFICATION
                
                ## 1. User Journey Mapping
                - Discovery -> Onboarding Spotlight -> Dashboard Hub Navigation -> Active Creation Session -> Knowledge Capture
                
                ## 2. Interactive Micro-Animations
                - Spring-based touch target ripple feedback
                - Smooth 300ms glassmorphic elevation shifts
                - Tactile haptic feedback on action triggers
            """.trimIndent(),
            defaultMilestones = listOf(
                ProjectMilestone(id = "m_exp_1", titleEn = "User Journey & Persona Mapping", titleFa = "نقشه‌برداری پرسنو و سفر کاربر", isCompleted = false, orderIndex = 0),
                ProjectMilestone(id = "m_exp_2", titleEn = "Interactive Prototyping", titleFa = "ساخت پروتوتایپ تعاملی", isCompleted = false, orderIndex = 1),
                ProjectMilestone(id = "m_exp_3", titleEn = "Usability QA & Feedback Audit", titleFa = "تست کاربردپذیری و ممیزی بازخوردها", isCompleted = false, orderIndex = 2)
            )
        ),

        // 7. X ADVERTISING
        ProjectTemplate(
            id = "template_advertising_1",
            titleEn = "High-Conversion Campaign & Lead Engine",
            titleFa = "کمپین پربازده و موتور جذب مشتری",
            descriptionEn = "Persian ad copy frameworks, conversion landing pages, and lead funnel automation.",
            descriptionFa = "چارچوب‌های تبلیغاتی فارسی، لندینگ پیج‌های تبدیل و اتوماسیون قیف فروش.",
            hub = StudioHub.X_ADVERTISING,
            defaultTags = listOf("Campaign", "AdCopy", "LandingPage", "ConversionFunnel"),
            defaultContent = """
                # X ADVERTISING CAMPAIGN BRIEF
                
                ## 1. Target Audience & Positioning
                - Audience: Enterprise Founders, Tech Leaders, Creative Agencies
                - Objective: High-conversion lead generation for X Studio Ecosystem
                
                ## 2. Ad Copy Framework
                - Headline (Fa): «سیستم عامل هوش مصنوعی ایکس استودیو — آینده تولید محتوا»
                - Call to Action: دریافت مشاوره اختصاصی / رزرو دمو
            """.trimIndent(),
            defaultMilestones = listOf(
                ProjectMilestone(id = "m_adv_1", titleEn = "Campaign Strategy & Copywriting", titleFa = "استراتژی کمپین و کپی‌رایتینگ", isCompleted = false, orderIndex = 0),
                ProjectMilestone(id = "m_adv_2", titleEn = "High-Conversion Landing Page", titleFa = "طراحی لندینگ پیج پربازده", isCompleted = false, orderIndex = 1),
                ProjectMilestone(id = "m_adv_3", titleEn = "Analytics & Conversion Optimization", titleFa = "تحلیل داده‌ها و بهینه‌سازی نرخ تبدیل", isCompleted = false, orderIndex = 2)
            )
        ),

        // 8. X AI LAB
        ProjectTemplate(
            id = "template_ailab_1",
            titleEn = "AI Voice Engine & Prompt Automation Matrix",
            titleFa = "موتور صوتی AI و ماتریس اتوماسیون پرامپت",
            descriptionEn = "Gemini API integration, Persian speech-to-text parsing, and prompt workflow automation.",
            descriptionFa = "اتصال به API جِمینای، پردازش گفتار به متن فارسی و اتوماسیون جریان‌های پرامپت.",
            hub = StudioHub.X_AI_LAB,
            defaultTags = listOf("GeminiAPI", "VoiceRecognition", "PromptEngineering", "Automation"),
            defaultContent = """
                # X AI LAB INTEGRATION SPECIFICATION
                
                ## 1. Gemini AI Model Configuration
                - Model: Gemini 1.5 Pro / Flash
                - System Prompt: X Studio Master Operating Constitution
                - Function Calling: Spoken Persian Task Alarm Parsing & Structured JSON
                
                ## 2. Speech-to-Text Pipeline
                - Input: Android SpeechRecognizer Persian audio stream
                - Parsing: Real-time text normalization & task extraction
            """.trimIndent(),
            defaultMilestones = listOf(
                ProjectMilestone(id = "m_ai_1", titleEn = "Gemini API Function Schema", titleFa = "طراحی اسکیمای توابع Gemini API", isCompleted = false, orderIndex = 0),
                ProjectMilestone(id = "m_ai_2", titleEn = "Persian Voice Recognition Integration", titleFa = "اتصال موتور تشخیص گفتار فارسی", isCompleted = false, orderIndex = 1),
                ProjectMilestone(id = "m_ai_3", titleEn = "Automated Prompt Library Release", titleFa = "انتشار کتابخانه خودکار پرامپت‌ها", isCompleted = false, orderIndex = 2)
            )
        )
    )

    fun getTemplatesForHub(hub: StudioHub): List<ProjectTemplate> {
        return templates.filter { it.hub == hub }
    }

    fun getTemplateById(id: String): ProjectTemplate? {
        return templates.find { it.id == id }
    }

    /**
     * Resolves command options like `/project new [hub] [template]`
     */
    fun getTemplateForCommand(hubName: String, templateIdOrName: String?): ProjectTemplate? {
        val targetHub = StudioHub.values().find {
            it.name.equals(hubName, ignoreCase = true) ||
                    it.titleEn.contains(hubName, ignoreCase = true) ||
                    it.titleFa.contains(hubName, ignoreCase = true)
        } ?: StudioHub.X_CREATIVE

        if (!templateIdOrName.isNullOrBlank()) {
            val matched = templates.find {
                it.id.equals(templateIdOrName, ignoreCase = true) ||
                        it.titleEn.contains(templateIdOrName, ignoreCase = true) ||
                        it.titleFa.contains(templateIdOrName, ignoreCase = true)
            }
            if (matched != null) return matched
        }

        return getTemplatesForHub(targetHub).firstOrNull() ?: templates.first()
    }
}
