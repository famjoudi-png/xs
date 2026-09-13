package com.example.remixstudio.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.components.GlassCard
import com.example.remixstudio.ui.components.StudioSnackbarState
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.Screen
import com.example.remixstudio.ui.viewmodel.StudioViewModel

enum class AiStudioEngineMode(val titleEn: String, val titleFa: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    HIGGSFIELD_VIDEO("Higgsfield Video", "ویدیو و استک دوربین", Icons.Default.Videocam),
    DIRECTOR_BRIEF("Director Brief", "بریف و پلان‌بندی", Icons.Default.MovieFilter),
    PERSIAN_REMIXER("Content Remixer", "بازآفرینی محتوا", Icons.Default.AutoFixHigh),
    HUB_BLUEPRINT("Hub Blueprint", "معماری هاب‌ها", Icons.Default.Hub)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiRemixerScreen(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean
) {
    var selectedEngineMode by remember { mutableStateOf(AiStudioEngineMode.HIGGSFIELD_VIDEO) }

    // Higgsfield Video Engine States
    var videoScenePrompt by remember { mutableStateOf("") }
    var selectedCameraStack by remember { mutableStateOf("ARRI Alexa 65, 35mm Master Prime, Anamorphic") }
    var selectedLighting by remember { mutableStateOf("Cinematic volumetric lighting, turquoise & copper rim light") }
    var selectedMood by remember { mutableStateOf("A24 Dark Atmospheric Noir") }
    var selectedMotionSpeed by remember { mutableStateOf("0.5x Slow Orbit") }

    // Director Brief States
    var briefProjectTitle by remember { mutableStateOf("") }
    var briefConcept by remember { mutableStateOf("") }
    var briefStyle by remember { mutableStateOf("A24 Cinematic Editorial") }

    // Persian Remixer States
    var remixSourceText by remember { mutableStateOf("") }
    var selectedRemixTarget by remember { mutableStateOf("Social Campaign & Academy Lesson") }

    // Hub Blueprint States
    var blueprintPrompt by remember { mutableStateOf("") }
    var selectedHub by remember { mutableStateOf(StudioHub.X_AI_LAB) }

    // Save project dialog
    var showSaveProjectDialog by remember { mutableStateOf(false) }
    var saveProjectTitle by remember { mutableStateOf("") }

    val generatedOutput by viewModel.generatedAiOutput.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(TurquoisePrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "موتور هوش مصنوعی X Studio" else "X Studio AI Content OS",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "تولید پرامپت هیگزفیلد، بریف کارگردانی و معماری محتوا" else "Higgsfield Prompts, Director Briefs & Knowledge OS",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.HOME) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.setLanguagePersian(!isPersian) }) {
                        Text(
                            text = if (isPersian) "EN" else "فا",
                            color = TurquoisePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightBlack)
            )
        },
        containerColor = MidnightBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mode Selector Tabs (Glassmorphic)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiStudioEngineMode.values().forEach { mode ->
                    val isSelected = selectedEngineMode == mode
                    Surface(
                        onClick = { selectedEngineMode = mode },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) TurquoisePrimary else SurfaceDark,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) TurquoisePrimary else BorderDark
                        ),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = mode.icon,
                                contentDescription = null,
                                tint = if (isSelected) MidnightBlack else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) mode.titleFa else mode.titleEn,
                                color = if (isSelected) MidnightBlack else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Mode-specific Configuration Panels
            AnimatedContent(
                targetState = selectedEngineMode,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing))
                },
                label = "AiEngineModeTransition"
            ) { mode ->
                when (mode) {
                    AiStudioEngineMode.HIGGSFIELD_VIDEO -> {
                        // Higgsfield Camera Stacks & Video Engine
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = Color(0xDD111728)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (isPersian) "🎬 تنظیمات دوربین و پرامپت Higgsfield" else "🎬 Higgsfield Video & Camera Stacks",
                                        color = TurquoisePrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "8K Cinematic",
                                        color = CopperSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedTextField(
                                    value = videoScenePrompt,
                                    onValueChange = { videoScenePrompt = it },
                                    label = { Text(if (isPersian) "توصیف صحنه و سناریو" else "Scene & Action Description", color = TextSecondary) },
                                    placeholder = {
                                        Text(
                                            if (isPersian) "مثال: عبور خودروی لوکس در باران شبانه با بازتاب نورهای فیروزه‌ای..." else "E.g. A hypercar gliding through night rain with turquoise neon reflections...",
                                            color = TextMuted,
                                            fontSize = 12.sp
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    minLines = 2
                                )

                                Text(
                                    text = if (isPersian) "استک دوربین و لنز سینمایی:" else "Camera Stack & Sensor:",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "ARRI Alexa 65 Anamorphic",
                                        "RED V-Raptor 8K",
                                        "Sony FX9 Master Prime",
                                        "16mm Vintage Film Grain"
                                    ).forEach { stack ->
                                        FilterChip(
                                            selected = selectedCameraStack == stack,
                                            onClick = { selectedCameraStack = stack },
                                            label = { Text(stack, fontSize = 10.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = TurquoisePrimary.copy(alpha = 0.2f),
                                                selectedLabelColor = TurquoisePrimary,
                                                containerColor = SurfaceDark,
                                                labelColor = TextSecondary
                                            )
                                        )
                                    }
                                }

                                Text(
                                    text = if (isPersian) "طیف نورپردازی و اتمسفر:" else "Lighting & Atmosphere:",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "A24 Dark Noir & Volumetric Fog",
                                        "Apple Minimal Pure White & Soft Rim",
                                        "Cyberpunk Turquoise & Copper Neon",
                                        "Golden Hour Cinematic Flare"
                                    ).forEach { mood ->
                                        FilterChip(
                                            selected = selectedMood == mood,
                                            onClick = { selectedMood = mood },
                                            label = { Text(mood, fontSize = 10.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = CopperSecondary.copy(alpha = 0.2f),
                                                selectedLabelColor = CopperSecondary,
                                                containerColor = SurfaceDark,
                                                labelColor = TextSecondary
                                            )
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        viewModel.generateHiggsfieldPrompt(
                                            sceneDescription = videoScenePrompt.ifBlank { "Cinematic X Studio visual universe reveal" },
                                            cameraStack = selectedCameraStack,
                                            lighting = selectedLighting,
                                            mood = selectedMood,
                                            snackbarState = snackbarState
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    enabled = !isLoading
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MidnightBlack)
                                    } else {
                                        Icon(Icons.Default.Videocam, contentDescription = null, tint = MidnightBlack)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isPersian) "تولید پرامپت هیگزفیلد با هوش مصنوعی" else "Generate Higgsfield Video Prompt",
                                            color = MidnightBlack,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AiStudioEngineMode.DIRECTOR_BRIEF -> {
                        // Director Brief & Shot List Engine
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = Color(0xDD111728)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (isPersian) "🎬 تدوین بریف کارگردانی و لیست پلان‌ها" else "🎬 Director Brief & Shot List Composer",
                                    color = TurquoisePrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                OutlinedTextField(
                                    value = briefProjectTitle,
                                    onValueChange = { briefProjectTitle = it },
                                    label = { Text(if (isPersian) "عنوان پروژه یا کمپین" else "Project / Campaign Title", color = TextSecondary) },
                                    placeholder = { Text("E.g. X Nexus Product Teaser 2026", color = TextMuted, fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )

                                OutlinedTextField(
                                    value = briefConcept,
                                    onValueChange = { briefConcept = it },
                                    label = { Text(if (isPersian) "ایده و روایت کلیدی" else "Narrative & Core Concept", color = TextSecondary) },
                                    placeholder = {
                                        Text(
                                            if (isPersian) "داستان پیوند انسان با هوش مصنوعی در معماری آینده..." else "Story of human-AI synergy in future architecture...",
                                            color = TextMuted,
                                            fontSize = 12.sp
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    minLines = 2
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "A24 Cinematic Editorial",
                                        "Pixar Emotive Storytelling",
                                        "NASA High-Tech Operational",
                                        "Apple Minimalist Commercial"
                                    ).forEach { style ->
                                        FilterChip(
                                            selected = briefStyle == style,
                                            onClick = { briefStyle = style },
                                            label = { Text(style, fontSize = 10.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = TurquoisePrimary.copy(alpha = 0.2f),
                                                selectedLabelColor = TurquoisePrimary,
                                                containerColor = SurfaceDark,
                                                labelColor = TextSecondary
                                            )
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        viewModel.generateDirectorBrief(
                                            projectTitle = briefProjectTitle.ifBlank { "Untitled X Project" },
                                            concept = briefConcept.ifBlank { "Architectural content ecosystem" },
                                            style = briefStyle,
                                            snackbarState = snackbarState
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    enabled = !isLoading
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MidnightBlack)
                                    } else {
                                        Icon(Icons.Default.MovieFilter, contentDescription = null, tint = MidnightBlack)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isPersian) "تولید بریف کارگردانی و لیست نماها" else "Generate Director Brief & Shots",
                                            color = MidnightBlack,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AiStudioEngineMode.PERSIAN_REMIXER -> {
                        // Persian Content Remixer
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = Color(0xDD111728)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (isPersian) "📝 بازآفرینی محتوا به زبان فارسی فاخر" else "📝 Persian Content Architecture Remixer",
                                    color = TurquoisePrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                OutlinedTextField(
                                    value = remixSourceText,
                                    onValueChange = { remixSourceText = it },
                                    label = { Text(if (isPersian) "متن خام یا ایده مقاله" else "Source Text / Raw Concept", color = TextSecondary) },
                                    placeholder = {
                                        Text(
                                            if (isPersian) "متن خام را اینجا کپی کنید تا به پست شبکه اجتماعی، درسنامه آکادمی یا سند استراتژی تبدیل شود..." else "Paste raw draft to convert into social campaigns, academy lessons, or playbooks...",
                                            color = TextMuted,
                                            fontSize = 12.sp
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    minLines = 3
                                )

                                Text(
                                    text = if (isPersian) "قالب خروجی مورد نظر:" else "Target Remixed Format:",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "Social Campaign & Hook",
                                        "Academy Course Lesson",
                                        "Brand Identity Playbook",
                                        "Executive Pitch & Deck"
                                    ).forEach { target ->
                                        FilterChip(
                                            selected = selectedRemixTarget == target,
                                            onClick = { selectedRemixTarget = target },
                                            label = { Text(target, fontSize = 10.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = TurquoisePrimary.copy(alpha = 0.2f),
                                                selectedLabelColor = TurquoisePrimary,
                                                containerColor = SurfaceDark,
                                                labelColor = TextSecondary
                                            )
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        viewModel.remixPersianContent(
                                            sourceContent = remixSourceText.ifBlank { "X Studio universal content operating system guidelines" },
                                            targetFormat = selectedRemixTarget,
                                            snackbarState = snackbarState
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    enabled = !isLoading
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MidnightBlack)
                                    } else {
                                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = MidnightBlack)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isPersian) "بازآفرینی محتوا با ادبیات فاخر" else "Remix to Persian Format",
                                            color = MidnightBlack,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AiStudioEngineMode.HUB_BLUEPRINT -> {
                        // Hub Blueprint Engine
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = Color(0xDD111728)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (isPersian) "🌐 تولید ساختار و نقشه راه هاب‌های استودیو" else "🌐 Studio Hubs Blueprint Generator",
                                    color = TurquoisePrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                OutlinedTextField(
                                    value = blueprintPrompt,
                                    onValueChange = { blueprintPrompt = it },
                                    label = { Text(if (isPersian) "پرامپت توسعه هاب" else "Hub Initiative Prompt", color = TextSecondary) },
                                    placeholder = { Text("E.g. Design autonomous campaign delivery engine...", color = TextMuted, fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StudioHub.values().forEach { hub ->
                                        FilterChip(
                                            selected = selectedHub == hub,
                                            onClick = { selectedHub = hub },
                                            label = { Text(if (isPersian) hub.titleFa else hub.titleEn, fontSize = 10.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = TurquoisePrimary.copy(alpha = 0.2f),
                                                selectedLabelColor = TurquoisePrimary,
                                                containerColor = SurfaceDark,
                                                labelColor = TextSecondary
                                            )
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        viewModel.generateAiRemix(
                                            prompt = blueprintPrompt.ifBlank { "Architecture and deliverables for ${selectedHub.titleEn}" },
                                            hub = selectedHub,
                                            snackbarState = snackbarState
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    enabled = !isLoading
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MidnightBlack)
                                    } else {
                                        Icon(Icons.Default.Hub, contentDescription = null, tint = MidnightBlack)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isPersian) "تولید بلوپرینت هاب با Gemini" else "Generate Hub Blueprint",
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
            }

            // AI Output Card & Action Buttons
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = TurquoisePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "خروجی هوش مصنوعی X Studio" else "Generated AI Blueprint",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (generatedOutput.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                // Save as project button
                                IconButton(onClick = {
                                    saveProjectTitle = "Remixed Project - ${selectedEngineMode.titleEn}"
                                    showSaveProjectDialog = true
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Save,
                                        contentDescription = "Save as Project",
                                        tint = TurquoisePrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Copy button
                                IconButton(onClick = {
                                    clipboardManager.setText(AnnotatedString(generatedOutput))
                                    snackbarState.showSnackbar(
                                        messageEn = "AI output copied to clipboard!",
                                        messageFa = "خروجی هوش مصنوعی در کلیپ‌بورد کپی شد!",
                                        isSuccess = true
                                    )
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy",
                                        tint = CopperSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (generatedOutput.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0D121F)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isPersian) "یکی از ابزارهای بالا را انتخاب کرده و دکمه تولید را لمس کنید." else "Select an AI tool above and click Generate.",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        SelectionContainer {
                            Text(
                                text = generatedOutput,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                lineHeight = 22.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0D121F), RoundedCornerShape(10.dp))
                                    .padding(14.dp)
                            )
                        }

                        // Quick Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(generatedOutput))
                                    snackbarState.showSnackbar(
                                        messageEn = "Copied to clipboard!",
                                        messageFa = "در کلیپ‌بورد کپی شد!",
                                        isSuccess = true
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, BorderDark),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "کپی متن" else "Copy Text", color = TextPrimary, fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    viewModel.saveGeneratedAiToNewProject(
                                        title = if (briefProjectTitle.isNotBlank()) briefProjectTitle else "AI Remixed - ${selectedEngineMode.titleEn}",
                                        hub = selectedHub,
                                        content = generatedOutput,
                                        snackbarState = snackbarState
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPersian) "ذخیره به عنوان پروژه" else "Save as Project", color = MidnightBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Save as Project Dialog
    if (showSaveProjectDialog) {
        AlertDialog(
            onDismissRequest = { showSaveProjectDialog = false },
            title = {
                Text(
                    text = if (isPersian) "ذخیره به عنوان پروژه خلاقانه" else "Save as Creative Project",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isPersian) "نام پروژه را وارد کنید تا خروجی هوش مصنوعی در پایگاه داده ذخیره شود:" else "Enter project title to save AI output to Firestore & Room database:",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = saveProjectTitle,
                        onValueChange = { saveProjectTitle = it },
                        label = { Text("Title", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSaveProjectDialog = false
                        viewModel.saveGeneratedAiToNewProject(
                            title = saveProjectTitle,
                            hub = selectedHub,
                            content = generatedOutput,
                            snackbarState = snackbarState
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary)
                ) {
                    Text(if (isPersian) "ذخیره در فایرستور" else "Save to Firestore", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveProjectDialog = false }) {
                    Text(if (isPersian) "انصراف" else "Cancel", color = TextSecondary)
                }
            },
            containerColor = SurfaceDark
        )
    }
}
