package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RestingBudTint
import com.example.ui.theme.SageBotanical
import com.example.ui.theme.TerracottaPrimary
import com.example.ui.theme.WarmOchre
import kotlin.math.cos
import kotlin.math.sin

/**
 * Refined architectural flower bud that gently breathes when waiting and unfolds cleanly when bloomed.
 */
@Composable
fun FlowerBudSymbol(
    bloomProgress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
    breatheWhenWaiting: Boolean = true
) {
    val animatedBloom by animateFloatAsState(
        targetValue = bloomProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "flower_bloom"
    )
    val infinite = rememberInfiniteTransition(label = "bud_breathe")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bud_scale"
    )
    val scale = if (breatheWhenWaiting && animatedBloom < 0.5f) pulse else 1f
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val outlineColor = MaterialTheme.colorScheme.onSurface

    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = if (animatedBloom >= 0.7f) {
                    "Opened architectural flower"
                } else {
                    "Resting architectural flower bud waiting to bloom"
                }
            }
    ) {
        val cx = this.size.width / 2f
        val cy = this.size.height * 0.54f
        val r = this.size.minDimension * 0.34f * scale
        val strokeW = (this.size.minDimension * 0.025f).coerceAtLeast(1.4f)

        // Subtle drafting compass arc around the bud
        drawArc(
            color = outlineColor.copy(alpha = 0.24f),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - r * 1.15f, cy - r * 0.8f),
            size = Size(r * 2.3f, r * 2.3f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        // Stem
        drawLine(
            color = secondary,
            start = Offset(cx, cy + r * 0.35f),
            end = Offset(cx, this.size.height * 0.92f),
            strokeWidth = strokeW * 1.4f,
            cap = StrokeCap.Round
        )

        // Two delicate leaves rising from the compass vertex
        drawLeaf(cx, cy + r * 0.48f, -38f - animatedBloom * 12f, r * 0.65f, secondary.copy(alpha = 0.85f))
        drawLeaf(cx, cy + r * 0.48f, 38f + animatedBloom * 12f, r * 0.65f, secondary.copy(alpha = 0.85f))

        // Inner & outer petals unfolding softly with bloomProgress
        val spread = 12f + animatedBloom * 38f
        drawPetal(cx, cy + r * 0.25f, -spread, r * 0.95f, primary.copy(alpha = 0.78f))
        drawPetal(cx, cy + r * 0.25f, spread, r * 0.95f, primary.copy(alpha = 0.78f))
        if (animatedBloom > 0.25f) {
            val outerAlpha = ((animatedBloom - 0.25f) / 0.75f).coerceIn(0f, 1f)
            drawPetal(cx, cy + r * 0.28f, -spread * 1.6f, r * 0.82f, WarmOchre.copy(alpha = 0.64f * outerAlpha))
            drawPetal(cx, cy + r * 0.28f, spread * 1.6f, r * 0.82f, WarmOchre.copy(alpha = 0.64f * outerAlpha))
        }
        drawPetal(cx, cy + r * 0.24f, 0f, r * (1.02f - animatedBloom * 0.1f), primary.copy(alpha = 0.88f))

        // Single-line architectural contour over center petal
        val linePath = Path().apply {
            moveTo(cx, cy + r * 0.25f)
            cubicTo(
                cx - r * 0.28f, cy - r * 0.15f,
                cx - r * 0.22f, cy - r * 0.62f,
                cx, cy - r * 0.78f
            )
            cubicTo(
                cx + r * 0.22f, cy - r * 0.62f,
                cx + r * 0.28f, cy - r * 0.15f,
                cx, cy + r * 0.25f
            )
        }
        drawPath(linePath, color = outlineColor.copy(alpha = 0.35f), style = Stroke(width = strokeW * 0.85f))

        // Antique gold heart visible once flower opens
        if (animatedBloom > 0.35f) {
            val coreAlpha = ((animatedBloom - 0.35f) / 0.65f).coerceIn(0f, 1f)
            drawCircle(
                color = WarmOchre.copy(alpha = coreAlpha * 0.9f),
                radius = r * 0.18f * coreAlpha,
                center = Offset(cx, cy - r * 0.12f)
            )
        }
    }
}

