package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*

data class FuturisticServiceDepartment(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val taglineFa: String,
    val taglineEn: String,
    val icon: ImageVector,
    val primaryColor: Color,
    val secondaryColor: Color,
    val capabilitiesFa: List<String>,
    val capabilitiesEn: List<String>
)

val FuturisticServicesList = listOf(
    FuturisticServiceDepartment(
        id = "media",
        titleFa = "X MEDIA • رسانه و سینما",
        titleEn = "X MEDIA • Cinematic Intelligence",
        taglineFa = "تولید تیزرهای سینمایی، مسترکلاس ویدیو و آرت تبلیغاتی",
        taglineEn = "Cinematic trailers, AI screenwriting & commercial production",
        icon = Icons.Default.MovieFilter,
        primaryColor = TurquoisePrimary,
        secondaryColor = Color(0xFF00E5FF),
        capabilitiesFa = listOf("تیزرهای سینمایی AI", "پرامپت‌نویسی دوربین Higgsfield", "موزیک ویدیو و آرت شبکه"),
        capabilitiesEn = listOf("AI Cinematic Trailers", "Higgsfield Camera Prompts", "Commercial Music Videos")
    ),
    FuturisticServiceDepartment(
        id = "web_app",
        titleFa = "X DIGITAL • وب و نرم‌افزار",
        titleEn = "X DIGITAL • Web & Applications",
        taglineFa = "طراحی وب‌اپلیکیشن‌های آینده‌نگرانه و پلتفرم‌های دیجیتال",
        taglineEn = "Futuristic web apps, dynamic dashboards & mobile OS",
        icon = Icons.Default.Code,
        primaryColor = Color(0xFF00E5FF),
        secondaryColor = Color(0xFF8A2BE2),
        capabilitiesFa = listOf("وب‌اپلیکیشن تعاملی", "داشبورد مدیریت داده", "سیستم‌های PWA & Native"),
        capabilitiesEn = listOf("Interactive Web Apps", "Data Visualization Dashboards", "PWA & Native Mobile Apps")
    ),
    FuturisticServiceDepartment(
        id = "design",
        titleFa = "X DESIGN • دیزاین و برندینگ",
        titleEn = "X DESIGN • Brand & System",
        taglineFa = "سیستم‌های هویت بصری، Brand Book و متریال‌های آینده",
        taglineEn = "Brand identity systems, Dark Mode UI & Design Systems",
        icon = Icons.Default.Palette,
        primaryColor = CopperSecondary,
        secondaryColor = Color(0xFFFF007F),
        capabilitiesFa = listOf("کتابچه هویت برند (Brand Book)", "سیستم دیزاین تاریک (Dark First)", "تایپوگرافی اختصاصی"),
        capabilitiesEn = listOf("Brand Book Architecture", "Dark Mode Design System", "Custom Typography & UI")
    ),
    FuturisticServiceDepartment(
        id = "sound",
        titleFa = "X SOUND • صوت و موسیقی",
        titleEn = "X SOUND • Spatial Audio Engine",
        taglineFa = "صداگذاری فضایی، سنتز محیطی و هوش مصنوعی موسیقی",
        taglineEn = "Spatial audio synthesis, ambient soundscapes & voice AI",
        icon = Icons.Default.GraphicEq,
        primaryColor = Color(0xFF8A2BE2),
        secondaryColor = TurquoisePrimary,
        capabilitiesFa = listOf("صداگذاری ۳D و فضایی", "سنتز موسیقی محیطی", "صداپیشگی هوش مصنوعی"),
        capabilitiesEn = listOf("3D Spatial Audio FX", "Ambient Music Synthesis", "AI Neural Voice Generation")
    ),
    FuturisticServiceDepartment(
        id = "event",
        titleFa = "X EXPERIENCE • ایونت و هولوگرام",
        titleEn = "X EXPERIENCE • Events & Holograms",
        taglineFa = "اجراهای تعاملی، استیج‌های هولوگرافیک و هاب‌های تجربی",
        taglineEn = "Immersive keynotes, holographic stages & experience hubs",
        icon = Icons.Default.TheaterComedy,
        primaryColor = Color(0xFFFF007F),
        secondaryColor = CopperSecondary,
        capabilitiesFa = listOf("استیج هولوگرافیک", "ارائه‌های اینتراکتیو ۳D", "تجربه واقعیت افزوده"),
        capabilitiesEn = listOf("Holographic Stages", "Interactive 3D Keynotes", "Augmented Experience Hubs")
    )
)

/**
 * Futuristic CSS/UI Glassmorphism Floating Interactive Panels for Services Section.
 * Implements backdrop-filter simulation, gradient border brushes, and hover/tap glow interactions.
 */
@Composable
fun XStudioServicesFuturisticPanels(
    isPersian: Boolean = true,
    onSelectService: (FuturisticServiceDepartment) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeDeptId by remember { mutableStateOf("media") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isPersian) "اکوسیستم خدمات ایکس استودیو" else "X Studio Services Ecosystem",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = if (isPersian) "پنل‌های شناور و تعاملی خدمات تخصصی ۵‌گانه" else "Floating interactive glass panels for 5 specialized hubs",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // Horizontal Selector Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(FuturisticServicesList) { dept ->
                val isSelected = dept.id == activeDeptId
                Surface(
                    onClick = { activeDeptId = dept.id },
                    color = if (isSelected) dept.primaryColor else SurfaceDark.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isSelected) dept.primaryColor else BorderDark)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = dept.icon,
                            contentDescription = null,
                            tint = if (isSelected) MidnightBlack else dept.primaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) dept.titleFa.substringBefore("•").trim() else dept.titleEn.substringBefore("•").trim(),
                            color = if (isSelected) MidnightBlack else TextPrimary,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Active Service Floating Glass Panel
        val activeDept = FuturisticServicesList.find { it.id == activeDeptId } ?: FuturisticServicesList.first()

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MidnightBlack.copy(alpha = 0.85f),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(activeDept.primaryColor, activeDept.secondaryColor, TurquoisePrimary)
                )
            )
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
                        Surface(
                            color = activeDept.primaryColor.copy(alpha = 0.2f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, activeDept.primaryColor)
                        ) {
                            Icon(
                                imageVector = activeDept.icon,
                                contentDescription = null,
                                tint = activeDept.primaryColor,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isPersian) activeDept.titleFa else activeDept.titleEn,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (isPersian) activeDept.taglineFa else activeDept.taglineEn,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                HorizontalDivider(color = BorderDark.copy(alpha = 0.6f))

                // Capabilities Grid / Bullets
                Text(
                    text = if (isPersian) "قابلیت‌ها و خروجی‌های تخصصی:" else "Core Capabilities & Deliverables:",
                    color = activeDept.primaryColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                val caps = if (isPersian) activeDept.capabilitiesFa else activeDept.capabilitiesEn
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    caps.forEach { cap ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = activeDept.primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = cap,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { onSelectService(activeDept) },
                    colors = ButtonDefaults.buttonColors(containerColor = activeDept.primaryColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "محاسبه آنلاین هزینه و ثبت درخواست دپارتمان ➔" else "Calculate Cost & Submit Brief ➔",
                        color = MidnightBlack,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
