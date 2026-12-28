package com.blobapp.blob

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.PathParser
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Mochi as he looks in the house, drawn with Android's own canvas: the same shapes, in the
 * house's 200 x 200 design units. Every Mochi in the app is drawn by this: the pages, the pause
 * screen, the widgets. One drawing, so he looks the same everywhere.
 */
object MochiArt {
    enum class Face { HAPPY, RUB, LOOK, CALM, SLEEPY, WORRIED, FOCUSED, HUNGRY }

    /**
     * The small living movements laid over a face, in the 200-unit design space: where the face has
     * drifted to (as if turning his head), where the pupils look, how far each side sways (degrees; he
     * has no arms in the picture, so this only leans him a touch), how high each foot is, how wide the
     * mouth is, and how squeezed happy eyes are.
     */
    data class Pose(
        val faceDx: Float = 0f,
        val faceDy: Float = 0f,
        val gazeX: Float = 0f,
        val gazeY: Float = 0f,
        val armL: Float = 0f,
        val armR: Float = 0f,
        val footL: Float = 0f,
        val footR: Float = 0f,
        val mouth: Float = 1f,
        val squint: Float = 0f,
    ) {
        companion object { val STILL = Pose() }
    }

    /**
     * Draws Mochi in a [size] x [size] box at the canvas origin.
     * [look] is a point in the box's own 0..200 units for the eyes to follow (with [Face.LOOK]).
     * [sparkleMillis] is the time for the sparkle and heart animation, or null for none.
     * [lean] tips the top of his body sideways (design units), [stretch] makes him taller (>1) or squashed (<1).
     * [wave] (degrees) with [raise] (0..1) is his hello: a stubby arm pops out of his right side and waves.
     * [pose] is his idle life, and [joy] (0..1) melts any face into the picture's happy one.
     * Synchronized: the widget draws from a background thread, and the paints are shared.
     */
    @Synchronized
    fun draw(
        c: Canvas,
        size: Float,
        color: BlobColor,
        hat: BlobHat,
        face: Face = Face.HAPPY,
        look: Pair<Float, Float>? = null,
        sparkleMillis: Long? = null,
        lean: Float = 0f,
        stretch: Float = 1f,
        shadow: Boolean = true,
        blink: Float = 1f,
        wave: Float? = null,
        raise: Float = if (wave != null) 1f else 0f,
        pose: Pose = Pose.STILL,
        joy: Float = 0f,
    ) {
        val unit = size / 200f
        c.save()
        c.scale(unit, unit)
        if (shadow) {
            fill.color = Color.argb(46, 31, 27, 77)
            c.drawOval(RectF(20f, 172f, 180f, 192f), fill)
        }
        // soft-body lean and stretch, anchored at the feet
        c.save()
        val sy = stretch
        val sx = 1f / kotlin.math.sqrt(sy)
        // his idle sway leans him a little (his hello is a wave of his little arm, not a rock)
        val rock = (pose.armR - pose.armL) * 0.15f
        val tilt = lean + rock
        c.concat(Matrix().apply {
            setValues(floatArrayOf(sx, -tilt / 144f, 100f - sx * 100f + tilt / 144f * 178f, 0f, sy, 178f - sy * 178f, 0f, 0f, 1f))
        })

        // The same Mochi as the house: a pale jelly bell with two small feet, a violet outline,
        // a soft gloss up on the left, a light left edge and a deeper base.
        val light = color.light.toArgb()
        val main = color.main.toArgb()
        val bx = BODY_BOX
        for (fx in floatArrayOf(58.5f, 138f)) {
            val up = if (fx < 100f) pose.footL else pose.footR
            val r = RectF(fx - 15f, 164.5f - up, fx + 15f, 178.5f - up)
            fill.color = main; c.drawOval(r, fill)
            fill.color = withAlpha(INK, 56); c.drawOval(r, fill)
            outline.strokeWidth = 3.6f; outline.color = withAlpha(INK, 128); c.drawOval(r, outline)
        }
        // his hello: a stubby jelly arm pops out of his right side and waves, its root tucked
        // behind the body so it grows out of him
        val up = raise.coerceIn(0f, 1f)
        if (up > 0.01f) {
            val swing = wave ?: -40f
            val angle = 55f + ((swing * 0.6f - 10f) - 55f) * up
            val len = 6f + 22f * up
            c.save(); c.translate(160f, 104f); c.rotate(angle)
            val arm = RectF(-8f, -13f, len + 13f, 13f)
            fill.shader = null; fill.color = mix(light, main, 0.4f); c.drawRoundRect(arm, 13f, 13f, fill)
            outline.strokeWidth = 3.6f; outline.color = withAlpha(INK, 128); c.drawRoundRect(arm, 13f, 13f, outline)
            c.restore()
        }
        fill.color = Color.BLACK
        fill.shader = LinearGradient(0f, bx.top + bx.height() * 0.08f, 0f, bx.bottom, light, main, Shader.TileMode.CLAMP)
        c.drawPath(BODY, fill)
        fill.shader = LinearGradient(bx.left + bx.width() * 0.4f, 0f, bx.right, 0f, Color.argb(0, 58, 36, 99), Color.argb(41, 58, 36, 99), Shader.TileMode.CLAMP)
        c.drawPath(BODY, fill)
        c.save(); c.clipPath(BODY)
        rim.shader = LinearGradient(bx.left, 0f, bx.left + bx.width() * 0.35f, 0f, Color.argb(128, 255, 255, 255), Color.argb(0, 255, 255, 255), Shader.TileMode.CLAMP)
        c.drawPath(BODY, rim)
        fill.shader = LinearGradient(0f, bx.top + bx.height() * 0.72f, 0f, bx.bottom, Color.argb(0, 58, 36, 99), Color.argb(41, 58, 36, 99), Shader.TileMode.CLAMP)
        c.drawPath(BODY, fill)
        c.restore()
        c.save(); c.translate(72f, 65f); c.rotate(-24f); c.scale(1f, 11f / 20f)
        fill.shader = RadialGradient(0f, 0f, 20f, intArrayOf(Color.argb(230, 255, 246, 250), Color.argb(179, 255, 246, 250), Color.argb(0, 255, 246, 250)),
            floatArrayOf(0f, 0.72f, 1f), Shader.TileMode.CLAMP)
        c.drawCircle(0f, 0f, 20f, fill); fill.shader = null
        c.restore()
        outline.strokeWidth = 3.8f
        outline.color = main; c.drawPath(BODY, outline)
        outline.color = Color.BLACK
        outline.shader = LinearGradient(0f, bx.top, 0f, bx.bottom, intArrayOf(withAlpha(INK, 56), withAlpha(INK, 107), withAlpha(INK, 140)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        c.drawPath(BODY, outline); outline.shader = null

        drawHat(c, hat)

        // the face moves together, a little, as if he turns his head
        c.save()
        c.translate(pose.faceDx, pose.faceDy)
        val gaze = if (pose.gazeX != 0f || pose.gazeY != 0f) Pair(pose.gazeX, pose.gazeY) else null
        // [joy] melts any other face into the picture's happy one, as one soft blend so nothing snaps
        val j = if (face == Face.HAPPY) 1f else if (face == Face.RUB) 0f else joy.coerceIn(0f, 1f)
        val shut = if (face == Face.HAPPY) 1f else (j * 2f).coerceAtMost(1f) // how far the other face has squeezed away
        val beam = if (face == Face.HAPPY) 1f else ((j - 0.5f) * 2f).coerceIn(0f, 1f) // how far the picture's face has grown
        if (shut < 1f) {
            // the other moods, drawn for the old face and set where the picture's face is
            c.save(); c.scale(1f, 1f - shut, 100f, 96f)
            c.save(); c.translate(101.75f, 95.5f); c.scale(1.28f, 0.8f); c.translate(-100f, -110f)
            when (face) {
                Face.RUB -> { stroke(7f); c.drawPath(RUB_EYES, line) }
                Face.HAPPY -> Unit
                Face.SLEEPY -> { stroke(7f); c.drawPath(SLEEPY_EYES, line) }
                Face.LOOK, Face.CALM, Face.HUNGRY -> openEyes(c, look, blink, 0f, color, gaze = gaze)
                Face.FOCUSED -> openEyes(c, look, blink, 0.4f, color, gaze = gaze)
                Face.WORRIED -> { openEyes(c, look, blink, 0f, color, pupil = 6.8f, gaze = gaze); stroke(5f); c.drawPath(WORRIED_BROWS, line) }
            }
            // the mouth breathes a little wider and narrower
            c.save(); c.scale(pose.mouth, 1f + (pose.mouth - 1f) * 0.6f, 100f, 132f)
            when (face) {
                Face.RUB -> {
                    fill.color = INK; c.drawPath(OPEN_MOUTH, fill)
                    fill.color = Color.parseColor("#FF7A9C"); c.drawPath(TONGUE, fill)
                }
                Face.SLEEPY -> { fill.color = INK; c.drawOval(RectF(95f, 126f, 105f, 138f), fill) }
                Face.WORRIED -> { stroke(4.5f); c.drawPath(WOBBLY_MOUTH, line) }
                Face.FOCUSED -> { stroke(4.5f); c.drawPath(FLAT_MOUTH, line) }
                Face.HUNGRY -> {
                    fill.color = INK; c.drawOval(RectF(88f, 121f, 112f, 147f), fill)
                    fill.color = Color.parseColor("#FF7A9C"); c.drawOval(RectF(93f, 135f, 107f, 145f), fill)
                }
                else -> Unit
            }
            c.restore()
            if (face == Face.RUB) {
                fill.color = Color.argb(153, 255, 111, 145)
                c.drawOval(RectF(45f, 120f, 75f, 136f), fill); c.drawOval(RectF(125f, 120f, 155f, 136f), fill)
            }
            c.restore()
            c.restore()
            // the open-eyed faces keep the picture's smile
            if (face == Face.LOOK || face == Face.CALM) drawFace(c, MOUTH)
        }
        if (beam > 0f) {
            // the face in the picture, traced from it: two closed, happy arcs and a small smile
            c.save(); c.scale(1f, beam, 100f, 96f)
            drawFace(c, FACE)
            c.restore()
        }
        c.restore() // face
        c.restore()

        if (sparkleMillis != null) drawSparkles(c, sparkleMillis)
        c.restore()
    }

    /**
     * The open eyes: tall, dark ovals with one small glint up and to the left.
     * [blink] 1 = open, 0 = shut. [lid] 0..1 lowers the upper lids (a focused look). [pupil] 8 = full size.
     */
    private fun openEyes(c: Canvas, look: Pair<Float, Float>?, blink: Float, lid: Float, color: BlobColor, pupil: Float = 8f, gaze: Pair<Float, Float>? = null) {
        val open = blink.coerceIn(0f, 1f)
        if (open < 0.2f) { stroke(6f); c.drawPath(SHUT_EYES, line); return }
        val k = pupil / 8f
        for (ex in floatArrayOf(78f, 122f)) {
            var px = ex
            var py = 110f
            if (look != null) {
                val dx = look.first - ex
                val dy = look.second - 110f
                val d = max(hypot(dx, dy), 1f)
                val m = min(3.5f, d / 20f)
                px += dx / d * m
                py += dy / d * m * 1.2f
            } else if (gaze != null) {
                px += gaze.first
                py += gaze.second
            }
            val rx = 10.5f * k
            val ry = 15.5f * k * open
            val r = RectF(px - rx, py - ry, px + rx, py + ry)
            fill.color = INK; c.drawOval(r, fill)
            fill.color = Color.WHITE
            c.drawCircle(px - 3f * k, py - 6f * k * open, 3.6f * k, fill)
            if (lid > 0f) {
                // a soft, sleepy-focused lid in his body colour
                c.save()
                c.clipPath(Path().apply { addOval(RectF(r.left - 1f, r.top - 1f, r.right + 1f, r.bottom + 1f), Path.Direction.CW) })
                fill.color = color.main.toArgb()
                c.drawRect(r.left - 1f, r.top - 1f, r.right + 1f, r.top + r.height() * lid, fill)
                c.restore()
                stroke(5f); c.drawLine(r.left + 1f, r.top + r.height() * lid, r.right - 1f, r.top + r.height() * lid, line)
            }
        }
    }

    /** A still picture with room around Mochi for his sparkles; transparent everywhere else. */
    fun bitmap(px: Int, color: BlobColor, hat: BlobHat, face: Face = Face.HAPPY, sparkleMillis: Long? = null, shadow: Boolean = true): Bitmap {
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val size = px * 0.7f
        c.translate((px - size) / 2f, px * 0.28f)
        draw(c, size, color, hat, face, sparkleMillis = sparkleMillis, shadow = shadow)
        return bmp
    }

    private fun drawHat(c: Canvas, hat: BlobHat) {
        when (hat) {
            BlobHat.BERET -> {
                fill.color = PLUM
                c.save(); c.rotate(-10f, 100f, 34f); c.drawOval(RectF(54f, 21f, 146f, 47f), fill); c.restore()
                c.drawCircle(100f, 20f, 7f, fill)
            }
            BlobHat.FLOWERS -> {
                // a flower crown: a vine over the head, leaves peeking out, five little flowers
                line.strokeWidth = 3.4f; line.color = LEAF_EDGE; c.drawPath(VINE, line)
                for (l in LEAVES) {
                    c.save(); c.rotate(l[2], l[0], l[1])
                    val r = RectF(l[0] - 7.2f, l[1] - 3.3f, l[0] + 7.2f, l[1] + 3.3f)
                    fill.color = LEAF; c.drawOval(r, fill)
                    line.strokeWidth = 1.2f; line.color = LEAF_EDGE; c.drawOval(r, line)
                    c.restore()
                }
                for (f in CROWN_FLOWERS) {
                    for (i in 0 until 5) {
                        val px = f.petals[i * 2]; val py = f.petals[i * 2 + 1]
                        fill.color = f.petal; c.drawCircle(px, py, f.r, fill)
                        line.strokeWidth = 1.3f; line.color = f.edge; c.drawCircle(px, py, f.r, line)
                    }
                    fill.color = f.centre; c.drawCircle(f.x, f.y, f.r * 0.62f, fill)
                    fill.color = Color.argb(179, 255, 255, 255); c.drawCircle(f.x - f.r * 0.18f, f.y - f.r * 0.2f, f.r * 0.2f, fill)
                }
            }
            BlobHat.PHONES -> {
                line.strokeWidth = 9f; line.color = PLUM; c.drawPath(PHONES_BAND, line)
                fill.color = Color.parseColor("#F06FA8")
                c.drawRoundRect(RectF(12f, 84f, 36f, 124f), 11f, 11f, fill); c.drawRoundRect(RectF(164f, 84f, 188f, 124f), 11f, 11f, fill)
            }
            BlobHat.CROWN -> {
                fill.color = Color.BLACK
                fill.shader = LinearGradient(0f, 8f, 0f, 46f, Color.parseColor("#FFE58A"), Color.parseColor("#F5B82E"), Shader.TileMode.CLAMP)
                c.drawPath(CROWN, fill); fill.shader = null
                line.strokeWidth = 3f; line.color = Color.parseColor("#C98A12"); c.drawPath(CROWN, line)
                fill.color = Color.parseColor("#F06FA8"); c.drawCircle(100f, 30f, 4f, fill)
            }
            BlobHat.NONE -> Unit
        }
    }

    /** Sparkles burst and hearts float up around Mochi, as in the house. In 200-unit space. */
    private fun drawSparkles(c: Canvas, now: Long) {
        val cx = 100f
        val cy = 95f
        val k = 200f / 130f
        for (s in SPARKLES) {
            val t = ((now + 1100 - s.delay) % 1100) / 1100f
            val scale = when {
                t < 0.3f -> t / 0.3f * 1.2f
                t < 0.7f -> 1.2f - (t - 0.3f) / 0.4f * 0.3f
                else -> 0.9f * (1f - (t - 0.7f) / 0.3f)
            }
            if (scale <= 0f) continue
            val sz = s.size * k * scale
            c.save()
            c.translate(cx + s.dx * k, cy + s.dy * k)
            if (t > 0.7f) c.rotate((t - 0.7f) / 0.3f * 60f)
            c.scale(sz / 20f, sz / 20f)
            c.translate(-10f, -10f)
            fill.color = s.color
            c.drawPath(STAR, fill)
            c.restore()
        }
        for (h in HEARTS) {
            val t = ((now + 1600 - h.delay) % 1600) / 1600f
            val alpha = if (t < 0.2f) t / 0.2f else 1f - (t - 0.2f) / 0.8f
            val sc = (0.6f + 0.5f * t) * 18f / 24f * k
            c.save()
            c.translate(cx + h.dx * k, cy + (h.dy - 36f * t) * k)
            c.scale(sc, sc)
            fill.color = Color.argb((alpha * 255).toInt().coerceIn(0, 255), 240, 111, 168)
            c.drawPath(HEART, fill)
            c.restore()
        }
    }

    /** The picture's eyes and smile are filled shapes with a faint light rim. */
    private fun drawFace(c: Canvas, path: Path) {
        outline.strokeWidth = 2.2f; outline.color = Color.argb(128, 255, 244, 250); c.drawPath(path, outline)
        fill.color = FACE_INK; c.drawPath(path, fill)
    }

    private fun stroke(width: Float) {
        line.strokeWidth = width
        line.color = INK
    }

    private class Flower(val x: Float, val y: Float, val r: Float, petal: String, edge: String, centre: String, val petals: FloatArray) {
        val petal = Color.parseColor(petal)
        val edge = Color.parseColor(edge)
        val centre = Color.parseColor(centre)
    }
    private val LEAF = Color.parseColor("#7FD3A6")
    private val LEAF_EDGE = Color.parseColor("#4FA872")
    private val VINE by lazy { p("M50 58Q100 14 150 58") }
    /** x, y and turn of each leaf (same numbers as the house's SVG, from design/house/crown.py). */
    private val LEAVES = listOf(
        floatArrayOf(48.9f, 60.9f, -40.2f),
        floatArrayOf(67.7f, 35.6f, 63.4f),
        floatArrayOf(89.0f, 27.9f, 80.5f),
        floatArrayOf(111.0f, 27.9f, 99.5f),
        floatArrayOf(132.3f, 35.6f, 116.6f),
        floatArrayOf(151.1f, 60.9f, 40.2f),
    )
    private val CROWN_FLOWERS = listOf(
        Flower(62.0f, 46.2f, 5.0f, "#FFD66B", "#E8A93A", "#F08A3C", floatArrayOf(62.8f, 40.9f, 67.3f, 45.3f, 64.5f, 51.0f, 58.2f, 50.1f, 57.1f, 43.8f)),
        Flower(81.0f, 36.7f, 5.6f, "#FFFFFF", "#F2B8CC", "#FFC93D", floatArrayOf(80.0f, 30.8f, 86.3f, 33.9f, 85.3f, 40.8f, 78.4f, 42.1f, 75.1f, 35.8f)),
        Flower(100.0f, 33.5f, 7.0f, "#FF8FB1", "#E8668F", "#FFD66B", floatArrayOf(100.0f, 25.9f, 107.2f, 31.2f, 104.5f, 39.6f, 95.5f, 39.6f, 92.8f, 31.2f)),
        Flower(119.0f, 36.7f, 5.6f, "#FFFFFF", "#F2B8CC", "#FFC93D", floatArrayOf(120.5f, 30.9f, 125.0f, 36.3f, 121.2f, 42.2f, 114.4f, 40.5f, 113.9f, 33.5f)),
        Flower(138.0f, 46.2f, 5.0f, "#FFD66B", "#E8A93A", "#F08A3C", floatArrayOf(137.4f, 40.8f, 142.9f, 44.0f, 141.6f, 50.2f, 135.3f, 50.9f, 132.7f, 45.1f)),
    )

    private class Spark(val dx: Float, val dy: Float, val size: Float, val delay: Long, val color: Int)
    private class Heart(val dx: Float, val dy: Float, val delay: Long)

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeJoin = Paint.Join.ROUND }
    private val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 12f }
    private fun withAlpha(c: Int, a: Int) = (c and 0x00FFFFFF) or (a shl 24)
    private val INK = Color.parseColor("#1E1230")
    private val PLUM = Color.parseColor("#5B4BD6")

