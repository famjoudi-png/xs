package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*
import java.util.UUID

private fun getHubVectorIcon(hub: StudioHub): androidx.compose.ui.graphics.vector.ImageVector {
    return when (hub) {
        StudioHub.X_ARCHITECTURY -> Icons.Default.AccountTree
        StudioHub.X_CREATIVE -> Icons.Default.Palette
        StudioHub.X_MEDIA -> Icons.Default.Podcasts
        StudioHub.X_PRODUCTION -> Icons.Default.Movie
        StudioHub.X_DIGITAL -> Icons.Default.Devices
        StudioHub.X_EXPERIENCE -> Icons.Default.TouchApp
        StudioHub.X_ADVERTISING -> Icons.Default.Campaign
        StudioHub.X_AI_LAB -> Icons.Default.AutoAwesome
    }
}

/**
 * AddProjectModalBottomSheet
 *
 * Material 3 ModalBottomSheet allowing creators and content directors to initialize
 * a new project document with mandatory fields (Project Name, Description, Hub & Category),
 * committing directly to Firestore with instantaneous local Room database caching.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProjectModalBottomSheet(
    isPersian: Boolean = true,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    onDismiss: () -> Unit,
    onSaveProject: (title: String, description: String, hub: StudioHub, category: String, tags: List<String>) -> Unit
) {
    var projectName by remember { mutableStateOf("") }
    var projectDescription by remember { mutableStateOf("") }
    var selectedHub by remember { mutableStateOf(StudioHub.X_CREATIVE) }
    var selectedCategory by remember { mutableStateOf("Brand Strategy") }
    var tagInput by remember { mutableStateOf("") }
    var tagsList by remember { mutableStateOf(listOf("X-Studio", "Active")) }

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        "Brand Strategy",
        "Cinematic AI Video",
        "SaaS Product OS",
        "Persian Typography",
        "Content Architecture",
        "Creative AI Remix",
        "Knowledge Base",
        "Campaign Launch"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = TurquoisePrimary.copy(alpha = 0.5f)
            )
        },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.testTag("add_project_modal_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        color = TurquoiseContainer,
                        border = BorderStroke(1.dp, TurquoisePrimary)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isPersian) "ایجاد و ثبت پروژه جدید" else "Add New Project",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "ذخیره‌سازی مستقیم در Firestore با کش آفلاین Room" else "Direct Firestore sync with local Room cache",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_add_project_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Error Banner
            AnimatedVisibility(visible = errorMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0x33FF5252),
                    border = BorderStroke(1.dp, Color(0xFFFF5252))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage ?: "",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Field: Project Name
            Text(
                text = if (isPersian) "نام پروژه *" else "Project Name *",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            OutlinedTextField(
                value = projectName,
                onValueChange = {
                    projectName = it
                    if (errorMessage != null) errorMessage = null
                },
                placeholder = {
                    Text(
                        text = if (isPersian) "مثال: سیستم هویت بصری استودیو" else "e.g. X Studio Visual Identity",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Create,
                        contentDescription = null,
                        tint = TurquoisePrimary
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TurquoisePrimary,
                    unfocusedBorderColor = BorderDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = TurquoisePrimary
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("project_name_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Field: Project Description
            Text(
                text = if (isPersian) "توضیحات و اهداف استراتژیک *" else "Project Description *",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            OutlinedTextField(
                value = projectDescription,
                onValueChange = {
                    projectDescription = it
                    if (errorMessage != null) errorMessage = null
                },
                placeholder = {
                    Text(
                        text = if (isPersian) "شرح خروجی‌های مورد انتظار، تارگت مخاطبان و پیام اصلی..." else "Define core deliverables, target personas, and creative vision...",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = TurquoisePrimary
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TurquoisePrimary,
                    unfocusedBorderColor = BorderDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = TurquoisePrimary
                ),
                shape = RoundedCornerShape(12.dp),
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("project_description_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Studio Hub Selector
            Text(
                text = if (isPersian) "انتخاب هاب استودیویی (Studio Hub)" else "Studio Hub",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(StudioHub.values()) { hub ->
                    val isSelected = selectedHub == hub
                    Surface(
                        modifier = Modifier
                            .clickable { selectedHub = hub }
                            .testTag("hub_chip_${hub.name}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) TurquoisePrimary.copy(alpha = 0.2f) else SurfaceVariantDark,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) TurquoisePrimary else BorderDark
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = getHubVectorIcon(hub),
                                contentDescription = null,
                                tint = if (isSelected) TurquoisePrimary else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) hub.titleFa else hub.titleEn,
                                color = if (isSelected) TurquoisePrimary else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category Selector
            Text(
                text = if (isPersian) "دسته‌بندی محتوا" else "Content Category",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    Surface(
                        modifier = Modifier
                            .clickable { selectedCategory = cat }
                            .testTag("category_chip_${cat.replace(" ", "_")}"),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) CopperSecondary.copy(alpha = 0.2f) else SurfaceVariantDark,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) CopperSecondary else BorderDark
                        )
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) CopperSecondary else TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tags Input
            Text(
                text = if (isPersian) "تگ‌های پروژه" else "Tags",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = tagInput,
                    onValueChange = { tagInput = it },
                    placeholder = {
                        Text(
                            text = if (isPersian) "تگ جدید (مثال: کمپین)" else "New tag (e.g. Campaign)",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TurquoisePrimary,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tag_input_field")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val trimmed = tagInput.trim()
                        if (trimmed.isNotEmpty() && !tagsList.contains(trimmed)) {
                            tagsList = tagsList + trimmed
                            tagInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariantDark, contentColor = TurquoisePrimary),
                    border = BorderStroke(1.dp, TurquoisePrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("add_tag_button")
                ) {
                    Text(text = if (isPersian) "افزودن" else "Add", fontSize = 12.sp)
                }
            }

            if (tagsList.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    items(tagsList) { tag ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF131B2E),
                            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.3f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "#$tag", color = TurquoisePrimary, fontSize = 11.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove tag",
                                    tint = TextSecondary,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { tagsList = tagsList.filter { it != tag } }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Action Buttons (Save to Firestore & Cancel)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cancel_add_project_button"),
                    border = BorderStroke(1.dp, BorderDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isPersian) "انصراف" else "Cancel",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = {
                        if (projectName.isBlank()) {
                            errorMessage = if (isPersian) "لطفاً نام پروژه را وارد کنید." else "Please enter a project name."
                            return@Button
                        }
                        if (projectDescription.isBlank()) {
                            errorMessage = if (isPersian) "لطفاً توضیحات پروژه را وارد کنید." else "Please enter a project description."
                            return@Button
                        }
                        isSubmitting = true
                        onSaveProject(
                            projectName.trim(),
                            projectDescription.trim(),
                            selectedHub,
                            selectedCategory,
                            tagsList
                        )
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp)
                        .testTag("save_project_to_firestore_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSubmitting
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = MidnightBlack,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "در حال ثبت در فایراستور..." else "Saving...",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            tint = MidnightBlack,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "ذخیره در فایراستور" else "Save to Firestore",
                            color = MidnightBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
