package com.example.remixstudio.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.remixstudio.ui.theme.CopperSecondary
import com.example.remixstudio.ui.theme.MidnightBlack
import com.example.remixstudio.ui.theme.TurquoisePrimary
import kotlin.math.sqrt
import kotlin.random.Random

private data class ConstellationNode(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float
)

@Composable
fun CinematicConstellationCanvas(
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(180.dp),
    nodeCount: Int = 28,
    primaryColor: Color = TurquoisePrimary,
    accentColor: Color = CopperSecondary
) {
    val infiniteTransition = rememberInfiniteTransition(label = "constellation")
    val animationProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    val nodes = remember {
        List(nodeCount) {
            ConstellationNode(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                vx = (Random.nextFloat() - 0.5f) * 0.002f,
                vy = (Random.nextFloat() - 0.5f) * 0.002f,
                radius = Random.nextFloat() * 3f + 1.5f
            )
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Radial ambient glow matching X Studio heroCanvas
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.22f),
                    primaryColor.copy(alpha = 0.08f),
                    MidnightBlack
                ),
                center = Offset(width * 0.5f, height * 0.4f),
                radius = maxOf(width, height) * 0.7f
            )
        )

        // Update node positions
        nodes.forEach { node ->
            node.x += node.vx
            node.y += node.vy
            if (node.x < 0f || node.x > 1f) node.vx *= -1f
            if (node.y < 0f || node.y > 1f) node.vy *= -1f
        }

        // Draw links between close nodes
        val linkDistancePx = width * 0.22f
        for (i in nodes.indices) {
            for (j in i + 1 until nodes.size) {
                val p1 = Offset(nodes[i].x * width, nodes[i].y * height)
                val p2 = Offset(nodes[j].x * width, nodes[j].y * height)
                val dx = p1.x - p2.x
                val dy = p1.y - p2.y
                val dist = sqrt(dx * dx + dy * dy)

                if (dist < linkDistancePx) {
                    val alpha = ((1f - dist / linkDistancePx) * 0.35f).coerceIn(0f, 0.35f)
                    drawLine(
                        color = primaryColor.copy(alpha = alpha),
                        start = p1,
                        end = p2,
                        strokeWidth = 1.2f
                    )
                }
            }
        }

        // Draw nodes
        nodes.forEach { node ->
            drawCircle(
                color = primaryColor.copy(alpha = 0.85f),
                radius = node.radius,
                center = Offset(node.x * width, node.y * height)
            )
        }
    }
}
