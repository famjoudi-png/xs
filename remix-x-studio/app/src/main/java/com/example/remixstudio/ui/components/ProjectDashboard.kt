package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.R
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import androidx.compose.foundation.ExperimentalFoundationApi
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.data.model.TaskPriority
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.StudioViewModel
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch

enum class ProjectSortOption(val labelEn: String, val labelFa: String) {
    CREATED_NEWEST("Date Created (Newest First)", "تاریخ ایجاد (جدیدترین)"),
    CREATED_OLDEST("Date Created (Oldest First)", "تاریخ ایجاد (قدیمی‌ترین)"),
    ALPHABETICAL_AZ("Alphabetical (A-Z)", "حروف الفبا (الف تا ی)"),
    ALPHABETICAL_ZA("Alphabetical (Z-A)", "حروف الفبا (ی تا الف)"),
    STATUS("By Status", "بر اساس وضعیت")
}

/**
 * ProjectDashboard Composable.
 * Retrieves and displays active creative collaborations from Firestore / Local Repository,
 * providing real-time title/description search, status distribution summary chart,
 * sort dropdown menu, status filter chips, pull refresh, shimmer skeleton loading states,
 * friendly empty state with AI illustration, swipe gestures, JSON export, and timeline view.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProjectDashboard(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean = true,
    onOpenProject: (CreativeProject) -> Unit,
    modifier: Modifier = Modifier
) {
    val projects by viewModel.projects.collectAsState()
    val selectedProject by viewModel.selectedProject.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    var activeDashboardTab by remember { mutableStateOf("PROJECTS") } // "PROJECTS", "PHASE_ROADMAP", "DISCOVERY", "ACTIVITY", "TASKS", "PROPOSAL", "D3_CHARTS"
    var showDiscoveryBriefModal by remember { mutableStateOf(false) }
    var iconGeneratorTargetProject by remember { mutableStateOf<CreativeProject?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedHubFilter by remember { mutableStateOf<StudioHub?>(null) }
    var selectedStatusFilter by remember { mutableStateOf<ProjectStatus?>(null) }
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }
    var selectedTagFilter by remember { mutableStateOf<String?>(null) }
    var selectedSortOption by remember { mutableStateOf(ProjectSortOption.CREATED_NEWEST) }
    var showSortMenu by remember { mutableStateOf(false) }

    var viewMode by remember { mutableStateOf("LIST") } // "LIST", "GANTT", "SWIMLANES", "CALENDAR"
    var isBatchSelectMode by remember { mutableStateOf(false) }
    var selectedProjectIds by remember { mutableStateOf(setOf<String>()) }
    var showBulkStatusMenu by remember { mutableStateOf(false) }
    var showBulkDeleteConfirmDialog by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    var showVoiceAssistant by remember { mutableStateOf(false) }
    var showScratchpad by remember { mutableStateOf(false) }
    var showPromptLibrary by remember { mutableStateOf(false) }

    var isTimelineView by remember { mutableStateOf(false) }
    var showJsonExportDialog by remember { mutableStateOf(false) }
    var showPdfExportDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    var showArchivedOnly by remember { mutableStateOf(false) }
    var showQuickNotesSheet by remember { mutableStateOf(false) }
    var quickNoteSelectedProject by remember { mutableStateOf<CreativeProject?>(null) }
    var projectForCollaborators by remember { mutableStateOf<CreativeProject?>(null) }

    val currentThemeMode by viewModel.themeMode.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

    // Rotation animation for the refresh icon
    val infiniteTransition = rememberInfiniteTransition(label = "RefreshRotation")
    val refreshRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RefreshRotationAngle"
    )

    // Real-time Filtered projects list by title, description, hub, status, category & tags
    val filteredProjects = remember(projects, searchQuery, selectedHubFilter, selectedStatusFilter, selectedCategoryFilter, selectedTagFilter, showArchivedOnly) {
        projects.filter { proj ->
            val matchesSearch = searchQuery.isBlank() ||
                    proj.title.contains(searchQuery, ignoreCase = true) ||
                    proj.description.contains(searchQuery, ignoreCase = true) ||
                    proj.tags.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesHub = selectedHubFilter == null || proj.hub == selectedHubFilter
            val matchesStatus = if (showArchivedOnly) {
                proj.status == ProjectStatus.ARCHIVED
            } else if (selectedStatusFilter == null) {
                proj.status != ProjectStatus.ARCHIVED
            } else {
                proj.status == selectedStatusFilter
            }
            val matchesCategory = selectedCategoryFilter == null ||
                    proj.category.equals(selectedCategoryFilter, ignoreCase = true) ||
                    (selectedCategoryFilter.equals("Branding & Strategy", ignoreCase = true) && (proj.category.contains("Brand", ignoreCase = true) || proj.hub == StudioHub.X_CREATIVE)) ||
                    (selectedCategoryFilter.equals("UI/UX App", ignoreCase = true) && (proj.category.contains("UI", ignoreCase = true) || proj.category.contains("App", ignoreCase = true) || proj.hub == StudioHub.X_DIGITAL)) ||
                    (selectedCategoryFilter.equals("AI Video & Film", ignoreCase = true) && (proj.category.contains("Video", ignoreCase = true) || proj.category.contains("Film", ignoreCase = true) || proj.hub == StudioHub.X_PRODUCTION)) ||
                    (selectedCategoryFilter.equals("Campaign & Marketing", ignoreCase = true) && (proj.category.contains("Campaign", ignoreCase = true) || proj.category.contains("Marketing", ignoreCase = true) || proj.hub == StudioHub.X_ADVERTISING)) ||
                    (selectedCategoryFilter.equals("Web & SaaS", ignoreCase = true) && (proj.category.contains("Web", ignoreCase = true) || proj.category.contains("SaaS", ignoreCase = true))) ||
                    (selectedCategoryFilter.equals("Digital Architecture", ignoreCase = true) && (proj.category.contains("Architecture", ignoreCase = true) || proj.hub == StudioHub.X_ARCHITECTURY))
            val matchesTag = selectedTagFilter == null ||
                    proj.tags.any { it.equals(selectedTagFilter, ignoreCase = true) } ||
                    (selectedTagFilter.equals("Draft", ignoreCase = true) && proj.status == ProjectStatus.DRAFT) ||
                    (selectedTagFilter.equals("Design", ignoreCase = true) && (proj.tags.any { it.contains("Design", ignoreCase = true) } || proj.hub == StudioHub.X_CREATIVE)) ||
                    (selectedTagFilter.equals("Development", ignoreCase = true) && (proj.tags.any { it.contains("Development", ignoreCase = true) } || proj.hub == StudioHub.X_AI_LAB))

            matchesSearch && matchesHub && matchesStatus && matchesCategory && matchesTag
        }
    }

    // Sorted projects list
    val sortedProjects = remember(filteredProjects, selectedSortOption) {
        when (selectedSortOption) {
            ProjectSortOption.CREATED_NEWEST -> filteredProjects.sortedByDescending { it.createdAt }
            ProjectSortOption.CREATED_OLDEST -> filteredProjects.sortedBy { it.createdAt }
            ProjectSortOption.ALPHABETICAL_AZ -> filteredProjects.sortedBy { it.title.lowercase() }
            ProjectSortOption.ALPHABETICAL_ZA -> filteredProjects.sortedByDescending { it.title.lowercase() }
            ProjectSortOption.STATUS -> filteredProjects.sortedBy { it.status.ordinal }
        }
    }

    // Computed Project Notifications for approaching deadlines and active status
    val activeNotifications = remember(projects) {
        projects.flatMap { proj ->
            val list = mutableListOf<String>()
            if (proj.status == ProjectStatus.IN_PROGRESS) {
                list.add(if (isPersian) "پروژه «${proj.title}» فعال و در حال اجراست." else "Project '${proj.title}' is actively in progress.")
            }
            if (proj.status == ProjectStatus.DRAFT) {
                list.add(if (isPersian) "پروژه «${proj.title}» در حالت پیش‌نویس قرار دارد." else "Project '${proj.title}' is currently in draft mode.")
            }
            list
        }
    }

    // Active Collaborations Count
    val activeCollaborationsCount = remember(projects) {
        projects.count { it.status == ProjectStatus.IN_PROGRESS || it.status == ProjectStatus.REMIXED }
    }

    val triggerRefresh = {
        scope.launch {
            isRefreshing = true
            viewModel.fetchProjects(snackbarState)
            isRefreshing = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Real-time Network Connectivity Status Banner (warns when offline and using cached Room database)
            item(key = "network_status_banner") {
                NetworkStatusBanner(
                    isOnline = isOnline,
                    isPersian = isPersian
                )
            }

            // 1. TOP REAL-TIME SEARCH BAR & SORT DROPDOWN
            item(key = "top_search_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(if (isPersian) "جستجوی آنی در عنوان، توضیحات و برچسب‌های پروژه..." else "Search projects by title, description, or tags in real-time...", color = TextMuted, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Projects", tint = TurquoisePrimary) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear Search", tint = TextMuted)
                                    }
                                }
                                IconButton(onClick = { showVoiceAssistant = true }) {
                                    Icon(Icons.Default.Mic, contentDescription = "Voice Command", tint = TurquoisePrimary)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark
                        ),
                        textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )

                    // Sort Dropdown Button
                    Box {
                        IconButton(
                            onClick = { showSortMenu = true },
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SurfaceDark)
                                .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sort,
                                contentDescription = "Sort Projects",
                                tint = TurquoisePrimary
                            )
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            modifier = Modifier.background(SurfaceDark)
                        ) {
                            Text(
                                text = if (isPersian) "مرتب‌سازی بر اساس:" else "Sort By:",
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                            ProjectSortOption.values().forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = if (isPersian) option.labelFa else option.labelEn,
                                                color = if (selectedSortOption == option) TurquoisePrimary else TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = if (selectedSortOption == option) FontWeight.Bold else FontWeight.Normal
                                            )
                                            if (selectedSortOption == option) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = TurquoisePrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        selectedSortOption = option
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // SUMMARY CARD: ACTIVE VS. COMPLETED PROJECTS (Visual Ratio Indicator)
            item(key = "active_vs_completed_summary_card") {
                ProjectActiveVsCompletedSummaryCard(
                    projects = projects,
                    isPersian = isPersian,
                    selectedStatusFilter = selectedStatusFilter,
                    onFilterActive = {
                        showArchivedOnly = false
                        selectedStatusFilter = ProjectStatus.IN_PROGRESS
                    },
                    onFilterCompleted = {
                        showArchivedOnly = false
                        selectedStatusFilter = ProjectStatus.COMPLETED
                    },
                    onClearFilter = {
                        showArchivedOnly = false
                        selectedStatusFilter = null
                    }
                )
            }

            // AI QUICK ACTIONS BANNER
            item(key = "ai_quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Gemini AI Scratchpad Card Button
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showScratchpad = true },
                        color = SurfaceDark,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(if (isPersian) "اسکچ‌پد Gemini AI" else "Gemini Scratchpad", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(if (isPersian) "ایده‌پردازی و پرامپت" else "Ideation & Prompts", color = TextSecondary, fontSize = 10.sp)
                            }
                        }
                    }

                    // AI Prompt Library Card Button
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showPromptLibrary = true },
                        color = SurfaceDark,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LibraryBooks, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(if (isPersian) "کتابخانه پرامپت‌ها" else "Prompt Library", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(if (isPersian) "Higgsfield, Midjourney..." else "Higgsfield, Sora...", color = TextSecondary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            // 2. DASHBOARD TITLE & ACTIONS (PULL REFRESH + EXPORT JSON + NOTIFICATIONS + VIEW SWITCHER + NEW PROJECT)
            item(key = "dashboard_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPersian) "داشبورد پروژه‌های خلاق" else "Creative Projects Dashboard",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = if (isPersian) "همگام‌سازی شده با پایگاه داده Firestore" else "Live Firestore synced workspace",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // 3-Way View Mode Switcher (List / Timeline / Calendar)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .background(SurfaceDark, RoundedCornerShape(10.dp))
                                .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                                .padding(2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    viewMode = "LIST"
                                    isTimelineView = false
                                },
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (viewMode == "LIST") TurquoisePrimary else Color.Transparent)
                            ) {
                                Icon(Icons.Default.List, contentDescription = "List View", tint = if (viewMode == "LIST") MidnightBlack else TextMuted, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = {
                                    viewMode = "TIMELINE"
                                    isTimelineView = true
                                },
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (viewMode == "TIMELINE") TurquoisePrimary else Color.Transparent)
                            ) {
                                Icon(Icons.Default.ViewTimeline, contentDescription = "Timeline View", tint = if (viewMode == "TIMELINE") MidnightBlack else TextMuted, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = {
                                    viewMode = "CALENDAR"
                                    isTimelineView = false
                                },
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (viewMode == "CALENDAR") TurquoisePrimary else Color.Transparent)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = "Calendar View", tint = if (viewMode == "CALENDAR") MidnightBlack else TextMuted, modifier = Modifier.size(16.dp))
                            }
                        }

                        // Dynamic Theme Switcher Quick Action Toggle (System -> Light -> Dark)
                        IconButton(
                            onClick = {
                                val nextMode = when (currentThemeMode) {
                                    com.example.remixstudio.ui.theme.ThemeMode.SYSTEM -> com.example.remixstudio.ui.theme.ThemeMode.LIGHT
                                    com.example.remixstudio.ui.theme.ThemeMode.LIGHT -> com.example.remixstudio.ui.theme.ThemeMode.DARK
                                    com.example.remixstudio.ui.theme.ThemeMode.DARK -> com.example.remixstudio.ui.theme.ThemeMode.SYSTEM
                                }
                                viewModel.setThemeMode(nextMode)
                                snackbarState.showSnackbar(
                                    messageEn = "Theme updated: ${nextMode.labelEn}",
                                    messageFa = "حالت پوسته تغییر کرد: ${nextMode.labelFa}",
                                    isSuccess = true
                                )
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceDark)
                                .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = when (currentThemeMode) {
                                    com.example.remixstudio.ui.theme.ThemeMode.SYSTEM -> Icons.Default.SettingsSuggest
                                    com.example.remixstudio.ui.theme.ThemeMode.LIGHT -> Icons.Default.LightMode
                                    com.example.remixstudio.ui.theme.ThemeMode.DARK -> Icons.Default.DarkMode
                                },
                                contentDescription = "Theme Switcher",
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Export PDF Report Button
                        IconButton(
                            onClick = { showPdfExportDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceDark)
                                .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "Export PDF Report",
                                tint = CopperSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Export JSON Button
                        IconButton(
                            onClick = { showJsonExportDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceDark)
                                .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = "Export JSON Metadata",
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Notifications Alert Bell Button
                        Box {
                            IconButton(
                                onClick = { showNotificationsDialog = true },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceDark)
                                    .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "Local Notifications",
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (activeNotifications.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF5252))
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }

                        // Manual / Pull Refresh Action Button
                        IconButton(
                            onClick = { triggerRefresh() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceDark)
                                .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Firestore Projects",
                                tint = TurquoisePrimary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .rotate(if (isLoading || isRefreshing) refreshRotation else 0f)
                            )
                        }

                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = if (isPersian) "جدید" else "New",
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // 3. PULL REFRESH STATUS INDICATOR BANNER
            if (isLoading || isRefreshing) {
                item(key = "refresh_indicator") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = TurquoisePrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isPersian) "در حال دریافت و همگام‌سازی پروژه‌ها از Firestore..." else "Fetching & syncing live project list from Firestore...",
                                color = TurquoisePrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // DASHBOARD CENTRAL HUB TABS (Projects, Phase Roadmap, Discovery Brief, Activity Feed, Task Management, Gemini Proposal, D3 Analytics)
            item(key = "dashboard_central_hub_tabs") {
                ScrollableTabRow(
                    selectedTabIndex = when (activeDashboardTab) {
                        "PROJECTS" -> 0
                        "PHASE_ROADMAP" -> 1
                        "DISCOVERY" -> 2
                        "ACTIVITY" -> 3
                        "TASKS" -> 4
                        "PROPOSAL" -> 5
                        "D3_CHARTS" -> 6
                        else -> 0
                    },
                    containerColor = SurfaceDark,
                    contentColor = TurquoisePrimary,
                    edgePadding = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
                ) {
                    Tab(
                        selected = activeDashboardTab == "PROJECTS",
                        onClick = { activeDashboardTab = "PROJECTS" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "پروژه‌ها" else "Projects", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = activeDashboardTab == "PHASE_ROADMAP",
                        onClick = { activeDashboardTab = "PHASE_ROADMAP" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "نقشه فازها" else "Phase Roadmap", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = activeDashboardTab == "DISCOVERY",
                        onClick = { activeDashboardTab = "DISCOVERY" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "بریف دیسکاوری" else "Discovery Brief", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = activeDashboardTab == "ACTIVITY",
                        onClick = { activeDashboardTab = "ACTIVITY" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "فید فعالیت" else "Activity Feed", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = activeDashboardTab == "TASKS",
                        onClick = { activeDashboardTab = "TASKS" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TaskAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "مدیریت وظایف" else "Task Mgmt", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = activeDashboardTab == "PROPOSAL",
                        onClick = { activeDashboardTab = "PROPOSAL" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "پروپوزال Gemini" else "Gemini Proposal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = activeDashboardTab == "D3_CHARTS",
                        onClick = { activeDashboardTab = "D3_CHARTS" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "داشبورد D3" else "D3 Analytics", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            }

            if (activeDashboardTab == "PHASE_ROADMAP") {
                item(key = "tab_phase_roadmap") {
                    val activeProj = selectedProject ?: projects.firstOrNull() ?: com.example.remixstudio.data.model.CreativeProject()
                    ProjectPhaseMilestoneDashboard(
                        project = activeProj,
                        isPersian = isPersian,
                        onToggleCheckitem = { cid ->
                            viewModel.toggleStrategyCheckitem(activeProj.id, cid)
                        },
                        onAddCheckitem = { phase, tEn, tFa ->
                            viewModel.addStrategyCheckitem(activeProj.id, phase, tEn, tFa)
                        }
                    )
                }
            } else if (activeDashboardTab == "DISCOVERY") {
                item(key = "tab_discovery_brief") {
                    val activeProj = selectedProject ?: projects.firstOrNull() ?: com.example.remixstudio.data.model.CreativeProject()
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderDark, RoundedCornerShape(20.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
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
                                        border = BorderStroke(1.dp, TurquoisePrimary)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Explore, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = if (isPersian) "بریف دیسکاوری خلاق پروژه: ${activeProj.title}" else "Project Discovery Brief: ${activeProj.title}",
                                            color = TextPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isPersian) "ثبت کامل در فایرستور استودیو" else "Saved in Firestore DB",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Button(
                                    onClick = { showDiscoveryBriefModal = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary, contentColor = MidnightBlack),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isPersian) "ویرایش بریف" else "Edit Brief", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }

                            HorizontalDivider(color = BorderDark.copy(alpha = 0.6f))

                            val brief = activeProj.discoveryBrief
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = if (isPersian) "• برند / کارفرما: ${brief.clientName.ifBlank { "ایکس استودیو" }}" else "• Client / Brand: ${brief.clientName.ifBlank { "X Studio Enterprise" }}", color = TextPrimary, fontSize = 12.sp)
                                Text(text = if (isPersian) "• صنعت و حوزه: ${brief.brandIndustry.ifBlank { "فناوری و رسانه" }}" else "• Industry: ${brief.brandIndustry.ifBlank { "Media & AI Technology" }}", color = TextSecondary, fontSize = 12.sp)
                                Text(text = if (isPersian) "• مسئله و هدف اصلی: ${brief.coreBusinessProblem.ifBlank { activeProj.description }}" else "• Core Problem: ${brief.coreBusinessProblem.ifBlank { activeProj.description }}", color = TextPrimary, fontSize = 12.sp)
                                Text(text = if (isPersian) "• پرسونای مخاطبان: ${brief.targetAudiencePersona.ifBlank { "تصمیم‌گیرندگان دیجیتال" }}" else "• Target Persona: ${brief.targetAudiencePersona.ifBlank { "Digital decision makers" }}", color = TextSecondary, fontSize = 12.sp)
                                Text(text = if (isPersian) "• شاخص عملکرد اصلی (KPI): ${brief.primaryKpi}" else "• Primary KPI: ${brief.primaryKpi}", color = TurquoisePrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(text = if (isPersian) "• سطح بودجه: ${brief.budgetTier}" else "• Budget Tier: ${brief.budgetTier}", color = CopperSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            } else if (activeDashboardTab == "ACTIVITY") {
                item(key = "tab_activity_feed") {
                    ProjectActivityFeed(
                        isPersian = isPersian,
                        activities = projects.flatMap { it.activities }.sortedByDescending { it.timestamp },
                        onAddActivity = { act ->
                            val pid = (selectedProject ?: projects.firstOrNull())?.id
                            if (pid != null) {
                                viewModel.addActivityToProject(pid, act)
                            }
                        }
                    )
                }
            } else if (activeDashboardTab == "TASKS") {
                item(key = "tab_task_management") {
                    val activeProj = selectedProject ?: projects.firstOrNull() ?: com.example.remixstudio.data.model.CreativeProject()
                    ProjectTaskManagementModule(
                        project = activeProj,
                        isPersian = isPersian,
                        onAddTask = { task ->
                            viewModel.addTaskToProject(activeProj.id, task)
                        },
                        onUpdateTaskStatus = { tid, status ->
                            viewModel.updateTaskStatus(activeProj.id, tid, status)
                        },
                        onUpdateTaskHours = { tid, hrs ->
                            viewModel.updateTaskLoggedHours(activeProj.id, tid, hrs)
                        }
                    )
                }
            } else if (activeDashboardTab == "PROPOSAL") {
                item(key = "tab_gemini_proposal") {
                    GeminiProposalGeneratorView(
                        projects = projects,
                        selectedProject = selectedProject,
                        isPersian = isPersian,
                        onSaveProposalToProject = { pid, prop ->
                            viewModel.saveProposalToProject(pid, prop)
                        }
                    )
                }
            } else if (activeDashboardTab == "D3_CHARTS") {
                item(key = "tab_d3_analytics") {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        val activeProj = selectedProject ?: projects.firstOrNull() ?: com.example.remixstudio.data.model.CreativeProject()
                        ProductivityVisualizationDashboard(
                            project = activeProj,
                            isPersian = isPersian
                        )
                        D3SummaryDashboardCharts(
                            projects = projects,
                            isPersian = isPersian
                        )
                    }
                }
            } else {

            // 4. PROJECT STATUS DISTRIBUTION SUMMARY CARD (RECHARTS STYLE VISUALIZATION)
            item(key = "status_distribution_card") {
                ProjectStatusDistributionCard(
                    projects = projects,
                    isPersian = isPersian
                )
            }

            // CREATIVE INSIGHTS GEMINI AI PANEL
            item(key = "creative_insights_panel") {
                CreativeInsightsPanel(
                    projects = projects,
                    snackbarState = snackbarState,
                    isPersian = isPersian
                )
            }

            // PROJECT CATEGORY TABS FILTERING ROW
            item(key = "category_tabs_filter_row") {
                ProjectCategoryTabsFilterRow(
                    projects = projects,
                    selectedCategoryFilter = selectedCategoryFilter,
                    onSelectCategory = { selectedCategoryFilter = it },
                    isPersian = isPersian
                )
            }

            // 5. VIEW MODE SWITCHER & BATCH SELECT BAR
            item(key = "view_mode_and_batch_bar") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // View Mode Switcher
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = viewMode == "LIST",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewMode = "LIST"
                                },
                                label = { Text(if (isPersian) "📋 لیست" else "📋 List", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                            FilterChip(
                                selected = viewMode == "GANTT",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewMode = "GANTT"
                                },
                                label = { Text(if (isPersian) "📊 گانت" else "📊 Gantt", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                            FilterChip(
                                selected = viewMode == "SWIMLANES",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewMode = "SWIMLANES"
                                },
                                label = { Text(if (isPersian) "🏊 کانبان اولویت" else "🏊 Swimlanes", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                            FilterChip(
                                selected = viewMode == "CALENDAR",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewMode = "CALENDAR"
                                },
                                label = { Text(if (isPersian) "📅 تقویم" else "📅 Calendar", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                        }

                        // Batch Select Mode Toggle
                        FilterChip(
                            selected = isBatchSelectMode,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                isBatchSelectMode = !isBatchSelectMode
                                if (!isBatchSelectMode) selectedProjectIds = emptySet()
                            },
                            label = {
                                Text(
                                    text = if (isPersian) "☑️ انتخاب گروهی" else "☑️ Batch",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CopperSecondary,
                                selectedLabelColor = MidnightBlack,
                                containerColor = SurfaceDark,
                                labelColor = CopperSecondary
                            )
                        )
                    }

                    // Sticky Batch Select Control Bar
                    if (isBatchSelectMode) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            color = SurfaceDark,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = selectedProjectIds.size == sortedProjects.size && sortedProjects.isNotEmpty(),
                                        onCheckedChange = { isChecked ->
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedProjectIds = if (isChecked) sortedProjects.map { it.id }.toSet() else emptySet()
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = TurquoisePrimary)
                                    )
                                    Text(
                                        text = if (isPersian) "${selectedProjectIds.size} پروژه انتخاب شد" else "${selectedProjectIds.size} Selected",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Bulk Status Menu Trigger
                                    Box {
                                        Button(
                                            onClick = { showBulkStatusMenu = true },
                                            enabled = selectedProjectIds.isNotEmpty(),
                                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (isPersian) "تغییر وضعیت" else "Bulk Status", color = MidnightBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        DropdownMenu(
                                            expanded = showBulkStatusMenu,
                                            onDismissRequest = { showBulkStatusMenu = false },
                                            modifier = Modifier.background(SurfaceDark)
                                        ) {
                                            ProjectStatus.values().forEach { status ->
                                                DropdownMenuItem(
                                                    text = { Text(if (isPersian) status.labelFa else status.labelEn, color = TextPrimary, fontSize = 12.sp) },
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        selectedProjectIds.forEach { id ->
                                                            viewModel.updateProjectStatus(id, status, snackbarState)
                                                        }
                                                        showBulkStatusMenu = false
                                                        isBatchSelectMode = false
                                                        selectedProjectIds = emptySet()
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    // Bulk Archive Button
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.bulkArchiveProjects(selectedProjectIds.toList(), snackbarState)
                                            isBatchSelectMode = false
                                            selectedProjectIds = emptySet()
                                        },
                                        enabled = selectedProjectIds.isNotEmpty(),
                                        colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Archive, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isPersian) "آرشیو گروهی" else "Bulk Archive", color = MidnightBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Bulk Delete Button
                                    Button(
                                        onClick = { showBulkDeleteConfirmDialog = true },
                                        enabled = selectedProjectIds.isNotEmpty(),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isPersian) "حذف گروهی" else "Bulk Delete", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            isBatchSelectMode = false
                                            selectedProjectIds = emptySet()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Close Batch Mode", tint = TextMuted)
                                    }
                                }
                            }
                        }
                    }

                    // Status Filter Chips Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPersian) "فیلتر بر اساس وضعیت:" else "Filter by Status:",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = !showArchivedOnly && selectedStatusFilter == null,
                                onClick = {
                                    showArchivedOnly = false
                                    selectedStatusFilter = null
                                },
                                label = { Text(if (isPersian) "همه فعال‌ها" else "All Active", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                        item {
                            val archivedCount = remember(projects) { projects.count { it.status == ProjectStatus.ARCHIVED } }
                            FilterChip(
                                selected = showArchivedOnly,
                                onClick = {
                                    showArchivedOnly = !showArchivedOnly
                                    if (showArchivedOnly) selectedStatusFilter = null
                                },
                                label = {
                                    Text(
                                        text = if (isPersian) "🗄️ آرشیو شده ($archivedCount)" else "🗄️ Archived ($archivedCount)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF4CAF50),
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = Color(0xFF81C784)
                                )
                            )
                        }
                        items(ProjectStatus.values().filter { it != ProjectStatus.ARCHIVED }) { status ->
                            val isSelected = !showArchivedOnly && selectedStatusFilter == status
                            val animBgColor by animateColorAsState(
                                targetValue = if (isSelected) TurquoisePrimary else SurfaceDark,
                                animationSpec = tween(300, easing = FastOutSlowInEasing),
                                label = "StatusChipBg"
                            )
                            val animLabelColor by animateColorAsState(
                                targetValue = if (isSelected) MidnightBlack else TextPrimary,
                                animationSpec = tween(300),
                                label = "StatusChipLabel"
                            )
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    showArchivedOnly = false
                                    selectedStatusFilter = if (isSelected) null else status
                                },
                                label = { Text(if (isPersian) status.labelFa else status.labelEn, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = animBgColor,
                                    selectedLabelColor = animLabelColor,
                                    containerColor = animBgColor,
                                    labelColor = animLabelColor
                                )
                            )
                        }
                    }

                    // Category Tag Filter Chips (Draft, Design, Development, etc.)
                    Text(
                        text = if (isPersian) "فیلتر بر اساس دسته و برچسب (Tag):" else "Filter by Category Tag:",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    val availableCategoryTags = remember(projects) {
                        val presetTags = listOf("Draft", "Design", "Development")
                        val customTags = projects.flatMap { it.tags }
                        (presetTags + customTags).distinctBy { it.lowercase() }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedTagFilter == null,
                                onClick = { selectedTagFilter = null },
                                label = { Text(if (isPersian) "همه برچسب‌ها" else "All Tags", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                        items(availableCategoryTags) { tag ->
                            val isSelected = selectedTagFilter?.equals(tag, ignoreCase = true) == true
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedTagFilter = if (isSelected) null else tag },
                                label = {
                                    val faLabel = when (tag.lowercase()) {
                                        "draft" -> "پیش‌نویس (Draft)"
                                        "design" -> "طراحی (Design)"
                                        "development" -> "توسعه (Development)"
                                        else -> tag
                                    }
                                    Text(if (isPersian) faLabel else tag, fontSize = 11.sp)
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Tag,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = if (isSelected) MidnightBlack else TurquoisePrimary
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                    }

                    // Hub Filter Chips
                    Text(
                        text = if (isPersian) "فیلتر بر اساس هاب تخصصی:" else "Filter by Studio Hub:",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedHubFilter == null,
                                onClick = { selectedHubFilter = null },
                                label = { Text(if (isPersian) "همه هاب‌ها" else "All Hubs", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                        items(StudioHub.values()) { hub ->
                            val isSelected = selectedHubFilter == hub
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedHubFilter = if (isSelected) null else hub },
                                label = { Text(if (isPersian) hub.titleFa else hub.titleEn, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                    }
                }
            }

            // 6. PROJECT CARDS OR MILESTONE TIMELINE VIEW
            if (isLoading && sortedProjects.isEmpty()) {
                item(key = "loading_skeletons") {
                    ProjectListSkeletonLoader(isPersian = isPersian)
                }
            } else if (sortedProjects.isEmpty() && !isLoading) {
                item(key = "empty_state") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        color = SurfaceDark,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, BorderDark)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_projects_1786643698648),
                                contentDescription = "No projects illustration",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = if (isPersian) "هنوز پروژه‌ای در داشبورد ثبت نشده است" else "No Projects in Your Dashboard Yet",
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (isPersian) "اولین پروژه خلاقانه خود را ایجاد کنید تا در پایگاه داده ابری Firestore همگام‌سازی شود." else "Create your first creative project to sync across Firestore and collaborate in real-time.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 6.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { showCreateDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isPersian) "ایجاد اولین پروژه" else "Create First Project", color = MidnightBlack, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }

                                if (searchQuery.isNotEmpty() || selectedHubFilter != null || selectedStatusFilter != null) {
                                    OutlinedButton(
                                        onClick = {
                                            searchQuery = ""
                                            selectedHubFilter = null
                                            selectedStatusFilter = null
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, BorderDark)
                                    ) {
                                        Text(if (isPersian) "پاک کردن فیلترها" else "Reset Filters", color = TextPrimary, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (viewMode == "GANTT") {
                // Gantt-style Horizontal Timeline View
                item(key = "gantt_timeline_section") {
                    GanttTimelineView(
                        projects = sortedProjects,
                        isPersian = isPersian,
                        onOpenProject = { project ->
                            viewModel.selectProject(project)
                            onOpenProject(project)
                        }
                    )
                }
            } else if (viewMode == "SWIMLANES") {
                // Priority Swimlanes Kanban Board View
                item(key = "priority_swimlanes_section") {
                    PrioritySwimlanesView(
                        projects = sortedProjects,
                        viewModel = viewModel,
                        snackbarState = snackbarState,
                        isPersian = isPersian,
                        onOpenProject = { project ->
                            viewModel.selectProject(project)
                            onOpenProject(project)
                        }
                    )
                }
            } else if (viewMode == "CALENDAR") {
                // Calendar-based View for Projects Synced with Firestore
                item(key = "calendar_view_section") {
                    ProjectCalendarView(
                        projects = sortedProjects,
                        viewModel = viewModel,
                        snackbarState = snackbarState,
                        isPersian = isPersian,
                        onOpenProject = { project ->
                            viewModel.selectProject(project)
                            onOpenProject(project)
                        }
                    )
                }
            } else {
                // List Cards with Swipe-To-Dismiss Gestures and Animated Entry/Exit Transitions
                items(sortedProjects, key = { project -> project.id }) { project ->
                    val isItemSelected = selectedProjectIds.contains(project.id)

                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(animationSpec = tween(300)) + expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                        exit = fadeOut(animationSpec = tween(200)) + shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                        modifier = Modifier.animateItemPlacement(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isBatchSelectMode) {
                                Checkbox(
                                    checked = isItemSelected,
                                    onCheckedChange = { isChecked ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedProjectIds = if (isChecked) {
                                            selectedProjectIds + project.id
                                        } else {
                                            selectedProjectIds - project.id
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = TurquoisePrimary)
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                ProjectCard(
                                    project = project,
                                    isPersian = isPersian,
                                    isBulkSelectionMode = isBatchSelectMode,
                                    isSelected = isItemSelected,
                                    onEdit = {
                                        viewModel.selectProject(project)
                                        onOpenProject(project)
                                    },
                                    onToggleSelect = {
                                        selectedProjectIds = if (isItemSelected) selectedProjectIds - project.id else selectedProjectIds + project.id
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        isBatchSelectMode = true
                                        selectedProjectIds = selectedProjectIds + project.id
                                    },
                                    onClick = {
                                        if (isBatchSelectMode) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedProjectIds = if (isItemSelected) selectedProjectIds - project.id else selectedProjectIds + project.id
                                        } else {
                                            viewModel.selectProject(project)
                                            onOpenProject(project)
                                        }
                                    },
                                    onDelete = { viewModel.deleteProject(project.id, snackbarState) },
                                    onToggleStar = { viewModel.toggleStarProject(project.id) },
                                    onArchive = {
                                        viewModel.toggleArchiveProject(project.id, snackbarState)
                                    },
                                    onUpdateStatus = { newStatus ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.updateProjectStatus(project.id, newStatus, snackbarState)
                                    },
                                    onAddCollaborator = {
                                        projectForCollaborators = project
                                    },
                                    onAddQuickNote = {
                                        quickNoteSelectedProject = project
                                        showQuickNotesSheet = true
                                    },
                                    onGenerateIcon = {
                                        iconGeneratorTargetProject = project
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

        // Bulk Delete Confirmation Modal Dialog
        if (showBulkDeleteConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showBulkDeleteConfirmDialog = false },
                containerColor = SurfaceDark,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFEF5350))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "تأیید حذف گروهی" else "Confirm Bulk Delete",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                },
                text = {
                    Text(
                        text = if (isPersian) "آیا از حذف ${selectedProjectIds.size} پروژه انتخاب شده اطمینان دارید؟ این عمل غیرقابل بازگشت است." else "Are you sure you want to delete ${selectedProjectIds.size} selected projects? This action cannot be undone.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedProjectIds.forEach { id ->
                                viewModel.deleteProject(id, snackbarState)
                            }
                            showBulkDeleteConfirmDialog = false
                            isBatchSelectMode = false
                            selectedProjectIds = emptySet()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                    ) {
                        Text(if (isPersian) "حذف نهایی" else "Delete All", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBulkDeleteConfirmDialog = false }) {
                        Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                    }
                }
            )
        }

        // New Project Dialog Modal
        if (showCreateDialog) {
            CreateProjectModalDialog(
                isPersian = isPersian,
                onDismiss = { showCreateDialog = false },
                onCreateProject = { title, description, hub, deadline, category, tags ->
                    viewModel.createCustomProject(title, description, hub, deadline, category, tags, snackbarState)
                    showCreateDialog = false
                }
            )
        }

        // JSON Metadata Export Dialog Modal
        if (showJsonExportDialog) {
            val jsonText = remember(projects) {
                val sb = StringBuilder("[\n")
                projects.forEachIndexed { index, p ->
                    sb.append("  {\n")
                    sb.append("    \"id\": \"${p.id}\",\n")
                    sb.append("    \"title\": \"${p.title.replace("\"", "\\\"")}\",\n")
                    sb.append("    \"description\": \"${p.description.replace("\"", "\\\"")}\",\n")
                    sb.append("    \"status\": \"${p.status.name}\",\n")
                    sb.append("    \"hub\": \"${p.hub.name}\",\n")
                    sb.append("    \"tags\": [${p.tags.joinToString(", ") { "\"$it\"" }}]\n")
                    sb.append("  }${if (index < projects.size - 1) "," else ""}\n")
                }
                sb.append("]")
                sb.toString()
            }

            AlertDialog(
                onDismissRequest = { showJsonExportDialog = false },
                containerColor = SurfaceDark,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = TurquoisePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "خروجی JSON متادیتای پروژه‌ها" else "Export Projects JSON Metadata",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Column {
                        Text(
                            text = if (isPersian) "متادیتای ${projects.size} پروژه جهت پشتیبان‌گیری و تحلیل برون‌سازمانی:" else "Metadata of ${projects.size} projects formatted for backup & external analysis:",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            color = MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Text(
                                text = jsonText,
                                color = TurquoisePrimary,
                                fontSize = 11.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .verticalScroll(rememberScrollState())
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(jsonText))
                            snackbarState.showSnackbar(
                                messageEn = "JSON metadata copied to clipboard.",
                                messageFa = "متادیتای JSON در حافظه کپی شد.",
                                isSuccess = true
                            )
                            showJsonExportDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                    ) {
                        Text(if (isPersian) "کپی در حافظه" else "Copy JSON", color = MidnightBlack, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showJsonExportDialog = false }) {
                        Text(if (isPersian) "انصراف" else "Close", color = TextMuted)
                    }
                }
            )
        }

        // Local Notifications Modal Dialog
        if (showNotificationsDialog) {
            AlertDialog(
                onDismissRequest = { showNotificationsDialog = false },
                containerColor = SurfaceDark,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = TurquoisePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "اعلان‌های سیستم پروژه‌ها" else "Project System Alerts",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (activeNotifications.isEmpty()) {
                            Text(
                                text = if (isPersian) "هیچ اعلان جدیدی وجود ندارد." else "No pending project notifications.",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        } else {
                            activeNotifications.forEach { alertText ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MidnightBlack,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BorderDark)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Info, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(text = alertText, color = TextPrimary, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showNotificationsDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                    ) {
                        Text(if (isPersian) "متوجه شدم" else "Acknowledge", color = MidnightBlack, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Voice Command Assistant & Knowledge Base Modal Dialog
        if (showVoiceAssistant) {
            VoiceCommandModalDialog(
                isPersian = isPersian,
                onDismiss = { showVoiceAssistant = false },
                onVoiceQueryRecognized = { query -> searchQuery = query },
                onOpenScratchpad = { showScratchpad = true },
                onOpenCalendar = { viewMode = "CALENDAR" },
                onOpenExportPdf = { showPdfExportDialog = true },
                onOpenInsights = { }
            )
        }

        // Printable PDF Report & Creative Snapshot Export Modal
        if (showPdfExportDialog) {
            ProjectPdfExportModalDialog(
                projects = projects,
                snackbarState = snackbarState,
                isPersian = isPersian,
                onDismiss = { showPdfExportDialog = false }
            )
        }

        // Gemini AI Interactive Scratchpad Modal
        if (showScratchpad) {
            CreativeAiScratchpadModal(
                viewModel = viewModel,
                snackbarState = snackbarState,
                isPersian = isPersian,
                onDismiss = { showScratchpad = false },
                onProjectCreated = { newProj -> onOpenProject(newProj) }
            )
        }

        // Curated AI Prompt Library Modal
        if (showPromptLibrary) {
            AiPromptLibraryModal(
                viewModel = viewModel,
                snackbarState = snackbarState,
                isPersian = isPersian,
                onDismiss = { showPromptLibrary = false },
                onSelectPromptForBrief = { prompt ->
                    showScratchpad = true
                }
            )
        }

        // Project Discovery Brief Guided Wizard Modal
        if (showDiscoveryBriefModal) {
            ProjectDiscoveryBriefModal(
                viewModel = viewModel,
                project = selectedProject ?: projects.firstOrNull(),
                isPersian = isPersian,
                onDismiss = { showDiscoveryBriefModal = false },
                onBriefSaved = { savedProject ->
                    viewModel.fetchProjects()
                }
            )
        }

        // Floating Action Buttons for Creating New Project Document & Quick Notes
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmallFloatingActionButton(
                onClick = {
                    quickNoteSelectedProject = selectedProject ?: projects.firstOrNull()
                    showQuickNotesSheet = true
                },
                containerColor = SurfaceDark,
                contentColor = TurquoisePrimary,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.EditNote,
                    contentDescription = "Quick Notes"
                )
            }

            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = TurquoisePrimary,
                contentColor = MidnightBlack,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("create_project_fab"),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create New Project"
                    )
                },
                text = {
                    Text(
                        text = if (isPersian) "پروژه جدید" else "New Project",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            )
        }

        // Quick Notes Bottom Sheet Modal
        if (showQuickNotesSheet) {
            QuickNotesBottomSheetModal(
                projects = projects,
                selectedProject = quickNoteSelectedProject ?: selectedProject,
                isPersian = isPersian,
                onDismiss = { showQuickNotesSheet = false },
                onSaveNote = { projId, noteText, tag ->
                    viewModel.addQuickNoteToProject(projId, noteText, tag, snackbarState)
                }
            )
        }

        // Access Control / Collaborators Modal Dialog
        projectForCollaborators?.let { proj ->
            AccessControlDialog(
                project = proj,
                isPersian = isPersian,
                onDismiss = { projectForCollaborators = null },
                onAddMember = { email, name, role ->
                    viewModel.addCollaboratorByEmail(proj.id, email, name, role, snackbarState)
                },
                onRemoveMember = { email ->
                    viewModel.removeCollaboratorByEmail(proj.id, email, snackbarState)
                }
            )
        }

        // Project AI Icon Generator Modal
        iconGeneratorTargetProject?.let { proj ->
            ProjectIconGeneratorModal(
                project = proj,
                viewModel = viewModel,
                snackbarState = snackbarState,
                isPersian = isPersian,
                onDismiss = { iconGeneratorTargetProject = null }
            )
        }
    }
}

/**
 * Project Milestone Timeline Card Visualization Composable
 */
