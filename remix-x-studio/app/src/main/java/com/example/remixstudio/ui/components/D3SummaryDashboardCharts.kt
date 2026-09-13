package com.example.remixstudio.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.ui.theme.*

@Composable
fun D3SummaryDashboardCharts(
    projects: List<CreativeProject>,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isPersian) "داشبورد تحلیلی D3 (Summary Analytics)" else "D3 Analytics Summary Dashboard",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPersian) "نمودارهای پیشرفته زمان‌بندی، تخصیص منابع و نرخ سوزاندن بودجه" else "Interactive charts for timelines, resource allocation & budget burn rates",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // 0. PROJECT ACTIVITY BREAKDOWN (TASKS COMPLETED VS PENDING)
            ProjectActivityBreakdownChart(projects = projects, isPersian = isPersian)

            Divider(color = BorderDark)

            // 1. BUDGET BURN RATES CHART
            BudgetBurnRatesChart(projects = projects, isPersian = isPersian)

            Divider(color = BorderDark)

            // 2. RESOURCE ALLOCATION CHART
            ResourceAllocationChart(projects = projects, isPersian = isPersian)

            Divider(color = BorderDark)

            // 3. PROJECT TIMELINES GANTT CHART
            ProjectTimelinesGanttChart(projects = projects, isPersian = isPersian)
        }
    }
}

@Composable
private fun BudgetBurnRatesChart(
    projects: List<CreativeProject>,
    isPersian: Boolean
) {
    val totalBudget = projects.sumOf { it.erpFinancials.estimatedBudgetUsd }.coerceAtLeast(1000.0)
    val totalSpent = projects.sumOf { it.erpFinancials.actualSpentUsd }
    val burnRatePct = ((totalSpent / totalBudget) * 100).toInt().coerceIn(0, 100)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPersian) "نرخ سوزاندن بودجه (Budget Burn Rate)" else "Budget Burn Rate Velocity",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "$burnRatePct% Spent",
                color = if (burnRatePct > 80) Color(0xFFFF5252) else CopperSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "${if (isPersian) "بودجه مصرف‌شده: " else "Spent: "}$${totalSpent.toInt()}", color = TextSecondary, fontSize = 11.sp)
            Text(text = "${if (isPersian) "بودجه کل: " else "Total Budget: "}$${totalBudget.toInt()}", color = TextMuted, fontSize = 11.sp)
        }

        // Custom Canvas D3-style Line/Area Chart for Burn Velocity
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .background(MidnightBlack, RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            val width = size.width
            val height = size.height

            // Grid lines
            val lineCount = 4
            for (i in 0..lineCount) {
                val y = height * (i.toFloat() / lineCount)
                drawLine(
                    color = Color.Gray.copy(alpha = 0.15f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
            }

            // Burn curve
            val points = listOf(
                Offset(0f, height * 0.9f),
                Offset(width * 0.25f, height * 0.75f),
                Offset(width * 0.5f, height * 0.55f),
                Offset(width * 0.75f, height * 0.35f),
                Offset(width, height * (1f - (burnRatePct / 100f).coerceIn(0.1f, 0.9f)))
            )

            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val p = points[i]
                    val prev = points[i - 1]
                    val cx = (prev.x + p.x) / 2
                    cubicTo(cx, prev.y, cx, p.y, p.x, p.y)
                }
            }

            // Draw Area fill
            val fillPath = Path().apply {
                addPath(path)
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(CopperSecondary.copy(alpha = 0.4f), Color.Transparent)
                )
            )

            // Draw stroke line
            drawPath(
                path = path,
                color = CopperSecondary,
                style = Stroke(width = 4f)
            )

            // Draw data points
            points.forEach { pt ->
                drawCircle(color = CopperSecondary, radius = 5f, center = pt)
                drawCircle(color = MidnightBlack, radius = 2.5f, center = pt)
            }
        }
    }
}

