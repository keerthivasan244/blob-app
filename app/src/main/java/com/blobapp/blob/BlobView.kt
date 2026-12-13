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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BlobMood { HAPPY, CALM, WORRIED, SLEEPY, FOCUSED, HUNGRY }

data class BlobColor(val id: String, val name: String, val light: Color, val main: Color, val unlockLevel: Int)

val BlobColors = listOf(
    BlobColor("peach", "Peach", Color(0xFFFFE2D0), Color(0xFFFF9466), 1),
    BlobColor("mint", "Mint", Color(0xFFDDF7E8), Color(0xFF5FCF95), 1),
    BlobColor("lilac", "Lilac", Color(0xFFEEE6FF), Color(0xFFA48BFA), 2),
    BlobColor("sky", "Sky", Color(0xFFDDF0FF), Color(0xFF5AAEF0), 3),
    BlobColor("butter", "Butter", Color(0xFFFFF4CC), Color(0xFFF5BF3C), 5),
    BlobColor("rose", "Rose", Color(0xFFFFE0EC), Color(0xFFF06FA8), 6),
)

enum class BlobHat(val label: String, val unlockLevel: Int) {
    NONE("None", 1),
    BERET("Beret", 2),
    FLOWERS("Flowers", 3),
    PHONES("Phones", 5),
    CROWN("Crown", 8),
}

private val Ink = Color(0xFF1F1B4D)
private val Cheek = Color(0x73FF6F91)

/**
 * The blob, drawn in code. Wobbles, blinks and bobs; bigger with each level.
 * [breathing] turns the wobble into a slow in-and-out, for the pause screen.
 */
