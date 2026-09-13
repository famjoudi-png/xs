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
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.ui.theme.*

/**
 * Context-aware Gemini Quick Actions Floating Action Button (FAB) and Speed Dial Menu.
 * Uses current project context (title, hub, milestones, status) to suggest and execute common commands.
 */
@Composable
fun ContextualAiQuickActionsFab(
    project: CreativeProject?,
    isPersian: Boolean = true,
    onExecuteAction: (String) -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onOpenKnowledgeBase: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    // Context-based command suggestions
    val hubTitle = if (isPersian) (project?.hub?.titleFa ?: "ایکس کریتیو") else (project?.hub?.titleEn ?: "X Creative")
    val projectTitle = project?.title?.ifBlank { "Project" } ?: "Project"

    val contextualActions = remember(project, isPersian) {
        listOf(
            "ExecutiveSummary" to if (isPersian) "تدوین گزارش خلاصه مدیریتی" else "Generate Executive Summary Report",
            "ShotList" to if (isPersian) "تولید شات‌لیست ساخت $hubTitle" else "Create AI Shot List for $hubTitle",
            "Milestones" to if (isPersian) "پیشنهاد ۳ مایلستون جدید" else "Suggest Next 3 Milestones",
            "PersianCopy" to if (isPersian) "نگارش متن تبلیغاتی و کمپین" else "Draft Campaign Copy & Headlines",
            "Knowledge" to if (isPersian) "مرجع کتابخانه X Studio" else "Open Knowledge Base Reference",
            "Voice" to if (isPersian) "دستیار صوتی و فرمان صوتی" else "Launch AI Voice Assistant",
            "ExportPdf" to if (isPersian) "خروجی PDF گزارش پروژه" else "Export Executive Brief PDF"
        )
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomEnd
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Expanded Speed Dial Menu Options
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    color = MidnightBlack,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, TurquoisePrimary),
                    shadowElevation = 12.dp,
                    modifier = Modifier.widthIn(max = 290.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "فرمان‌های پیشنهادی Gemini AI" else "Gemini Contextual Actions",
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isExpanded = false
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted, modifier = Modifier.size(14.dp))
                            }
                        }

                        Text(
                            text = if (isPersian) "پیشنهاد بر اساس هاب $hubTitle و پروژه $projectTitle" else "Context: $hubTitle / $projectTitle",
                            color = TextMuted,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        HorizontalDivider(color = BorderDark)

                        contextualActions.forEach { (actionKey, labelText) ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        isExpanded = false
                                        when (actionKey) {
                                            "Knowledge" -> onOpenKnowledgeBase()
                                            "Voice" -> onOpenVoiceAssistant()
                                            "ExportPdf" -> onExportPdf()
                                            else -> onExecuteAction(labelText)
                                        }
                                    },
                                color = SurfaceDark,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BorderDark)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = when (actionKey) {
                                                "ExecutiveSummary" -> Icons.Default.Summarize
                                                "ShotList" -> Icons.Default.Videocam
                                                "Milestones" -> Icons.Default.Timeline
                                                "PersianCopy" -> Icons.Default.EditNote
                                                "Knowledge" -> Icons.Default.MenuBook
                                                "Voice" -> Icons.Default.Mic
                                                else -> Icons.Default.PictureAsPdf
                                            },
                                            contentDescription = null,
                                            tint = if (actionKey == "ExecutiveSummary") TurquoisePrimary else CopperSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(labelText, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    }

                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Primary Floating Action Button
            FloatingActionButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    isExpanded = !isExpanded
                },
                containerColor = TurquoisePrimary,
                contentColor = MidnightBlack,
                shape = CircleShape,
                modifier = Modifier
                    .size(56.dp)
                    .border(2.dp, Brush.linearGradient(listOf(TurquoisePrimary, CopperSecondary)), CircleShape)
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.Close else Icons.Default.AutoAwesome,
                    contentDescription = "Gemini Quick Actions",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
