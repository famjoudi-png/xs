package com.example.remixstudio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CameraRoll
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*

@Composable
fun XStudioContentTaxonomy(
    isPersian: Boolean = true,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val taxonomyLayers = remember {
        listOf(
            Triple("۱. هویت (Identity)", "شناخت برند، فیلم هویتی، موشن برند، کاور & لوگوموشن", "هدف: ایجاد هویت و ماندگاری تصویر ذهنی برند"),
            Triple("۲. اعتماد (Trust)", "معرفی خدمات، پشت صحنه واقعی، نمونه کارهای Case Study", "هدف: اعتمادسازی عمیق و رفع ابهامات مشتری"),
            Triple("۳. جذب (Reach)", "ویدیوهای ترند، ویژوال‌های کوتاه، ریلزهای پربازدید", "هدف: دیده‌شدن حداکثری و ورود مخاطبان جدید"),
            Triple("۴. تعامل (Engagement)", "استوری‌های تعاملی، کوییز، نظرسنجی، باکس سوالات", "هدف: حفظ مخاطب و افزایش نرخ تعامل پیج"),
            Triple("۵. آموزش (Education)", "رشته استوری‌های آموزشی، کاتالوگ اسلایدی، راهنما", "هدف: نشان دادن ارزش تخصص و بلوغ برند"),
            Triple("۶. فروش (Conversion)", "کمپین‌های پیشنهاد ویژه، ویدیوهای CTA، ثبت سفارش", "هدف: تبدیل مستقیم مخاطب به لید و مشتری")
        )
    }

    val productionTiers = remember {
        listOf(
            Triple("AI-Native Content", "ویدیو ویژوال، مودفیلم، استوری‌بورد تصویری، کانسپت CGI", "تولید ۱۰۰٪ مبتنی بر موتورهای هوش مصنوعی (Higgsfield, Flux, Midjourney)"),
            Triple("AI-Assisted Content", "معرفی خدمات، وایت‌باکس محصول، رشته‌استوری، کمپین", "ترکیب ویدیوها و چهره‌های واقعی با افکت‌ها و گرافیک‌های هوشمند AI"),
            Triple("Real Production Content", "چهره‌محور، پوشش ایونت، فضاهای سازمانی، مصاحبه", "تولید میدانی سنتی با تیم فیلمبرداری و کارگردانی حرفه‌ای")
        )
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
                            imageVector = Icons.Default.Category,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "اینفوگرافی طبقه محتوا & مدل سه‌گانه تولید" else "Content Taxonomy & 3-Tier Production Matrix",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "ساختار ۶ لایه‌ای قیف بازاریابی محتوایی + روش‌های تولید AI" else "6-Layer Marketing Funnel + AI Production Models",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // TAB SWITCHER
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MidnightBlack.copy(alpha = 0.6f),
                contentColor = TurquoisePrimary,
                divider = { HorizontalDivider(color = BorderDark.copy(alpha = 0.4f)) }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = if (isPersian) "قیف ۶ لایه‌ای محتوا" else "6-Layer Funnel",
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = if (isPersian) "مدل سه‌گانه تولید (AI vs Real)" else "3-Tier Production",
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab == 0) {
                // 6-LAYER FUNNEL
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    taxonomyLayers.forEach { (title, subtitle, goal) ->
                        Surface(
                            color = SurfaceDark,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderDark.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = title,
                                    color = TurquoisePrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = subtitle,
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = goal,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            } else {
                // 3-TIER PRODUCTION
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    productionTiers.forEachIndexed { idx, (title, subtitle, desc) ->
                        val badgeColor = when(idx) {
                            0 -> TurquoisePrimary
                            1 -> CopperSecondary
                            else -> Color(0xFF00FFB2)
                        }
                        Surface(
                            color = SurfaceDark,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(badgeColor.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CameraRoll,
                                            contentDescription = null,
                                            tint = badgeColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = title,
                                        color = badgeColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = subtitle,
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = desc,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
