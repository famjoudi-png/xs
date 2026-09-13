package com.example.remixstudio.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*

@Composable
fun ProjectHealthDashboardChart(
    isPersian: Boolean,
    healthScore: Int = 94,
    completionProgress: Int = 78,
    modifier: Modifier = Modifier
) {
    var selectedTrendPoint by remember { mutableStateOf<Int?>(null) }
    val animatedProgress by animateFloatAsState(
        targetValue = completionProgress / 100f,
        animationSpec = tween(durationMillis = 1000),
        label = "ProgressAnim"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, TurquoiseContainer, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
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
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "داشبورد سلامت و روند پیشرفت پروژه" else "Project Health & Completion Dashboard",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "شاخص‌های عملکرد کلیدی (KPI) و پایبندی به زمان‌بندی" else "Key Performance Indicators & Timeline Adherence",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = Color(0xFF00D166).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00D166).copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (isPersian) "وضعیت بهینه ($healthScore%)" else "Optimal ($healthScore%)",
                        color = Color(0xFF00D166),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Key Metrics Cards Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Metric 1: Health Index
                Surface(
                    modifier = Modifier.weight(1f),
                    color = SurfaceVariantDark,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isPersian) "شاخص سلامت" else "Health Index",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$healthScore",
                                color = TurquoisePrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "/100",
                                color = TextMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 2.dp, start = 2.dp)
                            )
                        }
                    }
                }

                // Metric 2: Completion Progress
                Surface(
                    modifier = Modifier.weight(1f),
                    color = SurfaceVariantDark,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isPersian) "پایان فازها" else "Completion",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$completionProgress%",
                            color = CopperSecondary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Metric 3: Velocity Status
                Surface(
                    modifier = Modifier.weight(1f),
                    color = SurfaceVariantDark,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isPersian) "سرعت خروجی" else "Velocity",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isPersian) "عالی" else "High",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Task Completion Trend Curve Chart Title
            Text(
                text = if (isPersian) "روند تکمیل وظایف weekly (Task Velocity Trend)" else "Weekly Task Velocity Trend Chart",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Native Jetpack Compose Smooth Curve Canvas Chart
            val trendData = listOf(25, 40, 35, 60, 75, 82, 94)
            val weekLabels = if (isPersian) listOf("هفته ۱", "هفته ۲", "هفته ۳", "هفته ۴", "هفته ۵", "هفته ۶", "اکنون")
            else listOf("Wk 1", "Wk 2", "Wk 3", "Wk 4", "Wk 5", "Wk 6", "Now")

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MidnightBlack)
                    .padding(12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height - 24.dp.toPx()
                    val maxVal = 100f
                    val points = trendData.mapIndexed { index, valData ->
                        val x = (index.toFloat() / (trendData.size - 1)) * width
                        val y = height - ((valData / maxVal) * height) + 12.dp.toPx()
                        Offset(x, y)
                    }

                    // Draw horizontal grid lines
                    val gridSteps = 3
                    for (i in 0..gridSteps) {
                        val yGrid = (height / gridSteps) * i + 12.dp.toPx()
                        drawLine(
                            color = BorderDark.copy(alpha = 0.5f),
                            start = Offset(0f, yGrid),
                            end = Offset(width, yGrid),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    // Build Cubic Path
                    val path = Path()
                    val fillPath = Path()

                    if (points.isNotEmpty()) {
                        path.moveTo(points.first().x, points.first().y)
                        fillPath.moveTo(points.first().x, size.height)
                        fillPath.lineTo(points.first().x, points.first().y)

                        for (i in 0 until points.size - 1) {
                            val p1 = points[i]
                            val p2 = points[i + 1]
                            val controlPoint1 = Offset(p1.x + (p2.x - p1.x) / 2f, p1.y)
                            val controlPoint2 = Offset(p1.x + (p2.x - p1.x) / 2f, p2.y)
                            path.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p2.x, p2.y)
                            fillPath.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p2.x, p2.y)
                        }

                        fillPath.lineTo(points.last().x, size.height)
                        fillPath.close()

                        // Draw area gradient fill
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(TurquoisePrimary.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )

                        // Draw main line path
                        drawPath(
                            path = path,
                            color = TurquoisePrimary,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Draw data points
                        points.forEachIndexed { index, point ->
                            drawCircle(
                                color = TurquoisePrimary,
                                radius = 4.dp.toPx(),
                                center = point
                            )
                            drawCircle(
                                color = MidnightBlack,
                                radius = 2.dp.toPx(),
                                center = point
                            )
                        }
                    }
                }

                // Labels overlay row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weekLabels.forEach { label ->
                        Text(
                            text = label,
                            color = TextMuted,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Timeline Adherence Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPersian) "پیشرفت فازها و مایلستون‌ها" else "Milestones & Timeline Adherence",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$completionProgress%",
                    color = TurquoisePrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SurfaceVariantDark)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(TurquoisePrimary, CopperSecondary)
                            )
                        )
                )
            }
        }
    }
}
