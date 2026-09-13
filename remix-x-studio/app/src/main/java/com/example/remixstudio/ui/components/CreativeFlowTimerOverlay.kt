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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*
import kotlinx.coroutines.delay

/**
 * Creative Flow Focus Timer & Low-Distraction Ambient Overlay.
 * Suppresses non-critical notifications, displays active timer, and maintains creative momentum.
 */
@Composable
fun CreativeFlowTimerOverlay(
    isPersian: Boolean = true,
    isActive: Boolean,
    secondsRemaining: Int,
    totalSeconds: Int,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onCloseOverlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    val minutes = secondsRemaining / 60
    val seconds = secondsRemaining % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)
    val progress = if (totalSeconds > 0) secondsRemaining.toFloat() / totalSeconds.toFloat() else 0f

    // Ambient pulsing glow for low-distraction mode
    val infiniteTransition = rememberInfiniteTransition(label = "FlowBreath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BreathPulse"
    )

    // Low-distraction ambient frame overlay when active
    Box(modifier = modifier.fillMaxSize()) {
        if (isActive) {
            // Ambient Low-Distraction Glow Border around the entire screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        BorderStroke(
                            width = 3.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    TurquoisePrimary.copy(alpha = 0.6f),
                                    CopperSecondary.copy(alpha = 0.6f),
                                    TurquoisePrimary.copy(alpha = 0.6f)
                                )
                            )
                        )
                    )
            )

            // Top Status Pill: Notification Suppressed & Creative Flow Active
            Surface(
                color = MidnightBlack.copy(alpha = 0.95f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, TurquoisePrimary),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(TurquoisePrimary, CircleShape)
                    )

                    Text(
                        text = if (isPersian) "حالت تمرکز خلاق (اعلا‌ن‌ها متوقف شدند) • $timeFormatted" else "Creative Flow Active • $timeFormatted",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleTimer()
                        },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = "Pause", tint = CopperSecondary, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

/**
 * Creative Flow Timer Controller Card Modal / Control Dialog
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreativeFlowTimerControlModal(
    isPersian: Boolean = true,
    isActive: Boolean,
    secondsRemaining: Int,
    totalSeconds: Int,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSelectDurationMinutes: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = LocalHapticFeedback.current

    val minutes = secondsRemaining / 60
    val seconds = secondsRemaining % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)
    val progress = if (totalSeconds > 0) secondsRemaining.toFloat() / totalSeconds.toFloat() else 0f

    BasicAlertDialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            color = MidnightBlack,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, TurquoisePrimary),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "تایمر پومودورو جریان خلاقیت" else "Creative Flow Focus Engine",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Time Circular Progress Display
                Box(
                    modifier = Modifier.size(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxSize(),
                        color = TurquoisePrimary,
                        strokeWidth = 8.dp,
                        trackColor = SurfaceDark
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = timeFormatted,
                            color = TextPrimary,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (isActive) (if (isPersian) "در حال تمرکز عمیق" else "Deep Focus Mode")
                                   else (if (isPersian) "آماده برای شروع" else "Ready to Flow"),
                            color = if (isActive) TurquoisePrimary else TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Duration Selector Chips (15m, 25m, 45m, 60m)
                Text(
                    text = if (isPersian) "انتخاب زمان تمرکز:" else "Select Focus Duration:",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 25, 45, 60).forEach { mins ->
                        val selected = (totalSeconds / 60) == mins
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectDurationMinutes(mins)
                                },
                            color = if (selected) TurquoisePrimary else SurfaceDark,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) TurquoisePrimary else BorderDark)
                        ) {
                            Text(
                                text = "$mins m",
                                color = if (selected) MidnightBlack else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 8.dp)
                                    .wrapContentWidth(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Notification Suppression Info Box
                Surface(
                    color = SurfaceDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "در طول زمان تمرکز، اعلان‌های غیر ضروری سیستم فیلتر خواهند شد."
                                   else "Non-critical notifications are suppressed during Creative Flow.",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Control Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onResetTimer()
                        },
                        border = BorderStroke(1.dp, BorderDark),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isPersian) "ریست" else "Reset", color = TextPrimary, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleTimer()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActive) CopperSecondary else TurquoisePrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.5f)
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = MidnightBlack,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isActive) (if (isPersian) "توقف تمرکز" else "Pause Flow")
                                   else (if (isPersian) "شروع جریان" else "Start Flow"),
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
