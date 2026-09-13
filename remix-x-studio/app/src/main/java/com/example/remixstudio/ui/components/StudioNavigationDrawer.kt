package com.example.remixstudio.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.WebsiteSection
import com.example.remixstudio.ui.viewmodel.StudioViewModel

@Composable
fun StudioDrawerContent(
    viewModel: StudioViewModel,
    isPersian: Boolean,
    onCloseDrawer: () -> Unit,
    onSelectHub: ((StudioHub) -> Unit)? = null,
    onSelectCms: (() -> Unit)? = null
) {
    val currentUser by viewModel.currentUser.collectAsState()
    var hubsExpanded by remember { mutableStateOf(true) }
    var layersExpanded by remember { mutableStateOf(true) }
    var quickActionsExpanded by remember { mutableStateOf(true) }

    ModalDrawerSheet(
        drawerContainerColor = SurfaceDark,
        drawerContentColor = TextPrimary,
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceDark)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // DRAWER HEADER
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TurquoisePrimary, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            color = TurquoiseContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("X", color = TurquoisePrimary, fontWeight = FontWeight.Black, fontSize = 20.sp)
                            }
                        }

                        IconButton(onClick = onCloseDrawer, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close Drawer", tint = TextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            color = SurfaceDark,
                            shape = CircleShape,
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, TurquoisePrimary)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (currentUser?.displayName?.take(1) ?: "X").uppercase(),
                                    color = TurquoisePrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = currentUser?.displayName ?: "Guest Director",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = TurquoiseContainer,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (currentUser?.isAdmin == true) "ADMIN" else "GUEST",
                                        color = TurquoisePrimary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = currentUser?.email ?: "director@xstudio.ai",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )

                            Text(
                                text = currentUser?.hubRole ?: "Chief Creative Director",
                                color = CopperSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // DYNAMIC THEME TOGGLE SEGMENT CONTROL
                    val currentThemeMode by viewModel.themeMode.collectAsState()
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = SurfaceDark,
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val options = listOf(
                                Triple(ThemeMode.DARK, if (isPersian) "تاریک" else "Dark", Icons.Default.NightsStay),
                                Triple(ThemeMode.LIGHT, if (isPersian) "روشن" else "Light", Icons.Default.WbSunny),
                                Triple(ThemeMode.SYSTEM, if (isPersian) "سیستم" else "Auto", Icons.Default.SettingsSuggest)
                            )
                            options.forEach { (mode, label, icon) ->
                                val selected = currentThemeMode == mode
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { viewModel.setThemeMode(mode) },
                                    color = if (selected) TurquoisePrimary else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (selected) MidnightBlack else TextSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = label,
                                            color = if (selected) MidnightBlack else TextSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // SIGN OUT BUTTON
                    OutlinedButton(
                        onClick = {
                            viewModel.signOut()
                            onCloseDrawer()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5252)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF5252).copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Sign Out",
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "خروج از حساب کاربری" else "Sign Out",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TREE ITEM 1: X STUDIO HUBS (۸ هاب اصلی)
            TreeCategoryHeader(
                title = if (isPersian) "هاب‌های اصلی (X Hubs)" else "X Studio Hubs (8)",
                icon = Icons.Default.AccountTree,
                isExpanded = hubsExpanded,
                onToggle = { hubsExpanded = !hubsExpanded }
            )

            AnimatedVisibility(
                visible = hubsExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 8.dp)) {
                    val hubItems = listOf(
                        Triple(StudioHub.X_ARCHITECTURY, if (isPersian) "X Architectury (معماری برند)" else "X Architectury", Icons.Default.AccountTree),
                        Triple(StudioHub.X_CREATIVE, if (isPersian) "X Creative (استراتژی خلاق)" else "X Creative", Icons.Default.Palette),
                        Triple(StudioHub.X_MEDIA, if (isPersian) "X Media (شبکه رسانه)" else "X Media", Icons.Default.Podcasts),
                        Triple(StudioHub.X_PRODUCTION, if (isPersian) "X Production (تولید ویدیو AI)" else "X Production", Icons.Default.Movie),
                        Triple(StudioHub.X_DIGITAL, if (isPersian) "X Digital (محصول دیجیتال)" else "X Digital", Icons.Default.Devices),
                        Triple(StudioHub.X_EXPERIENCE, if (isPersian) "X Experience (طراحی تجربه)" else "X Experience", Icons.Default.TouchApp),
                        Triple(StudioHub.X_ADVERTISING, if (isPersian) "X Advertising (کمپین‌ها)" else "X Advertising", Icons.Default.Campaign),
                        Triple(StudioHub.X_AI_LAB, if (isPersian) "X AI Lab (آزمایشگاه AI)" else "X AI Lab", Icons.Default.AutoAwesome)
                    )

                    for (item in hubItems) {
                        val hub = item.first
                        val title = item.second
                        val icon = item.third
                        TreeSubLeafItem(
                            title = title,
                            icon = icon,
                            onClick = {
                                viewModel.navigateToWebsiteSection(WebsiteSection.HUBS, hub)
                                if (onSelectHub != null) {
                                    onSelectHub(hub)
                                }
                                onCloseDrawer()
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderDark, modifier = Modifier.padding(vertical = 12.dp))

            // TREE ITEM 2: PARALLEL LAYERS & NODES (لایه‌های موازی)
            TreeCategoryHeader(
                title = if (isPersian) "لایه‌های موازی (Parallel Layers)" else "Parallel Nodes",
                icon = Icons.Default.Hub,
                isExpanded = layersExpanded,
                onToggle = { layersExpanded = !layersExpanded }
            )

            AnimatedVisibility(
                visible = layersExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 8.dp)) {
                    val parallelItems = listOf(
                        Triple(if (isPersian) "X Nexus (ثبت بریف & پیگیری)" else "X Nexus (Intake & Tracking)", Icons.Default.AssignmentReturn, WebsiteSection.NEXUS),
                        Triple(if (isPersian) "X Academy (آموزش & مدارک)" else "X Academy (Courses & Certs)", Icons.Default.School, WebsiteSection.ACADEMY),
                        Triple(if (isPersian) "X Store (دارایی‌های دیجیتال & پرامپت)" else "X Store (Digital Assets & Prompts)", Icons.Default.ShoppingBag, WebsiteSection.STORE),
                        Triple(if (isPersian) "X Venture (سرمایه‌گذاری & شتاب‌دهی)" else "X Venture (Funding & Growth)", Icons.Default.TrendingUp, WebsiteSection.VENTURE),
                        Triple(if (isPersian) "مشتریان & برندها (Clients & Wall)" else "Clients & Partner Wall", Icons.Default.Verified, WebsiteSection.CLIENTS),
                        Triple(if (isPersian) "آرشیو نمونه پروژه‌ها (Portfolio)" else "Portfolio & Showcase", Icons.Default.FolderSpecial, WebsiteSection.PORTFOLIO),
                        Triple(if (isPersian) "X Network (شبکه متخصصان)" else "X Network (Experts & Partners)", Icons.Default.Groups, WebsiteSection.NETWORK),
                        Triple(if (isPersian) "ارتباط با ما & مشاوره (Contact)" else "Contact & Discovery Call", Icons.Default.ContactPhone, WebsiteSection.CONTACT)
                    )

                    parallelItems.forEach { (title, icon, targetSection) ->
                        TreeSubLeafItem(
                            title = title,
                            icon = icon,
                            onClick = {
                                viewModel.navigateToWebsiteSection(targetSection)
                                onCloseDrawer()
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderDark, modifier = Modifier.padding(vertical = 12.dp))

            // TREE ITEM 3: QUICK ACTIONS & TOOLS (دسترسی سریع)
            TreeCategoryHeader(
                title = if (isPersian) "دسترسی سریع & ابزارها" else "Quick Actions & Tools",
                icon = Icons.Default.FlashOn,
                isExpanded = quickActionsExpanded,
                onToggle = { quickActionsExpanded = !quickActionsExpanded }
            )

            AnimatedVisibility(
                visible = quickActionsExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 8.dp)) {
                    TreeSubLeafItem(
                        title = if (isPersian) "🛠️ مدیریت CMS و محتوا (ادمین)" else "🛠️ Site CMS Engine (Admin)",
                        icon = Icons.Default.Tune,
                        onClick = {
                            viewModel.navigateTo(Screen.HOME)
                            if (onSelectCms != null) {
                                onSelectCms()
                            }
                            onCloseDrawer()
                        }
                    )

                    TreeSubLeafItem(
                        title = if (isPersian) "داشبورد سیستم عامل (Studio OS)" else "Studio OS Dashboard",
                        icon = Icons.Default.Dashboard,
                        onClick = {
                            viewModel.navigateTo(Screen.HOME)
                            onCloseDrawer()
                        }
                    )

                    TreeSubLeafItem(
                        title = if (isPersian) "وب‌سایت اصلی (X Studio Portal)" else "Official Portal",
                        icon = Icons.Default.Language,
                        onClick = {
                            viewModel.navigateTo(Screen.MAIN_WEBSITE)
                            onCloseDrawer()
                        }
                    )

                    TreeSubLeafItem(
                        title = if (isPersian) "موتور هوش مصنوعی (AI Remixer)" else "AI Remixer Engine",
                        icon = Icons.Default.AutoAwesome,
                        onClick = {
                            viewModel.navigateTo(Screen.AI_REMIXER)
                            onCloseDrawer()
                        }
                    )

                    TreeSubLeafItem(
                        title = if (isPersian) "کتابخانه جامع پرامپت‌ها (Prompt Library)" else "Universal Prompt Library",
                        icon = Icons.Default.MenuBook,
                        onClick = {
                            viewModel.navigateToWebsiteSection(WebsiteSection.STORE)
                            onCloseDrawer()
                        }
                    )

                    TreeSubLeafItem(
                        title = if (isPersian) "موتور دانش & ایجنت‌ها (Knowledge & Intelligence)" else "Knowledge & AI Matrix",
                        icon = Icons.Default.Psychology,
                        onClick = {
                            viewModel.navigateToWebsiteSection(WebsiteSection.ACADEMY)
                            onCloseDrawer()
                        }
                    )

                    TreeSubLeafItem(
                        title = if (isPersian) "تست خطا و اسنک‌بار (Error Handler)" else "Error Handler Tester",
                        icon = Icons.Default.BugReport,
                        onClick = {
                            viewModel.navigateTo(Screen.ERROR_TESTER)
                            onCloseDrawer()
                        }
                    )

                    TreeSubLeafItem(
                        title = if (isPersian) "مدیریت حساب و لاگین" else "Auth & Credentials",
                        icon = Icons.Default.VpnKey,
                        onClick = {
                            viewModel.navigateTo(Screen.AUTH)
                            onCloseDrawer()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun TreeCategoryHeader(
    title: String,
    icon: ImageVector,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        color = SurfaceVariantDark,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TreeSubLeafItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(CopperSecondary, RoundedCornerShape(3.dp))
        )
        Spacer(modifier = Modifier.width(10.dp))
        Icon(imageVector = icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal
        )
    }
}
