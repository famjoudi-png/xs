package com.example.remixstudio.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.ui.theme.*
import kotlin.math.sqrt

data class PipelineStageNode(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val descFa: String,
    val descEn: String,
    val aiEngine: String,
    val primaryColor: Color
)

val PipelineStageNodes = listOf(
    PipelineStageNode(
        id = "idea",
        titleFa = "۱. ایده اولیه",
        titleEn = "1. Idea & Concept",
        descFa = "پردازش ایده و بریف اولیه توسط الگوریتم هوشمند",
        descEn = "Initial concept processing and strategic briefing intake",
        aiEngine = "Gemini Pro / Flash",
        primaryColor = TurquoisePrimary
    ),
    PipelineStageNode(
        id = "research",
        titleFa = "۲. تحلیلات استراتژیک",
        titleEn = "2. AI Research",
        descFa = "بررسی ترند بازار و پرسونای مخاطب",
        descEn = "Market trend analysis and target demographic modeling",
        aiEngine = "X Knowledge Graph",
        primaryColor = Color(0xFF00E5FF)
    ),
    PipelineStageNode(
        id = "ai_intel",
        titleFa = "۳. پردازش هوش مصنوعی",
        titleEn = "3. AI Intelligence",
        descFa = "تولید سناریو، استوری‌بورد و دکمه پرامپت سینمایی",
        descEn = "Cinematic prompt synthesis, storyboarding and camera stack",
        aiEngine = "Midjourney v6 + Gemini",
        primaryColor = Color(0xFF8A2BE2)
    ),
    PipelineStageNode(
        id = "creative_dev",
        titleFa = "۴. توسعه مفهوم",
        titleEn = "4. Creative Dev",
        descFa = "طراحی آرت دیراکشن، پالت رنگی و استایل‌شیت",
        descEn = "Art direction framing, color palette, and mood design",
        aiEngine = "X Studio Design System",
        primaryColor = CopperSecondary
    ),
    PipelineStageNode(
        id = "production",
        titleFa = "۵. تولید سینمایی",
        titleEn = "5. Production",
        descFa = "رندر ویدیو و موشن توسط هوش مصنوعی Higgsfield",
        descEn = "Procedural AI video rendering via Higgsfield Motion Engine",
        aiEngine = "Higgsfield AI Engine",
        primaryColor = Color(0xFFFF007F)
    ),
    PipelineStageNode(
        id = "post_prod",
        titleFa = "۶. پسا-تولید",
        titleEn = "6. Post Production",
        descFa = "میکس و مسترینگ صدا، افکت صوتی و تدوین",
        descEn = "Spatial audio synthesis, color grading, and VFX edit",
        aiEngine = "Spatial Audio AI",
        primaryColor = Color(0xFFFFB703)
    ),
    PipelineStageNode(
        id = "distribution",
        titleFa = "۷. انتشار سراسری",
        titleEn = "7. Distribution",
        descFa = "توزیع در شبکه‌های اجتماعی، وب و پلتفرم‌های مدیا",
        descEn = "Multi-platform distribution across media networks",
        aiEngine = "X Nexus Media Network",
        primaryColor = Color(0xFF00F5D4)
    )
)

/**
 * Custom Canvas-based Interactive AI Production Pipeline Infographic.
 * Flow of energy nodes connecting through animated vector bezier lines that change color on user touch.
 */
@Composable
fun XStudioPipelineInfographicCanvas(
    isPersian: Boolean = true,
    modifier: Modifier = Modifier
) {
    var selectedNodeIndex by remember { mutableIntStateOf(2) } // Default to AI Intelligence
    val infiniteTransition = rememberInfiniteTransition(label = "PipelinePulse")

    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    val activeNode = PipelineStageNodes[selectedNodeIndex]

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceDark.copy(alpha = 0.90f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(TurquoisePrimary, CopperSecondary, Color(0xFF8A2BE2))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountTree,
                        contentDescription = null,
                        tint = TurquoisePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPersian) "خط تولید هوشمند (AI Pipeline)" else "Interactive AI Production Pipeline",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Surface(
                    color = activeNode.primaryColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, activeNode.primaryColor)
                ) {
                    Text(
                        text = activeNode.aiEngine,
                        color = activeNode.primaryColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Interactive Canvas Pipeline Flow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    val width = size.width
                    val height = size.height
                    val numNodes = PipelineStageNodes.size
                    val spacing = width / (numNodes + 1)
                    val centerY = height * 0.5f

                    // Calculate positions locally for drawing without state mutation
                    val nodePositions = ArrayList<Offset>(numNodes)
                    for (i in 0 until numNodes) {
                        val cx = spacing * (i + 1)
                        // Add slight wave curvature
                        val cy = centerY + (if (i % 2 == 0) -15.dp.toPx() else 15.dp.toPx())
                        nodePositions.add(Offset(cx, cy))
                    }

                    // 1. Draw Connecting Bezier Vector Energy Streams
                    for (i in 0 until numNodes - 1) {
                        val start = nodePositions[i]
                        val end = nodePositions[i + 1]
                        val midX = (start.x + end.x) / 2f
                        val path = Path().apply {
                            moveTo(start.x, start.y)
                            cubicTo(midX, start.y, midX, end.y, end.x, end.y)
                        }

                        val isConnectedToSelected = (i == selectedNodeIndex || i + 1 == selectedNodeIndex)
                        val lineColor = if (isConnectedToSelected) activeNode.primaryColor else BorderDark

                        // Background Glow Vector Line
                        drawPath(
                            path = path,
                            color = lineColor.copy(alpha = if (isConnectedToSelected) 0.6f else 0.3f),
                            style = Stroke(width = if (isConnectedToSelected) 4.dp.toPx() else 2.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Energy Particle Traveling along line
                        val energyT = (pulsePhase + i * 0.15f) % 1f
                        val eX = (1 - energyT) * (1 - energyT) * start.x + 2 * (1 - energyT) * energyT * midX + energyT * energyT * end.x
                        val eY = (1 - energyT) * (1 - energyT) * start.y + 2 * (1 - energyT) * energyT * ((start.y + end.y) / 2f) + energyT * energyT * end.y

                        drawCircle(
                            color = if (isConnectedToSelected) activeNode.primaryColor else TurquoisePrimary,
                            radius = 4.dp.toPx(),
                            center = Offset(eX, eY)
                        )
                    }

                    // 2. Draw Interactive Energy Nodes
                    nodePositions.forEachIndexed { idx, pos ->
                        val node = PipelineStageNodes[idx]
                        val isSelected = idx == selectedNodeIndex
                        val nodeRadius = if (isSelected) 14.dp.toPx() else 9.dp.toPx()

                        // Outer Glow Ring
                        if (isSelected) {
                            drawCircle(
                                color = node.primaryColor.copy(alpha = 0.35f),
                                radius = nodeRadius * 2f,
                                center = pos
                            )
                        }

                        // Core Node
                        drawCircle(
                            color = if (isSelected) node.primaryColor else MidnightBlack,
                            radius = nodeRadius,
                            center = pos
                        )
                        drawCircle(
                            color = if (isSelected) Color.White else node.primaryColor,
                            radius = nodeRadius * 0.45f,
                            center = pos
                        )
                    }
                }
            }

            // Selected Node Details Box
            Surface(
                color = MidnightBlack.copy(alpha = 0.8f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, activeNode.primaryColor.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPersian) activeNode.titleFa else activeNode.titleEn,
                            color = activeNode.primaryColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "STAGE ${selectedNodeIndex + 1} OF ${PipelineStageNodes.size}",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = if (isPersian) activeNode.descFa else activeNode.descEn,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
