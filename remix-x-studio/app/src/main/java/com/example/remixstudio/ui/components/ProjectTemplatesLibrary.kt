package com.example.remixstudio.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.ProjectMilestone
import com.example.remixstudio.data.model.ProjectTemplate
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*

@Composable
fun ProjectTemplatesLibrary(
    isPersian: Boolean,
    onApplyTemplate: (ProjectTemplate) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedTemplate by remember { mutableStateOf<ProjectTemplate?>(null) }

    val templatesList = remember {
        listOf(
            ProjectTemplate(
                id = "tpl_brand_identity",
                titleEn = "X Brand Identity System",
                titleFa = "سیستم هویت برند و آرکیتکچری",
                descriptionEn = "Complete Persian-first luxury brand strategy, typography matrix, color tokens, and guidelines.",
                descriptionFa = "استراتژی هویت برند لوکس فارسی، ماتریس تایپوگرافی، توکن‌های رنگی و کتابچه راهنمای جامع.",
                hub = StudioHub.X_CREATIVE,
                defaultTags = listOf("Branding", "Typography", "Persian-First", "Guidelines"),
                defaultContent = """
                    # X STUDIO BRAND IDENTITY ARCHITECTURE
                    
                    ## 1. Visual DNA & Color Matrix
                    - **Midnight Black**: #090A0F (Primary Background Canvas)
                    - **Turquoise Glow**: #00D2FF (Primary Action & Highlights)
                    - **Copper Accent**: #D48C46 (Secondary Accent & Luxury Badges)
                    - **Space Navy**: #101422 (Card Containers & Surface Variant)
                    
                    ## 2. Typography Guidelines
                    - Persian Font Hierarchy: Bold Display Titles + Clean High-Readability Body Text
                    - Strict RTL Alignment and Grid Spacing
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
                descriptionEn = "Next-generation digital product blueprint with glassmorphism, adaptive layouts, and Room/Firestore architecture.",
                descriptionFa = "بلوپرینت محصول دیجیتال نسل جدید با دیزاین گلاسمورفیک، چیدمان واکنش‌گرا و معماری داده.",
                hub = StudioHub.X_DIGITAL,
                defaultTags = listOf("Mobile App", "Compose UI", "Glassmorphism", "Architecture"),
                defaultContent = """
                    # DIGITAL PRODUCT BLUEPRINT
                    
                    ## Architecture Stack
                    - **UI Framework**: Jetpack Compose (M3)
                    - **State Engine**: ViewModel + MutableStateFlow
                    - **Local Database**: Room DB Integration
                    - **Cloud Sync**: Firebase Firestore + OAuth
                    
                    ## UI System
                    - Dark Mode First layout with smooth entry animations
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
                descriptionEn = "Cinematic video production brief with Higgsfield camera stack prompts, shot lists, and motion direction.",
                descriptionFa = "بریف تولید ویدیوی سینمایی همراه با استک دوربین هوش مصنوعی، شات‌لیست و جهت‌دهی حرکت.",
                hub = StudioHub.X_PRODUCTION,
                defaultTags = listOf("AI Video", "Director Brief", "Higgsfield", "Motion"),
                defaultContent = """
                    # AI CINEMATIC VIDEO CAMPAIGN
                    
                    ## Director Brief & Camera Stack
                    - **Camera**: Arri Alexa 35mm, F/1.8 lens
                    - **Lighting**: Cinematic turquoise rim light with volumetric copper atmospheric haze
                    - **Shot Sequence**: Opening wide landscape -> Pan down to subject -> High speed orbit reveal
                """.trimIndent(),
                defaultMilestones = listOf(
                    ProjectMilestone(id = "vm1", titleEn = "Director Brief & Concept Storyboard", titleFa = "استوری‌بورد و بریف کارگردان", isCompleted = false, orderIndex = 0),
                    ProjectMilestone(id = "vm2", titleEn = "Higgsfield AI Prompt Generation", titleFa = "تولید پرامپت‌های ویدیویی AI", isCompleted = false, orderIndex = 1),
                    ProjectMilestone(id = "vm3", titleEn = "Persian Voice Synth & Sound Design", titleFa = "صداگذاری و سنتز گفتار فارسی", isCompleted = false, orderIndex = 2),
                    ProjectMilestone(id = "vm4", titleEn = "Color Grading & Final Render", titleFa = "اصلاح رنگ و رندر نهایی", isCompleted = false, orderIndex = 3)
                )
            ),
            ProjectTemplate(
                id = "tpl_content_engine",
                titleEn = "Content Strategy & Campaign",
                titleFa = "استراتژی محتوا و کمپین",
                descriptionEn = "Multi-platform media network campaign with carousels, video scripts, and executive reports.",
                descriptionFa = "کمپین جامع شبکه رسانه‌ای برای شبکه‌های اجتماعی، اسکریپت‌های ویدیو و گزارش‌های مدیریتی.",
                hub = StudioHub.X_MEDIA,
                defaultTags = listOf("Content OS", "Campaign", "Media Network", "Social"),
                defaultContent = """
                    # X MEDIA CONTENT OS BLUEPRINT
                    
                    ## Deliverables Matrix
                    - 3 Strategic Carousel Posts
                    - 1 Executive Market Analysis Report
                    - 5 Short Video Scripts for AI Voiceover
                """.trimIndent(),
                defaultMilestones = listOf(
                    ProjectMilestone(id = "cm1", titleEn = "Audience Research & Objective", titleFa = "تحقیقات مخاطب و هدف‌گذاری", isCompleted = false, orderIndex = 0),
                    ProjectMilestone(id = "cm2", titleEn = "Editorial & Carousel Copywriting", titleFa = "تولید محتوا و کپشن‌ها", isCompleted = false, orderIndex = 1),
                    ProjectMilestone(id = "cm3", titleEn = "Visual Assets & Motion Storyboarding", titleFa = "طراحی دارایی‌های بصری", isCompleted = false, orderIndex = 2),
                    ProjectMilestone(id = "cm4", titleEn = "Publication Schedule & Performance QA", titleFa = "زمان‌بندی انتشار و پایش بازخورد", isCompleted = false, orderIndex = 3)
                )
            )
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, TurquoiseContainer, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isPersian) "کتابخانه قالب‌های آماده پروژه (Project Templates)" else "Pre-defined Project Templates Library",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "اعمال خودکار ساختار، مایلستون‌ها و متادیتای اولیه" else "Auto-populate blueprint, tags & milestones",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = TurquoisePrimary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Text(
                        text = if (isPersian) "یک قالب را برای مقداردهی اولیه پروژه انتخاب کنید:" else "Select a template to initialize your project:",
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Templates Carousel
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(templatesList) { template ->
                            val isSelected = selectedTemplate?.id == template.id
                            Surface(
                                modifier = Modifier
                                    .width(220.dp)
                                    .clickable { selectedTemplate = template }
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) TurquoisePrimary else BorderDark,
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                color = SurfaceVariantDark,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    // Hub Badge
                                    Surface(
                                        color = TurquoiseContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (isPersian) template.hub.titleFa else template.hub.titleEn,
                                            color = TurquoisePrimary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = if (isPersian) template.titleFa else template.titleEn,
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = if (isPersian) template.descriptionFa else template.descriptionEn,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 3,
                                        lineHeight = 15.sp
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Flag,
                                            contentDescription = null,
                                            tint = CopperSecondary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isPersian) "${template.defaultMilestones.size} مایلستون" else "${template.defaultMilestones.size} Milestones",
                                            color = CopperSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Apply Selected Template Button
                    if (selectedTemplate != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                selectedTemplate?.let { onApplyTemplate(it) }
                                expanded = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "اعمال قالب «${selectedTemplate?.titleFa}» به پروژه" else "Apply Template '${selectedTemplate?.titleEn}'",
                                color = MidnightBlack,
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
