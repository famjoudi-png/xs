package com.example.remixstudio.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    val userProfile by viewModel.currentUser.collectAsState()
    val projects by viewModel.projects.collectAsState()

    var displayNameInput by remember(userProfile) { mutableStateOf(userProfile?.displayName ?: "") }
    var roleInput by remember(userProfile) { mutableStateOf(userProfile?.hubRole ?: "Creative Director") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isPersian) "تنظیمات و پروفایل کاربر" else "User Profile & Settings",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User Avatar Box
            Surface(
                modifier = Modifier.size(90.dp),
                shape = CircleShape,
                color = SurfaceVariantDark,
                border = androidx.compose.foundation.BorderStroke(2.dp, TurquoisePrimary)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar",
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Text(
                text = userProfile?.displayName ?: "Guest Director",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = userProfile?.email ?: "guest@xstudio.internal",
                color = TextSecondary,
                fontSize = 13.sp
            )

            Surface(
                color = if (userProfile?.isGuest == true) CopperContainer else TurquoiseContainer,
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (userProfile?.isGuest == true) CopperSecondary else TurquoisePrimary
                )
            ) {
                Text(
                    text = if (userProfile?.isGuest == true) {
                        if (isPersian) "حالت مهمان (آفلاین)" else "Guest Director (Offline)"
                    } else {
                        if (isPersian) "عضو رسمی ایکس استودیو" else "Firebase Authenticated Member"
                    },
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            // DYNAMIC THEME SWITCHER CARD
            val currentThemeMode by viewModel.themeMode.collectAsState()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Theme Switcher",
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "تم و ظاهر برنامه" else "App Theme Mode",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = if (isPersian) currentThemeMode.labelFa else currentThemeMode.labelEn,
                            color = TurquoisePrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = if (isPersian) "انتخاب بین پیش‌فرض سیستم، حالت روشن و حالت تاریک با پیکربندی Material3:" else "Choose between System Default, Light Mode, and Dark Mode using Material3 configuration:",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.values().forEach { mode ->
                            val isSelected = currentThemeMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                onClick = { viewModel.setThemeMode(mode) },
                                color = if (isSelected) TurquoisePrimary else SurfaceVariantDark,
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) TurquoisePrimary else BorderDark
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = when (mode) {
                                            ThemeMode.SYSTEM -> Icons.Default.SettingsSuggest
                                            ThemeMode.LIGHT -> Icons.Default.LightMode
                                            ThemeMode.DARK -> Icons.Default.DarkMode
                                        },
                                        contentDescription = null,
                                        tint = if (isSelected) MidnightBlack else TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPersian) mode.labelFa else mode.labelEn,
                                        color = if (isSelected) MidnightBlack else TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // PROFILE EDITABLE PREFERENCES SECTION
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isPersian) "ویرایش نام و ترجیحات پروفایل" else "Update Display Name & Preferences",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = displayNameInput,
                        onValueChange = { displayNameInput = it },
                        label = { Text(if (isPersian) "نام نمایش داده‌شده" else "Display Name", color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = TurquoisePrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = roleInput,
                        onValueChange = { roleInput = it },
                        label = { Text(if (isPersian) "نقش و تخصص" else "Hub Role / Specialty", color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Default.WorkOutline, contentDescription = null, tint = CopperSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CopperSecondary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            viewModel.updateProfilePreferences(displayNameInput, roleInput, snackbarState)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "ذخیره تغییرات پروفایل" else "Save Profile Settings",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Stats Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "${projects.size}", color = TurquoisePrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(text = if (isPersian) "پروژه‌ها" else "Projects", color = TextSecondary, fontSize = 12.sp)
                    }
                    Divider(
                        modifier = Modifier
                            .height(36.dp)
                            .width(1.dp),
                        color = BorderDark
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "8", color = CopperSecondary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(text = if (isPersian) "هاب‌های فعال" else "Active Hubs", color = TextSecondary, fontSize = 12.sp)
                    }
                    Divider(
                        modifier = Modifier
                            .height(36.dp)
                            .width(1.dp),
                        color = BorderDark
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (userProfile?.isGuest == true) "Local" else "Cloud",
                            color = SuccessGreen,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = if (isPersian) "پایگاه داده" else "Database", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.signOut(snackbarState) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorContainerRed),
                border = androidx.compose.foundation.BorderStroke(1.dp, ErrorRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Logout, contentDescription = "Sign Out", tint = ErrorRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPersian) "خروج از حساب کاربری" else "Sign Out of X Studio",
                    color = ErrorRed,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
