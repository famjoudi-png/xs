package com.example.remixstudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.ActivityItem
import com.example.remixstudio.data.model.ActivityType
import com.example.remixstudio.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProjectActivityFeed(
    isPersian: Boolean,
    activities: List<ActivityItem>,
    onAddActivity: ((ActivityItem) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf<ActivityType?>(null) }
    var newCommentText by remember { mutableStateOf("") }
    var fileNameText by remember { mutableStateOf("") }
    var showFileAttachInput by remember { mutableStateOf(false) }

    val filteredActivities = remember(activities, selectedFilter) {
        if (selectedFilter == null) activities
        else activities.filter { it.type == selectedFilter }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isPersian) "فید فعالیت‌های زنده پروژه (Real-Time Activity Feed)" else "Real-Time Project Activity Feed",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "پیگیری تغییرات، فایل‌های افزوده‌شده و نظرات تیم" else "Track live updates, file additions & team comments",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = CopperSecondary.copy(alpha = 0.15f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "${filteredActivities.size}",
                        color = CopperSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }
            }

            // Quick Filter Chips
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text(if (isPersian) "همه فعالیت‌ها" else "All Activities", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TurquoisePrimary, selectedLabelColor = MidnightBlack, containerColor = MidnightBlack, labelColor = TextPrimary)
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == ActivityType.FILE_ADDED,
                        onClick = { selectedFilter = if (selectedFilter == ActivityType.FILE_ADDED) null else ActivityType.FILE_ADDED },
                        label = { Text(if (isPersian) "فایل‌های جدید" else "File Additions", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TurquoisePrimary, selectedLabelColor = MidnightBlack, containerColor = MidnightBlack, labelColor = TextPrimary)
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == ActivityType.COMMENT_ADDED,
                        onClick = { selectedFilter = if (selectedFilter == ActivityType.COMMENT_ADDED) null else ActivityType.COMMENT_ADDED },
                        label = { Text(if (isPersian) "نظرات تیم" else "Team Comments", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TurquoisePrimary, selectedLabelColor = MidnightBlack, containerColor = MidnightBlack, labelColor = TextPrimary)
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == ActivityType.STATUS_CHANGE,
                        onClick = { selectedFilter = if (selectedFilter == ActivityType.STATUS_CHANGE) null else ActivityType.STATUS_CHANGE },
                        label = { Text(if (isPersian) "تغییرات وضعیت" else "Status Updates", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TurquoisePrimary, selectedLabelColor = MidnightBlack, containerColor = MidnightBlack, labelColor = TextPrimary)
                    )
                }
            }

            // Real-Time Action Row (Add Comment / File Attachment)
            if (onAddActivity != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightBlack, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (showFileAttachInput) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = fileNameText,
                                onValueChange = { fileNameText = it },
                                placeholder = { Text(if (isPersian) "نام فایل جدید (مثلا Storyboard_4K.pdf)..." else "File name (e.g. Storyboard_4K.pdf)...", fontSize = 11.sp, color = TextMuted) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = {
                                    if (fileNameText.isNotBlank()) {
                                        onAddActivity(
                                            ActivityItem(
                                                actorName = "Creative Director",
                                                type = ActivityType.FILE_ADDED,
                                                descriptionEn = "Uploaded file asset: $fileNameText",
                                                descriptionFa = "فایل جدید اضافه شد: $fileNameText"
                                            )
                                        )
                                        fileNameText = ""
                                        showFileAttachInput = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary)
                            ) {
                                Text(if (isPersian) "ثبت فایل" else "Log File", color = MidnightBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newCommentText,
                                onValueChange = { newCommentText = it },
                                placeholder = { Text(if (isPersian) "افزودن نظر یا یادداشت زنده..." else "Add live team comment or note...", fontSize = 11.sp, color = TextMuted) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = { showFileAttachInput = true },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Default.AttachFile, contentDescription = "Attach File", tint = TurquoisePrimary)
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            IconButton(
                                onClick = {
                                    if (newCommentText.isNotBlank()) {
                                        onAddActivity(
                                            ActivityItem(
                                                actorName = "Creative Director",
                                                type = ActivityType.COMMENT_ADDED,
                                                descriptionEn = newCommentText,
                                                descriptionFa = newCommentText
                                            )
                                        )
                                        newCommentText = ""
                                    }
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send Comment", tint = TurquoisePrimary)
                            }
                        }
                    }
                }
            }

            if (filteredActivities.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isPersian) "هیچ فعالیتی ثبت نشده است." else "No activity found.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    filteredActivities.forEachIndexed { index, activity ->
                        ActivityRowItem(
                            activity = activity,
                            isPersian = isPersian,
                            isLast = index == filteredActivities.size - 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityRowItem(
    activity: ActivityItem,
    isPersian: Boolean,
    isLast: Boolean
) {
    val dateStr = remember(activity.timestamp) {
        val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
        sdf.format(Date(activity.timestamp))
    }

    val (icon, color) = when (activity.type) {
        ActivityType.CREATED -> Icons.Default.AddCircle to TurquoisePrimary
        ActivityType.STATUS_CHANGE -> Icons.Default.PublishedWithChanges to CopperSecondary
        ActivityType.COMMENT_ADDED -> Icons.Default.Chat to Color(0xFF00D166)
        ActivityType.MILESTONE_UPDATED -> Icons.Default.CheckCircle to TurquoisePrimary
        ActivityType.EDIT -> Icons.Default.Edit to TextSecondary
        ActivityType.FILE_ADDED -> Icons.Default.AttachFile to CopperSecondary
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Node dot + Vertical connector
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(14.dp)
                )
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(28.dp)
                        .background(BorderDark)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Content
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activity.actorName,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = dateStr,
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = if (isPersian) activity.descriptionFa.ifBlank { activity.descriptionEn } else activity.descriptionEn.ifBlank { activity.descriptionFa },
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}
