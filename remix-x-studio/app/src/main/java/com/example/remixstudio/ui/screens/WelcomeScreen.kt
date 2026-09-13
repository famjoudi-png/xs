package com.example.remixstudio.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.components.GlassCard
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel

@Composable
fun WelcomeScreen(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean,
    onNavigateToDashboard: () -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("director@xstudio.ai") }
    var password by remember { mutableStateOf("password123") }
    var name by remember { mutableStateOf("") }

    val isLoading by viewModel.isLoading.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    // Auto-navigate to Hub Dashboard if already authenticated
    LaunchedEffect(currentUser) {
        if (currentUser != null && !currentUser!!.isGuest) {
            // Logged in user enters dashboard directly
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // X STUDIO EMBLEM & TITLE
            Surface(
                modifier = Modifier.size(80.dp),
                color = TurquoiseContainer,
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(2.dp, TurquoisePrimary)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "X",
                        color = TurquoisePrimary,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isPersian) "ایکس استودیو — سیستم عامل اکوسیستم خلاق" else "X STUDIO — CREATIVE AI OPERATING SYSTEM",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (isPersian) "پلتفرم یکپارچه تولید محتوا، معماری برند و محصولات دیجیتال" else "Unified Platform for Content Generation, Brand Architecture & Digital Products",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, bottom = 24.dp)
            )

            // 8 STUDIO HUBS PREVIEW MARQUEE BAR
            Text(
                text = if (isPersian) "هاب‌های ۸گانه اکوسیستم ایکس استودیو:" else "The 8 Ecosystem Studio Hubs:",
                color = TurquoisePrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(StudioHub.values()) { hub ->
                    Surface(
                        color = SurfaceVariantDark,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(TurquoisePrimary, RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) hub.titleFa else hub.titleEn,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // AUTHENTICATION FORM CARD
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color(0xDD111728)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isSignUp) {
                            if (isPersian) "عضویت در اکوسیستم ایکس استودیو" else "Join X Studio Ecosystem"
                        } else {
                            if (isPersian) "ورود به سیستم عامل ایکس استودیو" else "Sign In to X Studio OS"
                        },
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Demo Credentials helper pill
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        color = SurfaceVariantDark,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (isPersian) "اکانت تست مدیر:" else "Demo Account:",
                                    color = CopperSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "director@xstudio.ai | pass: password123",
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )
                            }

                            TextButton(
                                onClick = {
                                    email = "director@xstudio.ai"
                                    password = "password123"
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isPersian) "تکمیل خودکار" else "Fill Demo",
                                    color = TurquoisePrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (isSignUp) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(if (isPersian) "نام و نام خانوادگی" else "Full Name", color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = BorderDark,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(if (isPersian) "پست الکترونیک" else "Email Address", color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = TurquoisePrimary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (isPersian) "رمز عبور" else "Password", color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TurquoisePrimary) },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Primary Auth Button
                    Button(
                        onClick = {
                            if (email.isBlank() || password.isBlank()) {
                                snackbarState.showSnackbar(
                                    messageEn = "Please fill in email and password fields.",
                                    messageFa = "لطفاً ایمیل و رمز عبور را وارد کنید.",
                                    isSuccess = false
                                )
                                return@Button
                            }
                            if (isSignUp) {
                                viewModel.signUpEmail(email, password, name, snackbarState)
                            } else {
                                viewModel.signInEmail(email, password, snackbarState)
                            }
                            onNavigateToDashboard()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading
                    ) {
                        Text(
                            text = if (isSignUp) {
                                if (isPersian) "ایجاد حساب & ورود به داشبورد" else "Create Account & Enter Dashboard"
                            } else {
                                if (isPersian) "ورود به سیستم عامل" else "Sign In to Dashboard"
                            },
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Guest / Direct Entrance Button
                    OutlinedButton(
                        onClick = {
                            viewModel.signInAsGuest(snackbarState)
                            onNavigateToDashboard()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CopperSecondary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Explore, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "ورود مستقیم مدیر مهمان (تست سریع)" else "Enter as Guest Director (Instant Access)",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isSignUp) {
                                if (isPersian) "حساب دارید؟ " else "Already registered? "
                            } else {
                                if (isPersian) "حساب جدید می‌خواهید؟ " else "Need a new account? "
                            },
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        TextButton(onClick = { isSignUp = !isSignUp }) {
                            Text(
                                text = if (isSignUp) (if (isPersian) "ورود" else "Sign In") else (if (isPersian) "ثبت‌نام" else "Sign Up"),
                                color = TurquoisePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
