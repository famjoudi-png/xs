package com.example.remixstudio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.ErrorType
import com.example.remixstudio.data.model.StudioError
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ErrorTesterScreen(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.BugReport,
                            contentDescription = null,
                            tint = CopperSecondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "تست اسنک‌بار و مدیریت خطا" else "Snackbar Error Handler Tester",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.HOME) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightBlack)
            )
        },
        containerColor = MidnightBlack
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CopperSecondary, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isPersian) "آزمایشگاه تست اسنک‌بار سفارشی" else "Custom Snackbar Error Handler Laboratory",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isPersian)
                                "روی هر کدام از دکمه‌های زیر کلیک کنید تا پاسخ اسنک‌بار سفارشی برای انواع خطاهای هوش مصنوعی، قطعی شبکه، احراز هویت و ذخیره‌سازی داده نمایش داده شود."
                            else
                                "Click any action below to trigger user-friendly Snackbar error messages for AI service call failures, network timeouts, auth errors, and database persistence issues.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            // 1. AI Service Call Failure
            item {
                Button(
                    onClick = {
                        viewModel.generateAiRemix(
                            prompt = "Test AI Model Call",
                            hub = StudioHub.X_AI_LAB,
                            snackbarState = snackbarState,
                            forceErrorType = ErrorType.AI_SERVICE_FAILURE
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorContainerRed),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ErrorRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ErrorRed)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isPersian) "تست خطای سرویس هوش مصنوعی (AI Failure)" else "Trigger AI Service Call Failure",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 2. Network Timeout
            item {
                Button(
                    onClick = {
                        viewModel.generateAiRemix(
                            prompt = "Test Timeout",
                            hub = StudioHub.X_PRODUCTION,
                            snackbarState = snackbarState,
                            forceErrorType = ErrorType.NETWORK_TIMEOUT
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WarningContainerAmber),
                    border = androidx.compose.foundation.BorderStroke(1.dp, WarningAmber),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.WifiOff, contentDescription = null, tint = WarningAmber)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isPersian) "تست خطای قطع ارتباط / قطعی شبکه (Network Timeout)" else "Trigger Network Timeout Error",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 3. Auth Failure
            item {
                Button(
                    onClick = {
                        viewModel.generateAiRemix(
                            prompt = "Test Auth",
                            hub = StudioHub.X_CREATIVE,
                            snackbarState = snackbarState,
                            forceErrorType = ErrorType.AUTH_FAILURE
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = CopperSecondary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isPersian) "تست خطای انقضای نشست کاربر (Auth Session)" else "Trigger Auth Session Error",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 4. Success Snackbar Trigger
            item {
                Button(
                    onClick = {
                        snackbarState.showSnackbar(
                            messageEn = "Operation completed successfully across all X Studio nodes.",
                            messageFa = "عملیات با موفقیت کامل در تمام نودهای ایکس استودیو انجام شد.",
                            isSuccess = true
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessContainerGreen),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SuccessGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isPersian) "تست پیام موفقیت (Success Snackbar)" else "Trigger Success Confirmation",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