@Composable
private fun ResourceAllocationChart(
    projects: List<CreativeProject>,
    isPersian: Boolean
) {
    val allAllocations = remember(projects) {
        projects.flatMap { it.teamWorkload }.ifEmpty {
            listOf(
                com.example.remixstudio.data.model.ErpResourceAllocation("Creative Director", "Director", 5, 85, 0xFF00E5FF),
                com.example.remixstudio.data.model.ErpResourceAllocation("Lead Producer", "Producer", 4, 70, 0xFFAB47BC),
                com.example.remixstudio.data.model.ErpResourceAllocation("Motion Designer", "Designer", 6, 92, 0xFFFFB74D)
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Group, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPersian) "تخصیص منابع و ظرفیت تیم (Resource Allocation)" else "Resource Allocation & Workload",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "${allAllocations.size} Members",
                color = TextMuted,
                fontSize = 11.sp
            )
        }

        allAllocations.take(4).forEach { res ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "${res.memberName} (${res.roleTitle})", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "${res.workloadPercentage}% Capacity (${res.assignedTasksCount} Tasks)", color = Color(res.avatarColorHex), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = MidnightBlack,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(res.workloadPercentage / 100f)
                            .background(Color(res.avatarColorHex), RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectTimelinesGanttChart(
    projects: List<CreativeProject>,
    isPersian: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPersian) "زمان‌بندی پروژه‌ها (Project Timelines)" else "Project Timelines & Milestones",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (isPersian) "نمای گانت" else "Gantt Track",
                color = TurquoisePrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (projects.isEmpty()) {
            Text(
                text = if (isPersian) "پروژه‌ای برای نمایش زمان‌بندی وجود ندارد." else "No projects available for timeline rendering.",
                color = TextMuted,
                fontSize = 11.sp
            )
        } else {
            projects.take(4).forEach { proj ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightBlack, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = proj.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${proj.completionProgress}%", color = TurquoisePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Gantt Bar
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        color = SurfaceDark,
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((proj.completionProgress / 100f).coerceIn(0.05f, 1f))
                                .background(
                                    Brush.horizontalGradient(listOf(TurquoisePrimary, CopperSecondary)),
                                    RoundedCornerShape(5.dp)
                                )
                        )
                    }

                    Text(
                        text = "${if (isPersian) "تاریخ تحویل: " else "Target Deadline: "}${proj.deadline}",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

/**
 * Custom D3 / Canvas Visualizer showing Project Activity Breakdown (Tasks Completed vs Pending)
 */
@Composable
fun ProjectActivityBreakdownChart(
    projects: List<CreativeProject>,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    // Calculate total completed vs pending tasks across all projects
    val allTasks = remember(projects) {
        projects.flatMap { it.tasks }.ifEmpty {
            projects.flatMap { proj ->
                proj.strategyCheckitems.map { checkitem ->
                    com.example.remixstudio.data.model.ProjectTask(
                        id = checkitem.id,
                        title = checkitem.titleEn,
                        status = if (checkitem.isCompleted) com.example.remixstudio.data.model.TaskStatus.DONE else com.example.remixstudio.data.model.TaskStatus.IN_PROGRESS,
                        priority = com.example.remixstudio.data.model.TaskPriority.MEDIUM
                    )
                }
            }.ifEmpty {
                listOf(
                    com.example.remixstudio.data.model.ProjectTask(id = "1", title = "Design System", status = com.example.remixstudio.data.model.TaskStatus.DONE, priority = com.example.remixstudio.data.model.TaskPriority.HIGH),
                    com.example.remixstudio.data.model.ProjectTask(id = "2", title = "Persian Localization", status = com.example.remixstudio.data.model.TaskStatus.DONE, priority = com.example.remixstudio.data.model.TaskPriority.HIGH),
                    com.example.remixstudio.data.model.ProjectTask(id = "3", title = "Motion Storytelling", status = com.example.remixstudio.data.model.TaskStatus.IN_PROGRESS, priority = com.example.remixstudio.data.model.TaskPriority.MEDIUM),
                    com.example.remixstudio.data.model.ProjectTask(id = "4", title = "Firestore Sync", status = com.example.remixstudio.data.model.TaskStatus.DONE, priority = com.example.remixstudio.data.model.TaskPriority.HIGH),
                    com.example.remixstudio.data.model.ProjectTask(id = "5", title = "Higgsfield Renders", status = com.example.remixstudio.data.model.TaskStatus.TODO, priority = com.example.remixstudio.data.model.TaskPriority.LOW)
                )
            }
        }
    }

    val completedTasks = allTasks.count { it.status == com.example.remixstudio.data.model.TaskStatus.DONE }
    val pendingTasks = (allTasks.size - completedTasks).coerceAtLeast(0)
    val totalCount = allTasks.size.coerceAtLeast(1)
    val completionPercentage = ((completedTasks.toFloat() / totalCount) * 100).toInt()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isPersian) "تفکیک فعالیت پروژه‌ها (D3 Activity Breakdown)" else "Project Activity Breakdown (D3 Visualizer)",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPersian) "تکالیف تکمیل‌شده در مقابل معلق (Completed vs Pending)" else "Tasks Completed vs. Pending Velocity",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            Surface(
                color = if (completionPercentage >= 70) Color(0x2200E676) else Color(0x22FFB74D),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (completionPercentage >= 70) Color(0xFF00E676).copy(alpha = 0.5f) else Color(0xFFFFB74D).copy(alpha = 0.5f))
            ) {
                Text(
                    text = "$completionPercentage% Done",
                    color = if (completionPercentage >= 70) Color(0xFF00E676) else Color(0xFFFFB74D),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Custom D3/Canvas Radial Donut & Arc Breakdown Visualizer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MidnightBlack, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // D3 Donut Chart Canvas
            Box(
                modifier = Modifier.size(90.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 14f
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
                    val arcSize = Size(diameter, diameter)

                    // Background Track
                    drawArc(
                        color = Color(0xFF1E293B),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )

                    // Pending Arc (Copper/Amber)
                    val pendingAngle = (pendingTasks.toFloat() / totalCount) * 360f
                    val completedAngle = (completedTasks.toFloat() / totalCount) * 360f

                    if (pendingTasks > 0) {
                        drawArc(
                            color = CopperSecondary,
                            startAngle = -90f,
                            sweepAngle = pendingAngle,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth)
                        )
                    }

                    // Completed Arc (Turquoise / Emerald Gradient)
                    if (completedTasks > 0) {
                        drawArc(
                            color = TurquoisePrimary,
                            startAngle = -90f + pendingAngle,
                            sweepAngle = completedAngle,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$totalCount",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = if (isPersian) "تکلیف" else "Tasks",
                        color = TextMuted,
                        fontSize = 9.sp
                    )
                }
            }

            // Legend and Metrics breakdown
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Completed Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(TurquoisePrimary, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "تکمیل شده (Completed)" else "Completed",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "$completedTasks (${((completedTasks.toFloat() / totalCount) * 100).toInt()}%)",
                        color = TurquoisePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Pending Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(CopperSecondary, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "در دست اقدام (Pending)" else "Pending",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "$pendingTasks (${((pendingTasks.toFloat() / totalCount) * 100).toInt()}%)",
                        color = CopperSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Mini Activity Velocity Sparkline bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    if (completedTasks > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight((completedTasks.toFloat() / totalCount).coerceAtLeast(0.01f))
                                .background(TurquoisePrimary)
                        )
                    }
                    if (pendingTasks > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight((pendingTasks.toFloat() / totalCount).coerceAtLeast(0.01f))
                                .background(CopperSecondary)
                        )
                    }
                }
            }
        }
    }
}

