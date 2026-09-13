package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.*
import com.example.remixstudio.ui.theme.*

/**
 * Advanced Enterprise Media ERP Dashboard View.
 * Renders complete ERP Modules: Financial Accounting, Resource Workload, Stage-Gate Approvals & Risk Health Index.
 */
@Composable
fun EnterpriseErpDashboardView(
    projects: List<CreativeProject>,
    isPersian: Boolean,
    onOpenProject: (CreativeProject) -> Unit,
    modifier: Modifier = Modifier
) {
    // Calculate aggregate ERP Metrics
    val totalProjectsCount = projects.size
    val activeProjects = projects.filter { it.status == ProjectStatus.IN_PROGRESS || it.status == ProjectStatus.REMIXED }
    val completedProjects = projects.filter { it.status == ProjectStatus.PUBLISHED || it.status == ProjectStatus.COMPLETED }

    val totalBudgetUsd = projects.sumOf { it.erpFinancials.estimatedBudgetUsd }
    val totalSpentUsd = projects.sumOf { it.erpFinancials.actualSpentUsd }
    val totalLoggedHours = projects.sumOf { it.erpFinancials.loggedHours }
    val totalAllocatedHours = projects.sumOf { it.erpFinancials.allocatedHours }

    val avgHealthScore = if (projects.isNotEmpty()) projects.map { it.healthScore }.average().toInt() else 100
    val totalPendingStageGates = projects.flatMap { it.stageGates }.count { it.status == StageGateStatus.PENDING }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // MODULE 1: ENTERPRISE FINANCIAL & TIME ERP BANNER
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(TurquoiseContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "📊 سیستم حسابداری مالی و منابع ERP" else "📊 Financial & Resource ERP Accounting",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "پایش بودجه، هزینه واقعی، ساعات کارکرد و نرخ بازگشت سرمایه" else "Budget vs Actual Spent, Logged Hours & Financial Variance",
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
                            text = if (isPersian) "ERP فعال" else "ERP Active",
                            color = TurquoisePrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Financial Cards Row (Mobile Optimized LazyRow)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        // Card 1: Total Budget vs Spent
                        ErpMetricCard(
                            modifier = Modifier.width(160.dp),
                            icon = Icons.Default.AttachMoney,
                            iconTint = TurquoisePrimary,
                            title = if (isPersian) "کل بودجه برآوردی" else "Total Estimated Budget",
                            value = "$${String.format("%,.0f", totalBudgetUsd)}",
                            subValue = "${if (isPersian) "مصرف‌شده:" else "Spent:"} $${String.format("%,.0f", totalSpentUsd)}"
                        )
                    }

                    item {
                        // Card 2: Logged Hours vs Allocated
                        ErpMetricCard(
                            modifier = Modifier.width(160.dp),
                            icon = Icons.Default.AccessTime,
                            iconTint = CopperSecondary,
                            title = if (isPersian) "ساعات کارکرد ثبت‌شده" else "Total Logged Hours",
                            value = "${totalLoggedHours.toInt()}h / ${totalAllocatedHours.toInt()}h",
                            subValue = "${if (isPersian) "راندمان زمان:" else "Utilization:"} ${if (totalAllocatedHours > 0) ((totalLoggedHours / totalAllocatedHours) * 100).toInt() else 0}%"
                        )
                    }

                    item {
                        // Card 3: Health & Risk Index
                        ErpMetricCard(
                            modifier = Modifier.width(160.dp),
                            icon = Icons.Default.HealthAndSafety,
                            iconTint = Color(0xFF00E676),
                            title = if (isPersian) "شاخص سلامت پروژه‌ها" else "ERP Project Health Index",
                            value = "$avgHealthScore / 100",
                            subValue = if (avgHealthScore >= 85) (if (isPersian) "وضعیت سبز / مطلوب" else "Status: Optimal") else (if (isPersian) "وضعیت نیازمند بررسی" else "Status: Attention Needed")
                        )
                    }
                }
            }
        }

        // MODULE 2: RESOURCE ALLOCATION & TEAM WORKLOAD MATRIX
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
                    Text(
                        text = if (isPersian) "👥 ماتریس تخصیص منابع و ظرفیت تیم (Resource Matrix)" else "👥 Resource Allocation & Workload Matrix",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isPersian) "ظرفیت تیم فعال" else "Capacity Monitor",
                        color = CopperSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val sampleWorkload = remember {
                    listOf(
                        ErpResourceAllocation("Peyman Jouda (Director)", "Creative Lead", 5, 88, 0xFF00E5FF),
                        ErpResourceAllocation("Sina Ahmadi (Producer)", "Admin / Operations", 4, 72, 0xFFAB47BC),
                        ErpResourceAllocation("Elena Rastgar (Editor)", "Motion Designer", 6, 94, 0xFFFFB74D),
                        ErpResourceAllocation("Reza Zandi (AI Spec)", "Generative Engineer", 3, 50, 0xFF66BB6A)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    sampleWorkload.forEach { res ->
                        val barColor = when {
                            res.workloadPercentage > 90 -> Color(0xFFFF5252) // Overloaded warning
                            res.workloadPercentage > 75 -> CopperSecondary
                            else -> TurquoisePrimary
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MidnightBlack, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(Color(res.avatarColorHex).copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(res.memberName.take(1), color = Color(res.avatarColorHex), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(res.memberName, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(res.roleTitle, color = TextMuted, fontSize = 10.sp)
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${res.assignedTasksCount} ${if (isPersian) "پروژه فعال" else "projects"}", color = TextSecondary, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = barColor.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "${res.workloadPercentage}% ${if (res.workloadPercentage > 90) (if (isPersian) "ترافیک بالا" else "High Load") else ""}",
                                            color = barColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            LinearProgressIndicator(
                                progress = { res.workloadPercentage / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = barColor,
                                trackColor = SurfaceVariantDark
                            )
                        }
                    }
                }
            }
        }

        // MODULE 3: MEDIA OS STAGE-GATES APPROVAL STATUS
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
                            text = if (isPersian) "🚪 دروازه‌های تاییدیه ۱۰ گانه پروژه (Stage-Gate Approvals)" else "🚪 10-Stage Gate Approval Matrix",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "تاییدیه فازهای دیسکاوری، استراتژی برند، تولید، کیفیت و SLA" else "Approval status across Discovery, Production, QA & Client Sign-off",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    Surface(
                        color = CopperContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$totalPendingStageGates ${if (isPersian) "در انتظار تایید" else "Pending Gate"}",
                            color = CopperSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Scrollable horizontal list of active project gate overview cards
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(projects.take(6)) { proj ->
                        ErpProjectGateOverviewCard(
                            project = proj,
                            isPersian = isPersian,
                            onClick = { onOpenProject(proj) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErpMetricCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    subValue: String
) {
    Surface(
        modifier = modifier,
        color = MidnightBlack,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, color = TextSecondary, fontSize = 10.sp, maxLines = 1)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subValue, color = iconTint, fontSize = 9.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun ErpProjectGateOverviewCard(
    project: CreativeProject,
    isPersian: Boolean,
    onClick: () -> Unit
) {
    val approvedGates = project.stageGates.count { it.status == StageGateStatus.APPROVED }
    val totalGates = project.stageGates.size

    Surface(
        onClick = onClick,
        color = MidnightBlack,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
        modifier = Modifier
            .width(220.dp)
            .wrapContentHeight()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = project.title,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "$approvedGates/$totalGates",
                        color = TurquoisePrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${if (isPersian) "بودجه:" else "Budget:"} $${project.erpFinancials.estimatedBudgetUsd.toInt()} | SLA: ${project.deadline}",
                color = TextSecondary,
                fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { if (totalGates > 0) approvedGates.toFloat() / totalGates else 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = TurquoisePrimary,
                trackColor = SurfaceVariantDark
            )
        }
    }
}
