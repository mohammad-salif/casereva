package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Renders a calm, architectural compositional analysis diagram tailored to each
 * Master Artist's rotating artwork so every study reveals light, axis, and mass cues.
 */
@Composable
fun MasterArtworkStudyCanvas(
    archetypeKey: String,
    artistName: String,
    artworkTitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF2B2925))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .semantics {
                contentDescription = "Compositional study diagram for $artworkTitle by $artistName"
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val ochre = Color(0xFFC9A663)
            val clay = Color(0xFFB87C64)
            val sage = Color(0xFF6B8470)
            val ivory = Color(0xFFF3ECE0)
            val shadow = Color(0xFF1A1917)

            when {
                archetypeKey.startsWith("rembrandt") -> {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(ochre.copy(alpha = 0.42f), Color(0xFF3A3026), shadow),
                            center = Offset(w * 0.44f, h * 0.44f),
                            radius = w * 0.65f
                        )
                    )
                    when (archetypeKey) {
                        "rembrandt_circles" -> {
                            drawCircle(ivory.copy(alpha = 0.25f), w * 0.2f, Offset(w * 0.34f, h * 0.38f), style = Stroke(2.2f))
                            drawCircle(ivory.copy(alpha = 0.22f), w * 0.18f, Offset(w * 0.66f, h * 0.36f), style = Stroke(2.2f))
                            drawTriangleMass(w * 0.5f, h * 0.26f, w * 0.28f, h * 0.9f, w * 0.72f, h * 0.9f, clay.copy(alpha = 0.5f))
                        }
                        "rembrandt_diagonal" -> {
                            drawLine(ivory.copy(alpha = 0.8f), Offset(w * 0.18f, h * 0.85f), Offset(w * 0.78f, h * 0.16f), strokeWidth = 5f, cap = StrokeCap.Round)
                            drawLine(ochre.copy(alpha = 0.5f), Offset(w * 0.24f, h * 0.32f), Offset(w * 0.72f, h * 0.78f), strokeWidth = 2.5f)
                        }
                        "rembrandt_trees" -> {
                            drawLine(ivory.copy(alpha = 0.35f), Offset(0f, h * 0.76f), Offset(w, h * 0.76f), strokeWidth = 2f)
                            listOf(0.62f, 0.72f, 0.80f).forEachIndexed { idx, x ->
                                drawRect(shadow.copy(alpha = 0.8f), Offset(w * x, h * (0.2f + idx * 0.06f)), Size(w * 0.045f, h * 0.58f))
                            }
                        }
                        else -> {
                            // Arch portal + focal cluster
                            drawArc(ochre.copy(alpha = 0.55f), 180f, 180f, false, Offset(w * 0.14f, h * 0.12f), Size(w * 0.72f, h * 0.9f), style = Stroke(3.5f))
                            drawLine(ivory.copy(alpha = 0.7f), Offset(w * 0.2f, h * 0.82f), Offset(w * 0.75f, h * 0.38f), strokeWidth = 3f)
                        }
                    }
                }
                archetypeKey.startsWith("turner") -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF8C7B65), ochre.copy(alpha = 0.65f), Color(0xFF474E52))
                        )
                    )
                    when (archetypeKey) {
                        "turner_vortex" -> {
                            for (i in 1..5) {
                                drawArc(
                                    color = ivory.copy(alpha = 0.28f),
                                    startAngle = i * 25f,
                                    sweepAngle = 250f,
                                    useCenter = false,
                                    topLeft = Offset(w * 0.5f - i * 32f, h * 0.5f - i * 22f),
                                    size = Size(i * 64f, i * 44f),
                                    style = Stroke(2.2f)
                                )
                            }
                        }
                        "turner_wedge" -> {
                            val wedge = Path().apply {
                                moveTo(w * 0.1f, h * 0.95f)
                                lineTo(w * 0.76f, h * 0.42f)
                                lineTo(w * 0.9f, h * 0.5f)
                                lineTo(w * 0.38f, h * 0.95f)
                                close()
                            }
                            drawPath(wedge, shadow.copy(alpha = 0.45f))
                        }
                        else -> {
                            drawLine(ivory.copy(alpha = 0.5f), Offset(0f, h * 0.62f), Offset(w, h * 0.62f), strokeWidth = 2f)
                            drawCircle(ivory.copy(alpha = 0.6f), w * 0.08f, Offset(w * 0.68f, h * 0.52f))
                            drawRect(shadow.copy(alpha = 0.45f), Offset(w * 0.26f, h * 0.36f), Size(w * 0.14f, h * 0.26f))
                        }
                    }
                }
                archetypeKey.startsWith("caravaggio") -> {
                    drawRect(shadow)
                    val beam = Path().apply {
                        moveTo(w * 0.86f, 0f)
                        lineTo(w, 0f)
                        lineTo(w * 0.34f, h)
                        lineTo(w * 0.1f, h)
                        close()
                    }
                    drawPath(beam, ochre.copy(alpha = 0.34f))
                    drawLine(ivory.copy(alpha = 0.65f), Offset(w * 0.9f, h * 0.06f), Offset(w * 0.2f, h * 0.88f), strokeWidth = 2.5f)
                    if (archetypeKey == "caravaggio_mirror") {
                        drawLine(ivory.copy(alpha = 0.35f), Offset(0f, h * 0.52f), Offset(w, h * 0.52f), strokeWidth = 2f)
                        drawCircle(clay.copy(alpha = 0.55f), w * 0.12f, Offset(w * 0.5f, h * 0.34f), style = Stroke(2.5f))
                        drawCircle(clay.copy(alpha = 0.3f), w * 0.12f, Offset(w * 0.5f, h * 0.7f), style = Stroke(2f))
                    }
                }
                archetypeKey.startsWith("vangogh") -> {
                    drawRect(Color(0xFF33414D))
                    when (archetypeKey) {
                        "vangogh_paths" -> {
                            drawLine(ochre.copy(alpha = 0.5f), Offset(0f, h * 0.44f), Offset(w, h * 0.44f), strokeWidth = 2f)
                            drawLine(clay.copy(alpha = 0.7f), Offset(w * 0.5f, h), Offset(w * 0.2f, h * 0.46f), strokeWidth = 4f)
                            drawLine(clay.copy(alpha = 0.7f), Offset(w * 0.5f, h), Offset(w * 0.5f, h * 0.46f), strokeWidth = 4f)
                            drawLine(clay.copy(alpha = 0.7f), Offset(w * 0.5f, h), Offset(w * 0.82f, h * 0.46f), strokeWidth = 4f)
                        }
                        else -> {
                            for (i in 0..3) {
                                val y = h * (0.22f + i * 0.12f)
                                val wave = Path().apply {
                                    moveTo(0f, y)
                                    cubicTo(w * 0.3f, y - 24f, w * 0.6f, y + 24f, w, y - 6f)
                                }
                                drawPath(wave, ivory.copy(alpha = 0.42f), style = Stroke(3f, cap = StrokeCap.Round))
                            }
                            drawRect(shadow.copy(alpha = 0.7f), Offset(w * 0.2f, h * 0.18f), Size(w * 0.08f, h * 0.78f))
                            drawCircle(ochre.copy(alpha = 0.7f), w * 0.07f, Offset(w * 0.8f, h * 0.26f))
                        }
                    }
                }
                archetypeKey.startsWith("monet") -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF7D8C8F), Color(0xFFA6A08E), Color(0xFF6B7B77))
                        )
                    )
                    drawLine(ivory.copy(alpha = 0.45f), Offset(0f, h * 0.48f), Offset(w, h * 0.48f), strokeWidth = 1.8f)
                    drawCircle(clay.copy(alpha = 0.8f), w * 0.065f, Offset(w * 0.64f, h * 0.34f))
                    for (r in 0..5) {
                        val y = h * (0.54f + r * 0.07f)
                        drawLine(clay.copy(alpha = 0.45f), Offset(w * (0.58f - r * 0.02f), y), Offset(w * (0.7f + r * 0.02f), y), strokeWidth = 3f, cap = StrokeCap.Round)
                    }
                }
                archetypeKey.startsWith("degas") -> {
                    drawRect(Color(0xFFE7DEC9))
                    val floorLines = listOf(0.15f, 0.35f, 0.55f, 0.75f, 0.95f)
                    floorLines.forEach { x ->
                        drawLine(Color(0xFF8C7B65).copy(alpha = 0.45f), Offset(w * x, h), Offset(w * 0.82f, h * 0.18f), strokeWidth = 1.8f)
                    }
                    drawRect(sage.copy(alpha = 0.45f), Offset(w * 0.66f, h * 0.18f), Size(w * 0.18f, h * 0.46f), style = Stroke(2.5f))
                    drawCircle(clay.copy(alpha = 0.65f), w * 0.07f, Offset(w * 0.28f, h * 0.64f))
                }
                else -> {
                    // Kandinsky geometric counterpoint
                    drawRect(Color(0xFFEDE4D2))
                    drawCircle(Color(0xFF2B2B28), w * 0.15f, Offset(w * 0.3f, h * 0.34f), style = Stroke(4f))
                    drawCircle(clay.copy(alpha = 0.55f), w * 0.1f, Offset(w * 0.68f, h * 0.56f))
                    drawCircle(sage.copy(alpha = 0.55f), w * 0.07f, Offset(w * 0.52f, h * 0.30f))
                    drawLine(Color(0xFF2B2B28), Offset(w * 0.12f, h * 0.84f), Offset(w * 0.88f, h * 0.22f), strokeWidth = 3f)
                    drawLine(ochre, Offset(w * 0.18f, h * 0.42f), Offset(w * 0.82f, h * 0.76f), strokeWidth = 2.5f)
                }
            }

            // Subtle architectural golden-ratio guide overlay across every study
            drawLine(
                color = ivory.copy(alpha = 0.16f),
                start = Offset(w * 0.382f, 0f),
                end = Offset(w * 0.382f, h),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )
            drawLine(
                color = ivory.copy(alpha = 0.16f),
                start = Offset(0f, h * 0.618f),
                end = Offset(w, h * 0.618f),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )
        }

        Surface(
            color = Color(0xB823221F),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = "Compositional Axes · $artistName",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFF6F1E7),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

private fun DrawScope.drawTriangleMass(
    x1: Float, y1: Float,
    x2: Float, y2: Float,
    x3: Float, y3: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(x1, y1)
        lineTo(x2, y2)
        lineTo(x3, y3)
        close()
    }
    drawPath(path, color = color)
}
