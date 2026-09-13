package com.example.remixstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.remixstudio.ui.components.CustomStudioSnackbarHost
import com.example.remixstudio.ui.components.GlobalLoadingOverlay
import com.example.remixstudio.ui.components.NetworkStatusBanner
import com.example.remixstudio.ui.components.rememberStudioSnackbarState
import com.example.remixstudio.ui.screens.*
import com.example.remixstudio.ui.theme.MidnightBlack
import com.example.remixstudio.ui.theme.RemixStudioTheme
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel
import com.example.remixstudio.util.NetworkConnectivityMonitor
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var networkConnectivityMonitor: NetworkConnectivityMonitor

    private val viewModel: StudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val currentUser by viewModel.currentUser.collectAsState()
            val authState by viewModel.authState.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()
            val currentScreen by viewModel.currentScreen.collectAsState()
            val isPersian by viewModel.isPersianLanguage.collectAsState()
            val isOnline by networkConnectivityMonitor.isOnline.collectAsState()
            val snackbarState = rememberStudioSnackbarState()

            // App open flow: if screen is AUTH or WELCOME, transition directly to HOME dashboard
            LaunchedEffect(Unit) {
                if (currentScreen == Screen.AUTH || currentScreen == Screen.WELCOME) {
                    viewModel.navigateTo(Screen.HOME)
                }
            }

            RemixStudioTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        NetworkStatusBanner(
                            isOnline = isOnline,
                            isPersian = isPersian
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            com.example.remixstudio.ui.navigation.MainNavigator(
                                viewModel = viewModel,
                                snackbarState = snackbarState,
                                isPersian = isPersian
                            )

                            // Global Loading State Component Overlay
                            GlobalLoadingOverlay(
                                isLoading = isLoading,
                                isPersian = isPersian
                            )

                            // Custom Snackbar Overlay at bottom
                            CustomStudioSnackbarHost(
                                snackbarState = snackbarState,
                                isPersianMode = isPersian,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                            )
                        }
                    }
                }
            }
        }
    }
}
