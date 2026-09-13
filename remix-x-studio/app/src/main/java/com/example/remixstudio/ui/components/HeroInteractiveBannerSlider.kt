package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.R
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.WebsiteSection
import kotlinx.coroutines.delay

data class HeroBannerItem(
    val id: String,
    val badgeFa: String,
    val badgeEn: String,
    val titleFa: String,
    val titleEn: String,
    val descFa: String,
    val descEn: String,
    val buttonTextFa: String,
    val buttonTextEn: String,
    val icon: ImageVector,
    val imageResId: Int,
    val targetSection: WebsiteSection?,
    val targetScreen: Screen?
)

@Composable
fun HeroInteractiveBannerSlider(
    isPersian: Boolean = true,
    onNavigateToSection: (WebsiteSection) -> Unit,
    onNavigateToScreen: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentIndex by remember { mutableIntStateOf(0) }

    val banners = remember {
        listOf(
            HeroBannerItem(
                id = "nexus_banner",
                badgeFa = "X NEXUS • تخمین هوشمند",
                badgeEn = "X NEXUS • Smart Estimate",
                titleFa = "محاسبه آنلاین هزینه & ثبت بریف سفارشی پروژه",
                titleEn = "Online Budget Estimation & Custom Project Brief Intake",
                descFa = "برآورد آنی زمان‌بندی، تعداد فریم‌ها و هزینه تولید تیزر سینمایی AI، کپی‌رایتینگ و وب‌اپلیکیشن.",
                descEn = "Instant AI estimation for budgets, rendering time, framing, and full-stack digital asset production.",
                buttonTextFa = "محاسبه هزینه & ثبت بریف ➔",
                buttonTextEn = "Calculate Cost & Brief ➔",
                icon = Icons.Default.Calculate,
                imageResId = R.drawable.nexus_banner_img_1785675389624,
                targetSection = WebsiteSection.NEXUS,
                targetScreen = null
            ),
            HeroBannerItem(
                id = "academy_banner",
                badgeFa = "X ACADEMY • دوره هوش مصنوعی",
                badgeEn = "X ACADEMY • AI Masterclass",
                titleFa = "دوره جامع مهندسی پرامپت & ساخت تیزر سینمایی AI",
                titleEn = "Cinematic Prompt Engineering & AI Video Masterclass",
                descFa = "آموزش گام به گام مدل‌های Higgsfield، Midjourney v6 و پرامپت‌نویسی سناریوی تبلیغاتی.",
                descEn = "Step-by-step masterclasses covering Higgsfield, Midjourney v6, and commercial screenwriting.",
                buttonTextFa = "ورود به کلاس‌های آکادمی ➔",
                buttonTextEn = "Explore Academy Masterclasses ➔",
                icon = Icons.Default.School,
                imageResId = R.drawable.academy_banner_img_1785675402896,
                targetSection = WebsiteSection.ACADEMY,
                targetScreen = null
            ),
            HeroBannerItem(
                id = "os_banner",
                badgeFa = "X STUDIO OS • استودیو خلاق",
                badgeEn = "X STUDIO OS • Creative Engine",
                titleFa = "داشبورد تولید پروژه & رمیکس هوشمند هوش مصنوعی",
                titleEn = "Project Dashboard & Smart AI Remixer Engine",
                descFa = "دسترسی مستقیم به ابزار رمیکسر، مدیریت نشست‌های فعال و تولید محتوا مبتنی بر مدل Gemini.",
                descEn = "Direct access to AI Remixer, active creative sessions, and Gemini content workspace.",
                buttonTextFa = "ورود به داشبورد پروژه ➔",
                buttonTextEn = "Enter Project Dashboard ➔",
                icon = Icons.Default.AutoAwesome,
                imageResId = R.drawable.img_xstudio_hero_banner_1785580554352,
                targetSection = null,
                targetScreen = Screen.HOME
            ),
            HeroBannerItem(
                id = "blog_banner",
                badgeFa = "X BLOG • مجله دیجی‌ارکیتکچر",
                badgeEn = "X BLOG • Digital Architecture Magazine",
                titleFa = "مقالات تحلیلی، فناوری‌های AI & راهنمای کپی‌رایتینگ",
                titleEn = "Analytical Articles, AI Tech Trends & Strategic Copywriting",
                descFa = "جدیدترین تحلیل‌ها درباره مدل‌های مولد، معماری برندهای ترنسدیجیتال و ممیزی کیفی محتوا.",
                descEn = "Latest insights on generative AI models, transdigital brand architecture, and QA scorecards.",
                buttonTextFa = "مطالعه مقالات بلاگ ➔",
                buttonTextEn = "Read Blog Articles ➔",
                icon = Icons.Default.Article,
                imageResId = R.drawable.blog_banner_img_1785675417764,
                targetSection = WebsiteSection.BLOG,
                targetScreen = null
            ),
            HeroBannerItem(
                id = "venture_banner",
                badgeFa = "X VENTURE • جذب سرمایه",
                badgeEn = "X VENTURE • Capital Fund",
                titleFa = "همکاری و جذب سرمایه برای استارتاپ‌های AI-Native",
                titleEn = "Co-investment & Accelerator for AI-Native Startups",
                descFa = "پشتیبانی زیرساختی X OS، مشاوره ارشد استراتژی و تامین سرمایه بذری برای پروژه‌های برتر.",
                descEn = "X OS infrastructure, senior strategic advisory, and seed capital for high-impact AI ventures.",
                buttonTextFa = "بررسی شرایط جذب سرمایه ➔",
                buttonTextEn = "Review Venture Capital ➔",
                icon = Icons.Default.TrendingUp,
                imageResId = R.drawable.venture_banner_img_1785675432810,
                targetSection = WebsiteSection.VENTURE,
                targetScreen = null
            )
        )
    }

    // Auto-advance banner every 5 seconds
    LaunchedEffect(currentIndex) {
        delay(5000L)
        currentIndex = (currentIndex + 1) % banners.size
    }

    val currentBanner = banners[currentIndex]

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (currentBanner.targetSection != null) {
                    onNavigateToSection(currentBanner.targetSection)
                } else if (currentBanner.targetScreen != null) {
                    onNavigateToScreen(currentBanner.targetScreen)
                }
            },
        shape = RoundedCornerShape(20.dp),
        borderWidth = 1.5.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
        ) {
            // Background Image
            Image(
                painter = painterResource(id = currentBanner.imageResId),
                contentDescription = if (isPersian) currentBanner.titleFa else currentBanner.titleEn,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Dark Cinematic Gradient Overlays
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MidnightBlack.copy(alpha = 0.55f),
                                MidnightBlack.copy(alpha = 0.82f),
                                MidnightBlack.copy(alpha = 0.98f)
                            )
                        )
                    )
            )

            // Glowing cyan accent line top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                TurquoisePrimary,
                                CopperSecondary,
                                Color.Transparent
                            )
                        )
                    )
                    .align(Alignment.TopCenter)
            )

            // Content Overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header Row (Badge + Navigation Controls)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.6f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = currentBanner.icon,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) currentBanner.badgeFa else currentBanner.badgeEn,
                                color = TurquoisePrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Chevron Next / Prev Controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                currentIndex = if (currentIndex > 0) currentIndex - 1 else banners.size - 1
                            },
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(SurfaceDark.copy(alpha = 0.7f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Previous Banner",
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                currentIndex = (currentIndex + 1) % banners.size
                            },
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(SurfaceDark.copy(alpha = 0.7f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Next Banner",
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Middle Text Content (Animated Slide Transition)
                AnimatedContent(
                    targetState = currentBanner,
                    transitionSpec = {
                        fadeIn() + slideInHorizontally { width -> width / 3 } togetherWith
                                fadeOut() + slideOutHorizontally { width -> -width / 3 }
                    },
                    label = "BannerTextAnimation"
                ) { banner ->
                    Column {
                        Text(
                            text = if (isPersian) banner.titleFa else banner.titleEn,
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = 22.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (isPersian) banner.descFa else banner.descEn,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Bottom Action Button + Page Indicator Dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (currentBanner.targetSection != null) {
                                onNavigateToSection(currentBanner.targetSection)
                            } else if (currentBanner.targetScreen != null) {
                                onNavigateToScreen(currentBanner.targetScreen)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            imageVector = currentBanner.icon,
                            contentDescription = null,
                            tint = MidnightBlack,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) currentBanner.buttonTextFa else currentBanner.buttonTextEn,
                            color = MidnightBlack,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Indicator Dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        banners.forEachIndexed { index, _ ->
                            val isSelected = index == currentIndex
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (isSelected) 18.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) TurquoisePrimary else BorderDark)
                                    .clickable { currentIndex = index }
                            )
                        }
                    }
                }
            }
        }
    }
}
