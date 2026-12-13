package com.blobapp.blob

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BlobMood { HAPPY, CALM, WORRIED, SLEEPY }

data class BlobColor(val name: String, val light: Color, val main: Color)

val BlobColors = listOf(
    BlobColor("Mint", Color(0xFFC8F7DC), Color(0xFF5FD39A)),
    BlobColor("Grape", Color(0xFFE3D7FF), Color(0xFF8E6CF0)),
    BlobColor("Peach", Color(0xFFFFE0CC), Color(0xFFFF9466)),
    BlobColor("Sky", Color(0xFFD3EEFF), Color(0xFF4FA8F0)),
    BlobColor("Bubblegum", Color(0xFFFFD6E8), Color(0xFFF06FA8)),
)

private val Ink = Color(0xFF2B2140)
private val Cheek = Color(0x55FF6F91)

/**
 * The blob. Bigger with each level, always wobbling a little.
 * [breathing] slows the wobble into a calm in-and-out, used on the pause screen.
 */
@Composable
fun Blob(
    modifier: Modifier = Modifier,
    level: Int = 1,
    mood: BlobMood = BlobMood.CALM,
    color: BlobColor = BlobColors[0],
    breathing: Boolean = false,
) {
    val motion = rememberInfiniteTransition(label = "blob")
    val phase by motion.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "phase",
    )
    val breath by motion.animateFloat(
        initialValue = if (breathing) 0.86f else 0.97f,
        targetValue = if (breathing) 1.06f else 1.03f,
        animationSpec = infiniteRepeatable(
            tween(if (breathing) 2500 else 1400, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "breath",
    )
    val blink by motion.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 4300
                1f at 3950
                0.1f at 4050
                1f at 4200
            }
        ),
        label = "blink",
    )
    val hop by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hop",
    )

    Canvas(modifier) {
        val growth = (0.72f + 0.06f * (level - 1)).coerceAtMost(1.15f)
        val base = size.minDimension / 2f * 0.62f * growth * breath
        val happy = mood == BlobMood.HAPPY
        val lift = if (happy) hop * base * 0.22f else 0f
        // Squash when touching the ground, stretch in the air.
        val squashX = if (happy) 1f + 0.08f * (1f - hop) else 1f + 0.02f * sin(phase)
        val squashY = if (happy) 1f - 0.07f * (1f - hop) else 1f - 0.02f * sin(phase)
        val cx = size.width / 2f
        val cy = size.height / 2f + base * 0.12f - lift

        // Shadow on the ground
        val shadowWidth = base * 1.5f * (1f - lift / (base * 0.6f))
        drawOval(
            color = Color.Black.copy(alpha = 0.10f),
            topLeft = Offset(cx - shadowWidth / 2f, size.height / 2f + base * 1.08f),
            size = Size(shadowWidth, base * 0.22f),
        )

        // Body: a circle with gently moving bumps
        val wobbleAmount = if (mood == BlobMood.SLEEPY) 0.5f else 1f
        val path = Path()
        val points = 120
        for (i in 0..points) {
            val a = (i.toFloat() / points) * 2f * PI.toFloat()
            val wobble = 1f + wobbleAmount * (
                0.045f * sin(3f * a + phase) +
                    0.030f * sin(5f * a - 2f * phase) +
                    0.020f * cos(2f * a + phase)
                )
            // Slightly flatter bottom, like it is sitting down.
            val bottomFlatten = if (sin(a) > 0f) 1f - 0.08f * sin(a) * sin(a) else 1f
            val r = base * wobble
            val x = cx + r * cos(a) * squashX
            val y = cy + r * sin(a) * squashY * bottomFlatten
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(
            path = path,
            brush = Brush.radialGradient(
                colors = listOf(color.light, color.main),
                center = Offset(cx - base * 0.35f, cy - base * 0.4f),
                radius = base * 1.5f,
            ),
        )

        // Shine
        drawOval(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = Offset(cx - base * 0.62f, cy - base * 0.62f),
            size = Size(base * 0.32f, base * 0.20f),
        )

        drawFace(cx, cy, base, mood, blink)
    }
}

private fun DrawScope.drawFace(cx: Float, cy: Float, base: Float, mood: BlobMood, blink: Float) {
    val eyeY = cy - base * 0.10f
    val eyeGap = base * 0.30f
    val stroke = Stroke(width = base * 0.055f, cap = StrokeCap.Round)

    for (side in listOf(-1f, 1f)) {
        val ex = cx + side * eyeGap
        when (mood) {
            BlobMood.HAPPY -> drawArc( // ^ ^
                color = Ink, startAngle = 200f, sweepAngle = 140f, useCenter = false,
                topLeft = Offset(ex - base * 0.10f, eyeY - base * 0.06f),
                size = Size(base * 0.20f, base * 0.16f), style = stroke,
            )
            BlobMood.SLEEPY -> drawArc( // closed, curved down
                color = Ink, startAngle = 20f, sweepAngle = 140f, useCenter = false,
                topLeft = Offset(ex - base * 0.10f, eyeY - base * 0.08f),
                size = Size(base * 0.20f, base * 0.12f), style = stroke,
            )
            else -> {
                val w = base * 0.13f
                val h = base * 0.20f * blink
                drawOval(Ink, topLeft = Offset(ex - w / 2f, eyeY - h / 2f), size = Size(w, h))
                if (blink > 0.5f) {
                    drawCircle(
                        Color.White, radius = w * 0.18f,
                        center = Offset(ex + w * 0.15f, eyeY - h * 0.2f),
                    )
                }
                if (mood == BlobMood.WORRIED) { // eyebrows tilted up in the middle
                    drawLine(
                        Ink,
                        start = Offset(ex - side * base * 0.12f, eyeY - base * 0.24f),
                        end = Offset(ex + side * base * 0.02f, eyeY - base * 0.30f),
                        strokeWidth = base * 0.04f, cap = StrokeCap.Round,
                    )
                }
            }
        }
        // Cheeks
        drawOval(
            Cheek,
            topLeft = Offset(cx + side * base * 0.50f - base * 0.09f, eyeY + base * 0.12f),
            size = Size(base * 0.18f, base * 0.10f),
        )
    }

    val mouthY = cy + base * 0.18f
    when (mood) {
        BlobMood.HAPPY -> drawArc(
            color = Ink, startAngle = 10f, sweepAngle = 160f, useCenter = true,
            topLeft = Offset(cx - base * 0.16f, mouthY - base * 0.10f),
            size = Size(base * 0.32f, base * 0.24f),
        )
        BlobMood.CALM -> drawArc(
            color = Ink, startAngle = 20f, sweepAngle = 140f, useCenter = false,
            topLeft = Offset(cx - base * 0.10f, mouthY - base * 0.08f),
            size = Size(base * 0.20f, base * 0.12f), style = stroke,
        )
        BlobMood.WORRIED -> drawArc(
            color = Ink, startAngle = 200f, sweepAngle = 140f, useCenter = false,
            topLeft = Offset(cx - base * 0.09f, mouthY),
            size = Size(base * 0.18f, base * 0.10f), style = stroke,
        )
        BlobMood.SLEEPY -> drawCircle(
            Ink, radius = base * 0.04f, center = Offset(cx, mouthY + base * 0.02f),
        )
    }
}
