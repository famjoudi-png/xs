package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*

// 1. ACADEMY INTERACTIVE CLASS & MASTERCLASS PREVIEW SAMPLER
@Composable
fun AcademyInteractiveSampler(
    isPersian: Boolean = true,
    onCopyPrompt: (String) -> Unit
) {
    var selectedClassIndex by remember { mutableIntStateOf(0) }
    val classesList = remember {
        listOf(
            AcademyClassPreview(
                titleFa = "دوره ۱: مهندسی پرامپت سینمایی & تصویربرداری AI",
                titleEn = "Class 1: Cinematic Prompt Engineering & AI Video",
                durationFa = "۱۲ ساعت ویدیو • ۶ ماژول",
                durationEn = "12 Hours • 6 Modules",
                instructorFa = "تیم کارگردانی X Studio",
                instructorEn = "X Studio Director Team",
                levelFa = "سطح پیشرفته",
                levelEn = "Advanced Level",
                studentsCount = 1420
            ),
            AcademyClassPreview(
                titleFa = "دوره ۲: معماری کپی‌رایتینگ استراتژیک & سناریونویسی",
                titleEn = "Class 2: Strategic Copywriting & Screenwriting",
                durationFa = "۸ ساعت ویدیو • ۴ ماژول",
                durationEn = "8 Hours • 4 Modules",
                instructorFa = "استراتژیست ارشد برند",
                instructorEn = "Lead Brand Strategist",
                levelFa = "سطح متوسط تا پیشرفته",
                levelEn = "Intermediate to Advanced",
                studentsCount = 980
            ),
            AcademyClassPreview(
                titleFa = "دوره ۳: تدوین هویت بصری & سیستم دیزاین M3",
                titleEn = "Class 3: Visual Identity & M3 Design System",
                durationFa = "۱۰ ساعت ویدیو • ۵ ماژول",
                durationEn = "10 Hours • 5 Modules",
                instructorFa = "معمار UX/UI استودیو",
                instructorEn = "UX/UI Lead Architect",
                levelFa = "تخصصی",
                levelEn = "Specialized",
                studentsCount = 1150
            )
        )
    }

    Surface(
        color = MidnightBlack,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPersian) "پیش‌نمایش کلاس‌ها & مسترکلاس‌های آکادمی:" else "Academy Classes & Masterclasses Preview:",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isPersian) "ویژه آکادمی" else "Academy Only",
                        color = TurquoisePrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Class Selection Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                classesList.forEachIndexed { index, item ->
                    val isSelected = selectedClassIndex == index
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedClassIndex = index },
                        label = {
                            Text(
                                text = if (isPersian) "کلاس ${index + 1}" else "Class ${index + 1}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TurquoiseContainer,
                            selectedLabelColor = TurquoisePrimary,
                            containerColor = SurfaceDark,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.height(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val currentClass = classesList[selectedClassIndex]
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPersian) currentClass.titleFa else currentClass.titleEn,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "⏱ ${if (isPersian) currentClass.durationFa else currentClass.durationEn}",
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "🎓 ${if (isPersian) currentClass.levelFa else currentClass.levelEn}",
                            color = CopperSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "👨‍🏫 ${if (isPersian) currentClass.instructorFa else currentClass.instructorEn}",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "👥 ${currentClass.studentsCount} ${if (isPersian) "دانشجو" else "Students"}",
                            color = TurquoisePrimary,
                            fontSize = 10.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { onCopyPrompt(if (isPersian) currentClass.titleFa else currentClass.titleEn) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "ورود به دوره & مشاهده سرفصل‌ها ➔" else "Enroll & View Syllabus ➔",
                            color = MidnightBlack,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private data class AcademyClassPreview(
    val titleFa: String,
    val titleEn: String,
    val durationFa: String,
    val durationEn: String,
    val instructorFa: String,
    val instructorEn: String,
    val levelFa: String,
    val levelEn: String,
    val studentsCount: Int
)

// 2. STORE INTERACTIVE DIGITAL ASSET INSPECTOR
@Composable
fun StoreInteractivePreview(
    isPersian: Boolean = true,
    onSelectAsset: (String) -> Unit
) {
    var selectedAsset by remember { mutableIntStateOf(0) }
    val assets = remember {
        listOf(
            Triple(if (isPersian) "دفترچه پرامپت ۸K سینمایی" else "8K Prompt Book", "۲۵۰+ پرامپت ویدیو", "۲۵۰,۰۰۰ تومان"),
            Triple(if (isPersian) "قالب‌های پریمیوم موشن M3" else "M3 Motion Pack", "۴۰+ کامپوننت", "۴۵۰,۰۰۰ تومان"),
            Triple(if (isPersian) "کتابچه SOP استراتژی برند" else "Brand Strategy SOP", "فرمت PDF & Notion", "۱۸۰,۰۰۰ تومان")
        )
    }

    Surface(
        color = MidnightBlack,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = if (isPersian) "بررسی تعاملی فایل‌ها & دارایی‌های فروشگاه:" else "Interactive Digital Asset Inspector:",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                assets.forEachIndexed { idx, (name, _, price) ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.dp,
                                if (selectedAsset == idx) CopperSecondary else BorderDark,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedAsset = idx },
                        colors = CardDefaults.cardColors(containerColor = if (selectedAsset == idx) CopperContainer else SurfaceDark)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = name, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(text = price, color = CopperSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val current = assets[selectedAsset]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "جزئیات: ${current.second}", color = TextSecondary, fontSize = 11.sp)
                Button(
                    onClick = { onSelectAsset(current.first) },
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = if (isPersian) "دریافت فایل ➔" else "Get File ➔",
                        color = MidnightBlack,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// 3. VENTURE INTERACTIVE INCUBATION & EQUITY CALCULATOR
@Composable
fun VentureInteractiveCalculator(
    isPersian: Boolean = true,
    onApplyVenture: (String) -> Unit
) {
    var stageIndex by remember { mutableIntStateOf(0) }
    var teamSize by remember { mutableFloatStateOf(4f) }

    val stages = if (isPersian) listOf("Pre-Seed (ایده اولیه)", "Seed (نمونه اولیه)", "Growth (رشد بازار)") else listOf("Pre-Seed", "Seed", "Growth")
    val estimatedEquity = when (stageIndex) {
        0 -> "۱۰٪ الی ۱۵٪"
        1 -> "۷٪ الی ۱۰٪"
        else -> "۳٪ الی ۵٪"
    }

    Surface(
        color = MidnightBlack,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = if (isPersian) "محاسبه‌گر تعاملی شتاب‌دهی & بودجه X Venture:" else "Interactive Venture Incubation Calculator:",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                stages.forEachIndexed { idx, stg ->
                    FilterChip(
                        selected = stageIndex == idx,
                        onClick = { stageIndex = idx },
                        label = { Text(text = stg, fontSize = 9.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TurquoiseContainer,
                            selectedLabelColor = TurquoisePrimary,
                            containerColor = SurfaceDark,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.height(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isPersian) "تعداد اعضای کلیدی تیم: ${teamSize.toInt()} نفر" else "Team Size: ${teamSize.toInt()} members",
                color = TextSecondary,
                fontSize = 11.sp
            )

            Slider(
                value = teamSize,
                onValueChange = { teamSize = it },
                valueRange = 1f..15f,
                steps = 13,
                colors = SliderDefaults.colors(
                    thumbColor = TurquoisePrimary,
                    activeTrackColor = TurquoisePrimary,
                    inactiveTrackColor = BorderDark
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPersian) "تخمین تخصیص سهم/خدمات: $estimatedEquity" else "Equity/Services Share: $estimatedEquity",
                    color = TurquoisePrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = { onApplyVenture(stages[stageIndex]) },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = if (isPersian) "ثبت درخواست شتاب‌دهی" else "Apply Incubation",
                        color = MidnightBlack,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// 4. NETWORK INTERACTIVE SPECIALISTS FILTER
@Composable
fun NetworkInteractiveFilter(
    isPersian: Boolean = true,
    onContactSpecialist: (String) -> Unit
) {
    var filterIndex by remember { mutableIntStateOf(0) }
    val filters = if (isPersian) listOf("همه", "پرامپت دیزاینر", "کارگردان AI", "کپی‌رایتر") else listOf("All", "Prompt Eng", "AI Director", "Copywriter")

    val specialists = remember {
        listOf(
            Triple(if (isPersian) "مهندس ارشد پرامپت" else "Senior Prompt Eng.", "Tehran / Remote", "فعال در سیستم‌عامل"),
            Triple(if (isPersian) "کارگردان موشن سینمایی" else "Cinematic AI Director", "Dubai / Remote", "آماده پذیرش پروژه"),
            Triple(if (isPersian) "معمار استراتژی کپی" else "Copy Strategy Architect", "Frankfurt / Remote", "فعال در هاب خلاق")
        )
    }

    Surface(
        color = MidnightBlack,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = if (isPersian) "جستجوی تعاملی در شبکه متخصصان بین‌المللی:" else "Interactive Specialists Network Filter:",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                filters.forEachIndexed { idx, flt ->
                    FilterChip(
                        selected = filterIndex == idx,
                        onClick = { filterIndex = idx },
                        label = { Text(text = flt, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TurquoiseContainer,
                            selectedLabelColor = TurquoisePrimary,
                            containerColor = SurfaceDark,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.height(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            specialists.forEach { (role, loc, status) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = role, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "$loc • $status", color = TextSecondary, fontSize = 9.sp)
                    }
                    OutlinedButton(
                        onClick = { onContactSpecialist(role) },
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(26.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(text = if (isPersian) "ارتباط" else "Connect", color = TurquoisePrimary, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

// 5. CONTACT INTERACTIVE DISCOVERY CALL SCHEDULER
@Composable
fun ContactInteractiveScheduler(
    isPersian: Boolean = true,
    onBookSlot: (String) -> Unit
) {
    var selectedDay by remember { mutableIntStateOf(0) }
    var selectedTopic by remember { mutableIntStateOf(0) }

    val days = if (isPersian) listOf("امروز (۱۶:۰۰)", "فردا (۱۱:۰۰)", "پس‌فردا (۱۵:۰۰)") else listOf("Today (16:00)", "Tomorrow (11:00)", "Day After (15:00)")
    val topics = if (isPersian) listOf("معماری برند", "کمپین AI", "مشاوره X OS") else listOf("Brand Arch", "AI Campaign", "OS Advisory")

    Surface(
        color = MidnightBlack,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = if (isPersian) "زمان‌بندی تعاملی جلسه مشاوره (Discovery Call):" else "Interactive Discovery Call Scheduler:",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = if (isPersian) "۱. انتخاب موضوع جلسه:" else "1. Topic:", color = TextSecondary, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                topics.forEachIndexed { idx, top ->
                    FilterChip(
                        selected = selectedTopic == idx,
                        onClick = { selectedTopic = idx },
                        label = { Text(text = top, fontSize = 9.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CopperContainer,
                            selectedLabelColor = CopperSecondary,
                            containerColor = SurfaceDark,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.height(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = if (isPersian) "۲. انتخاب زمان پیشنهادی:" else "2. Slot:", color = TextSecondary, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                days.forEachIndexed { idx, d ->
                    FilterChip(
                        selected = selectedDay == idx,
                        onClick = { selectedDay = idx },
                        label = { Text(text = d, fontSize = 9.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TurquoiseContainer,
                            selectedLabelColor = TurquoisePrimary,
                            containerColor = SurfaceDark,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.height(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { onBookSlot("${topics[selectedTopic]} - ${days[selectedDay]}") },
                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            ) {
                Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPersian) "تایید و رزرو جلسه فوری ➔" else "Confirm Discovery Call ➔",
                    color = MidnightBlack,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
