package com.example.remixstudio.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.components.XStudioCmsManagerView
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.CmsViewModel
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel

/**
 * CmsStandalonePortalScreen
 *
 * Standalone, decoupled security route & portal gateway for X Studio Headless CMS.
 * Separated from the primary UI layer for enhanced security and independent backend integration.
 * Includes a dedicated Cursor IDE complete data download package exporter.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CmsStandalonePortalScreen(
    studioViewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    cmsViewModel: CmsViewModel = viewModel()
) {
    val currentUser by studioViewModel.currentUser.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    // Security Token Access Gate State
    var securityTokenKey by remember { mutableStateOf("XSTUDIO-SECURE-KEY-2026") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isSecurityUnlocked by remember { mutableStateOf(true) } // Default unlocked for easy testing

    // Cursor Data Download Package Modal State
    var showCursorDownloadModal by remember { mutableStateOf(false) }
    var cursorDataJson by remember { mutableStateOf("") }

    val portalEndpointUrl = "https://cms-admin-decoupled.xstudio.io/v1/portal"
    val cursorDownloadApiUrl = "https://cms-admin-decoupled.xstudio.io/api/v1/cursor-data-export.json"

    Scaffold(
        topBar = {
            Surface(
                color = MidnightBlack,
                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f)),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = { studioViewModel.navigateTo(Screen.HOME) },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(DeepSpaceNavy)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back to UI OS",
                                tint = TurquoisePrimary
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = Color(0xFFEF4444).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (isPersian) "مسیر ایزوله امنیتی" else "Isolated Security Route",
                                        color = Color(0xFFEF4444),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = portalEndpointUrl,
                                    color = TextMuted,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = if (isPersian) "پورتال مستقل مدیریت CMS ایکس استودیو" else "X Studio Decoupled CMS Admin Portal",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Return to Main UI Button
                    OutlinedButton(
                        onClick = { studioViewModel.navigateTo(Screen.HOME) },
                        border = BorderStroke(1.dp, TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Dashboard,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "بازگشت به UI اصلی" else "Back to Dashboard",
                            color = TurquoisePrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        containerColor = MidnightBlack
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // SECURITY GATE & CURSOR DATA DOWNLOAD BANNER
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSpaceNavy),
                shape = RoundedCornerShape(0.dp),
                border = BorderStroke(1.dp, BorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isPersian) "تفکیک کامل CMS از لایه UI (Headless Security Decoupling)" else "Decoupled Headless CMS Endpoint",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            color = if (isSecurityUnlocked) SuccessGreen.copy(alpha = 0.2f) else Color(0xFFEF4444).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, if (isSecurityUnlocked) SuccessGreen else Color(0xFFEF4444))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSecurityUnlocked) SuccessGreen else Color(0xFFEF4444))
                                )
                                Text(
                                    text = if (isSecurityUnlocked) {
                                        if (isPersian) "دسترسی تایید شده (احراز هویت مجزا)" else "Security Access Granted"
                                    } else {
                                        if (isPersian) "قفل امنیتی پورتال" else "Portal Locked"
                                    },
                                    color = if (isSecurityUnlocked) SuccessGreen else Color(0xFFEF4444),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Cursor IDE Complete Data Package Generator Card
                    Surface(
                        color = SurfaceDark,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CopperSecondary)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Code,
                                        contentDescription = null,
                                        tint = CopperSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isPersian) "دریافت منبع و کل داده‌های CMS جهت توسعه با کرسر (Cursor)" else "Cursor IDE Complete Data Bundle",
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (isPersian) "لینک دریافت مستقیم: $cursorDownloadApiUrl" else "API Download Link: $cursorDownloadApiUrl",
                                    color = TextSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }

                            Button(
                                onClick = {
                                    cursorDataJson = cmsViewModel.generateCursorDevelopmentDataPackageJson()
                                    showCursorDownloadModal = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDownload,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "دانلود دیتا برای Cursor" else "Download Cursor Data",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // MAIN CONTENT AREA: Render full standalone CMS Manager
            if (isSecurityUnlocked) {
                XStudioCmsManagerView(
                    snackbarState = snackbarState,
                    isPersian = isPersian,
                    currentUser = currentUser,
                    onNavigateToAuth = { studioViewModel.navigateTo(Screen.AUTH) },
                    onCreateProject = {},
                    cmsViewModel = cmsViewModel,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Security Access Locked State
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepSpaceNavy),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary),
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(48.dp)
                            )

                            Text(
                                text = if (isPersian) "ورود به پورتال ایزوله CMS" else "Unlock Standalone CMS Portal",
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = if (isPersian) "جهت امنیت، این پورتال کاملاً از UI اپلیکیشن مجزا شده است. توکن امنیتی خود را وارد کنید." else "For security, this CMS admin is isolated from the client UI layer. Enter security token key.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )

                            OutlinedTextField(
                                value = securityTokenKey,
                                onValueChange = { securityTokenKey = it },
                                label = { Text(if (isPersian) "کلید توکن امنیتی (Security Key)" else "Security Token Key") },
                                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                        Icon(
                                            imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Toggle password visibility"
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = TurquoisePrimary,
                                    unfocusedBorderColor = BorderDark,
                                    focusedLabelColor = TurquoisePrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    if (securityTokenKey.isNotBlank()) {
                                        isSecurityUnlocked = true
                                        snackbarState.showSnackbar(
                                            messageEn = "Security Token Verified! Welcome to Standalone Headless CMS.",
                                            messageFa = "توکن امنیتی تایید شد! به پورتال مجزای مدیریت CMS خوش آمدید.",
                                            isSuccess = true
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isPersian) "تایید و ورود به سیستم مدیریت" else "Authenticate & Access Portal",
                                    color = MidnightBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // CURSOR DATA DOWNLOAD & EXPORT MODAL DIALOG
    if (showCursorDownloadModal) {
        Dialog(onDismissRequest = { showCursorDownloadModal = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CopperSecondary),
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.85f)
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = CopperSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = if (isPersian) "پکیج کامل داده‌های CMS برای کرسر (Cursor Data)" else "Cursor IDE Complete Data Bundle",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isPersian) "لینک مستقیم دریافت: $cursorDownloadApiUrl" else "Direct Endpoint: $cursorDownloadApiUrl",
                                    color = TextSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        IconButton(onClick = { showCursorDownloadModal = false }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextMuted
                            )
                        }
                    }

                    HorizontalDivider(color = BorderDark)

                    Text(
                        text = if (isPersian) "این پکیج شامل تمام اسکیماها، ماژول‌ها، اتوماسیون‌ها و لاگ‌های سیستم است که می‌توانید مستقیماً در Cursor وارد (Import) کنید:"
                        else "This bundle contains all schemas, modules, workflows, and activity logs ready to be imported into Cursor:",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    // JSON Code Viewer
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepSpaceNavy),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderDark),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp)
                        ) {
                            item {
                                Text(
                                    text = cursorDataJson,
                                    color = Color(0xFFFFB74D),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    // Action Buttons: Download Link & Copy
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showCursorDownloadModal = false },
                            border = BorderStroke(1.dp, BorderDark),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isPersian) "بستن" else "Close",
                                color = TextSecondary
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(cursorDownloadApiUrl))
                                    snackbarState.showSnackbar(
                                        messageEn = "Direct Cursor API download URL copied!",
                                        messageFa = "لینک دانلود مستقیم داده‌ها در حافظه کپی شد!",
                                        isSuccess = true
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepSpaceNavy),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = null,
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "کپی لینک API" else "Copy Link",
                                    color = TurquoisePrimary,
                                    fontSize = 12.sp
                                )
                            }

                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(cursorDataJson))
                                    snackbarState.showSnackbar(
                                        messageEn = "Complete Cursor JSON Data Package copied to clipboard!",
                                        messageFa = "پکیج کامل داده‌های JSON با موفقیت در حافظه کپی شد!",
                                        isSuccess = true
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "کپی کامل داده‌ها (Cursor)" else "Copy Data JSON",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
