package com.example.remixstudio.ui.components

import androidx.compose.animation.*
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
import com.example.remixstudio.data.model.*
import com.example.remixstudio.ui.theme.*

/**
 * Media OS Lifecycle & Workflow Engine Component.
 * Implements the end-to-end Media OS framework from Lead Intake & Discovery
 * through Brand Strategy, Creative Storyboard, Production, 4-Layer QA Scorecard,
 * SLA Commitments, Marketing Calendar Analytics, and Knowledge Capture / SOP generation.
 */
@Composable
fun MediaOsWorkflowEngine(
    project: CreativeProject,
    isPersian: Boolean,
    onUpdateProjectStage: (MediaOsStage) -> Unit,
    onSaveDiscoveryBrief: (DiscoveryBriefData) -> Unit,
    onSaveBrandStrategy: (BrandStrategyData) -> Unit,
    onToggleQaItem: (qaItemId: String) -> Unit,
    onToggleGateStatus: (gateNumber: Int) -> Unit,
    onSaveKnowledgeCapture: (KnowledgeCaptureData) -> Unit,
    onGenerateAiStrategy: (prompt: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeStage by remember(project.activeMediaOsStage) { mutableStateOf(project.activeMediaOsStage) }

    // Stage 1 Local State
    var clientName by remember(project.discoveryBrief) { mutableStateOf(project.discoveryBrief.clientName.ifBlank { "پرشیا خودرو (نمایندگی اصلی B.M.W)" }) }
    var brandIndustry by remember(project.discoveryBrief) { mutableStateOf(project.discoveryBrief.brandIndustry.ifBlank { "خودروهای لاکچری و خدمات پریمیوم" }) }
    var coreProblem by remember(project.discoveryBrief) { mutableStateOf(project.discoveryBrief.coreBusinessProblem.ifBlank { "مخاطبان تفاوت خدمات رسمی و غیررسمی را درک نکرده و حس تعلق به جامعه برند شکل نگرفته است." }) }
    var targetAudience by remember(project.discoveryBrief) { mutableStateOf(project.discoveryBrief.targetAudiencePersona.ifBlank { "مالکان خودروهای لوکس، معماران و مدیران ارشد نیازمند خدمات سریع و معتبر" }) }
    var primaryKpi by remember(project.discoveryBrief) { mutableStateOf(project.discoveryBrief.primaryKpi) }
    var budgetTier by remember(project.discoveryBrief) { mutableStateOf(project.discoveryBrief.budgetTier) }

    // Stage 2 Local State
    var positioning by remember(project.brandStrategy) { mutableStateOf(project.brandStrategy.brandPositioning.ifBlank { "مرجع رسمی تجربه مالکیت و سبک زندگی B.M.W در ایران" }) }
    var toneOfVoice by remember(project.brandStrategy) { mutableStateOf(project.brandStrategy.toneOfVoice) }
    var contentPillars by remember(project.brandStrategy) { mutableStateOf(project.brandStrategy.contentPillars) }

    // Stage 8 Knowledge Capture State
    var lessonsLearned by remember(project.knowledgeCapture) { mutableStateOf(project.knowledgeCapture.lessonsLearnedFa.ifBlank { "تحلیل رفتار مخاطب نشان داد تیزرهای ۳ ثانیه‌ای با صدای موتور لایو ۵ برابر تعامل بیشتری نسبت به ویدیوی آتلیه‌ای ثبت می‌کنند." }) }
    var sopTitle by remember(project.knowledgeCapture) { mutableStateOf(project.knowledgeCapture.generatedSopTitle.ifBlank { "SOP-042: رویه استاندارد تولید تیزرهای لایو استایل B.M.W" }) }
    var registeredPrompt by remember(project.knowledgeCapture) { mutableStateOf(project.knowledgeCapture.registeredPrompt.ifBlank { "Anamorphic 8K cinematic shot of BMW M4 CS in midnight asphalt, volumetric neon cyan reflections, photorealistic 35mm" }) }

    // Calculated QA Score
    val totalQaCount = project.qaCheckitems.size
    val passedQaCount = project.qaCheckitems.count { it.isPassed }
    val qaPercentage = if (totalQaCount > 0) ((passedQaCount.toFloat() / totalQaCount) * 100).toInt() else 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF111728),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SettingsSuggest,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "سیستم عامل رسانه ایکس (Studio X Media OS)" else "Studio X Media Operating System",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "مدیریت یکپارچه چرخه حیات پروژه از بریف تا ثبت دانش و SOP" else "End-to-End Enterprise Lifecycle Engine (Intake to SOP)",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Active Stage Badge
                    Surface(
                        color = TurquoiseContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary)
                    ) {
                        Text(
                            text = if (isPersian) "مرحله ${activeStage.stageNumber} از ۸" else "Stage ${activeStage.stageNumber} of 8",
                            color = TurquoisePrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Horizontal Interactive Stage Stepper
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(MediaOsStage.values()) { stage ->
                        val isSelected = activeStage == stage
                        val isPassed = stage.stageNumber < activeStage.stageNumber

                        Surface(
                            onClick = {
                                activeStage = stage
                                onUpdateProjectStage(stage)
                            },
                            color = when {
                                isSelected -> TurquoisePrimary
                                isPassed -> CopperSecondary.copy(alpha = 0.25f)
                                else -> SurfaceDark
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) TurquoisePrimary else BorderDark
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(
                                            color = if (isSelected) MidnightBlack else TurquoiseContainer,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isPassed) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = CopperSecondary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    } else {
                                        Text(
                                            text = stage.stageNumber.toString(),
                                            color = if (isSelected) TurquoisePrimary else TextPrimary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Text(
                                    text = if (isPersian) stage.titleFa else stage.titleEn,
                                    color = if (isSelected) MidnightBlack else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Stage Content Display
        AnimatedContent(
            targetState = activeStage,
            label = "MediaOsStageContent"
        ) { stage ->
            when (stage) {
                MediaOsStage.DISCOVERY -> Stage1DiscoveryView(
                    isPersian = isPersian,
                    clientName = clientName,
                    onClientNameChange = { clientName = it },
                    brandIndustry = brandIndustry,
                    onBrandIndustryChange = { brandIndustry = it },
                    coreProblem = coreProblem,
                    onCoreProblemChange = { coreProblem = it },
                    targetAudience = targetAudience,
                    onTargetAudienceChange = { targetAudience = it },
                    primaryKpi = primaryKpi,
                    onPrimaryKpiChange = { primaryKpi = it },
                    budgetTier = budgetTier,
                    onBudgetTierChange = { budgetTier = it },
                    onSaveBrief = {
                        onSaveDiscoveryBrief(
                            DiscoveryBriefData(
                                clientName = clientName,
                                brandIndustry = brandIndustry,
                                coreBusinessProblem = coreProblem,
                                targetAudiencePersona = targetAudience,
                                primaryKpi = primaryKpi,
                                budgetTier = budgetTier
                            )
                        )
                    },
                    onAiGenerateDiscovery = {
                        onGenerateAiStrategy("بر اساس بریف کشف $clientName در صنعت $brandIndustry، یک بریف استراتژیک دیسکاوری با تحلیل نقاط درد مشتری تولید کن.")
                    },
                    onNextStage = {
                        activeStage = MediaOsStage.BRAND_INTELLIGENCE
                        onUpdateProjectStage(MediaOsStage.BRAND_INTELLIGENCE)
                    }
                )

                MediaOsStage.BRAND_INTELLIGENCE -> Stage2BrandStrategyView(
                    isPersian = isPersian,
                    positioning = positioning,
                    onPositioningChange = { positioning = it },
                    toneOfVoice = toneOfVoice,
                    onToneChange = { toneOfVoice = it },
                    contentPillars = contentPillars,
                    onSaveStrategy = {
                        onSaveBrandStrategy(
                            BrandStrategyData(
                                brandPositioning = positioning,
                                toneOfVoice = toneOfVoice,
                                contentPillars = contentPillars
                            )
                        )
                    },
                    onAiGenerateBlueprint = {
                        onGenerateAiStrategy("برای برند $clientName با جایگاه $positioning، نقشه معماری رسانه‌ای ۵ لایه‌ای شامل Attention, Education, Trust, Conversion, Advocacy تولید کن.")
                    },
                    onNextStage = {
                        activeStage = MediaOsStage.CREATIVE_PREPROD
                        onUpdateProjectStage(MediaOsStage.CREATIVE_PREPROD)
                    }
                )

                MediaOsStage.CREATIVE_PREPROD -> Stage3CreativeStoryboardView(
                    isPersian = isPersian,
                    project = project,
                    onAiGenerateStoryboard = {
                        onGenerateAiStrategy("برای پروژه ${project.title} یک استوری‌بورد شش فریمی با جزییات نمای دوربین، نورپردازی و پرامپت‌های AI تولید کن.")
                    },
                    onNextStage = {
                        activeStage = MediaOsStage.PRODUCTION
                        onUpdateProjectStage(MediaOsStage.PRODUCTION)
                    }
                )

                MediaOsStage.PRODUCTION -> Stage4ProductionPipelineView(
                    isPersian = isPersian,
                    project = project,
                    onNextStage = {
                        activeStage = MediaOsStage.QA_STAGE_GATES
                        onUpdateProjectStage(MediaOsStage.QA_STAGE_GATES)
                    }
                )

                MediaOsStage.QA_STAGE_GATES -> Stage5QaAndStageGatesView(
                    isPersian = isPersian,
                    project = project,
                    qaPercentage = qaPercentage,
                    onToggleQaItem = onToggleQaItem,
                    onToggleGateStatus = onToggleGateStatus,
                    onNextStage = {
                        activeStage = MediaOsStage.SLA_DELIVERY
                        onUpdateProjectStage(MediaOsStage.SLA_DELIVERY)
                    }
                )

                MediaOsStage.SLA_DELIVERY -> Stage6SlaDeliveryView(
                    isPersian = isPersian,
                    slaData = project.slaCommitment,
                    onNextStage = {
                        activeStage = MediaOsStage.PUBLISHING_ANALYTICS
                        onUpdateProjectStage(MediaOsStage.PUBLISHING_ANALYTICS)
                    }
                )

                MediaOsStage.PUBLISHING_ANALYTICS -> Stage7PublishingAnalyticsView(
                    isPersian = isPersian,
                    project = project,
                    onNextStage = {
                        activeStage = MediaOsStage.KNOWLEDGE_CAPTURE
                        onUpdateProjectStage(MediaOsStage.KNOWLEDGE_CAPTURE)
                    }
                )

                MediaOsStage.KNOWLEDGE_CAPTURE -> Stage8KnowledgeIpView(
                    isPersian = isPersian,
                    lessonsLearned = lessonsLearned,
                    onLessonsChange = { lessonsLearned = it },
                    sopTitle = sopTitle,
                    onSopTitleChange = { sopTitle = it },
                    registeredPrompt = registeredPrompt,
                    onPromptChange = { registeredPrompt = it },
                    onSaveKnowledge = {
                        onSaveKnowledgeCapture(
                            KnowledgeCaptureData(
                                lessonsLearnedFa = lessonsLearned,
                                generatedSopTitle = sopTitle,
                                registeredPrompt = registeredPrompt
                            )
                        )
                    },
                    onExportCaseStudy = {
                        onGenerateAiStrategy("از پروژه ${project.title} یک کیس استدی (Case Study) رسمی در قالب مارک‌داون شامل چالش، راهکار، KPIها و درس‌آموخته‌ها استخراج کن.")
                    }
                )
            }
        }
    }
}

@Composable
private fun Stage1DiscoveryView(
    isPersian: Boolean,
    clientName: String,
    onClientNameChange: (String) -> Unit,
    brandIndustry: String,
    onBrandIndustryChange: (String) -> Unit,
    coreProblem: String,
    onCoreProblemChange: (String) -> Unit,
    targetAudience: String,
    onTargetAudienceChange: (String) -> Unit,
    primaryKpi: String,
    onPrimaryKpiChange: (String) -> Unit,
    budgetTier: String,
    onBudgetTierChange: (String) -> Unit,
    onSaveBrief: () -> Unit,
    onAiGenerateDiscovery: () -> Unit,
    onNextStage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TravelExplore, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "فاز ۱: بریف دیسکاوری و کالبدشکافی ورودی (Lead Intake & Discovery)" else "Stage 1: Lead Intake & Discovery Brief",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onAiGenerateDiscovery,
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoiseContainer),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isPersian) "تولید بریف هوشمند" else "AI Discovery Brief", color = TurquoisePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedTextField(
                value = clientName,
                onValueChange = onClientNameChange,
                label = { Text(if (isPersian) "نام مشتری / برند" else "Client / Brand Name", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = brandIndustry,
                onValueChange = onBrandIndustryChange,
                label = { Text(if (isPersian) "صنعت و حوزه فعالیت" else "Industry Sector", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = coreProblem,
                onValueChange = onCoreProblemChange,
                label = { Text(if (isPersian) "تعریف مسئله اصلی کسب‌وکار" else "Core Business Problem Statement", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = targetAudience,
                onValueChange = onTargetAudienceChange,
                label = { Text(if (isPersian) "پرسیونای مخاطب هدف" else "Target Audience Persona", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = primaryKpi,
                    onValueChange = onPrimaryKpiChange,
                    label = { Text(if (isPersian) "شاخص KPI کلیدی" else "Primary KPI Goal", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = budgetTier,
                    onValueChange = onBudgetTierChange,
                    label = { Text(if (isPersian) "سطح بودجه" else "Budget Tier", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSaveBrief,
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPersian) "ذخیره بریف دیسکاوری" else "Save Discovery Brief", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onNextStage,
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isPersian) "مرحله بعد: استراتژی برند ←" else "Next: Brand Strategy →", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Stage2BrandStrategyView(
    isPersian: Boolean,
    positioning: String,
    onPositioningChange: (String) -> Unit,
    toneOfVoice: String,
    onToneChange: (String) -> Unit,
    contentPillars: List<String>,
    onSaveStrategy: () -> Unit,
    onAiGenerateBlueprint: () -> Unit,
    onNextStage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "فاز ۲: هوش برند و معماری رسانه‌ای (Brand Strategy & Blueprint)" else "Stage 2: Brand Intelligence & Strategy",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onAiGenerateBlueprint,
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoiseContainer),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isPersian) "تولید نقشه معماری رسانه" else "AI Media Blueprint", color = TurquoisePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedTextField(
                value = positioning,
                onValueChange = onPositioningChange,
                label = { Text(if (isPersian) "جایگاه‌یابی استراتژیک برند (Brand Positioning)" else "Brand Strategic Positioning", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = toneOfVoice,
                onValueChange = onToneChange,
                label = { Text(if (isPersian) "لحن گفتار و شخصیت (Tone of Voice)" else "Tone of Voice & Archetype", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text(
                text = if (isPersian) "ستون‌های اصلی محتوایی (Content Pillars)" else "Content Pillars:",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(contentPillars) { pillar ->
                    AssistChip(
                        onClick = {},
                        label = { Text(pillar, fontSize = 11.sp, color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp)) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = SurfaceVariantDark)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSaveStrategy,
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPersian) "ذخیره استراتژی" else "Save Strategy", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onNextStage,
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isPersian) "مرحله بعد: سناریو و استوری‌بورد ←" else "Next: Storyboard & Script →", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Stage3CreativeStoryboardView(
    isPersian: Boolean,
    project: CreativeProject,
    onAiGenerateStoryboard: () -> Unit,
    onNextStage: () -> Unit
) {
    val storyboardFrames = remember {
        listOf(
            "فریم ۱ (Hook): نمای باز سینمایی از خودرو در اتوبان با صدای موتور لایو و زیرنویس پرسشی",
            "فریم ۲ (Problem): نمایش چالش سرویس‌های غیررسمی و ریسک قطعات تقلبی",
            "فریم ۳ (Value): ورود به محیط VIP نمایندگی پرشیا خودرو و استقبال تشریفاتی",
            "فریم ۴ (Proof): نمایش فرآیند عیب‌یابی کامپیوتری توسط مهندسین ارشد فنی",
            "فریم ۵ (Trust): رضایت مالک خودرو و تحویل خودروی شسته شده با ضمانت اصالت",
            "فریم ۶ (CTA): کلیک روی لینک بایو جهت رزرو نوبت تست درایو و سرویس اختصاصی"
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MovieFilter, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "فاز ۳: سناریونویسی و استوری‌بورد ۶ فریمی (Creative Storyboard)" else "Stage 3: Creative Brief & Storyboard",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onAiGenerateStoryboard,
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoiseContainer),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isPersian) "تولید استوری‌بورد AI" else "AI Storyboard", color = TurquoisePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            storyboardFrames.forEachIndexed { index, frameText ->
                Surface(
                    color = MidnightBlack,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(TurquoiseContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${index + 1}", color = TurquoisePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(frameText, color = TextPrimary, fontSize = 12.sp)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onNextStage,
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isPersian) "مرحله بعد: خط تولید AI ←" else "Next: AI Production →", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Stage4ProductionPipelineView(
    isPersian: Boolean,
    project: CreativeProject,
    onNextStage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TurquoisePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPersian) "فاز ۴: خط تولید AI و رندرینگ پس‌تولید (AI Production & Render)" else "Stage 4: AI Production Pipeline",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = if (isPersian) "وضعیت موتورهای مولد و آماده‌سازی فایل خروجی:" else "Generative Engines & Render Pipeline Status:",
                color = TextSecondary,
                fontSize = 12.sp
            )

            val pipelineSteps = listOf(
                "رندر تصاویر پایه Midjourney / Flux (8K Ultra HD)" to true,
                "انیمیشن حرکتی دوربین و سنتز ویدیو RunWay Gen-3" to true,
                "صداگذاری و سنتز صدای نریشن ElevanLabs (دوبله هوشمند)" to true,
                "افزودن زیرنویس متحرک، موشن گرافیک و برندینگ" to true
            )

            pipelineSteps.forEach { (stepName, isDone) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isDone) TurquoisePrimary else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stepName, color = TextPrimary, fontSize = 12.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onNextStage,
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isPersian) "مرحله بعد: ارزیابی ۴ لایه‌ای QA ←" else "Next: 4-Layer QA →", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Stage5QaAndStageGatesView(
    isPersian: Boolean,
    project: CreativeProject,
    qaPercentage: Int,
    onToggleQaItem: (String) -> Unit,
    onToggleGateStatus: (Int) -> Unit,
    onNextStage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "فاز ۵: کنترل کیفیت ۴ لایه‌ای و استیج گیت‌ها (4-Layer QA & Gates)" else "Stage 5: 4-Layer QA Scorecard & Stage Gates",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = if (qaPercentage >= 90) TurquoiseContainer else CopperSecondary.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (qaPercentage >= 90) TurquoisePrimary else CopperSecondary)
                ) {
                    Text(
                        text = "QA Score: $qaPercentage%",
                        color = if (qaPercentage >= 90) TurquoisePrimary else CopperSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = if (isPersian) "چک‌لیست کنترل کیفیت (Technical, Creative, Brand, Business):" else "4-Layer QA Scorecard:",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            project.qaCheckitems.forEach { qaItem ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleQaItem(qaItem.id) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = qaItem.isPassed,
                        onCheckedChange = { onToggleQaItem(qaItem.id) },
                        colors = CheckboxDefaults.colors(checkedColor = TurquoisePrimary, checkmarkColor = MidnightBlack)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPersian) qaItem.titleFa else qaItem.titleEn,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${qaItem.layer.titleFa} (${qaItem.layer.weightPercent}%)",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderDark)

            Text(
                text = if (isPersian) "دروازه‌های تایید ۱۰ گانه استیج گیت (Stage Gates 1-10):" else "Stage Gates 1 to 10 Approval System:",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            project.stageGates.take(5).forEach { gate ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${gate.gateNumber}.", color = TurquoisePrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPersian) gate.titleFa else gate.titleEn, color = TextPrimary, fontSize = 11.sp)
                    }

                    FilterChip(
                        selected = gate.status == StageGateStatus.APPROVED,
                        onClick = { onToggleGateStatus(gate.gateNumber) },
                        label = { Text(if (isPersian) gate.status.labelFa else gate.status.labelEn, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TurquoisePrimary,
                            selectedLabelColor = MidnightBlack,
                            containerColor = SurfaceVariantDark,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onNextStage,
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isPersian) "مرحله بعد: تعهدات SLA و تحویل ←" else "Next: SLA & Delivery →", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Stage6SlaDeliveryView(
    isPersian: Boolean,
    slaData: SlaCommitmentData,
    onNextStage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = TurquoisePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPersian) "فاز ۶: تعهدات سطح خدمات SLA و بسته تحویل (SLA & Delivery)" else "Stage 6: SLA Commitment & Delivery Package",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                color = MidnightBlack,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isPersian) "سطح خدمت قرارداد (SLA Tier):" else "Contract SLA Tier:", color = TextSecondary, fontSize = 12.sp)
                        Text(if (isPersian) slaData.tier.titleFa else slaData.tier.titleEn, color = TurquoisePrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isPersian) "تعهد زمان پاسخ‌گویی:" else "Response SLA Commitment:", color = TextSecondary, fontSize = 12.sp)
                        Text(if (isPersian) "${slaData.responseTimeHours} ساعت" else "${slaData.responseTimeHours} Hours", color = TextPrimary, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isPersian) "تعهد زمان رفع اشکال:" else "Resolution SLA Commitment:", color = TextSecondary, fontSize = 12.sp)
                        Text(if (isPersian) "${slaData.resolutionTimeDays} روز کاری" else "${slaData.resolutionTimeDays} Working Days", color = TextPrimary, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isPersian) "نرخ تحویل به‌موقع (On-Time Delivery):" else "On-time Delivery Rate:", color = TextSecondary, fontSize = 12.sp)
                        Text("${slaData.onTimeDeliveryRate}%", color = TurquoisePrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onNextStage,
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isPersian) "مرحله بعد: انتشار و آمار KPI ←" else "Next: Publishing & Analytics →", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Stage7PublishingAnalyticsView(
    isPersian: Boolean,
    project: CreativeProject,
    onNextStage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Analytics, contentDescription = null, tint = TurquoisePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPersian) "فاز ۷: انتشار، تقویم بازاریابی و پایش KPI (Publishing & Analytics)" else "Stage 7: Publishing & KPI Analytics",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricSmallCard(
                    title = if (isPersian) "بازدید (Reach)" else "Total Reach",
                    value = "142,800",
                    modifier = Modifier.weight(1f)
                )
                MetricSmallCard(
                    title = if (isPersian) "نرخ تعامل" else "Engagement",
                    value = "8.4%",
                    modifier = Modifier.weight(1f)
                )
                MetricSmallCard(
                    title = if (isPersian) "سرنخ لید" else "Leads Gen",
                    value = "324",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onNextStage,
                    colors = ButtonDefaults.buttonColors(containerColor = CopperSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isPersian) "مرحله بعد: ثبت دانش و خروجی SOP ←" else "Next: Knowledge & SOP →", color = MidnightBlack, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MetricSmallCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MidnightBlack,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = TurquoisePrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(title, color = TextSecondary, fontSize = 10.sp)
        }
    }
}

@Composable
private fun Stage8KnowledgeIpView(
    isPersian: Boolean,
    lessonsLearned: String,
    onLessonsChange: (String) -> Unit,
    sopTitle: String,
    onSopTitleChange: (String) -> Unit,
    registeredPrompt: String,
    onPromptChange: (String) -> Unit,
    onSaveKnowledge: () -> Unit,
    onExportCaseStudy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = TurquoisePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "فاز ۸: ثبت دانش سازمانی، ساخت SOP و ثبت در X IP" else "Stage 8: Knowledge Capture & IP Output",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onExportCaseStudy,
                    colors = ButtonDefaults.buttonColors(containerColor = TurquoiseContainer),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isPersian) "استخراج Case Study" else "Export Case Study", color = TurquoisePrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedTextField(
                value = lessonsLearned,
                onValueChange = onLessonsChange,
                label = { Text(if (isPersian) "درس‌آموخته‌های پروژه (Lessons Learned)" else "Project Lessons Learned", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = sopTitle,
                onValueChange = onSopTitleChange,
                label = { Text(if (isPersian) "عنوان دستورالعمل جدید SOP استخراج شده" else "Generated SOP Document Title", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = registeredPrompt,
                onValueChange = onPromptChange,
                label = { Text(if (isPersian) "پرامپت کلیدی ثبت‌شده در بانک دانش داخلی" else "Key Reusable Prompt Registered in X Library", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Button(
                onClick = onSaveKnowledge,
                colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isPersian) "ثبت نهایی دانش پروژه و تکمیل چرخه Media OS" else "Finalize Knowledge & Close Media OS Lifecycle", color = MidnightBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}
