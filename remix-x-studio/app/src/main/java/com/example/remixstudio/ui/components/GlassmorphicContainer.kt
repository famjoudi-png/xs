package com.example.remixstudio.ui.components

import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.remixstudio.ui.theme.*

/**
 * Custom Modifier extension that applies hardware-accelerated backdrop blur on API 31+ (Android 12+)
 * while safely falling back to translucent frosted glass rendering on earlier API versions.
 */
fun Modifier.glassmorphicBlur(
    blurRadiusPx: Float = 30f,
    alpha: Float = 0.95f
): Modifier = this.graphicsLayer {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        renderEffect = BlurEffect(blurRadiusPx, blurRadiusPx, TileMode.Clamp)
    }
    this.alpha = alpha
}

/**
 * Specular refraction border brush for Glassmorphic components in X-Studio.
 */
val GlassBorderBrush: Brush
    get() = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.35f),
            TurquoisePrimary.copy(alpha = 0.50f),
            BorderDark.copy(alpha = 0.30f),
            CopperSecondary.copy(alpha = 0.40f)
        ),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

/**
 * Secondary subtle glass border brush for inner elements.
 */
val SubtleGlassBorderBrush: Brush
    get() = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.20f),
            TurquoisePrimary.copy(alpha = 0.25f),
            Color.Transparent
        ),
        start = Offset(0f, 0f),
        end = Offset(400f, 400f)
    )

/**
 * A premier Glassmorphism Card for X-Studio.
 * Combines frosted translucent background, multi-stop light refraction border,
 * optional subtle topSpecular highlight, and hardware blur capabilities.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    backgroundColor: Color = Color(0xCC111728), // Frosted dark glass
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    borderBrush: Brush = GlassBorderBrush,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor, shape)
            .border(
                width = borderWidth,
                brush = if (borderColor != null) SolidColor(borderColor) else borderBrush,
                shape = shape
            )
            .then(clickableModifier)
    ) {
        // Specular Top Refractive Highlight Line
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
        ) {
            drawGlassSpecularHighlight(this, borderWidth.toPx())
        }

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            content()
        }
    }
}

/**
 * Glass Container with customizable internal padding.
 */
@Composable
fun GlassContainer(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    backgroundColor: Color = Color(0xBF0E1322),
    borderBrush: Brush = GlassBorderBrush,
    borderWidth: Dp = 1.dp,
    padding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor, shape)
            .border(
                width = borderWidth,
                brush = borderBrush,
                shape = shape
            )
            .then(clickableModifier)
            .padding(padding),
        content = content
    )
}

/**
 * Draws a subtle specular highlight across top-left edge of the glass container.
 */
private fun drawGlassSpecularHighlight(scope: DrawScope, strokeWidthPx: Float) {
    val width = scope.size.width
    val height = scope.size.height
    if (width <= 0 || height <= 0) return

    // Top subtle white glow line
    scope.drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.45f),
                TurquoisePrimary.copy(alpha = 0.30f),
                Color.Transparent
            ),
            startX = 0f,
            endX = width * 0.65f
        ),
        start = Offset(20f, strokeWidthPx / 2f),
        end = Offset(width * 0.65f, strokeWidthPx / 2f),
        strokeWidth = strokeWidthPx * 1.5f
    )
}

/**
 * Dynamic background canvas that dynamically shifts gradient spectrums, orb positions,
 * and glowing ambiance based on the user's scroll progress (0.0f to 1.0f).
 * Also incorporates subtle breathing infinite transitions for an immersive visual environment.
 */
