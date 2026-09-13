package com.example.remixstudio.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.ui.theme.*

@Composable
fun ProjectCompletionStatusChart(
    projects: List<CreativeProject>,
    isPersian: Boolean,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val total = projects.size.coerceAtLeast(1)
    val publishedCount = projects.count { it.status == ProjectStatus.PUBLISHED }
    val inProgressCount = projects.count { it.status == ProjectStatus.IN_PROGRESS || it.status == ProjectStatus.REMIXED }
    val draftCount = projects.count { it.status == ProjectStatus.DRAFT }

    val publishedPct = (publishedCount.toFloat() / total * 100).toInt()
    val inProgressPct = (inProgressCount.toFloat() / total * 100).toInt()
    val draftPct = (draftCount.toFloat() / total * 100).toInt()

    val publishedSweep by animateFloatAsState(
        targetValue = 360f * (publishedCount.toFloat() / total),
        animationSpec = tween(1000),
        label = "pubSweep"
    )
    val inProgressSweep by animateFloatAsState(
        targetValue = 360f * (inProgressCount.toFloat() / total),
        animationSpec = tween(1000),
        label = "inProgSweep"
    )
    val draftSweep by animateFloatAsState(
        targetValue = 360f * (draftCount.toFloat() / total),
        animationSpec = tween(1000),
        label = "draftSweep"
    )

    Card(
        modifier = modifier.border(1.dp, TurquoiseContainer, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DonutLarge,
                        contentDescription = null,
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "درصد وضعیت تکمیل پروژه‌ها" else "Project Completion Breakdown",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isPersian) "$total پروژه فعال" else "$total Total Projects",
                        color = TurquoisePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Circular Ring Chart
                Box(
                    modifier = Modifier.size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(100.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                        // Track Background
                        drawArc(
                            color = BorderDark,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth)
                        )

                        var startAngle = -90f

                        // Published segment (Green)
                        if (publishedSweep > 0f) {
                            drawArc(
                                color = SuccessGreen,
                                startAngle = startAngle,
                                sweepAngle = publishedSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            startAngle += publishedSweep
                        }

                        // In-Progress segment (Turquoise)
                        if (inProgressSweep > 0f) {
                            drawArc(
                                color = TurquoisePrimary,
                                startAngle = startAngle,
                                sweepAngle = inProgressSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            startAngle += inProgressSweep
                        }

                        // Draft segment (Copper)
                        if (draftSweep > 0f) {
                            drawArc(
                                color = CopperSecondary,
                                startAngle = startAngle,
                                sweepAngle = draftSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${inProgressPct + publishedPct}%",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = if (isPersian) "پیشرفت" else "Active",
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Breakdown Stats Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusLegendItem(
                        label = if (isPersian) "منتشر شده" else "Published",
                        percentage = publishedPct,
                        count = publishedCount,
                        color = SuccessGreen
                    )
                    StatusLegendItem(
                        label = if (isPersian) "در حال اجرا" else "In Progress",
                        percentage = inProgressPct,
                        count = inProgressCount,
                        color = TurquoisePrimary
                    )
                    StatusLegendItem(
                        label = if (isPersian) "پیش‌نویس / معلق" else "Drafts / Suspended",
                        percentage = draftPct,
                        count = draftCount,
                        color = CopperSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusLegendItem(
    label: String,
    percentage: Int,
    count: Int,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(color, RoundedCornerShape(3.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "$count ($percentage%)", color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
