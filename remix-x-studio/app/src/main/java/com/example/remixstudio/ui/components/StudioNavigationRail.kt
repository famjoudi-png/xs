package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel
import com.example.remixstudio.ui.viewmodel.WebsiteSection

/**
 * Glassmorphic Left-Side Navigation Rail Component for X Studio OS.
 * Provides quick access to all 8 Studio Hubs, system navigation, and quick tools.
 */
@Composable
fun NavigationRail(
    viewModel: StudioViewModel,
    selectedHub: StudioHub?,
    onSelectHub: (StudioHub) -> Unit,
    isPersian: Boolean,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false,
    onToggleExpand: () -> Unit = {},
    onSelectCms: (() -> Unit)? = null
) {
    StudioNavigationRail(
        viewModel = viewModel,
        selectedHub = selectedHub,
        onSelectHub = onSelectHub,
        isPersian = isPersian,
        modifier = modifier,
        isExpanded = isExpanded,
        onToggleExpand = onToggleExpand,
        onSelectCms = onSelectCms
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioNavigationRail(
    viewModel: StudioViewModel,
    selectedHub: StudioHub?,
    onSelectHub: (StudioHub) -> Unit,
    isPersian: Boolean,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false,
    onToggleExpand: () -> Unit = {},
    onSelectCms: (() -> Unit)? = null
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val animatedWidth by animateDpAsState(
        targetValue = if (isExpanded) 250.dp else 76.dp,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "RailWidthAnimation"
    )

    // Glassmorphic surface container for the left navigation rail
    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(animatedWidth)
            .background(Color(0xEE0B0F1A))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        TurquoisePrimary.copy(alpha = 0.5f),
                        BorderDark,
                        CopperSecondary.copy(alpha = 0.3f)
                    )
                ),
                shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
            )
            .clip(RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // BRAND LOGO HEADER & EXPAND TOGGLE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isExpanded) Arrangement.SpaceBetween else Arrangement.Center
            ) {
                Surface(
                    onClick = {
                        if (isExpanded) {
                            viewModel.navigateTo(Screen.HOME)
                        } else {
                            onToggleExpand()
                        }
                    },
                    modifier = Modifier.size(42.dp),
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, TurquoisePrimary)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "X",
                            color = TurquoisePrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                if (isExpanded) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 10.dp)
                    ) {
                        Text(
                            text = "X STUDIO",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (isPersian) "سیستم عامل" else "Content OS",
                            color = TurquoisePrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    IconButton(
                        onClick = onToggleExpand,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Collapse Rail",
                            tint = TurquoisePrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderDark.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 4.dp))
            Spacer(modifier = Modifier.height(12.dp))

            // TOP NAVIGATION SHORTCUTS (Home, Portal & CMS)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RailShortcutItem(
                    icon = Icons.Default.Dashboard,
                    label = if (isPersian) "داشبورد" else "Dashboard",
                    isSelected = currentScreen == Screen.HOME,
                    isExpanded = isExpanded,
                    onClick = { viewModel.navigateTo(Screen.HOME) }
                )

                RailShortcutItem(
                    icon = Icons.Default.Tune,
                    label = if (isPersian) "مدیریت CMS" else "CMS Engine",
                    isSelected = false,
                    isExpanded = isExpanded,
                    accentColor = TurquoisePrimary,
                    onClick = {
                        viewModel.navigateTo(Screen.HOME)
                        if (onSelectCms != null) {
                            onSelectCms()
                        }
                    }
                )

                RailShortcutItem(
                    icon = Icons.Default.Language,
                    label = if (isPersian) "وب‌سایت" else "Portal",
                    isSelected = currentScreen == Screen.MAIN_WEBSITE,
                    isExpanded = isExpanded,
                    onClick = { viewModel.navigateTo(Screen.MAIN_WEBSITE) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderDark.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 4.dp))
            Spacer(modifier = Modifier.height(12.dp))

            // SECTION HEADER: 8 STUDIO HUBS
            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "هاب‌های ۸گانه" else "8 STUDIO HUBS",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            // SCROLLABLE 8 STUDIO HUBS LIST
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val hubsList = listOf(
                    Triple(StudioHub.X_ARCHITECTURY, Icons.Default.AccountTree, Pair("Architectury", "آرکیتکچری")),
                    Triple(StudioHub.X_CREATIVE, Icons.Default.Palette, Pair("Creative", "کریتیو")),
                    Triple(StudioHub.X_MEDIA, Icons.Default.Podcasts, Pair("Media", "مدیا")),
                    Triple(StudioHub.X_PRODUCTION, Icons.Default.Movie, Pair("Production", "پروداکشن")),
                    Triple(StudioHub.X_DIGITAL, Icons.Default.Devices, Pair("Digital", "دیجیتال")),
                    Triple(StudioHub.X_EXPERIENCE, Icons.Default.TouchApp, Pair("Experience", "اکسپرینس")),
                    Triple(StudioHub.X_ADVERTISING, Icons.Default.Campaign, Pair("Advertising", "ادورتایزینگ")),
                    Triple(StudioHub.X_AI_LAB, Icons.Default.AutoAwesome, Pair("AI Lab", "آزمایشگاه AI"))
                )

                hubsList.forEach { (hub, icon, labels) ->
                    val isSelected = selectedHub == hub
                    val label = if (isPersian) labels.second else labels.first

                    HubRailItem(
                        hub = hub,
                        icon = icon,
                        label = label,
                        isSelected = isSelected,
                        isExpanded = isExpanded,
                        onClick = {
                            onSelectHub(hub)
                            viewModel.navigateToWebsiteSection(WebsiteSection.HUBS, hub)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderDark.copy(alpha = 0.6f), modifier = Modifier.padding(horizontal = 4.dp))
            Spacer(modifier = Modifier.height(12.dp))

            // BOTTOM ACTIONS (AI Remixer, Profile/Auth, Expand Button)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RailShortcutItem(
                    icon = Icons.Default.AutoAwesome,
                    label = if (isPersian) "ریمیکسر AI" else "AI Remixer",
                    isSelected = currentScreen == Screen.AI_REMIXER,
                    isExpanded = isExpanded,
                    accentColor = CopperSecondary,
                    onClick = { viewModel.navigateTo(Screen.AI_REMIXER) }
                )

                RailShortcutItem(
                    icon = if (currentUser?.isGuest == true) Icons.Default.VpnKey else Icons.Default.Person,
                    label = if (currentUser?.isGuest == true) {
                        if (isPersian) "لاگین / ورود" else "Auth"
                    } else {
                        if (isPersian) "پروفایل" else "Profile"
                    },
                    isSelected = currentScreen == Screen.PROFILE || currentScreen == Screen.AUTH,
                    isExpanded = isExpanded,
                    onClick = {
                        if (currentUser?.isGuest == true) {
                            viewModel.navigateTo(Screen.AUTH)
                        } else {
                            viewModel.navigateTo(Screen.PROFILE)
                        }
                    }
                )

                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier
                        .size(48.dp)
                        .padding(4.dp)
                        .background(SurfaceVariantDark, CircleShape)
                        .border(1.dp, BorderDark, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ChevronLeft else Icons.Default.ChevronRight,
                        contentDescription = if (isExpanded) "Collapse Rail" else "Expand Rail",
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HubRailItem(
    hub: StudioHub,
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) TurquoiseContainer else Color.Transparent
    val borderColor = if (isSelected) TurquoisePrimary else Color.Transparent
    val iconColor = if (isSelected) TurquoisePrimary else TextSecondary
    val textColor = if (isSelected) TextPrimary else TextSecondary

    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            if (!isExpanded) {
                PlainTooltip(
                    containerColor = SurfaceDark,
                    contentColor = TextPrimary,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        state = rememberTooltipState()
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            color = backgroundColor,
            shape = RoundedCornerShape(12.dp),
            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, borderColor) else null
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isExpanded) Arrangement.Start else Arrangement.Center
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconColor,
                        modifier = Modifier.size(22.dp)
                    )

                    if (isSelected && !isExpanded) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(6.dp)
                                .background(TurquoisePrimary, CircleShape)
                        )
                    }
                }

                if (isExpanded) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = label,
                        color = textColor,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun RailShortcutItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    isExpanded: Boolean,
    accentColor: Color = TurquoisePrimary,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) SurfaceVariantDark else Color.Transparent
    val iconColor = if (isSelected) accentColor else TextSecondary

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        color = backgroundColor,
        shape = RoundedCornerShape(10.dp),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isExpanded) Arrangement.Start else Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )

            if (isExpanded) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = label,
                    color = if (isSelected) TextPrimary else TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
