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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*
import kotlinx.coroutines.delay

data class BrandItem(
    val id: String,
    val namePersian: String,
    val nameEnglish: String,
    val categoryPersian: String,
    val categoryEnglish: String,
    val metricPersian: String,
    val metricEnglish: String,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
fun BrandLogoMarqueeSlider(
    isPersian: Boolean = true,
    onBrandClick: ((BrandItem) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val brands = remember {
        listOf(
            BrandItem("bmw", "بی‌ام‌و (BMW)", "BMW Group", "خودروسازی پریمیوم", "Premium Auto", "۴.۸× نرخ تعامل کمپین", "4.8x Campaign Engagement", Icons.Default.DirectionsCar, Color(0xFF0066B1)),
            BrandItem("mini", "مینی (MINI)", "MINI Cooper", "خودرو & سبک زندگی", "Lifestyle Auto", "۳.۲M بازدید ویدیوی AI", "3.2M AI Video Views", Icons.Default.DirectionsCar, Color(0xFFE63946)),
            BrandItem("snapp", "اسنپ (Snapp)", "Snapp Inc.", "سوپراپ & فناوری", "SuperApp Tech", "+۲۲۰٪ تبدیل کپی‌رایتینگ", "+220% Copywriting Conv.", Icons.Default.PhoneIphone, Color(0xFF00D166)),
            BrandItem("digikala", "دیجی‌کالا (Digikala)", "Digikala", "تجارت الکترونیک", "E-Commerce", "۵۰۰+ تیزر اتوماتیک AI", "500+ AI Video Blueprints", Icons.Default.ShoppingBag, Color(0xFFEF394E)),
            BrandItem("chabahar", "منطقه آزاد چابهار", "Chabahar Free Zone", "گردشگری & برندینگ ملی", "National Tourism", "برندینگ بین‌المللی ۳۶۰°", "360° Intl Branding", Icons.Default.Landscape, Color(0xFF00B4D8)),
            BrandItem("tile", "صنایع کاشی & سرامیک", "Ceramics & Tile Ind.", "صنایع ساختمانی & صادرات", "Export Construction", "ری‌برندینگ صادراتی خاورمیانه", "Middle East Rebranding", Icons.Default.Domain, Color(0xFFE9C46A)),
            BrandItem("bank", "بانک ملی ایران", "Bank Melli", "خدمات مالی & دیجیتال", "Fintech & Banking", "کمپین AI نئوبانک", "Neobank AI Campaign", Icons.Default.AccountBalance, Color(0xFF2A9D8F)),
            BrandItem("mci", "همراه اول / ایرانسل", "Telecom Giant", "ارتباطات & داده", "Telecom Data", "پادکست برندی & موشن", "Branded Podcast Engine", Icons.Default.CellTower, Color(0xFFF4A261))
        )
    }

    var selectedBrand by remember { mutableStateOf<BrandItem?>(null) }
    val listState = rememberLazyListState()

    // Smooth conveyor effect auto scrolling
    LaunchedEffect(Unit) {
        while (true) {
            delay(2500)
            if (!listState.isScrollInProgress) {
                val currentIndex = listState.firstVisibleItemIndex
                if (currentIndex >= brands.size - 1) {
                    listState.scrollToItem(0, 0)
                } else {
                    listState.animateScrollToItem(currentIndex + 1)
                }
            }
        }
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderWidth = 1.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(TurquoiseContainer)
                            .border(1.dp, TurquoisePrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "مشتریان کلیدی & نقاله تعاملی برندها" else "Key Clients & Interactive Brand Conveyor",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "برندهایی که با سیستم‌عامل X Studio تجربه و نتایج استثنایی خلق کرده‌اند" else "Brands powered by X Studio AI OS and creative strategy",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isPersian) "نقاله زنده ➔" else "Live Conveyor ➔",
                        color = TurquoisePrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CONTINUOUS MARQUEE SLIDER
            LazyRow(
                state = listState,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(brands + brands) { brand ->
                    Surface(
                        color = SurfaceDark,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, brand.accentColor.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .width(210.dp)
                            .clickable {
                                selectedBrand = brand
                                if (onBrandClick != null) onBrandClick(brand)
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = brand.accentColor.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = brand.icon,
                                            contentDescription = null,
                                            tint = brand.accentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Surface(
                                    color = MidnightBlack,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (isPersian) brand.categoryPersian else brand.categoryEnglish,
                                        color = TextSecondary,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = if (isPersian) brand.namePersian else brand.nameEnglish,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) brand.metricPersian else brand.metricEnglish,
                                    color = TurquoisePrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // BRAND DETAILS COLLAPSIBLE EXPANDER
            AnimatedVisibility(
                visible = selectedBrand != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                selectedBrand?.let { b ->
                    Column {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            color = MidnightBlack,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, b.accentColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = b.icon, contentDescription = null, tint = b.accentColor, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = if (isPersian) b.namePersian else b.nameEnglish, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    IconButton(onClick = { selectedBrand = null }, modifier = Modifier.size(24.dp)) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isPersian)
                                        "همکاری استراتژیک با ${b.namePersian} در زمینه تولید سناریوهای خلاق، ویدیوهای هوش مصنوعی و کپی‌رایتینگ استراتژیک. شاخص عملکرد کلیدی: ${b.metricPersian}."
                                    else
                                        "Strategic cooperation with ${b.nameEnglish} delivering AI video generation, prompt engineering, and campaign scaling. KPI: ${b.metricEnglish}.",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
