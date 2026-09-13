package com.example.remixstudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectMilestone
import com.example.remixstudio.data.model.TaskReminder
import com.example.remixstudio.ui.theme.*

enum class DeadlineStatus(val labelEn: String, val labelFa: String, val colorHex: Long) {
    OVERDUE("Overdue", "عقب‌افتاده / بحرانی", 0xFFFF5252),
    DUE_TODAY("Due Today", "امروز سررسید می‌شود", 0xFFFFB74D),
    UPCOMING("Upcoming (2 Days)", "سررسید نزدیک (۲ روز آینده)", 0xFF00E5FF),
    ON_TRACK("On Track", "در زمان‌بندی استاندارد", 0xFF66BB6A)
}

/**
 * Task Reminders & Deadline Notification Drawer Dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskRemindersSheet(
    projects: List<CreativeProject>,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onAddQuickReminder: (projectId: String, taskTitle: String, note: String, triggerMins: Long) -> Unit
) {
    var newTaskTitle by remember { mutableStateOf("") }
    var newReminderNote by remember { mutableStateOf("") }
    var selectedTriggerMins by remember { mutableStateOf(15L) }
    var selectedProjectForReminder by remember { mutableStateOf(projects.firstOrNull()?.id ?: "") }

    // Collect all project milestones and reminders
    val allMilestones = remember(projects) {
        projects.flatMap { proj ->
            proj.milestones.map { ms -> proj to ms }
        }
    }

    val allReminders = remember(projects) {
        projects.flatMap { proj -> proj.reminders }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            color = SurfaceDark,
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(CopperContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "سیستم یادآوری ددلاین و هشدارهای پروژه" else "Deadline Notifications & Task Reminders",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "پایش ددلاین‌های بحرانی و هشدار وضعیت مایلستون‌ها" else "Milestone due dates & scheduled alerts",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                HorizontalDivider(color = BorderDark)

                // ADD QUICK REMINDER FORM
                Text(
                    text = if (isPersian) "⏰ تنظیم یادآوری سریع برای مایلستون/تکلیف:" else "⏰ Schedule Quick Deadline Alert:",
                    color = TurquoisePrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    label = { Text(if (isPersian) "عنوان تکلیف / مایلستون" else "Task / Milestone Title", color = TextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TurquoisePrimary,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        15L to (if (isPersian) "۱۵ دقیقه" else "15 Mins"),
                        60L to (if (isPersian) "۱ ساعت" else "1 Hour"),
                        1440L to (if (isPersian) "۱ روز" else "1 Day")
                    ).forEach { (mins, label) ->
                        val isSelected = selectedTriggerMins == mins
                        Surface(
                            onClick = { selectedTriggerMins = mins },
                            color = if (isSelected) TurquoisePrimary.copy(alpha = 0.25f) else MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) TurquoisePrimary else BorderDark),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) TurquoisePrimary else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 8.dp)
                                    .wrapContentWidth(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            onAddQuickReminder(selectedProjectForReminder, newTaskTitle, newReminderNote, selectedTriggerMins)
                            newTaskTitle = ""
                            newReminderNote = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = newTaskTitle.isNotBlank()
                ) {
                    Icon(Icons.Default.AlarmAdd, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPersian) "ثبت یادآوری جدید" else "Schedule Reminder", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }

                HorizontalDivider(color = BorderDark)

                // MILESTONES DEADLINE STATUS LIST
                Text(
                    text = if (isPersian) "🎯 وضعیت ددلاین مایلستون‌های فعال:" else "🎯 Active Milestone Due Dates:",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allMilestones) { (proj, ms) ->
                        MilestoneDeadlineCard(
                            projectTitle = proj.title,
                            milestone = ms,
                            isPersian = isPersian
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestoneDeadlineCard(
    projectTitle: String,
    milestone: ProjectMilestone,
    isPersian: Boolean
) {
    val status = when {
        milestone.isCompleted -> DeadlineStatus.ON_TRACK
        milestone.dueDateString.contains("08-10") || milestone.dueDateString.contains("08-09") -> DeadlineStatus.OVERDUE
        milestone.dueDateString.contains("08-11") || milestone.dueDateString.contains("08-12") -> DeadlineStatus.DUE_TODAY
        else -> DeadlineStatus.UPCOMING
    }

    val statusColor = Color(status.colorHex)

    Surface(
        color = MidnightBlack,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPersian) milestone.titleFa.ifBlank { milestone.titleEn } else milestone.titleEn,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${if (isPersian) "پروژه:" else "Project:"} $projectTitle | ${if (isPersian) "مهلت:" else "Due:"} ${milestone.dueDateString}",
                    color = TextSecondary,
                    fontSize = 10.sp
                )
            }

            Surface(
                color = statusColor.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, statusColor)
            ) {
                Text(
                    text = if (isPersian) status.labelFa else status.labelEn,
                    color = statusColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}
