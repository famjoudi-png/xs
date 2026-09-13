package com.example.remixstudio.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.remixstudio.data.auth.AuthState
import com.example.remixstudio.ui.components.GlassCard
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.screens.*
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel

object NavRoutes {
    const val LOGIN = "login"
    const val WELCOME = "welcome"
    const val DASHBOARD = "dashboard"
    const val PROJECT_EDITOR = "project_editor"
    const val MAIN_WEBSITE = "main_website"
    const val AI_REMIXER = "ai_remixer"
    const val PROFILE = "profile"
    const val ERROR_TESTER = "error_tester"
    const val CMS_PORTAL = "cms_admin_portal"
    const val ROOM_PROJECTS = "room_projects"
    const val CHAT = "chat"
    const val PROJECTS = "projects"
    const val PROJECT_STATS = "project_stats"
}

/**
 * MainNavigator Component for X Studio OS.
 * Features a Jetpack Compose Navigation Graph (NavHost) managing seamless
 * transitions between Login Screen (Auth), Project Dashboard (Home), and Project Editor.
 */
@Composable
fun MainNavigator(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    val authState by viewModel.authState.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()
    val navController = rememberNavController()

    val startRoute = NavRoutes.DASHBOARD

    // Synchronize ViewModel currentScreen state with NavController route
    LaunchedEffect(currentScreen, authState) {
        if (authState is AuthState.Loading) return@LaunchedEffect

        val targetRoute = when (currentScreen) {
            Screen.AUTH -> NavRoutes.LOGIN
            Screen.WELCOME -> NavRoutes.WELCOME
            Screen.HOME -> NavRoutes.DASHBOARD
            Screen.PROJECT_EDITOR -> NavRoutes.PROJECT_EDITOR
            Screen.MAIN_WEBSITE -> NavRoutes.MAIN_WEBSITE
            Screen.AI_REMIXER -> NavRoutes.AI_REMIXER
            Screen.PROFILE -> NavRoutes.PROFILE
            Screen.ERROR_TESTER -> NavRoutes.ERROR_TESTER
            Screen.CMS_PORTAL -> NavRoutes.CMS_PORTAL
            Screen.ROOM_PROJECTS -> NavRoutes.ROOM_PROJECTS
            Screen.CHAT -> NavRoutes.CHAT
            Screen.PROJECTS -> NavRoutes.PROJECTS
            Screen.PROJECT_STATS -> NavRoutes.PROJECT_STATS
        }

        val currentRoute = navController.currentDestination?.route
        if (currentRoute != targetRoute) {
            navController.navigate(targetRoute) {
                launchSingleTop = true
                popUpTo(NavRoutes.DASHBOARD) {
                    saveState = true
                }
                restoreState = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (authState) {
            is AuthState.Loading -> {
                // Glassmorphic Loading Canvas
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MidnightBlack),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        modifier = Modifier.padding(32.dp),
                        backgroundColor = Color(0xDD111728)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            CircularProgressIndicator(
                                color = TurquoisePrimary,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isPersian) "در حال بارگذاری سیستم عامل ایکس استودیو..." else "Initializing X Studio OS...",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            else -> {
                val showBottomBar = currentScreen in listOf(
                    Screen.HOME,
                    Screen.ROOM_PROJECTS,
                    Screen.PROJECTS,
                    Screen.AI_REMIXER,
                    Screen.CHAT,
                    Screen.CMS_PORTAL,
                    Screen.PROFILE,
                    Screen.MAIN_WEBSITE
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MidnightBlack,
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = Color(0xFF0B0F19),
                                contentColor = TextPrimary,
                                tonalElevation = 8.dp
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == Screen.HOME,
                                    onClick = { viewModel.navigateTo(Screen.HOME) },
                                    icon = { Icon(androidx.compose.material.icons.Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text(if (isPersian) "خانه" else "Home", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TurquoisePrimary,
                                        selectedTextColor = TurquoisePrimary,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = Color(0xFF131B2E)
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentScreen == Screen.PROJECTS || currentScreen == Screen.ROOM_PROJECTS,
                                    onClick = { viewModel.navigateTo(Screen.PROJECTS) },
                                    icon = { Icon(androidx.compose.material.icons.Icons.Default.Folder, contentDescription = "Projects") },
                                    label = { Text(if (isPersian) "پروژه‌ها" else "Projects", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TurquoisePrimary,
                                        selectedTextColor = TurquoisePrimary,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = Color(0xFF131B2E)
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentScreen == Screen.CHAT,
                                    onClick = { viewModel.navigateTo(Screen.CHAT) },
                                    icon = { Icon(Icons.Default.SmartToy, contentDescription = "Gemini Chat") },
                                    label = { Text(if (isPersian) "چت‌بات" else "Chat", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TurquoisePrimary,
                                        selectedTextColor = TurquoisePrimary,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = Color(0xFF131B2E)
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentScreen == Screen.AI_REMIXER,
                                    onClick = { viewModel.navigateTo(Screen.AI_REMIXER) },
                                    icon = { Icon(androidx.compose.material.icons.Icons.Default.AutoAwesome, contentDescription = "AI Remixer") },
                                    label = { Text(if (isPersian) "ریمیکسر" else "Remixer", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TurquoisePrimary,
                                        selectedTextColor = TurquoisePrimary,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = Color(0xFF131B2E)
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentScreen == Screen.CMS_PORTAL,
                                    onClick = { viewModel.navigateTo(Screen.CMS_PORTAL) },
                                    icon = { Icon(androidx.compose.material.icons.Icons.Default.AdminPanelSettings, contentDescription = "CMS Portal") },
                                    label = { Text(if (isPersian) "پورتال CMS" else "CMS Portal", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TurquoisePrimary,
                                        selectedTextColor = TurquoisePrimary,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = Color(0xFF131B2E)
                                    )
                                )

                                NavigationBarItem(
                                    selected = currentScreen == Screen.PROFILE,
                                    onClick = { viewModel.navigateTo(Screen.PROFILE) },
                                    icon = { Icon(androidx.compose.material.icons.Icons.Default.Person, contentDescription = "Profile") },
                                    label = { Text(if (isPersian) "پروفایل" else "Profile", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TurquoisePrimary,
                                        selectedTextColor = TurquoisePrimary,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = Color(0xFF131B2E)
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startRoute,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(NavRoutes.LOGIN) {
                            LoginScreen(viewModel, snackbarState, isPersian)
                        }

                        composable(NavRoutes.WELCOME) {
                            WelcomeScreen(
                                viewModel = viewModel,
                                snackbarState = snackbarState,
                                isPersian = isPersian,
                                onNavigateToDashboard = { viewModel.navigateTo(Screen.HOME) }
                            )
                        }

                        composable(NavRoutes.DASHBOARD) {
                            StudioHomeScreen(viewModel, snackbarState, isPersian)
                        }

                        composable(NavRoutes.PROJECT_EDITOR) {
                            ProjectEditorScreen(viewModel, snackbarState, isPersian)
                        }

                        composable(NavRoutes.MAIN_WEBSITE) {
                            MainWebsiteScreen(viewModel, snackbarState, isPersian)
                        }

                        composable(NavRoutes.AI_REMIXER) {
                            AiRemixerScreen(viewModel, snackbarState, isPersian)
                        }

                        composable(NavRoutes.PROFILE) {
                            ProfileScreen(viewModel, snackbarState, isPersian)
                        }

                        composable(NavRoutes.ERROR_TESTER) {
                            ErrorTesterScreen(viewModel, snackbarState, isPersian)
                        }

                        composable(NavRoutes.CMS_PORTAL) {
                            CmsStandalonePortalScreen(viewModel, snackbarState, isPersian)
                        }

                        composable(NavRoutes.ROOM_PROJECTS) {
                            CreativeProjectsLandingScreen(
                                projectRepository = viewModel.roomProjectRepository,
                                onProjectClick = { viewModel.navigateTo(Screen.PROJECT_EDITOR) },
                                onBackClick = { viewModel.navigateTo(Screen.HOME) }
                            )
                        }

                        composable(NavRoutes.PROJECTS) {
                            ProjectsScreen(
                                creativeProjectDao = viewModel.creativeProjectDao,
                                tagDao = viewModel.tagDao,
                                imagenRepository = viewModel.imagenRepository,
                                isPersian = isPersian,
                                onProjectClick = { viewModel.navigateTo(Screen.PROJECT_EDITOR) },
                                onOpenStats = { viewModel.navigateTo(Screen.PROJECT_STATS) }
                            )
                        }

                        composable(NavRoutes.PROJECT_STATS) {
                            ProjectStatsScreen(
                                creativeProjectDao = viewModel.creativeProjectDao,
                                isPersian = isPersian,
                                onBackClick = { viewModel.navigateTo(Screen.PROJECTS) }
                            )
                        }

                        composable(NavRoutes.CHAT) {
                            ChatScreen(
                                geminiRepository = viewModel.geminiRepository,
                                isPersian = isPersian
                            )
                        }
                    }
                }
            }
        }
    }
}

