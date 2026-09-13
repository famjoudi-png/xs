package com.example.remixstudio.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.data.model.ProjectVersion
import com.example.remixstudio.ui.components.*
import com.example.remixstudio.ui.components.ProjectPdfExportModalDialog
import com.example.remixstudio.ui.components.ProjectTemplatesLibrary
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.components.VoiceCommandModalDialog
import com.example.remixstudio.ui.components.XStudioKnowledgeBaseBrowser
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectEditorScreen(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    val project by viewModel.selectedProject.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var title by remember(project) { mutableStateOf(project?.title ?: "") }
    var description by remember(project) { mutableStateOf(project?.description ?: "") }
    var content by remember(project) { mutableStateOf(project?.content ?: "") }
    var selectedHub by remember(project) { mutableStateOf(project?.hub ?: StudioHub.X_CREATIVE) }
    var selectedStatus by remember(project) { mutableStateOf(project?.status ?: ProjectStatus.DRAFT) }
    var coverStylePrompt by remember(project) { mutableStateOf(project?.coverStylePrompt ?: "") }
    var tags by remember(project) { mutableStateOf(project?.tags ?: emptyList()) }
    var newTagInput by remember { mutableStateOf("") }
    var geminiPrompt by remember { mutableStateOf("") }

    val isModified = title != (project?.title ?: "") ||
            description != (project?.description ?: "") ||
            content != (project?.content ?: "") ||
            selectedHub != (project?.hub ?: StudioHub.X_CREATIVE) ||
            selectedStatus != (project?.status ?: ProjectStatus.DRAFT) ||
            coverStylePrompt != (project?.coverStylePrompt ?: "") ||
            tags != (project?.tags ?: emptyList<String>())

    // Undo / Redo Stack State for Content
    val undoStack = remember { mutableStateListOf<String>() }
    val redoStack = remember { mutableStateListOf<String>() }

    fun updateContent(newContent: String) {
        if (newContent != content) {
            undoStack.add(content)
            content = newContent
            redoStack.clear()
        }
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            redoStack.add(content)
            content = undoStack.removeAt(undoStack.lastIndex)
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            undoStack.add(content)
            content = redoStack.removeAt(redoStack.lastIndex)
        }
    }

    // Modal Dialog States
    var showVersionHistoryDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showVoiceModalDialog by remember { mutableStateOf(false) }
    var showPdfModalDialog by remember { mutableStateOf(false) }
    var showClientDeliverableDialog by remember { mutableStateOf(false) }
    var showAccessControlDialog by remember { mutableStateOf(false) }
    var showAddCollaboratorDialog by remember { mutableStateOf(false) }
    var exportFormatJson by remember { mutableStateOf(true) }
    var showGeminiIdeasSheet by remember { mutableStateOf(false) }
    var ideasChatHistory by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var ideasInputText by remember { mutableStateOf("") }
    var isIdeasLoading by remember { mutableStateOf(false) }

    // Project Navigation Tab State: 0 = Editor, 1 = Executive Summary, 2 = Knowledge Base
    var selectedProjectTab by remember { mutableStateOf(0) }
    var isEditMode by remember { mutableStateOf(false) }
    var isRichPreviewActive by remember { mutableStateOf(false) }

    fun applyFormatting(prefix: String, suffix: String = "") {
        val newText = if (content.isEmpty()) {
            "$prefix$suffix"
        } else {
            "$content\n$prefix$suffix"
        }
        updateContent(newText)
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val draftPrefsManager = remember { com.example.remixstudio.data.preferences.ProjectDraftPreferencesManager(context) }

    // Auto-save draft state to DataStore as user edits
    LaunchedEffect(title, description, content, selectedHub, selectedStatus, tags) {
        val currProj = project
        if (currProj != null && isModified) {
            kotlinx.coroutines.delay(1500)
            draftPrefsManager.saveEditorDraft(
                projectId = currProj.id,
                title = title,
                description = description,
                content = content,
                hub = selectedHub.name,
                status = selectedStatus.name,
                tags = tags
            )
        }
    }

    // Auto-restore draft on screen open if newer
    var hasRestoredDraft by remember { mutableStateOf(false) }
    LaunchedEffect(project?.id) {
        val currProj = project ?: return@LaunchedEffect
        if (!hasRestoredDraft) {
            draftPrefsManager.getEditorDraftFlow(currProj.id).collect { draft ->
                if (draft != null && draft.timestamp > currProj.updatedAt && draft.title.isNotBlank()) {
                    title = draft.title
                    description = draft.description
                    content = draft.content
                    selectedHub = try { StudioHub.valueOf(draft.hub) } catch (_: Exception) { currProj.hub }
                    selectedStatus = try { ProjectStatus.valueOf(draft.status) } catch (_: Exception) { currProj.status }
                    tags = draft.tags
                    hasRestoredDraft = true
                    snackbarState.showSnackbar(
                        messageEn = "Restored unsaved draft from local DataStore auto-save.",
                        messageFa = "پیش‌نویس ذخیره‌شده از DataStore بازیابی شد.",
                        isSuccess = true
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().background(MidnightBlack)) {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isPersian) "ویرایش و مدیریت پروژه" else "Project Editor & OS",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.navigateTo(Screen.HOME) }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                    },
                    actions = {
                        // Gemini Idea Chat Action Button
                        IconButton(onClick = { showGeminiIdeasSheet = true }) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Gemini Creative Ideas",
                                tint = TurquoisePrimary
                            )
                        }

                        // Voice Assistant Action Button
                        IconButton(onClick = { showVoiceModalDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Assistant",
                                tint = TurquoisePrimary
                            )
                        }

                        // Undo & Redo Quick Actions
                        IconButton(onClick = { undo() }, enabled = undoStack.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Undo,
                                contentDescription = "Undo",
                                tint = if (undoStack.isNotEmpty()) TurquoisePrimary else TextMuted
                            )
                        }
                        IconButton(onClick = { redo() }, enabled = redoStack.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Redo,
                                contentDescription = "Redo",
                                tint = if (redoStack.isNotEmpty()) TurquoisePrimary else TextMuted
                            )
                        }

                        // Version History Action
                        IconButton(onClick = { showVersionHistoryDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "Version History",
                                tint = CopperSecondary
                            )
                        }

                        // Access Control (RBAC) Action
                        IconButton(onClick = { showAccessControlDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Access Control & Roles",
                                tint = TurquoisePrimary
                            )
                        }

                        // Share Link Action
                        IconButton(onClick = { showShareDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share Project",
                                tint = TurquoisePrimary
                            )
                        }

                        // One-Click Local JSON Backup Export Action
                        IconButton(onClick = { showExportDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "One-Click JSON Export Backup",
                                tint = TurquoisePrimary
                            )
                        }

                        // Export PDF Backup Action
                        IconButton(onClick = { showPdfModalDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "Export PDF Report",
                                tint = TextPrimary
                            )
                        }

                        // Executive Client Deliverable Handover Action
                        IconButton(onClick = { showClientDeliverableDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Handshake,
                                contentDescription = "Client Deliverable Report",
                                tint = TurquoisePrimary
                            )
                        }

                        // View / Edit Mode Toggle Switch Chip
                        FilterChip(
                            selected = isEditMode,
                            onClick = { isEditMode = !isEditMode },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isEditMode) Icons.Default.Edit else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = if (isEditMode) MidnightBlack else TurquoisePrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (isEditMode) (if (isPersian) "ویرایش" else "Edit") else (if (isPersian) "نمایش" else "View"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TurquoisePrimary,
                                selectedLabelColor = MidnightBlack,
                                containerColor = SurfaceDark,
                                labelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                selectedBorderColor = TurquoisePrimary,
                                borderColor = BorderDark,
                                enabled = true,
                                selected = isEditMode
                            )
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        if (!isModified && !isLoading) {
                            Surface(
                                color = Color(0x2200E676),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Saved",
                                        tint = Color(0xFF00E676),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPersian) "ذخیره‌شده" else "Saved",
                                        color = Color(0xFF00E676),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        Button(
                            onClick = {
                                if (title.isBlank()) {
                                    snackbarState.showSnackbar(
                                        messageEn = "Project title cannot be empty.",
                                        messageFa = "عنوان پروژه نمی‌تواند خالی باشد.",
                                        isSuccess = false
                                    )
                                    return@Button
                                }
                                viewModel.saveCurrentProject(
                                    title = title,
                                    description = description,
                                    content = content,
                                    hub = selectedHub,
                                    status = selectedStatus,
                                    tags = tags,
                                    snackbarState = snackbarState
                                )
                                coroutineScope.launch {
                                    project?.id?.let { draftPrefsManager.clearEditorDraft(it) }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isModified) TurquoisePrimary else SurfaceVariantDark
                            ),
                            shape = RoundedCornerShape(10.dp),
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MidnightBlack)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = null,
                                    tint = if (isModified) MidnightBlack else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "ذخیره" else "Save",
                                    color = if (isModified) MidnightBlack else TextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightBlack)
                )

                // Project View Tabs: [ Canvas | Strategy | Media OS | Summary | Knowledge ]
                ScrollableTabRow(
                    selectedTabIndex = selectedProjectTab,
                    containerColor = MidnightBlack,
                    contentColor = TurquoisePrimary,
                    edgePadding = 8.dp,
                    divider = { HorizontalDivider(color = BorderDark) }
                ) {
                    Tab(
                        selected = selectedProjectTab == 0,
                        onClick = { selectedProjectTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "بوم اصلی" else "Canvas", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = selectedProjectTab == 1,
                        onClick = { selectedProjectTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Insights, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "استراتژی" else "Strategy", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = selectedProjectTab == 2,
                        onClick = { selectedProjectTab = 2 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SettingsSuggest, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "چرخه Media OS" else "Media OS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = selectedProjectTab == 3,
                        onClick = { selectedProjectTab = 3 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Summarize, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "گزارش" else "Summary", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = selectedProjectTab == 4,
                        onClick = { selectedProjectTab = 4 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "بانک دانش" else "Knowledge", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                color = SurfaceDark,
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Gemini AI",
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = geminiPrompt,
                        onValueChange = { geminiPrompt = it },
                        placeholder = {
                            Text(
                                text = if (isPersian) "پرامپت Gemini برای تولید محتوای پروژه..." else "Ask Gemini API to generate creative content...",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (geminiPrompt.isNotBlank()) {
                                viewModel.generateGeminiContentForActiveProject(
                                    prompt = geminiPrompt,
                                    snackbarState = snackbarState,
                                    onContentGenerated = { generatedText ->
                                        content = generatedText
                                        geminiPrompt = ""
                                    }
                                )
                            }
                        },
                        enabled = !isLoading && geminiPrompt.isNotBlank()
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = TurquoisePrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send",
                                tint = if (geminiPrompt.isNotBlank()) TurquoisePrimary else TextMuted
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ContextualAiQuickActionsFab(
                project = project,
                isPersian = isPersian,
                onExecuteAction = { promptText ->
                    geminiPrompt = promptText
                    viewModel.generateGeminiContentForActiveProject(promptText, snackbarState)
                },
                onOpenVoiceAssistant = { showVoiceModalDialog = true },
                onOpenKnowledgeBase = { selectedProjectTab = 2 },
                onExportPdf = { showPdfModalDialog = true }
            )
        },
        containerColor = MidnightBlack
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedProjectTab) {
                0 -> {
                    // TAB 0: CANVAS & BLUEPRINT EDITOR (Detail View or Edit Mode)
                    if (!isEditMode) {
                        ProjectDetailViewContent(
                            project = project,
                            title = title,
                            description = description,
                            content = content,
                            selectedHub = selectedHub,
                            selectedStatus = selectedStatus,
                            coverStylePrompt = coverStylePrompt,
                            isPersian = isPersian,
                            viewModel = viewModel,
                            snackbarState = snackbarState,
                            onSwitchToEditMode = { isEditMode = true }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isPersian) "فرم تغییر و ویرایش اطلاعات پروژه" else "Project Edit Form",
                                        color = TurquoisePrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(onClick = { isEditMode = false }) {
                                        Text(if (isPersian) "بازگشت به حالت مشاهده" else "Switch to View Mode", color = TextSecondary, fontSize = 12.sp)
                                    }
                                }
                            }

                            // Project Templates Library Component
                            item {
                                ProjectTemplatesLibrary(
                                    isPersian = isPersian,
                                    onApplyTemplate = { template ->
                                        viewModel.applyTemplateToProject(template, snackbarState)
                                        title = if (isPersian) template.titleFa else template.titleEn
                                        description = if (isPersian) template.descriptionFa else template.descriptionEn
                                        content = template.defaultContent
                                        selectedHub = template.hub
                                    }
                                )
                            }

                            item {
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text(if (isPersian) "عنوان پروژه" else "Project Title", color = TextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }

                            item {
                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    label = { Text(if (isPersian) "توضیحات استراتژیک" else "Strategic Description", color = TextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }

                            // AI Cover Image Selector Component
                            item {
                                AiCoverImageSelector(
                                    isPersian = isPersian,
                                    projectTitle = title,
                                    projectDescription = description,
                                    hub = selectedHub,
                                    selectedPrompt = coverStylePrompt,
                                    onPromptSelected = { coverStylePrompt = it }
                                )
                            }

                            item {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = if (isPersian) "انتخاب هاب" else "Select Hub",
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(StudioHub.values()) { hub ->
                                            FilterChip(
                                                selected = selectedHub == hub,
                                                onClick = { selectedHub = hub },
                                                label = { Text(if (isPersian) hub.titleFa else hub.titleEn, fontSize = 11.sp) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = TurquoisePrimary,
                                                    selectedLabelColor = MidnightBlack,
                                                    containerColor = SurfaceDark,
                                                    labelColor = TextPrimary
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            // Rich Text Formatting Toolbar & Live Markdown Preview Controls
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SurfaceDark)
                                        .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isPersian) "ویرایشگر متن غنی و مارک‌داون (Rich Text Editor)" else "Rich Text & Markdown Editor",
                                            color = TurquoisePrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        // Toggle Editor / Preview
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MidnightBlack)
                                                .border(1.dp, BorderDark, RoundedCornerShape(8.dp))
                                                .padding(2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (!isRichPreviewActive) TurquoisePrimary else Color.Transparent)
                                                    .clickable { isRichPreviewActive = false }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = if (isPersian) "ویرایش" else "Edit",
                                                    color = if (!isRichPreviewActive) MidnightBlack else TextMuted,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isRichPreviewActive) TurquoisePrimary else Color.Transparent)
                                                    .clickable { isRichPreviewActive = true }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = if (isPersian) "پیش‌نمایش" else "Preview",
                                                    color = if (isRichPreviewActive) MidnightBlack else TextMuted,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    // Quick Formatting Action Chips
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        item {
                                            AssistChip(
                                                onClick = { applyFormatting("**", "**") },
                                                label = { Text("B", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TextPrimary),
                                                border = BorderStroke(1.dp, BorderDark)
                                            )
                                        }
                                        item {
                                            AssistChip(
                                                onClick = { applyFormatting("*", "*") },
                                                label = { Text("I", fontWeight = FontWeight.Medium, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontSize = 12.sp) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TextPrimary),
                                                border = BorderStroke(1.dp, BorderDark)
                                            )
                                        }
                                        item {
                                            AssistChip(
                                                onClick = { applyFormatting("# ") },
                                                label = { Text("H1", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TurquoisePrimary),
                                                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f))
                                            )
                                        }
                                        item {
                                            AssistChip(
                                                onClick = { applyFormatting("## ") },
                                                label = { Text("H2", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TurquoisePrimary),
                                                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f))
                                            )
                                        }
                                        item {
                                            AssistChip(
                                                onClick = { applyFormatting("- ") },
                                                label = { Text("• List", fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TextPrimary),
                                                border = BorderStroke(1.dp, BorderDark)
                                            )
                                        }
                                        item {
                                            AssistChip(
                                                onClick = { applyFormatting("1. ") },
                                                label = { Text("1. List", fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TextPrimary),
                                                border = BorderStroke(1.dp, BorderDark)
                                            )
                                        }
                                        item {
                                            AssistChip(
                                                onClick = { applyFormatting("> ") },
                                                label = { Text("“ Quote", fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = CopperSecondary),
                                                border = BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.4f))
                                            )
                                        }
                                        item {
                                            AssistChip(
                                                onClick = { applyFormatting("```\n", "\n```") },
                                                label = { Text("` Code", fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TurquoisePrimary),
                                                border = BorderStroke(1.dp, BorderDark)
                                            )
                                        }
                                        item {
                                            AssistChip(
                                                onClick = { applyFormatting("- [ ] ") },
                                                label = { Text("☑ Task", fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TextPrimary),
                                                border = BorderStroke(1.dp, BorderDark)
                                            )
                                        }
                                        item {
                                            AssistChip(
                                                onClick = { applyFormatting("\n---\n") },
                                                label = { Text("--- Divider", fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightBlack, labelColor = TextMuted),
                                                border = BorderStroke(1.dp, BorderDark)
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                if (isRichPreviewActive) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp)),
                                        color = SurfaceDark,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.RemoveRedEye, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isPersian) "پیش‌نمایش زنده سند و محتوا" else "Live Content Blueprint Preview",
                                                    color = TurquoisePrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                            }
                                            HorizontalDivider(color = BorderDark)

                                            if (content.isBlank()) {
                                                Text(
                                                    text = if (isPersian) "متنی برای پیش‌نمایش وارد نشده است." else "No content entered yet.",
                                                    color = TextMuted,
                                                    fontSize = 12.sp
                                                )
                                            } else {
                                                content.lines().forEach { line ->
                                                    when {
                                                        line.startsWith("# ") -> {
                                                            Text(
                                                                text = line.removePrefix("# "),
                                                                color = TurquoisePrimary,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontSize = 18.sp
                                                            )
                                                        }
                                                        line.startsWith("## ") -> {
                                                            Text(
                                                                text = line.removePrefix("## "),
                                                                color = Color.White,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 15.sp
                                                            )
                                                        }
                                                        line.startsWith("> ") -> {
                                                            Surface(
                                                                color = CopperContainer.copy(alpha = 0.3f),
                                                                border = androidx.compose.foundation.BorderStroke(1.dp, CopperSecondary),
                                                                shape = RoundedCornerShape(8.dp),
                                                                modifier = Modifier.fillMaxWidth()
                                                            ) {
                                                                Text(
                                                                    text = line.removePrefix("> "),
                                                                    color = CopperSecondary,
                                                                    fontSize = 12.sp,
                                                                    fontWeight = FontWeight.Medium,
                                                                    modifier = Modifier.padding(10.dp)
                                                                )
                                                            }
                                                        }
                                                        line.startsWith("- ") -> {
                                                            Row(verticalAlignment = Alignment.Top) {
                                                                Text("• ", color = TurquoisePrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                                Text(line.removePrefix("- "), color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                                                            }
                                                        }
                                                        line.startsWith("- [ ] ") || line.startsWith("- [x] ") -> {
                                                            val isDone = line.startsWith("- [x] ")
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Icon(
                                                                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                                    contentDescription = null,
                                                                    tint = if (isDone) Color(0xFF00E676) else TextMuted,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                Text(
                                                                    text = line.substring(6),
                                                                    color = if (isDone) TextMuted else TextPrimary,
                                                                    fontSize = 12.sp
                                                                )
                                                            }
                                                        }
                                                        line.trim() == "---" -> {
                                                            HorizontalDivider(color = BorderDark, modifier = Modifier.padding(vertical = 4.dp))
                                                        }
                                                        else -> {
                                                            Text(
                                                                text = line,
                                                                color = TextPrimary,
                                                                fontSize = 13.sp,
                                                                lineHeight = 19.sp
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = content,
                                        onValueChange = { updateContent(it) },
                                        label = { Text(if (isPersian) "محتوا و سند اصلی (مارک‌داون / متن)" else "Main Content / Blueprint", color = TextSecondary) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = TurquoisePrimary,
                                            unfocusedBorderColor = BorderDark,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 180.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                            }

                            // Content Tags & Category Management Component
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = SurfaceDark,
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (isPersian) "برچسب‌ها و تگ‌های محتوا (Content Tags)" else "Content Tags & Categories",
                                            color = TurquoisePrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        // Current Tags List
                                        if (tags.isNotEmpty()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    items(tags) { tag ->
                                                        InputChip(
                                                            selected = true,
                                                            onClick = {
                                                                tags = tags.filter { it != tag }
                                                            },
                                                            label = { Text(tag, fontSize = 11.sp) },
                                                            trailingIcon = {
                                                                Icon(
                                                                    imageVector = Icons.Default.Close,
                                                                    contentDescription = "Remove Tag",
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            },
                                                            colors = InputChipDefaults.inputChipColors(
                                                                selectedContainerColor = TurquoiseContainer,
                                                                selectedLabelColor = TurquoisePrimary,
                                                                selectedTrailingIconColor = TurquoisePrimary
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Text(
                                                text = if (isPersian) "هیچ برچسبی افزوده‌نشده است." else "No content tags added yet.",
                                                color = TextMuted,
                                                fontSize = 11.sp
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = newTagInput,
                                                onValueChange = { newTagInput = it },
                                                placeholder = { Text(if (isPersian) "افزودن برچسب جدید (مثلاً Branding)" else "Add new tag...", color = TextMuted, fontSize = 12.sp) },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = TurquoisePrimary,
                                                    unfocusedBorderColor = BorderDark,
                                                    focusedTextColor = TextPrimary,
                                                    unfocusedTextColor = TextPrimary
                                                ),
                                                shape = RoundedCornerShape(10.dp)
                                            )

                                            Button(
                                                onClick = {
                                                    val trimmed = newTagInput.trim()
                                                    if (trimmed.isNotBlank() && !tags.contains(trimmed)) {
                                                        tags = tags + trimmed
                                                        newTagInput = ""
                                                    }
                                                },
                                                enabled = newTagInput.isNotBlank(),
                                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Add Tag",
                                                    tint = MidnightBlack,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isPersian) "افزودن" else "Add", color = MidnightBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            // Collaborators & Team Members Management Card
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = SurfaceDark,
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Group,
                                                    contentDescription = null,
                                                    tint = TurquoisePrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (isPersian) "همکاران و اعضای تیم (Collaborators)" else "Project Collaborators & Team",
                                                    color = TextPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            Button(
                                                onClick = { showAddCollaboratorDialog = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isPersian) "افزودن همکار" else "Add Member", color = MidnightBlack, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                        }

                                        val collaboratorsList = project?.collaborators ?: emptyList()
                                        if (collaboratorsList.isEmpty()) {
                                            Text(
                                                text = if (isPersian) "هنوز همکاری به این پروژه اضافه نشده است. ایمیل همکار خود را وارد کنید." else "No collaborators assigned yet. Add team member emails to sync in Firestore.",
                                                color = TextMuted,
                                                fontSize = 12.sp
                                            )
                                        } else {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                items(collaboratorsList) { memberEmail ->
                                                    AssistChip(
                                                        onClick = {},
                                                        label = { Text(memberEmail, fontSize = 11.sp, color = TextPrimary) },
                                                        leadingIcon = {
                                                            Icon(
                                                                imageVector = Icons.Default.AccountCircle,
                                                                contentDescription = null,
                                                                tint = TurquoisePrimary,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        },
                                                        colors = AssistChipDefaults.assistChipColors(
                                                            containerColor = SurfaceVariantDark
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Interactive Milestone Timeline Component
                            item {
                                InteractiveMilestoneTimeline(
                                    isPersian = isPersian,
                                    milestones = project?.milestones ?: emptyList(),
                                    onToggleMilestone = { milestoneId ->
                                        viewModel.toggleMilestoneCompletion(milestoneId)
                                    },
                                    onReorderMilestone = { milestoneId, moveUp ->
                                        viewModel.reorderMilestone(milestoneId, moveUp)
                                    },
                                    onAddMilestone = { titleEn, titleFa ->
                                        viewModel.addMilestoneToCurrentProject(titleEn, titleFa)
                                    }
                                )
                            }

                            // Real-time Shared Comments Section
                            item {
                                ProjectCommentsSection(
                                    isPersian = isPersian,
                                    comments = project?.comments ?: emptyList(),
                                    milestones = project?.milestones ?: emptyList(),
                                    onAddComment = { milestoneTag, commentText ->
                                        viewModel.addCommentToCurrentProject(milestoneTag, commentText, snackbarState)
                                    }
                                )
                            }

                            // Project Activity Feed Section
                            item {
                                ProjectActivityFeed(
                                    isPersian = isPersian,
                                    activities = project?.activities ?: emptyList()
                                )
                            }

                            // Project Health & Timeline Adherence Chart
                            item {
                                ProjectHealthDashboardChart(
                                    isPersian = isPersian,
                                    healthScore = project?.healthScore ?: 94,
                                    completionProgress = project?.completionProgress ?: 78
                                )
                            }

                            item {
                                Spacer(modifier = Modifier.height(30.dp))
                            }
                        }
                    }
                }
                1 -> {
                    // TAB 1: PROJECT STRATEGY DASHBOARD & DISCOVERY
                    project?.let { activeProj ->
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                        ) {
                            item {
                                ProjectStrategyDashboard(
                                    project = activeProj,
                                    isPersian = isPersian,
                                    onToggleStrategyCheckitem = { checkitemId ->
                                        viewModel.toggleStrategyCheckitem(checkitemId, snackbarState)
                                    },
                                    onSaveDiscoveryBrief = { briefData ->
                                        viewModel.updateDiscoveryBrief(briefData, snackbarState)
                                    },
                                    onToggleTaskMilestone = { milestoneId ->
                                        viewModel.toggleProjectMilestone(milestoneId)
                                    },
                                    onGenerateAiStrategy = { prompt ->
                                        geminiPrompt = prompt
                                        viewModel.generateGeminiContentForActiveProject(prompt, snackbarState)
                                    },
                                    onToggleTaskTimer = { taskId ->
                                        viewModel.toggleExecutionTaskTimer(taskId, snackbarState)
                                    },
                                    onAddTaskComment = { taskId, commentText ->
                                        viewModel.addTaskComment(taskId, commentText, snackbarState)
                                    }
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(30.dp))
                            }
                        }
                    }
                }
                2 -> {
                    // TAB 2: MEDIA OS LIFECYCLE & WORKFLOW ENGINE
                    project?.let { activeProj ->
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                        ) {
                            item {
                                MediaOsWorkflowEngine(
                                    project = activeProj,
                                    isPersian = isPersian,
                                    onUpdateProjectStage = { stage ->
                                        viewModel.updateMediaOsStage(stage)
                                    },
                                    onSaveDiscoveryBrief = { briefData ->
                                        viewModel.updateDiscoveryBrief(briefData, snackbarState)
                                    },
                                    onSaveBrandStrategy = { strategyData ->
                                        viewModel.updateBrandStrategy(strategyData, snackbarState)
                                    },
                                    onToggleQaItem = { qaItemId ->
                                        viewModel.toggleQaCheckitem(qaItemId)
                                    },
                                    onToggleGateStatus = { gateNum ->
                                        viewModel.toggleGateStatus(gateNum)
                                    },
                                    onSaveKnowledgeCapture = { knowledgeData ->
                                        viewModel.updateKnowledgeCapture(knowledgeData, snackbarState)
                                    },
                                    onGenerateAiStrategy = { prompt ->
                                        geminiPrompt = prompt
                                        viewModel.generateGeminiContentForActiveProject(prompt, snackbarState)
                                    }
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(30.dp))
                            }
                        }
                    }
                }
                3 -> {
                    // TAB 3: EXECUTIVE SUMMARY TAB (GEMINI AI REPORT)
                    ProjectExecutiveSummaryTab(
                        project = project,
                        viewModel = viewModel,
                        snackbarState = snackbarState,
                        isPersian = isPersian,
                        onExportPdfRequested = { showPdfModalDialog = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }
                4 -> {
                    // TAB 4: X STUDIO KNOWLEDGE BASE BROWSER
                    XStudioKnowledgeBaseBrowser(
                        isPersian = isPersian,
                        onVoiceReferenceQuery = { query ->
                            showVoiceModalDialog = true
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }
            }
        }
    }

    // --- VISUAL VERSION CONTROL HISTORY DIALOG ---
    if (showVersionHistoryDialog) {
        Dialog(
            onDismissRequest = { showVersionHistoryDialog = false },
            content = {
                Surface(
                    color = MidnightBlack,
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, TurquoisePrimary),
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f)
                        .padding(8.dp)
                ) {
                    Box {
                        TextAssetVersionControl(
                            project = project,
                            isPersian = isPersian,
                            onRestoreVersion = { version ->
                                viewModel.restoreVersionToCurrentProject(version, snackbarState)
                                content = version.content
                                showVersionHistoryDialog = false
                            },
                            onCreateSnapshot = { label ->
                                viewModel.createVersionSnapshot(label, snackbarState)
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        IconButton(
                            onClick = { showVersionHistoryDialog = false },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                        }
                    }
                }
            }
        )
    }

    // --- SHARE LINK DIALOG ---
    if (showShareDialog) {
        val shareUrl = "https://xstudio.app/share/${project?.id ?: "demo"}"
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        val clip = android.content.ClipData.newPlainText("Project Link", shareUrl)
                        clipboard.setPrimaryClip(clip)
                        snackbarState.showSnackbar(
                            messageEn = "Share link copied to clipboard!",
                            messageFa = "لینک اشتراک‌گذاری کپی شد!",
                            isSuccess = true
                        )
                        showShareDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPersian) "کپی لینک" else "Copy Link", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isPersian) "اشتراک‌گذاری و همکاری هم‌زمان" else "Share & Collaborate", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isPersian) "لینک زیر را برای اعضای تیم یا همکاران ارسال کنید تا به‌صورت هم‌زمان در Firestore روی این پروژه کار کنند:"
                        else "Send this secure link to team members for real-time live collaboration via Firestore:",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = shareUrl,
                        onValueChange = {},
                        readOnly = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val activeProj = project ?: return@Button
                                viewModel.shareProjectSnippet(context, activeProj)
                                showShareDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPersian) "اشتراک متنی" else "Share Snippet", color = MidnightBlack, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                val activeProj = project ?: return@Button
                                viewModel.shareProjectJsonFile(context, activeProj)
                                showShareDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPersian) "اشتراک JSON" else "Share JSON File", color = MidnightBlack, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            },
            containerColor = MidnightBlack,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // --- ADD COLLABORATOR VIA EMAIL DIALOG ---
    if (showAddCollaboratorDialog) {
        var collabEmailInput by remember { mutableStateOf("") }
        var selectedRole by remember { mutableStateOf(com.example.remixstudio.data.model.AccessRole.WRITE) }

        AlertDialog(
            onDismissRequest = { showAddCollaboratorDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (collabEmailInput.isNotBlank() && project != null) {
                            viewModel.addCollaboratorToProject(project!!.id, collabEmailInput, selectedRole, snackbarState)
                            showAddCollaboratorDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(10.dp),
                    enabled = collabEmailInput.isNotBlank()
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPersian) "افزودن و همگام‌سازی Firestore" else "Add & Sync Firestore", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCollaboratorDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.GroupAdd, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isPersian) "افزودن همکار به پروژه" else "Add Project Collaborator", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        if (isPersian) "ایمیل همکار خود را وارد کنید تا آرایه 'collaborators' پروژه در Firestore به‌روزرسانی شود:"
                        else "Enter the collaborator's email to update the Firestore 'collaborators' array:",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = collabEmailInput,
                        onValueChange = { collabEmailInput = it },
                        label = { Text(if (isPersian) "ایمیل همکار (Collaborator Email)" else "Collaborator Email", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Text(
                        if (isPersian) "سطح دسترسی (Access Role):" else "Access Role:",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        com.example.remixstudio.data.model.AccessRole.values().forEach { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role },
                                label = { Text(role.name, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TurquoisePrimary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                    }
                }
            },
            containerColor = MidnightBlack,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // --- EXPORT BACKUP DIALOG ---
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Primary Action: One-Click Save Local JSON File
                    Button(
                        onClick = {
                            val activeProj = project ?: return@Button
                            viewModel.exportProjectToJsonFile(context, activeProj, snackbarState)
                            showExportDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.SaveAlt, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isPersian) "ذخیره‌سازی سریع فایل JSON در حافظه" else "One-Click Save Local JSON File",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Secondary Action: Copy Backup to Clipboard
                    OutlinedButton(
                        onClick = {
                            val activeProj = project ?: return@OutlinedButton
                            val exportData = if (exportFormatJson) viewModel.exportProjectJson(activeProj) else viewModel.exportProjectCsv(activeProj)
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("Export Data", exportData)
                            clipboard.setPrimaryClip(clip)
                            snackbarState.showSnackbar(
                                messageEn = "Backup exported and copied to clipboard!",
                                messageFa = "پشتیبان داده کپی شد!",
                                isSuccess = true
                            )
                            showExportDialog = false
                        },
                        border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isPersian) "کپی داده در حافظه موقت (Clipboard)" else "Copy Backup to Clipboard",
                            color = TurquoisePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExportDialog = false },
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isPersian) "خروجی پشتیبان سریع پروژه" else "One-Click Project Backup", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        if (isPersian) "ذخیره‌سازی کامل متادیتا، پروپوزال‌ها، مایلستون‌ها و محتوای پروژه به صورت فایل محلی JSON جهت بکاپ‌گیری دستی:"
                        else "Save complete project metadata, proposals, milestones, and content into a local JSON backup file:",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = exportFormatJson,
                            onClick = { exportFormatJson = true },
                            label = { Text("JSON", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TurquoisePrimary,
                                selectedLabelColor = MidnightBlack,
                                containerColor = SurfaceDark,
                                labelColor = TextPrimary
                            )
                        )
                        FilterChip(
                            selected = !exportFormatJson,
                            onClick = { exportFormatJson = false },
                            label = { Text("CSV", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TurquoisePrimary,
                                selectedLabelColor = MidnightBlack,
                                containerColor = SurfaceDark,
                                labelColor = TextPrimary
                            )
                        )
                    }
                }
            },
            containerColor = MidnightBlack,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // --- VOICE COMMAND ASSISTANT MODAL DIALOG ---
    if (showVoiceModalDialog) {
        VoiceCommandModalDialog(
            isPersian = isPersian,
            onDismiss = { showVoiceModalDialog = false },
            onVoiceQueryRecognized = { recognizedQuery ->
                geminiPrompt = recognizedQuery
                viewModel.generateGeminiContentForActiveProject(recognizedQuery, snackbarState)
            },
            onOpenScratchpad = { viewModel.navigateTo(Screen.HOME) },
            onOpenCalendar = { viewModel.navigateTo(Screen.HOME) },
            onOpenExportPdf = { showPdfModalDialog = true },
            onOpenInsights = { viewModel.navigateTo(Screen.HOME) }
        )
    }

    // --- PDF EXECUTIVE BRIEF REPORT MODAL DIALOG ---
    if (showPdfModalDialog) {
        ProjectPdfExportModalDialog(
            projects = listOfNotNull(project),
            snackbarState = snackbarState,
            isPersian = isPersian,
            onDismiss = { showPdfModalDialog = false }
        )
    }

    // --- CLIENT DELIVERABLE & HANDOVER REPORT MODAL DIALOG ---
    if (showClientDeliverableDialog && project != null) {
        ClientDeliverableModalDialog(
            project = project!!,
            isPersian = isPersian,
            onDismiss = { showClientDeliverableDialog = false },
            snackbarState = snackbarState
        )
    }

    // --- ACCESS CONTROL (RBAC) DIALOG ---
    if (showAccessControlDialog && project != null) {
        AccessControlDialog(
            project = project!!,
            isPersian = isPersian,
            onDismiss = { showAccessControlDialog = false },
            onAddMember = { email, name, role ->
                viewModel.addProjectMemberAccess(email, name, role, snackbarState)
            },
            onRemoveMember = { email ->
                viewModel.removeProjectMemberAccess(email, snackbarState)
            }
        )
    }

    // --- GEMINI CREATIVE IDEAS BOTTOM SHEET CHAT INTERFACE ---
    if (showGeminiIdeasSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGeminiIdeasSheet = false },
            containerColor = SurfaceDark,
            dragHandle = { BottomSheetDefaults.DragHandle(color = TurquoisePrimary) },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .fillMaxHeight(0.85f)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = TurquoiseContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "ایده‌پردازی هوشمند Gemini API" else "Gemini Creative Ideas Chat",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (isPersian) "تولید ایده‌های خلاقانه، عناوین و استراتژی برای پروژه" else "Generate creative project ideas, titles, and strategy",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = { showGeminiIdeasSheet = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BorderDark)

                // Quick Prompt Starters
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    val quickPrompts = if (isPersian) listOf(
                        "۵ ایده خلاقانه برای عنوان و شعار پروژه",
                        "استراتژی محتوایی برای ۳ شبکه اجتماعی",
                        "پیشنهاد ۵ هویت بصری و پالت رنگی",
                        "نوشتن خلاصه اجرایی و اهداف پروژه"
                    ) else listOf(
                        "5 creative titles & taglines",
                        "3-month social content strategy",
                        "Visual identity & color concepts",
                        "Write executive summary & goals"
                    )

                    items(quickPrompts) { prompt ->
                        SuggestionChip(
                            onClick = {
                                ideasInputText = prompt
                            },
                            label = { Text(prompt, fontSize = 11.sp, color = TurquoisePrimary) },
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = SurfaceVariantDark),
                            border = SuggestionChipDefaults.suggestionChipBorder(enabled = true, borderColor = BorderDark)
                        )
                    }
                }

                // Chat Messages List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (ideasChatHistory.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = TurquoisePrimary,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = if (isPersian) "ایده‌ای نیاز دارید؟ سوال خود را بپرسید یا یک دکمه میانبر را انتخاب کنید." else "Need ideas? Ask Gemini AI or pick a quick starter prompt above.",
                                        color = TextSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    items(ideasChatHistory) { (prompt, response) ->
                        // User Prompt Bubble
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                color = TurquoisePrimary,
                                shape = RoundedCornerShape(16.dp, 16.dp, 2.dp, 16.dp),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Text(
                                    text = prompt,
                                    color = MidnightBlack,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        // Gemini AI Response Card with Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Surface(
                                color = SurfaceVariantDark,
                                shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Gemini AI Studio",
                                            color = TurquoisePrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = response,
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Action Buttons: Apply to Title, Apply to Description, Append to Content
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                description = response.take(150)
                                                snackbarState.showSnackbar(
                                                    messageEn = "Applied response to Strategic Description!",
                                                    messageFa = "در توضیحات استراتژیک قرار گرفت!",
                                                    isSuccess = true
                                                )
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(if (isPersian) "اعمال در توضیحات" else "Use for Description", fontSize = 10.sp, color = TurquoisePrimary)
                                        }

                                        Button(
                                            onClick = {
                                                content = if (content.isBlank()) response else "$content\n\n---\n### Gemini AI Ideas\n$response"
                                                snackbarState.showSnackbar(
                                                    messageEn = "Appended generated ideas to Project Canvas!",
                                                    messageFa = "ایده‌ها به بوم اصلی اضافه شدند!",
                                                    isSuccess = true
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(if (isPersian) "افزودن به بوم اصلی" else "Append to Content", fontSize = 10.sp, color = MidnightBlack, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isIdeasLoading) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = TurquoisePrimary, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isPersian) "در حال پردازش و ایده پردازی با Gemini..." else "Gemini is generating creative ideas...",
                                    color = TurquoisePrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Chat Input Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = ideasInputText,
                        onValueChange = { ideasInputText = it },
                        placeholder = {
                            Text(
                                if (isPersian) "درخواست ایده خلاقانه یا سوال در مورد پروژه..." else "Ask for creative ideas or project guidance...",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (ideasInputText.isNotBlank() && !isIdeasLoading) {
                                val userPrompt = ideasInputText
                                ideasInputText = ""
                                isIdeasLoading = true
                                viewModel.generateGeminiContentForActiveProject(
                                    prompt = userPrompt,
                                    snackbarState = snackbarState,
                                    onContentGenerated = { generatedResponse ->
                                        ideasChatHistory = ideasChatHistory + (userPrompt to generatedResponse)
                                        isIdeasLoading = false
                                    }
                                )
                            }
                        },
                        enabled = ideasInputText.isNotBlank() && !isIdeasLoading
                    ) {
                        Surface(
                            color = if (ideasInputText.isNotBlank()) TurquoisePrimary else SurfaceVariantDark,
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Send Idea Prompt",
                                    tint = if (ideasInputText.isNotBlank()) MidnightBlack else TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectDetailViewContent(
    project: com.example.remixstudio.data.model.CreativeProject?,
    title: String,
    description: String,
    content: String,
    selectedHub: StudioHub,
    selectedStatus: ProjectStatus,
    coverStylePrompt: String,
    isPersian: Boolean,
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    onSwitchToEditMode: () -> Unit
) {
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    val dateFormatter = remember { java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceDark,
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.4f)),
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = TurquoisePrimary.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isPersian) selectedHub.titleFa else selectedHub.titleEn,
                                    color = TurquoisePrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                color = SurfaceVariantDark,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isPersian) selectedStatus.labelFa else selectedStatus.labelEn,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onSwitchToEditMode,
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "ویرایش پروژه" else "Edit Project",
                                color = MidnightBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = title.ifBlank { if (isPersian) "پروژه بدون عنوان" else "Untitled Project" },
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    if (description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = description,
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Project Metadata & Health Score Grid
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceDark,
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isPersian) "متادیتا و شاخص‌های فنی پروژه" else "Project Metadata & Metrics",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = if (isPersian) "تاریخ ایجاد:" else "Created:", color = TextMuted, fontSize = 11.sp)
                            Text(
                                text = dateFormatter.format(java.util.Date(project?.createdAt ?: System.currentTimeMillis())),
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column {
                            Text(text = if (isPersian) "آخرین به‌روزرسانی:" else "Updated:", color = TextMuted, fontSize = 11.sp)
                            Text(
                                text = dateFormatter.format(java.util.Date(project?.updatedAt ?: System.currentTimeMillis())),
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column {
                            Text(text = if (isPersian) "مالک پروژه:" else "Owner:", color = TextMuted, fontSize = 11.sp)
                            Text(
                                text = project?.userId?.take(8) ?: "Producer",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = BorderDark)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "امتیاز سلامت: ${project?.healthScore ?: 94}/100" else "Health Score: ${project?.healthScore ?: 94}/100",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "پیشرفت: ${project?.completionProgress ?: 78}٪" else "Progress: ${project?.completionProgress ?: 78}%",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Generated Assets & Blueprint Content Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceDark,
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "دارایی‌های تولید شده و سند اصلی" else "Generated Assets & Main Blueprint",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = {
                                clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(content))
                                snackbarState.showSnackbar(
                                    messageEn = "Content copied to clipboard!",
                                    messageFa = "محتوای پروژه در حافظه کپی شد!",
                                    isSuccess = true
                                )
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Content", tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MidnightBlack,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                    ) {
                        Text(
                            text = content.ifBlank { if (isPersian) "هنوز محتوایی برای این پروژه ثبت نشده است. از نوار پایین جهت تولید محتوا با Gemini AI استفاده کنید." else "No main content generated yet. Use the Gemini AI bar at the bottom to generate creative prompts." },
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }

        if (coverStylePrompt.isNotBlank()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "پرامپت سبک کاور بصری" else "Visual Cover Style Prompt",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = coverStylePrompt,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }
            }
        }

        // Interactive Milestones
        item {
            InteractiveMilestoneTimeline(
                isPersian = isPersian,
                milestones = project?.milestones ?: emptyList(),
                onToggleMilestone = { milestoneId -> viewModel.toggleMilestoneCompletion(milestoneId) },
                onReorderMilestone = { milestoneId, moveUp -> viewModel.reorderMilestone(milestoneId, moveUp) },
                onAddMilestone = { titleEn, titleFa -> viewModel.addMilestoneToCurrentProject(titleEn, titleFa) }
            )
        }

        // Shared Comments
        item {
            ProjectCommentsSection(
                isPersian = isPersian,
                comments = project?.comments ?: emptyList(),
                milestones = project?.milestones ?: emptyList(),
                onAddComment = { milestoneTag, commentText -> viewModel.addCommentToCurrentProject(milestoneTag, commentText, snackbarState) }
            )
        }

        // Activity Feed
        item {
            ProjectActivityFeed(
                isPersian = isPersian,
                activities = project?.activities ?: emptyList()
            )
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

/**
 * ProjectEditor Composable alias for ProjectEditorScreen.
 * Allows users to edit project details like title, description, content, hub, and status,
 * syncing changes in real-time to Firestore repository.
 */
@Composable
fun ProjectEditor(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean = true
) {
    ProjectEditorScreen(
        viewModel = viewModel,
        snackbarState = snackbarState,
        isPersian = isPersian
    )
}

