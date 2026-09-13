package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*

/**
 * X Studio Internal Knowledge Base Document Model.
 */
data class XStudioKnowledgeItem(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val category: String,
    val categoryFa: String,
    val summaryFa: String,
    val summaryEn: String,
    val fullContentFa: String,
    val fullContentEn: String,
    val snippetOrPrompt: String? = null,
    val tags: List<String>
)

/**
 * Interface allowing users to browse and search the internal knowledge base of the 'Remix X Studio' library.
 * Enables referencing project guidelines, templates, brand architecture, and voice command system docs.
 */
@Composable
fun XStudioKnowledgeBaseBrowser(
    isPersian: Boolean = true,
    initialSearchQuery: String = "",
    onSelectTemplate: ((String) -> Unit)? = null,
    onVoiceReferenceQuery: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember(initialSearchQuery) { mutableStateOf(initialSearchQuery) }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedItem by remember { mutableStateOf<XStudioKnowledgeItem?>(null) }

    val clipboardManager = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current

    val knowledgeItems = remember {
        listOf(
            XStudioKnowledgeItem(
                id = "kb_brand_dna",
                titleFa = "دستورالعمل جامع هویت و پالت رنگی X Studio",
                titleEn = "X Studio Brand Identity & Color System Guide",
                category = "Brand Architecture",
                categoryFa = "معماری برند",
                summaryFa = "پالت رنگی اصلی استودیو: مشکی نیمه‌شب (#0B0E14)، سرمه‌ای فضایی، فیروزه‌ای تابان (#00E5FF)، مس و خردلی (#C87D55). اصول طراحی کمینه‌گرا، سینمایی و دارک مود.",
                summaryEn = "Core Palette: Midnight Black (#0B0E14), Deep Space Navy (#101422), Turquoise (#00E5FF), Copper (#C87D55). Principles: Minimal, Cinematic, Dark Mode First.",
                fullContentFa = """
                    # اصول هویت بصری X Studio
                    
                    ۱. پالت رنگی:
                    - مشکی نیمه‌شب (#0B0E14) به عنوان زمینه اصلی بوم
                    - سرمه‌ای فضایی (#101422) برای کارت‌ها و سطوح لایه‌ای
                    - فیروزه‌ای نئونی (#00E5FF) برای اکشن‌های اصلی و هایلایت‌ها
                    - مس و رزگلد (#C87D55) برای نشان‌های کیفی و المان‌های لوکس
                    
                    ۲. تایپوگرافی:
                    - ساختار بومی‌سازی شده فارسی‌محور با ریتم فضایی و خوانایی بالا
                    - فاصله پدینگ استاندارد ۸ دی‌پی
                """.trimIndent(),
                fullContentEn = """
                    # X Studio Visual Identity System
                    
                    1. Color Palette:
                    - Midnight Black (#0B0E14) for background canvas
                    - Deep Space Navy (#101422) for card containers
                    - Turquoise Neon (#00E5FF) for primary buttons & highlights
                    - Copper Accent (#C87D55) for premium badges & metrics
                    
                    2. Design Principles:
                    - Dark Mode First Editorial feel
                    - Ample negative space & fluid responsive layouts
                """.trimIndent(),
                snippetOrPrompt = "Primary Accent: #00E5FF | Secondary: #C87D55 | Background: #0B0E14",
                tags = listOf("Brand", "Colors", "Identity", "Design")
            ),
            XStudioKnowledgeItem(
                id = "kb_motion_system",
                titleFa = "سیستم حرکتی و انیمیشن Scroll Storytelling",
                titleEn = "Motion System & Scroll Storytelling Architecture",
                category = "Motion Design",
                categoryFa = "طراحی حرکت",
                summaryFa = "حرکت باید معنی‌دار باشد؛ هرگز از موشن به عنوان تزئین محض استفاده نمی‌شود. شامل افکت‌های پارالاکس، ریویو کارت‌ها و انیمیشن‌های ذرات فضا.",
                summaryEn = "Motion must support meaning. Never use motion purely as decoration. Features scroll storytelling, parallax, hover interactions, and ambient particle depth.",
                fullContentFa = """
                    # دستورالعمل سیستم انیمیشن و موشن استودیو
                    
                    - اصول اولیه: هر حرکت باید هدفمند بوده و توجه کاربر را به بخش اصلی جلب کند.
                    - لایه‌های انیمیشن: استفاده از FastOutSlowInEasing و تداوم انیمیشن‌های ۶۰ فریم بر ثانیه.
                    - افکت‌های ذره‌ای: ذرات نورانی فیروزه‌ای در زمینه برای حس پیشرفته سیستم‌عامل.
                """.trimIndent(),
                fullContentEn = """
                    # Motion System & Animation Guidelines
                    
                    - Purposeful transitions: Every motion guides user focus.
                    - Smooth easing: FastOutSlowInEasing with 60fps fluid transforms.
                    - Ambient depth: Constellation particles and subtle parallax overlays.
                """.trimIndent(),
                snippetOrPrompt = "tween(durationMillis = 350, easing = FastOutSlowInEasing)",
                tags = listOf("Motion", "UX", "Animation", "Parallax")
            ),
            XStudioKnowledgeItem(
                id = "kb_persian_rtl",
                titleFa = "استانداردهای بومی‌سازی فارسی و رابط‌کاربری RTL",
                titleEn = "Persian-First & RTL UX Standards",
                category = "Localization",
                categoryFa = "بومی‌سازی",
                summaryFa = "چیدمان راست‌به‌چپ کامل، ریتم تایپوگرافی اصیل فارسی، لحن فاخر و استراتژیک وپشتیبانی دو زبانه بدون به‌هم‌ریختگی ساختار.",
                summaryEn = "Complete RTL layout precision, authentic Persian architectural typography, calm and premium tone of voice, bilingual fluidity.",
                fullContentFa = """
                    # استانداردهای فارسی‌نویسی و راست‌به‌چپ استودیو
                    
                    - متن‌های کاربر باید محترمانه، استراتژیک، هوشمند و فاخر باشند.
                    - از واژه‌های تبلیغاتی زرد و ادعاهای نامعتبر خودداری شود.
                    - آیکون‌های جهتی باید آینه‌ای (AutoMirrored) شوند.
                """.trimIndent(),
                fullContentEn = """
                    # Persian-First & RTL Standards
                    
                    - Professional, intelligent, and premium Persian tone of voice.
                    - Directional icons auto-mirrored for RTL alignment.
                    - Symmetric 16dp margins and zero awkward truncation.
                """.trimIndent(),
                snippetOrPrompt = "Icons.AutoMirrored.Filled.ArrowBack | Directional Mirroring Active",
                tags = listOf("Persian", "RTL", "Localization", "Typography")
            ),
            XStudioKnowledgeItem(
                id = "kb_higgsfield_prompts",
                titleFa = "راهنمای پرامپت‌نویسی ویدیو با Higgsfield و Sora",
                titleEn = "Higgsfield & Sora AI Video Prompting Playbook",
                category = "AI Production",
                categoryFa = "تولید با هوش مصنوعی",
                summaryFa = "فرمول پرامپت سینمایی: مشخصات لنز (35mm Anamorphic) + زاویه دوربین + نورپردازی نئونی فیروزه‌ای + توصیف حرکت پارچه و افکت ذرات.",
                summaryEn = "Cinematic video prompt formula: Lens specification (35mm Anamorphic) + Camera trajectory + Turquoise neon lighting + Fluid physical dynamics.",
                fullContentFa = """
                    # پرامپت استراتژیک ویدیو سینمایی
                    
                    الگوی استاندارد:
                    "Cinematic 4K shot, 35mm anamorphic lens, slow camera pan left, dynamic turquoise neon lighting, copper metallic accents, hyper-realistic depth of field, 60fps fluid motion."
                """.trimIndent(),
                fullContentEn = """
                    # Strategic AI Video Prompt Template
                    
                    Standard Formula:
                    "Cinematic 4K shot, 35mm anamorphic lens, slow camera pan left, dynamic turquoise neon lighting, copper metallic accents, hyper-realistic depth of field, 60fps fluid motion."
                """.trimIndent(),
                snippetOrPrompt = "Cinematic 4K, 35mm anamorphic, turquoise neon glow, copper accents, 60fps slow-motion",
                tags = listOf("Higgsfield", "Video AI", "Prompts", "Sora")
            ),
            XStudioKnowledgeItem(
                id = "kb_hubs_ecosystem",
                titleFa = "معماری هاب‌های ۸ گانه X Studio Content OS",
                titleEn = "X Studio 8 Core Hubs Ecosystem Architecture",
                category = "Operating System",
                categoryFa = "سیستم‌عامل محتوا",
                summaryFa = "هاب‌های تخصصی: X Architectury, X Creative, X Media, X Production, X Digital, X Experience, X Advertising, X AI Lab.",
                summaryEn = "Specialized Hubs: X Architectury, X Creative, X Media, X Production, X Digital, X Experience, X Advertising, X AI Lab.",
                fullContentFa = """
                    # سیستم اکوسیستم ۸ هاب اصلی X Studio
                    
                    ۱. X Architectury: معماری پروژه و مدل‌سازی دیتابیس
                    ۲. X Creative: ایده‌پردازی و تدوین دفترچه برند
                    ۳. X Media: انتشار و تولید محتوای شبکه‌های اجتماعی
                    ۴. X Production: استودیوی ساخت ویدیو و پادکست
                    ۵. X Digital: توسعه محصول دیجیتال و وب‌اپ
                    ۶. X Experience: طراحی تجربه کاربری تعاملی
                    ۷. X Advertising: کمپین‌های تبلیغاتی و مارکتینگ
                    ۸. X AI Lab: آزمایشگاه هوش مصنوعی و مدل‌های سفارشی
                """.trimIndent(),
                fullContentEn = """
                    # X Studio 8 Hub Ecosystem Blueprint
                    
                    1. X Architectury: Project architecture & database strategy
                    2. X Creative: Brand identity & creative direction
                    3. X Media: Content distribution & media strategy
                    4. X Production: Video & podcast production studio
                    5. X Digital: Web & mobile product engineering
                    6. X Experience: Interactive UX & motion design
                    7. X Advertising: Strategic growth campaigns
                    8. X AI Lab: Custom AI agents & Gemini integration
                """.trimIndent(),
                snippetOrPrompt = "Hub Enum: X_ARCHITECTURY, X_CREATIVE, X_MEDIA, X_PRODUCTION, X_DIGITAL, X_EXPERIENCE, X_ADVERTISING, X_AI_LAB",
                tags = listOf("Hubs", "Ecosystem", "Architecture", "Content OS")
            ),
            XStudioKnowledgeItem(
                id = "kb_executive_framework",
                titleFa = "فریم‌ورک گزارش‌دهی مدیریتی و خلاصه‌ساز Gemini",
                titleEn = "Executive Reporting Framework & Gemini Summarization",
                category = "Executive Frameworks",
                categoryFa = "چهارچوب مدیریتی",
                summaryFa = "روش خلاصه‌سازی هوشمند پروژه‌ها با Gemini API جهت تحلیل سرعت پیشرفت، نقاط بحرانی خط تولید و توصیه‌های استراتژیک.",
                summaryEn = "Methodology for auto-compiling project notes, milestone progress, and team discussion feeds into executive-level briefs using Gemini API.",
                fullContentFa = """
                    # فریم‌ورک گزارش مدیریتی پروژه‌ها
                    
                    گزارش خلاصه‌ساز شامل ۴ بخش کلیدی است:
                    ۱. مرور وضعیت اجرایی (امتیاز سلامت + درصد پیشرفت)
                    ۲. سنتز یادداشت‌ها و اسناد اصلی
                    ۳. تحلیل سرعت مایلستون‌ها (Completed vs Pending)
                    ۴. توصیه‌های کلیدی Gemini AI برای کاهش ریسک
                """.trimIndent(),
                fullContentEn = """
                    # Executive Summary Reporting Architecture
                    
                    The report consists of 4 core pillars:
                    1. Operational Health & Velocity Index
                    2. Notes & Blueprint Synthesis
                    3. Milestone Throughput Analysis
                    4. Gemini AI Strategic Action Plan
                """.trimIndent(),
                snippetOrPrompt = "Compile executive brief from project content, milestone counts, and team comments",
                tags = listOf("Executive", "Reports", "Gemini", "Framework")
            )
        )
    }

    val categories = remember {
        listOf("All", "Brand Architecture", "Motion Design", "Localization", "AI Production", "Operating System", "Executive Frameworks")
    }

    val filteredItems = remember(searchQuery, selectedCategory) {
        knowledgeItems.filter { item ->
            val matchesCategory = selectedCategory == "All" || item.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                    item.titleFa.contains(searchQuery, ignoreCase = true) ||
                    item.titleEn.contains(searchQuery, ignoreCase = true) ||
                    item.summaryFa.contains(searchQuery, ignoreCase = true) ||
                    item.summaryEn.contains(searchQuery, ignoreCase = true) ||
                    item.tags.any { tag -> tag.contains(searchQuery, ignoreCase = true) }
            matchesCategory && matchesQuery
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TurquoiseContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "کتابخانه و دانش فنی Remix X Studio" else "Remix X Studio Knowledge Base",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "مرجع استانداردهای هویت، پرامپت‌ها و دستورالعمل‌ها" else "Reference system for brand rules, prompts & architecture",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }

                Surface(
                    color = MidnightBlack,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${filteredItems.size} ${if (isPersian) "سند" else "Docs"}",
                        color = TurquoisePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search Bar Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = if (isPersian) "جستجو در اسناد استودیو، پرامپت‌ها و کلیدواژه‌ها..." else "Search brand rules, Higgsfield prompts, tags...",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = TurquoisePrimary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TurquoisePrimary,
                    unfocusedBorderColor = BorderDark,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = MidnightBlack,
                    unfocusedContainerColor = MidnightBlack
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category Chips Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    val displayLabel = when (cat) {
                        "All" -> if (isPersian) "همه اسناد" else "All Docs"
                        "Brand Architecture" -> if (isPersian) "معماری برند" else "Brand"
                        "Motion Design" -> if (isPersian) "طراحی حرکت" else "Motion"
                        "Localization" -> if (isPersian) "بومی‌سازی RTL" else "Localization"
                        "AI Production" -> if (isPersian) "تولید هوش مصنوعی" else "AI Production"
                        "Operating System" -> if (isPersian) "سیستم‌عامل محتوا" else "Content OS"
                        "Executive Frameworks" -> if (isPersian) "گزارش مدیریتی" else "Executive"
                        else -> cat
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedCategory = cat
                        },
                        label = { Text(displayLabel, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TurquoisePrimary,
                            selectedLabelColor = MidnightBlack,
                            containerColor = MidnightBlack,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isSelected) TurquoisePrimary else BorderDark,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Documents List or Selected Detail Document
            if (selectedItem == null) {
                if (filteredItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.FindInPage, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isPersian) "هیچ سندی با عبارت جستجوی وارد شده یافت نشد." else "No knowledge documents match your query.",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredItems) { item ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedItem = item
                                    },
                                color = MidnightBlack,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderDark)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = CopperSecondary.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (isPersian) item.categoryFa else item.category,
                                                color = CopperSecondary,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }

                                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = if (isPersian) item.titleFa else item.titleEn,
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = if (isPersian) item.summaryFa else item.summaryEn,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 2
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        item.tags.forEach { tag ->
                                            Text(
                                                text = "#$tag",
                                                color = TurquoisePrimary.copy(alpha = 0.8f),
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Selected Document Detailed View
                val doc = selectedItem!!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightBlack, RoundedCornerShape(16.dp))
                        .border(1.dp, TurquoisePrimary, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedItem = null
                            }
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPersian) "بازگشت به فهرست" else "Back to Index", color = TurquoisePrimary, fontSize = 12.sp)
                        }

                        if (onVoiceReferenceQuery != null) {
                            TextButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onVoiceReferenceQuery(doc.titleEn)
                                }
                            ) {
                                Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "فرمان صوتی" else "Ask Voice", color = CopperSecondary, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isPersian) doc.titleFa else doc.titleEn,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isPersian) doc.fullContentFa else doc.fullContentEn,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    if (doc.snippetOrPrompt != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceDark,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = doc.snippetOrPrompt,
                                    color = TurquoisePrimary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        clipboardManager.setText(AnnotatedString(doc.snippetOrPrompt))
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Snippet", tint = TextMuted, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            doc.tags.forEach { tag ->
                                Surface(
                                    color = SurfaceDark,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "#$tag",
                                        color = TextMuted,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        if (onSelectTemplate != null && doc.snippetOrPrompt != null) {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTemplate(doc.snippetOrPrompt)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(if (isPersian) "اعمال در پروژه" else "Apply to Project", color = MidnightBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
