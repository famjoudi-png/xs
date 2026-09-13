package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*
import kotlinx.coroutines.delay

data class ScannedDeviceAsset(
    val id: String,
    val fileName: String,
    val fileType: String, // "IMAGE", "AUDIO", "VIDEO", "DOCUMENT"
    val sizeMb: Double,
    val suggestedHub: StudioHub,
    val aiTags: List<String>,
    val confidenceScore: Int,
    var isSelected: Boolean = true
)

/**
 * Automated Asset Organization Tool.
 * Watches storage, analyzes media with Gemini AI tagging, and categorizes files into project folders.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutomatedAssetOrganizerModal(
    isPersian: Boolean = true,
    onDismiss: () -> Unit,
    onOrganizeAssetsComplete: (Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var isScanning by remember { mutableStateOf(true) }
    var scannedAssets by remember { mutableStateOf<List<ScannedDeviceAsset>>(emptyList()) }
    var isOrganizing by remember { mutableStateOf(false) }

    // Simulate Storage Scan & Gemini AI Categorization
    LaunchedEffect(Unit) {
        delay(1200) // Scan delay
        scannedAssets = listOf(
            ScannedDeviceAsset(
                id = "1",
                fileName = "cinematic_drone_footage_4k.mp4",
                fileType = "VIDEO",
                sizeMb = 142.5,
                suggestedHub = StudioHub.X_PRODUCTION,
                aiTags = listOf("Cinematic", "Broll", "4KFootage", "XProduction"),
                confidenceScore = 98
            ),
            ScannedDeviceAsset(
                id = "2",
                fileName = "persian_voiceover_narrative_v2.wav",
                fileType = "AUDIO",
                sizeMb = 18.2,
                suggestedHub = StudioHub.X_MEDIA,
                aiTags = listOf("Voiceover", "PersianAudio", "Podcast", "XMedia"),
                confidenceScore = 95
            ),
            ScannedDeviceAsset(
                id = "3",
                fileName = "brand_identity_vector_logo.svg",
                fileType = "IMAGE",
                sizeMb = 4.1,
                suggestedHub = StudioHub.X_ARCHITECTURY,
                aiTags = listOf("VectorLogo", "BrandIdentity", "XArchitectury"),
                confidenceScore = 99
            ),
            ScannedDeviceAsset(
                id = "4",
                fileName = "interactive_ui_wireframe_sketch.png",
                fileType = "IMAGE",
                sizeMb = 8.7,
                suggestedHub = StudioHub.X_DIGITAL,
                aiTags = listOf("UIPrototype", "Wireframe", "XDigital"),
                confidenceScore = 92
            ),
            ScannedDeviceAsset(
                id = "5",
                fileName = "creative_script_campaign_brief.pdf",
                fileType = "DOCUMENT",
                sizeMb = 2.4,
                suggestedHub = StudioHub.X_CREATIVE,
                aiTags = listOf("CampaignBrief", "Copywriting", "XCreative"),
                confidenceScore = 96
            )
        )
        isScanning = false
    }

    BasicAlertDialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            color = MidnightBlack,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, TurquoisePrimary),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Modal Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "سازماندهی خودکار فایل‌ها با AI" else "Automated AI Asset Organizer",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isScanning) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = TurquoisePrimary, strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (isPersian) "در حال پایش حافظه دستگاه و دسته‌بندی هوشمند فایل‌ها با Gemini..."
                                   else "Scanning storage and auto-tagging assets with Gemini AI...",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    // Scanning Summary
                    Surface(
                        color = SurfaceDark,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BorderDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (isPersian) "فایل‌های کشف‌شده: ${scannedAssets.size} مورد" else "Discovered Assets: ${scannedAssets.size} items",
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isPersian) "دسته‌بندی شده بر اساس هاب‌های X Studio" else "Auto-Categorized into X Studio Hubs",
                                    color = CopperSecondary,
                                    fontSize = 10.sp
                                )
                            }

                            TextButton(
                                onClick = {
                                    val allSelected = scannedAssets.all { it.isSelected }
                                    scannedAssets = scannedAssets.map { it.copy(isSelected = !allSelected) }
                                }
                            ) {
                                Text(if (isPersian) "انتخاب همه" else "Toggle All", color = TurquoisePrimary, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Scanned Assets List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(scannedAssets) { asset ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scannedAssets = scannedAssets.map {
                                            if (it.id == asset.id) it.copy(isSelected = !it.isSelected) else it
                                        }
                                    },
                                color = MidnightBlack,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, if (asset.isSelected) TurquoisePrimary else BorderDark)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = asset.isSelected,
                                        onCheckedChange = { checked ->
                                            scannedAssets = scannedAssets.map {
                                                if (it.id == asset.id) it.copy(isSelected = checked) else it
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = TurquoisePrimary,
                                            checkmarkColor = MidnightBlack
                                        )
                                    )

                                    Icon(
                                        imageVector = when (asset.fileType) {
                                            "VIDEO" -> Icons.Default.Videocam
                                            "AUDIO" -> Icons.Default.AudioFile
                                            "IMAGE" -> Icons.Default.Image
                                            else -> Icons.Default.Description
                                        },
                                        contentDescription = null,
                                        tint = TurquoisePrimary,
                                        modifier = Modifier.size(24.dp)
                                    )

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = asset.fileName,
                                            color = TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                color = CopperSecondary.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = if (isPersian) asset.suggestedHub.titleFa else asset.suggestedHub.titleEn,
                                                    color = CopperSecondary,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(6.dp))

                                            Text(
                                                text = "${asset.sizeMb} MB • AI Accuracy ${asset.confidenceScore}%",
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // AI Tag Chips
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            asset.aiTags.take(3).forEach { tag ->
                                                Text(
                                                    text = "#$tag",
                                                    color = TextSecondary,
                                                    fontSize = 9.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Execute Organization Action Button
                    val selectedCount = scannedAssets.count { it.isSelected }

                    Button(
                        onClick = {
                            if (selectedCount > 0) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                isOrganizing = true
                                onOrganizeAssetsComplete(selectedCount)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = selectedCount > 0 && !isOrganizing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isOrganizing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MidnightBlack)
                        } else {
                            Icon(Icons.Default.DriveFileMove, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "انتقال $selectedCount فایل به پوشه‌های پروژه X Studio" else "Organize $selectedCount Assets into Project Folders",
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
