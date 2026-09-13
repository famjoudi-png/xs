package com.example.remixstudio.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.components.AddProjectModalBottomSheet
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel
import kotlinx.coroutines.launch
import java.util.UUID

private fun getHubVectorIcon(hub: StudioHub): androidx.compose.ui.graphics.vector.ImageVector {
    return when (hub) {
        StudioHub.X_ARCHITECTURY -> Icons.Default.AccountTree
        StudioHub.X_CREATIVE -> Icons.Default.Palette
        StudioHub.X_MEDIA -> Icons.Default.Podcasts
        StudioHub.X_PRODUCTION -> Icons.Default.Movie
        StudioHub.X_DIGITAL -> Icons.Default.Devices
        StudioHub.X_EXPERIENCE -> Icons.Default.TouchApp
        StudioHub.X_ADVERTISING -> Icons.Default.Campaign
        StudioHub.X_AI_LAB -> Icons.Default.AutoAwesome
    }
}

/**
 * HomeDashboardScreen
 *
 * Core OS dashboard fetching and presenting creative projects from Firestore with Room local cache.
 * Injected using Hilt for clean dependency injection, supporting offline access, search filtering,
 * and a ModalBottomSheet for rapid project creation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    viewModel: StudioViewModel = hiltViewModel(),
    snackbarState: StudioSnackbarState,
    isPersian: Boolean = true,
    onNavigateToEditor: (String) -> Unit = {},
    onNavigateToStats: () -> Unit = {}
) {
    val projects by viewModel.projects.collectAsState()
    val userProfile by viewModel.currentUser.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedHub by remember { mutableStateOf<StudioHub?>(null) }
    var isAddProjectSheetOpen by remember { mutableStateOf(false) }

    // Fetch projects on startup or profile change
    LaunchedEffect(userProfile?.uid) {
        viewModel.fetchProjects()
    }

    val filteredProjects = remember(projects, searchQuery, selectedHub) {
        projects.filter { proj ->
            val matchesQuery = searchQuery.isBlank() ||
                    proj.title.contains(searchQuery, ignoreCase = true) ||
                    proj.description.contains(searchQuery, ignoreCase = true) ||
                    proj.category.contains(searchQuery, ignoreCase = true) ||
                    proj.tags.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesHub = selectedHub == null || proj.hub == selectedHub
            matchesQuery && matchesHub
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBlack)
            .testTag("home_dashboard_screen"),
        containerColor = MidnightBlack,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            color = TurquoiseContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "X",
                                    color = TurquoisePrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (isPersian) "داشبورد مرکزی ایکس استودیو" else "X Studio Home Dashboard",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "همگام‌سازی ابری فایراستور با کش آفلاین Room" else "Firestore Cloud Sync & Room Cache",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.fetchProjects()
                            snackbarState.showSnackbar(
                                messageEn = "Syncing projects with Firestore...",
                                messageFa = "در حال همگام‌سازی پروژه‌ها با فایراستور...",
                                isSuccess = true
                            )
                        },
                        modifier = Modifier.testTag("refresh_dashboard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync",
                            tint = TurquoisePrimary
                        )
                    }
                    IconButton(
                        onClick = onNavigateToStats,
                        modifier = Modifier.testTag("open_dashboard_stats_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Analytics",
                            tint = CopperSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceDark
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { isAddProjectSheetOpen = true },
                containerColor = TurquoisePrimary,
                contentColor = MidnightBlack,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text(
                        text = if (isPersian) "پروژه جدید" else "New Project",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_project_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar & Filter Strip
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = if (isPersian) "جستجو در عنوان، توضیحات و تگ‌ها..." else "Search projects, hubs, or tags...",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TurquoisePrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TurquoisePrimary,
                    unfocusedBorderColor = BorderDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Studio Hub Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedHub == null,
                        onClick = { selectedHub = null },
                        label = { Text(if (isPersian) "همه هاب‌ها" else "All Hubs", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TurquoisePrimary,
                            selectedLabelColor = MidnightBlack,
                            containerColor = SurfaceVariantDark,
                            labelColor = TextPrimary
                        ),
                        modifier = Modifier.testTag("hub_filter_all")
                    )
                }
                items(StudioHub.values()) { hub ->
                    FilterChip(
                        selected = selectedHub == hub,
                        onClick = { selectedHub = if (selectedHub == hub) null else hub },
                        label = { Text(if (isPersian) hub.titleFa else hub.titleEn, fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = getHubVectorIcon(hub),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TurquoisePrimary,
                            selectedLabelColor = MidnightBlack,
                            containerColor = SurfaceVariantDark,
                            labelColor = TextPrimary
                        ),
                        modifier = Modifier.testTag("hub_filter_${hub.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sync Status & Projects Count Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(8.dp),
                        shape = CircleShape,
                        color = Color(0xFF00E676)
                    ) {}
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPersian) "متصل به فایراستور (کش Room فعال)" else "Firestore Connected (Room Cached)",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "${filteredProjects.size} " + if (isPersian) "پروژه ثبت شده" else "Projects",
                    color = CopperSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading && filteredProjects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = TurquoisePrimary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isPersian) "در حال بارگذاری اطلاعات از دیتابیس..." else "Loading project cache...",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            } else if (filteredProjects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isPersian) "هیچ پروژه‌ای یافت نشد" else "No projects found",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isPersian) "برای ایجاد اولین پروژه، دکمه 'پروژه جدید' را لمس کنید." else "Tap 'New Project' below to initialize your first creative asset.",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("projects_lazy_column"),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredProjects, key = { it.id }) { project ->
                        HomeProjectItemCard(
                            project = project,
                            isPersian = isPersian,
                            onClick = {
                                viewModel.selectProject(project)
                                onNavigateToEditor(project.id)
                            },
                            onDelete = {
                                viewModel.deleteProject(project.id, snackbarState)
                            }
                        )
                    }
                }
            }
        }
    }

    // ModalBottomSheet for Adding New Projects
    if (isAddProjectSheetOpen) {
        AddProjectModalBottomSheet(
            isPersian = isPersian,
            onDismiss = { isAddProjectSheetOpen = false },
            onSaveProject = { name, desc, hub, category, tags ->
                val newProject = CreativeProject(
                    id = UUID.randomUUID().toString(),
                    userId = userProfile?.uid ?: "system",
                    title = name,
                    description = desc,
                    hub = hub,
                    category = category,
                    status = ProjectStatus.DRAFT,
                    tags = tags,
                    completionProgress = 10,
                    healthScore = 100,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                viewModel.createProject(newProject)
                snackbarState.showSnackbar(
                    messageEn = "Project '${newProject.title}' created and saved to Firestore!",
                    messageFa = "پروژه «${newProject.title}» ذخیره و همگام شد!",
                    isSuccess = true
                )
                isAddProjectSheetOpen = false
            }
        )
    }
}

@Composable
fun HomeProjectItemCard(
    project: CreativeProject,
    isPersian: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("project_item_card_${project.id}"),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = SurfaceVariantDark,
                        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = getHubVectorIcon(project.hub),
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = project.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isPersian) project.hub.titleFa else project.hub.titleEn,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (project.status) {
                        ProjectStatus.PUBLISHED -> Color(0x3300E676)
                        ProjectStatus.IN_PROGRESS -> Color(0x3300D2FF)
                        ProjectStatus.COMPLETED -> Color(0x3300E676)
                        ProjectStatus.REMIXED -> Color(0x33B388FF)
                        ProjectStatus.ARCHIVED -> Color(0x339E9E9E)
                        ProjectStatus.DRAFT -> Color(0x33D48C46)
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = when (project.status) {
                            ProjectStatus.PUBLISHED -> Color(0xFF00E676)
                            ProjectStatus.IN_PROGRESS -> TurquoisePrimary
                            ProjectStatus.COMPLETED -> Color(0xFF00E676)
                            ProjectStatus.REMIXED -> Color(0xFFB388FF)
                            ProjectStatus.ARCHIVED -> Color(0xFF9E9E9E)
                            ProjectStatus.DRAFT -> CopperSecondary
                        }
                    )
                ) {
                    Text(
                        text = if (isPersian) project.status.labelFa else project.status.labelEn,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = project.description,
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Progress & Tags Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = SurfaceVariantDark
                    ) {
                        Text(
                            text = project.category,
                            color = CopperSecondary,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (project.tags.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = SurfaceVariantDark
                        ) {
                            Text(
                                text = "#${project.tags.first()}",
                                color = TurquoisePrimary,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${project.completionProgress}%",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete",
                            tint = Color(0xFFEF5350),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
