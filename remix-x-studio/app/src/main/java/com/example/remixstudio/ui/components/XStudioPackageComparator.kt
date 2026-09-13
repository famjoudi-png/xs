package com.example.remixstudio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Launch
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

data class ServicePackage(
    val titlePersian: String,
    val titleEnglish: String,
    val tagPersian: String,
    val items: List<String>,
    val priceEstimate: String,
    val aiScore: String,
    val isRecommended: Boolean = false
)

@Composable
fun XStudioPackageComparator(
    isPersian: Boolean = true,
    onSelectPackage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedPackageIndex by remember { mutableIntStateOf(1) } // Default to Growth/Brand

    val packages = remember {
        listOf(
            ServicePackage(
                titlePersian = "۱. Growth Plan (رشد سریع)",
                titleEnglish = "1. Growth Plan",
                tagPersian = "مناسب دیده‌شدن و جذب Reach سریع",
                items = listOf(
                    "۲ ویدیو ترند اینستاگرام (Reels)",
                    "۱ کلیپ هویتی ویژوال AI (۱۵ ثانیه)",
                    "۳۰ استوری تعاملی (کوییز & نظرسنجی)",
                    "۲ کاور پست و لوگوموشن اختصاصی",
                    "تقویم انتشار دو هفته‌ای"
                ),
                priceEstimate = "۱۵ الی ۲۵ میلیون تومان / ماهانه",
                aiScore = "AI-Ability: ۹۰٪"
            ),
            ServicePackage(
                titlePersian = "۲. Brand Plan (هویت & اعتماد)",
                titleEnglish = "2. Brand Plan",
                tagPersian = "پیشنهادی استدیو برای ساخت اعتمادسازی عمیق",
                items = listOf(
                    "۱ کلیپ هویتی برند + Mood Film سینمایی AI",
                    "۲ ویدیوی معرفی خدمات (AI-Assisted)",
                    "۴ کاور پست، لوگوموشن و گایدلاین هویت بصری",
                    "۲ کاروسل آموزشی و Case Study",
                    "۴۵ استوری تعاملی و رشته‌استوری آموزشی",
                    "فرم بریف رسمی & Discovery Session"
                ),
                priceEstimate = "۳۵ الی ۵۰ میلیون تومان / ماهانه",
                aiScore = "AI-Ability: ۸۵٪",
                isRecommended = true
            ),
            ServicePackage(
                titlePersian = "۳. Conversion Plan (فروش & لید)",
                titleEnglish = "3. Conversion Plan",
                tagPersian = "تمرکز بر کمپین‌های پیشنهاد ویژه و تبدیل مخاطب",
                items = listOf(
                    "۲ تیزر تبلیغاتی محصول / وایت باکس AI",
                    "۳ ویدیوی CTA برای کمپین‌های لید جنریشن",
                    "طراحی لندینگ پیج اختصاصی در X Digital",
                    "۶۰ استوری تعاملی و فروش مستقیم",
                    "گزارش عملکرد تحلیلی و نرخ تبدیل"
                ),
                priceEstimate = "۵۰ الی ۷۵ میلیون تومان / ماهانه",
                aiScore = "AI-Ability: ۸۰٪"
            ),
            ServicePackage(
                titlePersian = "۴. Full Stack OS Plan (سازمانی ۳۶۰)",
                titleEnglish = "4. Full Stack OS Plan",
                tagPersian = "معماری کامل رسانه، برندینگ و استقرار X OS",
                items = listOf(
                    "معماری کامل برند (Brand Book & Strategy)",
                    "تولید مستمر ویدیوهای AI-Native و Real-Production",
                    "طراحی و استقرار اختصاصی X Media OS",
                    "طراحی و آموزش AI Agentهای برند اختصاصی",
                    "مدیریت کامل انتشار، ایونت‌ها و کمپین‌های ۳۶۰"
                ),
                priceEstimate = "سفارشی / تماس با مشاوره ارشد",
                aiScore = "AI-Ability: ۱۰۰٪"
            )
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
                            imageVector = Icons.Default.Inventory,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "مقایسه‌گر بسته‌های خدمات استدیو ایکس" else "X Studio Service Package Comparator",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "انتخاب هوشمند بسته متناسب با هدف قیف برند شما" else "Select the ideal package aligned with your brand funnel",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // PACKAGE SELECTOR TABS
            ScrollableTabRow(
                selectedTabIndex = selectedPackageIndex,
                containerColor = MidnightBlack.copy(alpha = 0.6f),
                contentColor = TurquoisePrimary,
                edgePadding = 0.dp,
                divider = { HorizontalDivider(color = BorderDark.copy(alpha = 0.4f)) }
            ) {
                packages.forEachIndexed { idx, pkg ->
                    Tab(
                        selected = selectedPackageIndex == idx,
                        onClick = { selectedPackageIndex = idx },
                        text = {
                            Text(
                                text = if (isPersian) pkg.titlePersian.split(" (")[0] else pkg.titleEnglish,
                                fontSize = 11.sp,
                                fontWeight = if (selectedPackageIndex == idx) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedPackageIndex == idx) TurquoisePrimary else TextSecondary
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CURRENTLY SELECTED PACKAGE DETAIL CARD
            val activePkg = packages[selectedPackageIndex]

            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.5.dp,
                    if (activePkg.isRecommended) Brush.horizontalGradient(listOf(TurquoisePrimary, CopperSecondary))
                    else GlassBorderBrush
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPersian) activePkg.titlePersian else activePkg.titleEnglish,
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = activePkg.tagPersian,
                                color = CopperSecondary,
                                fontSize = 11.sp
                            )
                        }

                        Surface(
                            color = TurquoiseContainer,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary)
                        ) {
                            Text(
                                text = activePkg.aiScore,
                                color = TurquoisePrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = BorderDark.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // ITEMS LIST
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activePkg.items.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(TurquoiseContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = TurquoisePrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item,
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderDark.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // PRICE ESTIMATE & ORDER BUTTON
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isPersian) "برآورد سرمایه‌گذاری:" else "Estimated Investment:",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                            Text(
                                text = activePkg.priceEstimate,
                                color = TurquoisePrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = { onSelectPackage(activePkg.titleEnglish) },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Launch,
                                contentDescription = null,
                                tint = MidnightBlack,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "سفارش & بریف" else "Order & Brief",
                                color = MidnightBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