private fun DrawScope.drawPetal(
    pivotX: Float,
    pivotY: Float,
    angleDeg: Float,
    length: Float,
    color: Color
) {
    rotate(degrees = angleDeg, pivot = Offset(pivotX, pivotY)) {
        val w = length * 0.42f
        val path = Path().apply {
            moveTo(pivotX, pivotY)
            cubicTo(
                pivotX - w, pivotY - length * 0.35f,
                pivotX - w * 0.7f, pivotY - length * 0.85f,
                pivotX, pivotY - length
            )
            cubicTo(
                pivotX + w * 0.7f, pivotY - length * 0.85f,
                pivotX + w, pivotY - length * 0.35f,
                pivotX, pivotY
            )
            close()
        }
        drawPath(path, color = color)
    }
}

private fun DrawScope.drawLeaf(
    pivotX: Float,
    pivotY: Float,
    angleDeg: Float,
    length: Float,
    color: Color
) {
    rotate(degrees = angleDeg, pivot = Offset(pivotX, pivotY)) {
        val w = length * 0.32f
        val path = Path().apply {
            moveTo(pivotX, pivotY)
            quadraticTo(pivotX - w, pivotY - length * 0.5f, pivotX, pivotY - length)
            quadraticTo(pivotX + w, pivotY - length * 0.5f, pivotX, pivotY)
            close()
        }
        drawPath(path, color = color)
    }
}

/**
 * Displays the user's non-shrinking bouquet: bloomed flowers alongside resting buds waiting patiently.
 */
@Composable
fun AtelierBouquetGarden(
    bloomedCount: Int,
    restingBudCount: Int,
    modifier: Modifier = Modifier
) {
    val total = (bloomedCount + restingBudCount).coerceAtLeast(1)
    val displayBlooms = bloomedCount.coerceAtMost(24)
    val displayResting = restingBudCount.coerceAtMost((28 - displayBlooms).coerceAtLeast(0))
    val primary = TerracottaPrimary
    val secondary = SageBotanical
    val resting = RestingBudTint
    val vesselColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .semantics {
                    contentDescription = "Bouquet with $bloomedCount opened flowers and $restingBudCount resting buds"
                }
        ) {
            val cx = size.width / 2f
            val baseY = size.height * 0.88f
            val itemsCount = (displayBlooms + displayResting).coerceAtLeast(1)

            // Minimalist ceramic vessel silhouette
            val vesselPath = Path().apply {
                moveTo(cx - 34f, baseY - 38f)
                lineTo(cx + 34f, baseY - 38f)
                cubicTo(cx + 50f, baseY - 12f, cx + 42f, baseY, cx + 26f, baseY)
                lineTo(cx - 26f, baseY)
                cubicTo(cx - 42f, baseY, cx - 50f, baseY - 12f, cx - 34f, baseY - 38f)
                close()
            }
            drawPath(vesselPath, color = vesselColor.copy(alpha = 0.22f))
            drawPath(vesselPath, color = vesselColor, style = Stroke(width = 2.2f))

            for (i in 0 until itemsCount) {
                val frac = if (itemsCount == 1) 0.5f else i.toFloat() / (itemsCount - 1).toFloat()
                val angle = (-58f + frac * 116f) * (Math.PI / 180.0)
                val stemLen = size.height * (0.46f + ((i % 3) * 0.08f))
                val tipX = cx + (sin(angle) * stemLen).toFloat()
                val tipY = (baseY - 36f) - (cos(angle) * stemLen * 0.82f).toFloat()

                drawLine(
                    color = secondary.copy(alpha = 0.65f),
                    start = Offset(cx + (frac - 0.5f) * 28f, baseY - 38f),
                    end = Offset(tipX, tipY),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )

                val isOpened = i < displayBlooms
                if (isOpened) {
                    val blossomColor = when (i % 3) {
                        0 -> primary
                        1 -> WarmOchre
                        else -> Color(0xFFC2876F)
                    }
                    for (p in -2..2) {
                        drawPetal(tipX, tipY + 6f, p * 28f, 19f, blossomColor.copy(alpha = 0.85f))
                    }
                    drawCircle(color = Color(0xFFF6F1E7), radius = 4.2f, center = Offset(tipX, tipY - 3f))
                } else {
                    // Calm resting bud waiting patiently
                    drawPetal(tipX, tipY + 6f, -10f, 14f, resting.copy(alpha = 0.82f))
                    drawPetal(tipX, tipY + 6f, 10f, 14f, resting.copy(alpha = 0.82f))
                    drawPetal(tipX, tipY + 6f, 0f, 15f, secondary.copy(alpha = 0.52f))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$bloomedCount opened ${if (bloomedCount == 1) "flower" else "flowers"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "$restingBudCount resting ${if (restingBudCount == 1) "bud" else "buds"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$total total stems",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
