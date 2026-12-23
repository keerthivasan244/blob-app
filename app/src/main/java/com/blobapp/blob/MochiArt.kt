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
     * Draws Mochi in a [size] x [size] box at the canvas origin.
     * [look] is a point in the box's own 0..200 units for the eyes to follow (with [Face.LOOK]).
     * [sparkleMillis] is the time for the sparkle and heart animation, or null for none.
     * [lean] tips the top of his body sideways (design units), [stretch] makes him taller (>1) or squashed (<1).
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
        c.concat(Matrix().apply {
            setValues(floatArrayOf(sx, -lean / 144f, 100f - sx * 100f + lean / 144f * 178f, 0f, sy, 178f - sy * 178f, 0f, 0f, 1f))
        })

        // The same jelly as the house's SVG: a soft radial body colour, lightest up and to the left,
        // a deep shade pooling at the bottom, a faint light rim round the lower edge and a glassy shine.
        // Each part gets its own gradient, so the colour you pick reads the same everywhere.
        fun shade(r: RectF) = RadialGradient(
            r.left + r.width() * 0.36f, r.top + r.height() * 0.26f, 0.78f * (r.width() + r.height()) / 2f,
            intArrayOf(color.light.toArgb(), withAlpha(color.main.toArgb(), 235), color.main.toArgb()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP,
        )
        fun deep(r: RectF) = LinearGradient(
            0f, r.top, 0f, r.bottom, intArrayOf(Color.argb(0, 42, 28, 107), Color.argb(0, 42, 28, 107), Color.argb(97, 42, 28, 107)),
            floatArrayOf(0f, 0.4f, 1f), Shader.TileMode.CLAMP,
        )
        fun paint(path: Path, r: RectF) {
            fill.color = Color.BLACK
            fill.shader = shade(r); c.drawPath(path, fill)
            fill.shader = deep(r); c.drawPath(path, fill)
            fill.shader = null
        }

        // the two soft nubs at his sides, then the dome over them
        for (n in NUBS) { paint(n.first, n.second); c.drawPath(n.first, edge) }
        paint(BODY, BODY_BOX)
        c.save(); c.clipPath(BODY)
        rim.shader = LinearGradient(
            BODY_BOX.left + BODY_BOX.width() * 0.2f, BODY_BOX.top + BODY_BOX.height() * 0.2f,
            BODY_BOX.left + BODY_BOX.width() * 0.85f, BODY_BOX.bottom,
            intArrayOf(Color.argb(0, 255, 255, 255), Color.argb(0, 255, 255, 255), Color.argb(82, 255, 255, 255)),
            floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP,
        )
        c.drawPath(BODY, rim)
        c.restore()
        c.drawPath(BODY, edge)
        // the glassy shine: a broad soft sheen, a crisp streak and a little glint
        c.save(); c.translate(68f, 76f); c.rotate(-35f); c.scale(1f, 20f / 34f)
        fill.shader = RadialGradient(0f, 0f, 34f, Color.argb(133, 255, 255, 255), Color.argb(0, 255, 255, 255), Shader.TileMode.CLAMP)
        c.drawCircle(0f, 0f, 34f, fill); fill.shader = null
        c.restore()
        line.strokeWidth = 7f; line.color = Color.argb(217, 255, 255, 255); c.drawPath(SHINE, line)
        fill.color = Color.argb(204, 255, 255, 255); c.drawCircle(95f, 50f, 3.5f, fill)

        drawHat(c, hat)

        when (face) {
            Face.RUB -> { stroke(7f); c.drawPath(RUB_EYES, line) }
            Face.HAPPY -> { stroke(7f); c.drawPath(HAPPY_EYES, line) }
            Face.SLEEPY -> { stroke(7f); c.drawPath(SLEEPY_EYES, line) }
            Face.LOOK, Face.CALM, Face.HUNGRY -> openEyes(c, look, blink, 0f, color)
            Face.FOCUSED -> openEyes(c, look, blink, 0.4f, color)
            Face.WORRIED -> { openEyes(c, look, blink, 0f, color, pupil = 6.8f); stroke(5f); c.drawPath(WORRIED_BROWS, line) }
        }
        val blush = if (face == Face.WORRIED) 36 else 56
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
            Face.HAPPY -> { stroke(5f); c.drawPath(CAT_MOUTH, line) }
            else -> { stroke(4.5f); c.drawPath(SMILE, line) }
        }
        if (face == Face.RUB) {
            fill.color = Color.argb(153, 255, 111, 145)
            c.drawOval(RectF(45f, 120f, 75f, 136f), fill); c.drawOval(RectF(125f, 120f, 155f, 136f), fill)
        } else {
            fill.color = Color.argb(blush, 255, 126, 157)
            c.drawOval(RectF(50f, 119.5f, 74f, 132.5f), fill); c.drawOval(RectF(126f, 119.5f, 150f, 132.5f), fill)
        }
        c.restore()

        if (sparkleMillis != null) drawSparkles(c, sparkleMillis)
        c.restore()
    }

    /**
     * The open eyes: tall, dark ovals with one small glint up and to the left.
     * [blink] 1 = open, 0 = shut. [lid] 0..1 lowers the upper lids (a focused look). [pupil] 8 = full size.
     */
    private fun openEyes(c: Canvas, look: Pair<Float, Float>?, blink: Float, lid: Float, color: BlobColor, pupil: Float = 8f) {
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
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.5f; color = Color.argb(36, 42, 28, 107) }
    private val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 7f }
    private fun withAlpha(c: Int, a: Int) = (c and 0x00FFFFFF) or (a shl 24)
    private val INK = Color.parseColor("#1F1B4D")
    private val PLUM = Color.parseColor("#5B4BD6")

    private fun p(d: String): Path = PathParser.createPathFromPathData(d)
    /** The jelly dome: wide and puffy, standing on y = 178 (the feet line the physics anchors to). */
    private val BODY_BOX = RectF(18f, 42f, 182f, 178f)
    private val BODY = p("M100 42C158 42 183 92 182 136C181 168 166 178 100 178C34 178 19 168 18 136C17 92 42 42 100 42Z")
    private val NUBS = listOf(26f, 174f).map { x ->
        Path().apply { addCircle(x, 156f, 18f, Path.Direction.CW) } to RectF(x - 18f, 138f, x + 18f, 174f)
    }
    private val SHINE = p("M50 92Q56 64 82 54")
    private val HAPPY_EYES = p("M68 112Q80 96 92 112M108 112Q120 96 132 112")
    private val SLEEPY_EYES = p("M68 104Q80 117 92 104M108 104Q120 117 132 104")
    private val SHUT_EYES = p("M66 110Q80 116 94 110M106 110Q120 116 134 110")
    private val WORRIED_BROWS = p("M64 80L88 72M136 80L112 72")
    private val WOBBLY_MOUTH = p("M88 136Q94 130 100 134Q106 138 112 132")
    private val FLAT_MOUTH = p("M91 131Q100 135 109 131")
    private val RUB_EYES = p("M70 98L88 107L70 116M130 98L112 107L130 116")
    private val SMILE = p("M92 129Q100 136 108 129")
    private val CAT_MOUTH = p("M92 128Q96 134 100 129Q104 134 108 128")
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
