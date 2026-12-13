package com.blobapp.blob

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.toArgb
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a still picture of the blob, for the home-screen widget.
 * Widgets can't run animations, so this is one frame of the animated blob in [Blob].
 */
object BlobBitmap {

    private val INK = 0xFF2B2140.toInt()
    private val CHEEK = 0x55FF6F91

    fun render(sizePx: Int, level: Int, mood: BlobMood, color: BlobColor): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val size = sizePx.toFloat()

        val growth = (0.72f + 0.06f * (level - 1)).coerceAtMost(1.15f)
        val base = size / 2f * 0.62f * growth
        val happy = mood == BlobMood.HAPPY
        val lift = if (happy) base * 0.12f else 0f
        val cx = size / 2f
        val cy = size / 2f + base * 0.12f - lift

        // Shadow
        val shadowWidth = base * (if (happy) 1.25f else 1.5f)
        canvas.drawOval(
            RectF(
                cx - shadowWidth / 2f, size / 2f + base * 1.08f,
                cx + shadowWidth / 2f, size / 2f + base * 1.30f,
            ),
            fill(0x1A000000),
        )

        // Body
        val phase = 0.8f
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
            val bottomFlatten = if (sin(a) > 0f) 1f - 0.08f * sin(a) * sin(a) else 1f
            val r = base * wobble
            val x = cx + r * cos(a)
            val y = cy + r * sin(a) * bottomFlatten
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - base * 0.35f, cy - base * 0.4f, base * 1.5f,
                color.light.toArgb(), color.main.toArgb(), Shader.TileMode.CLAMP,
            )
        }
        canvas.drawPath(path, bodyPaint)

        // Shine
        canvas.drawOval(
            RectF(cx - base * 0.62f, cy - base * 0.62f, cx - base * 0.30f, cy - base * 0.42f),
            fill(0x8CFFFFFF.toInt()),
        )

        drawFace(canvas, cx, cy, base, mood)
        return bitmap
    }

    private fun drawFace(canvas: Canvas, cx: Float, cy: Float, base: Float, mood: BlobMood) {
        val eyeY = cy - base * 0.10f
        val eyeGap = base * 0.30f
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            style = Paint.Style.STROKE
            strokeWidth = base * 0.055f
            strokeCap = Paint.Cap.ROUND
        }
        val ink = fill(INK)

        for (side in listOf(-1f, 1f)) {
            val ex = cx + side * eyeGap
            when (mood) {
                BlobMood.HAPPY -> canvas.drawArc(
                    rect(ex - base * 0.10f, eyeY - base * 0.06f, base * 0.20f, base * 0.16f),
                    200f, 140f, false, line,
                )
                BlobMood.SLEEPY -> canvas.drawArc(
                    rect(ex - base * 0.10f, eyeY - base * 0.08f, base * 0.20f, base * 0.12f),
                    20f, 140f, false, line,
                )
                else -> {
                    val w = base * 0.13f
                    val h = base * 0.20f
                    canvas.drawOval(rect(ex - w / 2f, eyeY - h / 2f, w, h), ink)
                    canvas.drawCircle(ex + w * 0.15f, eyeY - h * 0.2f, w * 0.18f, fill(0xFFFFFFFF.toInt()))
                    if (mood == BlobMood.WORRIED) {
                        val brow = Paint(line).apply { strokeWidth = base * 0.04f }
                        canvas.drawLine(
                            ex - side * base * 0.12f, eyeY - base * 0.24f,
                            ex + side * base * 0.02f, eyeY - base * 0.30f,
                            brow,
                        )
                    }
                }
            }
            canvas.drawOval(
                rect(cx + side * base * 0.50f - base * 0.09f, eyeY + base * 0.12f, base * 0.18f, base * 0.10f),
                fill(CHEEK),
            )
        }

        val mouthY = cy + base * 0.18f
        when (mood) {
            BlobMood.HAPPY -> canvas.drawArc(
                rect(cx - base * 0.16f, mouthY - base * 0.10f, base * 0.32f, base * 0.24f),
                10f, 160f, true, ink,
            )
            BlobMood.CALM -> canvas.drawArc(
                rect(cx - base * 0.10f, mouthY - base * 0.08f, base * 0.20f, base * 0.12f),
                20f, 140f, false, line,
            )
            BlobMood.WORRIED -> canvas.drawArc(
                rect(cx - base * 0.09f, mouthY, base * 0.18f, base * 0.10f),
                200f, 140f, false, line,
            )
            BlobMood.SLEEPY -> canvas.drawCircle(cx, mouthY + base * 0.02f, base * 0.04f, ink)
        }
    }

    private fun rect(left: Float, top: Float, width: Float, height: Float) =
        RectF(left, top, left + width, top + height)

    private fun fill(argb: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = argb
        style = Paint.Style.FILL
    }
}
