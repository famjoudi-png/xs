package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectMilestone
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.StudioViewModel

/**
 * Calendar-based view for projects synced with Firestore.
 * Displays a monthly calendar grid with project deadline badges,
 * upcoming creative milestones, and interactive task checklist.
 */
@Composable
fun ProjectCalendarView(
    projects: List<CreativeProject>,
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean = true,
    onOpenProject: (CreativeProject) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDay by remember { mutableIntStateOf(15) } // Default to 15th
    var currentMonthYear by remember { mutableStateOf("August 2026") }
    val daysInMonth = 31

    // Map projects to deadline day numbers (parse string or map mock dates)
    val projectsByDay = remember(projects) {
        val map = mutableMapOf<Int, MutableList<CreativeProject>>()
        projects.forEachIndexed { index, project ->
            // Extract day from deadline "2026-09-15" or generate deterministic day 1..28
            val day = try {
                val parts = project.deadline.split("-")
                if (parts.size >= 3) parts[2].toInt().coerceIn(1, 31) else (10 + (index * 4) % 20)
            } catch (e: Exception) {
                (10 + (index * 4) % 20)
            }
            map.getOrPut(day) { mutableListOf() }.add(project)
        }
        map
    }

    val projectsForSelectedDay = projectsByDay[selectedDay] ?: emptyList()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Calendar Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "تقویم موعدها و مایلستون‌های خلاق" else "Creative Milestones & Deadline Calendar",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "مرداد - شهریور ۱۴۰۵ • همگام‌سازی زنده Firestore" else "August - September 2026 • Live Firestore Synced",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isPersian) "${projects.size} پروژه فعال" else "${projects.size} Active",
                        color = TurquoisePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Month Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightBlack, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { currentMonthYear = "July 2026" }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Prev Month", tint = TextSecondary)
                }
                Text(
                    text = if (isPersian) "مرداد - شهریور ۱۴۰۵ ($currentMonthYear)" else currentMonthYear,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { currentMonthYear = "September 2026" }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Weekday Labels
            val weekdays = if (isPersian) listOf("ش", "ی", "د", "س", "چ", "پ", "ج") else listOf("Sa", "Su", "Mo", "Tu", "We", "Th", "Fr")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                weekdays.forEach { dayLabel ->
                    Text(
                        text = dayLabel,
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Days Grid (7 columns)
            Column {
                val totalGridCells = 35 // 5 rows x 7 days
                val daysList = (1..daysInMonth).toList()

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    userScrollEnabled = false
                ) {
                    items(totalGridCells) { index ->
                        val dayNumber = index + 1
                        if (dayNumber <= daysInMonth) {
                            val isSelected = selectedDay == dayNumber
                            val dayProjects = projectsByDay[dayNumber] ?: emptyList()
                            val hasDeadline = dayProjects.isNotEmpty()

                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isSelected -> TurquoisePrimary
                                            hasDeadline -> SurfaceDark
                                            else -> MidnightBlack
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = when {
                                            isSelected -> TurquoisePrimary
                                            hasDeadline -> CopperSecondary
                                            else -> BorderDark.copy(alpha = 0.5f)
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedDay = dayNumber },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$dayNumber",
                                        color = if (isSelected) MidnightBlack else TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected || hasDeadline) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (hasDeadline) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            dayProjects.take(3).forEach { proj ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected) MidnightBlack
                                                            else if (proj.status == ProjectStatus.COMPLETED) Color(0xFF4CAF50)
                                                            else CopperSecondary
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Empty padding cell
                            Box(modifier = Modifier.aspectRatio(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Divider(color = BorderDark, thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            // Selected Day Details Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPersian) "مایلستون‌های روز $selectedDay $currentMonthYear:" else "Milestones for Day $selectedDay $currentMonthYear:",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isPersian) "${projectsForSelectedDay.size} پروژه ثبت شده" else "${projectsForSelectedDay.size} Projects Due",
                    color = CopperSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (projectsForSelectedDay.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightBlack,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.EventAvailable, contentDescription = null, tint = TextMuted, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isPersian) "هیچ موعد پایانی برای این روز تنظیم نشده است." else "No project deadlines scheduled for this day.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    projectsForSelectedDay.forEach { proj ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenProject(proj) },
                            color = MidnightBlack,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.Movie, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = proj.title,
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Surface(
                                        color = if (proj.status == ProjectStatus.COMPLETED) Color(0xFF1B5E20) else SurfaceDark,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (isPersian) proj.status.labelFa else proj.status.labelEn,
                                            color = if (proj.status == ProjectStatus.COMPLETED) Color(0xFF81C784) else TurquoisePrimary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = proj.description,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 2
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Milestones Task Checklist
                                if (proj.milestones.isNotEmpty()) {
                                    Text(
                                        text = if (isPersian) "تاسک‌ها و گام‌های کلیدی:" else "Tasks & Creative Milestones:",
                                        color = TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    proj.milestones.forEach { milestone ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (milestone.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (milestone.isCompleted) Color(0xFF4CAF50) else TextMuted,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isPersian) milestone.titleFa else milestone.titleEn,
                                                color = if (milestone.isCompleted) TextMuted else TextPrimary,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
