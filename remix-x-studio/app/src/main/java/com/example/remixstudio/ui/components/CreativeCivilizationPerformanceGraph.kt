package com.example.remixstudio.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.sin

data class MetricDataPoint(
    val timeLabel: String,
    val valueContent: Float,
    val valuePipeline: Float,
    val valueQuality: Float
)

@Composable
fun CreativeCivilizationPerformanceGraph(
    isPersian: Boolean = true,
    modifier: Modifier = Modifier
) {
    // Selected metric tab
    var selectedMetricIndex by remember { mutableIntStateOf(0) }
    val metricTabs = if (isPersian) listOf(
        "همه شاخص‌ها",
        "تولید محتوا",
        "خط هوش مصنوعی",
        "امتیاز کیفی QA"
    ) else listOf(
        "All Combined",
        "Content Engine",
        "AI Pipeline",
        "QA Score"
    )

    // Dynamic live dataset
    var tickCount by remember { mutableLongStateOf(0L) }
    var touchXOffset by remember { mutableStateOf<Float?>(null) }

    // Live update loop
    LaunchedEffect(Unit) {
        while (true) {
            delay(1200)
            tickCount++
        }
    }

    // Base mock historical metric data points
    val baseDataPoints = remember {
        listOf(
            MetricDataPoint("08:00", 45f, 62f, 88f),
            MetricDataPoint("10:00", 58f, 75f, 91f),
            MetricDataPoint("12:00", 82f, 89f, 94f),
            MetricDataPoint("14:00", 71f, 84f, 92f),
            MetricDataPoint("16:00", 95f, 96f, 98f),
            MetricDataPoint("18:00", 88f, 92f, 96f),
            MetricDataPoint("20:00", 102f, 98f, 99f)
        )
    }

    // Dynamic live perturbed points based on tickCount
    val currentPoints = remember(tickCount) {
        baseDataPoints.mapIndexed { index, point ->
            val offsetVal = (sin((tickCount + index * 2) * 0.5f) * 4f).toFloat()
            point.copy(
                valueContent = (point.valueContent + offsetVal).coerceIn(20f, 120f),
                valuePipeline = (point.valuePipeline + offsetVal * 0.8f).coerceIn(20f, 120f),
                valueQuality = (point.valueQuality + offsetVal * 0.3f).coerceIn(80f, 100f)
            )
        }
    }

    // Live pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "LivePulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderWidth = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // HEADER ROW: Title + Live Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(TurquoiseContainer)
                            .border(1.dp, TurquoisePrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoGraph,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "نمودار بهره‌وری تمدن خلاق" else "Creative Civilization Performance",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "مانیتورینگ زنده و لحظه‌ای سیستم عامل X Studio" else "Real-time Live System Operations Engine",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // LIVE BADGE
                Surface(
                    color = MidnightBlack,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(TurquoisePrimary.copy(alpha = pulseAlpha))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE",
                            color = TurquoisePrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // KPI SUMMARY CHIPS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMetricChip(
                    label = if (isPersian) "نرخ خروجی" else "Throughput",
                    value = "+284%",
                    color = TurquoisePrimary,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricChip(
                    label = if (isPersian) "تأخیر AI" else "Latency",
                    value = "12 ms",
                    color = CopperSecondary,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricChip(
                    label = if (isPersian) "کیفیت QA" else "QA Score",
                    value = "99.4/100",
                    color = TurquoisePrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // METRIC FILTER TABS
            ScrollableTabRow(
                selectedTabIndex = selectedMetricIndex,
                containerColor = MidnightBlack.copy(alpha = 0.6f),
                contentColor = TurquoisePrimary,
                edgePadding = 0.dp,
                divider = { HorizontalDivider(color = BorderDark.copy(alpha = 0.4f)) }
            ) {
                metricTabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedMetricIndex == idx,
                        onClick = { selectedMetricIndex = idx },
                        text = {
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (selectedMetricIndex == idx) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedMetricIndex == idx) TurquoisePrimary else TextSecondary
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // RECHARTS-INSPIRED GRADIENT CANVAS CHART
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MidnightBlack.copy(alpha = 0.8f))
                    .border(1.dp, GlassBorderBrush, RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val paddingLeft = 32.dp.toPx()
                    val paddingBottom = 24.dp.toPx()
                    val graphW = w - paddingLeft
                    val graphH = h - paddingBottom

                    val maxVal = 130f

                    // Draw Horizontal Grid Lines
                    val gridLines = 4
                    for (i in 0..gridLines) {
                        val y = graphH * (1f - i.toFloat() / gridLines)
                        drawLine(
                            color = BorderDark.copy(alpha = 0.35f),
                            start = Offset(paddingLeft, y),
                            end = Offset(w, y),
                            strokeWidth = 1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    // Compute points coordinates
                    val count = currentPoints.size
                    val stepX = graphW / (count - 1)

                    fun getCoordinates(valGetter: (MetricDataPoint) -> Float): List<Offset> {
                        return currentPoints.mapIndexed { idx, pt ->
                            val x = paddingLeft + idx * stepX
                            val normalized = (valGetter(pt) / maxVal).coerceIn(0f, 1f)
                            val y = graphH * (1f - normalized)
                            Offset(x, y)
                        }
                    }

                    // Series to draw: Pair of (SeriesColor, List<Offset>)
                    val drawSeries: List<Pair<Color, List<Offset>>> = when (selectedMetricIndex) {
                        1 -> listOf(Pair(TurquoisePrimary, getCoordinates { it.valueContent }))
                        2 -> listOf(Pair(CopperSecondary, getCoordinates { it.valuePipeline }))
                        3 -> listOf(Pair(Color(0xFF00FFB2), getCoordinates { it.valueQuality }))
                        else -> listOf(
                            Pair(TurquoisePrimary, getCoordinates { it.valueContent }),
                            Pair(CopperSecondary, getCoordinates { it.valuePipeline }),
                            Pair(Color(0xFF00FFB2), getCoordinates { it.valueQuality })
                        )
                    }

                    // Render Series Area + Line
                    for ((color, coords) in drawSeries) {
                        if (coords.size >= 2) {
                            val path = Path().apply {
                                moveTo(coords[0].x, coords[0].y)
                                for (i in 1 until coords.size) {
                                    val p0 = coords[i - 1]
                                    val p1 = coords[i]
                                    val control1 = Offset(p0.x + stepX * 0.5f, p0.y)
                                    val control2 = Offset(p1.x - stepX * 0.5f, p1.y)
                                    cubicTo(control1.x, control1.y, control2.x, control2.y, p1.x, p1.y)
                                }
                            }

                            // Gradient Fill Path
                            val fillPath = Path().apply {
                                addPath(path)
                                lineTo(coords.last().x, graphH)
                                lineTo(coords.first().x, graphH)
                                close()
                            }

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        color.copy(alpha = 0.35f),
                                        color.copy(alpha = 0.0f)
                                    ),
                                    startY = 0f,
                                    endY = graphH
                                )
                            )

                            // Glowing Smooth Stroke Line
                            drawPath(
                                path = path,
                                color = color,
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Nodes
                            for (pt in coords) {
                                drawCircle(color = color, radius = 3.dp.toPx(), center = pt)
                                drawCircle(color = MidnightBlack, radius = 1.5.dp.toPx(), center = pt)
                            }
                        }
                    }

                    // Draw Touch Inspection Bar if user taps/drags
                    touchXOffset?.let { touchX ->
                        if (touchX >= paddingLeft) {
                            drawLine(
                                color = TextPrimary.copy(alpha = 0.7f),
                                start = Offset(touchX, 0f),
                                end = Offset(touchX, graphH),
                                strokeWidth = 1.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                            )
                        }
                    }
                }

                // TIME LABELS AT BOTTOM
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(start = 32.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    currentPoints.forEach { pt ->
                        Text(
                            text = pt.timeLabel,
                            color = TextSecondary,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiMetricChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MidnightBlack.copy(alpha = 0.7f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 10.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
