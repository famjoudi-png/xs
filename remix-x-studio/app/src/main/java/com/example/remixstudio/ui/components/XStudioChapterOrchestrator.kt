package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*

data class XStudioChapter(
    val id: String,
    val chapterNumber: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val themeColor: Color
)

val XStudioChapters = listOf(
    XStudioChapter(
        id = "ch1",
        chapterNumber = "01",
        titleFa = "چشم‌انداز خلاق",
        titleEn = "Vision & Civilization",
        subtitleFa = "آینده تولید محتوا در تلاقی هوش و تخیل",
        subtitleEn = "Where Intelligence Meets Imagination",
        icon = Icons.Default.Visibility,
        themeColor = TurquoisePrimary
    ),
    XStudioChapter(
        id = "ch2",
        chapterNumber = "02",
        titleFa = "هوش مصنوعی خلاق",
        titleEn = "AI Creative Intelligence",
        subtitleFa = "موتور تولید سینمایی، ویدیو و پرامپت Higgsfield",
        subtitleEn = "Higgsfield & Gemini Cinematic Pipeline",
        icon = Icons.Default.AutoAwesome,
        themeColor = Color(0xFF00E5FF)
    ),
    XStudioChapter(
        id = "ch3",
        chapterNumber = "03",
        titleFa = "سیستم عامل X OS",
        titleEn = "X OS Architecture",
        subtitleFa = "اکوسیستم آنلاین، تخمین هوشمند و گردش کار",
        subtitleEn = "Interactive Operating System & Workflows",
        icon = Icons.Default.SettingsSystemDaydream,
        themeColor = CopperSecondary
    ),
    XStudioChapter(
        id = "ch4",
        chapterNumber = "04",
        titleFa = "اکوسیستم خدمات",
        titleEn = "Services Ecosystem",
        subtitleFa = "مدیا، طراحی، وب‌اپlikیشن، صوت و ایونت",
        subtitleEn = "Media, Web/App, Design, Sound, Events",
        icon = Icons.Default.Hub,
        themeColor = Color(0xFF8A2BE2)
    ),
    XStudioChapter(
        id = "ch5",
        chapterNumber = "05",
        titleFa = "توسعه آینده & آکادمی",
        titleEn = "Future Expansion & Academy",
        subtitleFa = "شبکه متخصصین، آکادمی، سرمایه‌گذاری و استور",
        subtitleEn = "X Network, Academy, Venture & Store",
        icon = Icons.Default.RocketLaunch,
        themeColor = Color(0xFFFF007F)
    )
)

/**
 * GSAP-Style ScrollTrigger Chapter Orchestrator Bar.
 * Provides continuous camera pan transition feedback, chapter jumps,
 * and spatial chapter indicator visual system.
 */
@Composable
fun XStudioChapterOrchestrator(
    currentScrollProgress: Float,
    isPersian: Boolean = true,
    onSelectChapter: (XStudioChapter) -> Unit,
    modifier: Modifier = Modifier
) {
    // Map current scroll progress (0f..1f) to active chapter index (0..4)
    val activeChapterIndex = (currentScrollProgress * (XStudioChapters.size - 0.1f))
        .toInt()
        .coerceIn(0, XStudioChapters.size - 1)

    val activeChapter = XStudioChapters[activeChapterIndex]

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceDark.copy(alpha = 0.92f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(TurquoisePrimary, CopperSecondary))),
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Active Chapter Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = activeChapter.themeColor.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, activeChapter.themeColor)
                    ) {
                        Text(
                            text = "CHAPTER ${activeChapter.chapterNumber}",
                            color = activeChapter.themeColor,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) activeChapter.titleFa else activeChapter.titleEn,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isPersian) activeChapter.subtitleFa else activeChapter.subtitleEn,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Icon(
                    imageVector = activeChapter.icon,
                    contentDescription = null,
                    tint = activeChapter.themeColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Continuous Camera Pan Linear Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(BorderDark)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(currentScrollProgress.coerceIn(0.05f, 1f))
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(TurquoisePrimary, Color(0xFF00E5FF), CopperSecondary)
                            )
                        )
                )
            }

            // Chapter Navigation Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(XStudioChapters) { idx, ch ->
                    val isSelected = idx == activeChapterIndex
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectChapter(ch) },
                        leadingIcon = {
                            Icon(
                                imageVector = ch.icon,
                                contentDescription = null,
                                tint = if (isSelected) MidnightBlack else ch.themeColor,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        label = {
                            Text(
                                text = "CH ${ch.chapterNumber}: ${if (isPersian) ch.titleFa else ch.titleEn}",
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ch.themeColor,
                            selectedLabelColor = MidnightBlack,
                            containerColor = MidnightBlack.copy(alpha = 0.6f),
                            labelColor = TextPrimary
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) ch.themeColor else BorderDark
                        )
                    )
                }
            }
        }
    }
}
