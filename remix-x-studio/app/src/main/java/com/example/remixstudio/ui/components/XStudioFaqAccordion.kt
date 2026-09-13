package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*

data class FaqItem(
    val id: String,
    val questionPersian: String,
    val questionEnglish: String,
    val answerPersian: String,
    val answerEnglish: String,
    val category: String
)

@Composable
fun XStudioFaqAccordion(
    isPersian: Boolean = true,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>("faq_1") }
    var selectedCategory by remember { mutableIntStateOf(0) }

    val categories = if (isPersian) listOf(
        "همه سوالات",
        "ماتریس ارزیابی QA",
        "چارچوب تفکر & OS",
        "نمودار بهره‌وری زنده",
        "ماهیت & OS",
        "مالکیت فکری",
        "هزینه & پلن‌ها",
        "هوش مصنوعی",
        "تضمین کیفیت"
    ) else listOf(
        "All Questions",
        "7-Layer QA Matrix",
        "Thinking Framework",
        "Live Performance Chart",
        "Identity & OS",
        "IP Rights",
        "Pricing & Plans",
        "AI Production",
        "QA Guarantee"
    )

    val faqList = remember {
        listOf(
            FaqItem(
                id = "faq_1",
                questionPersian = "استدیو ایکس (X Studio) دقیقاً چیست و چه فرقی با آژانس‌های سنتی دارد؟",
                questionEnglish = "What is X Studio and how does it differ from traditional agencies?",
                answerPersian = "استدیو ایکس یک آژانس تبلیغاتی یا استودیوی فیلم‌سازی سنتی نیست؛ بلکه یک «سیستم‌عامل و اکوسیستم هوشمند رسانه‌ای» است که استراتژی برند، خلق محتوا، ابزارهای AI و مدیریت دانش را در یک معماری یکپارچه متصل می‌کند تا هر پروژه علاوه بر درآمد، دارایی دانشی ماندگار برای سازمان شما ایجاد کند.",
                answerEnglish = "X Studio is an AI-Native Media Operating System & Ecosystem connecting brand architecture, content creation, AI pipelines, and knowledge management under one unified platform.",
                category = "ماهیت & OS"
            ),
            FaqItem(
                id = "faq_2",
                questionPersian = "مالکیت فکری (IP)، کپی‌رایت خروجی‌ها و پرامپت‌ها متعلق به چه کسی است؟",
                questionEnglish = "Who owns the Intellectual Property (IP) and prompts of generated assets?",
                answerPersian = "تمام حقوق مادام‌العمر، کپی‌رایت خروجی‌های نهایی، ویدیوها و فایل‌های تجاری تولیدشده ۱۰۰٪ متعلق به کارفرما و برند شماست. الگوریتم‌های پایه، پرامپت‌های استودیو و موتور X OS جهت بازتولید و اتوماسیون مستمر به‌عنوان دارایی دانشی در مخزن X Intelligence حفظ می‌شوند.",
                answerEnglish = "100% of final delivered assets belong strictly to the client. Base prompt engines and X OS automation recipes remain part of X Intelligence library.",
                category = "مالکیت فکری"
            ),
            FaqItem(
                id = "faq_3",
                questionPersian = "زمان‌بندی تحویل پروژه‌ها و بسته‌های محتوایی چقدر است؟",
                questionEnglish = "What are the typical project turnaround timelines?",
                answerPersian = "بسته‌های محتوایی سریع (X Launch & Essential) بین ۴ الی ۷ روز کاری تحویل می‌گردند. پروژه‌های پیچیده‌تر معماری برند، طراحی لایت‌استایل و کمپین‌های ۳۶۰ درجه ظرف ۲ الی ۳ هفته با گزارش‌های زنده پیشرفت تحویل داده می‌شوند.",
                answerEnglish = "Quick packs deliver within 4-7 business days. Complex brand architecture and 360 campaigns deliver within 2-3 weeks.",
                category = "هزینه & پلن‌ها"
            ),
            FaqItem(
                id = "faq_4",
                questionPersian = "آیا امکان استفاده ترکیبی از تولید واقعی (رئال) و هوش مصنوعی وجود دارد؟",
                questionEnglish = "Can we combine real production with AI-generated assets?",
                answerPersian = "بله! ما از الگوی تولید سه‌گانه پشتیبانی می‌کنیم: AI-Native (مخصوص فیلم‌های مفهومی و ویژوال)، AI-Assisted (ترکیب چهره واقعی با بک‌گراند و افکت‌های هوشمند)، و Real Production (تصویربرداری و ایونت‌های حضوری).",
                answerEnglish = "Yes, we offer a 3-tier production model: AI-Native, AI-Assisted, and Real Production for events/personnel.",
                category = "هوش مصنوعی"
            ),
            FaqItem(
                id = "faq_5",
                questionPersian = "نظام کنترل کیفیت (QA Scorecard) استدیو ایکس چگونه تضمین می‌شود؟",
                questionEnglish = "How does X Studio guarantee quality with the QA Scorecard?",
                answerPersian = "تمام پروژه‌ها از فیلتر ارزیابی ۷ لایه‌ای (فنی، خلاقه، برند، روایت، تجربه، حقوقی و تجاری) عبور می‌کنند. حداقل نمره قابل قبول برای تحویل ۸۰ از ۱۰۰ (X Standard) بوده و پروژه‌های ممتاز نمره بالای ۹۵ (X Platinum) دریافت می‌کنند.",
                answerEnglish = "All deliverables pass a 7-layer QA evaluation. Minimum acceptance score is 80/100 with X Platinum tier reaching 95+/100.",
                category = "تضمین کیفیت"
            ),
            FaqItem(
                id = "faq_6",
                questionPersian = "نحوه شروع همکاری، بریف‌گیری و ثبت سفارش چگونه است؟",
                questionEnglish = "How do we start a project, brief intake, and ordering?",
                answerPersian = "کافیست از بخش X Nexus یا فرم تماس، بریف اولیه پروژه خود را ثبت کنید یا یک جلسه کشف نیاز (Discovery Call) رزرو کنید. ظرف کمتر از ۲ ساعت برآورد اولیه و پروپوزال ده‌بخشی اختصاصی برای شما صادر خواهد شد.",
                answerEnglish = "Submit your brief via X Nexus or book a Discovery Call. An executive 10-part proposal with ROI estimation will be issued within 2 hours.",
                category = "ماهیت & OS"
            )
        )
    }

    val filteredFaqs = remember(searchQuery, selectedCategory) {
        faqList.filter { item ->
            val matchCat = when (selectedCategory) {
                0 -> true // All questions
                1 -> true // QA Matrix tab
                2 -> true // Thinking Framework tab
                3 -> true // Live Performance Chart tab
                4 -> item.category == "ماهیت & OS"
                5 -> item.category == "مالکیت فکری"
                6 -> item.category == "هزینه & پلن‌ها"
                7 -> item.category == "هوش مصنوعی"
                8 -> item.category == "تضمین کیفیت"
                else -> true
            }
            val q = if (isPersian) item.questionPersian else item.questionEnglish
            val a = if (isPersian) item.answerPersian else item.answerEnglish
            val matchSearch = searchQuery.isEmpty() || q.contains(searchQuery, ignoreCase = true) || a.contains(searchQuery, ignoreCase = true)
            matchCat && matchSearch
        }
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderWidth = 1.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(TurquoiseContainer)
                            .border(1.dp, TurquoisePrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "مرکز پاسخگویی، ارزیابی & کیفیت X OS" else "X OS FAQ, QA & Performance Hub",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "سوالات متداول، ماتریس ۷ لایه‌ای QA، چارچوب تفکر و مانیتورینگ زنده" else "Key answers, 7-Layer QA Scorecard, Thinking Framework & Live Chart",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // CATEGORY TABS
            ScrollableTabRow(
                selectedTabIndex = selectedCategory,
                containerColor = MidnightBlack.copy(alpha = 0.5f),
                contentColor = TurquoisePrimary,
                edgePadding = 0.dp,
                divider = { HorizontalDivider(color = BorderDark.copy(alpha = 0.3f)) }
            ) {
                categories.forEachIndexed { idx, catTitle ->
                    Tab(
                        selected = selectedCategory == idx,
                        onClick = { selectedCategory = idx },
                        text = {
                            Text(
                                text = catTitle,
                                fontSize = 11.sp,
                                fontWeight = if (selectedCategory == idx) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedCategory == idx) TurquoisePrimary else TextSecondary
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // DYNAMIC EMBEDDED MODULES BASED ON SELECTED TAB
            when (selectedCategory) {
                1 -> {
                    // TAB 1: QA MATRIX (SCORECARD)
                    XStudioQualityScorecard(isPersian = isPersian)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                2 -> {
                    // TAB 2: THINKING FRAMEWORK INFOGRAPHIC
                    XStudioThinkingFrameworkCard(isPersian = isPersian)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                3 -> {
                    // TAB 3: LIVE PERFORMANCE GRAPH
                    CreativeCivilizationPerformanceGraph(isPersian = isPersian)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // SEARCH BAR
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = if (isPersian) "جستجو در سوالات و موضوعات..." else "Search FAQ questions...",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TurquoisePrimary,
                    unfocusedBorderColor = BorderDark,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // FAQ ACCORDION ITEMS
            if (filteredFaqs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isPersian) "هیچ سوالی با این عبارت یافت نشد." else "No matching questions found.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    filteredFaqs.forEach { faq ->
                        val isExpanded = expandedId == faq.id
                        Surface(
                            color = if (isExpanded) SurfaceDark else MidnightBlack.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isExpanded) TurquoisePrimary.copy(alpha = 0.8f) else BorderDark.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    expandedId = if (isExpanded) null else faq.id
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(if (isExpanded) TurquoiseContainer else SurfaceDark),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Psychology,
                                                contentDescription = null,
                                                tint = if (isExpanded) TurquoisePrimary else CopperSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = if (isPersian) faq.questionPersian else faq.questionEnglish,
                                            color = if (isExpanded) TurquoisePrimary else TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 18.sp
                                        )
                                    }

                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = if (isExpanded) TurquoisePrimary else TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                AnimatedVisibility(
                                    visible = isExpanded,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        HorizontalDivider(color = BorderDark.copy(alpha = 0.4f))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = if (isPersian) faq.answerPersian else faq.answerEnglish,
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            lineHeight = 19.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// THINKING FRAMEWORK EMBEDDED CARD COMPONENT
@Composable
fun XStudioThinkingFrameworkCard(
    isPersian: Boolean = true,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AccountTree,
                    contentDescription = null,
                    tint = TurquoisePrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPersian) "چارچوب تفکر & فرآیند ۴ مرحله‌ای تولید محتوا در X Studio" else "X Studio 4-Step Content Thinking Framework",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val frameworkSteps = listOf(
                Triple(
                    if (isPersian) "۱. تحلیل بازار & مخاطب" else "1. Market & Audience Analysis",
                    if (isPersian) "شناخت دقیق Niche، هویت مخاطب و هدف تجاری" else "In-depth niche research & business goals",
                    Icons.Default.Analytics
                ),
                Triple(
                    if (isPersian) "۲. معماری استراتژی & کپی" else "2. Strategy & Copy Architecture",
                    if (isPersian) "تدوین هویت، لحن برند و سناریوی اولیه" else "Brand tone, copywriting & narrative structure",
                    Icons.Default.EditNote
                ),
                Triple(
                    if (isPersian) "۳. تولید با استک AI & رندر" else "3. AI Generation & Render",
                    if (isPersian) "پرامپت انجینیرینگ، تولید تصویر، ویدیو و صوت" else "Multi-modal AI prompt matrix execution",
                    Icons.Default.AutoAwesome
                ),
                Triple(
                    if (isPersian) "۴. ممیزی کیفیت & تحویل" else "4. QA Audit & Final Delivery",
                    if (isPersian) "ارزیابی طبق چک‌لیست ۸۰+ و خروجی پریمیوم" else "80+ QA scorecard audit & asset delivery",
                    Icons.Default.TaskAlt
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                frameworkSteps.forEach { (stepTitle, stepDesc, icon) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MidnightBlack, RoundedCornerShape(10.dp))
                            .border(1.dp, BorderDark.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            color = TurquoiseContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stepTitle,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stepDesc,
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

