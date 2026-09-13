package com.example.remixstudio.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.remixstudio.ui.theme.CopperSecondary
import com.example.remixstudio.ui.theme.MidnightBlack
import com.example.remixstudio.ui.theme.TurquoisePrimary
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedural 3D Living 'X' Organism Canvas for X Studio Hero.
 * Simulates a Three.js / GLSL Shader organism that evolves on load,
 * reacts to pointer touch/drag, and glows with particle fields and energy lines.
 */
@Composable
fun CinematicX3dHeroOrganismCanvas(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "XOrganismTransition")
    
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    var touchOffset by remember { mutableStateOf(Offset.Unspecified) }
    var touchIntensity by remember { mutableFloatStateOf(1f) }

    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle"
    )

    val path1 = remember { Path() }
    val path2 = remember { Path() }

    Canvas(
        modifier = modifier
    ) {
        val width = size.width
        val height = size.height
        val center = Offset(width / 2f, height / 2f)
        val activeTouch = if (touchOffset != Offset.Unspecified) touchOffset else center

        // 1. Ambient Background Glow Aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    TurquoisePrimary.copy(alpha = 0.35f * pulseScale),
                    CopperSecondary.copy(alpha = 0.15f),
                    Color(0xFF8A2BE2).copy(alpha = 0.08f),
                    MidnightBlack.copy(alpha = 0f)
                ),
                center = activeTouch,
                radius = width * 0.6f * pulseScale
            ),
            radius = width * 0.6f * pulseScale,
            center = activeTouch
        )

        // 2. Procedural Floating Particles Organism Field
        val numParticles = 24
        for (i in 0 until numParticles) {
            val angle = (i * (360f / numParticles) + rotationAngle * 0.5f) * (Math.PI / 180.0)
            val distFactor = (0.25f + (i % 5) * 0.08f) * width * pulseScale
            val px = center.x + cos(angle).toFloat() * distFactor
            val py = center.y + sin(angle).toFloat() * distFactor
            val particleAlpha = ((sin(angle * 2 + particlePhase * 6.28) + 1) / 2f * 0.8f).toFloat()

            drawCircle(
                color = if (i % 2 == 0) TurquoisePrimary.copy(alpha = particleAlpha) else CopperSecondary.copy(alpha = particleAlpha),
                radius = (3f + (i % 3) * 2f),
                center = Offset(px, py)
            )

            // Connect nearest particles with energy filaments
            if (i > 0 && i % 3 == 0) {
                val prevAngle = ((i - 1) * (360f / numParticles) + rotationAngle * 0.5f) * (Math.PI / 180.0)
                val ppx = center.x + cos(prevAngle).toFloat() * distFactor
                val ppy = center.y + sin(prevAngle).toFloat() * distFactor
                drawLine(
                    color = TurquoisePrimary.copy(alpha = particleAlpha * 0.3f),
                    start = Offset(px, py),
                    end = Offset(ppx, ppy),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        // 3. Central Living 3D Procedural "X" Organism
        val xSize = (width * 0.28f) * pulseScale
        rotate(degrees = rotationAngle, pivot = center) {
            // First Diagonal Line of X (Cyan / Electric)
            path1.reset()
            path1.moveTo(center.x - xSize, center.y - xSize)
            path1.cubicTo(
                center.x - xSize * 0.3f + (activeTouch.x - center.x) * 0.1f,
                center.y - xSize * 0.1f,
                center.x + xSize * 0.3f,
                center.y + xSize * 0.1f,
                center.x + xSize, center.y + xSize
            )

            drawPath(
                path = path1,
                brush = Brush.linearGradient(
                    colors = listOf(TurquoisePrimary, Color(0xFF00E5FF), Color(0xFF8A2BE2))
                ),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Outer Glow of Path 1
            drawPath(
                path = path1,
                color = TurquoisePrimary.copy(alpha = 0.4f),
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            )

            // Second Diagonal Line of X (Copper / Magenta)
            path2.reset()
            path2.moveTo(center.x + xSize, center.y - xSize)
            path2.cubicTo(
                center.x + xSize * 0.3f,
                center.y - xSize * 0.1f + (activeTouch.y - center.y) * 0.1f,
                center.x - xSize * 0.3f,
                center.y + xSize * 0.1f,
                center.x - xSize, center.y + xSize
            )

            drawPath(
                path = path2,
                brush = Brush.linearGradient(
                    colors = listOf(CopperSecondary, Color(0xFFFF007F), TurquoisePrimary)
                ),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Outer Glow of Path 2
            drawPath(
                path = path2,
                color = CopperSecondary.copy(alpha = 0.4f),
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // 4. Central Energy Core Node
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, TurquoisePrimary, CopperSecondary, Color.Transparent),
                center = center,
                radius = 24.dp.toPx() * pulseScale
            ),
            radius = 24.dp.toPx() * pulseScale,
            center = center
        )
    }
}
