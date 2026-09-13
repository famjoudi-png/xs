package com.example.remixstudio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.data.model.StudioHub
import com.example.remixstudio.ui.theme.*
import com.example.remixstudio.ui.viewmodel.StudioViewModel

data class PromptTemplate(
    val id: String,
    val platform: String,
    val titleEn: String,
    val titleFa: String,
    val promptEn: String,
    val promptFa: String,
    val tags: List<String>,
    val hub: StudioHub
)

/**
 * AI Prompt Library Modal.
 * Offers curated and searchable prompts for Higgsfield AI, Midjourney, Gemini, Sora,
 * Runway, and Persian Copywriting.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiPromptLibraryModal(
    viewModel: StudioViewModel,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean = true,
    onDismiss: () -> Unit,
    onSelectPromptForBrief: (PromptTemplate) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedPlatformFilter by remember { mutableStateOf("All Platforms") }
    val clipboardManager = LocalClipboardManager.current

    val platforms = listOf(
        "All Platforms",
        "Higgsfield Video",
        "Midjourney v6",
        "Gemini Strategy",
        "Sora Photorealism",
        "Persian Copywriting",
        "Runway Gen-3"
    )

    val promptLibrary = remember {
        listOf(
            PromptTemplate(
                id = "p1",
                platform = "Higgsfield Video",
                titleEn = "Persian Cyberpunk Heritage Drone Shot",
                titleFa = "شات پهپاد بافت معماری و نئون سایبرپانک",
                promptEn = "4K IMAX 60fps cinematic drone camera tracking over ancient Persepolis combined with turquoise glowing neon circuitry, silk banners in wind, volumetric fog, hyper-detailed lighting --ar 16:9",
                promptFa = "تصویربرداری ۴K با پهپاد از تخت جمشید تلفیق شده با مدارهای نئونی فیروزه‌ای، پرچم‌های ابریشمی در باد و نورپردازی حجمی حماسی.",
                tags = listOf("4K", "Drone", "Cyberpunk", "Persepolis"),
                hub = StudioHub.X_PRODUCTION
            ),
            PromptTemplate(
                id = "p2",
                platform = "Midjourney v6",
                titleEn = "Luxury Perfume Bottle with Gold & Liquid Silk",
                titleFa = "بطری عطر لوکس با ابریشم مایع و طلا",
                promptEn = "Editorial studio macro photograph of a crystal perfume bottle floating in dark navy liquid silk, fluid gold reflections, copper accents, octane render, photorealistic, 8k --v 6.0 --style raw",
                promptFa = "عکاسی استودیویی ماکرو از بطری عطر کریستالی معلق در ابریشم مایع سرمه‌ای، بازتاب‌های طلای روان و جزئیات مس.",
                tags = listOf("Luxury", "Perfume", "Macro", "Photorealistic"),
                hub = StudioHub.X_CREATIVE
            ),
            PromptTemplate(
                id = "p3",
                platform = "Gemini Strategy",
                titleEn = "Master Persian Luxury Rebranding Blueprint",
                titleFa = "استراتژی ریبرندینگ فاخر و برندسازی پریمیوم",
                promptEn = "Act as Chief Brand Strategist. Formulate a 5-pillar luxury positioning narrative for an Iranian premium heritage house entering global markets. Focus on craftsmanship, authenticity, and AI storyliving.",
                promptFa = "به عنوان مدیر ارشد استراتژی برند، یک برنامه ریبرندینگ ۵ ستونی برای معرفی برند پریمیوم ایرانی به بازارهای جهانی تدوین کن.",
                tags = listOf("Strategy", "Rebranding", "Luxury", "Persian"),
                hub = StudioHub.X_ARCHITECTURY
            ),
            PromptTemplate(
                id = "p4",
                platform = "Sora Photorealism",
                titleEn = "Cinematic Glass Skyscraper at Tehran Dusk",
                titleFa = "برج شیشه‌ای مدرن در غروب تهران با تکنولوژی آینده",
                promptEn = "Photorealistic camera push-in through misty glass reflections of a high-tech glass tower overlooking Mount Damavand at dusk, warm sunset tones blending into turquoise architectural LEDs, hyper-realistic motion physics",
                promptFa = "حرکت سینمایی دوربین به سمت برج شیشه‌ای آوانگارد با چشم‌انداز دماوند در غروب آفتاب و ال‌ای‌دی‌های معماری فیروزه‌ای.",
                tags = listOf("Sora", "Architectural", "Tehran", "Hyper-realism"),
                hub = StudioHub.X_DIGITAL
            ),
            PromptTemplate(
                id = "p5",
                platform = "Persian Copywriting",
                titleEn = "Epic Campaign Headline for AI Civilization OS",
                titleFa = "شعار و تیتر حماسی کمپین سیستم‌عامل خلاقیت",
                promptEn = "Craft 3 visionary Persian campaign slogans for X Studio: 'The Creative Civilization OS'. Words must sound architectural, dignified, and technological.",
                promptFa = "سه شعار حماسی و معمارانه برای ایکس استودیو «سیستم‌عامل تمدن خلاقیت» بنویس که لحن فاخر، استراتژیک و هوشمندانه داشته باشد.",
                tags = listOf("Copywriting", "Persian", "Slogan", "X Studio"),
                hub = StudioHub.X_ADVERTISING
            ),
            PromptTemplate(
                id = "p6",
                platform = "Runway Gen-3",
                titleEn = "Liquid Copper Fluid Dynamics Transition",
                titleFa = "ترانزیشن دینامیک مس و مایع طلا",
                promptEn = "Slow-motion fluid dynamics of glowing melted copper merging into a sleek digital dashboard UI, seamless transition, octane render depth of field 120fps",
                promptFa = "ترانزیشن اسلوموشن از حرکت مس مذاب درخشان و ترکیب آن با رابط کاربری داشبورد دیجیتال.",
                tags = listOf("Motion", "Runway", "Fluid", "UI"),
                hub = StudioHub.X_EXPERIENCE
            )
        )
    }

    val filteredPrompts = remember(searchQuery, selectedPlatformFilter, promptLibrary) {
        promptLibrary.filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                    item.titleEn.contains(searchQuery, ignoreCase = true) ||
                    item.titleFa.contains(searchQuery, ignoreCase = true) ||
                    item.promptEn.contains(searchQuery, ignoreCase = true) ||
                    item.tags.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesPlatform = selectedPlatformFilter == "All Platforms" || item.platform.equals(selectedPlatformFilter, ignoreCase = true)

            matchesSearch && matchesPlatform
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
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
                            Icon(Icons.Default.LibraryBooks, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "کتابخانه پرامپت‌های هوش مصنوعی X Studio" else "AI Prompt Library",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (isPersian) "پرامپت‌های تایید شده Higgsfield, Midjourney, Sora & Gemini" else "Curated prompts for Higgsfield, Midjourney, Sora & Gemini",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Library", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (isPersian) "جستجو در پرامپت‌ها، پلتفرم‌ها و برچسب‌ها..." else "Search prompts by keyword or tag...", color = TextMuted, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TurquoisePrimary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TurquoisePrimary,
                        unfocusedBorderColor = BorderDark
                    ),
                    textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Platform Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(platforms) { platform ->
                        val isSelected = selectedPlatformFilter == platform
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedPlatformFilter = platform },
                            label = { Text(platform, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TurquoisePrimary,
                                selectedLabelColor = MidnightBlack,
                                containerColor = MidnightBlack,
                                labelColor = TextPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Prompt Cards List
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredPrompts, key = { it.id }) { promptItem ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MidnightBlack,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = TurquoiseContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = promptItem.platform,
                                            color = TurquoisePrimary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Row {
                                        IconButton(
                                            onClick = {
                                                clipboardManager.setText(AnnotatedString(promptItem.promptEn))
                                                snackbarState.showSnackbar(
                                                    messageEn = "English prompt copied to clipboard!",
                                                    messageFa = "پرامپت انگلیسی با موفقیت کپی شد.",
                                                    isSuccess = true
                                                )
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Prompt", tint = TurquoisePrimary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = if (isPersian) promptItem.titleFa else promptItem.titleEn,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Surface(
                                    color = SurfaceDark,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.5.dp, BorderDark)
                                ) {
                                    Text(
                                        text = promptItem.promptEn,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(8.dp),
                                        lineHeight = 16.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        promptItem.tags.take(3).forEach { tag ->
                                            Text(
                                                text = "#$tag",
                                                color = CopperSecondary,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            onSelectPromptForBrief(promptItem)
                                            onDismiss()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isPersian) "استفاده در بریف" else "Use in Brief",
                                            color = MidnightBlack,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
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
