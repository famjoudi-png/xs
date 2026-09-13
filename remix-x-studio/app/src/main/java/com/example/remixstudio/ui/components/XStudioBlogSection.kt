package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.R
import com.example.remixstudio.ui.theme.*

data class BlogPost(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val categoryFa: String,
    val categoryEn: String,
    val summaryFa: String,
    val summaryEn: String,
    val contentFa: String,
    val contentEn: String,
    val authorFa: String,
    val authorEn: String,
    val readTimeFa: String,
    val readTimeEn: String,
    val publishDateFa: String,
    val publishDateEn: String,
    val tags: List<String>,
    val imageResId: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XStudioBlogSection(
    isPersian: Boolean = true,
    snackbarState: StudioSnackbarState? = null,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    var selectedPostForModal by remember { mutableStateOf<BlogPost?>(null) }
    val clipboardManager = LocalClipboardManager.current

    val categories = if (isPersian) listOf(
        "همه مقالات",
        "هوش مصنوعی & ویدیو",
        "معماری برند",
        "کپی‌رایتینگ",
        "تضمین کیفیت & QA",
        "X OS Updates"
    ) else listOf(
        "All Articles",
        "AI & Video",
        "Brand Architecture",
        "Copywriting",
        "QA Scorecards",
        "X OS Updates"
    )

    val posts = remember {
        listOf(
            BlogPost(
                id = "post_1",
                titleFa = "معماری پرامپت‌های ۶۰ فریم سینمایی در Higgsfield AI",
                titleEn = "Architecture of 60fps Cinematic Prompts in Higgsfield AI",
                categoryFa = "هوش مصنوعی & ویدیو",
                categoryEn = "AI & Video",
                summaryFa = "چگونه استک دوربین، نورپردازی کبالت و زاویه آنامورفیک را برای تولید ویدیوهای بی‌نقص تنظیم کنیم.",
                summaryEn = "How to configure 35mm camera stacks, cobalt rim lighting, and anamorphic lenses for hyper-realistic AI video generation.",
                contentFa = """
                    تولید تیزر‌های سینمایی با هوش مصنوعی در سال ۲۰۲۶ وارد مرحله جدیدی شده است. در این مقاله به ساختار تخصصی پرامپت‌نویسی هگزفیلد می‌پردازیم:
                    
                    ۱. تنظیم استک دوربین (Camera Stack Architecture):
                    همواره از لنزهای ۳۵ میلی‌متری یا آنامورفیک با F-Stop پایین (f/1.8) استفاده کنید.
                    مثال: "Cinematic 8k 60fps slow pan, 35mm lens, depth of field..."
                    
                    ۲. کنترل نورپردازی & اتمسفر (Volumetric Rim Lighting):
                    استفاده از نورهای تضاد بالا مثل Turquoise #00E5FF و Copper #E67E22 عمق شگفت‌انگیزی ایجاد می‌کند.
                    
                    ۳. ممیزی کیفی قبل از رندر:
                    قبل از رندر نهایی، نسبت ابعاد (--ar 16:9) و پارامتر فریم‌ریت را دقیقاً بررسی کنید.
                """.trimIndent(),
                contentEn = """
                    Cinematic video generation with AI has entered a new era in 2026. Here is the technical breakdown:
                    
                    1. Camera Stack Configuration:
                    Always specify 35mm or anamorphic lens with wide aperture (f/1.8).
                    Example: "Cinematic 8k 60fps slow pan, 35mm lens, volumetric lighting..."
                    
                    2. Volumetric Rim Lighting & Color Grading:
                    High contrast color palettes like Turquoise (#00E5FF) and Copper (#E67E22) bring cinematic atmospheric depth.
                """.trimIndent(),
                authorFa = "کیان مهدی‌زاده • کارگردان هنری",
                authorEn = "Kian Mehdizadeh • Art Director",
                readTimeFa = "خواندن ۵ دقیقه",
                readTimeEn = "5 min read",
                publishDateFa = "۱۲ مرداد ۱۴۰۵",
                publishDateEn = "Aug 2, 2026",
                tags = listOf("AI Video", "Higgsfield", "Prompting", "Cinematic"),
                imageResId = R.drawable.academy_banner_img_1785675402896
            ),
            BlogPost(
                id = "post_2",
                titleFa = "اصول کپی‌رایتینگ ترنسدیجیتال در بازار فناوری ایران",
                titleEn = "Transdigital Copywriting Principles in Persian Tech Market",
                categoryFa = "کپی‌رایتینگ",
                categoryEn = "Copywriting",
                summaryFa = "روش‌های تدوین متن‌های نرخ تبدیل بالا با لحن مقتدر، انسان‌محور و به دور از شعارهای کلیشه‌ای.",
                summaryEn = "Strategies for writing high-conversion Persian copy with visionary, human-centric, and clear brand tone.",
                contentFa = """
                    کپی‌رایتینگ استراتژیک در X Studio بر پایه سه اصل طلایی استوار است:
                    
                    - وضوح برای بنیان‌گذار: مفاهیم فنی باید بدون ابهام بیان شوند.
                    - اعتبار برای سازمان: لحن باید مقتدر، دقیق و معمارگونه باشد.
                    - صمیمیت برای کاربر: متون نباید سرد یا اداری احساس شوند.
                    
                    با بکارگیری ماتریس پیام‌رسانی X OS، نرخ تبدیل کمپین تا ۴۵٪ افزایش می‌یابد.
                """.trimIndent(),
                contentEn = """
                    Strategic copywriting in X Studio relies on three golden pillars:
                    - Clarity for founders.
                    - Enterprise authority.
                    - Human resonance.
                """.trimIndent(),
                authorFa = "سارا راد • استراتژیست ارشد کپی",
                authorEn = "Sara Rad • Lead Copy Strategist",
                readTimeFa = "خواندن ۷ دقیقه",
                readTimeEn = "7 min read",
                publishDateFa = "۱۰ مرداد ۱۴۰۵",
                publishDateEn = "Jul 31, 2026",
                tags = listOf("Copywriting", "Persian UX", "Branding", "Conversion"),
                imageResId = R.drawable.blog_banner_img_1785675417764
            ),
            BlogPost(
                id = "post_3",
                titleFa = "رونمایی از سیستم‌عامل نسخه ۳.۰ استودیو X STUDIO OS",
                titleEn = "Unveiling X STUDIO OS Version 3.0 Architecture",
                categoryFa = "X OS Updates",
                categoryEn = "X OS Updates",
                summaryFa = "یکپارچه‌سازی مدل Gemini 1.5 Pro، تخمین‌گر هوشمند هزینه Nexus و ماتریس ۷ لایه‌ای ارزیابی QA.",
                summaryEn = "Full integration of Gemini 1.5 Pro, Nexus smart budget calculator, and 7-layer QA evaluation matrix.",
                contentFa = """
                    استودیو X نسخه جدید سیستم‌عامل خود را منتشر کرد. امکانات جدید:
                    
                    - محاسبه آنی هزینه در بخش X Nexus
                    - داشبورد تعاملی ممیزی کیفیت با نمره‌دهی بالای ۸۰ از ۱۰۰
                    - پشتیبانی کامل از مدل‌های Gemini و سیستم ذخیره‌سازی ابری فایرستور
                """.trimIndent(),
                contentEn = """
                    X Studio OS v3.0 has officially launched with instant budget estimation, Firestore cloud sync, and 7-layer QA scorecard audit.
                """.trimIndent(),
                authorFa = "تیم توسعه X OS",
                authorEn = "X OS Engineering Team",
                readTimeFa = "خواندن ۴ دقیقه",
                readTimeEn = "4 min read",
                publishDateFa = "۰۸ مرداد ۱۴۰۵",
                publishDateEn = "Jul 29, 2026",
                tags = listOf("X OS", "Release", "Gemini", "Firestore"),
                imageResId = R.drawable.nexus_banner_img_1785675389624
            ),
            BlogPost(
                id = "post_4",
                titleFa = "چگونه استارتاپ‌های AI-Native سرمایه بذری جذب می‌کنند؟",
                titleEn = "How AI-Native Startups Secure Seed Capital in X Venture",
                categoryFa = "معماری برند",
                categoryEn = "Brand Architecture",
                summaryFa = "معیارهای ارزیابی استارتاپ‌ها، زیرساخت فناوری و مدل سرمایه‌گذاری مشترک در صندوق X Venture.",
                summaryEn = "Evaluation criteria, technical infrastructure, and co-investment models in X Venture capital fund.",
                contentFa = """
                    در صندوق سرمایه‌گذاری X Venture، پروژه‌هایی اولویت دارند که دارای سیستم‌عامل اختصاصی، زیرساخت هوش مصنوعی و مدل درآمدی پایدار باشند.
                """.trimIndent(),
                contentEn = """
                    X Venture capital fund prioritizes startups with proprietary AI infrastructure and scalable revenue models.
                """.trimIndent(),
                authorFa = "رضا علوی • مدیر صندوق X Venture",
                authorEn = "Reza Alavi • Head of X Venture",
                readTimeFa = "خواندن ۶ دقیقه",
                readTimeEn = "6 min read",
                publishDateFa = "۰۵ مرداد ۱۴۰۵",
                publishDateEn = "Jul 26, 2026",
                tags = listOf("Venture", "Funding", "Startups", "Investment"),
                imageResId = R.drawable.venture_banner_img_1785675432810
            )
        )
    }

    val filteredPosts = posts.filter { post ->
        val matchCategory = when (selectedCategoryIndex) {
            0 -> true
            1 -> post.categoryFa == "هوش مصنوعی & ویدیو"
            2 -> post.categoryFa == "معماری برند"
            3 -> post.categoryFa == "کپی‌رایتینگ"
            4 -> post.categoryFa == "تضمین کیفیت & QA"
            5 -> post.categoryFa == "X OS Updates"
            else -> true
        }
        val matchSearch = searchQuery.isBlank() ||
                post.titleFa.contains(searchQuery, ignoreCase = true) ||
                post.titleEn.contains(searchQuery, ignoreCase = true) ||
                post.summaryFa.contains(searchQuery, ignoreCase = true)
        matchCategory && matchSearch
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TurquoisePrimary)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Article,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isPersian) "X BLOG • مجله معماری محتوا & اخبار AI" else "X BLOG • Content Architecture & AI Insights",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isPersian) "تحلیل‌های تخصصی، راهنمای پرامپت‌نویسی و استراتژی‌های هوش مصنوعی" else "In-depth research, prompt engineering manuals, and AI strategies",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Input Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(text = if (isPersian) "جستجو در مقالات و تحلیل‌های بلاگ..." else "Search articles & insights...", color = TextMuted, fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TurquoisePrimary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextMuted)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = MidnightBlack,
                focusedBorderColor = TurquoisePrimary,
                unfocusedBorderColor = BorderDark,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Categories Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories.size) { index ->
                val cat = categories[index]
                val isSelected = selectedCategoryIndex == index
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategoryIndex = index },
                    label = { Text(text = cat, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TurquoiseContainer,
                        selectedLabelColor = TurquoisePrimary,
                        containerColor = SurfaceDark,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        selectedBorderColor = TurquoisePrimary,
                        borderColor = BorderDark,
                        enabled = true,
                        selected = isSelected
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Featured Hero Article (First Item if available)
        if (filteredPosts.isNotEmpty()) {
            val heroPost = filteredPosts.first()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedPostForModal = heroPost },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.6f))
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        Image(
                            painter = painterResource(id = heroPost.imageResId),
                            contentDescription = heroPost.titleFa,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, MidnightBlack.copy(alpha = 0.9f))
                                    )
                                )
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            color = CopperContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isPersian) "مقاله ویژه" else "Featured",
                                color = CopperSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isPersian) heroPost.categoryFa else heroPost.categoryEn,
                                color = TurquoisePrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "⏱ ${heroPost.readTimeFa}" else "⏱ ${heroPost.readTimeEn}",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (isPersian) heroPost.titleFa else heroPost.titleEn,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (isPersian) heroPost.summaryFa else heroPost.summaryEn,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPersian) heroPost.authorFa else heroPost.authorEn,
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                text = if (isPersian) "مطالعه مقاله کامل ➔" else "Read Full Article ➔",
                                color = TurquoisePrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        // Remaining Articles List
        if (filteredPosts.size > 1) {
            filteredPosts.drop(1).forEach { post ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clickable { selectedPostForModal = post },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = post.imageResId),
                            contentDescription = post.titleFa,
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isPersian) post.categoryFa else post.categoryEn,
                                    color = TurquoisePrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isPersian) post.readTimeFa else post.readTimeEn,
                                    color = TextMuted,
                                    fontSize = 9.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = if (isPersian) post.titleFa else post.titleEn,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (isPersian) post.publishDateFa else post.publishDateEn,
                                color = TextMuted,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        } else if (filteredPosts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isPersian) "هیچ مقاله‌ای با این عنوان پیدا نشد." else "No blog articles found matching search query.",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        }
    }

    // Modal Article Reader Dialog
    selectedPostForModal?.let { post ->
        AlertDialog(
            onDismissRequest = { selectedPostForModal = null },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(if (isPersian) post.contentFa else post.contentEn))
                        snackbarState?.showSnackbar(
                            messageFa = "متن مقاله در حافظه کپی شد.",
                            messageEn = "Article text copied to clipboard.",
                            isSuccess = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isPersian) "کپی متن مقاله" else "Copy Article", color = MidnightBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPostForModal = null }) {
                    Text(text = if (isPersian) "بستن" else "Close", color = TextSecondary)
                }
            },
            title = {
                Text(
                    text = if (isPersian) post.titleFa else post.titleEn,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = if (isPersian) post.authorFa else post.authorEn, color = CopperSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = if (isPersian) post.publishDateFa else post.publishDateEn, color = TextMuted, fontSize = 10.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isPersian) post.contentFa else post.contentEn,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
