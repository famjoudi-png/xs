package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.StrategyPhase
import com.example.remixstudio.data.model.StrategyCheckitem
import com.example.remixstudio.ui.theme.*

/**
 * Visual Dashboard Composable that maps project milestones into 4 distinct phases:
 * 1. Discovery (Brief, Scope & Business Goals)
 * 2. Research (Market Persona Audit & Competitor Benchmarking)
 * 3. Ideation (Concept Design, Scriptwriting & AI Storyboard)
 * 4. Execution (Generative Asset Rendering, Post-Production & Final Publishing)
 *
 * Provides real-time progress tracking, phase-by-phase completion status,
 * interactive milestone toggles, and Firestore state sync.
 */
@Composable
fun ProjectPhaseMilestoneDashboard(
    project: CreativeProject,
    isPersian: Boolean,
    onToggleCheckitem: (checkitemId: String) -> Unit,
    onAddCheckitem: (phase: StrategyPhase, titleEn: String, titleFa: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPhaseFilter by remember { mutableStateOf<StrategyPhase?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var targetPhaseForAdd by remember { mutableStateOf(StrategyPhase.DISCOVERY) }
    var newCheckitemTitleEn by remember { mutableStateOf("") }
    var newCheckitemTitleFa by remember { mutableStateOf("") }

    val itemsByPhase = remember(project.strategyCheckitems) {
        StrategyPhase.values().associateWith { phase ->
            project.strategyCheckitems.filter { it.phase == phase }
        }
    }

    val overallTotal = project.strategyCheckitems.size
    val overallCompleted = project.strategyCheckitems.count { it.isCompleted }
    val overallPercent = if (overallTotal > 0) ((overallCompleted.toFloat() / overallTotal) * 100).toInt() else 0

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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. DASHBOARD HEADER & OVERALL PROGRESS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(40.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccountTree,
                                contentDescription = "4-Phase Workflow",
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isPersian) "نقشه راه فازهای ۴گانه پروژه" else "4-Phase Strategic Project Blueprint",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "کشف ➔ تحقیق ➔ ایده‌پردازی ➔ اجرا و تحویل" else "Discovery ➔ Research ➔ Ideation ➔ Execution",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary)
                ) {
                    Text(
                        text = "$overallPercent%",
                        color = TurquoisePrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // OVERALL PROGRESS BAR
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isPersian) "پیشرفت کل مایلستون‌ها" else "Total Milestone Completion",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "$overallCompleted / $overallTotal " + (if (isPersian) "مورد" else "items"),
                        color = TurquoisePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { overallPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = TurquoisePrimary,
                    trackColor = SurfaceVariantDark
                )
            }

            HorizontalDivider(color = BorderDark.copy(alpha = 0.6f))

            // 2. VISUAL PHASE FLOW STEPS (DISCOVERY -> RESEARCH -> IDEATION -> EXECUTION)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StrategyPhase.values().forEach { phase ->
                    val phaseItems = itemsByPhase[phase] ?: emptyList()
                    val completed = phaseItems.count { it.isCompleted }
                    val total = phaseItems.size
                    val percent = if (total > 0) ((completed.toFloat() / total) * 100).toInt() else 0
                    val isSelected = selectedPhaseFilter == phase

                    val phaseIcon = when (phase) {
                        StrategyPhase.DISCOVERY -> Icons.Default.Explore
                        StrategyPhase.RESEARCH -> Icons.Default.Analytics
                        StrategyPhase.IDEATION -> Icons.Default.Lightbulb
                        StrategyPhase.EXECUTION -> Icons.Default.RocketLaunch
                    }

                    val phaseColor = when (phase) {
                        StrategyPhase.DISCOVERY -> TurquoisePrimary
                        StrategyPhase.RESEARCH -> Color(0xFFAB47BC)
                        StrategyPhase.IDEATION -> CopperSecondary
                        StrategyPhase.EXECUTION -> Color(0xFF66BB6A)
                    }

                    Surface(
                        onClick = {
                            selectedPhaseFilter = if (selectedPhaseFilter == phase) null else phase
                        },
                        modifier = Modifier.weight(1f),
                        color = if (isSelected) phaseColor.copy(alpha = 0.18f) else SurfaceVariantDark,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) phaseColor else BorderDark
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(phaseColor.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = phaseIcon,
                                    contentDescription = phase.titleEn,
                                    tint = phaseColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Text(
                                text = if (isPersian) phase.titleFa else phase.titleEn,
                                color = TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = "$percent%",
                                color = if (percent == 100) Color(0xFF66BB6A) else phaseColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // 3. PHASE MILESTONE CHECKITEMS LIST
            val displayedPhases = if (selectedPhaseFilter != null) {
                listOf(selectedPhaseFilter!!)
            } else {
                StrategyPhase.values().toList()
            }

            displayedPhases.forEach { phase ->
                val checkitems = itemsByPhase[phase] ?: emptyList()
                val phaseColor = when (phase) {
                    StrategyPhase.DISCOVERY -> TurquoisePrimary
                    StrategyPhase.RESEARCH -> Color(0xFFAB47BC)
                    StrategyPhase.IDEATION -> CopperSecondary
                    StrategyPhase.EXECUTION -> Color(0xFF66BB6A)
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Phase Title Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(phaseColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "فاز ${phase.ordinal + 1}: ${phase.titleFa}" else "Phase ${phase.ordinal + 1}: ${phase.titleEn}",
                                color = phaseColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = {
                                targetPhaseForAdd = phase
                                showAddDialog = true
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCircleOutline,
                                contentDescription = "Add Milestone Item",
                                tint = phaseColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isPersian) phase.descriptionFa else phase.descriptionEn,
                        color = TextMuted,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(start = 18.dp)
                    )

                    // Items under this phase
                    checkitems.forEach { item ->
                        Surface(
                            onClick = { onToggleCheckitem(item.id) },
                            modifier = Modifier.fillMaxWidth(),
                            color = if (item.isCompleted) TurquoiseContainer.copy(alpha = 0.3f) else SurfaceVariantDark,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.dp,
                                color = if (item.isCompleted) TurquoisePrimary.copy(alpha = 0.5f) else BorderDark
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.isCompleted,
                                    onCheckedChange = { onToggleCheckitem(item.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = TurquoisePrimary,
                                        uncheckedColor = TextMuted,
                                        checkmarkColor = MidnightBlack
                                    ),
                                    modifier = Modifier.size(20.dp)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = if (isPersian) item.titleFa.ifBlank { item.titleEn } else item.titleEn,
                                    color = if (item.isCompleted) TextMuted else TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = if (item.isCompleted) FontWeight.Normal else FontWeight.Medium,
                                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                    modifier = Modifier.weight(1f)
                                )

                                if (item.isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Completed",
                                        tint = TurquoisePrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ADD NEW MILESTONE ITEM DIALOG
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = if (isPersian) "افزودن مایلستون به فاز ${targetPhaseForAdd.titleFa}" else "Add Milestone to Phase: ${targetPhaseForAdd.titleEn}",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newCheckitemTitleFa,
                        onValueChange = { newCheckitemTitleFa = it },
                        label = { Text(if (isPersian) "عنوان مایلستون (فارسی)" else "Milestone Title (Farsi)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    OutlinedTextField(
                        value = newCheckitemTitleEn,
                        onValueChange = { newCheckitemTitleEn = it },
                        label = { Text(if (isPersian) "عنوان مایلستون (انگلیسی)" else "Milestone Title (English)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCheckitemTitleFa.isNotBlank() || newCheckitemTitleEn.isNotBlank()) {
                            onAddCheckitem(targetPhaseForAdd, newCheckitemTitleEn, newCheckitemTitleFa)
                            newCheckitemTitleEn = ""
                            newCheckitemTitleFa = ""
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary, contentColor = MidnightBlack),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (isPersian) "افزودن" else "Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextSecondary)
                }
            }
        )
    }
}