@Composable
fun ProjectMilestoneTimelineCard(
    project: CreativeProject,
    isPersian: Boolean,
    onOpen: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() },
        color = SurfaceDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timeline,
                        contentDescription = null,
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = project.title,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = when (project.status) {
                        ProjectStatus.COMPLETED -> Color(0xFF00E676).copy(alpha = 0.2f)
                        ProjectStatus.IN_PROGRESS -> TurquoiseContainer
                        else -> Color(0xFFFFB703).copy(alpha = 0.2f)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isPersian) project.status.labelFa else project.status.labelEn,
                        color = when (project.status) {
                            ProjectStatus.COMPLETED -> Color(0xFF00E676)
                            ProjectStatus.IN_PROGRESS -> TurquoisePrimary
                            else -> Color(0xFFFFB703)
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = project.description,
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Milestone Steps Line
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MilestoneDot(label = if (isPersian) "ایجاد" else "Initiated", isReached = true)
                MilestoneConnector(isReached = project.status != ProjectStatus.DRAFT)
                MilestoneDot(label = if (isPersian) "اجرا" else "In Progress", isReached = project.status == ProjectStatus.IN_PROGRESS || project.status == ProjectStatus.REMIXED || project.status == ProjectStatus.COMPLETED)
                MilestoneConnector(isReached = project.status == ProjectStatus.COMPLETED)
                MilestoneDot(label = if (isPersian) "تحویل" else "Completed", isReached = project.status == ProjectStatus.COMPLETED)
            }
        }
    }
}