@Composable
fun DynamicScrollGradientCanvas(
    scrollProgressProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    // Constellation Light-Field Particle positions generated once
    val particlesCount = 16
    val particleRawOffsets = remember {
        val list = mutableListOf<Offset>()
        val random = java.util.Random(12345L)
        for (i in 0 until particlesCount) {
            list.add(Offset(random.nextFloat(), random.nextFloat()))
        }
        list
    }

    // Performant ambient floating light parameters based on scroll progress
    val breathOffset = 0f
    val pulseScale = 1f

    // Time of day dynamic gradient lighting adaptation
    val currentHour = remember {
        java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    }

    val (timeOfDayIntensity, timeTint) = remember(currentHour) {
        when (currentHour) {
            in 5..11 -> Pair(1.05f, Color(0xFFFFD700)) // Dawn/Morning Golden Warmth
            in 12..17 -> Pair(1.25f, TurquoisePrimary) // Peak Afternoon Studio Daylight
            in 18..21 -> Pair(0.95f, CopperSecondary) // Twilight Metallic Copper
            else -> Pair(0.70f, Color(0xFF6C5CE7)) // Night Deep Space Midnight
        }
    }

    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        val width = size.width
        val height = size.height
        if (width <= 0 || height <= 0) return@Canvas

        val progress = scrollProgressProvider().coerceIn(0f, 1f)

        val rawTopOrbColor = lerp(
            TurquoisePrimary.copy(alpha = 0.22f),
            Color(0xFF6C5CE7).copy(alpha = 0.18f),
            progress
        )

        val rawMidOrbColor = lerp(
            Color(0xFF0F172A).copy(alpha = 0.4f),
            CopperSecondary.copy(alpha = 0.20f),
            progress
        )

        val rawBottomOrbColor = lerp(
            TurquoiseContainer.copy(alpha = 0.25f),
            TurquoisePrimary.copy(alpha = 0.28f),
            progress
        )

        val topOrbColor = lerp(rawTopOrbColor, timeTint.copy(alpha = rawTopOrbColor.alpha), 0.25f)
            .copy(alpha = (rawTopOrbColor.alpha * timeOfDayIntensity).coerceIn(0.05f, 0.6f))
        val midOrbColor = lerp(rawMidOrbColor, timeTint.copy(alpha = rawMidOrbColor.alpha), 0.25f)
            .copy(alpha = (rawMidOrbColor.alpha * timeOfDayIntensity).coerceIn(0.05f, 0.6f))
        val bottomOrbColor = lerp(rawBottomOrbColor, timeTint.copy(alpha = rawBottomOrbColor.alpha), 0.25f)
            .copy(alpha = (rawBottomOrbColor.alpha * timeOfDayIntensity).coerceIn(0.05f, 0.6f))

        val baseBackgroundColor = lerp(
            MidnightBlack,
            DeepSpaceNavy,
            (progress * 2f).coerceAtMost(1f)
        )

        drawRect(color = baseBackgroundColor)
        
        // 1. Top-Right Ambient Floating Glowing Orb (shifts downward with scroll)
        val orb1X = width * 0.85f + breathOffset
        val orb1Y = height * (0.15f + progress * 0.35f) + breathOffset * 0.5f
        val orb1Radius = (width * 0.55f) * pulseScale

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    topOrbColor,
                    topOrbColor.copy(alpha = topOrbColor.alpha * 0.4f),
                    Color.Transparent
                ),
                center = Offset(orb1X, orb1Y),
                radius = orb1Radius
            ),
            center = Offset(orb1X, orb1Y),
            radius = orb1Radius
        )

        // 2. Center-Left Copper/Indigo Accent Orb (moves dynamically with scroll)
        val orb2X = width * 0.15f - breathOffset
        val orb2Y = height * (0.45f - progress * 0.2f)
        val orb2Radius = (width * 0.50f) * (2f - pulseScale)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    midOrbColor,
                    midOrbColor.copy(alpha = midOrbColor.alpha * 0.3f),
                    Color.Transparent
                ),
                center = Offset(orb2X, orb2Y),
                radius = orb2Radius
            ),
            center = Offset(orb2X, orb2Y),
            radius = orb2Radius
        )

        // 3. Bottom Ambient Glow Orb
        val orb3X = width * 0.5f + breathOffset * 0.7f
        val orb3Y = height * (0.85f - progress * 0.15f)
        val orb3Radius = (width * 0.65f) * pulseScale

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    bottomOrbColor,
                    bottomOrbColor.copy(alpha = bottomOrbColor.alpha * 0.2f),
                    Color.Transparent
                ),
                center = Offset(orb3X, orb3Y),
                radius = orb3Radius
            ),
            center = Offset(orb3X, orb3Y),
            radius = orb3Radius
        )

        // 4. CONSTELLATION LIGHT-FIELD PARTICLE MATRIX (X-Studio Generative Visual Layer)
        val zoomFactor = 1f + progress * 0.18f
        val maxConnectDist = 140.dp.toPx()

        for (i in 0 until particlesCount) {
            val p1Raw = particleRawOffsets[i]
            val p1X = (p1Raw.x * width + breathOffset * (if (i % 2 == 0) 1f else -1f)) * zoomFactor % width
            val p1Y = (p1Raw.y * height + progress * 80f * (if (i % 3 == 0) 1.2f else 0.8f)) % height
            val p1 = Offset(p1X, p1Y)

            // Draw line connections between neighboring constellation nodes
            for (j in i + 1 until particlesCount) {
                val p2Raw = particleRawOffsets[j]
                val p2X = (p2Raw.x * width + breathOffset * (if (j % 2 == 0) -1f else 1f)) * zoomFactor % width
                val p2Y = (p2Raw.y * height + progress * 80f * (if (j % 3 == 0) 0.8f else 1.2f)) % height
                val p2 = Offset(p2X, p2Y)

                val dx = p1.x - p2.x
                val dy = p1.y - p2.y
                val dist = kotlin.math.sqrt(dx * dx + dy * dy)

                if (dist < maxConnectDist) {
                    val alpha = (1f - dist / maxConnectDist) * 0.35f
                    val lineBrush = Brush.linearGradient(
                        colors = listOf(
                            TurquoisePrimary.copy(alpha = alpha),
                            CopperSecondary.copy(alpha = alpha * 0.7f)
                        ),
                        start = p1,
                        end = p2
                    )
                    drawLine(
                        brush = lineBrush,
                        start = p1,
                        end = p2,
                        strokeWidth = 1.2f
                    )
                }
            }

            // Draw glowing node point
            val nodeRadius = if (i % 4 == 0) 3.5.dp.toPx() else 2.dp.toPx()
            val nodeColor = if (i % 3 == 0) CopperSecondary else TurquoisePrimary
            drawCircle(
                color = nodeColor.copy(alpha = 0.65f),
                center = p1,
                radius = nodeRadius
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.30f),
                center = p1,
                radius = nodeRadius * 0.5f
            )
        }

        // Subtle diagonal grid pattern lines for tech/cinematic aesthetic depth
        val step = 120.dp.toPx()
        val numLines = (width / step).toInt() + 2
        for (i in -numLines..numLines) {
            val startX = i * step + (progress * 60f)
            drawLine(
                color = TurquoisePrimary.copy(alpha = 0.025f),
                start = Offset(startX, 0f),
                end = Offset(startX + height * 0.5f, height),
                strokeWidth = 1f
            )
        }
    }
}

@Composable
fun DynamicScrollGradientCanvas(
    scrollProgress: Float,
    modifier: Modifier = Modifier
) {
    DynamicScrollGradientCanvas(
        scrollProgressProvider = { scrollProgress },
        modifier = modifier
    )
}

/**
 * X-Studio Scroll-Triggered Parallax Transform Modifier.
 * Safely keeps visual layout touch targets 100% aligned with interaction bounds.
 */
fun Modifier.xStudioParallax(
    scrollProgress: Float,
    speed: Float = 0.4f,
    enableScale: Boolean = true,
    enableAlpha: Boolean = false
): Modifier = this.graphicsLayer {
    if (enableAlpha) {
        val p = scrollProgress.coerceIn(0f, 1f)
        alpha = (1f - p * 0.2f * speed).coerceIn(0.8f, 1f)
    }
}

