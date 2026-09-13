package com.example.remixstudio.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.local.dao.CreativeProjectDao
import com.example.remixstudio.data.local.entity.CreativeProjectEntity
import com.example.remixstudio.data.model.ProjectStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyProjectFrequency(
    val dateLabel: String,
    val count: Int,
    val timestamp: Long
)

/**
 * ProjectStatsScreen Composable
 *
 * Visualizes the frequency of project creation over time pulled from the Room database,
 * rendering high-contrast Recharts-style native Compose Canvas charts and analytics metrics.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectStatsScreen(
    creativeProjectDao: CreativeProjectDao? = null,
    isPersian: Boolean = true,
    onBackClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    val projectsState by remember(creativeProjectDao) {
        creativeProjectDao?.getAllProjectsFlow() ?: kotlinx.coroutines.flow.flowOf(emptyList())
    }.collectAsState(initial = emptyList())

    val turquoise = Color(0xFF00E5FF)
    val midnightBlack = Color(0xFF0B0F19)
    val cardBg = Color(0xFF131B2E)
    val accentCopper = Color(0xFFFF9100)

    // Compute frequency of creation over the past 7 days
    val dailyFrequencies = remember(projectsState) {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
        val dayMap = mutableMapOf<String, Int>()
        val resultList = mutableListOf<DailyProjectFrequency>()

        // Initialize past 7 days
        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val label = dateFormat.format(cal.time)
            dayMap[label] = 0
            resultList.add(DailyProjectFrequency(label, 0, cal.timeInMillis))
        }

        // Count projects created on each day
        projectsState.forEach { proj ->
            val projDateLabel = dateFormat.format(Date(proj.createdAt))
            if (dayMap.containsKey(projDateLabel)) {
                dayMap[projDateLabel] = dayMap[projDateLabel]!! + 1
            }
        }

        resultList.map { item ->
            item.copy(count = dayMap[item.dateLabel] ?: 0)
        }
    }

    val totalProjects = projectsState.size
    val activeProjects = projectsState.count { it.status == ProjectStatus.IN_PROGRESS.name || it.status == "ACTIVE" }
    val completedProjects = projectsState.count { it.status == ProjectStatus.COMPLETED.name }

    Scaffold(
        containerColor = midnightBlack,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Project Analytics",
                            tint = turquoise,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isPersian) "آمار و تحلیل زمان‌بندی ایجاد پروژه" else "Project Creation Analytics",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBackClick()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D1322))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Overview Metric Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, turquoise.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isPersian) "کل پروژه‌ها" else "Total Projects",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$totalProjects",
                            color = turquoise,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, accentCopper.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isPersian) "در حال اجرا" else "Active",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$activeProjects",
                            color = accentCopper,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Color(0xFF00E676).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isPersian) "تکمیل شده" else "Completed",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$completedProjects",
                            color = Color(0xFF00E676),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Recharts-Style Frequency Bar Chart Container
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, turquoise.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = turquoise,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "فرکانس ساخت پروژه در طول زمان (Recharts Chart)" else "Project Creation Frequency Over Time",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            color = turquoise.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (isPersian) "۷ روز اخیر" else "Last 7 Days",
                                color = turquoise,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    val maxCount = (dailyFrequencies.maxOfOrNull { it.count } ?: 1).coerceAtLeast(3)

                    // Recharts Native Compose Canvas Chart
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height
                        val barSpacing = canvasWidth / (dailyFrequencies.size * 1.5f)
                        val barWidth = barSpacing * 0.7f

                        // Draw background grid lines
                        val gridLines = 4
                        for (i in 0..gridLines) {
                            val y = canvasHeight * (i.toFloat() / gridLines)
                            drawLine(
                                color = Color(0xFF1E293B),
                                start = Offset(0f, y),
                                end = Offset(canvasWidth, y),
                                strokeWidth = 1f
                            )
                        }

                        // Draw Bars & Line Path
                        val points = mutableListOf<Offset>()

                        dailyFrequencies.forEachIndexed { index, freq ->
                            val x = (index * (barWidth + barSpacing * 0.5f)) + barSpacing * 0.5f
                            val barHeightFraction = freq.count.toFloat() / maxCount.toFloat()
                            val barHeight = (canvasHeight * 0.8f) * barHeightFraction
                            val y = canvasHeight - barHeight

                            points.add(Offset(x + barWidth / 2f, y))

                            // Glowing Bar
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(turquoise, turquoise.copy(alpha = 0.3f))
                                ),
                                topLeft = Offset(x, y),
                                size = Size(barWidth, barHeight.coerceAtLeast(4f)),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }

                        // Draw Recharts Trend Line
                        if (points.size > 1) {
                            val path = Path().apply {
                                moveTo(points[0].x, points[0].y)
                                for (i in 1 until points.size) {
                                    val prev = points[i - 1]
                                    val current = points[i]
                                    cubicTo(
                                        (prev.x + current.x) / 2f, prev.y,
                                        (prev.x + current.x) / 2f, current.y,
                                        current.x, current.y
                                    )
                                }
                            }

                            drawPath(
                                path = path,
                                color = accentCopper,
                                style = Stroke(width = 4f)
                            )

                            points.forEach { pt ->
                                drawCircle(
                                    color = accentCopper,
                                    radius = 6f,
                                    center = pt
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 3f,
                                    center = pt
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Date Labels Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        dailyFrequencies.forEach { freq ->
                            Text(
                                text = freq.dateLabel,
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Recent Project Creation Log List
            Text(
                text = if (isPersian) "تاریخچه ساخت پروژه‌ها در Room DB" else "Recent Project Log in Room DB",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (projectsState.isEmpty()) {
                Text(
                    text = if (isPersian) "هیچ دیتایی ثبت نشده است." else "No records available.",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            } else {
                val dateFormatFull = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()) }
                projectsState.take(5).forEach { proj ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = turquoise,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = proj.title,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = dateFormatFull.format(Date(proj.createdAt)),
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
