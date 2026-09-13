package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.window.Dialog
import com.example.remixstudio.ui.theme.*
import kotlinx.coroutines.delay

/**
 * X Studio Knowledge Base Item for Voice Recognition & Library Access.
 */
data class XStudioKnowledgeDoc(
    val titleFa: String,
    val titleEn: String,
    val category: String,
    val summaryFa: String,
    val summaryEn: String,
    val tags: List<String>
)

/**
 * Enhanced Voice Command Assistant & X Studio Knowledge Library Modal.
 * Listens for spoken queries, provides tactile haptic feedback across voice recognition states,
 * and gives direct access to X Studio Brand Rules, System Architecture, Playbooks, and AI Prompts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceCommandModalDialog(
    isPersian: Boolean = true,
    onDismiss: () -> Unit,
    onVoiceQueryRecognized: (String) -> Unit,
    onOpenScratchpad: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenExportPdf: (() -> Unit)? = null,
    onOpenInsights: (() -> Unit)? = null,
    onSetTaskReminder: ((taskTitle: String, delayMinutes: Int, note: String) -> Unit)? = null
) {
    val haptics = LocalHapticFeedback.current

    var isListening by remember { mutableStateOf(true) }
    var voiceInputText by remember { mutableStateOf("") }
    var selectedKnowledgeDoc by remember { mutableStateOf<XStudioKnowledgeDoc?>(null) }
    var activeTab by remember { mutableStateOf(0) } // 0: Voice Commands, 1: X Studio Knowledge Library

    // Tactile haptic feedback trigger when voice listening initializes
    LaunchedEffect(isListening) {
        if (isListening) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    // Pulsing audio wave infinite animation
    val infiniteTransition = rememberInfiniteTransition(label = "VoicePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScaleAnim"
    )

    // X Studio Knowledge Library Documents
    val knowledgeLibrary = listOf(
        XStudioKnowledgeDoc(
            titleFa = "دستورالعمل هویت و برند X Studio",
            titleEn = "X Studio Brand Identity & Palette System",
            category = "Brand Architecture",
            summaryFa = "رنگ‌های اصلی: مشکی نیمه‌شب (#0B0E14)، سرمه‌ای فضایی، فیروزه‌ای تابان (#00E5FF)، مس و خردلی (#C87D55). اصول: کمینه‌گرا، سینمایی، ادیتوریال و تاریک‌محور.",
            summaryEn = "Core Palette: Midnight Black (#0B0E14), Deep Space Navy, Turquoise (#00E5FF), Copper (#C87D55). Principles: Minimal, Cinematic, Dark Mode First.",
            tags = listOf("Brand", "Colors", "Design")
        ),
        XStudioKnowledgeDoc(
            titleFa = "سیستم سیستم حرکتی و Motion Hierarchy",
            titleEn = "Motion System & Scroll Storytelling",
            category = "Motion Design",
            summaryFa = "حرکت باید معنا‌دار باشد؛ هرگز از موشن به عنوان تزئین استفاده نمی‌شود. شامل: پارالاکس، افکت‌های هاور، انیمیشن‌های ورود کارت و افکت‌های ذرات ambient.",
            summaryEn = "Motion must support meaning. Never decorative. Features scroll storytelling, parallax, hover interactions, smooth card reveals, and ambient depth.",
            tags = listOf("Motion", "UX", "Animation")
        ),
        XStudioKnowledgeDoc(
            titleFa = "قوانین بومی‌سازی و فارسی‌سازی اختصاصی",
            titleEn = "Persian-First & RTL UX Standards",
            category = "Localization",
            summaryFa = "چیدمان راست‌به‌چپ (RTL)، تایپوگرافی معماری و پریمیوم فارسی، و ساختار دو زبانه هوشمند بدون قطعیت ساختاری.",
            summaryEn = "Persian UX first, complete RTL responsiveness, natural Persian copy, premium Persian typography, and seamless bilingual support.",
            tags = listOf("Persian", "RTL", "Typography")
        ),
        XStudioKnowledgeDoc(
            titleFa = "ساختار هاب‌های ۸ گانه X Studio",
            titleEn = "X Studio 8 Core Hubs Ecosystem",
            category = "Operating System",
            summaryFa = "شامل هاب‌های: X Architectury, X Creative, X Media, X Production, X Digital, X Experience, X Advertising, X AI Lab.",
            summaryEn = "Hubs: X Architectury, X Creative, X Media, X Production, X Digital, X Experience, X Advertising, X AI Lab.",
            tags = listOf("Hubs", "Ecosystem", "Architecture")
        ),
        XStudioKnowledgeDoc(
            titleFa = "راهنمای ساخت پرامپت تولید ویدیو Higgsfield",
            titleEn = "Higgsfield & Sora AI Video Prompting Playbook",
            category = "AI Production",
            summaryFa = "فرمول پرامپت سینمایی: لنز (35mm/Anamorphic) + زاویه دوربین (Drone/IMAX 60fps) + نورپردازی (Neon Turquoise/Golden Hour) + توصیف حرکت پارچه و افکت.",
            summaryEn = "Camera Lens + Angle + Lighting + Motion description. Standard: 4K 60fps, anamorphic lens, turquoise neon glow, fluid movement.",
            tags = listOf("Higgsfield", "Prompts", "Video AI")
        )
    )

    val sampleVoiceCommands = listOf(
        "تنظیم هشدار صوتی برای تاسک طراحی (۱۰ دقیقه دیگر)" to "Set voice alarm for Design Task (in 10 min)",
        "تنظیم یادآور صوتی برای تحویل پروژه (۱ ساعت دیگر)" to "Set voice reminder for Delivery Task (in 60 min)",
        "پروژه‌های ویدیو پروداکشن" to "Video Production Projects",
        "باز کردن اسکچ‌پد Gemini AI" to "Open Gemini Scratchpad",
        "تقویم مایلستون‌ها و موعدها" to "Open Milestone Calendar",
        "تحلیل هوشمند پروژه‌ها با Gemini" to "Analyze Projects with Gemini",
        "خروجی گرفتن گزارش PDF پروژه‌ها" to "Export PDF Report",
        "قوانین هویت و رنگ برند X Studio" to "Brand Identity Rules"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .border(1.dp, TurquoisePrimary, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(TurquoiseContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = TurquoisePrimary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isPersian) "دستیار صوتی و کتابخانه X Studio" else "X Studio AI Voice & Knowledge Library",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "پردازش صوتی و دسترسی به اسناد استراتژیک استودیو" else "Voice control & Knowledge Base Architecture",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Navigation Tabs (Voice vs Knowledge Base)
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = MidnightBlack,
                    contentColor = TurquoisePrimary,
                    divider = { HorizontalDivider(color = BorderDark) }
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isPersian) "فرمان صوتی" else "Voice Assistant", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isPersian) "اسناد کتابخانه‌ای" else "Knowledge Base", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (activeTab == 0) {
                    // TAB 0: VOICE COMMAND ASSISTANT
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Pulsing Wave Mic Visualizer with Tactile Haptic Test Trigger
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clickable {
                                    isListening = true
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size((75 * pulseScale).dp)
                                    .clip(CircleShape)
                                    .background(TurquoisePrimary.copy(alpha = 0.2f))
                            )
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(TurquoisePrimary, CopperSecondary))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Active Microphone",
                                    tint = MidnightBlack,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Vibration, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isListening) (if (isPersian) "در حال شنیدن... (بازخورد لمسی Haptic فعال است)" else "Listening... (Tactile Haptic Feedback Active)")
                                       else (if (isPersian) "فرمان صوتی دریافت و اعمال شد!" else "Voice command applied!"),
                                color = TurquoisePrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Text query simulation bar
                        OutlinedTextField(
                            value = voiceInputText,
                            onValueChange = { voiceInputText = it },
                            placeholder = { Text(if (isPersian) "یا فرمان صوتی را تایپ کنید..." else "Or type voice query...", color = TextMuted, fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TurquoisePrimary,
                                unfocusedBorderColor = BorderDark
                            ),
                            trailingIcon = {
                                if (voiceInputText.isNotBlank()) {
                                    IconButton(onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onVoiceQueryRecognized(voiceInputText)
                                        onDismiss()
                                    }) {
                                        Icon(Icons.Default.Send, contentDescription = "Submit Query", tint = TurquoisePrimary)
                                    }
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (isPersian) "فرمان‌های صوتی پرکاربرد استودیو (همراه با تایید لمسی):" else "Popular Voice Commands (with Haptic Feedback):",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Start)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        sampleVoiceCommands.forEach { (cmdFa, cmdEn) ->
                            val textToUse = if (isPersian) cmdFa else cmdEn
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        voiceInputText = textToUse
                                        isListening = false

                                        when {
                                            cmdEn.contains("Design Task") -> {
                                                onSetTaskReminder?.invoke("Visual System Design Task", 10, "Voice activated alarm for M3 UI Design sync")
                                            }
                                            cmdEn.contains("Delivery Task") -> {
                                                onSetTaskReminder?.invoke("Final Project Delivery Task", 60, "Voice activated reminder for project release build")
                                            }
                                            cmdEn.contains("Scratchpad") -> onOpenScratchpad()
                                            cmdEn.contains("Calendar") -> onOpenCalendar()
                                            cmdEn.contains("Analyze") -> onOpenInsights?.invoke()
                                            cmdEn.contains("PDF") -> onOpenExportPdf?.invoke()
                                            cmdEn.contains("Brand") -> {
                                                activeTab = 1
                                            }
                                            else -> onVoiceQueryRecognized(cmdEn)
                                        }
                                        if (!cmdEn.contains("Brand")) onDismiss()
                                    },
                                color = MidnightBlack,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderDark)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(textToUse, color = TextPrimary, fontSize = 12.sp)
                                    }
                                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                } else {
                    // TAB 1: X STUDIO KNOWLEDGE BASE ARCHITECTURE & SEARCH BROWSER
                    XStudioKnowledgeBaseBrowser(
                        isPersian = isPersian,
                        initialSearchQuery = voiceInputText,
                        onVoiceReferenceQuery = { refQuery ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            voiceInputText = refQuery
                            activeTab = 0
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
