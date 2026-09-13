package com.example.remixstudio.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.StudioViewModel

@Composable
fun AuthScreen(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    val isLoading by viewModel.isLoading.collectAsState()
    val currentUserProfile by viewModel.currentUser.collectAsState()

    // Smooth transition state upon successful login
    val isAuthenticated = currentUserProfile != null && currentUserProfile?.uid != "guest_director"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBlack),
        contentAlignment = Alignment.Center
    ) {
        // Ambient background glow
        Box(
            modifier = Modifier
                .size(320.dp)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(
                            TurquoisePrimary.copy(alpha = 0.15f),
                            DeepSpaceNavy.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    )
                )
        )

        AnimatedContent(
            targetState = isAuthenticated,
            transitionSpec = {
                (fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.8f)) togetherWith
                        (fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 1.1f))
            },
            label = "AuthSuccessTransition"
        ) { authenticated ->
            if (authenticated) {
                // Smooth Success Banner upon Login
                Card(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                        .border(1.5.dp, TurquoisePrimary, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(72.dp),
                            color = TurquoiseContainer,
                            shape = androidx.compose.foundation.shape.CircleShape,
                            border = androidx.compose.foundation.BorderStroke(2.dp, TurquoisePrimary)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = if (isPersian) "احراز هویت موفقیت‌آمیز!" else "Authentication Successful!",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (isPersian) "خوش آمدید ${currentUserProfile?.displayName}" else "Welcome, ${currentUserProfile?.displayName}",
                            color = TurquoisePrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 6.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(3.dp),
                            color = TurquoisePrimary,
                            trackColor = SurfaceVariantDark
                        )

                        Text(
                            text = if (isPersian) "در حال انتقال به داشبورد استودیو..." else "Transitioning to X Studio Dashboard...",
                            color = TextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // X Studio Header Logo with Glowing Accent
                    Surface(
                        modifier = Modifier.size(72.dp),
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, TurquoisePrimary)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "X",
                                color = TurquoisePrimary,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isPersian) "سیستم عامل محتوای ایکس استودیو" else "X STUDIO CONTENT OS",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = if (isPersian) "ورود به سیستم و مدیریت پروژه‌ها" else "Sign in to access your creative projects",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(28.dp))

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
                            // Demo Credentials Card
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                color = SurfaceVariantDark,
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isPersian) "اطلاعات لاگین تست (Demo Info)" else "Demo Login Credentials",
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
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (isPersian) "⚡ ورود سریع دمو" else "⚡ Instant Demo",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Email: director@xstudio.ai | Pass: password123",
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            AnimatedContent(
                                targetState = isSignUp,
                                transitionSpec = {
                                    if (targetState) {
                                        (slideInHorizontally(animationSpec = spring(stiffness = Spring.StiffnessLow), initialOffsetX = { it }) + fadeIn()) togetherWith
                                                (slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessLow), targetOffsetX = { -it }) + fadeOut())
                                    } else {
                                        (slideInHorizontally(animationSpec = spring(stiffness = Spring.StiffnessLow), initialOffsetX = { -it }) + fadeIn()) togetherWith
                                                (slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessLow), targetOffsetX = { it }) + fadeOut())
                                    }
                                },
                                label = "AuthFormStateTransition"
                            ) { isSignUpState ->
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (isSignUpState) {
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
                                        Spacer(modifier = Modifier.height(12.dp))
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

                                    Spacer(modifier = Modifier.height(12.dp))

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
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    if (email.isBlank() || password.isBlank()) {
                                        snackbarState.showSnackbar(
                                            messageEn = "Please fill in all email and password fields.",
                                            messageFa = "لطفاً تمامی فیلدهای ایمیل و رمز عبور را پر کنید.",
                                            isSuccess = false
                                        )
                                        return@Button
                                    }
                                    if (isSignUp) {
                                        viewModel.signUpEmail(email, password, name, snackbarState)
                                    } else {
                                        viewModel.signInEmail(email, password, snackbarState)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = MidnightBlack,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isPersian) "در حال احراز هویت..." else "Authenticating...",
                                            color = MidnightBlack,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                } else {
                                    Text(
                                        text = if (isSignUp) {
                                            if (isPersian) "ایجاد حساب کاربری" else "Create Account"
                                        } else {
                                            if (isPersian) "ورود به حساب کاربری" else "Sign In"
                                        },
                                        color = MidnightBlack,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Google Credential Manager API Button
                            OutlinedButton(
                                onClick = {
                                    viewModel.signInWithGoogleCredentialManager(context, snackbarState)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CopperSecondary),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = CopperSecondary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isPersian) "در حال اتصال به Google Credential Manager..." else "Connecting Google Credential Manager...",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = "Google Credential Manager Sign-In",
                                        tint = CopperSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isPersian) "ورود هوشمند با گوگـل (Credential Manager)" else "Google Credential Manager Sign-In",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (isSignUp) {
                                        if (isPersian) "حساب کاربری دارید؟ " else "Already have an account? "
                                    } else {
                                        if (isPersian) "حساب کاربری ندارید؟ " else "Don't have an account? "
                                    },
                                    color = TextSecondary,
                                    fontSize = 13.sp
                                )
                                TextButton(onClick = { isSignUp = !isSignUp }, enabled = !isLoading) {
                                    Text(
                                        text = if (isSignUp) {
                                            if (isPersian) "ورود" else "Sign In"
                                        } else {
                                            if (isPersian) "ثبت‌نام" else "Sign Up"
                                        },
                                        color = TurquoisePrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Guest mode button
                    TextButton(
                        onClick = { viewModel.signInAsGuest(snackbarState) },
                        enabled = !isLoading
                    ) {
                        Text(
                            text = if (isPersian) "ورود به عنوان مهمان (حالت آفلاین)" else "Continue as Guest (Offline Mode)",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
