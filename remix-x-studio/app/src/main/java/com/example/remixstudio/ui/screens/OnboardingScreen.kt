package com.example.remixstudio.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.preferences.UserPreferencesManager
import kotlinx.coroutines.launch

private data class OnboardingPageData(
    val titleEn: String,
    val titleFa: String,
    val descEn: String,
    val descFa: String,
    val icon: ImageVector,
    val accentColor: Color
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    userPreferencesManager: UserPreferencesManager = UserPreferencesManager(LocalContext.current),
    onOnboardingFinished: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val isPersian by userPreferencesManager.isPersianFlow.collectAsState(initial = true)

    val pages = listOf(
        OnboardingPageData(
            titleEn = "X Studio Universal OS",
            titleFa = "سیستم عامل جامع ایکس استودیو",
            descEn = "A Persian-first Creative Civilization OS unifying 8 Creative Hubs for digital content, strategy, and cinematic production.",
            descFa = "سیستم عامل خلاقیت و مدیریت محتوا با پشتیبانی کامل از زبان فارسی و ۸ هاب تخصصی تولید دیجیتال.",
            icon = Icons.Default.AutoAwesome,
            accentColor = Color(0xFF00E5FF)
        ),
        OnboardingPageData(
            titleEn = "Decoupled Headless CMS",
            titleFa = "مدیریت محتوای مستقل و ایزوله",
            descEn = "Isolated security passkey gate with real-time schema builders, bulk JSON exports, and automation workflows.",
            descFa = "درگاه امنیتی ایزوله با قابلیت ساخت اسکیما، خروجی داده‌ها و اتوماسیون فرآیندها.",
            icon = Icons.Default.Security,
            accentColor = Color(0xFFFFB74D)
        ),
        OnboardingPageData(
            titleEn = "Cursor Data Export Bundle",
            titleFa = "بسته کامل توسعه با IDE کرسر",
            descEn = "Direct JSON export package API linking CMS models, workflows, and presets directly into Cursor IDE for AI automation.",
            descFa = "ارسال کامل داده‌ها و متادیتای پروژه به برنامه‌نویسی IDE کرسر برای اتوماسیون با هوش مصنوعی.",
            icon = Icons.Default.Code,
            accentColor = Color(0xFF10B981)
        ),
        OnboardingPageData(
            titleEn = "Realtime Team Collaboration",
            titleFa = "همکاری همزمان اعضای تیم",
            descEn = "Live editor presence broadcasting with user activity audit logs and granular team role permissions.",
            descFa = "مشاهده همزمان اعضای فعال، لاگ تغییرات لحظه‌ای و مدیریت سطح دسترسی اعضای تیم.",
            icon = Icons.Default.Group,
            accentColor = Color(0xFFAB47BC)
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0D14))
            .testTag("onboarding_screen_container")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar with Language Toggle & Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Language Switcher Chip
                FilterChip(
                    selected = isPersian,
                    onClick = {
                        coroutineScope.launch {
                            userPreferencesManager.setPersianLanguage(!isPersian)
                        }
                    },
                    label = { Text(if (isPersian) "فارسی / FA" else "English / EN", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF101726),
                        selectedLabelColor = Color(0xFF00E5FF)
                    )
                )

                // Skip Button
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            userPreferencesManager.setOnboardingCompleted(true)
                            onOnboardingFinished()
                        }
                    },
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = if (isPersian) "رد شدن" else "Skip",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            // Central Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("onboarding_pager")
            ) { pageIndex ->
                val item = pages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Icon Circle
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        item.accentColor.copy(alpha = 0.3f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .border(2.dp, item.accentColor.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = item.accentColor,
                            modifier = Modifier.size(56.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Title
                    Text(
                        text = if (isPersian) item.titleFa else item.titleEn,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Description
                    Text(
                        text = if (isPersian) item.descFa else item.descEn,
                        fontSize = 15.sp,
                        color = Color(0xFFB0BEC5),
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }

            // Bottom Navigation Controls & Indicators
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page Indicator Dots
                Row(
                    modifier = Modifier.padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (isSelected) 12.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) pages[index].accentColor else Color.Gray.copy(alpha = 0.4f)
                                )
                        )
                    }
                }

                // Action Button (Next or Get Started)
                val isLastPage = pagerState.currentPage == pages.size - 1
                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (isLastPage) {
                                userPreferencesManager.setOnboardingCompleted(true)
                                onOnboardingFinished()
                            } else {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag(if (isLastPage) "onboarding_finish_button" else "onboarding_next_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLastPage) Color(0xFF00E5FF) else Color(0xFF101726)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = when {
                                isLastPage && isPersian -> "شروع کار با ایکس استودیو"
                                isLastPage -> "Get Started with X Studio"
                                isPersian -> "بعدی"
                                else -> "Next"
                            },
                            color = if (isLastPage) Color.Black else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = if (isLastPage) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = if (isLastPage) Color.Black else Color(0xFF00E5FF)
                        )
                    }
                }
            }
        }
    }
}
