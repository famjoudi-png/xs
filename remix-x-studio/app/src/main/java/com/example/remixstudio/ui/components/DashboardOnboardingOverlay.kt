package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*

data class OnboardingStep(
    val stepIndex: Int,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val spotlightTopPercent: Float = 0.2f,
    val spotlightLeftPercent: Float = 0.5f,
    val spotlightWidthDp: Int = 200,
    val spotlightHeightDp: Int = 100,
    val voiceShortcutsEn: List<String>,
    val voiceShortcutsFa: List<String>
)

/**
 * Onboarding Spotlight Overlay for X Studio.
 * Highlights specific dashboard regions and provides voice command shortcuts relevant to the view.
 */
@Composable
fun DashboardOnboardingOverlay(
    isPersian: Boolean = true,
    onDismiss: () -> Unit,
    onExecuteVoiceCommand: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var currentStepIndex by remember { mutableStateOf(0) }

    val steps = remember {
        listOf(
            OnboardingStep(
                stepIndex = 0,
                titleEn = "X Studio Command Center & Hubs",
                titleFa = "مرکز فرماندهی و هاب‌های ۸گانه X Studio",
                descriptionEn = "Explore the 8 specialized hubs: X Creative, X Production, X Media, X Digital, X Architectury, and more.",
                descriptionFa = "به هاب‌های تخصصی استودیو از جمله کریتیو، پروداکشن، مدیا و معماری برند دسترسی کامل داشته باشید.",
                spotlightTopPercent = 0.15f,
                spotlightLeftPercent = 0.5f,
                spotlightWidthDp = 320,
                spotlightHeightDp = 90,
                voiceShortcutsEn = listOf("Switch to X Creative", "Open Architecture Hub", "Show All Projects"),
                voiceShortcutsFa = listOf("تغییر به هاب کریتیو", "باز کردن هاب معماری", "نمایش همه پروژه‌ها")
            ),
            OnboardingStep(
                stepIndex = 1,
                titleEn = "Gemini Contextual AI & Quick Actions",
                titleFa = "دستیار هوشمند Gemini و میانبرهای صوتی",
                descriptionEn = "Use hands-free voice commands or the FAB speed dial to auto-generate shot lists, summaries, and copy.",
                descriptionFa = "با استفاده از دکمه شناور یا دستیار صوتی، شات‌لیست، گزارش مدیریتی و متن تبلیغاتی تولید کنید.",
                spotlightTopPercent = 0.82f,
                spotlightLeftPercent = 0.85f,
                spotlightWidthDp = 100,
                spotlightHeightDp = 100,
                voiceShortcutsEn = listOf("Create AI Shot List", "Draft Campaign Copy", "Summarize Project"),
                voiceShortcutsFa = listOf("تولید شات‌لیست", "نگارش متن تبلیغاتی", "خلاصه مدیریتی پروژه")
            ),
            OnboardingStep(
                stepIndex = 2,
                titleEn = "Creative Flow Focus Engine",
                titleFa = "موتور تمرکز و جریان خلاقیت (Creative Flow)",
                descriptionEn = "Activate low-distraction Pomodoro timer to suppress notifications and stay in deep creative flow.",
                descriptionFa = "تایمر پومودورو را برای کاهش حواس‌پرتی و حفظ تمرکز عمیق روی تولید محتوا فعال کنید.",
                spotlightTopPercent = 0.35f,
                spotlightLeftPercent = 0.5f,
                spotlightWidthDp = 280,
                spotlightHeightDp = 120,
                voiceShortcutsEn = listOf("Start 25m Creative Flow", "Pause Flow Timer", "Toggle Silent Mode"),
                voiceShortcutsFa = listOf("شروع ۲۵ دقیقه تمرکز", "توقف تایمر جریان", "حالت بی‌صدا")
            ),
            OnboardingStep(
                stepIndex = 3,
                titleEn = "Visual Version Control & Digital Whiteboard",
                titleFa = "کنترل نسخه‌ها و بوم دیجیتال ایده پردازی",
                descriptionEn = "Scrub through text iterations, compare diffs, and sketch team concepts on the shared whiteboard canvas.",
                descriptionFa = "تغییرات متن‌ها را در زمان مقایسه کنید و ایده‌های تیم را روی تخته وایت‌برد سنجاق نمایید.",
                spotlightTopPercent = 0.55f,
                spotlightLeftPercent = 0.5f,
                spotlightWidthDp = 300,
                spotlightHeightDp = 140,
                voiceShortcutsEn = listOf("Open Visual Whiteboard", "Restore Previous Version", "Organize Assets"),
                voiceShortcutsFa = listOf("باز کردن تخته وایت‌برد", "بازیابی نسخه قبلی", "سازماندهی فایل‌ها")
            )
        )
    }

    val activeStep = steps[currentStepIndex]

    // Pulsing animation for spotlight border
    val infiniteTransition = rememberInfiniteTransition(label = "SpotlightPulse")
    val borderGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BorderGlow"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable(onClick = { /* Intercept clicks behind overlay */ })
    ) {
        // Spotlight Hole Canvas Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            val spotCenterX = canvasWidth * activeStep.spotlightLeftPercent
            val spotCenterY = canvasHeight * activeStep.spotlightTopPercent
            val spotWidthPx = activeStep.spotlightWidthDp.dp.toPx()
            val spotHeightPx = activeStep.spotlightHeightDp.dp.toPx()

            // Draw dark backdrop
            drawRect(color = Color.Black.copy(alpha = 0.85f))

            // Cut out spotlight hole
            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(spotCenterX - spotWidthPx / 2, spotCenterY - spotHeightPx / 2),
                size = Size(spotWidthPx, spotHeightPx),
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                blendMode = BlendMode.Clear
            )
        }

        // Spotlight Pulsing Glow Ring
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenWidth = maxWidth
            val screenHeight = maxHeight

            val spotLeft = (screenWidth * activeStep.spotlightLeftPercent) - (activeStep.spotlightWidthDp.dp / 2)
            val spotTop = (screenHeight * activeStep.spotlightTopPercent) - (activeStep.spotlightHeightDp.dp / 2)

            Box(
                modifier = Modifier
                    .offset(x = spotLeft, y = spotTop)
                    .size(activeStep.spotlightWidthDp.dp, activeStep.spotlightHeightDp.dp)
                    .border(
                        BorderStroke(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    TurquoisePrimary.copy(alpha = borderGlowAlpha),
                                    CopperSecondary.copy(alpha = borderGlowAlpha)
                                )
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            )
        }

        // Floating Callout Card Component
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MidnightBlack,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, TurquoisePrimary),
                shadowElevation = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Step Indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SurfaceDark,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Text(
                                text = if (isPersian) "راهنمای گام ${currentStepIndex + 1} از ${steps.size}" else "Step ${currentStepIndex + 1} of ${steps.size}",
                                color = TurquoisePrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isPersian) activeStep.titleFa else activeStep.titleEn,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isPersian) activeStep.descriptionFa else activeStep.descriptionEn,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(color = BorderDark)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Voice Command Shortcuts Section
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "فرمان‌های صوتی مرتبط:" else "Relevant Voice Shortcuts:",
                            color = CopperSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val shortcuts = if (isPersian) activeStep.voiceShortcutsFa else activeStep.voiceShortcutsEn
                    shortcuts.forEach { shortcut ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onExecuteVoiceCommand(shortcut)
                                    onDismiss()
                                },
                            color = SurfaceDark,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "“$shortcut”",
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Bottom Navigation Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                            }
                        ) {
                            Text(if (isPersian) "رد شدن" else "Skip", color = TextMuted, fontSize = 12.sp)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (currentStepIndex > 0) {
                                OutlinedButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        currentStepIndex--
                                    },
                                    border = BorderStroke(1.dp, BorderDark),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(if (isPersian) "قبلی" else "Previous", color = TextPrimary, fontSize = 12.sp)
                                }
                            }

                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (currentStepIndex < steps.size - 1) {
                                        currentStepIndex++
                                    } else {
                                        onDismiss()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (currentStepIndex < steps.size - 1) (if (isPersian) "بعدی" else "Next") else (if (isPersian) "شروع کار" else "Get Started"),
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
