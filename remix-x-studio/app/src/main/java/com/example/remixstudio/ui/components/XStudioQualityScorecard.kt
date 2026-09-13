package com.example.remixstudio.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Star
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
import com.example.remixstudio.ui.theme.*

data class QaDimension(
    val titlePersian: String,
    val titleEnglish: String,
    val score: Int,
    val descriptionPersian: String
)

@Composable
fun XStudioQualityScorecard(
    isPersian: Boolean = true,
    modifier: Modifier = Modifier
) {
    val dimensions = remember {
        listOf(
            QaDimension("معماری & استراتژی", "Strategy & Architecture", 98, "همسویی کامل با اهداف کسب‌وکار و پرسونای مخاطب"),
            QaDimension("تجربه کاربری RTL", "Persian UX & Typography", 96, "رعایت کامل جهت‌نمای RTL و فونت‌های استاندارد فارسی"),
            QaDimension("کیفیت بصری & نوری", "Visual Quality & Lighting", 95, "رنگ‌پردازی لوکس مشکی گرافیتی و نورپردازی نئون فیروزه‌ای"),
            QaDimension("ترنزیشن & موشن", "Motion & Parallax Flow", 94, "ترنزیشن‌های روان اسکرول و افکت‌های ذرات لایت‌فیلد"),
            QaDimension("تطابق با برند X", "Brand Alignment", 99, "رعایت کامل منشور حاکمیتی و لحن هوشمند استدیو ایکس"),
            QaDimension("آمادگی تولید & QA", "Production Readiness", 97, "پایبندی به چک‌لیست ۷ لایه‌ای و استانداردهای SOP"),
            QaDimension("مقیاس‌پذیری سیستم", "System Scalability", 95, "قابلیت ثبت دانش در X Intelligence و بازتولید خودکار")
        )
    }

    val overallScore = remember {
        dimensions.map { it.score }.average().toInt()
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderWidth = 1.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(TurquoiseContainer)
                            .border(1.dp, TurquoisePrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FactCheck,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "ماتریس ارزیابی کیفیت ۷ لایه‌ای (QA Scorecard)" else "7-Layer Quality Evaluation Scorecard",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "پایبندی به استانداردهای کتابچه تولید (Production Bible)" else "Adherence to Production Bible standards",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // Overall Score Badge
                Surface(
                    color = MidnightBlack,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CopperSecondary)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = CopperSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$overallScore/100",
                            color = CopperSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // SCORE CARD BADGE (X Platinum Certified)
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "گواهینامه X Platinum Certified" else "X Platinum Certified",
                            color = TurquoisePrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "تمام معیارهای ۷گانه بالاتر از آستانه استاندارد ۸۰/۱۰۰ ارزیابی شده‌اند." else "All 7 dimensions exceed the 80/100 quality threshold.",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // DIMENSIONS BARS
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                dimensions.forEach { dim ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPersian) dim.titlePersian else dim.titleEnglish,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${dim.score}%",
                                color = TurquoisePrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        // Progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MidnightBlack)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(dim.score / 100f)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(TurquoisePrimary, CopperSecondary)
                                        )
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dim.descriptionPersian,
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