@Composable
fun Blob(
    modifier: Modifier = Modifier,
    level: Int = 1,
    mood: BlobMood = BlobMood.CALM,
    color: BlobColor = BlobColors[0],
    hat: BlobHat = BlobHat.NONE,
    breathing: Boolean = false,
    description: String = "Your blob",
) {
    val motion = rememberInfiniteTransition(label = "blob")
    val phase by motion.animateFloat(
        0f, (2 * PI).toFloat(),
        infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "phase",
    )
    val breath by motion.animateFloat(
        if (breathing) 0.86f else 0.98f,
        if (breathing) 1.06f else 1.02f,
        infiniteRepeatable(tween(if (breathing) 2500 else 1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath",
    )
    val blink by motion.animateFloat(
        1f, 1f,
        infiniteRepeatable(keyframes { durationMillis = 4300; 1f at 3950; 0.1f at 4050; 1f at 4200 }),
        label = "blink",
    )
    val bob by motion.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(if (mood == BlobMood.HAPPY) 420 else 1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob",
    )

    Canvas(modifier.semantics { contentDescription = description }) {
        drawBlobFrame(level, mood, color, hat, phase, breath, blink, bob, breathing)
    }
}

/** One frame of the blob. Shared by the animated [Blob] and the still widget picture. */
internal fun DrawScope.drawBlobFrame(
    level: Int,
    mood: BlobMood,
    color: BlobColor,
    hat: BlobHat,
    phase: Float,
    breath: Float,
    blink: Float,
    bob: Float,
    breathing: Boolean,
) {
    val growth = (0.78f + 0.05f * (level - 1)).coerceAtMost(1.12f)
    val base = size.minDimension / 2f * 0.6f * growth * breath
    val happy = mood == BlobMood.HAPPY
    val lift = if (happy) bob * base * 0.16f else if (breathing) 0f else bob * base * 0.05f
    val cx = size.width / 2f
    val cy = size.height / 2f + base * 0.12f - lift
    val squashX = if (happy) 1f + 0.06f * (1f - bob) else 1f + 0.015f * sin(phase)
    val squashY = if (happy) 1f - 0.05f * (1f - bob) else 1f - 0.015f * sin(phase)

    val shadowW = base * 1.5f * (1f - lift / (base * 0.7f))
    drawOval(Ink.copy(alpha = 0.08f), Offset(cx - shadowW / 2f, size.height / 2f + base * 1.1f), Size(shadowW, base * 0.16f))

    val wobbleAmount = if (mood == BlobMood.SLEEPY) 0.45f else 1f
    val body = Path()
    val points = 120
    for (i in 0..points) {
        val a = (i.toFloat() / points) * 2f * PI.toFloat()
        val wobble = 1f + wobbleAmount * (
            0.04f * sin(3f * a + phase) + 0.026f * sin(5f * a - 2f * phase) + 0.018f * cos(2f * a + phase)
            )
        val flatten = if (sin(a) > 0f) 1f - 0.08f * sin(a) * sin(a) else 1f
        val r = base * wobble
        val x = cx + r * cos(a) * squashX
        val y = cy + r * sin(a) * squashY * flatten
        if (i == 0) body.moveTo(x, y) else body.lineTo(x, y)
    }
    body.close()
    drawPath(
        body,
        Brush.radialGradient(listOf(color.light, color.main), Offset(cx - base * 0.35f, cy - base * 0.42f), base * 1.55f),
    )
    drawOval(Color.White.copy(alpha = 0.6f), Offset(cx - base * 0.62f, cy - base * 0.66f), Size(base * 0.34f, base * 0.2f))

    drawFace(cx, cy, base, mood, blink)
    drawHat(hat, cx, cy, base)
}

/** Maps a point in the design's 200x200 blob drawing to the canvas. */
private fun map(cx: Float, cy: Float, base: Float, x: Float, y: Float) =
    Offset(cx + (x - 100f) / 72f * base, cy + (y - 103f) / 72f * base)

internal fun DrawScope.drawHat(hat: BlobHat, cx: Float, cy: Float, base: Float) {
    fun p(x: Float, y: Float) = map(cx, cy, base, x, y)
    val k = base / 72f
    when (hat) {
        BlobHat.NONE -> Unit
        BlobHat.BERET -> rotate(-10f, pivot = p(100f, 34f)) {
            val c = p(100f, 34f)
            drawOval(Color(0xFF5B4BD6), Offset(c.x - 50f * k, c.y - 15f * k), Size(100f * k, 30f * k))
            drawCircle(Color(0xFF5B4BD6), 6f * k, p(100f, 18f))
        }
        BlobHat.FLOWERS -> {
            val spots = listOf(60f to 50f, 80f to 36f, 100f to 31f, 120f to 36f, 140f to 50f)
            val petals = listOf(Color(0xFFFF8FB1), Color.White, Color(0xFFFFD66B), Color.White, Color(0xFFFF8FB1))
            val centres = listOf(Color(0xFFFFD66B), Color(0xFFFF8FB1), Color.White, Color(0xFFFF8FB1), Color(0xFFFFD66B))
            spots.forEachIndexed { i, (x, y) ->
                drawCircle(petals[i], 10f * k, p(x, y))
                drawCircle(centres[i], 3.5f * k, p(x, y))
            }
        }
        BlobHat.PHONES -> {
            val band = Path().apply {
                val a = p(36f, 104f); val b = p(164f, 104f)
                moveTo(a.x, a.y)
                cubicTo(a.x, p(0f, 24f).y, b.x, p(0f, 24f).y, b.x, b.y)
            }
            drawPath(band, Ink, style = Stroke(9f * k, cap = StrokeCap.Round))
            val l = p(22f, 88f); val r = p(152f, 88f)
            drawRoundRect(Color(0xFF5B4BD6), l, Size(26f * k, 40f * k), androidx.compose.ui.geometry.CornerRadius(10f * k))
            drawRoundRect(Color(0xFF5B4BD6), r, Size(26f * k, 40f * k), androidx.compose.ui.geometry.CornerRadius(10f * k))
        }
        BlobHat.CROWN -> {
            val crown = Path().apply {
                val pts = listOf(68f to 40f, 74f to 12f, 88f to 28f, 100f to 6f, 112f to 28f, 126f to 12f, 132f to 40f)
                pts.forEachIndexed { i, (x, y) -> val o = p(x, y); if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y) }
                close()
            }
            drawPath(crown, Color(0xFFFFC94D))
            drawPath(crown, Color(0xFFE0A520), style = Stroke(2f * k))
        }
    }
}

private fun DrawScope.drawFace(cx: Float, cy: Float, base: Float, mood: BlobMood, blink: Float) {
    val eyeY = cy - base * 0.08f
    val gap = base * 0.31f
    val stroke = Stroke(width = base * 0.065f, cap = StrokeCap.Round)

    for (side in listOf(-1f, 1f)) {
        val ex = cx + side * gap
        when (mood) {
            BlobMood.HAPPY -> drawArc(Ink, 200f, 140f, false, Offset(ex - base * 0.12f, eyeY - base * 0.06f), Size(base * 0.24f, base * 0.2f), style = stroke)
            BlobMood.SLEEPY -> drawArc(Ink, 20f, 140f, false, Offset(ex - base * 0.12f, eyeY - base * 0.1f), Size(base * 0.24f, base * 0.14f), style = stroke)
            BlobMood.FOCUSED -> drawLine(Ink, Offset(ex - base * 0.12f, eyeY), Offset(ex + base * 0.12f, eyeY), base * 0.065f, StrokeCap.Round)
            else -> {
                val w = base * 0.16f
                val h = base * 0.24f * blink
                drawOval(Ink, Offset(ex - w / 2f, eyeY - h / 2f), Size(w, h))
                if (blink > 0.5f) drawCircle(Color.White, w * 0.2f, Offset(ex + w * 0.15f, eyeY - h * 0.2f))
                if (mood == BlobMood.WORRIED) {
                    drawLine(
                        Ink,
                        Offset(ex - side * base * 0.16f, eyeY - base * 0.26f),
                        Offset(ex + side * base * 0.02f, eyeY - base * 0.32f),
                        base * 0.05f, StrokeCap.Round,
                    )
                }
            }
        }
        drawOval(Cheek, Offset(cx + side * base * 0.58f - base * 0.15f, eyeY + base * 0.16f), Size(base * 0.3f, base * 0.18f))
    }

    val mouthY = cy + base * 0.24f
    when (mood) {
        BlobMood.HAPPY -> {
            val m = Path().apply {
                moveTo(cx - base * 0.19f, mouthY - base * 0.04f)
                cubicTo(cx - base * 0.12f, mouthY + base * 0.26f, cx + base * 0.12f, mouthY + base * 0.26f, cx + base * 0.19f, mouthY - base * 0.04f)
                close()
            }
            drawPath(m, Ink)
        }
        BlobMood.CALM -> drawArc(Ink, 20f, 140f, false, Offset(cx - base * 0.12f, mouthY - base * 0.1f), Size(base * 0.24f, base * 0.14f), style = stroke)
        BlobMood.WORRIED -> drawArc(Ink, 200f, 140f, false, Offset(cx - base * 0.12f, mouthY), Size(base * 0.24f, base * 0.12f), style = stroke)
        BlobMood.SLEEPY -> drawCircle(Ink, base * 0.05f, Offset(cx, mouthY + base * 0.02f))
        BlobMood.FOCUSED -> drawLine(Ink, Offset(cx - base * 0.08f, mouthY + base * 0.02f), Offset(cx + base * 0.08f, mouthY + base * 0.02f), base * 0.065f, StrokeCap.Round)
        BlobMood.HUNGRY -> {
            drawOval(Ink, Offset(cx - base * 0.22f, mouthY - base * 0.08f), Size(base * 0.44f, base * 0.36f))
            drawOval(Color(0xFFFF8FA3), Offset(cx - base * 0.13f, mouthY + base * 0.1f), Size(base * 0.26f, base * 0.13f))
        }
    }
}
