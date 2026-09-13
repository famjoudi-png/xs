package com.example.remixstudio.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.scale

private fun formatTimestamp(timeMs: Long, isPersian: Boolean): String {
    if (timeMs <= 0) return "-"
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
    return sdf.format(java.util.Date(timeMs))
}

private fun formatRelativeTime(timeMs: Long, isPersian: Boolean): String {
    if (timeMs <= 0) return "-"
    val diff = System.currentTimeMillis() - timeMs
    if (diff < 0) return formatTimestamp(timeMs, isPersian)
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        days > 0 -> if (isPersian) "$days روز پیش" else "${days}d ago"
        hours > 0 -> if (isPersian) "$hours ساعت پیش" else "${hours}h ago"
        minutes > 0 -> if (isPersian) "$minutes دقیقه پیش" else "${minutes}m ago"
        else -> if (isPersian) "همین الان" else "just now"
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProjectCard(
    project: CreativeProject,
    isPersian: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
    isBulkSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onToggleStar: (() -> Unit)? = null,
    onArchive: (() -> Unit)? = null,
    onSelectTag: ((String) -> Unit)? = null,
    onUpdateStatus: ((ProjectStatus) -> Unit)? = null,
    onAddCollaborator: (() -> Unit)? = null,
    onAddQuickNote: (() -> Unit)? = null,
    onGenerateIcon: (() -> Unit)? = null
) {
    var isExpanded by remember { mutableStateOf(false) }
    var showStatusDropdown by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ProjectCardScale"
    )

    val (hubColor, hubIcon) = when (project.hub) {
        StudioHub.X_ARCHITECTURY -> TurquoisePrimary to Icons.Default.AccountTree
        StudioHub.X_CREATIVE -> TurquoisePrimary to Icons.Default.Palette
        StudioHub.X_MEDIA -> TurquoisePrimary to Icons.Default.Podcasts
        StudioHub.X_PRODUCTION -> CopperSecondary to Icons.Default.Movie
        StudioHub.X_DIGITAL -> TurquoisePrimary to Icons.Default.Devices
        StudioHub.X_EXPERIENCE -> CopperSecondary to Icons.Default.TouchApp
        StudioHub.X_ADVERTISING -> TurquoisePrimary to Icons.Default.Campaign
        StudioHub.X_AI_LAB -> CopperSecondary to Icons.Default.AutoAwesome
    }

    val milestoneCount = project.milestones.size
    val completedMilestoneCount = project.milestones.count { it.isCompleted }
    val progressPercent = if (milestoneCount > 0) {
        ((completedMilestoneCount.toFloat() / milestoneCount.toFloat()) * 100).toInt()
    } else {
        project.completionProgress
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = SurfaceDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFEF5350))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "حذف پروژه" else "Delete Project",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            },
            text = {
                Text(
                    text = if (isPersian) "آیا از حذف پروژه «${project.title}» مطمئن هستید؟" else "Are you sure you want to delete '${project.title}'?",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                ) {
                    Text(if (isPersian) "حذف" else "Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .scale(animatedScale)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (isBulkSelectionMode && onToggleSelect != null) {
                        onToggleSelect()
                    } else {
                        onClick()
                    }
                },
                onLongClick = {
                    if (onLongClick != null) {
                        onLongClick()
                    } else if (onToggleSelect != null) {
                        onToggleSelect()
                    }
                }
            )
            .border(
                width = if (isSelected || isPressed) 2.dp else 1.dp,
                color = if (isSelected || isPressed) TurquoisePrimary else BorderDark,
                shape = RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) SurfaceVariantDark else SurfaceDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .animateContentSize()
        ) {
            // Header Row: Hub & Category + Status + Expand Icon Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isBulkSelectionMode && onToggleSelect != null) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onToggleSelect() },
                            colors = CheckboxDefaults.colors(
                                checkedColor = TurquoisePrimary,
                                uncheckedColor = TextMuted,
                                checkmarkColor = MidnightBlack
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    // Studio Hub Chip
                    Surface(
                        color = hubColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, hubColor.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = hubIcon,
                                contentDescription = null,
                                tint = hubColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) project.hub.titleFa else project.hub.titleEn,
                                color = hubColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (project.category.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = CopperContainer,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, CopperSecondary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Category,
                                    contentDescription = null,
                                    tint = CopperSecondary,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = project.category,
                                    color = CopperSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val (statusBg, statusFg, statusBorder) = when (project.status) {
                        ProjectStatus.DRAFT -> Triple(Color(0x33FFB703), Color(0xFFFFB703), Color(0x80FFB703))
                        ProjectStatus.IN_PROGRESS -> Triple(TurquoiseContainer, TurquoisePrimary, TurquoisePrimary.copy(alpha = 0.5f))
                        ProjectStatus.COMPLETED -> Triple(Color(0x3300E676), Color(0xFF00E676), Color(0x8000E676))
                        ProjectStatus.REMIXED -> Triple(CopperContainer, CopperSecondary, CopperSecondary.copy(alpha = 0.5f))
                        ProjectStatus.PUBLISHED -> Triple(Color(0x3300E5FF), Color(0xFF00E5FF), Color(0x8000E5FF))
                        ProjectStatus.ARCHIVED -> Triple(Color(0x334CAF50), Color(0xFF4CAF50), Color(0x804CAF50))
                    }
                    val statusText = if (isPersian) project.status.labelFa else project.status.labelEn

                    Box {
                        Surface(
                            color = statusBg,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, statusBorder),
                            modifier = Modifier.clickable(enabled = onUpdateStatus != null) {
                                showStatusDropdown = true
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(statusFg)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = statusText,
                                    color = statusFg,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (onUpdateStatus != null) {
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Change Status",
                                        tint = statusFg,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }

                        if (onUpdateStatus != null) {
                            DropdownMenu(
                                expanded = showStatusDropdown,
                                onDismissRequest = { showStatusDropdown = false },
                                modifier = Modifier.background(SurfaceDark)
                            ) {
                                ProjectStatus.values().forEach { st ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (isPersian) st.labelFa else st.labelEn,
                                                color = if (project.status == st) TurquoisePrimary else TextPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = if (project.status == st) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            showStatusDropdown = false
                                            onUpdateStatus(st)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Expand / Collapse Chevron Button
                    IconButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse Details" else "Expand Details",
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Project Title
            Text(
                text = project.title,
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Description Container (Truncated or Full depending on isExpanded)
            Text(
                text = project.description,
                color = TextSecondary,
                fontSize = 13.sp,
                maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Progress and Health Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPersian) "سلامت ${project.healthScore}%" else "Health ${project.healthScore}%",
                        color = TurquoisePrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = if (milestoneCount > 0) {
                        if (isPersian) "مایلستون $completedMilestoneCount از $milestoneCount ($progressPercent%)" else "Milestones $completedMilestoneCount/$milestoneCount ($progressPercent%)"
                    } else {
                        if (isPersian) "پیشرفت $progressPercent%" else "Progress $progressPercent%"
                    },
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Dynamic Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(SurfaceVariantDark)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progressPercent / 100f)
                        .clip(RoundedCornerShape(2.dp))
                        .background(TurquoisePrimary)
                )
            }

            // Tags Row
            if (project.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(project.tags) { tag ->
                        Surface(
                            color = SurfaceVariantDark,
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, BorderDark),
                            modifier = Modifier.clickable { onSelectTag?.invoke(tag) }
                        ) {
                            Text(
                                text = "#$tag",
                                color = TurquoisePrimary,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // EXPANDABLE DETAILS VIEW SECTION
            if (isExpanded) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightBlack,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Detailed Created & Updated Timestamps Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = "Created Timestamp",
                                        tint = TurquoisePrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPersian) "زمان ایجاد:" else "Created Timestamp:",
                                        color = TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = formatTimestamp(project.createdAt, isPersian),
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Update,
                                        contentDescription = "Updated Timestamp",
                                        tint = CopperSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPersian) "آخرین ویرایش:" else "Last Updated:",
                                        color = TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = formatRelativeTime(project.updatedAt, isPersian),
                                    color = CopperSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }

                        Divider(color = BorderDark.copy(alpha = 0.6f))

                        // Category and Hub Details
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPersian) "دسته‌بندی: ${project.category.ifBlank { "عمومی" }}" else "Category: ${project.category.ifBlank { "General" }}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = if (isPersian) "مهلت: ${project.deadline}" else "Deadline: ${project.deadline}",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }

                        if (project.aiPromptUsed.isNotBlank()) {
                            Surface(
                                color = SurfaceDark,
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, TurquoisePrimary.copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = if (isPersian) "✨ پرامپت هوش مصنوعی مرتبط:" else "✨ AI Prompt Blueprint:",
                                        color = TurquoisePrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = project.aiPromptUsed,
                                        color = TextSecondary,
                                        fontSize = 10.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Divider(color = BorderDark.copy(alpha = 0.6f))

                        // QUICK-ACTION MENU BAR (Edit, Delete, Star, Archive, Collaborators)
                        Text(
                            text = if (isPersian) "منوی عملیات سریع (Quick Actions):" else "Quick Actions:",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 1. Edit Project Button
                            Button(
                                onClick = {
                                    if (onEdit != null) onEdit() else onClick()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Project", tint = MidnightBlack, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "ویرایش" else "Edit",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }

                            // 2. Delete Project Button
                            OutlinedButton(
                                onClick = { showDeleteConfirmDialog = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF5350)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF5350)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color(0xFFEF5350), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "حذف" else "Delete",
                                    color = Color(0xFFEF5350),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }

                            // 3. Star Toggle Button
                            IconButton(
                                onClick = { onToggleStar?.invoke() },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceDark)
                                    .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = if (project.isStarred) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (project.isStarred) Color(0xFFFF4B4B) else TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // 4. Archive Toggle Button
                            if (onArchive != null) {
                                IconButton(
                                    onClick = { onArchive() },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SurfaceDark)
                                        .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                ) {
                                    Icon(
                                        imageVector = if (project.status == ProjectStatus.ARCHIVED) Icons.Default.Unarchive else Icons.Default.Archive,
                                        contentDescription = "Archive",
                                        tint = if (project.status == ProjectStatus.ARCHIVED) Color(0xFF4CAF50) else TurquoisePrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Compact timestamp footer when not expanded
            if (!isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = BorderDark.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Created At
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Created At",
                            tint = TextMuted,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "ایجاد: ${formatTimestamp(project.createdAt, true)}" else "Created: ${formatTimestamp(project.createdAt, false)}",
                            color = TextMuted,
                            fontSize = 9.sp
                        )
                    }

                    // Quick expand hint
                    Text(
                        text = if (isPersian) "جزئیات بیشتر و عملیات ▾" else "Details & Actions ▾",
                        color = TurquoisePrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { isExpanded = true }
                    )
                }
            }
        }
    }
}

@Composable
fun ShimmerProjectCardPlaceholder() {
    val transition = rememberInfiniteTransition(label = "ShimmerTransition")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShimmerTranslate"
    )

    val shimmerColors = listOf(
        SurfaceDark,
        BorderDark,
        SurfaceDark
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 300f, translateAnim - 300f),
        end = Offset(translateAnim, translateAnim)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(brush)
                ) { }
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(brush)
                ) { }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(brush)
            ) { }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            ) { }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            ) { }
        }
    }
}

