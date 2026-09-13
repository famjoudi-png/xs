package com.example.remixstudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickNotesBottomSheetModal(
    projects: List<CreativeProject>,
    selectedProject: CreativeProject?,
    isPersian: Boolean = true,
    onDismiss: () -> Unit,
    onSaveNote: (projectId: String, noteText: String, tag: String) -> Unit
) {
    var activeProject by remember(selectedProject, projects) {
        mutableStateOf(selectedProject ?: projects.firstOrNull())
    }
    var noteText by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("Quick Note") }
    var showProjectDropdown by remember { mutableStateOf(false) }

    val noteTags = listOf(
        "Quick Note" to "یادداشت سریع",
        "Feedback" to "بازخورد و اصلاحیه",
        "Script Idea" to "ایده سناریو",
        "Task Memo" to "تکلیف و یادآوری",
        "Urgent" to "فوریت بالا"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(TurquoiseContainer, CircleShape)
                            .border(1.dp, TurquoisePrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Quick Notes",
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isPersian) "ثبت یادداشت سریع پروژه" else "Project Quick Notes",
                            color = TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "یادداشت‌های متصل به پروژه در فایرستور" else "Linked live notes stored in Firestore DB",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            HorizontalDivider(color = BorderDark)

            // PROJECT LINK SELECTOR
            Text(
                text = if (isPersian) "پروژه مرتبط (Linked Project):" else "Linked Project:",
                color = CopperSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = { showProjectDropdown = true },
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceVariantDark,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = activeProject?.title?.ifBlank { if (isPersian) "بدون عنوان" else "Untitled Project" }
                                    ?: (if (isPersian) "هیچ پروژه‌ای انتخاب نشده" else "No Project Selected"),
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted)
                    }
                }

                DropdownMenu(
                    expanded = showProjectDropdown,
                    onDismissRequest = { showProjectDropdown = false },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .background(SurfaceDark)
                ) {
                    projects.forEach { proj ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = proj.title,
                                    color = if (proj.id == activeProject?.id) TurquoisePrimary else TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (proj.id == activeProject?.id) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                activeProject = proj
                                showProjectDropdown = false
                            },
                            leadingIcon = {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
            }

            // NOTE TAG SELECTION CHIPS
            Text(
                text = if (isPersian) "دسته‌بندی یادداشت (Note Tag):" else "Note Category Tag:",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(noteTags) { (tagEn, tagFa) ->
                    val isSelected = selectedTag == tagEn
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTag = tagEn },
                        label = { Text(if (isPersian) tagFa else tagEn, fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Tag,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = if (isSelected) MidnightBlack else TurquoisePrimary
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TurquoisePrimary,
                            selectedLabelColor = MidnightBlack,
                            containerColor = SurfaceDark,
                            labelColor = TextPrimary
                        )
                    )
                }
            }

            // NOTE TEXT INPUT
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = {
                    Text(
                        if (isPersian) "نکات کلیدی، ایده‌ها و اصلاحات مرتبط با پروژه را وارد کنید..."
                        else "Type quick notes, ideas, or project memos here...",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp, max = 160.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TurquoisePrimary,
                    unfocusedBorderColor = BorderDark,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(14.dp)
            )

            // SAVE BUTTON
            Button(
                onClick = {
                    val projId = activeProject?.id ?: return@Button
                    if (noteText.isNotBlank()) {
                        onSaveNote(projId, noteText, selectedTag)
                        noteText = ""
                        onDismiss()
                    }
                },
                enabled = noteText.isNotBlank() && activeProject != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TurquoisePrimary,
                    contentColor = MidnightBlack,
                    disabledContainerColor = SurfaceVariantDark,
                    disabledContentColor = TextMuted
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPersian) "ذخیره یادداشت در پروژه" else "Save Note to Project",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }

            // EXISTING NOTES FOR ACTIVE PROJECT
            activeProject?.let { proj ->
                if (proj.comments.isNotEmpty()) {
                    Text(
                        text = if (isPersian) "📋 یادداشت‌های قبلی این پروژه (${proj.comments.size}):" else "📋 Previous Notes for this Project (${proj.comments.size}):",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    val sdf = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(proj.comments) { comment ->
                            Surface(
                                color = SurfaceVariantDark,
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, BorderDark),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                color = CopperContainer,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = comment.milestoneTag,
                                                    color = CopperSecondary,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = comment.authorName,
                                                color = TurquoisePrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Text(
                                            text = sdf.format(Date(comment.timestamp)),
                                            color = TextMuted,
                                            fontSize = 9.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = comment.text,
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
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
