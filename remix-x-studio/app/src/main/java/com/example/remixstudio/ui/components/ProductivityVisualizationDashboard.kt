package com.example.remixstudio.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.*
import com.example.remixstudio.ui.theme.*

/**
 * Productivity Visualization Dashboard Component (Recharts / D3 Equivalent in Jetpack Compose).
 * Displays:
 * 1. Project Completion Trends (Canvas Line/Area Chart with trend points)
 * 2. Time Spent Across Creative Phases (Discovery, Research, Ideation, Execution)
 * 3. Key Efficiency & Velocity Metrics
 */
@Composable
fun ProductivityVisualizationDashboard(
    project: CreativeProject,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    // Calculate time spent per phase in seconds
    val phaseTimeMap = remember(project.strategyCheckitems) {
        val map = mutableMapOf<StrategyPhase, Long>()
        StrategyPhase.values().forEach { phase ->
            val totalSeconds = project.strategyCheckitems
                .filter { it.phase == phase }
                .sumOf { it.timeSpentSeconds }
            map[phase] = totalSeconds
        }
        map
    }

    val totalLoggedSeconds = phaseTimeMap.values.sum()
    val totalCheckitems = project.strategyCheckitems.size
    val completedCheckitems = project.strategyCheckitems.count { it.isCompleted }
    val completionPercentage = if (totalCheckitems > 0) ((completedCheckitems.toFloat() / totalCheckitems) * 100).toInt() else 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP HEADER: PRODUCTIVITY METRICS CARDS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Total Time Tracked
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPersian) "زمان کل ثبت‌شده" else "Total Time Tracked", color = TextSecondary, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatTimeFormatted(totalLoggedSeconds),
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Card 2: Completion Rate
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPersian) "نرخ تکمیل استراتژی" else "Completion Rate", color = TextSecondary, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$completionPercentage%",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // CHART 1: PROJECT COMPLETION TRENDS (AREA / LINE GRAPH)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isPersian) "📈 روند پیشرفت پروژه (Completion Trend)" else "📈 Completion Trend Analytics",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "نمودار تحلیل سیر صعودی تکمیل گام‌های ۴ گانه استراتژی" else "Visual curve of strategy milestones completion over time",
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }

                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isPersian) "زنده / Live" else "Live",
                            color = TurquoisePrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Canvas Trend Line Chart
                val trendPoints = remember(project.strategyCheckitems) {
                    val points = mutableListOf<Float>()
                    var count = 0f
                    val total = project.strategyCheckitems.size.coerceAtLeast(1)
                    points.add(0f)
                    project.strategyCheckitems.forEach { item ->
                        if (item.isCompleted) count += 1f
                        points.add((count / total) * 100f)
                    }
                    if (points.size < 5) {
                        while (points.size < 5) points.add(points.last())
                    }
                    points
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .background(MidnightBlack, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val maxVal = 100f

                        // Draw Grid Lines
                        val gridLines = 4
                        for (i in 0..gridLines) {
                            val y = height - (height * (i.toFloat() / gridLines))
                            drawLine(
                                color = Color(0xFF1E2638),
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1f
                            )
                        }

                        // Calculate path points
                        val stepX = width / (trendPoints.size - 1)
                        val path = Path()
                        val fillPath = Path()

                        trendPoints.forEachIndexed { index, value ->
                            val x = index * stepX
                            val y = height - (height * (value / maxVal))

                            if (index == 0) {
                                path.moveTo(x, y)
                                fillPath.moveTo(x, height)
                                fillPath.lineTo(x, y)
                            } else {
                                val prevX = (index - 1) * stepX
                                val prevValue = trendPoints[index - 1]
                                val prevY = height - (height * (prevValue / maxVal))

                                val controlX1 = prevX + (stepX / 2)
                                val controlY1 = prevY
                                val controlX2 = prevX + (stepX / 2)
                                val controlY2 = y

                                path.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
                                fillPath.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
                            }

                            if (index == trendPoints.lastIndex) {
                                fillPath.lineTo(x, height)
                                fillPath.close()
                            }
                        }

                        // Fill area under curve
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    TurquoisePrimary.copy(alpha = 0.35f),
                                    TurquoisePrimary.copy(alpha = 0.02f)
                                )
                            )
                        )

                        // Draw stroke curve
                        drawPath(
                            path = path,
                            color = TurquoisePrimary,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Draw data point glowing dots
                        trendPoints.forEachIndexed { index, value ->
                            val x = index * stepX
                            val y = height - (height * (value / maxVal))
                            drawCircle(
                                color = MidnightBlack,
                                radius = 6.dp.toPx(),
                                center = Offset(x, y)
                            )
                            drawCircle(
                                color = TurquoisePrimary,
                                radius = 4.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }
                }
            }
        }

        // CHART 2: TIME SPENT ACROSS CREATIVE PHASES (DONUT & BAR CHART)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (isPersian) "⏱ تفکیک زمان صرف‌شده در فازهای خلاق" else "⏱ Time Allocation Across Creative Phases",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isPersian) "مقایسه زمان ثبت‌شده در فازهای کشف، تحقیق، ایده‌پردازی و اجرا" else "Time distribution across Discovery, Research, Ideation, & Execution",
                    color = TextSecondary,
                    fontSize = 10.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                val phaseColors = listOf(
                    Color(0xFF00E5FF), // Discovery - Turquoise
                    Color(0xFFFFB74D), // Research - Copper/Orange
                    Color(0xFFAB47BC), // Ideation - Purple
                    Color(0xFF66BB6A)  // Execution - Green
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Donut Chart Canvas
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 14.dp.toPx()
                            var startAngle = -90f

                            if (totalLoggedSeconds == 0L) {
                                drawArc(
                                    color = Color(0xFF1E2638),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth)
                                )
                            } else {
                                StrategyPhase.values().forEachIndexed { index, phase ->
                                    val seconds = phaseTimeMap[phase] ?: 0L
                                    val sweep = (seconds.toFloat() / totalLoggedSeconds) * 360f
                                    if (sweep > 0) {
                                        drawArc(
                                            color = phaseColors[index % phaseColors.size],
                                            startAngle = startAngle,
                                            sweepAngle = sweep,
                                            useCenter = false,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                        )
                                        startAngle += sweep
                                    }
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$completionPercentage%",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "پیشرفت" else "Progress",
                                color = TextMuted,
                                fontSize = 8.sp
                            )
                        }
                    }

                    // Phase Time Breakdown List & Bar Progress
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StrategyPhase.values().forEachIndexed { index, phase ->
                            val seconds = phaseTimeMap[phase] ?: 0L
                            val color = phaseColors[index % phaseColors.size]
                            val fraction = if (totalLoggedSeconds > 0) seconds.toFloat() / totalLoggedSeconds else 0f

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(color, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isPersian) phase.titleFa else phase.titleEn,
                                            color = TextPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Text(
                                        text = formatTimeFormatted(seconds),
                                        color = TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = color,
                                    trackColor = SurfaceVariantDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Utility function to format seconds into readable HH:MM:SS or MM:SS format.
 */
fun formatTimeFormatted(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}
