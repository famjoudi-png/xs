package com.example.remixstudio.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.ProjectMilestone
import com.example.remixstudio.ui.theme.*

@Composable
fun InteractiveMilestoneTimeline(
    isPersian: Boolean,
    milestones: List<ProjectMilestone>,
    onToggleMilestone: (milestoneId: String) -> Unit,
    onReorderMilestone: (milestoneId: String, moveUp: Boolean) -> Unit,
    onAddMilestone: (titleEn: String, titleFa: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var newMilestoneText by remember { mutableStateOf("") }
    var showAddInput by remember { mutableStateOf(false) }

    val completedCount = milestones.count { it.isCompleted }
    val progressPercent = if (milestones.isNotEmpty()) {
        ((completedCount.toFloat() / milestones.size) * 100).toInt()
    } else 0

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
                .padding(20.dp)
        ) {
            // Header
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
                                imageVector = Icons.Default.Timeline,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isPersian) "زمان‌بندی و مایلستون‌های اجرایی" else "Milestone Timeline & Deliverables",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "مدیریت و جابجایی مایلستون‌های پروژه با قابلیت جابه‌جایی" else "Reorder & track milestone completion status",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary)
                ) {
                    Text(
                        text = "$completedCount / ${milestones.size} ($progressPercent%)",
                        color = TurquoisePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Milestones Interactive List
            if (milestones.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isPersian) "هیچ مایلستونی تعریف نشده است. مایلستون جدید اضافه کنید." else "No milestones defined. Add your first milestone below.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    milestones.forEachIndexed { index, milestone ->
                        MilestoneItemRow(
                            milestone = milestone,
                            index = index,
                            totalCount = milestones.size,
                            isPersian = isPersian,
                            onToggle = { onToggleMilestone(milestone.id) },
                            onMoveUp = { onReorderMilestone(milestone.id, true) },
                            onMoveDown = { onReorderMilestone(milestone.id, false) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Add Milestone Toggle / Input Box
            AnimatedVisibility(visible = showAddInput) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newMilestoneText,
                        onValueChange = { newMilestoneText = it },
                        placeholder = {
                            Text(
                                if (isPersian) "عنوان مایلستون جدید..." else "Enter new milestone title...",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (newMilestoneText.isNotBlank()) {
                                onAddMilestone(newMilestoneText, newMilestoneText)
                                newMilestoneText = ""
                                showAddInput = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isPersian) "افزودن" else "Add",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { showAddInput = !showAddInput },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (showAddInput) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = null,
                    tint = TurquoisePrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showAddInput) (if (isPersian) "بستن" else "Cancel") else (if (isPersian) "+ افزودن مایلستون جدید" else "+ Add New Milestone"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MilestoneItemRow(
    milestone: ProjectMilestone,
    index: Int,
    totalCount: Int,
    isPersian: Boolean,
    onToggle: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    Surface(
        color = SurfaceVariantDark,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (milestone.isCompleted) TurquoisePrimary.copy(alpha = 0.5f) else BorderDark
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reordering Controls (Drag / Up & Down Arrows)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = onMoveUp,
                    enabled = index > 0,
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Move Up",
                        tint = if (index > 0) TurquoisePrimary else TextMuted.copy(alpha = 0.3f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onMoveDown,
                    enabled = index < totalCount - 1,
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Move Down",
                        tint = if (index < totalCount - 1) TurquoisePrimary else TextMuted.copy(alpha = 0.3f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Checkbox for Completion Toggle
            Checkbox(
                checked = milestone.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = TurquoisePrimary,
                    checkmarkColor = MidnightBlack,
                    uncheckedColor = TextMuted
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Milestone Title
            Text(
                text = if (isPersian) milestone.titleFa.ifBlank { milestone.titleEn } else milestone.titleEn.ifBlank { milestone.titleFa },
                color = if (milestone.isCompleted) TextMuted else TextPrimary,
                fontSize = 13.sp,
                fontWeight = if (milestone.isCompleted) FontWeight.Normal else FontWeight.Bold,
                textDecoration = if (milestone.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                modifier = Modifier.weight(1f)
            )

            // Step Number Badge
            Surface(
                color = SurfaceDark,
                shape = CircleShape
            ) {
                Text(
                    text = "#${index + 1}",
                    color = CopperSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}
