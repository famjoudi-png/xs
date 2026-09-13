package com.example.remixstudio.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.StudioViewModel

/**
 * LoginScreen Composable.
 * Handles user authentication flows including Email/Password Login,
 * Account Registration (Sign Up), Google Sign-In, and Guest Access.
 */
@Composable
fun LoginScreen(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }

    var isGoogleAuthLoading by remember { mutableStateOf(false) }
    val isLoading by viewModel.isLoading.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    // Reset google loading state when global loading completes
    LaunchedEffect(isLoading) {
        if (!isLoading) {
            isGoogleAuthLoading = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBlack)
            .testTag("login_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Brand Logo Header
            Surface(
                modifier = Modifier.size(68.dp),
                color = TurquoiseContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(2.dp, TurquoisePrimary)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "X",
                        color = TurquoisePrimary,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isPersian) "سامانه مدیریت محتوای ایکس استودیو" else "X STUDIO CONTENT OS",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Text(
                text = if (isPersian) "ورود به حساب جهت مدیریت CMS و پروژه‌ها" else "Sign in to manage CMS and creative projects",
                color = TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Main Auth Card Container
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
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Demo Account Auto-Fill Banner
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        color = SurfaceVariantDark,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isPersian) "ورود تست ادمین (Demo)" else "Demo Admin Sign-In",
                                    color = CopperSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Button(
                                    onClick = {
                                        email = "director@xstudio.ai"
                                        password = "password123"
                                        viewModel.signInEmail("director@xstudio.ai", "password123", snackbarState)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary, contentColor = MidnightBlack),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("demo_sign_in_button")
                                ) {
                                    Text(
                                        text = if (isPersian) "⚡ ورود فوری دمو" else "⚡ Instant Login",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "director@xstudio.ai | password123",
                                color = TextMuted,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    // Interactive Input Form
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimatedVisibility(visible = isRegisterMode) {
                            Column {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text(if (isPersian) "نام و نام خانوادگی" else "Full Name") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TurquoisePrimary) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                        .testTag("full_name_input")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text(if (isPersian) "پست الکترونیک (ایمیل)" else "Email Address") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = TurquoisePrimary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = BorderDark,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = TextPrimary
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("email_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(if (isPersian) "رمز عبور" else "Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TurquoisePrimary) },
                            visualTransformation = PasswordVisualTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = BorderDark,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = TextPrimary
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Submit Action Button
                    Button(
                        onClick = {
                            if (email.isBlank() || password.isBlank()) {
                                snackbarState.showSnackbar(
                                    messageEn = "Please enter your email and password.",
                                    messageFa = "لطفاً ایمیل و رمز عبور را وارد نمایید.",
                                    isSuccess = false
                                )
                                return@Button
                            }
                            if (isRegisterMode) {
                                viewModel.signUpEmail(email, password, fullName, snackbarState)
                            } else {
                                viewModel.signInEmail(email, password, snackbarState)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_in_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MidnightBlack,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "در حال اتصال به سرور..." else "Authenticating...",
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        } else {
                            Text(
                                text = if (isRegisterMode) {
                                    if (isPersian) "ثبت‌نام و ایجاد حساب" else "Register Account"
                                } else {
                                    if (isPersian) "ورود به سامانه" else "Sign In"
                                },
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Google Sign-In Integration Trigger with Google Credential Manager
                    OutlinedButton(
                        onClick = {
                            isGoogleAuthLoading = true
                            viewModel.signInWithGoogleCredentialManager(context, snackbarState)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_sign_in_button"),
                        border = BorderStroke(1.dp, CopperSecondary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading && !isGoogleAuthLoading
                    ) {
                        if (isGoogleAuthLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = CopperSecondary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "در حال احراز هویت با گوگل..." else "Connecting with Google...",
                                color = CopperSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Google Sign-In",
                                tint = CopperSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "ورود با گوگل (Google Sign-In)" else "Sign in with Google",
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    }

                    AnimatedVisibility(visible = isGoogleAuthLoading || isLoading) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        ) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth().height(2.dp),
                                color = TurquoisePrimary,
                                trackColor = SurfaceVariantDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isPersian) "🔒 احراز هویت امن فایرباس / Google OAuth 2.0" else "🔒 Secure Firebase Auth & OAuth 2.0 active",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Switch Mode Text Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isRegisterMode) {
                                if (isPersian) "قبلاً ثبت‌نام کرده‌اید؟ " else "Already registered? "
                            } else {
                                if (isPersian) "حساب جدید نیاز دارید؟ " else "Need an account? "
                            },
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        TextButton(
                            onClick = { isRegisterMode = !isRegisterMode },
                            modifier = Modifier.testTag("switch_auth_mode_button")
                        ) {
                            Text(
                                text = if (isRegisterMode) {
                                    if (isPersian) "ورود به حساب" else "Sign In"
                                } else {
                                    if (isPersian) "ثبت نام جدید" else "Register"
                                },
                                color = TurquoisePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Guest Mode Shortcut
            TextButton(
                onClick = { viewModel.signInAsGuest(snackbarState) },
                enabled = !isLoading,
                modifier = Modifier.testTag("guest_login_button")
            ) {
                Text(
                    text = if (isPersian) "ادامه به عنوان مهمان (بدون ثبت‌نام)" else "Continue as Guest (Offline Mode)",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}
