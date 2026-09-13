package com.example.remixstudio.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.components.CreateProjectModalDialog
import com.example.remixstudio.ui.components.StudioDrawerContent
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.components.XStudioCmsManagerView
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.ProjectViewModel
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel
import kotlinx.coroutines.launch

/**
 * DashboardScreen.
 * A Scaffold layout featuring a Top App Bar, a Navigation Drawer for project management,
 * a repository-backed CMS content area connected to Firestore, and a dialog-based form for adding projects.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    projectViewModel: ProjectViewModel = viewModel()
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val userProfile by viewModel.currentUser.collectAsState()
    val firestoreProjects by projectViewModel.projects.collectAsState()
    val isProjectLoading by projectViewModel.isLoading.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }

    // Fetch projects when screen loads or user changes
    LaunchedEffect(userProfile) {
        projectViewModel.fetchProjects(userProfile?.uid ?: "")
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SurfaceDark,
                drawerShape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp),
                modifier = Modifier.width(320.dp)
            ) {
                StudioDrawerContent(
                    viewModel = viewModel,
                    isPersian = isPersian,
                    onCloseDrawer = { scope.launch { drawerState.close() } }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = TurquoiseContainer,
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("X", color = TurquoisePrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isPersian) "داشبورد مدیریت و CMS" else "X Studio CMS Dashboard",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isPersian) "مدیریت محتوا، فایراستور و پروژه‌ها (${firestoreProjects.size})" else "Firestore Content & Projects (${firestoreProjects.size})",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open Drawer", tint = TurquoisePrimary)
                        }
                    },
                    actions = {
                        // Quick Add Project to Firestore
                        IconButton(onClick = { showCreateDialog = true }) {
                            Icon(Icons.Default.AddCircle, contentDescription = "Add Project", tint = TurquoisePrimary)
                        }

                        IconButton(onClick = { viewModel.togglePersian() }) {
                            Surface(
                                color = SurfaceVariantDark,
                                shape = CircleShape,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isPersian) "EN" else "FA",
                                        color = TurquoisePrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        IconButton(onClick = { viewModel.navigateTo(Screen.PROFILE) }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = CopperSecondary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MidnightBlack,
                        titleContentColor = Color.White
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = TurquoisePrimary,
                    contentColor = MidnightBlack
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Project Document")
                }
            },
            containerColor = MidnightBlack
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MidnightBlack)
            ) {
                // Content Area for CMS Engine displaying repository-backed projects
                XStudioCmsManagerView(
                    snackbarState = snackbarState,
                    isPersian = isPersian,
                    currentUser = userProfile,
                    onNavigateToAuth = { viewModel.navigateTo(Screen.AUTH) },
                    onCreateProject = { showCreateDialog = true },
                    modifier = Modifier.fillMaxSize()
                )

                if (isProjectLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                        color = TurquoisePrimary,
                        trackColor = SurfaceVariantDark
                    )
                }
            }
        }
    }

    // Dialog-based Form to add a new project document to Firestore
    if (showCreateDialog) {
        CreateProjectModalDialog(
            isPersian = isPersian,
            onDismiss = { showCreateDialog = false },
            onCreateProject = { title, description, hub, deadline, category, tags ->
                val newProject = CreativeProject(
                    id = "proj_${System.currentTimeMillis()}",
                    title = title,
                    description = description,
                    hub = hub,
                    deadline = deadline,
                    category = category,
                    tags = tags,
                    status = ProjectStatus.IN_PROGRESS,
                    userId = userProfile?.uid ?: "system",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                projectViewModel.createProject(newProject, userProfile?.uid ?: "", snackbarState)
                showCreateDialog = false
            },
            onSelectStarterTemplate = { template ->
                val newProject = CreativeProject(
                    id = "proj_tpl_${System.currentTimeMillis()}",
                    title = if (isPersian) template.titleFa else template.titleEn,
                    description = if (isPersian) template.descriptionFa else template.descriptionEn,
                    hub = template.hub,
                    deadline = "2026-10-01",
                    category = "Starter Template",
                    tags = template.defaultTags,
                    status = ProjectStatus.IN_PROGRESS,
                    userId = userProfile?.uid ?: "system",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                projectViewModel.createProject(newProject, userProfile?.uid ?: "", snackbarState)
                showCreateDialog = false
            }
        )
    }
}

