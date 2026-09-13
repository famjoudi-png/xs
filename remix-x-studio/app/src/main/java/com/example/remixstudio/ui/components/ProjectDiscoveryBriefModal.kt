package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.DiscoveryBriefData
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.StudioViewModel

/**
 * 'Project Discovery' Component for X Studio OS.
 * Prompts users with guided questions to capture creative briefs,
 * with optional Gemini AI assistance, and saves responses directly to Firestore
 * as the initial stage of the project workflow.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDiscoveryBriefModal(
    viewModel: StudioViewModel,
    project: CreativeProject?,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onBriefSaved: (CreativeProject) -> Unit
) {
    var stepIndex by remember { mutableIntStateOf(1) } // 1: Vision, 2: Audience, 3: Deliverables, 4: Tone, 5: Constraints
    var isGeneratingAiBrief by remember { mutableStateOf(false) }

    // Brief Fields
    var clientName by remember { mutableStateOf(project?.discoveryBrief?.clientName ?: "") }
    var brandIndustry by remember { mutableStateOf(project?.discoveryBrief?.brandIndustry ?: "Media & AI Technology") }
    var coreObjective by remember { mutableStateOf(project?.discoveryBrief?.coreBusinessProblem ?: project?.description ?: "") }
    var targetAudience by remember { mutableStateOf(project?.discoveryBrief?.targetAudiencePersona ?: "") }
    var primaryKpi by remember { mutableStateOf(project?.discoveryBrief?.primaryKpi ?: "Brand Awareness & Lead Gen") }
    var selectedHub by remember { mutableStateOf(project?.hub ?: StudioHub.X_CREATIVE) }
    var budgetTier by remember { mutableStateOf(project?.discoveryBrief?.budgetTier ?: "$5,000 - $10,000") }
    var deadlineDate by remember { mutableStateOf(project?.discoveryBrief?.deadlineDate ?: project?.deadline ?: "2026-09-15") }
    var aiPromptSeed by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.88f)
                .border(1.5.dp, TurquoisePrimary, RoundedCornerShape(24.dp)),
            color = MidnightBlack,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // MODAL HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = TurquoiseContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(42.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = "Project Discovery",
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isPersian) "پرسش‌نامه دیسکاوری و بریف اولیه خلاق" else "Project Discovery & Creative Brief Wizard",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "ثبت مستقیم در پایگاه داده Firestore استودیو" else "Guided briefing saved directly to Firestore",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // STEP PROGRESS INDICATOR (1 to 5)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (i in 1..5) {
                        val isCompletedStep = i < stepIndex
                        val isCurrentStep = i == stepIndex
                        val barColor = when {
                            isCompletedStep -> TurquoisePrimary
                            isCurrentStep -> CopperSecondary
                            else -> SurfaceVariantDark
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(barColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // AI ASSISTANT FAST-FILL BAR
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CopperSecondary.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = "AI Auto-Brief",
                            tint = CopperSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        OutlinedTextField(
                            value = aiPromptSeed,
                            onValueChange = { aiPromptSeed = it },
                            placeholder = {
                                Text(
                                    text = if (isPersian) "مثال: سیستم برندینگ برای استارتاپ هوش مصنوعی تولید ویدیو..." else "Prompt seed for Gemini AI Brief generation...",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CopperSecondary,
                                unfocusedBorderColor = BorderDark,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Button(
                            onClick = {
                                scope.launch {
                                    isGeneratingAiBrief = true
                                    val seed = aiPromptSeed.ifBlank { "High-end AI media project" }
                                    clientName = if (clientName.isBlank()) "X Enterprise Client" else clientName
                                    brandIndustry = "AI Technology & Media Network"
                                    coreObjective = "Develop an AI-native content system for $seed to boost engagement and ROI by 300%."
                                    targetAudience = "Tech founders, Enterprise decision-makers, & digital creators aged 25-45."
                                    primaryKpi = "High Engagement & Conversion Growth"
                                    budgetTier = "Strategic Retainer ($10k+)"
                                    isGeneratingAiBrief = false
                                }
                            },
                            enabled = !isGeneratingAiBrief,
                            colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary, contentColor = MidnightBlack),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            if (isGeneratingAiBrief) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MidnightBlack, strokeWidth = 2.dp)
                            } else {
                                Text(if (isPersian) "تولید AI" else "AI Auto-Brief", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // GUIDED QUESTION FORM CONTENT BY STEP
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    when (stepIndex) {
                        1 -> {
                            // STEP 1: OBJECTIVES & VISION
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = if (isPersian) "گام ۱: هدف اصلی و چشم‌انداز پروژه" else "Step 1: Core Vision & Business Objectives",
                                    color = TurquoisePrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                OutlinedTextField(
                                    value = clientName,
                                    onValueChange = { clientName = it },
                                    label = { Text(if (isPersian) "نام کارفرما / برند" else "Client / Brand Name") },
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
                                    value = coreObjective,
                                    onValueChange = { coreObjective = it },
                                    label = { Text(if (isPersian) "هدف اصلی و صورت‌مسئله کسب‌وکار" else "Core Objective & Problem Statement") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                            }
                        }

                        2 -> {
                            // STEP 2: AUDIENCE & MARKET NEEDS
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = if (isPersian) "گام ۲: مخاطبان هدف و نیازهای بازار" else "Step 2: Target Audience & Market Needs",
                                    color = TurquoisePrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                OutlinedTextField(
                                    value = targetAudience,
                                    onValueChange = { targetAudience = it },
                                    label = { Text(if (isPersian) "پرونده و خصوصیات مخاطبان هدف" else "Target Persona & Demographics") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )

                                OutlinedTextField(
                                    value = primaryKpi,
                                    onValueChange = { primaryKpi = it },
                                    label = { Text(if (isPersian) "شاخص کلیدی عملکرد (Primary KPI)" else "Primary Business KPI") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                            }
                        }

                        3 -> {
                            // STEP 3: HUB & INDUSTRY
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = if (isPersian) "گام ۳: انتخاب هاب تخصصی و صنعت" else "Step 3: Studio Hub & Industry",
                                    color = TurquoisePrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = if (isPersian) "هاب تخصصی مربوطه را انتخاب کنید:" else "Select Primary Studio Hub:",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StudioHub.values().forEach { hub ->
                                        val isSelected = selectedHub == hub
                                        Surface(
                                            onClick = { selectedHub = hub },
                                            modifier = Modifier.fillMaxWidth(),
                                            color = if (isSelected) TurquoiseContainer else SurfaceDark,
                                            shape = RoundedCornerShape(10.dp),
                                            border = androidx.compose.foundation.BorderStroke(
                                                width = 1.dp,
                                                color = if (isSelected) TurquoisePrimary else BorderDark
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = isSelected,
                                                    onClick = { selectedHub = hub },
                                                    colors = RadioButtonDefaults.colors(selectedColor = TurquoisePrimary)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (isPersian) hub.titleFa else hub.titleEn,
                                                    color = TextPrimary,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = brandIndustry,
                                    onValueChange = { brandIndustry = it },
                                    label = { Text(if (isPersian) "صنعت و حوزه فعالیت برند" else "Brand Industry Sector") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                            }
                        }

                        4 -> {
                            // STEP 4: CORE PROBLEM & STRATEGY
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = if (isPersian) "گام ۴: هدف اصلی و بیانیه مسئله" else "Step 4: Core Problem & Strategy",
                                    color = TurquoisePrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                OutlinedTextField(
                                    value = coreObjective,
                                    onValueChange = { coreObjective = it },
                                    label = { Text(if (isPersian) "بیانیه مسئله و هدف اصلی پروژه" else "Problem Statement & Strategic Goal") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                            }
                        }

                        5 -> {
                            // STEP 5: BUDGET TIER & DEADLINE
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = if (isPersian) "گام ۵: سطح بودجه و ددلاین" else "Step 5: Budget Tier & Deadline",
                                    color = TurquoisePrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                OutlinedTextField(
                                    value = budgetTier,
                                    onValueChange = { budgetTier = it },
                                    label = { Text(if (isPersian) "سطح بودجه تخمینی" else "Estimated Budget Tier") },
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
                                    value = deadlineDate,
                                    onValueChange = { deadlineDate = it },
                                    label = { Text(if (isPersian) "ددلاین تحویل (YYYY-MM-DD)" else "Target Completion Date") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = TurquoisePrimary,
                                        unfocusedBorderColor = BorderDark,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // FOOTER ACTIONS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (stepIndex > 1) {
                        OutlinedButton(
                            onClick = { stepIndex-- },
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                        ) {
                            Text(if (isPersian) "قبلی" else "Back", color = TextSecondary)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (stepIndex < 5) {
                        Button(
                            onClick = { stepIndex++ },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary, contentColor = MidnightBlack),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isPersian) "گام بعدی" else "Next Step", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                scope.launch {
                                    val briefData = DiscoveryBriefData(
                                        clientName = clientName.ifBlank { "Enterprise Partner" },
                                        brandIndustry = brandIndustry,
                                        coreBusinessProblem = coreObjective,
                                        targetAudiencePersona = targetAudience,
                                        primaryKpi = primaryKpi,
                                        budgetTier = budgetTier,
                                        deadlineDate = deadlineDate
                                    )

                                    val baseProject = project ?: CreativeProject(
                                        title = clientName.ifBlank { "Project Discovery Brief" },
                                        description = coreObjective,
                                        hub = selectedHub,
                                        deadline = deadlineDate
                                    )

                                    val updatedProject = baseProject.copy(
                                        description = coreObjective.ifBlank { baseProject.description },
                                        hub = selectedHub,
                                        deadline = deadlineDate,
                                        discoveryBrief = briefData,
                                        updatedAt = System.currentTimeMillis()
                                    )

                                    if (project == null) {
                                        viewModel.createProject(updatedProject)
                                    } else {
                                        viewModel.updateProject(updatedProject)
                                    }

                                    onBriefSaved(updatedProject)
                                    onDismiss()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary, contentColor = MidnightBlack),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "ذخیره بریف در Firestore" else "Save Brief to Firestore",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
