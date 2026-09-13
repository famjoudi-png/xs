package com.example.remixstudio.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.remixstudio.ui.theme.CopperSecondary
import com.example.remixstudio.ui.theme.MidnightBlack
import com.example.remixstudio.ui.theme.TurquoisePrimary

/**
 * Global Post-Processing Shader Canvas.
 * Renders ambient glow, chromatic aberration edge highlights,
 * and cinematic light aurora sweeps across the screen backdrop.
 */
@Composable
fun GlobalCinematicShaderCanvas(
    scrollProgressProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "GlobalShaderTransition")

    val auroraSweep by infiniteTransition.animateFloat(
        initialValue = -0.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora"
    )

    val aberrationPulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aberration"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val currentScroll = scrollProgressProvider()

        // 1. Ambient Radial Glow Sweeping across scrolling space
        val glowY = height * (auroraSweep + currentScroll * 0.3f) % height
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    TurquoisePrimary.copy(alpha = 0.12f),
                    CopperSecondary.copy(alpha = 0.08f),
                    Color(0xFF8A2BE2).copy(alpha = 0.05f),
                    Color.Transparent
                ),
                center = Offset(width * 0.8f, glowY),
                radius = width * 0.8f
            ),
            radius = width * 0.8f,
            center = Offset(width * 0.8f, glowY)
        )

        // 2. Chromatic Aberration Vector Edge Lines (Cyan / Magenta offset framing)
        val offsetPx = aberrationPulse.dp.toPx()
        
        // Cyan Shift Border (Top-Left Edge)
        drawLine(
            color = Color(0xFF00E5FF).copy(alpha = 0.25f),
            start = Offset(-offsetPx, 0f),
            end = Offset(-offsetPx, height),
            strokeWidth = 2.dp.toPx()
        )

        // Magenta Shift Border (Bottom-Right Edge)
        drawLine(
            color = Color(0xFFFF007F).copy(alpha = 0.25f),
            start = Offset(width + offsetPx, 0f),
            end = Offset(width + offsetPx, height),
            strokeWidth = 2.dp.toPx()
        )

        // 3. Subtle Vignette Edge Shading
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.Transparent,
                    MidnightBlack.copy(alpha = 0.25f)
                ),
                center = Offset(width / 2f, height / 2f),
                radius = maxOf(width, height) * 0.7f
            )
        )
    }
}

@Composable
fun GlobalCinematicShaderCanvas(
    scrollProgress: Float,
    modifier: Modifier = Modifier
) {
    GlobalCinematicShaderCanvas(
        scrollProgressProvider = { scrollProgress },
        modifier = modifier
    )
}

