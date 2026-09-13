package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.UserProfile
import com.example.remixstudio.ui.theme.*

/**
 * Grouped Top Navigation Toolbar for X Studio OS.
 * Restructures top navigation toolbar into a grouped Scaffold component including:
 * 1. Visible 'CMS Portal' entry point badge with active status indicator.
 * 2. Persistent profile dropdown menu with user claims and roles breakdown.
 * 3. Search icon button with expandable search bar.
 * 4. Active state visibility for administrators.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XStudioGroupedTopAppBar(
    currentUser: UserProfile?,
    isPersian: Boolean,
    isCmsActive: Boolean = true,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onOpenCmsPortal: () -> Unit = {},
    onOpenHomeDashboard: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isSearchExpanded by remember { mutableStateOf(false) }
    var isProfileDropdownExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MidnightBlack.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // LEFT GROUP: Brand & CMS Portal Entry Point
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Logo Box
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { onOpenHomeDashboard() },
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("X", color = TurquoisePrimary, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        }
                    }

                    Column(
                        modifier = Modifier.clickable { onOpenHomeDashboard() }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "X STUDIO",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            // Admin Badge
                            if (currentUser?.hasAdminAccess() == true) {
                                Surface(
                                    color = CopperContainer,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "ADMIN",
                                        color = CopperSecondary,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (isPersian) "سیستم عامل ساخت محتوا" else "Content OS",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // VISIBLE 'CMS PORTAL' ENTRY POINT BADGE WITH ACTIVE INDICATOR
                    Surface(
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenCmsPortal()
                        },
                        color = if (isCmsActive) TurquoiseContainer else SurfaceDark,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, if (isCmsActive) TurquoisePrimary else BorderDark)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(6.dp),
                                color = if (isCmsActive) TurquoisePrimary else Color(0xFF4CAF50),
                                shape = CircleShape
                            ) {}
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "🛠️ پورتال CMS" else "🛠️ CMS Portal",
                                color = if (isCmsActive) TurquoisePrimary else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // RIGHT GROUP: Search Button + Profile Dropdown
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Search Icon Button
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isSearchExpanded = !isSearchExpanded
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Search",
                            tint = if (isSearchExpanded) TurquoisePrimary else TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // PERSISTENT PROFILE DROPDOWN MENU
                    Box {
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isProfileDropdownExpanded = true
                                },
                            color = SurfaceDark,
                            border = BorderStroke(1.5.dp, TurquoisePrimary)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentUser?.displayName?.take(1)?.uppercase() ?: "A",
                                    color = TurquoisePrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        // Profile Dropdown Menu
                        DropdownMenu(
                            expanded = isProfileDropdownExpanded,
                            onDismissRequest = { isProfileDropdownExpanded = false },
                            modifier = Modifier
                                .background(SurfaceDark)
                                .widthIn(min = 220.dp)
                                .border(BorderStroke(1.dp, BorderDark), RoundedCornerShape(12.dp))
                        ) {
                            // Header: User Profile Info & Firestore Roles
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = currentUser?.displayName?.ifEmpty { "Chief Admin" } ?: "Peyman (Chief Admin)",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = currentUser?.email?.ifEmpty { "admin@xstudio.ai" } ?: "joudipeyman@gmail.com",
                                    color = TextMuted,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(color = TurquoiseContainer, shape = RoundedCornerShape(4.dp)) {
                                        Text(
                                            text = "Roles: ${currentUser?.roles?.joinToString(", ") ?: "admin, cms_admin"}",
                                            color = TurquoisePrimary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = BorderDark, thickness = 0.8.dp)

                            DropdownMenuItem(
                                text = { Text(if (isPersian) "🏠 داشبورد اصلی (Home)" else "🏠 Home Dashboard", color = Color.White, fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp)) },
                                onClick = {
                                    isProfileDropdownExpanded = false
                                    onOpenHomeDashboard()
                                }
                            )

                            DropdownMenuItem(
                                text = { Text(if (isPersian) "🛠️ پورتال CMS استودیو" else "🛠️ Studio CMS Portal", color = TurquoisePrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp)) },
                                onClick = {
                                    isProfileDropdownExpanded = false
                                    onOpenCmsPortal()
                                }
                            )

                            DropdownMenuItem(
                                text = { Text(if (isPersian) "👤 تنظیمات پروفایل" else "👤 Profile Settings", color = Color.White, fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(16.dp)) },
                                onClick = {
                                    isProfileDropdownExpanded = false
                                    onOpenProfile()
                                }
                            )

                            HorizontalDivider(color = BorderDark, thickness = 0.8.dp)

                            DropdownMenuItem(
                                text = { Text(if (isPersian) "🚪 خروج از حساب" else "🚪 Sign Out", color = Color(0xFFFF5252), fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp)) },
                                onClick = {
                                    isProfileDropdownExpanded = false
                                    onSignOut()
                                }
                            )
                        }
                    }
                }
            }

            // Expandable Integrated Search Bar Component
            AnimatedVisibility(
                visible = isSearchExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text(if (isPersian) "🔍 جستجو در ماژول‌ها، مشتریان، لاگ‌ها..." else "🔍 Search modules, clients, logs...", color = TextMuted, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            }
        }
    }
}
