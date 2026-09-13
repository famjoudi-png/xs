package com.example.remixstudio.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.TrendingUp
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
import com.example.remixstudio.ui.theme.*

data class CaseStudySlide(
    val id: String,
    val clientName: String,
    val industryPersian: String,
    val problemPersian: String,
    val strategyPersian: String,
    val executionPersian: String,
    val impactPersian: String,
    val imageResId: Int
)

@Composable
fun XStudioCaseStudySlider(
    isPersian: Boolean = true,
    modifier: Modifier = Modifier
) {
    var currentIndex by remember { mutableIntStateOf(0) }

    val caseStudies = remember {
        listOf(
            CaseStudySlide(
                id = "cs_1",
                clientName = "پرشیا خودرو (BMW & MINI)",
                industryPersian = "صنعت خودروهای پریمیوم",
                problemPersian = "مخاطب تفاوت نمایندگی رسمی را با واردکنندگان آزاد درک نکرده بود.",
                strategyPersian = "طراحی اکوسیستم رسانه‌ای «سفر ۳۶۰ درجه مالکیت خودروهای لوکس»",
                executionPersian = "تولید فیلم‌های مفهومی AI، مستند خدمات پس از فروش و ایونت تست درایو اختصاصی",
                impactPersian = "+۲۸۰٪ رشد درگیری مخاطب، +۴۵٪ رزرو سرویس و لید خرید آنلاین",
                imageResId = R.drawable.img_xstudio_hero_banner_1785580554352
            ),
            CaseStudySlide(
                id = "cs_2",
                clientName = "مجموعه گردشگری & تاریخی چابهار",
                industryPersian = "گردشگری & اکوتوریسم",
                problemPersian = "تصویر ذهنی نامناسب و کمبود محتوای ویدیویی مدرن و جذاب برای جذب توریست داخلی/خارجی",
                strategyPersian = "ساخت تیزرهای AI-Native لوکس با موزیک حماسی و نقشه هوشمند جذب",
                executionPersian = "تولید ۲۰ ریلز AI، ۵ موشن گرافیک ۳D و استوری‌بورد تجسمی سواحل مکران",
                impactPersian = "+۴۵۰۰۰۰ بازدید ارگانیک، پر شدن ۱۰۰٪ ظرفیت رزرو تورها در فصل اول",
                imageResId = R.drawable.img_xstudio_abstract_overlay_1785580570721
            ),
            CaseStudySlide(
                id = "cs_3",
                clientName = "کارخانه صنعتی کاشی & سرامیک",
                industryPersian = "صنعت و معماری ساختمانی",
                problemPersian = "برند در میان معماران و طراحان ارشد شناخته نشده بود و فقط محتوای سنتی تولید می‌کرد.",
                strategyPersian = "تبدیل برند به «مرجع دانش معماری و دکوراسیون داخلی» در پلتفرم X OS",
                executionPersian = "مصاحبه تخصصی با معماران، کاتالوگ ۳D CGI و وایت‌باکس محصول مبتنی بر AI",
                impactPersian = "+۶۰٪ کاهش زمان صدور پیش‌فاکتور، جذب ۳۵ نماینده جدید در سراسر کشور",
                imageResId = R.drawable.img_xstudio_hero_banner_1785580554352
            )
        )
    }

    val currentSlide = caseStudies[currentIndex]

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderWidth = 1.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // HEADER WITH SLIDER ARROWS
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
                            imageVector = Icons.Default.FolderSpecial,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isPersian) "اسلایدر مطالعات موردی (Case Studies)" else "Featured Case Study Carousel",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "کالبدشکافی واقعیت: مسئله → استراتژی → اجرا → اثر" else "Deconstructing Reality: Problem -> Strategy -> Impact",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            currentIndex = if (currentIndex > 0) currentIndex - 1 else caseStudies.size - 1
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SurfaceDark)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Previous Slide",
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            currentIndex = (currentIndex + 1) % caseStudies.size
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SurfaceDark)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Next Slide",
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // SLIDE CARD CONTENT
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GlassBorderBrush),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // IMAGE BANNER INSIDE CARD
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    ) {
                        Image(
                            painter = painterResource(id = currentSlide.imageResId),
                            contentDescription = currentSlide.clientName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            MidnightBlack.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Surface(
                                color = TurquoiseContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = currentSlide.industryPersian,
                                    color = TurquoisePrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentSlide.clientName,
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(14.dp)) {
                        // PROBLEM
                        Text(
                            text = if (isPersian) "۱. مسئله اصلی کارفرما:" else "1. The Challenge:",
                            color = CopperSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentSlide.problemPersian,
                            color = TextPrimary,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // STRATEGY
                        Text(
                            text = if (isPersian) "۲. استراتژی & معماری Studio X:" else "2. Strategy & Architecture:",
                            color = TurquoisePrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentSlide.strategyPersian,
                            color = TextPrimary,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // EXECUTION
                        Text(
                            text = if (isPersian) "۳. فرآیند اجرا & تولید AI:" else "3. Execution & AI Production:",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentSlide.executionPersian,
                            color = TextPrimary,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // IMPACT BADGE
                        Surface(
                            color = MidnightBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = TurquoisePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (isPersian) "نتایج & اثرگذاری (Business Impact):" else "Measurable Impact:",
                                        color = TurquoisePrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = currentSlide.impactPersian,
                                        color = TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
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
