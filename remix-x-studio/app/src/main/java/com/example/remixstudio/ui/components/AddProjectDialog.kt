package com.example.remixstudio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.remixstudio.data.local.dao.CreativeProjectDao
import com.example.remixstudio.data.local.dao.TagDao
import com.example.remixstudio.data.local.entity.CreativeProjectEntity
import com.example.remixstudio.data.local.entity.TagEntity
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.preferences.ProjectDraftPreferencesManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * AddProjectDialog Component
 *
 * Modal dialog that allows users to input a project title, description, status, and tags.
 * Features DataStore auto-save draft mechanism and saves project & associated tags to Room DB.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProjectDialog(
    creativeProjectDao: CreativeProjectDao? = null,
    tagDao: TagDao? = null,
    isPersian: Boolean = true,
    onDismiss: () -> Unit,
    onProjectCreated: ((CreativeProjectEntity) -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val draftManager = remember { ProjectDraftPreferencesManager(context) }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf(ProjectStatus.IN_PROGRESS) }
    var tagInput by remember { mutableStateOf("") }
    val tagsList = remember { mutableStateListOf<String>() }

    var isStatusMenuExpanded by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isDraftLoaded by remember { mutableStateOf(false) }

    val turquoise = Color(0xFF00E5FF)
    val midnightBg = Color(0xFF0B0F19)
    val cardBg = Color(0xFF131B2E)

    // Load auto-saved draft from DataStore on initial launch
    LaunchedEffect(Unit) {
        val draft = draftManager.draftFlow.first()
        if (draft.title.isNotBlank() || draft.description.isNotBlank() || draft.tags.isNotEmpty()) {
            title = draft.title
            description = draft.description
            selectedStatus = try {
                ProjectStatus.valueOf(draft.status)
            } catch (e: Exception) {
                ProjectStatus.IN_PROGRESS
            }
            tagsList.clear()
            tagsList.addAll(draft.tags)
        }
        isDraftLoaded = true
    }

    // Auto-save draft to DataStore whenever form fields change
    LaunchedEffect(title, description, selectedStatus, tagsList.size) {
        if (isDraftLoaded) {
            draftManager.saveDraft(
                title = title,
                description = description,
                status = selectedStatus.name,
                tags = tagsList.toList()
            )
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = midnightBg,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .border(1.dp, turquoise.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AddCircleOutline,
                            contentDescription = "Add Project",
                            tint = turquoise,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "ایجاد پروژه جدید" else "Create New Project",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "ذخیره‌سازی خودکار پیش‌نویس (DataStore)" else "Auto-saving draft in DataStore",
                                color = turquoise.copy(alpha = 0.8f),
                                fontSize = 10.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (errorMessage != null) errorMessage = null
                    },
                    label = {
                        Text(
                            text = if (isPersian) "عنوان پروژه" else "Project Title",
                            color = Color.LightGray
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = turquoise,
                        unfocusedBorderColor = Color(0xFF2A364F),
                        focusedLabelColor = turquoise,
                        cursorColor = turquoise,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        if (errorMessage != null) errorMessage = null
                    },
                    label = {
                        Text(
                            text = if (isPersian) "توضیحات و اهداف پروژه" else "Description & Objectives",
                            color = Color.LightGray
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = turquoise,
                        unfocusedBorderColor = Color(0xFF2A364F),
                        focusedLabelColor = turquoise,
                        cursorColor = turquoise,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Status Dropdown Menu
                Text(
                    text = if (isPersian) "وضعیت پروژه (ProjectStatus):" else "Project Status:",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedCard(
                        onClick = { isStatusMenuExpanded = true },
                        colors = CardDefaults.outlinedCardColors(containerColor = cardBg),
                        border = BorderStroke(1.dp, Color(0xFF2A364F)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPersian) selectedStatus.labelFa else selectedStatus.labelEn,
                                color = turquoise,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Select Status",
                                tint = Color.LightGray
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isStatusMenuExpanded,
                        onDismissRequest = { isStatusMenuExpanded = false },
                        modifier = Modifier.background(Color(0xFF131B2E))
                    ) {
                        ProjectStatus.values().forEach { statusOption ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (isPersian) statusOption.labelFa else statusOption.labelEn,
                                        color = if (statusOption == selectedStatus) turquoise else Color.White,
                                        fontWeight = if (statusOption == selectedStatus) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    selectedStatus = statusOption
                                    isStatusMenuExpanded = false
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tags Input & List
                Text(
                    text = if (isPersian) "تگ‌های پروژه (Tag Entity - One-to-Many):" else "Project Tags (One-to-Many):",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it },
                        placeholder = {
                            Text(
                                text = if (isPersian) "برچسب جدید (مثلاً: #برندینگ)..." else "New tag name...",
                                color = Color.Gray,
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = turquoise,
                            unfocusedBorderColor = Color(0xFF2A364F),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (tagInput.isNotBlank()) {
                                    tagsList.add(tagInput.trim())
                                    tagInput = ""
                                }
                            }
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (tagInput.isNotBlank()) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                tagsList.add(tagInput.trim())
                                tagInput = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(turquoise, RoundedCornerShape(10.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Tag",
                            tint = Color(0xFF090D16)
                        )
                    }
                }

                if (tagsList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(tagsList) { tag ->
                            Surface(
                                color = turquoise.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, turquoise.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalOffer,
                                        contentDescription = null,
                                        tint = turquoise,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tag,
                                        color = turquoise,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove Tag",
                                        tint = Color.LightGray,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable {
                                                tagsList.remove(tag)
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        }
                    ) {
                        Text(
                            text = if (isPersian) "انصراف" else "Cancel",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                errorMessage = if (isPersian) "لطفاً عنوان پروژه را وارد کنید" else "Project title cannot be empty"
                                return@Button
                            }

                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isSubmitting = true

                            val projectId = UUID.randomUUID().toString()
                            val newProject = CreativeProjectEntity(
                                id = projectId,
                                title = title.trim(),
                                description = description.trim(),
                                hubName = "X_CREATIVE",
                                category = "Brand Strategy",
                                status = selectedStatus.name,
                                completionProgress = 10,
                                createdAt = System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis()
                            )

                            coroutineScope.launch {
                                creativeProjectDao?.insertProject(newProject)

                                // Insert One-to-Many Tags into Room
                                if (tagsList.isNotEmpty() && tagDao != null) {
                                    val tagEntities = tagsList.map { tagText ->
                                        TagEntity(
                                            id = UUID.randomUUID().toString(),
                                            projectId = projectId,
                                            tagName = tagText
                                        )
                                    }
                                    tagDao.insertTags(tagEntities)
                                }

                                // Clear DataStore auto-saved draft
                                draftManager.clearDraft()

                                onProjectCreated?.invoke(newProject)
                                isSubmitting = false
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = turquoise),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isSubmitting
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.Black,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (isPersian) "ذخیره در Room" else "Save to Room DB",
                                color = Color(0xFF090D16),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
