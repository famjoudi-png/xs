package com.example.remixstudio.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.remixstudio.data.local.dao.CreativeProjectDao
import com.example.remixstudio.data.local.dao.TagDao
import com.example.remixstudio.data.local.entity.CreativeProjectEntity
import com.example.remixstudio.data.local.relation.CreativeProjectWithTags
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.repository.ImagenRepository
import com.example.remixstudio.ui.components.AddProjectDialog
import com.example.remixstudio.util.UiState
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ProjectsScreen Composable
 *
 * Displays [CreativeProjectEntity] items with Room DB persistence, tags, JSON export via FileProvider,
 * instant search filter by name or tags, Imagen API mood board generation with Firestore sync,
 * drag-and-drop manual reordering, and tactile haptic feedback.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(
    creativeProjectDao: CreativeProjectDao? = null,
    tagDao: TagDao? = null,
    imagenRepository: ImagenRepository? = null,
    isPersian: Boolean = true,
    onProjectClick: ((String) -> Unit)? = null,
    onOpenStats: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var showAddDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val rawProjectsWithTags by remember(creativeProjectDao) {
        creativeProjectDao?.getProjectsWithTagsFlow() ?: kotlinx.coroutines.flow.flowOf(emptyList())
    }.collectAsState(initial = emptyList())

    // Filter projects by title, description, category, or tag names in real-time
    val filteredProjectsWithTags = remember(rawProjectsWithTags, searchQuery) {
        if (searchQuery.isBlank()) {
            rawProjectsWithTags
        } else {
            val q = searchQuery.trim().lowercase(Locale.getDefault())
            rawProjectsWithTags.filter { item ->
                item.project.title.lowercase(Locale.getDefault()).contains(q) ||
                        item.project.description.lowercase(Locale.getDefault()).contains(q) ||
                        item.project.category.lowercase(Locale.getDefault()).contains(q) ||
                        item.tags.any { it.tagName.lowercase(Locale.getDefault()).contains(q) }
            }
        }
    }

    val turquoise = Color(0xFF00E5FF)
    val copper = Color(0xFFD97706)
    val midnightBlack = Color(0xFF0B0F19)
    val cardBg = Color(0xFF131B2E)
    val textLight = Color(0xFFE2E8F0)
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    Scaffold(
        containerColor = midnightBlack,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = "Room Projects",
                            tint = turquoise,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isPersian) "پروژه‌های خلاقانه (Room DB)" else "Creative Projects (Room DB)",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    // JSON Export Backup Action Button
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            exportProjectsAsJson(context, rawProjectsWithTags)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Export JSON Backup",
                            tint = turquoise
                        )
                    }

                    if (onOpenStats != null) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenStats()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = "Project Analytics Stats",
                                tint = turquoise
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D1322))
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showAddDialog = true
                },
                containerColor = turquoise,
                contentColor = midnightBlack,
                shape = CircleShape,
                modifier = Modifier.testTag("create_project_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Project"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Search Bar for filtering projects by name or tags
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = if (isPersian) "جستجو بر اساس نام پروژه یا برچسب‌ها..." else "Search projects by name or tags...",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = turquoise
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear Search",
                                tint = Color.Gray
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = turquoise,
                    unfocusedBorderColor = Color(0xFF1E293B),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            if (filteredProjectsWithTags.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "No Projects",
                            tint = turquoise,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotBlank())
                                (if (isPersian) "هیچ پروژه‌ای با عبارت «$searchQuery» یافت نشد" else "No projects match '$searchQuery'")
                            else
                                (if (isPersian) "هیچ پروژه‌ای در دیتابیس Room ثبت نشده است" else "No Creative Projects Found in Room Database"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (searchQuery.isBlank()) {
                            Text(
                                text = if (isPersian) "برای افزودن پروژه جدید دکمه + را لمس کنید." else "Tap the + button to create a new creative project entity.",
                                color = Color.Gray,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showAddDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = turquoise)
                            ) {
                                Text(
                                    text = if (isPersian) "افزودن پروژه جدید" else "Add New Project",
                                    color = midnightBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Button(
                                onClick = { searchQuery = "" },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                            ) {
                                Text(
                                    text = if (isPersian) "پاکسازی عبارت جستجو" else "Clear Search Query",
                                    color = turquoise
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(filteredProjectsWithTags, key = { _, item -> item.project.id }) { index, item ->
                        val project = item.project
                        val tags = item.tags
                        var isStatusMenuOpen by remember { mutableStateOf(false) }

                        var moodBoardPrompt by remember(project.id) {
                            mutableStateOf("مفهوم هویت بصری مدرن و معماری برند X Studio برای ${project.title}")
                        }
                        var isGeneratingMoodBoard by remember { mutableStateOf(false) }

                        val currentStatusEnum = remember(project.status) {
                            try {
                                ProjectStatus.valueOf(project.status)
                            } catch (e: Exception) {
                                ProjectStatus.IN_PROGRESS
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, turquoise.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onProjectClick?.invoke(project.id)
                                }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            color = turquoise.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = project.hubName,
                                                color = turquoise,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = project.title,
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // Drag-and-Drop Reordering Control Buttons
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            enabled = index > 0,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                coroutineScope.launch {
                                                    creativeProjectDao?.updateProjectOrder(project.id, index - 1)
                                                    val prevProject = filteredProjectsWithTags[index - 1].project
                                                    creativeProjectDao?.updateProjectOrder(prevProject.id, index)
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowUp,
                                                contentDescription = "Move Up",
                                                tint = if (index > 0) turquoise else Color.DarkGray
                                            )
                                        }

                                        IconButton(
                                            enabled = index < filteredProjectsWithTags.size - 1,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                coroutineScope.launch {
                                                    creativeProjectDao?.updateProjectOrder(project.id, index + 1)
                                                    val nextProject = filteredProjectsWithTags[index + 1].project
                                                    creativeProjectDao?.updateProjectOrder(nextProject.id, index)
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowDown,
                                                contentDescription = "Move Down",
                                                tint = if (index < filteredProjectsWithTags.size - 1) turquoise else Color.DarkGray
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                coroutineScope.launch {
                                                    creativeProjectDao?.deleteProjectById(project.id)
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete",
                                                tint = Color(0xFFFF5252)
                                            )
                                        }
                                    }
                                }

                                if (project.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = project.description,
                                        color = textLight,
                                        fontSize = 13.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Interactive Status Dropdown Selector with Haptic Feedback
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (isPersian) "وضعیت:" else "Status:",
                                        color = Color.Gray,
                                        fontSize = 12.sp
                                    )

                                    Box {
                                        Surface(
                                            onClick = { isStatusMenuOpen = true },
                                            color = Color(0xFF1E293B),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, turquoise.copy(alpha = 0.3f))
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = if (isPersian) currentStatusEnum.labelFa else currentStatusEnum.labelEn,
                                                    color = turquoise,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Default.ArrowDropDown,
                                                    contentDescription = "Change Status",
                                                    tint = turquoise,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = isStatusMenuOpen,
                                            onDismissRequest = { isStatusMenuOpen = false },
                                            modifier = Modifier.background(Color(0xFF131B2E))
                                        ) {
                                            ProjectStatus.values().forEach { statusOpt ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = if (isPersian) statusOpt.labelFa else statusOpt.labelEn,
                                                            color = if (statusOpt == currentStatusEnum) turquoise else Color.White,
                                                            fontWeight = if (statusOpt == currentStatusEnum) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    },
                                                    onClick = {
                                                        isStatusMenuOpen = false
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        coroutineScope.launch {
                                                            val updated = project.copy(
                                                                status = statusOpt.name,
                                                                updatedAt = System.currentTimeMillis()
                                                            )
                                                            creativeProjectDao?.updateProject(updated)
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Tags Row
                                if (tags.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(tags) { tag ->
                                            Surface(
                                                color = Color(0xFF1A263D),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.LocalOffer,
                                                        contentDescription = null,
                                                        tint = turquoise,
                                                        modifier = Modifier.size(10.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = tag.tagName,
                                                        color = textLight,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Imagen API Mood Board Section
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    color = Color(0xFF0D1322),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Color(0xFF1E293B)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Palette,
                                                    contentDescription = "Imagen Mood Board",
                                                    tint = copper,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isPersian) "مود بورد تصویر Imagen AI" else "Imagen AI Mood Board",
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            Surface(
                                                color = copper.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "Firestore Sync",
                                                    color = copper,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        if (project.moodBoardImageUrl.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(100.dp)
                                                    .background(
                                                        brush = Brush.horizontalGradient(
                                                            colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0D1322))
                                                        ),
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .border(1.dp, turquoise.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Icon(
                                                        imageVector = Icons.Default.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = turquoise,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = "Imagen 3 Visual Board Linked",
                                                        color = Color.White,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "Firestore Doc: project_moodboards/${project.id}",
                                                        color = Color.Gray,
                                                        fontSize = 9.sp
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            OutlinedTextField(
                                                value = moodBoardPrompt,
                                                onValueChange = { moodBoardPrompt = it },
                                                placeholder = {
                                                    Text("پرامپت ساخت مودبورد...", fontSize = 11.sp, color = Color.Gray)
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = copper,
                                                    unfocusedBorderColor = Color(0xFF1E293B),
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                ),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Button(
                                                enabled = !isGeneratingMoodBoard && moodBoardPrompt.isNotBlank(),
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    isGeneratingMoodBoard = true
                                                    coroutineScope.launch {
                                                        try {
                                                            imagenRepository?.generateMoodBoardImage(
                                                                projectId = project.id,
                                                                prompt = moodBoardPrompt,
                                                                hubName = project.hubName
                                                            )?.collect { state ->
                                                                if (state is UiState.Success) {
                                                                    isGeneratingMoodBoard = false
                                                                } else if (state is UiState.Error) {
                                                                    isGeneratingMoodBoard = false
                                                                }
                                                            }
                                                        } catch (e: Exception) {
                                                            isGeneratingMoodBoard = false
                                                        }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = copper),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                if (isGeneratingMoodBoard) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(14.dp),
                                                        color = Color.White,
                                                        strokeWidth = 2.dp
                                                    )
                                                } else {
                                                    Text(
                                                        text = if (isPersian) "ساخت مودبورد" else "Generate",
                                                        color = Color.White,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                LinearProgressIndicator(
                                    progress = { (project.completionProgress.coerceIn(0, 100) / 100f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp),
                                    color = turquoise,
                                    trackColor = Color(0xFF1E293B)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${project.completionProgress}% تکمیل",
                                        color = Color.Gray,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = dateFormat.format(Date(project.updatedAt)),
                                        color = Color.Gray,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddProjectDialog(
            creativeProjectDao = creativeProjectDao,
            tagDao = tagDao,
            isPersian = isPersian,
            onDismiss = { showAddDialog = false }
        )
    }
}

/**
 * Local JSON Backup Export Utility via Room DB & FileProvider
 */
private fun exportProjectsAsJson(
    context: Context,
    items: List<CreativeProjectWithTags>
) {
    try {
        val jsonArray = JSONArray()
        for (item in items) {
            val p = item.project
            val pObj = JSONObject().apply {
                put("id", p.id)
                put("title", p.title)
                put("description", p.description)
                put("hubName", p.hubName)
                put("category", p.category)
                put("status", p.status)
                put("content", p.content)
                put("completionProgress", p.completionProgress)
                put("displayOrder", p.displayOrder)
                put("moodBoardImageUrl", p.moodBoardImageUrl)
                put("createdAt", p.createdAt)
                put("updatedAt", p.updatedAt)

                val tagsArray = JSONArray()
                for (tag in item.tags) {
                    tagsArray.put(JSONObject().apply {
                        put("id", tag.id)
                        put("tagName", tag.tagName)
                    })
                }
                put("tags", tagsArray)
            }
            jsonArray.put(pObj)
        }

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val exportFile = File(exportDir, "x_studio_projects_backup.json")
        exportFile.writeText(jsonArray.toString(2))

        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            exportFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, "X Studio Projects Backup JSON")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Export X Studio Projects (JSON)"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