@Composable
private fun MilestoneDot(label: String, isReached: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(if (isReached) TurquoisePrimary else BorderDark)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = if (isReached) TextPrimary else TextMuted, fontSize = 10.sp)
    }
}

@Composable
private fun RowScope.MilestoneConnector(isReached: Boolean) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(2.dp)
            .background(if (isReached) TurquoisePrimary else BorderDark)
            .padding(horizontal = 4.dp)
    )
}

/**
 * Project Category & Status Summary View Card (Recharts-inspired visualization)
 * Visualizes distribution of project categories (Draft, Design, Development, etc.) and lifecycle statuses.
 */
@Composable
fun ProjectStatusDistributionCard(
    projects: List<CreativeProject>,
    isPersian: Boolean
) {
    val totalProjects = projects.size.coerceAtLeast(1)

    // 1. Calculate Category Tag Counts & Percentages
    val categoryCounts = remember(projects) {
        val presetCategories = listOf("Draft", "Design", "Development")
        val map = mutableMapOf<String, Int>()
        presetCategories.forEach { map[it] = 0 }

        projects.forEach { proj ->
            proj.tags.forEach { tag ->
                val key = presetCategories.firstOrNull { it.equals(tag, ignoreCase = true) }
                    ?: tag.replaceFirstChar { char -> char.uppercase() }
                map[key] = (map[key] ?: 0) + 1
            }
            if (proj.tags.isEmpty()) {
                val fallbackCat = if (proj.status == ProjectStatus.DRAFT) "Draft" else "Design"
                map[fallbackCat] = (map[fallbackCat] ?: 0) + 1
            }
        }
        map.filter { it.value > 0 }
    }

    // 2. Calculate Status Counts
    val draftCount = projects.count { it.status == ProjectStatus.DRAFT }
    val inProgressCount = projects.count { it.status == ProjectStatus.IN_PROGRESS }
    val completedCount = projects.count { it.status == ProjectStatus.COMPLETED }
    val remixedCount = projects.count { it.status == ProjectStatus.REMIXED }
    val publishedCount = projects.count { it.status == ProjectStatus.PUBLISHED }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceDark,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Analytics Summary",
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "نمای خلاصه دسته‌بندی و وضعیت پروژه‌ها" else "Category & Status Summary Analytics",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (isPersian) "کل پروژه‌ها: ${projects.size}" else "Total: ${projects.size}",
                        color = TurquoisePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Divider(color = BorderDark, thickness = 1.dp)

            // CATEGORY TAG DISTRIBUTION CHART (Recharts Style Bar Visualizer)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "توزیع برچسب و دسته‌بندی پروژه‌ها (Categories):" else "Category Tag Distribution:",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isPersian) "${categoryCounts.size} دسته فعال" else "${categoryCounts.size} Active Tags",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }

                // Multi-Segment Visual Stacked Bar Chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(BorderDark)
                ) {
                    val categoryPalette = listOf(
                        TurquoisePrimary,
                        CopperSecondary,
                        Color(0xFF388E3C),
                        Color(0xFF8E24AA),
                        Color(0xFFE65100),
                        Color(0xFF0288D1)
                    )

                    var paletteIdx = 0
                    val grandCategoryTotal = categoryCounts.values.sum().coerceAtLeast(1)

                    categoryCounts.forEach { (_, count) ->
                        val weight = count.toFloat() / grandCategoryTotal
                        val color = categoryPalette[paletteIdx % categoryPalette.size]
                        paletteIdx++

                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(weight.coerceAtLeast(0.01f))
                                .background(color)
                        )
                    }
                }

                // Category Legends Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val categoryPalette = listOf(
                        TurquoisePrimary,
                        CopperSecondary,
                        Color(0xFF388E3C),
                        Color(0xFF8E24AA),
                        Color(0xFFE65100),
                        Color(0xFF0288D1)
                    )
                    var paletteIdx = 0
                    val grandCategoryTotal = categoryCounts.values.sum().coerceAtLeast(1)

                    categoryCounts.forEach { (catName, count) ->
                        val pct = (count * 100) / grandCategoryTotal
                        val color = categoryPalette[paletteIdx % categoryPalette.size]
                        paletteIdx++

                        val catFaLabel = when (catName.lowercase()) {
                            "draft" -> "پیش‌نویس"
                            "design" -> "طراحی"
                            "development" -> "توسعه"
                            else -> catName
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${if (isPersian) catFaLabel else catName}: $count ($pct%)",
                                color = TextPrimary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // STATUS DISTRIBUTION CHART
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isPersian) "توزیع وضعیت چرخه حیات (Project Statuses):" else "Lifecycle Status Distribution:",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                // Stacked Distribution Bar Chart (Recharts equivalent)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(BorderDark)
                ) {
                    if (draftCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(draftCount.toFloat())
                                .fillMaxHeight()
                                .background(Color(0xFFFFB703))
                        )
                    }
                    if (inProgressCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(inProgressCount.toFloat())
                                .fillMaxHeight()
                                .background(TurquoisePrimary)
                        )
                    }
                    if (completedCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(completedCount.toFloat())
                                .fillMaxHeight()
                                .background(Color(0xFF00E676))
                        )
                    }
                    if (remixedCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(remixedCount.toFloat())
                                .fillMaxHeight()
                                .background(CopperSecondary)
                        )
                    }
                    if (publishedCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(publishedCount.toFloat())
                                .fillMaxHeight()
                                .background(Color(0xFF00E5FF))
                        )
                    }
                }

                // Legend Items Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusMetricBadge(
                        label = if (isPersian) "پیش‌نویس" else "Draft",
                        count = draftCount,
                        total = totalProjects,
                        color = Color(0xFFFFB703)
                    )
                    StatusMetricBadge(
                        label = if (isPersian) "در اجرا" else "Active",
                        count = inProgressCount,
                        total = totalProjects,
                        color = TurquoisePrimary
                    )
                    StatusMetricBadge(
                        label = if (isPersian) "تکمیل" else "Completed",
                        count = completedCount,
                        total = totalProjects,
                        color = Color(0xFF00E676)
                    )
                    StatusMetricBadge(
                        label = if (isPersian) "ریمیکس" else "Remixed",
                        count = remixedCount,
                        total = totalProjects,
                        color = CopperSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusMetricBadge(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    val pct = if (total > 0 && count > 0) (count * 100 / total) else 0
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(text = label, color = TextMuted, fontSize = 10.sp)
            Text(text = "$count ($pct%)", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GanttTimelineView(
    projects: List<CreativeProject>,
    isPersian: Boolean,
    onOpenProject: (CreativeProject) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        color = SurfaceDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Gantt Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timeline, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "تایم‌لاین گانت مراحل پروژه (X OS Lifecycle)" else "Gantt Timeline Project Lifecycle",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Surface(
                    color = MidnightBlack,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Text(
                        text = if (isPersian) "${projects.size} پروژه" else "${projects.size} Projects",
                        color = TextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stage Labels Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightBlack, RoundedCornerShape(8.dp))
                    .padding(vertical = 6.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(if (isPersian) "کشف (Discovery)" else "Discovery", color = TurquoisePrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(if (isPersian) "استراتژی (Strategy)" else "Strategy", color = CopperSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(if (isPersian) "تولید (Production)" else "Production", color = Color(0xFFAB47BC), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(if (isPersian) "ارزیابی و تحویل (QA)" else "QA & Output", color = Color(0xFF66BB6A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (projects.isEmpty()) {
                Text(
                    text = if (isPersian) "هیچ پروژه‌ای جهت نمایش در تایم‌لاین وجود ندارد." else "No projects available for Gantt view.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                projects.forEach { project ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenProject(project)
                            },
                        colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderDark)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = TurquoiseContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = project.hub.titleEn.take(12),
                                            color = TurquoisePrimary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = project.title,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "🎯 ${project.deadline}",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Gantt Bar Visualizer (4 Stages)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(SurfaceDark),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                val progress = project.completionProgress.coerceIn(0, 100)
                                val stage1Active = progress >= 10
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(if (stage1Active) TurquoisePrimary else BorderDark)
                                )
                                val stage2Active = progress >= 35
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(if (stage2Active) CopperSecondary else BorderDark)
                                )
                                val stage3Active = progress >= 65
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(if (stage3Active) Color(0xFFAB47BC) else BorderDark)
                                )
                                val stage4Active = progress >= 90
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(if (stage4Active) Color(0xFF66BB6A) else BorderDark)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isPersian) "پیشرفت: ${project.completionProgress}% | وضعیت: ${project.status.labelFa}" else "Progress: ${project.completionProgress}% | Status: ${project.status.labelEn}",
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = if (isPersian) "سلامت: ${project.healthScore}%" else "Health: ${project.healthScore}%",
                                    color = if (project.healthScore >= 80) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrioritySwimlanesView(
    projects: List<CreativeProject>,
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onOpenProject: (CreativeProject) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    val highPriorityProjects = remember(projects) {
        projects.filter { p ->
            p.tags.any { it.lowercase().contains("high") || it.lowercase().contains("urgent") } ||
                    p.tasks.any { it.priority == TaskPriority.HIGH } ||
                    p.healthScore < 85
        }
    }
    val lowPriorityProjects = remember(projects) {
        projects.filter { p ->
            p.tags.any { it.lowercase().contains("low") || it.lowercase().contains("backlog") }
        }
    }
    val mediumPriorityProjects = remember(projects) {
        projects.filter { p -> !highPriorityProjects.contains(p) && !lowPriorityProjects.contains(p) }
    }

    val swimlanes = listOf(
        Triple(if (isPersian) "🔥 اولویت بالا (High Priority)" else "🔥 High Priority", Color(0xFFFF5252), highPriorityProjects),
        Triple(if (isPersian) "⚡ اولویت متوسط (Medium Priority)" else "⚡ Medium Priority", Color(0xFFFFB74D), mediumPriorityProjects),
        Triple(if (isPersian) "🌿 اولویت معمولی (Low Priority)" else "🌿 Low Priority", Color(0xFF66BB6A), lowPriorityProjects)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        swimlanes.forEach { (swimlaneTitle, swimlaneColor, laneProjects) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceDark,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, swimlaneColor.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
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
                                    .background(swimlaneColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = swimlaneTitle,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Surface(
                            color = MidnightBlack,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Text(
                                text = "${laneProjects.size} ${if (isPersian) "پروژه" else "Projects"}",
                                color = swimlaneColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (laneProjects.isEmpty()) {
                        Text(
                            text = if (isPersian) "هیچ پروژه‌ای در این سطح اولویت قرار ندارد." else "No projects in this priority swimlane.",
                            color = TextMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(laneProjects, key = { it.id }) { project ->
                                Card(
                                    modifier = Modifier
                                        .width(220.dp)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenProject(project)
                                        },
                                    colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, BorderDark)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = project.title,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = project.description,
                                            color = TextMuted,
                                            fontSize = 11.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = TurquoiseContainer,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = if (isPersian) project.status.labelFa else project.status.labelEn,
                                                    color = TurquoisePrimary,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    val nextStatus = when (project.status) {
                                                        ProjectStatus.DRAFT -> ProjectStatus.IN_PROGRESS
                                                        ProjectStatus.IN_PROGRESS -> ProjectStatus.COMPLETED
                                                        else -> ProjectStatus.DRAFT
                                                    }
                                                    viewModel.updateProjectStatus(project.id, nextStatus, snackbarState)
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.ArrowForward,
                                                    contentDescription = "Advance Status",
                                                    tint = TurquoisePrimary,
                                                    modifier = Modifier.size(14.dp)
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
}

/**
 * Summary card at the top of the Project Dashboard displaying total active vs. completed projects
 * with a clean, animated visual ratio indicator and interactive filtering actions.
 */
@Composable
fun ProjectActiveVsCompletedSummaryCard(
    projects: List<CreativeProject>,
    isPersian: Boolean,
    selectedStatusFilter: ProjectStatus?,
    onFilterActive: () -> Unit,
    onFilterCompleted: () -> Unit,
    onClearFilter: () -> Unit
) {
    val totalCount = projects.size
    val activeCount = remember(projects) {
        projects.count { it.status == ProjectStatus.IN_PROGRESS || it.status == ProjectStatus.DRAFT || it.status == ProjectStatus.REMIXED || it.status == ProjectStatus.PUBLISHED }
    }
    val completedCount = remember(projects) {
        projects.count { it.status == ProjectStatus.COMPLETED || it.status == ProjectStatus.ARCHIVED }
    }

    val activePct = if (totalCount > 0) ((activeCount.toFloat() / totalCount.toFloat()) * 100).toInt() else 0
    val completedPct = if (totalCount > 0) ((completedCount.toFloat() / totalCount.toFloat()) * 100).toInt() else 0

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceDark,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with status indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(36.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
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
                            text = if (isPersian) "خلاصه وضعیت پروژه‌ها (Active vs. Completed)" else "Project Summary (Active vs. Completed)",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "مجموع $totalCount پروژه در فایرستور استودیو" else "$totalCount total creative projects in workspace",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                if (selectedStatusFilter != null) {
                    TextButton(
                        onClick = onClearFilter,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isPersian) "نمایش همه" else "Reset Filter",
                            color = TurquoisePrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Visual Segmented Ratio Bar Indicator
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MidnightBlack)
                ) {
                    if (activeCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(activeCount.toFloat())
                                .fillMaxHeight()
                                .background(TurquoisePrimary)
                        )
                    }
                    if (completedCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(completedCount.toFloat())
                                .fillMaxHeight()
                                .background(Color(0xFF00E676))
                        )
                    }
                    if (totalCount == 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(BorderDark)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TurquoisePrimary))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "⚡ فعال: $activeCount ($activePct%)" else "⚡ Active: $activeCount ($activePct%)",
                            color = TurquoisePrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF00E676)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "✅ تکمیل: $completedCount ($completedPct%)" else "✅ Completed: $completedCount ($completedPct%)",
                            color = Color(0xFF00E676),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Quick Interactive Filter Metric Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Active Card
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onFilterActive() },
                    color = if (selectedStatusFilter == ProjectStatus.IN_PROGRESS) TurquoisePrimary.copy(alpha = 0.15f) else MidnightBlack,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (selectedStatusFilter == ProjectStatus.IN_PROGRESS) TurquoisePrimary else BorderDark
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isPersian) "پروژه‌های در حال اجرا" else "Active Projects",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "$activeCount",
                                color = TurquoisePrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Completed Card
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onFilterCompleted() },
                    color = if (selectedStatusFilter == ProjectStatus.COMPLETED) Color(0xFF00E676).copy(alpha = 0.15f) else MidnightBlack,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (selectedStatusFilter == ProjectStatus.COMPLETED) Color(0xFF00E676) else BorderDark
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isPersian) "پروژه‌های پایان‌یافته" else "Completed",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "$completedCount",
                                color = Color(0xFF00E676),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF00E676),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tab-based category filtering system for categorizing creative projects in the dashboard.
 */
@Composable
fun ProjectCategoryTabsFilterRow(
    projects: List<CreativeProject>,
    selectedCategoryFilter: String?,
    onSelectCategory: (String?) -> Unit,
    isPersian: Boolean
) {
    val predefinedCategories = listOf(
        Pair("Branding & Strategy", if (isPersian) "استراتژی و برند" else "Branding & Strategy"),
        Pair("UI/UX App", if (isPersian) "طراحی رابط و اپ" else "UI/UX App"),
        Pair("AI Video & Film", if (isPersian) "ویدیو و فیلم AI" else "AI Video & Film"),
        Pair("Campaign & Marketing", if (isPersian) "کمپین و مارکتینگ" else "Campaign & Marketing"),
        Pair("Web & SaaS", if (isPersian) "وب و SaaS" else "Web & SaaS"),
        Pair("Digital Architecture", if (isPersian) "معماری دیجیتال" else "Digital Architecture")
    )

    val allCategories = remember(projects, isPersian) {
        val customCats = projects.mapNotNull { it.category.takeIf { c -> c.isNotBlank() } }
        val list = mutableListOf<Pair<String?, String>>()
        list.add(Pair(null, if (isPersian) "همه دسته‌ها" else "All Categories"))
        predefinedCategories.forEach { pair ->
            list.add(Pair(pair.first, pair.second))
        }
        customCats.distinct().forEach { cat ->
            if (predefinedCategories.none { it.first.equals(cat, ignoreCase = true) }) {
                list.add(Pair(cat, cat))
            }
        }
        list
    }

    val selectedIndex = allCategories.indexOfFirst {
        if (selectedCategoryFilter == null) it.first == null
        else it.first?.equals(selectedCategoryFilter, ignoreCase = true) == true
    }.coerceAtLeast(0)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = if (isPersian) "دسته‌بندی موضوعی پروژه‌ها (Category Tabs):" else "Project Categories (Tab Filter):",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )

        ScrollableTabRow(
            selectedTabIndex = selectedIndex,
            containerColor = SurfaceDark,
            contentColor = TurquoisePrimary,
            edgePadding = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
        ) {
            allCategories.forEachIndexed { index, pair ->
                val (catKey, catLabel) = pair
                val isSelected = selectedIndex == index
                val count = remember(projects, catKey) {
                    if (catKey == null) projects.size
                    else projects.count {
                        it.category.equals(catKey, ignoreCase = true) ||
                        (catKey.equals("Branding & Strategy", ignoreCase = true) && (it.category.contains("Brand", ignoreCase = true) || it.hub == StudioHub.X_CREATIVE)) ||
                        (catKey.equals("UI/UX App", ignoreCase = true) && (it.category.contains("UI", ignoreCase = true) || it.category.contains("App", ignoreCase = true) || it.hub == StudioHub.X_DIGITAL)) ||
                        (catKey.equals("AI Video & Film", ignoreCase = true) && (it.category.contains("Video", ignoreCase = true) || it.category.contains("Film", ignoreCase = true) || it.hub == StudioHub.X_PRODUCTION)) ||
                        (catKey.equals("Campaign & Marketing", ignoreCase = true) && (it.category.contains("Campaign", ignoreCase = true) || it.category.contains("Marketing", ignoreCase = true) || it.hub == StudioHub.X_ADVERTISING)) ||
                        (catKey.equals("Web & SaaS", ignoreCase = true) && (it.category.contains("Web", ignoreCase = true) || it.category.contains("SaaS", ignoreCase = true))) ||
                        (catKey.equals("Digital Architecture", ignoreCase = true) && (it.category.contains("Architecture", ignoreCase = true) || it.hub == StudioHub.X_ARCHITECTURY))
                    }
                }

                Tab(
                    selected = isSelected,
                    onClick = { onSelectCategory(catKey) },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = catLabel,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) TurquoisePrimary else TextMuted
                            )
                            if (count > 0) {
                                Surface(
                                    color = if (isSelected) TurquoisePrimary.copy(alpha = 0.2f) else MidnightBlack,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "$count",
                                        color = if (isSelected) TurquoisePrimary else TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}


