package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.remixstudio.R
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.StudioViewModel
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

data class IconStylePreset(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val promptSuffix: String,
    val drawableRes: Int
)

/**
 * ProjectIconGeneratorModal
 *
 * Dedicated modal for generating and applying custom AI project icons directly from the dashboard.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectIconGeneratorModal(
    project: CreativeProject,
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean = true,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var customPrompt by remember {
        mutableStateOf(
            project.coverStylePrompt.ifBlank {
                "Futuristic luxury 3D icon for ${project.title}, ${if (isPersian) project.hub.titleFa else project.hub.titleEn} theme, obsidian black background with glowing turquoise contours, minimalist isometric render, 8k"
            }
        )
    }
    var selectedPresetId by remember { mutableStateOf("obsidian_cyber") }
    val isLoading by viewModel.isLoading.collectAsState()

    val presets = remember {
        listOf(
            IconStylePreset(
                id = "obsidian_cyber",
                titleEn = "Obsidian Cyber",
                titleFa = "سایبر ابسیدین",
                promptSuffix = "luxury obsidian dark metallic texture, turquoise neon rim lighting, minimal geometric 3d emblem",
                drawableRes = R.drawable.img_project_cover_1785670334857
            ),
            IconStylePreset(
                id = "turquoise_holo",
                titleEn = "Holo Turquoise",
                titleFa = "هولوگرام فیروزه‌ای",
                promptSuffix = "glowing holographic turquoise node icon, dark space navy backdrop, cybernetic architecture",
                drawableRes = R.drawable.img_xstudio_hero_banner_1785580554352
            ),
            IconStylePreset(
                id = "copper_minimal",
                titleEn = "Copper Minimal",
                titleFa = "مس مینیمال",
                promptSuffix = "warm brushed copper insignia, matte black canvas, cinematic studio soft lighting, luxury editorial",
                drawableRes = R.drawable.img_xstudio_abstract_overlay_1785580570721
            ),
            IconStylePreset(
                id = "quantum_cube",
                titleEn = "Quantum Node",
                titleFa = "نود کوانتومی",
                promptSuffix = "isometric floating quantum cube with glowing interconnected circuits, dark studio, high contrast",
                drawableRes = R.drawable.img_empty_projects_1786643698648
            )
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            shape = RoundedCornerShape(24.dp),
            color = MidnightBlack,
            border = BorderStroke(1.dp, BorderDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = TurquoiseContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "تولید آیکون سفارشی پروژه" else "Generate Custom Project Icon",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = project.title,
                                color = TurquoisePrimary,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                // Preset Style Carousel
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isPersian) "استایل بصری (Visual Preset):" else "Visual Preset Style:",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(presets) { preset ->
                            val isSelected = selectedPresetId == preset.id
                            Surface(
                                modifier = Modifier
                                    .width(120.dp)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedPresetId = preset.id
                                        customPrompt = "Futuristic luxury 3D icon for ${project.title}: ${preset.promptSuffix}"
                                    }
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) TurquoisePrimary else BorderDark,
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                color = if (isSelected) SurfaceVariantDark else SurfaceDark,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        painter = painterResource(id = preset.drawableRes),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(55.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (isPersian) preset.titleFa else preset.titleEn,
                                        color = if (isSelected) TurquoisePrimary else TextPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Custom Prompt Input
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPersian) "پرامپت هوش مصنوعی (AI Prompt):" else "AI Generation Prompt:",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        TextButton(
                            onClick = {
                                customPrompt = "Cinematic minimalist 3D icon for ${project.title}, ${project.hub.titleEn} theme, glowing turquoise and copper edges, midnight background, 8k"
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPersian) "پیش‌فرض" else "Reset", color = TurquoisePrimary, fontSize = 11.sp)
                        }
                    }

                    OutlinedTextField(
                        value = customPrompt,
                        onValueChange = { customPrompt = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TurquoisePrimary,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                    )
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderDark)
                    ) {
                        Text(if (isPersian) "انصراف" else "Cancel", color = TextMuted, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.generateProjectCustomIcon(
                                projectId = project.id,
                                prompt = customPrompt,
                                hub = project.hub,
                                snackbarState = snackbarState
                            )
                            onDismiss()
                        },
                        modifier = Modifier.weight(1.5f),
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading && customPrompt.isNotBlank()
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MidnightBlack,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "تولید و اعمال آیکون" else "Generate & Apply",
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
