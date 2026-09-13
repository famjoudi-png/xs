package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectVersion
import com.example.remixstudio.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Visual Version Control History & Timeline Scrubber for text-based project assets.
 * Compares iterations, displays visual diffs, and restores older states.
 */
@Composable
fun TextAssetVersionControl(
    project: CreativeProject?,
    isPersian: Boolean = true,
    onRestoreVersion: (ProjectVersion) -> Unit,
    onCreateSnapshot: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var selectedVersionIndex by remember(project?.versions) { mutableStateOf(0) }
    var newSnapshotTitle by remember { mutableStateOf("") }
    var showCreateSnapshotDialog by remember { mutableStateOf(false) }

    val versions = remember(project?.versions, project?.content) {
        val list = (project?.versions ?: emptyList()).toMutableList()
        if (list.isEmpty() && !project?.content.isNullOrBlank()) {
            list.add(
                ProjectVersion(
                    title = "Initial Draft",
                    content = project?.content ?: "",
                    description = "Original project creation state",
                    authorName = "Creative Director"
                )
            )
        }
        list
    }

    val activeVersion = versions.getOrNull(selectedVersionIndex) ?: versions.lastOrNull()
    val currentContent = project?.content ?: ""

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MidnightBlack)
            .padding(16.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPersian) "تاریخچه و نسخه کنترل متنی پروژه" else "Text Asset Version Control Engine",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = { showCreateSnapshotDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isPersian) "ثبت نسخه اسنپ‌شات" else "New Snapshot",
                    color = MidnightBlack,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (versions.isEmpty()) {
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isPersian) "هنوز نسخه‌ای ثبت نشده است. هنگام ویرایش سند یا زدن دکمه اسنپ‌شات، نسخه‌ها شبیه‌سازی می‌شوند."
                           else "No versions saved yet. Versions are created when making edits or taking snapshots.",
                    color = TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            // Version Scrubber Slider Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPersian) "اسکرابر نسخه‌ها (تعداد کل: ${versions.size})" else "Version Scrubber (Total: ${versions.size})",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                if (activeVersion != null) {
                    val formattedDate = SimpleDateFormat("HH:mm:ss - MM/dd", Locale.getDefault()).format(Date(activeVersion.timestamp))
                    Text(
                        text = "${activeVersion.title} ($formattedDate)",
                        color = CopperSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Timeline Scrubber Slider
            Slider(
                value = selectedVersionIndex.toFloat(),
                onValueChange = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    selectedVersionIndex = it.toInt().coerceIn(0, (versions.size - 1).coerceAtLeast(0))
                },
                valueRange = 0f..(versions.size - 1).coerceAtLeast(1).toFloat(),
                steps = (versions.size - 2).coerceAtLeast(0),
                colors = SliderDefaults.colors(
                    thumbColor = TurquoisePrimary,
                    activeTrackColor = TurquoisePrimary,
                    inactiveTrackColor = BorderDark
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Active Version Card & Restore Option
            if (activeVersion != null) {
                Surface(
                    color = SurfaceDark,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, TurquoisePrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = TurquoisePrimary.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "v${selectedVersionIndex + 1}",
                                        color = TurquoisePrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = activeVersion.title,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onRestoreVersion(activeVersion)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "بازیابی این نسخه" else "Restore Version",
                                    color = MidnightBlack,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (activeVersion.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = activeVersion.description,
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Visual Text Diff Highlight Box
                        Text(
                            text = if (isPersian) "مقایسه تغییرات (Diff Display):" else "Visual Text Diff Comparison:",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Surface(
                            color = MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderDark),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.padding(12.dp)) {
                                val diffAnnotatedString = buildAnnotatedString {
                                    val versionText = activeVersion.content
                                    val linesOld = versionText.lines()
                                    val linesNew = currentContent.lines()

                                    linesOld.forEachIndexed { idx, line ->
                                        if (linesNew.contains(line)) {
                                            append(line + "\n")
                                        } else {
                                            // Deleted line in current version
                                            withStyle(
                                                style = SpanStyle(
                                                    color = Color(0xFFFF5252),
                                                    textDecoration = TextDecoration.LineThrough
                                                )
                                            ) {
                                                append("- $line\n")
                                            }
                                        }
                                    }

                                    linesNew.forEach { line ->
                                        if (!linesOld.contains(line) && line.isNotBlank()) {
                                            // Added line in current version
                                            withStyle(
                                                style = SpanStyle(
                                                    color = Color(0xFF00E676),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            ) {
                                                append("+ $line\n")
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = diffAnnotatedString,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog to Create a New Manual Snapshot
    if (showCreateSnapshotDialog) {
        AlertDialog(
            onDismissRequest = { showCreateSnapshotDialog = false },
            containerColor = MidnightBlack,
            title = {
                Text(
                    text = if (isPersian) "ثبت اسنپ‌شات جدید" else "Create New Version Snapshot",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (isPersian) "عنوان یا برچسبی برای نسخه کنونی سند وارد کنید:" else "Enter a label for the current version state:",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newSnapshotTitle,
                        onValueChange = { newSnapshotTitle = it },
                        placeholder = { Text(if (isPersian) "مثال: پیش‌نویس دوم سناریو" else "e.g., Draft 2 Final Copy", color = TextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newSnapshotTitle.isNotBlank()) {
                            onCreateSnapshot(newSnapshotTitle)
                            newSnapshotTitle = ""
                            showCreateSnapshotDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (isPersian) "ذخیره اسنپ‌شات" else "Save Snapshot", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateSnapshotDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            }
        )
    }
}
