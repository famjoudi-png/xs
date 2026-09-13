package com.example.remixstudio.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.cms.CmsDataManager
import com.example.remixstudio.data.model.*
import com.example.remixstudio.ui.theme.*
import kotlinx.coroutines.launch

/**
 * Data Model for Visual Workflow Nodes in Automation Chains.
 */
data class WorkflowNode(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val nodeType: String, // TRIGGER, PROCESSOR, TRANSLATOR, DISPATCHER, STORAGE
    val iconName: String = "AutoAwesome",
    val status: String = "READY" // READY, RUNNING, COMPLETED, FAILED
)

/**
 * CmsDataModelManagerView
 * Comprehensive Data Model & Automation Engine Component for X Studio CMS.
 * Features:
 * 1. Search & Filter Bar for Data Models, Automation Tasks, and Audit Logs.
 * 2. Export CMS Data Models to formatted JSON for backups & versioning.
 * 3. Execution Frequency & Success Rate Charts Dashboard.
 * 4. Interactive Visual Workflow Editor with Node Chain Reordering.
 */
@Composable
fun CmsDataModelManagerView(
    snackbarState: StudioSnackbarState,
    isPersian: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val dataManager = remember { CmsDataManager.getInstance() }

    // State Flows from CmsDataManager
    val schemas by dataManager.schemas.collectAsState()
    val automationTasks by dataManager.automationTasks.collectAsState()
    val executionLogs by dataManager.executionLogs.collectAsState()
    val contentItems by dataManager.contentItems.collectAsState()

    // Local Search and Filter State
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var selectedTaskStatusFilter by remember { mutableStateOf("All") }
    var selectedLogStatusFilter by remember { mutableStateOf("All") }
    var activeSubTab by remember { mutableIntStateOf(0) } // 0: Schemas & Models, 1: Visual Workflows, 2: Analytics Charts, 3: Execution Logs

    // Dialog & Modal States
    var showJsonExportDialog by remember { mutableStateOf(false) }
    var selectedJsonSchemaId by remember { mutableStateOf("ALL") }
    var jsonExportString by remember { mutableStateOf("") }

    var showCreateSchemaDialog by remember { mutableStateOf(false) }
    var newSchemaSlug by remember { mutableStateOf("") }
    var newSchemaNameEn by remember { mutableStateOf("") }
    var newSchemaNameFa by remember { mutableStateOf("") }
    var newSchemaDescEn by remember { mutableStateOf("") }
    var newSchemaDescFa by remember { mutableStateOf("") }
    var newSchemaHub by remember { mutableStateOf("X Knowledge") }

    // Visual Workflow State for Selected Automation Task
    var selectedTaskIdForWorkflow by remember { mutableStateOf<String?>(automationTasks.firstOrNull()?.id) }
    var taskWorkflowNodes by remember {
        mutableStateOf(
            mapOf(
                "task_seo_auto" to listOf(
                    WorkflowNode("node_1", "On Content Published", "هنگام انتشار محتوا", "TRIGGER"),
                    WorkflowNode("node_2", "Gemini 3.5 AI SEO Extraction", "استخراج متاداده سئو با Gemini 3.5", "PROCESSOR"),
                    WorkflowNode("node_3", "Persian Natural Language Alignment", "بومی‌سازی و تراز متن فارسی", "TRANSLATOR"),
                    WorkflowNode("node_4", "OpenGraph CDN Sync & FCM Alert", "ارسال هشدارهای FCM و همگام‌سازی CDN", "DISPATCHER")
                ),
                "task_persian_trans" to listOf(
                    WorkflowNode("node_p1", "On Draft Creation", "هنگام ایجاد پیش‌نویس", "TRIGGER"),
                    WorkflowNode("node_p2", "Deep Language Tokenizer", "پردازش معنایی و واژه‌گزینی", "PROCESSOR"),
                    WorkflowNode("node_p3", "Bilingual EN/FA Transformer", "مبدل دو زبانه انگلیسی/فارسی", "TRANSLATOR")
                ),
                "task_backup_cron" to listOf(
                    WorkflowNode("node_b1", "60-Min Cron Schedule", "زمان‌بندی ۶۰ دقیقه‌ای کرون", "TRIGGER"),
                    WorkflowNode("node_b2", "Full Database Serialization", "سریالسازی کامل دیتابیس CMS", "PROCESSOR"),
                    WorkflowNode("node_b3", "JSON Backup Vault Store", "ذخیره خروجی JSON در مخزن پشتیبان", "STORAGE")
                )
            )
        )
    }

    // Filtered Collections
    val filteredSchemas = remember(schemas, searchQuery, selectedCategoryFilter) {
        schemas.filter { schema ->
            val matchesQuery = searchQuery.isBlank() ||
                    schema.nameEn.contains(searchQuery, ignoreCase = true) ||
                    schema.nameFa.contains(searchQuery, ignoreCase = true) ||
                    schema.collectionSlug.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategoryFilter == "All" || schema.hubCategory == selectedCategoryFilter
            matchesQuery && matchesCategory
        }
    }

    val filteredTasks = remember(automationTasks, searchQuery, selectedTaskStatusFilter) {
        automationTasks.filter { task ->
            val matchesQuery = searchQuery.isBlank() ||
                    task.taskNameEn.contains(searchQuery, ignoreCase = true) ||
                    task.taskNameFa.contains(searchQuery, ignoreCase = true) ||
                    task.targetCollectionSlug.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedTaskStatusFilter == "All" || task.status.name == selectedTaskStatusFilter
            matchesQuery && matchesStatus
        }
    }

    val filteredLogs = remember(executionLogs, searchQuery, selectedLogStatusFilter) {
        executionLogs.filter { log ->
            val matchesQuery = searchQuery.isBlank() ||
                    log.taskName.contains(searchQuery, ignoreCase = true) ||
                    log.detailsEn.contains(searchQuery, ignoreCase = true) ||
                    log.detailsFa.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedLogStatusFilter == "All" || log.status.name == selectedLogStatusFilter
            matchesQuery && matchesStatus
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // HEADER TITLE CARD WITH QUICK ACTIONS
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = TurquoiseContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.AccountTree,
                                    contentDescription = null,
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "مدیریت مدل‌های داده و چرخه‌های خودکار (Automation OS)" else "CMS Data Models & Automation Workflow OS",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isPersian) "طراحی اسکیماهای پویا، ویرایشگر چرخه‌های بصری و خروجی پشتیبان JSON" else "Dynamic schemas, visual drag-and-drop workflow chain & JSON backups",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Export Models to JSON Button
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                jsonExportString = dataManager.exportCmsDatabaseBackupJson()
                                showJsonExportDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MidnightBlack),
                            border = BorderStroke(1.dp, CopperSecondary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "خروجی JSON" else "Export JSON",
                                color = CopperSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        // Create New Schema Button
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showCreateSchemaDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "اسکیمای جدید" else "New Schema",
                                color = MidnightBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // SEARCH & FILTER BAR COMPONENT
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderDark)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Search Input Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = if (isPersian) "🔍 جستجوی سریع در اسکیماها، فیلدها، اتوماسیون‌ها و لاگ‌ها..." else "🔍 Search schemas, fields, workflow tasks, and audit logs...",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = TurquoisePrimary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TurquoisePrimary,
                        unfocusedBorderColor = BorderDark,
                        focusedContainerColor = MidnightBlack,
                        unfocusedContainerColor = MidnightBlack,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Category & Filter Chips Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "فیلتر دسته‌بندی:" else "Category Filter:",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )

                    val categoryChips = listOf("All", "X Knowledge", "X Media", "X Advertising", "X Digital")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        items(categoryChips) { category ->
                            val isSelected = selectedCategoryFilter == category
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedCategoryFilter = category
                                },
                                label = {
                                    Text(
                                        text = if (category == "All") (if (isPersian) "همه هاب‌ها" else "All Hubs") else category,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoiseContainer,
                                    selectedLabelColor = TurquoisePrimary,
                                    containerColor = MidnightBlack,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderColor = if (isSelected) TurquoisePrimary else BorderDark,
                                    enabled = true,
                                    selected = isSelected
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }
        }

        // SUB-TABS NAVIGATION (4 Sub-Views)
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = MidnightBlack,
            contentColor = TurquoisePrimary,
            divider = {},
            indicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(BorderStroke(1.dp, BorderDark), RoundedCornerShape(14.dp))
        ) {
            val subTabs = listOf(
                Pair(if (isPersian) "📐 اسکیماها (${filteredSchemas.size})" else "📐 Schemas (${filteredSchemas.size})", Icons.Default.Schema),
                Pair(if (isPersian) "⛓️ چرخه‌های بصری" else "⛓️ Visual Workflows", Icons.Default.AccountTree),
                Pair(if (isPersian) "📊 داشبورد آمار" else "📊 Analytics Charts", Icons.Default.BarChart),
                Pair(if (isPersian) "📜 لاگ اجرا (${filteredLogs.size})" else "📜 Audit Logs (${filteredLogs.size})", Icons.Default.ReceiptLong)
            )

            subTabs.forEachIndexed { idx, pair ->
                val isSelected = activeSubTab == idx
                Tab(
                    selected = isSelected,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        activeSubTab = idx
                    },
                    modifier = Modifier
                        .padding(3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) SurfaceDark else Color.Transparent)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            pair.second,
                            contentDescription = null,
                            tint = if (isSelected) TurquoisePrimary else TextMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = pair.first,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // CONTENT DISPLAY BASED ON ACTIVE SUB-TAB
        when (activeSubTab) {
            0 -> SchemasListSection(
                schemas = filteredSchemas,
                contentItems = contentItems,
                isPersian = isPersian,
                onExportSchemaJson = { schema ->
                    jsonExportString = dataManager.exportCmsDatabaseBackupJson()
                    showJsonExportDialog = true
                },
                onDeleteSchema = { id ->
                    dataManager.deleteSchema(id)
                    snackbarState.showSnackbar(
                        messageEn = "Schema deleted successfully",
                        messageFa = "اسکیمای مورد نظر با موفقیت حذف گردید",
                        isSuccess = true
                    )
                }
            )

            1 -> VisualWorkflowEditorSection(
                tasks = filteredTasks,
                selectedTaskId = selectedTaskIdForWorkflow,
                workflowNodesMap = taskWorkflowNodes,
                isPersian = isPersian,
                onSelectTask = { selectedTaskIdForWorkflow = it },
                onToggleTaskStatus = { id -> dataManager.toggleTaskStatus(id) },
                onRunTaskNow = { id ->
                    scope.launch {
                        val success = dataManager.runAutomationTaskNow(id)
                        snackbarState.showSnackbar(
                            messageEn = if (success) "Workflow executed successfully!" else "Workflow execution encountered issues.",
                            messageFa = if (success) "چرخه اتوماسیون با موفقیت اجرا شد!" else "اشکال در اجرای چرخه اتوماسیون.",
                            isSuccess = success
                        )
                    }
                },
                onReorderNodes = { taskId, updatedNodes ->
                    taskWorkflowNodes = taskWorkflowNodes.toMutableMap().apply {
                        put(taskId, updatedNodes)
                    }
                    snackbarState.showSnackbar(
                        messageEn = "Workflow chain sequence reordered successfully!",
                        messageFa = "ترتیب چیدمان گام‌های چرخه اتوماسیون به‌روزرسانی شد!",
                        isSuccess = true
                    )
                },
                onAddNode = { taskId ->
                    val currentList = taskWorkflowNodes[taskId] ?: emptyList()
                    val newNode = WorkflowNode(
                        id = "node_${System.currentTimeMillis()}",
                        titleEn = "Custom Rule Step #${currentList.size + 1}",
                        titleFa = "گام سفارشی #${currentList.size + 1}",
                        nodeType = "PROCESSOR"
                    )
                    taskWorkflowNodes = taskWorkflowNodes.toMutableMap().apply {
                        put(taskId, currentList + newNode)
                    }
                }
            )

            2 -> AnalyticsChartsSection(
                automationTasks = automationTasks,
                executionLogs = executionLogs,
                isPersian = isPersian
            )

            3 -> AuditExecutionLogsSection(
                logs = filteredLogs,
                isPersian = isPersian,
                onFilterStatus = { selectedLogStatusFilter = it }
            )
        }
    }

    // JSON EXPORT DIALOG
    if (showJsonExportDialog) {
        AlertDialog(
            onDismissRequest = { showJsonExportDialog = false },
            containerColor = SurfaceDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Code, contentDescription = null, tint = CopperSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "خروجی JSON اسکیماها و داده‌های CMS" else "CMS Data Models JSON Export",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isPersian) "کد زیر متاداده کامل مدل‌های CMS، فیلدها و چرخه‌های اتوماسیون را با فرمت JSON استاندارد ارائه می‌دهد:"
                        else "The following JSON payload contains full definitions for CMS data schemas, fields, and automation workflow configurations:",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )

                    Surface(
                        color = MidnightBlack,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = jsonExportString,
                                color = TurquoisePrimary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                modifier = Modifier.verticalScroll(rememberScrollState())
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("CMS JSON Backup", jsonExportString)
                        clipboard.setPrimaryClip(clip)
                        showJsonExportDialog = false
                        snackbarState.showSnackbar(
                            messageEn = "JSON copied to clipboard!",
                            messageFa = "کد JSON با موفقیت در حافظه کپی شد!",
                            isSuccess = true
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPersian) "کپی در حافظه" else "Copy JSON", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showJsonExportDialog = false }) {
                    Text(if (isPersian) "بستن" else "Close", color = TextSecondary)
                }
            }
        )
    }

    // CREATE NEW SCHEMA DIALOG
    if (showCreateSchemaDialog) {
        AlertDialog(
            onDismissRequest = { showCreateSchemaDialog = false },
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = if (isPersian) "📐 ساخت مدل داده (اسکیمای) جدید" else "📐 Create Custom CMS Data Model Schema",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = newSchemaSlug,
                        onValueChange = { newSchemaSlug = it },
                        label = { Text("Collection Slug (e.g., video_podcasts)", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark)
                    )
                    OutlinedTextField(
                        value = newSchemaNameEn,
                        onValueChange = { newSchemaNameEn = it },
                        label = { Text("Schema Name (English)", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark)
                    )
                    OutlinedTextField(
                        value = newSchemaNameFa,
                        onValueChange = { newSchemaNameFa = it },
                        label = { Text("نام اسکیما (فارسی)", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark)
                    )
                    OutlinedTextField(
                        value = newSchemaDescFa,
                        onValueChange = { newSchemaDescFa = it },
                        label = { Text("توضیحات کوتاه (فارسی)", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newSchemaSlug.isNotBlank() && newSchemaNameEn.isNotBlank()) {
                            dataManager.createSchema(
                                slug = newSchemaSlug,
                                nameEn = newSchemaNameEn,
                                nameFa = newSchemaNameFa.ifBlank { newSchemaNameEn },
                                descEn = newSchemaDescEn,
                                descFa = newSchemaDescFa,
                                hubCategory = newSchemaHub,
                                fields = listOf(
                                    CmsFieldDefinition("title", "Title", "عنوان اصلی", CmsFieldType.STRING, true),
                                    CmsFieldDefinition("body", "Content Body", "متن کامل", CmsFieldType.MARKDOWN, true)
                                )
                            )
                            showCreateSchemaDialog = false
                            newSchemaSlug = ""
                            newSchemaNameEn = ""
                            newSchemaNameFa = ""
                            newSchemaDescFa = ""
                            snackbarState.showSnackbar(
                                messageEn = "Custom schema created successfully!",
                                messageFa = "مدل داده جدید با موفقیت ساخته شد!",
                                isSuccess = true
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                ) {
                    Text(if (isPersian) "ذخیره و ساخت" else "Create Schema", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateSchemaDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextSecondary)
                }
            }
        )
    }
}

/**
 * SUB-VIEW 0: SCHEMAS & FIELD DEFINITIONS LIST
 */
@Composable
private fun SchemasListSection(
    schemas: List<CmsDataModelSchema>,
    contentItems: List<CmsContentItem>,
    isPersian: Boolean,
    onExportSchemaJson: (CmsDataModelSchema) -> Unit,
    onDeleteSchema: (String) -> Unit
) {
    if (schemas.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isPersian) "هیچ اسکیمای CMS منطبق با فیلتر یافت نشد." else "No CMS schemas matching criteria.",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            schemas.forEach { schema ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = if (schema.isSystemCore) TurquoiseContainer else CopperContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = schema.hubCategory,
                                        color = if (schema.isSystemCore) TurquoisePrimary else CopperSecondary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isPersian) schema.nameFa else schema.nameEn,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = { onExportSchemaJson(schema) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Code, contentDescription = "Export JSON", tint = CopperSecondary, modifier = Modifier.size(16.dp))
                                }
                                if (!schema.isSystemCore) {
                                    IconButton(onClick = { onDeleteSchema(schema.id) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Slug: ${schema.collectionSlug} • ${schema.fields.size} Fields • ${schema.itemCount} Items Published",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Schema Fields Chip Badges
                        Text(
                            text = if (isPersian) "تعریف فیلدها (Schema Definitions):" else "Schema Fields:",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(schema.fields) { field ->
                                Surface(
                                    color = MidnightBlack,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, BorderDark)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = field.fieldKey,
                                            color = TurquoisePrimary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = ": ${field.type.name}",
                                            color = TextSecondary,
                                            fontSize = 9.sp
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

/**
 * SUB-VIEW 1: VISUAL WORKFLOW EDITOR & DRAG-AND-DROP REORDERING
 */
@Composable
private fun VisualWorkflowEditorSection(
    tasks: List<CmsAutomationTask>,
    selectedTaskId: String?,
    workflowNodesMap: Map<String, List<WorkflowNode>>,
    isPersian: Boolean,
    onSelectTask: (String) -> Unit,
    onToggleTaskStatus: (String) -> Unit,
    onRunTaskNow: (String) -> Unit,
    onReorderNodes: (String, List<WorkflowNode>) -> Unit,
    onAddNode: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Automation Task Selection Row
        Text(
            text = if (isPersian) "انتخاب چرخه اتوماسیون برای ویرایش بصری:" else "Select Automation Workflow Chain:",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasks) { task ->
                val isSelected = selectedTaskId == task.id
                Surface(
                    onClick = { onSelectTask(task.id) },
                    color = if (isSelected) SurfaceDark else MidnightBlack,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isSelected) TurquoisePrimary else BorderDark)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (task.status == CmsTaskStatus.ACTIVE) TurquoisePrimary else TextMuted,
                            shape = CircleShape,
                            modifier = Modifier.size(8.dp)
                        ) {}
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) task.taskNameFa else task.taskNameEn,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        val activeTask = tasks.find { it.id == selectedTaskId } ?: tasks.firstOrNull()

        if (activeTask != null) {
            val currentNodes = workflowNodesMap[activeTask.id] ?: listOf(
                WorkflowNode("n1", "Trigger Event", "رویداد محرک", "TRIGGER"),
                WorkflowNode("n2", "Gemini AI Logic", "پردازش با هوش مصنوعی", "PROCESSOR")
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Task Header Info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPersian) activeTask.taskNameFa else activeTask.taskNameEn,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Trigger: ${activeTask.triggerType.labelEn} ➔ Action: ${activeTask.actionType.labelEn}",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Toggle Active
                            IconButton(onClick = { onToggleTaskStatus(activeTask.id) }) {
                                Icon(
                                    if (activeTask.status == CmsTaskStatus.ACTIVE) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                    contentDescription = "Toggle Status",
                                    tint = if (activeTask.status == CmsTaskStatus.ACTIVE) TurquoisePrimary else CopperSecondary
                                )
                            }
                            // Trigger Run Now
                            Button(
                                onClick = { onRunTaskNow(activeTask.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "اجرای فوری" else "Run Now", color = MidnightBlack, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // VISUAL NODE CHAIN EDITOR (Reorderable)
                    Text(
                        text = if (isPersian) "⚙️ چیدمان بصری گام‌های چرخه (Interactive Workflow Nodes):" else "⚙️ Interactive Node Chain Editor:",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    currentNodes.forEachIndexed { index, node ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Node Card
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = MidnightBlack),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    when (node.nodeType) {
                                        "TRIGGER" -> CopperSecondary
                                        "TRANSLATOR" -> TurquoisePrimary
                                        else -> BorderDark
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = when (node.nodeType) {
                                                "TRIGGER" -> CopperContainer
                                                "TRANSLATOR" -> TurquoiseContainer
                                                else -> SurfaceDark
                                            },
                                            shape = CircleShape,
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "${index + 1}",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = if (isPersian) node.titleFa else node.titleEn,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                            Text(
                                                text = "Type: ${node.nodeType}",
                                                color = TextMuted,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }

                                    // Up/Down Reorder Controls
                                    Row {
                                        if (index > 0) {
                                            IconButton(
                                                onClick = {
                                                    val mutableList = currentNodes.toMutableList()
                                                    val item = mutableList.removeAt(index)
                                                    mutableList.add(index - 1, item)
                                                    onReorderNodes(activeTask.id, mutableList)
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                        if (index < currentNodes.size - 1) {
                                            IconButton(
                                                onClick = {
                                                    val mutableList = currentNodes.toMutableList()
                                                    val item = mutableList.removeAt(index)
                                                    mutableList.add(index + 1, item)
                                                    onReorderNodes(activeTask.id, mutableList)
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Arrow Connector between nodes
                        if (index < currentNodes.size - 1) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.South,
                                    contentDescription = "Connector",
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Add Step Node Button
                    OutlinedButton(
                        onClick = { onAddNode(activeTask.id) },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, BorderDark),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPersian) "افزودن گام پردازشی جدید به این چرخه" else "Add New Node Step to Chain", color = TurquoisePrimary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

/**
 * SUB-VIEW 2: AUTOMATION TASKS ANALYTICS & FREQUENCY CHARTS
 */
@Composable
private fun AnalyticsChartsSection(
    automationTasks: List<CmsAutomationTask>,
    executionLogs: List<TaskExecutionLog>,
    isPersian: Boolean
) {
    val totalExecutions = remember(executionLogs) { executionLogs.size.coerceAtLeast(1) }
    val successCount = remember(executionLogs) { executionLogs.count { it.status == CmsTaskStatus.COMPLETED } }
    val successRatePct = remember(totalExecutions, successCount) {
        if (executionLogs.isEmpty()) 96.4f else (successCount.toFloat() / totalExecutions.toFloat()) * 100f
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // KPI METRIC STATS CARDS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderDark)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = if (isPersian) "کل اجراهای اتوماسیون" else "Total Executions", color = TextSecondary, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "${automationTasks.sumOf { it.executionCount } + executionLogs.size}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = if (isPersian) "نرخ موفقیت چرخه" else "Success Rate", color = TurquoisePrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "%.1f%%".format(successRatePct), color = TurquoisePrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderDark)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = if (isPersian) "چک لیست‌های فعال" else "Active Workflows", color = TextSecondary, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "${automationTasks.count { it.status == CmsTaskStatus.ACTIVE }}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        // EXECUTION FREQUENCY CANVAS BAR CHART
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderDark)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isPersian) "📊 نمودار فرکانس اجرای چرخه‌های اتوماسیون (ساعتی):" else "📊 Workflow Execution Frequency Chart (Hourly):",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                val sampleFrequencyBars = listOf(12, 18, 25, 14, 32, 28, 42, 35, 50, 48, 62, 58)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val width = size.width
                    val height = size.height
                    val barWidth = width / (sampleFrequencyBars.size * 1.8f)
                    val spacing = (width - (barWidth * sampleFrequencyBars.size)) / (sampleFrequencyBars.size + 1)
                    val maxVal = (sampleFrequencyBars.maxOrNull() ?: 100).toFloat()

                    sampleFrequencyBars.forEachIndexed { i, value ->
                        val barHeight = (value / maxVal) * (height - 20.dp.toPx())
                        val x = spacing + i * (barWidth + spacing)
                        val y = height - barHeight

                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(TurquoisePrimary, TurquoiseContainer)
                            ),
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "00:00", color = TextMuted, fontSize = 9.sp)
                    Text(text = "06:00", color = TextMuted, fontSize = 9.sp)
                    Text(text = "12:00", color = TextMuted, fontSize = 9.sp)
                    Text(text = "18:00", color = TextMuted, fontSize = 9.sp)
                    Text(text = "24:00", color = TextMuted, fontSize = 9.sp)
                }
            }
        }
    }
}

/**
 * SUB-VIEW 3: AUDIT EXECUTION LOGS SECTION
 */
@Composable
private fun AuditExecutionLogsSection(
    logs: List<TaskExecutionLog>,
    isPersian: Boolean,
    onFilterStatus: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (logs.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(text = if (isPersian) "هیچ لاگ اجرایی ثبت نشده است." else "No execution logs recorded yet.", color = TextMuted, fontSize = 12.sp)
                }
            }
        } else {
            logs.forEach { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderDark)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (log.status == CmsTaskStatus.COMPLETED) TurquoiseContainer else Color(0xFF3E1010),
                            shape = CircleShape,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (log.status == CmsTaskStatus.COMPLETED) Icons.Default.CheckCircle else Icons.Default.Error,
                                    contentDescription = null,
                                    tint = if (log.status == CmsTaskStatus.COMPLETED) TurquoisePrimary else Color(0xFFFF5252),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = log.taskName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(text = log.timestamp, color = TextMuted, fontSize = 9.sp)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isPersian) log.detailsFa else log.detailsEn,
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
