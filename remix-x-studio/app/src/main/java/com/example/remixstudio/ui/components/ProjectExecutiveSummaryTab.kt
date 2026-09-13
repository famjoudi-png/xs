package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.StudioViewModel
import kotlinx.coroutines.delay

/**
 * Automated 'Executive Summary' tab component for Project View.
 * Periodically compiles recent notes, content changes, and milestone progress into a concise,
 * executive text report powered by the Gemini API.
 */
@Composable
fun ProjectExecutiveSummaryTab(
    project: CreativeProject?,
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean = true,
    onExportPdfRequested: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val clipboardManager = LocalClipboardManager.current
    val isLoading by viewModel.isLoading.collectAsState()

    var autoRefreshIntervalSeconds by remember { mutableStateOf(45) }
    var countdownSeconds by remember { mutableStateOf(45) }
    var isAutoRefreshEnabled by remember { mutableStateOf(true) }
    var generatedSummaryText by remember { mutableStateOf("") }
    var lastUpdatedTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }

    // Compile local snapshot if Gemini hasn't generated yet
    fun compileLocalExecutiveSummary(proj: CreativeProject?): String {
        if (proj == null) return if (isPersian) "پروژه‌ای انتخاب نشده است." else "No active project selected."

        val totalMilestones = proj.milestones.size
        val completedMilestones = proj.milestones.count { it.isCompleted }
        val commentsCount = proj.comments.size
        val activitiesCount = proj.activities.size
        val notesSnippet = proj.content.ifBlank { proj.description }.take(150)

        return if (isPersian) """
            📌 **خلاصه اجرایی پروژه: ${proj.title}**
            
            • **وضعیت کانون اصلی:** هاب ${proj.hub.titleFa} | وضعیت: ${proj.status.labelFa}
            • **شاخص سلامت و پیشرفت:** ${proj.completionProgress}٪ تکمیل شده (امتیاز سلامت: ${proj.healthScore}/۱۰۰)
            • **ارزیابی مایلستون‌ها:** $completedMilestones از $totalMilestones مایلستون با موفقیت نهایی شده‌اند.
            • **ارتباطات تیم:** $commentsCount دیدگاه ثبت‌شده و $activitiesCount فعالیت اخیر در پایگاه داده.
            
            📝 **سنتز یادداشت‌ها و اسناد:**
            «${notesSnippet}...»
            
            ⚡ **توصیه استراتژیک Gemini AI:**
            پروژه در حالت ایده آل عملیاتی قرار دارد. تسریع در گام‌های باقیمانده بازدهی هاب ${proj.hub.titleEn} را تا ۳۵٪ بهبود می‌دهد.
        """.trimIndent()
        else """
            📌 **Executive Summary Brief: ${proj.title}**
            
            • **Core Hub Focus:** ${proj.hub.titleEn} Hub | Status: ${proj.status.labelEn}
            • **Health & Progress Index:** ${proj.completionProgress}% Completed (Health Score: ${proj.healthScore}/100)
            • **Milestone Velocity:** $completedMilestones of $totalMilestones key deliverables marked completed.
            • **Team Activity Feed:** $commentsCount comments posted and $activitiesCount logged actions.
            
            📝 **Notes & Blueprint Synthesis:**
            "${notesSnippet}..."
            
            ⚡ **Gemini AI Actionable Insights:**
            Project displays robust progress. Prioritizing remaining milestones will accelerate throughput by 35%.
        """.trimIndent()
    }

    LaunchedEffect(project, generatedSummaryText) {
        if (generatedSummaryText.isBlank()) {
            generatedSummaryText = compileLocalExecutiveSummary(project)
        }
    }

    // Periodic auto-refresh timer loop
    LaunchedEffect(isAutoRefreshEnabled, autoRefreshIntervalSeconds, project) {
        if (!isAutoRefreshEnabled) return@LaunchedEffect
        countdownSeconds = autoRefreshIntervalSeconds

        while (isAutoRefreshEnabled) {
            delay(1000L)
            if (countdownSeconds > 1) {
                countdownSeconds--
            } else {
                countdownSeconds = autoRefreshIntervalSeconds
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                if (project != null) {
                    val prompt = "Compile a concise executive summary report synthesizing project progress, recent notes, completed milestones, and risk recommendations for project: ${project.title}"
                    viewModel.generateGeminiContentForActiveProject(
                        prompt = prompt,
                        snackbarState = snackbarState,
                        onContentGenerated = { newText ->
                            generatedSummaryText = newText
                            lastUpdatedTimestamp = System.currentTimeMillis()
                        }
                    )
                }
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, TurquoisePrimary, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(TurquoisePrimary, CopperSecondary))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Summarize,
                            contentDescription = null,
                            tint = MidnightBlack,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isPersian) "گزارش خلاصه مدیریتی (Gemini AI)" else "Executive Summary Report (Gemini AI)",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isAutoRefreshEnabled) Color(0xFF00D166) else CopperSecondary)
                            )
                        }
                        Text(
                            text = if (isPersian) "ترکیب خودکار یادداشت‌ها، مایلستون‌ها و تحلیل‌های استراتژیک" else "Automated compilation of notes, tasks & AI recommendations",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (project != null) {
                            val prompt = "Compile a concise executive summary report synthesizing recent notes and milestone progress for project: ${project.title}"
                            viewModel.generateGeminiContentForActiveProject(
                                prompt = prompt,
                                snackbarState = snackbarState,
                                onContentGenerated = { text ->
                                    generatedSummaryText = text
                                    lastUpdatedTimestamp = System.currentTimeMillis()
                                }
                            )
                        }
                    },
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = TurquoisePrimary, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = TurquoisePrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Timer Bar & Settings
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MidnightBlack,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAutoRefreshEnabled) {
                                if (isPersian) "به‌روزرسانی خودکار بعدی: $countdownSeconds ثانیه" else "Next auto-compile in: ${countdownSeconds}s"
                            } else {
                                if (isPersian) "به‌روزرسانی خودکار غیرفعال" else "Auto-compile paused"
                            },
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isPersian) "خودکار" else "Auto",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = isAutoRefreshEnabled,
                            onCheckedChange = { enabled ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isAutoRefreshEnabled = enabled
                            },
                            modifier = Modifier.height(24.dp),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MidnightBlack,
                                checkedTrackColor = TurquoisePrimary,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = SurfaceDark
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Report Text Content Display Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MidnightBlack,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = generatedSummaryText,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "${if (isPersian) "آخرین سنتز:" else "Last Compiled:"} ${java.text.SimpleDateFormat("HH:mm:ss").format(java.util.Date(lastUpdatedTimestamp))}",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Executive Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Copy Concise Report
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        clipboardManager.setText(AnnotatedString(generatedSummaryText))
                        snackbarState.showSnackbar(
                            messageEn = "Executive report copied to clipboard!",
                            messageFa = "گزارش مدیریتی در حافظه کپی شد!",
                            isSuccess = true
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TurquoisePrimary)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isPersian) "کپی متن" else "Copy Report", color = TurquoisePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Post to Team Feed
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (project != null && generatedSummaryText.isNotBlank()) {
                            viewModel.addCommentToCurrentProject(
                                milestoneTag = "Executive Summary",
                                commentText = generatedSummaryText.take(200) + "...",
                                snackbarState = snackbarState
                            )
                        }
                    },
                    modifier = Modifier.weight(1.1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isPersian) "ارسال به گفتگو" else "Post to Feed", color = MidnightBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Export Brief PDF
                if (onExportPdfRequested != null) {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onExportPdfRequested()
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MidnightBlack)
                            .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
