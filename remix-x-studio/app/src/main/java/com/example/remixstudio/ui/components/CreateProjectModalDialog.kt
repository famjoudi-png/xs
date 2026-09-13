package com.example.remixstudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.ProjectMilestone
import com.example.remixstudio.data.model.ProjectTemplate
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProjectModalDialog(
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onCreateProject: (title: String, description: String, hub: StudioHub, deadline: String, category: String, tags: List<String>) -> Unit,
    onSelectStarterTemplate: ((ProjectTemplate) -> Unit)? = null
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedHub by remember { mutableStateOf(StudioHub.X_CREATIVE) }
    var selectedCategory by remember { mutableStateOf("Branding & Strategy") }
    var deadline by remember { mutableStateOf("2026-09-15") }
    var selectedTags by remember { mutableStateOf(setOf("Draft", "Design")) }
    var selectedStarterTemplate by remember { mutableStateOf<ProjectTemplate?>(null) }
    val presetCategoryTags = listOf("Draft", "Design", "Development")
    val projectCategories = listOf(
        "Branding & Strategy" to "استراتژی و هویت برند",
        "UI/UX App" to "طراحی رابط و تجربه کاربری",
        "AI Video & Film" to "تولید ویدیوی سینمایی AI",
        "Campaign & Marketing" to "کمپین و تبلیغات خلاق",
        "Web & SaaS" to "توسعه وب و محصول SaaS",
        "Digital Architecture" to "معماری محصول و داده"
    )

    val starterTemplates = remember {
        listOf(
            ProjectTemplate(
                id = "tpl_brand_identity",
                titleEn = "X Brand Identity System",
                titleFa = "سیستم هویت برند و آرکیتکچری",
                descriptionEn = "Luxury brand strategy, typography matrix, color tokens, guidelines & recurring kickoff notes.",
                descriptionFa = "استراتژی هویت برند لوکس فارسی، تایپوگرافی، پالت رنگی و یادداشت‌های جلسه آغازین.",
                hub = StudioHub.X_CREATIVE,
                defaultTags = listOf("Branding", "Typography", "Persian-First", "Guidelines"),
                defaultContent = """
                    # X STUDIO BRAND IDENTITY BLUEPRINT
                    
                    ## 1. Visual DNA & Color Matrix
                    - **Midnight Black**: #090A0F (Primary Background Canvas)
                    - **Turquoise Glow**: #00D2FF (Primary Action & Highlights)
                    - **Copper Accent**: #D48C46 (Secondary Accent & Luxury Badges)
                    
                    ## 2. Recurring Sync & Meeting Notes
                    - Weekly Creative Review: Tuesdays 10:00 AM
                    - Milestone Checkpoint: Bi-weekly Thursdays
                """.trimIndent(),
                defaultMilestones = listOf(
                    ProjectMilestone(id = "bm1", titleEn = "Brand Positioning & Value Proposition", titleFa = "جایگاه‌یابی و ارزش کلیدی برند", isCompleted = false, orderIndex = 0),
                    ProjectMilestone(id = "bm2", titleEn = "Visual Identity & Color Palette", titleFa = "هویت بصری و پالت رنگی", isCompleted = false, orderIndex = 1),
                    ProjectMilestone(id = "bm3", titleEn = "RTL Typography & Grid System", titleFa = "سیستم تایپوگرافی RTL و گرید", isCompleted = false, orderIndex = 2),
                    ProjectMilestone(id = "bm4", titleEn = "Brand Book & UI Kit Export", titleFa = "کتابچه برند و اکسپورت کتابخانه UI", isCompleted = false, orderIndex = 3)
                )
            ),
            ProjectTemplate(
                id = "tpl_web_app",
                titleEn = "Web & Mobile App Design",
                titleFa = "طراحی وب و اپلیکیشن موبایل",
                descriptionEn = "Product blueprint with glassmorphism, Jetpack Compose UI, Room DB & recurring sprint notes.",
                descriptionFa = "بلوپرینت محصول دیجیتال با دیزاین گلاسمورفیک، پایگاه داده روم و یادداشت‌های اسپرینت.",
                hub = StudioHub.X_DIGITAL,
                defaultTags = listOf("Mobile App", "Compose UI", "Glassmorphism", "Architecture"),
                defaultContent = """
                    # DIGITAL PRODUCT BLUEPRINT
                    
                    ## Architecture Stack
                    - **UI Framework**: Jetpack Compose (M3)
                    - **State Engine**: ViewModel + MutableStateFlow
                    - **Local Database**: Room DB Integration
                    
                    ## Recurring Sprint Meeting Notes
                    - Daily Standup: 09:30 AM
                    - Sprint Demo & Retrospective: Fridays 04:00 PM
                """.trimIndent(),
                defaultMilestones = listOf(
                    ProjectMilestone(id = "wm1", titleEn = "User Journey & Wireframing", titleFa = "مسیریابی کاربر و وایرفریم", isCompleted = false, orderIndex = 0),
                    ProjectMilestone(id = "wm2", titleEn = "Jetpack Compose Component System", titleFa = "سیستم کامپوننت‌های کامپوز", isCompleted = false, orderIndex = 1),
                    ProjectMilestone(id = "wm3", titleEn = "Local Room Persistence & Offline Mode", titleFa = "پایگاه داده روم و حالت آفلاین", isCompleted = false, orderIndex = 2),
                    ProjectMilestone(id = "wm4", titleEn = "QA Verification & Release Build", titleFa = "تست کیفی و نسخه نهایی", isCompleted = false, orderIndex = 3)
                )
            ),
            ProjectTemplate(
                id = "tpl_ai_video",
                titleEn = "AI Video Campaign Launch",
                titleFa = "کمپین تولید ویدیو با AI",
                descriptionEn = "Cinematic production brief with Higgsfield camera stack prompts, shot lists & review sync notes.",
                descriptionFa = "بریف تولید ویدیوی سینمایی همراه با استک دوربین، شات‌لیست و یادداشت‌های بازبینی.",
                hub = StudioHub.X_PRODUCTION,
                defaultTags = listOf("AI Video", "Director Brief", "Higgsfield", "Motion"),
                defaultContent = """
                    # AI CINEMATIC VIDEO CAMPAIGN
                    
                    ## Director Brief & Camera Stack
                    - **Camera**: Arri Alexa 35mm, F/1.8 lens
                    - **Lighting**: Cinematic turquoise rim light with volumetric haze
                    
                    ## Recurring Review Notes
                    - Storyboard & Script Approval: Monday Sync
                    - Render QA & Color Grading Sync: Thursday Sync
                """.trimIndent(),
                defaultMilestones = listOf(
                    ProjectMilestone(id = "vm1", titleEn = "Director Brief & Concept Storyboard", titleFa = "استوری‌بورد و بریف کارگردان", isCompleted = false, orderIndex = 0),
                    ProjectMilestone(id = "vm2", titleEn = "Higgsfield AI Prompt Generation", titleFa = "تولید پرامپت‌های ویدیویی AI", isCompleted = false, orderIndex = 1),
                    ProjectMilestone(id = "vm3", titleEn = "Persian Voice Synth & Sound Design", titleFa = "صداگذاری و سنتز گفتار فارسی", isCompleted = false, orderIndex = 2),
                    ProjectMilestone(id = "vm4", titleEn = "Color Grading & Final Render", titleFa = "اصلاح رنگ و رندر نهایی", isCompleted = false, orderIndex = 3)
                )
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AddCircleOutline,
                    contentDescription = null,
                    tint = TurquoisePrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPersian) "ایجاد پروژه جدید / انتخاب قالب آماده" else "Create New Project / Starter Template",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Starter Templates Gallery Bar
                Column {
                    Text(
                        text = if (isPersian) "قالب‌های ساختاریافته آماده (Starter Templates):" else "Starter Templates Gallery:",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(starterTemplates) { tpl ->
                            val isSel = selectedStarterTemplate?.id == tpl.id
                            Surface(
                                modifier = Modifier
                                    .width(180.dp)
                                    .clickable {
                                        selectedStarterTemplate = tpl
                                        title = if (isPersian) tpl.titleFa else tpl.titleEn
                                        description = if (isPersian) tpl.descriptionFa else tpl.descriptionEn
                                        selectedHub = tpl.hub
                                        selectedTags = tpl.defaultTags.toSet()
                                    }
                                    .border(
                                        width = if (isSel) 2.dp else 1.dp,
                                        color = if (isSel) TurquoisePrimary else BorderDark,
                                        shape = RoundedCornerShape(10.dp)
                                    ),
                                color = if (isSel) SurfaceVariantDark else SurfaceDark,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (isPersian) tpl.titleFa else tpl.titleEn,
                                        color = if (isSel) TurquoisePrimary else TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (isPersian) tpl.descriptionFa else tpl.descriptionEn,
                                        color = TextMuted,
                                        fontSize = 9.sp,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                Divider(color = BorderDark)
                // Title Field
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isPersian) "عنوان پروژه *" else "Project Title *", color = TextSecondary) },
                    placeholder = { Text(if (isPersian) "مثال: سیستم هویت بصری ایکس استودیو" else "e.g. X Studio Visual System", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TurquoisePrimary,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    singleLine = true
                )

                // Description Field
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isPersian) "توضیحات و اهداف پروژه" else "Description & Objectives", color = TextSecondary) },
                    placeholder = { Text(if (isPersian) "خلاصه استراتژی و تحویلی‌ها..." else "Strategy summary & deliverables...", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TurquoisePrimary,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    minLines = 2,
                    maxLines = 3
                )

                // Deadline Field
                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text(if (isPersian) "مهلت زمانی / ددلاین پروژه" else "Project Deadline", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Default.Event, contentDescription = null, tint = CopperSecondary) },
                    placeholder = { Text("YYYY-MM-DD", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CopperSecondary,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    singleLine = true
                )

                // Project Category Selection Chips
                Column {
                    Text(
                        text = if (isPersian) "دسته‌بندی اصلی پروژه (Category)" else "Project Category",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(projectCategories) { (catEn, catFa) ->
                            val isSelected = selectedCategory == catEn
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = catEn },
                                label = {
                                    Text(if (isPersian) catFa else catEn, fontSize = 11.sp)
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Category,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = if (isSelected) MidnightBlack else CopperSecondary
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CopperSecondary,
                                    selectedLabelColor = MidnightBlack,
                                    containerColor = SurfaceDark,
                                    labelColor = TextPrimary
                                )
                            )
                        }
                    }
                }

                // Category Tags Selection
                Column {
                    Text(
                        text = if (isPersian) "برچسب‌های دسته‌بندی پروژه (Category Tags)" else "Category Tags",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        presetCategoryTags.forEach { tag ->
                            val isSelected = selectedTags.contains(tag)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedTags = if (isSelected) {
                                        selectedTags - tag
                                    } else {
                                        selectedTags + tag
                                    }
                                },
                                label = {
                                    val faLabel = when (tag) {
                                        "Draft" -> "پیش‌نویس"
                                        "Design" -> "طراحی"
                                        "Development" -> "توسعه"
                                        else -> tag
                                    }
                                    Text(if (isPersian) faLabel else tag, fontSize = 11.sp)
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Tag,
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
                }

                // Hub Selection Label & Row
                Column {
                    Text(
                        text = if (isPersian) "انتخاب هاب تخصصی ایکس استودیو" else "Select X Studio Hub",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(StudioHub.values()) { hub ->
                            val isSelected = selectedHub == hub
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedHub = hub },
                                label = {
                                    Text(
                                        text = if (isPersian) hub.titleFa else hub.titleEn,
                                        fontSize = 11.sp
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
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val templateToUse = selectedStarterTemplate
                    if (templateToUse != null && onSelectStarterTemplate != null) {
                        onSelectStarterTemplate(templateToUse)
                    } else if (title.isNotBlank()) {
                        onCreateProject(title, description, selectedHub, deadline, selectedCategory, selectedTags.toList())
                    }
                },
                enabled = title.isNotBlank() || selectedStarterTemplate != null,
                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (selectedStarterTemplate != null)
                        (if (isPersian) "ایجاد با قالب آماده" else "Create From Starter Template")
                    else
                        (if (isPersian) "ایجاد و ذخیره" else "Create Project"),
                    color = MidnightBlack,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = if (isPersian) "انصراف" else "Cancel", color = TextMuted)
            }
        },
        containerColor = SurfaceDark,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.border(1.dp, BorderDark, RoundedCornerShape(20.dp))
    )
}
