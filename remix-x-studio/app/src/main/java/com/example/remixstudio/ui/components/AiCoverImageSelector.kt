package com.example.remixstudio.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.R
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*

data class CoverPreset(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val prompt: String,
    val drawableRes: Int
)

@Composable
fun AiCoverImageSelector(
    isPersian: Boolean,
    projectTitle: String,
    projectDescription: String,
    hub: StudioHub,
    selectedPrompt: String,
    onPromptSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isGenerating by remember { mutableStateOf(false) }
    var generatedCustomPrompt by remember { mutableStateOf(selectedPrompt) }
    var showPresets by remember { mutableStateOf(false) }

    val defaultPresets = remember {
        listOf(
            CoverPreset(
                id = "obsidian",
                titleEn = "Midnight Obsidian Architecture",
                titleFa = "معماری دارک ابسیدین",
                prompt = "Futuristic dark obsidian X Studio structure, copper glowing contours, cinematic lighting, 8k render",
                drawableRes = R.drawable.img_project_cover_1785670334857
            ),
            CoverPreset(
                id = "turquoise",
                titleEn = "Cybernetic Turquoise Grid",
                titleFa = "شبکه سایبرنتیک فیروزه‌ای",
                prompt = "Deep space navy canvas with turquoise holographic grid lines, luxury minimal aesthetic, 3d render",
                drawableRes = R.drawable.img_xstudio_hero_banner_1785580554352
            ),
            CoverPreset(
                id = "abstract",
                titleEn = "X Studio Abstract Flow",
                titleFa = "جریان انتزاعی ایکس استودیو",
                prompt = "Abstract liquid copper and turquoise waves flowing over midnight black surface, high contrast, elegant",
                drawableRes = R.drawable.img_xstudio_abstract_overlay_1785580570721
            )
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Cover Image Preview Header Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                Image(
                    painter = painterResource(
                        id = when {
                            selectedPrompt.contains("turquoise", ignoreCase = true) -> R.drawable.img_xstudio_hero_banner_1785580554352
                            selectedPrompt.contains("liquid", ignoreCase = true) || selectedPrompt.contains("abstract", ignoreCase = true) -> R.drawable.img_xstudio_abstract_overlay_1785580570721
                            else -> R.drawable.img_project_cover_1785670334857
                        }
                    ),
                    contentDescription = "Project AI Cover Art",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Dark Gradient Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, MidnightBlack.copy(alpha = 0.85f))
                            )
                        )
                )

                // Hub Tag Badge
                Surface(
                    color = TurquoiseContainer,
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TurquoisePrimary),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "کاور AI هوشمند" else "AI Generated Cover",
                            color = TurquoisePrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Controls Section
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isPersian) "تصویر کاور پروژه هوش مصنوعی (AI Cover Art)" else "AI Project Cover Visuals",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (selectedPrompt.isNotBlank()) selectedPrompt else (if (isPersian) "پرامپت بر اساس موضوع پروژه و هاب تولید خواهد شد." else "Prompt generated based on project topic and hub."),
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Generate Custom AI Cover Prompt Button
                    Button(
                        onClick = {
                            isGenerating = true
                            val generated = "Cinematic AI Cover for ${projectTitle.ifBlank { "X Studio Project" }}: ${if (isPersian) hub.titleFa else hub.titleEn} style, luxury obsidian black background, glowing turquoise line architecture, hyper-detailed, 8k render"
                            generatedCustomPrompt = generated
                            onPromptSelected(generated)
                            isGenerating = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MidnightBlack, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "تولید کاور AI" else "Generate AI Cover",
                                color = MidnightBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Presets Drawer Button
                    OutlinedButton(
                        onClick = { showPresets = !showPresets },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "استایل‌ها" else "Styles",
                            fontSize = 12.sp
                        )
                    }
                }

                // Presets Selection Carousel
                AnimatedVisibility(visible = showPresets) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        Text(
                            text = if (isPersian) "انتخاب از پریست‌های آمادۀ X Studio:" else "Select from X Studio Presets:",
                            color = TextMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(defaultPresets) { preset ->
                                Surface(
                                    modifier = Modifier
                                        .width(140.dp)
                                        .clickable {
                                            onPromptSelected(preset.prompt)
                                        }
                                        .border(
                                            width = if (selectedPrompt == preset.prompt) 2.dp else 1.dp,
                                            color = if (selectedPrompt == preset.prompt) TurquoisePrimary else BorderDark,
                                            shape = RoundedCornerShape(10.dp)
                                        ),
                                    color = SurfaceVariantDark,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Column {
                                        Image(
                                            painter = painterResource(id = preset.drawableRes),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(70.dp)
                                                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Text(
                                            text = if (isPersian) preset.titleFa else preset.titleEn,
                                            color = TextPrimary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(8.dp),
                                            maxLines = 1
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
}
