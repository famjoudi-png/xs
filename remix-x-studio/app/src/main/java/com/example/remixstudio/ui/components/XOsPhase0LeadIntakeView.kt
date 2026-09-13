package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.remixstudio.data.model.Lead
import com.example.remixstudio.data.model.LeadSource
import com.example.remixstudio.data.model.LeadStatus
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.StudioViewModel

import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XOsPhase0LeadIntakeView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val leads by viewModel.leads.collectAsState()
    val projects by viewModel.projects.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var activeTrackIndex by remember { mutableIntStateOf(0) } // 0: Track A, 1: Track B, 2: Track C, 3: Track D
    val haptic = LocalHapticFeedback.current

    // Metrics summary calculations
    val totalLeads = leads.size
    val newCount = leads.count { it.status == LeadStatus.NEW }
    val qualifiedCount = leads.count { it.status == LeadStatus.QUALIFIED }
    val convertedCount = leads.count { it.status == LeadStatus.CONVERTED }
    val totalEstimatedValue = leads.sumOf { it.budgetEstimateUsd }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBlack)
            .padding(16.dp)
    ) {
        // Executive Header Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = TurquoiseContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Speed, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPersian) "چرخه همزمان ۴ فاز X OS" else "X OS 4-Track Operational Cycle",
                                        color = TurquoisePrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isPersian) "محیط یکپارچه مدیریت سرنخ و پروژه‌ها (Tracks A-D)" else "X OS Integrated Operational Engine (Tracks A-D)",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Primary CTA Accent Button
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showCreateDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "ثبت سرنخ" else "New Lead",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 4-Track Tab Switcher Running Simultaneously (Mobile Optimized Scrollable Tabs)
                ScrollableTabRow(
                    selectedTabIndex = activeTrackIndex,
                    containerColor = MidnightBlack,
                    contentColor = TurquoisePrimary,
                    edgePadding = 4.dp,
                    divider = {},
                    indicator = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                ) {
                    val trackTabs = listOf(
                        Triple(0, if (isPersian) "فاز ۱ • ورود سرنخ" else "Track A • Lead Entry", Icons.Default.Inbox),
                        Triple(1, if (isPersian) "فاز ۲ • ممیزی بازار" else "Track B • Research", Icons.Default.Analytics),
                        Triple(2, if (isPersian) "فاز ۳ • استراتژی و هاب‌ها" else "Track C • Strategy", Icons.Default.Architecture),
                        Triple(3, if (isPersian) "فاز ۴ • خروجی و QA" else "Track D • Output & SOP", Icons.Default.RocketLaunch)
                    )

                    trackTabs.forEach { (index, title, icon) ->
                        val selected = activeTrackIndex == index
                        Tab(
                            selected = selected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeTrackIndex = index
                            },
                            modifier = Modifier
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) SurfaceDark else Color.Transparent)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) TurquoisePrimary else TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = title,
                                    color = if (selected) Color.White else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable Stats Row
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        MetricChip(
                            title = if (isPersian) "کل سرنخ‌ها" else "Total Leads",
                            value = "$totalLeads",
                            icon = Icons.Default.Inbox,
                            color = TurquoisePrimary,
                            modifier = Modifier.width(135.dp)
                        )
                    }
                    item {
                        MetricChip(
                            title = if (isPersian) "در انتظار بررسی" else "New Leads",
                            value = "$newCount",
                            icon = Icons.Default.HourglassEmpty,
                            color = Color(0xFFFFB74D),
                            modifier = Modifier.width(135.dp)
                        )
                    }
                    item {
                        MetricChip(
                            title = if (isPersian) "تأیید اولیه" else "Qualified",
                            value = "$qualifiedCount",
                            icon = Icons.Default.Verified,
                            color = CopperSecondary,
                            modifier = Modifier.width(135.dp)
                        )
                    }
                    item {
                        MetricChip(
                            title = if (isPersian) "پروژه‌های فعال" else "Active PRJs",
                            value = "${projects.size}",
                            icon = Icons.Default.RocketLaunch,
                            color = Color(0xFF66BB6A),
                            modifier = Modifier.width(135.dp)
                        )
                    }
                    item {
                        MetricChip(
                            title = if (isPersian) "ارزش کل تخمینی" else "Pipeline Value",
                            value = "$${totalEstimatedValue.toInt()}",
                            icon = Icons.Default.AttachMoney,
                            color = TurquoisePrimary,
                            modifier = Modifier.width(150.dp)
                        )
                    }
                }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = CopperSecondary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isPersian) "در حال همگام‌سازی موتور عملیاتی X OS..." else "Syncing X OS 4-Track Engine...",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            when (activeTrackIndex) {
                0 -> {
                    // Track A: Lead Intake & Qualification Kanban
                    val columns = listOf(
                        LeadStatus.NEW,
                        LeadStatus.QUALIFIED,
                        LeadStatus.CONVERTED,
                        LeadStatus.REJECTED
                    )

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(520.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(columns) { status ->
                            val columnLeads = leads.filter { it.status == status }
                            KanbanColumn(
                                status = status,
                                leads = columnLeads,
                                viewModel = viewModel,
                                snackbarState = snackbarState,
                                isPersian = isPersian,
                                modifier = Modifier.width(290.dp)
                            )
                        }
                    }
                }
                1 -> {
                    // Track B: Research & Market Audit
                    TrackBResearchView(
                        viewModel = viewModel,
                        snackbarState = snackbarState,
                        isPersian = isPersian,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                2 -> {
                    // Track C: Strategy & Architecture
                    TrackCStrategyView(
                        viewModel = viewModel,
                        snackbarState = snackbarState,
                        isPersian = isPersian,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                3 -> {
                    // Track D: Production to Output & QA SOPs
                    TrackDOutputView(
                        viewModel = viewModel,
                        snackbarState = snackbarState,
                        isPersian = isPersian,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // Modal Form Dialog for creating new lead
    if (showCreateDialog) {
        LeadIntakeModalDialog(
            viewModel = viewModel,
            snackbarState = snackbarState,
            isPersian = isPersian,
            onDismiss = { showCreateDialog = false }
        )
    }
}

@Composable
private fun MetricChip(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MidnightBlack,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = title, color = TextMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun KanbanColumn(
    status: LeadStatus,
    leads: List<Lead>,
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val columnColor = when (status) {
        LeadStatus.NEW -> Color(0xFFFFB74D)
        LeadStatus.QUALIFIED -> CopperSecondary
        LeadStatus.CONVERTED -> TurquoisePrimary
        LeadStatus.REJECTED -> Color(0xFFEF5350)
    }

    Card(
        modifier = modifier.fillMaxHeight(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, columnColor.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Column Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(columnColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) status.labelFa else status.labelEn,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Surface(
                    color = columnColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${leads.size}",
                        color = columnColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (leads.isEmpty()) {
                // Empty State
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.Inbox, contentDescription = null, tint = TextMuted, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isPersian) "هیچ سرنخی در این ستون وجود ندارد" else "No leads in this stage",
                            color = TextMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(leads, key = { it.id }) { lead ->
                        LeadCard(
                            lead = lead,
                            viewModel = viewModel,
                            snackbarState = snackbarState,
                            isPersian = isPersian
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeadCard(
    lead: Lead,
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MidnightBlack),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CopperSecondary.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = lead.id,
                        color = CopperSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    color = TurquoisePrimary.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isPersian) lead.source.labelFa else lead.source.labelEn,
                        color = TurquoisePrimary,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = lead.contactName.ifBlank { "مخاطب ناشناس" },
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            if (lead.companyName.isNotBlank()) {
                Text(
                    text = lead.companyName,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = lead.serviceType,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$${lead.budgetEstimateUsd.toInt()} USD",
                    color = Color(0xFF66BB6A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                if (lead.tempProjectCode != null) {
                    Surface(
                        color = TurquoisePrimary.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = lead.tempProjectCode!!,
                            color = TurquoisePrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (lead.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = lead.notes,
                    color = TextMuted,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Workflow Actions depending on Lead Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (lead.status) {
                    LeadStatus.NEW -> {
                        Button(
                            onClick = {
                                viewModel.updateLeadStatus(lead.id, LeadStatus.QUALIFIED, snackbarState)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isPersian) "تأیید اولیه" else "Qualify", fontSize = 11.sp, color = MidnightBlack, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.updateLeadStatus(lead.id, LeadStatus.REJECTED, snackbarState)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            border = BorderStroke(1.dp, Color(0xFFEF5350)),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isPersian) "رد سرنخ" else "Reject", fontSize = 11.sp, color = Color(0xFFEF5350))
                        }
                    }

                    LeadStatus.QUALIFIED -> {
                        val cardHaptic = LocalHapticFeedback.current
                        Button(
                            onClick = {
                                cardHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.convertLeadToProject(lead, snackbarState)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (isPersian) "تبدیل به پروژه PRJ" else "Convert to PRJ Project",
                                fontSize = 11.sp,
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    LeadStatus.CONVERTED -> {
                        OutlinedButton(
                            onClick = {
                                val target = viewModel.projects.value.find { it.id == lead.tempProjectCode }
                                if (target != null) {
                                    viewModel.selectProject(target)
                                } else {
                                    snackbarState.showSnackbar(
                                        messageEn = "Project ${lead.tempProjectCode} active in workspace.",
                                        messageFa = "پروژه ${lead.tempProjectCode} در فضای کاری فعال است.",
                                        isSuccess = true
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Launch, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (isPersian) "مشاهده پروژه PRJ" else "View Active PRJ",
                                fontSize = 11.sp,
                                color = TurquoisePrimary
                            )
                        }
                    }

                    LeadStatus.REJECTED -> {
                        OutlinedButton(
                            onClick = {
                                viewModel.updateLeadStatus(lead.id, LeadStatus.NEW, snackbarState)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp),
                            border = BorderStroke(1.dp, TextMuted),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isPersian) "بازگشایی سرنخ" else "Re-open Lead", fontSize = 11.sp, color = TextMuted)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeadIntakeModalDialog(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onDismiss: () -> Unit
) {
    var contactName by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var serviceType by remember { mutableStateOf("X Studio Brand Architecture") }
    var budgetEstimate by remember { mutableStateOf("5000") }
    var selectedSource by remember { mutableStateOf(LeadSource.FORM) }
    var notes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CopperSecondary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isPersian) "فرم ثبت سرنخ جدید — Phase 0" else "Phase 0 • Lead Intake Form",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (isPersian) "وارد کردن داده‌های اولیه سفارش جهت ورود به چرخه X OS" else "Capture inbound client inquiry before Discovery Gate",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = contactName,
                    onValueChange = { contactName = it },
                    label = { Text(if (isPersian) "نام و نام خانوادگی مخاطب" else "Contact Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CopperSecondary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedLabelColor = CopperSecondary
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text(if (isPersian) "نام شرکت / برند" else "Company / Brand Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CopperSecondary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = contactEmail,
                        onValueChange = { contactEmail = it },
                        label = { Text(if (isPersian) "ایمیل" else "Email") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CopperSecondary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                    OutlinedTextField(
                        value = contactPhone,
                        onValueChange = { contactPhone = it },
                        label = { Text(if (isPersian) "شماره تماس" else "Phone") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CopperSecondary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = serviceType,
                    onValueChange = { serviceType = it },
                    label = { Text(if (isPersian) "نوع سرویس درخواست‌شده" else "Requested Service") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CopperSecondary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = budgetEstimate,
                    onValueChange = { budgetEstimate = it },
                    label = { Text(if (isPersian) "تخمین بودجه (دلار USD)" else "Budget Estimate ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CopperSecondary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isPersian) "منبع سرنخ:" else "Lead Source:",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LeadSource.values().forEach { src ->
                        val isSelected = src == selectedSource
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedSource = src },
                            label = { Text(if (isPersian) src.labelFa else src.labelEn, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CopperSecondary,
                                selectedLabelColor = MidnightBlack,
                                containerColor = MidnightBlack,
                                labelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isPersian) "یادداشت اولیه / بریف مختصر" else "Initial Notes / Inquiry Brief") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CopperSecondary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (contactName.isBlank()) {
                            snackbarState.showSnackbar(
                                messageEn = "Please enter contact name.",
                                messageFa = "لطفاً نام مخاطب را وارد کنید.",
                                isSuccess = false
                            )
                            return@Button
                        }
                        val budgetDouble = budgetEstimate.toDoubleOrNull() ?: 5000.0
                        viewModel.createLead(
                            contactName = contactName,
                            companyName = companyName,
                            contactEmail = contactEmail,
                            contactPhone = contactPhone,
                            source = selectedSource,
                            serviceType = serviceType,
                            budgetEstimateUsd = budgetDouble,
                            notes = notes,
                            snackbarState = snackbarState
                        )
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = MidnightBlack)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "ثبت سرنخ در سیستم X OS" else "Save Lead to X OS",
                        color = MidnightBlack,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackBResearchView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isAuditing by remember { mutableStateOf(false) }
    var auditCompleted by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Track B Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Analytics, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "Track B • تحقیق عمیق و ممیزی بازار" else "Track B • Deep Market Research & Audit",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isAuditing = true
                            snackbarState.showSnackbar(
                                messageEn = "Gemini AI is executing deep market audit and gap analysis...",
                                messageFa = "هوش مصنوعی Gemini در حال اجرای ممیزی بازار و تحلیل شکاف‌های رقابتی است...",
                                isSuccess = true
                            )
                            auditCompleted = true
                            isAuditing = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "اجرای ممیزی هوشمند Gemini" else "Run AI Audit",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isPersian) "شناسایی رفتار پرسونای مخاطب، تحلیل ماتریس رقبا و کشف موقعیت‌های استراتژیک برای پروژه قبل از ورود به فاز استراتژی." else "Analyze audience behavior, competitor gap matrix, and brand positioning prior to Strategy entry.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // Market Audit Checklist Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MidnightBlack),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isPersian) "📋 چک‌لیست ممیزی عمیق X OS" else "📋 Deep Audit Checklist",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                val itemsList = listOf(
                    if (isPersian) "شناسایی دقیق ۲ پرسونای کلیدی خریدار و نقاط درد" else "Target Persona & Pain Point Identification",
                    if (isPersian) "ممیزی هویت بصری و رنگی ۳ رقیب اصلی" else "Visual & Color Identity Competitor Audit",
                    if (isPersian) "ارزیابی لحن و زبان برند در شبکه‌های اجتماعی" else "Social Media Tone & Voice Evaluation",
                    if (isPersian) "تحلیل ارزش پیشنهادی یکتا (UVP) و زاویه تمایز" else "Unique Value Proposition (UVP) & Differentiation Angle"
                )

                itemsList.forEach { itemText ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = itemText, color = TextPrimary, fontSize = 12.sp)
                    }
                }
            }
        }

        // Research Findings Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPersian) "پرونده پرسونای هدف" else "Persona Blueprint", color = CopperSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(if (isPersian) "مخاطبین مدرن، خریداران کسب‌وکار، علاقه‌مندان به محصولات هوش مصنوعی و خدمات پریمیوم." else "Modern business buyers, AI-native product leaders, and premium agency clients.", color = TextMuted, fontSize = 11.sp)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPersian) "فرصت رقابتی (Market Gap)" else "Market Gap Opportunity", color = TurquoisePrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(if (isPersian) "تمرکز بر تجربه فارسی‌سازی اصیل (Persian-First)، طراحی تیره پریمیوم و سرعت اجرای خیره‌کننده." else "Focus on Persian-First native UX, dark cinematic UI, and rapid content automation.", color = TextMuted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun TrackCStrategyView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Track C Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Architecture, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "Track C • استراتژی و معماری X OS" else "Track C • Strategy & Content Architecture",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Surface(
                        color = CopperSecondary.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isPersian) "معماری فعال" else "Active Blueprint",
                            color = CopperSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isPersian) "تدوین هویت هوشمند، توزیع در هاب‌های هشت‌گانه X Studio و ساخت اسکیمای پرامپت‌ها برای تولید خودکار محتوا." else "Formulate brand architecture, assign to 8 X Studio Hubs, and generate Gemini prompt workflows.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // 8 X Studio Hubs Ecosystem Mapping
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MidnightBlack),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isPersian) "🏛️ نگاشت هاب‌های ۸‌گانه X Studio Ecosystem" else "🏛️ X Studio 8-Hub Ecosystem Mapping",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                val hubs = listOf(
                    "X Architectury" to "معماری سیستم و زیرساخت",
                    "X Creative" to "ایده‌پردازی و کپی‌رایتینگ",
                    "X Media" to "شبکه‌ها و انتشار محتوا",
                    "X Production" to "ساخت و تولید سینمایی",
                    "X Digital" to "توسعه نرم‌افزار و وب‌سایت",
                    "X Experience" to "طراحی UX و تعاملات",
                    "X Advertising" to "کمپین‌ها و تبلیغات",
                    "X AI Lab" to "پردازش هوش مصنوعی"
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    hubs.chunked(2).forEach { rowHubs ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowHubs.forEach { (en, fa) ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = SurfaceDark,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Hub, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(text = en, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            Text(text = if (isPersian) fa else en, color = TextMuted, fontSize = 10.sp)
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

@Composable
private fun TrackDOutputView(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Track D Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF66BB6A).copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = Color(0xFF66BB6A), modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "Track D • خط تولید تا خروجی نهایی (SOP)" else "Track D • Production to Output & QA SOPs",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            snackbarState.showSnackbar(
                                messageEn = "Full QA Delivery SOP Brief compiled and ready for deployment!",
                                messageFa = "پکیج تحویل نهایی SOP پروژه تدوین و آماده ارسال گردید!",
                                isSuccess = true
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF66BB6A)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "تأیید خروجی نهایی" else "Final QA Pass",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isPersian) "نظارت بر خط تولید سینمایی، ارزیابی کیفیت QA بالای ۸۰ از ۱۰۰ و خروجی استانداردهای تحویلی X Studio." else "Monitor production pipeline, ensure 80+ QA Quality Score, and generate export delivery packages.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // Quality Assurance Scorecard
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MidnightBlack),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "🎯 کارت ارزیابی کیفیت X OS QA Scorecard" else "🎯 X OS Quality Scorecard",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Surface(
                        color = Color(0xFF66BB6A).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isPersian) "امتیاز کل: ۹۴ / ۱۰۰" else "Total: 94 / 100",
                            color = Color(0xFF66BB6A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val qaMetrics = listOf(
                    "استراتژی و هدف (Strategy)" to 10,
                    "تجربه کاربری و RTL (UX)" to 9,
                    "کیفیت بصری (Visual Quality)" to 10,
                    "سیستم حرکت و موشن (Motion)" to 9,
                    "کیفیت زبان فارسی (Persian Native)" to 10,
                    "مقیاس‌پذیری (Scalability)" to 9
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    qaMetrics.forEach { (metricName, score) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = metricName, color = TextPrimary, fontSize = 12.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LinearProgressIndicator(
                                    progress = { score / 10f },
                                    modifier = Modifier
                                        .width(100.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = TurquoisePrimary,
                                    trackColor = SurfaceDark
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "$score/10", color = TurquoisePrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
