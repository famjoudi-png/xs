package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.remixstudio.data.model.*
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.CmsViewModel

/**
 * 1. FLOATING CONTEXTUAL TOOLBAR
 * Floating bottom bar that appears when items/modules are selected.
 * Provides quick access to batch update, batch archive, batch duplicate, and sandbox preview.
 */
@Composable
fun CmsFloatingContextualToolbar(
    selectedIds: Set<String>,
    totalCount: Int,
    isPersian: Boolean,
    onBatchEnable: () -> Unit,
    onBatchDisable: () -> Unit,
    onBatchArchive: () -> Unit,
    onBatchDuplicate: () -> Unit,
    onClearSelection: () -> Unit,
    onBatchExport: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = selectedIds.isNotEmpty(),
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("floating_contextual_toolbar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(TurquoisePrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${selectedIds.size}",
                            color = TurquoisePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        text = if (isPersian) "${selectedIds.size} موارد انتخاب شده" else "${selectedIds.size} Selected",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Batch Enable / Active Button
                    IconButton(
                        onClick = onBatchEnable,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF10B981).copy(alpha = 0.15f))
                            .testTag("batch_enable_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Batch Enable",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Batch Archive Button
                    Button(
                        onClick = onBatchArchive,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF59E0B).copy(alpha = 0.2f),
                            contentColor = Color(0xFFF59E0B)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("batch_archive_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Archive,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "آرشیو" else "Archive",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Batch Duplicate Button
                    Button(
                        onClick = onBatchDuplicate,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TurquoisePrimary.copy(alpha = 0.2f),
                            contentColor = TurquoisePrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("batch_duplicate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "تکثیر" else "Duplicate",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Batch Export JSON Button
                    if (onBatchExport != null) {
                        Button(
                            onClick = onBatchExport,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CopperSecondary.copy(alpha = 0.2f),
                                contentColor = CopperSecondary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("batch_export_json_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "خروجی JSON" else "Export JSON",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Clear selection
                    IconButton(
                        onClick = onClearSelection,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MidnightBlack)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear Selection",
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 2. CONTENT ACTIVITY LOG VIEW
 * Dedicated view tracking all changes made to CMS content, including timestamp, user ID, user name, and action.
 */
@Composable
fun CmsActivityLogView(
    viewModel: CmsViewModel = viewModel(),
    isPersian: Boolean,
    modifier: Modifier = Modifier
) {
    val activityLogs by viewModel.activityLogs.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }

    val filteredLogs = remember(activityLogs, searchQuery, selectedFilter) {
        activityLogs.filter { log ->
            val matchesSearch = log.targetModule.contains(searchQuery, ignoreCase = true) ||
                    log.detailsEn.contains(searchQuery, ignoreCase = true) ||
                    log.detailsFa.contains(searchQuery, ignoreCase = true) ||
                    log.userName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = if (selectedFilter == "ALL") true else log.action == selectedFilter
            matchesSearch && matchesFilter
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TurquoisePrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = TurquoisePrimary
                        )
                    }
                    Column {
                        Text(
                            text = if (isPersian) "📋 لاگ فعالیت و تغییرات محتوا" else "📋 Content Activity & Audit Log",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (isPersian) "ردیابی دقیق تغییرات، کاربر ثبت‌کننده، برچسب زمان و جزئیات بومی" else "Track all content actions, user IDs, timestamps & bilingual audit details",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            if (isPersian) "جستجو در لاگ‌ها، نام کاربر یا ماژول..." else "Search logs, user ID or module...",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = null, tint = TextMuted)
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TurquoisePrimary,
                        unfocusedBorderColor = BorderDark,
                        focusedContainerColor = MidnightBlack,
                        unfocusedContainerColor = MidnightBlack,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("activity_log_search")
                )

                // Action Filter Tags
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val filters = listOf(
                        "ALL" to (if (isPersian) "همه" else "All"),
                        "CREATE" to (if (isPersian) "ایجاد" else "Create"),
                        "UPDATE" to (if (isPersian) "ویرایش" else "Update"),
                        "BATCH_ARCHIVE" to (if (isPersian) "آرشیو" else "Archive"),
                        "BATCH_DUPLICATE" to (if (isPersian) "تکثیر" else "Duplicate")
                    )

                    filters.forEach { (key, label) ->
                        val selected = selectedFilter == key
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = key },
                            label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TurquoisePrimary.copy(alpha = 0.2f),
                                selectedLabelColor = TurquoisePrimary,
                                containerColor = MidnightBlack,
                                labelColor = TextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                selectedBorderColor = TurquoisePrimary,
                                borderColor = BorderDark
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }
        }

        // Activity Logs List
        if (filteredLogs.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HistoryToggleOff,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = if (isPersian) "هیچ لاگ فعالیتی یافت نشد" else "No activity logs found",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp)
            ) {
                items(filteredLogs, key = { it.id }) { log ->
                    ActivityLogItemCard(log = log, isPersian = isPersian)
                }
            }
        }
    }
}

@Composable
fun ActivityLogItemCard(
    log: CmsContentActivityLog,
    isPersian: Boolean
) {
    val actionColor = when (log.action) {
        "CREATE" -> Color(0xFF10B981)
        "UPDATE" -> TurquoisePrimary
        "BATCH_ARCHIVE" -> Color(0xFFF59E0B)
        "BATCH_DUPLICATE" -> Color(0xFF8B5CF6)
        else -> Color(0xFF3B82F6)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Surface(
                        color = actionColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, actionColor.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = log.action,
                            color = actionColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = log.targetModule,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Text(
                    text = log.timestamp,
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Text(
                text = if (isPersian) log.detailsFa else log.detailsEn,
                color = TextPrimary,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${log.userName} (${log.userId})",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

/**
 * 3. TEAM ROLE MANAGER
 * Project owners can assign specific granular permissions (editor, viewer, admin) to team members for individual modules.
 */
@Composable
fun CmsTeamRoleManagerView(
    viewModel: CmsViewModel = viewModel(),
    isPersian: Boolean,
    snackbarState: StudioSnackbarState? = null,
    modifier: Modifier = Modifier
) {
    val teamPermissions by viewModel.teamPermissions.collectAsState()
    val modulesList by viewModel.modulesList.collectAsState()

    var showAddMemberDialog by remember { mutableStateOf(false) }
    var newMemberNameEn by remember { mutableStateOf("") }
    var newMemberNameFa by remember { mutableStateOf("") }
    var newMemberEmail by remember { mutableStateOf("") }
    var newMemberRole by remember { mutableStateOf(CmsUserRole.EDITOR) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TurquoisePrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = TurquoisePrimary
                        )
                    }
                    Column {
                        Text(
                            text = if (isPersian) "🔐 مدیریت سطوح دسترسی اعضای تیم" else "🔐 Team Role & Permissions Manager",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (isPersian) "تعیین نقش‌های جزیی (مدیر، ویرایشگر، بیننده) به تفکیک ماژول‌ها" else "Assign granular roles (Admin, Editor, Viewer) per individual CMS module",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                Button(
                    onClick = { showAddMemberDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_team_permission_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPersian) "عضو جدید" else "Add Member",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Team Members List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
        ) {
            items(teamPermissions, key = { it.id }) { member ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(TurquoisePrimary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (if (isPersian) member.nameFa else member.nameEn).take(1),
                                        color = TurquoisePrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (isPersian) member.nameFa else member.nameEn,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = member.email,
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Global Role Badge
                            Surface(
                                color = TurquoisePrimary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = if (isPersian) member.globalRole.labelFa else member.globalRole.labelEn,
                                    color = TurquoisePrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = BorderDark)

                        // Granular Module Permission Selectors
                        Text(
                            text = if (isPersian) "سطوح دسترسی ماژول‌ها:" else "Module-Specific Permissions:",
                            color = TextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        modulesList.take(4).forEach { mod ->
                            val currentRole = member.modulePermissions[mod.id] ?: member.globalRole

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MidnightBlack)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isPersian) mod.titleFa else mod.titleEn,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    CmsUserRole.values().forEach { r ->
                                        val selected = currentRole == r
                                        Surface(
                                            onClick = {
                                                viewModel.updateTeamMemberPermission(
                                                    memberId = member.id,
                                                    moduleId = mod.id,
                                                    role = r,
                                                    snackbarState = snackbarState
                                                )
                                            },
                                            color = if (selected) TurquoisePrimary else SurfaceDark,
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, if (selected) TurquoisePrimary else BorderDark),
                                            modifier = Modifier.padding(horizontal = 2.dp)
                                        ) {
                                            Text(
                                                text = if (isPersian) r.labelFa.take(8) else r.name,
                                                color = if (selected) Color.Black else TextMuted,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Member Dialog
    if (showAddMemberDialog) {
        Dialog(onDismissRequest = { showAddMemberDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, TurquoisePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = if (isPersian) "افزودن عضو جدید و تعیین دسترسی" else "Add Team Member & Set Role",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    OutlinedTextField(
                        value = newMemberNameEn,
                        onValueChange = { newMemberNameEn = it },
                        label = { Text("Name (English)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newMemberNameFa,
                        onValueChange = { newMemberNameFa = it },
                        label = { Text("نام و نام خانوادگی (فارسی)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newMemberEmail,
                        onValueChange = { newMemberEmail = it },
                        label = { Text("Email Address") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showAddMemberDialog = false }) {
                            Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newMemberNameEn.isNotBlank() && newMemberEmail.isNotBlank()) {
                                    viewModel.addTeamMemberPermission(
                                        nameEn = newMemberNameEn,
                                        nameFa = newMemberNameFa.ifBlank { newMemberNameEn },
                                        email = newMemberEmail,
                                        globalRole = newMemberRole,
                                        snackbarState = snackbarState
                                    )
                                    showAddMemberDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                        ) {
                            Text(if (isPersian) "ثبت" else "Save", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 4. TEMPLATE GALLERY MODULE
 * Allows users to save and reuse CMS data structures and automation workflows as presets for new projects.
 */
@Composable
fun CmsTemplateGalleryView(
    viewModel: CmsViewModel = viewModel(),
    isPersian: Boolean,
    snackbarState: StudioSnackbarState? = null,
    modifier: Modifier = Modifier
) {
    val templatePresets by viewModel.templatePresets.collectAsState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TurquoisePrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Extension,
                            contentDescription = null,
                            tint = TurquoisePrimary
                        )
                    }
                    Column {
                        Text(
                            text = if (isPersian) "🧩 گالری قالب‌های داده و اتوماسیون" else "🧩 CMS Template & Workflow Gallery",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (isPersian) "استفاده مجدد از ساختارهای CMS و اتوماسیون به عنوان الگوی آماده پروژه‌ها" else "Save & reuse pre-built CMS schemas & automation workflows as production presets",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Preset Cards Grid
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
        ) {
            items(templatePresets, key = { it.id }) { preset ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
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
                                Surface(
                                    color = TurquoisePrimary.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = preset.category,
                                        color = TurquoisePrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = if (isPersian) preset.nameFa else preset.nameEn,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        Text(
                            text = if (isPersian) preset.descriptionFa else preset.descriptionEn,
                            color = TextMuted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )

                        // Tags & Fields Summary
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                preset.tags.forEach { tag ->
                                    Surface(
                                        color = MidnightBlack,
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(1.dp, BorderDark)
                                    ) {
                                        Text(
                                            text = "#$tag",
                                            color = TextMuted,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.applyTemplatePreset(preset, snackbarState)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("apply_preset_${preset.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "اعمال قالب" else "Apply Preset",
                                    color = Color.Black,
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

/**
 * 5. EXPANDABLE MODAL VIEW & SANDBOX TESTING AREA FOR CMS MODULE
 * Displays detailed configuration breakdown and a real-time 'sandbox' testing area for live adjustments.
 */
@Composable
fun CmsModuleSandboxModal(
    module: CmsHomepageModule,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onCommitChanges: (titleFa: String, titleEn: String, isEnabled: Boolean) -> Unit
) {
    var titleFa by remember { mutableStateOf(module.titleFa) }
    var titleEn by remember { mutableStateOf(module.titleEn) }
    var isEnabled by remember { mutableStateOf(module.isEnabled) }
    var sandboxTextTest by remember { mutableStateOf(if (isPersian) "تست زنده پیش‌نمایش ماژول در حالت سناریو" else "Real-time sandbox preview text scenario") }
    var testScaleRatio by remember { mutableStateOf(1.0f) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, TurquoisePrimary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("module_sandbox_modal")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(TurquoisePrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(module.icon, contentDescription = null, tint = TurquoisePrimary)
                        }
                        Column {
                            Text(
                                text = if (isPersian) "🔬 محیط سندباکس و تنظیمات ماژول" else "🔬 Module Sandbox & Real-time Config",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = module.id,
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                HorizontalDivider(color = BorderDark)

                // Editable Configuration
                OutlinedTextField(
                    value = titleFa,
                    onValueChange = { titleFa = it },
                    label = { Text(if (isPersian) "عنوان ماژول (فارسی)" else "Module Title (Persian)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = titleEn,
                    onValueChange = { titleEn = it },
                    label = { Text("Module Title (English)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "وضعیت فعال در صفحه اصلی:" else "Homepage Active Status:",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = TurquoisePrimary
                        )
                    )
                }

                // Sandbox Real-time Preview Area
                Card(
                    colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isPersian) "⚡ پیش‌نمایش زنده در محیط سندباکس (Real-time Preview)" else "⚡ Sandbox Real-Time Live Preview",
                                color = TurquoisePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        // Sandbox preview box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceDark)
                                .border(BorderStroke(1.dp, BorderDark), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (isPersian) titleFa else titleEn,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = sandboxTextTest,
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Parameter tester
                        OutlinedTextField(
                            value = sandboxTextTest,
                            onValueChange = { sandboxTextTest = it },
                            label = { Text(if (isPersian) "تست پارامتر دلخواه" else "Test Custom Parameter") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onCommitChanges(titleFa, titleEn, isEnabled)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("commit_sandbox_button")
                    ) {
                        Icon(Icons.Default.Publish, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isPersian) "تایید و اعمال به تولید" else "Commit to Production", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
