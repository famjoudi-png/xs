package com.example.remixstudio.ui.components

import androidx.compose.animation.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.UserProfile
import com.example.remixstudio.ui.theme.*

/**
 * AdminGuard Middleware Component for X Studio CMS Portal.
 * Validates user custom claims and Firestore roles before allowing access to CMS dashboard components.
 * Redirects unauthorized users to home dashboard or provides emergency override verification.
 */
@Composable
fun AdminGuard(
    currentUser: UserProfile?,
    isPersian: Boolean,
    onUnauthorizedRedirect: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var masterKeyVerified by remember { mutableStateOf(false) }
    var masterKeyInput by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isAuthorized = (currentUser != null && currentUser.hasAdminAccess()) || masterKeyVerified

    if (isAuthorized) {
        content()
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MidnightBlack)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, Color(0xFFFF5252).copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Shield Icon Badge
                    Surface(
                        modifier = Modifier.size(64.dp),
                        color = Color(0xFF2C1618),
                        shape = CircleShape,
                        border = BorderStroke(2.dp, Color(0xFFFF5252))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin Guard Restricted Access",
                                tint = Color(0xFFFF5252),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    // Title & Description
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isPersian) "🛡️ محافظت امنیتی AdminGuard" else "🛡️ AdminGuard Security Middleware",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isPersian)
                                "دسترسی محدود گردیده است: این بخش نیازمند نقش Admin یا Custom Claim معتبر در دیتابیس Firestore می‌باشد."
                            else
                                "Access Restricted: The CMS Portal requires validated Admin custom claims or specific Firestore roles.",
                            color = TextMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }

                    // User Claims & Firestore Roles Breakdown Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MidnightBlack,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderDark)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isPersian) "کاربر فعلی:" else "User Email:",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = currentUser?.email?.ifEmpty { "مهمان (Guest)" } ?: "مهمان (Unauthenticated)",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isPersian) "نقش‌های Firestore:" else "Firestore Roles:",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = currentUser?.roles?.joinToString(", ") ?: "none",
                                    color = TurquoisePrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isPersian) "اعتبارنامه لازم:" else "Required Claims:",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "roles: ['admin', 'cms_admin']",
                                    color = CopperSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            HorizontalDivider(color = BorderDark, thickness = 0.8.dp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isPersian) "وضعیت بررسی:" else "Guard Validation:",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                                Surface(
                                    color = Color(0xFF3D1619),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "403 UNAUTHORIZED",
                                        color = Color(0xFFFF5252),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Master Passkey Emergency Override Section
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isPersian) "🔑 ورود اضطراری با کلید عبور مدیر (Master Passkey):" else "🔑 Emergency Master Passkey Override:",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = masterKeyInput,
                            onValueChange = {
                                masterKeyInput = it
                                errorMessage = null
                            },
                            placeholder = { Text(if (isPersian) "کلید عبور مدیریت..." else "Enter Admin Master Key...", color = TextMuted) },
                            singleLine = true,
                            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                    Icon(
                                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Passkey Visibility",
                                        tint = TextMuted
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = BorderDark,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        errorMessage?.let { err ->
                            Text(text = err, color = Color(0xFFFF5252), fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (masterKeyInput.trim() == "X-STUDIO-ADMIN-2026" || masterKeyInput.trim() == "admin123") {
                                    masterKeyVerified = true
                                } else {
                                    errorMessage = if (isPersian) "کلید عبور اشتباه است!" else "Invalid Master Passkey!"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Icon(Icons.Default.VpnKey, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "تایید کلید و ورود به CMS" else "Verify Passkey & Grant Access",
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Redirect to Home Dashboard Primary CTA Button
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUnauthorizedRedirect()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, CopperSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "انتقال به داشبورد اصلی (Home Dashboard)" else "Redirect to Home Dashboard",
                            color = CopperSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