    private fun p(d: String): Path = PathParser.createPathFromPathData(d)
    /** The jelly dome: wide and puffy, standing on y = 178 (the feet line the physics anchors to). */
    private fun mix(a: Int, b: Int, t: Float): Int = Color.rgb(
        (Color.red(a) + (Color.red(b) - Color.red(a)) * t).toInt(),
        (Color.green(a) + (Color.green(b) - Color.green(a)) * t).toInt(),
        (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t).toInt(),
    )
    private val BODY_BOX = RectF(11.5f, 45.5f, 188.5f, 174f)
    private val BODY = p("M100.0 45.5C107.3 45.5 115.7 46.8 122.0 48.5C128.3 50.2 133.0 52.8 138.0 56.0C143.0 59.2 148.0 63.7 152.0 68.0C156.0 72.3 159.2 77.2 162.0 82.0C164.8 86.8 167.0 92.0 169.0 97.0C171.0 102.0 172.2 107.2 174.0 112.0C175.8 116.8 178.0 121.7 180.0 126.0C182.0 130.3 184.6 134.3 186.0 138.0C187.4 141.7 188.4 144.8 188.5 148.0C188.6 151.2 188.2 154.1 186.5 157.0C184.8 159.9 182.1 163.2 178.0 165.5C173.9 167.8 168.7 169.7 162.0 171.0C155.3 172.3 148.3 173.0 138.0 173.5C127.7 174.0 112.7 174.0 100.0 174.0C87.3 174.0 72.3 174.0 62.0 173.5C51.7 173.0 44.7 172.3 38.0 171.0C31.3 169.7 26.1 167.8 22.0 165.5C17.9 163.2 15.2 159.9 13.5 157.0C11.8 154.1 11.4 151.2 11.5 148.0C11.6 144.8 12.6 141.7 14.0 138.0C15.4 134.3 18.0 130.3 20.0 126.0C22.0 121.7 24.2 116.8 26.0 112.0C27.8 107.2 29.0 102.0 31.0 97.0C33.0 92.0 35.2 86.8 38.0 82.0C40.8 77.2 44.0 72.3 48.0 68.0C52.0 63.7 57.0 59.2 62.0 56.0C67.0 52.8 71.7 50.2 78.0 48.5C84.3 46.8 92.7 45.5 100.0 45.5Z")
    /** The eyes and smile, traced from the owner's picture (filled shapes, in Mochi's units). */
    private val FACE = p("M86.59 97.56L86.51 97.12L85.93 95.80L83.91 92.50L82.54 90.83L81.14 89.42L79.02 87.88L77.57 87.09L76.47 86.74L74.05 86.38L72.86 86.38L70.84 86.69L69.21 87.26L67.58 88.14L65.82 89.60L64.01 91.71L62.30 94.17L60.36 98.09L60.23 98.58L60.23 99.28L60.36 99.68L60.76 100.25L61.15 100.64L61.73 101.00L62.34 101.17L62.91 101.17L64.01 100.91L64.94 100.16L65.25 99.68L65.77 98.36L66.52 96.99L67.40 95.76L68.77 94.09L69.34 93.51L71.80 92.02L72.73 91.71L73.48 91.58L74.49 91.67L76.12 92.15L76.69 92.41L77.44 92.94L78.98 94.53L80.43 96.51L81.62 98.49L82.24 99.10L83.20 99.68L83.69 99.81L84.39 99.81L84.92 99.72L85.40 99.50L85.80 99.24L86.29 98.71L86.51 98.18ZM112.47 98.88L112.12 98.05L111.51 97.48L110.76 97.08L110.27 96.99L109.79 97.04L109.04 97.34L108.34 97.92L107.63 98.80L106.66 99.72L105.12 100.51L102.79 101.04L99.75 101.04L98.65 100.86L97.11 100.34L95.70 99.37L94.43 98.00L93.81 97.48L93.11 97.12L92.32 97.08L91.57 97.34L90.73 98.05L90.33 98.97L90.33 99.81L90.47 100.34L90.73 100.86L91.35 101.75L92.18 102.58L93.42 103.51L95.31 104.52L96.72 105.00L98.70 105.40L100.11 105.53L102.26 105.57L104.73 105.31L106.00 105.00L107.24 104.56L108.86 103.77L109.66 103.29L110.76 102.32L112.17 100.56L112.47 99.72ZM116.43 97.17L116.48 97.74L116.70 98.31L116.96 98.66L117.58 99.19L118.28 99.46L118.99 99.46L120.04 99.15L120.62 98.80L121.19 98.18L121.67 97.30L122.82 95.63L124.18 93.95L125.19 92.99L126.47 92.11L127.97 91.45L128.76 91.27L129.60 91.27L130.74 91.53L131.84 92.06L133.07 92.85L134.57 94.35L135.67 95.80L136.77 97.56L137.17 98.49L137.69 99.37L138.53 100.07L139.28 100.42L139.81 100.56L140.33 100.60L140.95 100.47L141.57 100.12L141.96 99.76L142.27 99.37L142.54 98.66L142.54 98.00L142.23 97.08L140.95 94.44L140.38 93.47L138.84 91.27L136.90 89.25L135.36 88.06L133.12 86.74L131.66 86.30L129.46 85.99L128.41 86.03L127.44 86.25L126.51 86.34L125.33 86.65L124.05 87.22L122.46 88.28L120.88 89.77L119.38 91.58L118.02 93.69L116.92 95.63L116.61 96.33Z")
    private val MOUTH = p("M112.47 98.88L112.12 98.05L111.51 97.48L110.76 97.08L110.27 96.99L109.79 97.04L109.04 97.34L108.34 97.92L107.63 98.80L106.66 99.72L105.12 100.51L102.79 101.04L99.75 101.04L98.65 100.86L97.11 100.34L95.70 99.37L94.43 98.00L93.81 97.48L93.11 97.12L92.32 97.08L91.57 97.34L90.73 98.05L90.33 98.97L90.33 99.81L90.47 100.34L90.73 100.86L91.35 101.75L92.18 102.58L93.42 103.51L95.31 104.52L96.72 105.00L98.70 105.40L100.11 105.53L102.26 105.57L104.73 105.31L106.00 105.00L107.24 104.56L108.86 103.77L109.66 103.29L110.76 102.32L112.17 100.56L112.47 99.72Z")
    private val FACE_INK = Color.parseColor("#271D37")
    private val SLEEPY_EYES = p("M68 104Q80 117 92 104M108 104Q120 117 132 104")
    private val SHUT_EYES = p("M66 110Q80 116 94 110M106 110Q120 116 134 110")
    private val WORRIED_BROWS = p("M64 80L88 72M136 80L112 72")
    private val WOBBLY_MOUTH = p("M88 136Q94 130 100 134Q106 138 112 132")
    private val FLAT_MOUTH = p("M91 131Q100 135 109 131")
    private val RUB_EYES = p("M70 98L88 107L70 116M130 98L112 107L130 116")
    private val OPEN_MOUTH = p("M89 124H111Q110 143 100 143Q90 143 89 124Z")
    private val TONGUE = p("M93 137Q100 132 107 137Q104 142 100 142Q96 142 93 137Z")
    private val PHONES_BAND = p("M28 100Q28 30 100 30Q172 30 172 100")
    private val CROWN = p("M70 46L74 14L88 30L100 8L112 30L126 14L130 46Z")
    private val STAR = p("M10 0l2.6 7.4L20 10l-7.4 2.6L10 20l-2.6-7.4L0 10l7.4-2.6z")
    private val HEART = p("M12 7c-3-6-12-3-8 4l8 8 8-8c4-7-5-10-8-4z").apply { transform(Matrix().apply { setTranslate(-12f, -12f) }) }

    private val GOLD = Color.parseColor("#FFD45E")
    private val PINK = Color.parseColor("#FF9EC4")
    private val SPARKLES = listOf(
        Spark(-62f, -40f, 16f, 0, GOLD), Spark(54f, -52f, 13f, 350, Color.WHITE), Spark(66f, 4f, 18f, 700, GOLD),
        Spark(-70f, 14f, 12f, 350, PINK), Spark(-30f, -70f, 11f, 700, Color.WHITE), Spark(24f, -78f, 15f, 0, PINK),
        Spark(48f, 40f, 11f, 350, Color.WHITE),
    )
    private val HEARTS = listOf(Heart(-26f, -60f, 0), Heart(10f, -74f, 550), Heart(40f, -58f, 1100))
}
