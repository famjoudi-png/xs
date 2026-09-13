package com.example.remixstudio.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.components.*
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel

enum class DashboardStatusFilter(val labelEn: String, val labelFa: String) {
    ALL("All", "همه"),
    ACTIVE("Active", "در حال اجرا"),
    COMPLETED("Completed", "تکمیل شده"),
    ON_HOLD("On-Hold", "پیش‌نویس / معلق")
}

enum class DashboardSortOption(val labelEn: String, val labelFa: String) {
    CREATED_DATE("Created Date", "تاریخ ایجاد"),
    TITLE("Alphabetical", "الفبایی"),
    HEALTH("Health Score", "شاخص سلامت"),
    PROGRESS("Completion", "میزان پیشرفت")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioHomeScreen(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    val projects by viewModel.projects.collectAsState()
    val userProfile by viewModel.currentUser.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var selectedHubFilter by remember { mutableStateOf<StudioHub?>(null) }
    var selectedStatusFilter by remember { mutableStateOf(DashboardStatusFilter.ALL) }
    var selectedSortOption by remember { mutableStateOf(DashboardSortOption.CREATED_DATE) }
    var selectedTagFilter by remember { mutableStateOf<String?>(null) }
    var showStarredOnly by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Bulk selection mode states
    var isBulkMode by remember { mutableStateOf(false) }
    var selectedProjectIds by remember { mutableStateOf(setOf<String>()) }
    var showSummaryDialog by remember { mutableStateOf(false) }
    var showBulkTagDialog by remember { mutableStateOf(false) }
    var showBulkDeleteDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    var showAssetOrganizerModal by remember { mutableStateOf(false) }
    var showTemplatePickerDialog by remember { mutableStateOf(false) }
    var showRemindersSheet by remember { mutableStateOf(false) }
    var showAccessControlDialog by remember { mutableStateOf(false) }
    var projectForAccessControl by remember { mutableStateOf<CreativeProject?>(null) }
    var projectForClientDeliverable by remember { mutableStateOf<CreativeProject?>(null) }
    var selectedDashboardTab by remember { mutableIntStateOf(0) } // Default to Projects Dashboard
    var showTopBarOverflowMenu by remember { mutableStateOf(false) }

    val clipboardManager = LocalClipboardManager.current
    val context = androidx.compose.ui.platform.LocalContext.current

    // Fetch user projects from Firestore on initial display or profile update
    LaunchedEffect(userProfile?.uid) {
        viewModel.fetchProjects()
    }

    val allProjectTags = remember(projects) {
        projects.flatMap { it.tags }.distinct()
    }

    val filteredProjects = projects.filter { proj ->
        val matchHub = selectedHubFilter == null || proj.hub == selectedHubFilter
        val matchSearch = searchQuery.isBlank() ||
                proj.title.contains(searchQuery, ignoreCase = true) ||
                proj.description.contains(searchQuery, ignoreCase = true) ||
                proj.tags.any { it.contains(searchQuery, ignoreCase = true) }
        val matchStatus = when (selectedStatusFilter) {
            DashboardStatusFilter.ALL -> true
            DashboardStatusFilter.ACTIVE -> proj.status == ProjectStatus.IN_PROGRESS || proj.status == ProjectStatus.REMIXED
            DashboardStatusFilter.COMPLETED -> proj.status == ProjectStatus.PUBLISHED
            DashboardStatusFilter.ON_HOLD -> proj.status == ProjectStatus.DRAFT
        }
        val matchTag = selectedTagFilter == null || proj.tags.contains(selectedTagFilter)
        val matchStar = !showStarredOnly || proj.isStarred

        matchHub && matchSearch && matchStatus && matchTag && matchStar
    }.sortedWith { a, b ->
        when (selectedSortOption) {
            DashboardSortOption.CREATED_DATE -> b.createdAt.compareTo(a.createdAt)
            DashboardSortOption.TITLE -> a.title.compareTo(b.title, ignoreCase = true)
            DashboardSortOption.HEALTH -> b.healthScore.compareTo(a.healthScore)
            DashboardSortOption.PROGRESS -> b.completionProgress.compareTo(a.completionProgress)
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            StudioDrawerContent(
                viewModel = viewModel,
                isPersian = isPersian,
                onCloseDrawer = { scope.launch { drawerState.close() } },
                onSelectHub = { hub -> selectedHubFilter = hub },
                onSelectCms = { selectedDashboardTab = 3 }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Navigation Drawer",
                                tint = TurquoisePrimary
                            )
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                color = TurquoiseContainer,
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("X", color = TurquoisePrimary, fontWeight = FontWeight.Black, fontSize = 18.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "X STUDIO OS",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = userProfile?.displayName ?: "Guest Director",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    },
                    actions = {
                        // 1. Quick CMS Engine Chip Launcher
                        AssistChip(
                            onClick = { selectedDashboardTab = 3 },
                            label = {
                                Text(
                                    text = if (isPersian) "CMS" else "CMS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedDashboardTab == 3) MidnightBlack else TurquoisePrimary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = if (selectedDashboardTab == 3) MidnightBlack else TurquoisePrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (selectedDashboardTab == 3) TurquoisePrimary else SurfaceDark
                            ),
                            border = BorderStroke(1.dp, TurquoisePrimary),
                            modifier = Modifier.padding(end = 2.dp)
                        )

                        // 2. Task Reminders & Deadline Notifications
                        IconButton(onClick = { showRemindersSheet = true }) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Deadline Reminders & Alerts",
                                tint = CopperSecondary
                            )
                        }

                        // 3. Language Toggle Switch
                        TextButton(
                            onClick = { viewModel.setLanguagePersian(!isPersian) },
                            modifier = Modifier.padding(horizontal = 0.dp)
                        ) {
                            Text(
                                text = if (isPersian) "EN" else "فا",
                                color = TurquoisePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        // 4. Organized Overflow Dropdown Menu
                        Box {
                            IconButton(onClick = { showTopBarOverflowMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More Options Menu",
                                    tint = TextPrimary
                                )
                            }

                            DropdownMenu(
                                expanded = showTopBarOverflowMenu,
                                onDismissRequest = { showTopBarOverflowMenu = false },
                                modifier = Modifier.background(SurfaceDark)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isPersian) "🛠️ مدیریت محتوای CMS" else "🛠️ Site CMS Engine",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Tune, contentDescription = null, tint = TurquoisePrimary)
                                    },
                                    onClick = {
                                        showTopBarOverflowMenu = false
                                        selectedDashboardTab = 3
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isPersian) "⚡ بازسازی هوشمند (AI Remixer)" else "⚡ AI Remixer Engine",
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TurquoisePrimary)
                                    },
                                    onClick = {
                                        showTopBarOverflowMenu = false
                                        viewModel.navigateTo(Screen.AI_REMIXER)
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isPersian) "📁 ساماندهی هوشمند دارایی‌ها" else "📁 AI Asset Organizer",
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = CopperSecondary)
                                    },
                                    onClick = {
                                        showTopBarOverflowMenu = false
                                        showAssetOrganizerModal = true
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isPersian) "📋 کتابخانه قالب‌های پروژه‌ها" else "📋 Project Templates",
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.DashboardCustomize, contentDescription = null, tint = TurquoisePrimary)
                                    },
                                    onClick = {
                                        showTopBarOverflowMenu = false
                                        showTemplatePickerDialog = true
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isPersian) "🤝 خروجی تحویل به کارفرما" else "🤝 Client Deliverables Handover",
                                            color = TurquoisePrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Handshake, contentDescription = null, tint = TurquoisePrimary)
                                    },
                                    onClick = {
                                        showTopBarOverflowMenu = false
                                        val firstProj = filteredProjects.firstOrNull() ?: projects.firstOrNull()
                                        if (firstProj != null) {
                                            projectForClientDeliverable = firstProj
                                        } else {
                                            snackbarState.showSnackbar(
                                                messageEn = "Create a project first to generate a client deliverable report.",
                                                messageFa = "ابتدا یک پروژه ایجاد کنید تا گزارش تحویل کارفرما تولید شود.",
                                                isSuccess = false
                                            )
                                        }
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isPersian) "🌐 پرتال وب‌سایت اصلی X Studio" else "🌐 Main Website Portal",
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Language, contentDescription = null, tint = CopperSecondary)
                                    },
                                    onClick = {
                                        showTopBarOverflowMenu = false
                                        viewModel.navigateTo(Screen.MAIN_WEBSITE)
                                    }
                                )

                                HorizontalDivider(color = BorderDark)

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isPersian) "🔄 همگام‌سازی Firestore" else "🔄 Sync Firestore Cloud",
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    },
                                    leadingIcon = {
                                        if (isLoading) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = TurquoisePrimary, strokeWidth = 2.dp)
                                        } else {
                                            Icon(Icons.Default.CloudSync, contentDescription = null, tint = TurquoisePrimary)
                                        }
                                    },
                                    onClick = {
                                        showTopBarOverflowMenu = false
                                        viewModel.fetchProjects(snackbarState)
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isPersian) "💾 پشتیبان‌گیری سریع JSON محلی" else "💾 One-Click Bulk JSON Backup",
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.SaveAlt, contentDescription = null, tint = TurquoisePrimary)
                                    },
                                    onClick = {
                                        showTopBarOverflowMenu = false
                                        viewModel.exportAllProjectsToJsonFile(context, snackbarState)
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (userProfile == null) (if (isPersian) "🔑 ورود / ثبت‌نام" else "🔑 Login / Sign Up") else (if (isPersian) "👤 پروفایل مدیر" else "👤 Director Profile"),
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            if (userProfile != null) Icons.Default.AccountCircle else Icons.Default.Login,
                                            contentDescription = null,
                                            tint = TurquoisePrimary
                                        )
                                    },
                                    onClick = {
                                        showTopBarOverflowMenu = false
                                        if (userProfile == null) viewModel.navigateTo(Screen.AUTH) else viewModel.navigateTo(Screen.PROFILE)
                                    }
                                )

                                HorizontalDivider(color = BorderDark)

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isPersian) "🐛 تست سیستم مدیریت خطا" else "🐛 Error Handler Tester",
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.BugReport, contentDescription = null, tint = Color(0xFFEF5350))
                                    },
                                    onClick = {
                                        showTopBarOverflowMenu = false
                                        viewModel.navigateTo(Screen.ERROR_TESTER)
                                    }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightBlack)
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = TurquoisePrimary,
                    contentColor = MidnightBlack,
                    shape = RoundedCornerShape(16.dp),
                    icon = {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MidnightBlack,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Add, contentDescription = "New Project")
                        }
                    },
                    text = {
                        Text(
                            text = if (isPersian) "پروژه جدید" else "New Project",
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            },
            containerColor = MidnightBlack
        ) { padding ->
            var isRailExpanded by remember { mutableStateOf(false) }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Left-Side Navigation Rail for quick access to all 8 Studio Hubs & CMS
                StudioNavigationRail(
                    viewModel = viewModel,
                    selectedHub = selectedHubFilter,
                    onSelectHub = { hub -> selectedHubFilter = hub },
                    isPersian = isPersian,
                    isExpanded = isRailExpanded,
                    onToggleExpand = { isRailExpanded = !isRailExpanded },
                    onSelectCms = { selectedDashboardTab = 3 }
                )

                AnimatedContent(
                    targetState = selectedHubFilter,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(300)) + slideInHorizontally(animationSpec = tween(300)) { fullWidth -> fullWidth / 4 })
                            .togetherWith(fadeOut(animationSpec = tween(200)) + slideOutHorizontally(animationSpec = tween(200)) { fullWidth -> -fullWidth / 4 })
                    },
                    label = "HubSwitchTransition",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) { targetHub ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                item {
                    // 4-Way Dashboard View Switcher: Projects, Phase 0 Lead Intake, ERP Center, CMS Engine
                    ScrollableTabRow(
                        selectedTabIndex = selectedDashboardTab,
                        containerColor = SurfaceDark,
                        contentColor = TurquoisePrimary,
                        edgePadding = 4.dp,
                        divider = {},
                        indicator = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(androidx.compose.foundation.BorderStroke(1.dp, BorderDark), RoundedCornerShape(14.dp))
                    ) {
                        val dashTabs = listOf(
                            Triple(0, if (isPersian) "📋 پروژه‌ها" else "📋 Projects", Icons.Default.GridView),
                            Triple(1, if (isPersian) "🚀 چرخه ۴ فاز X OS" else "🚀 X OS 4-Track Engine", Icons.Default.Inbox),
                            Triple(2, if (isPersian) "📊 فرماندهی ERP" else "📊 ERP Center", Icons.Default.AccountBalance),
                            Triple(3, if (isPersian) "🛠️ مدیریت CMS" else "🛠️ Site CMS Engine", Icons.Default.Tune)
                        )

                        dashTabs.forEach { (index, title, icon) ->
                            val selected = selectedDashboardTab == index
                            val containerColor = when {
                                selected && index == 1 -> CopperContainer
                                selected && index == 3 -> SurfaceDark
                                selected -> TurquoiseContainer
                                else -> MidnightBlack
                            }
                            val contentColor = when {
                                selected && index == 1 -> CopperSecondary
                                selected && index == 3 -> TurquoisePrimary
                                selected -> TurquoisePrimary
                                else -> TextMuted
                            }

                            Tab(
                                selected = selected,
                                onClick = { selectedDashboardTab = index },
                                modifier = Modifier
                                    .padding(vertical = 4.dp, horizontal = 3.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(containerColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = contentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = title,
                                        color = if (selected) (if (index == 1) CopperSecondary else TurquoisePrimary) else TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedDashboardTab == 1) {
                    item {
                        XOsPhase0LeadIntakeView(
                            viewModel = viewModel,
                            snackbarState = snackbarState,
                            isPersian = isPersian,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (selectedDashboardTab == 2) {
                    item {
                        EnterpriseErpDashboardView(
                            projects = projects,
                            isPersian = isPersian,
                            onOpenProject = { proj -> viewModel.selectProject(proj) }
                        )
                    }
                } else if (selectedDashboardTab == 3) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DeepSpaceNavy),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Surface(
                                    color = TurquoiseContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Security,
                                            contentDescription = null,
                                            tint = TurquoisePrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (isPersian) "جداسازی امنیتی CMS (Decoupled Headless CMS)" else "Isolated Decoupled CMS Endpoint",
                                            color = TurquoisePrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(
                                    text = if (isPersian) "سیستم مدیریت محتوا (CMS) به پورتال ایزوله مستقل منتقل گردید" else "CMS Admin Moved to Isolated Security Portal",
                                    color = TextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = if (isPersian)
                                        "به دلایل امنیتی و جهت معماری Headless در بک‌اند، CMS از UI اصلی تفکیک شد. همچنین پکیج کامل داده‌ها جهت توسعه در IDE کرسر (Cursor) آماده دریافت است."
                                        else "For security and headless architecture, CMS is now hosted at an isolated endpoint route. Cursor development data packages are also accessible.",
                                    color = TextSecondary,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )

                                Surface(
                                    color = SurfaceDark,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BorderDark),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isPersian) "آدرس اختصاصی پورتال امنیتی CMS:" else "Standalone Portal Endpoint:",
                                            color = TextMuted,
                                            fontSize = 10.sp
                                        )
                                        Text(
                                            text = "https://cms-admin-decoupled.xstudio.io/v1/portal",
                                            color = Color(0xFF00E5FF),
                                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString("https://cms-admin-decoupled.xstudio.io/api/v1/cursor-data-export.json"))
                                            snackbarState.showSnackbar(
                                                messageEn = "Cursor Data API URL copied to clipboard!",
                                                messageFa = "لینک API کامل داده‌ها برای Cursor کپی شد!",
                                                isSuccess = true
                                            )
                                        },
                                        border = BorderStroke(1.dp, CopperSecondary),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Code,
                                            contentDescription = null,
                                            tint = CopperSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isPersian) "لینک Cursor" else "Cursor Link",
                                            color = CopperSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Button(
                                        onClick = { viewModel.navigateTo(Screen.CMS_PORTAL) },
                                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1.3f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LockOpen,
                                            contentDescription = null,
                                            tint = MidnightBlack,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isPersian) "ورود به پورتال CMS" else "Open CMS Portal",
                                            color = MidnightBlack,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                item {
                    // Banner Card with Cinematic Constellation Graphics
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, TurquoiseContainer, RoundedCornerShape(20.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Box {
                            CinematicConstellationCanvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                            )
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Layers,
                                        contentDescription = null,
                                        tint = TurquoisePrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isPersian) "هسته معماری محتوای ایکس استودیو" else "X Studio Content Architecture",
                                        color = TextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isPersian)
                                        "تولید سیستماتیک و پایداری محتوا، ویدیوهای هوش مصنوعی و داکیومنت‌های استراتژیک در تمام هاب‌های ایکس استودیو."
                                    else
                                        "Systematic content generation, AI video blueprints, and strategic documents across all X Studio hubs.",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                // PROJECT HEALTH DASHBOARD CHART & KPI METRICS
                item {
                    ProjectHealthDashboardChart(
                        isPersian = isPersian,
                        healthScore = 94,
                        completionProgress = 78
                    )
                }

                // PROJECT COMPLETION STATUS PERCENTAGES CHART
                item {
                    ProjectCompletionStatusChart(
                        projects = filteredProjects,
                        isPersian = isPersian
                    )
                }

                // SEGMENTED CONTROL FOR PROJECT STATUS FILTER
                item {
                    Column {
                        Text(
                            text = if (isPersian) "فیلتر وضعیت پروژه‌ها" else "Project Status Filter",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceDark,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                DashboardStatusFilter.values().forEach { filterOption ->
                                    val isSelected = selectedStatusFilter == filterOption
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) TurquoisePrimary else Color.Transparent)
                                            .clickable { selectedStatusFilter = filterOption }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isPersian) filterOption.labelFa else filterOption.labelEn,
                                            color = if (isSelected) MidnightBlack else TextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Studio Hubs Selector
                item {
                    Text(
                        text = if (isPersian) "هاب‌های تخصصی" else "Studio Hubs",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = selectedHubFilter == null,
                                onClick = { selectedHubFilter = null },
                                label = { Text(if (isPersian) "همه هاب‌ها" else "All Hubs") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                        items(StudioHub.values()) { hub ->
                            FilterChip(
                                selected = selectedHubFilter == hub,
                                onClick = { selectedHubFilter = if (selectedHubFilter == hub) null else hub },
                                label = { Text(if (isPersian) hub.titleFa else hub.titleEn) },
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

                // Search & Sort Bar
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = if (isPersian) "جستجوی پروژه، هاب یا برچسب..." else "Search projects, hubs or tags...",
                                    color = TextMuted,
                                    fontSize = 13.sp
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TurquoisePrimary) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextMuted)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = BorderDark,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = SurfaceDark,
                                unfocusedContainerColor = SurfaceDark
                            ),
                            singleLine = true
                        )

                        // Sorting, Starred Filter & Tags Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Starred / Favorite Only Toggle
                            FilterChip(
                                selected = showStarredOnly,
                                onClick = { showStarredOnly = !showStarredOnly },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (showStarredOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = null,
                                        tint = if (showStarredOnly) Color(0xFFFF4B4B) else TextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                label = { Text(if (isPersian) "نشان‌شده‌ها" else "Starred", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SurfaceVariantDark,
                                    selectedLabelColor = Color(0xFFFF4B4B),
                                    containerColor = SurfaceDark,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    selectedBorderColor = Color(0xFFFF4B4B),
                                    borderColor = BorderDark,
                                    enabled = true,
                                    selected = showStarredOnly
                                )
                            )

                            // Sort Option Menu
                            var sortMenuExpanded by remember { mutableStateOf(false) }
                            Box {
                                OutlinedButton(
                                    onClick = { sortMenuExpanded = true },
                                    shape = RoundedCornerShape(10.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Sort, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPersian) selectedSortOption.labelFa else selectedSortOption.labelEn,
                                        fontSize = 11.sp
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted)
                                }

                                DropdownMenu(
                                    expanded = sortMenuExpanded,
                                    onDismissRequest = { sortMenuExpanded = false },
                                    modifier = Modifier.background(SurfaceDark)
                                ) {
                                    DashboardSortOption.values().forEach { option ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (isPersian) option.labelFa else option.labelEn,
                                                    color = if (selectedSortOption == option) TurquoisePrimary else TextPrimary,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (selectedSortOption == option) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            onClick = {
                                                selectedSortOption = option
                                                sortMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Tags Filter Row
                        if (allProjectTags.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedTagFilter == null,
                                        onClick = { selectedTagFilter = null },
                                        label = { Text(if (isPersian) "همه برچسب‌ها" else "All Tags", fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TurquoiseContainer,
                                            selectedLabelColor = TurquoisePrimary,
                                            containerColor = SurfaceDark,
                                            labelColor = TextMuted
                                        )
                                    )
                                }
                                items(allProjectTags) { tag ->
                                    val isSelected = selectedTagFilter == tag
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedTagFilter = if (isSelected) null else tag },
                                        label = { Text("#$tag", fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TurquoiseContainer,
                                            selectedLabelColor = TurquoisePrimary,
                                            containerColor = SurfaceDark,
                                            labelColor = TextSecondary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            selectedBorderColor = TurquoisePrimary,
                                            borderColor = BorderDark,
                                            enabled = true,
                                            selected = isSelected
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Projects List Header Bar & Bulk Mode Controls
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isPersian) "پروژه‌های خلاقانه (${filteredProjects.size})" else "Creative Projects (${filteredProjects.size})",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                if (isLoading && filteredProjects.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        color = TurquoisePrimary,
                                        strokeWidth = 1.5.dp
                                    )
                                }
                            }

                            // Bulk Mode Toggle Button
                            IconButton(
                                onClick = {
                                    isBulkMode = !isBulkMode
                                    if (!isBulkMode) selectedProjectIds = emptySet()
                                }
                            ) {
                                Icon(
                                    imageVector = if (isBulkMode) Icons.Default.Close else Icons.Default.Checklist,
                                    contentDescription = "Bulk Selection Mode",
                                    tint = if (isBulkMode) CopperSecondary else TurquoisePrimary
                                )
                            }
                        }

                        // Bulk Actions Bar
                        AnimatedVisibility(visible = isBulkMode) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                color = SurfaceDark,
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            onClick = {
                                                if (selectedProjectIds.size == filteredProjects.size) {
                                                    selectedProjectIds = emptySet()
                                                } else {
                                                    selectedProjectIds = filteredProjects.map { it.id }.toSet()
                                                }
                                            }
                                        ) {
                                            Text(
                                                text = if (selectedProjectIds.size == filteredProjects.size)
                                                    (if (isPersian) "لغو انتخاب" else "Deselect All")
                                                else
                                                    (if (isPersian) "انتخاب همه" else "Select All"),
                                                color = TurquoisePrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        Text(
                                            text = if (isPersian) "${selectedProjectIds.size} موارد" else "${selectedProjectIds.size} selected",
                                            color = TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        // Bulk Tag Button
                                        IconButton(
                                            onClick = { showBulkTagDialog = true },
                                            enabled = selectedProjectIds.isNotEmpty()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocalOffer,
                                                contentDescription = "Bulk Tag",
                                                tint = if (selectedProjectIds.isNotEmpty()) TurquoisePrimary else TextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        // Bulk Delete Button
                                        IconButton(
                                            onClick = { showBulkDeleteDialog = true },
                                            enabled = selectedProjectIds.isNotEmpty()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Bulk Delete",
                                                tint = if (selectedProjectIds.isNotEmpty()) Color(0xFFFF4B4B) else TextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Button(
                                            onClick = { showSummaryDialog = true },
                                            enabled = selectedProjectIds.isNotEmpty(),
                                            colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Assessment, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isPersian) "گزارش" else "Report",
                                                color = MidnightBlack,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // SHIMMERING SKELETON PLACEHOLDERS WHILE LOADING
                if (isLoading && filteredProjects.isEmpty()) {
                    items(3) {
                        ShimmerProjectCardPlaceholder()
                    }
                } else if (filteredProjects.isEmpty()) {
                    // RICH VISUAL EMPTY STATE GRAPHIC & CTA
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    modifier = Modifier.size(64.dp),
                                    color = TurquoiseContainer,
                                    shape = CircleShape,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.FolderSpecial,
                                            contentDescription = null,
                                            tint = TurquoisePrimary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = if (isPersian) "پروژه‌ای برای نمایش وجود ندارد" else "No Projects Found",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = if (isPersian)
                                        "هیچ پروژه‌ای با فیلترها یا عبارت جستجوی فعلی مطابقت ندارد. اولین پروژه خود را در سیستم‌عامل X Studio ثبت کنید."
                                    else
                                        "No projects match the current search filters. Create your first project entry in X Studio OS.",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 17.sp
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = { showCreateDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isPersian) "ایجاد اولین پروژه خلاقانه" else "Create First Project",
                                        color = MidnightBlack,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(filteredProjects, key = { it.id }) { project ->
                        ProjectCard(
                            project = project,
                            isPersian = isPersian,
                            onClick = { viewModel.selectProject(project) },
                            onDelete = { viewModel.deleteProject(project.id, snackbarState) },
                            isBulkSelectionMode = isBulkMode,
                            isSelected = selectedProjectIds.contains(project.id),
                            onToggleSelect = {
                                selectedProjectIds = if (selectedProjectIds.contains(project.id)) {
                                    selectedProjectIds - project.id
                                } else {
                                    selectedProjectIds + project.id
                                }
                            },
                            onToggleStar = { viewModel.toggleStarProject(project.id) },
                            onSelectTag = { tag -> selectedTagFilter = if (selectedTagFilter == tag) null else tag }
                        )
                    }
                }
                } // End of if (isErpDashboardView) check

                item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }

    // BULK SUMMARY REPORT DIALOG
    if (showSummaryDialog) {
        val selectedProjectsList = projects.filter { selectedProjectIds.contains(it.id) }
        val hubBreakdown = selectedProjectsList.groupBy { if (isPersian) it.hub.titleFa else it.hub.titleEn }
        val totalWords = selectedProjectsList.sumOf { (it.title + " " + it.description + " " + it.content).split("\\s+".toRegex()).size }

        val reportSummaryText = buildString {
            append(if (isPersian) "📊 گزارش خلاصه پروژه‌های انتخاب‌شده X Studio\n" else "📊 X Studio Selected Projects Summary Report\n")
            append("=========================================\n")
            append(if (isPersian) "تعداد کل پروژه‌ها: ${selectedProjectsList.size}\n" else "Total Projects: ${selectedProjectsList.size}\n")
            append(if (isPersian) "مجموع کلمات و محتوا: $totalWords کلمه\n\n" else "Total Word Count: $totalWords words\n\n")
            append(if (isPersian) "تفکیک بر اساس هاب‌های تخصصی:\n" else "Hub Breakdown:\n")
            hubBreakdown.forEach { (hubName, list) ->
                append("• $hubName: ${list.size} پروژه\n")
            }
            append("\n" + (if (isPersian) "عناوین پروژه‌ها:\n" else "Project Titles:\n"))
            selectedProjectsList.forEachIndexed { idx, proj ->
                append("${idx + 1}. ${proj.title} (${if (isPersian) proj.status.labelFa else proj.status.labelEn})\n")
            }
        }

        AlertDialog(
            onDismissRequest = { showSummaryDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Assessment, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "گزارش خلاصه پروژه‌ها" else "Bulk Projects Report",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightBlack, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = reportSummaryText,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(reportSummaryText))
                        showSummaryDialog = false
                        snackbarState.showSnackbar(
                            messageEn = "Summary report copied to clipboard!",
                            messageFa = "گزارش خلاصه در حافظه کپی شد!",
                            isSuccess = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isPersian) "کپی گزارش" else "Copy Report", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSummaryDialog = false }) {
                    Text(text = if (isPersian) "بستن" else "Close", color = TextMuted)
                }
            },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // MODAL DIALOG FOR ADDING NEW PROJECTS
    if (showCreateDialog) {
        CreateProjectModalDialog(
            isPersian = isPersian,
            onDismiss = { showCreateDialog = false },
            onCreateProject = { title, description, hub, deadline, category, tags ->
                showCreateDialog = false
                viewModel.createCustomProject(
                    title = title,
                    description = description,
                    hub = hub,
                    deadline = deadline,
                    category = category,
                    tags = tags,
                    snackbarState = snackbarState
                )
            },
            onSelectStarterTemplate = { template: com.example.remixstudio.data.model.ProjectTemplate ->
                showCreateDialog = false
                viewModel.createProjectFromTemplate(template, snackbarState)
            }
        )
    }

    // BULK TAG DIALOG
    if (showBulkTagDialog) {
        var tagInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBulkTagDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (tagInput.isNotBlank()) {
                            viewModel.bulkAddTagToProjects(tagInput.trim(), selectedProjectIds.toList(), snackbarState)
                            showBulkTagDialog = false
                            selectedProjectIds = emptySet()
                            isBulkMode = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    enabled = tagInput.isNotBlank()
                ) {
                    Text(if (isPersian) "اعمال برچسب" else "Apply Tag", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkTagDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalOffer, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isPersian) "افزودن برچسب دسته‌جمعی" else "Bulk Add Tag", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isPersian) "برچسب جدید را برای ${selectedProjectIds.size} پروژه انتخاب‌شده وارد کنید:"
                        else "Enter a tag to apply to all ${selectedProjectIds.size} selected projects:",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it },
                        placeholder = { Text("e.g. Campaign2026", color = TextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // BULK DELETE CONFIRMATION DIALOG
    if (showBulkDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showBulkDeleteDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.bulkDeleteProjects(selectedProjectIds.toList(), snackbarState)
                        showBulkDeleteDialog = false
                        selectedProjectIds = emptySet()
                        isBulkMode = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4B4B))
                ) {
                    Text(if (isPersian) "حذف قطعی" else "Confirm Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkDeleteDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF4B4B))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isPersian) "حذف دسته‌جمعی پروژه‌ها" else "Bulk Delete Projects", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    if (isPersian) "آیا از حذف ${selectedProjectIds.size} پروژه انتخاب‌شده اطمینان دارید؟ این عمل غیرقابل بازگشت است."
                    else "Are you sure you want to permanently delete ${selectedProjectIds.size} selected projects? This action cannot be undone.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // --- ADD PROJECT MODAL BOTTOM SHEET (FIRESTORE + ROOM) ---
    if (showCreateDialog) {
        AddProjectModalBottomSheet(
            isPersian = isPersian,
            onDismiss = { showCreateDialog = false },
            onSaveProject = { title, description, hub, category, tags ->
                showCreateDialog = false
                val newProject = CreativeProject(
                    userId = userProfile?.uid ?: "guest",
                    title = title,
                    description = description,
                    hub = hub,
                    category = category,
                    tags = tags,
                    status = ProjectStatus.IN_PROGRESS,
                    completionProgress = 0,
                    activities = listOf(
                        com.example.remixstudio.data.model.ActivityItem(
                            actorName = userProfile?.displayName?.ifBlank { "Director" } ?: "Director",
                            type = com.example.remixstudio.data.model.ActivityType.CREATED,
                            descriptionEn = "Project '$title' created and synchronized with Firestore cloud & Room DB",
                            descriptionFa = "پروژه «$title» ایجاد و با پایگاه داده ابری و حافظه محلی همگام شد"
                        )
                    )
                )
                viewModel.createProject(newProject)
                snackbarState.showSnackbar(
                    messageEn = "Project '$title' created and saved to Firestore!",
                    messageFa = "پروژه «$title» با موفقیت در فایرستور و حافظه محلی ذخیره شد!",
                    isSuccess = true
                )
            }
        )
    }

    // --- AUTOMATED AI ASSET ORGANIZER MODAL ---
    if (showAssetOrganizerModal) {
        AutomatedAssetOrganizerModal(
            isPersian = isPersian,
            onDismiss = { showAssetOrganizerModal = false },
            onOrganizeAssetsComplete = { count ->
                snackbarState.showSnackbar(
                    messageEn = "$count assets organized into X Studio project folders!",
                    messageFa = "$count فایل با موفقیت در پوشه‌های پروژه دسته‌بندی شدند!",
                    isSuccess = true
                )
            }
        )
    }

    // --- PROJECT TEMPLATE PICKER DIALOG ---
    if (showTemplatePickerDialog) {
        ProjectTemplatePickerDialog(
            isPersian = isPersian,
            onDismiss = { showTemplatePickerDialog = false },
            onSelectTemplate = { template ->
                showTemplatePickerDialog = false
                viewModel.createProjectFromTemplate(template, snackbarState)
            }
        )
    }

    // --- TASK REMINDERS & DEADLINE NOTIFICATIONS SHEET ---
    if (showRemindersSheet) {
        TaskRemindersSheet(
            projects = projects,
            isPersian = isPersian,
            onDismiss = { showRemindersSheet = false },
            onAddQuickReminder = { projId, title, note, triggerMins ->
                viewModel.addTaskReminder(title, note, triggerMins, snackbarState)
            }
        )
    }

    // --- ACCESS CONTROL (RBAC) DIALOG ---
    if (showAccessControlDialog && projectForAccessControl != null) {
        AccessControlDialog(
            project = projectForAccessControl!!,
            isPersian = isPersian,
            onDismiss = { showAccessControlDialog = false; projectForAccessControl = null },
            onAddMember = { email, name, role ->
                viewModel.addProjectMemberAccess(email, name, role, snackbarState)
            },
            onRemoveMember = { email ->
                viewModel.removeProjectMemberAccess(email, snackbarState)
            }
        )
    }

    // --- CLIENT DELIVERABLE & HANDOVER REPORT MODAL DIALOG ---
    if (projectForClientDeliverable != null) {
        ClientDeliverableModalDialog(
            project = projectForClientDeliverable!!,
            isPersian = isPersian,
            onDismiss = { projectForClientDeliverable = null },
            snackbarState = snackbarState
        )
    }
}

