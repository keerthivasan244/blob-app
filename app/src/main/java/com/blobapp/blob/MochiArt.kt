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
     * drifted to (as if turning his head), where the pupils look, how far each arm is lifted (degrees),
     * how high each foot is, how wide the mouth is, and how squeezed happy eyes are.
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
            fill.color = Color.argb(41, 31, 27, 77)
            c.drawOval(RectF(34f, 172f, 166f, 194f), fill)
        }
        // soft-body lean and stretch, anchored at the feet
        c.save()
        val sy = stretch
        val sx = 1f / kotlin.math.sqrt(sy)
        c.concat(Matrix().apply {
            setValues(floatArrayOf(sx, -lean / 144f, 100f - sx * 100f + lean / 144f * 178f, 0f, sy, 178f - sy * 178f, 0f, 0f, 1f))
        })

        // The same shading as the house's SVG: each part gets its own soft gradient, lightest a third of
        // the way in from its top-left and reaching the full colour at its edge, so the colour you pick
        // reads the same here, in the house, in the widget and on the swatches.
        fun shade(r: RectF) = RadialGradient(
            r.left + r.width() * 0.35f, r.top + r.height() * 0.30f, 0.8f * (r.width() + r.height()) / 2f,
            color.light.toArgb(), color.main.toArgb(), Shader.TileMode.CLAMP,
        )
        fun part(r: RectF, draw: () -> Unit) { fill.color = Color.BLACK; fill.shader = shade(r); draw(); fill.shader = null }

        for (cx in floatArrayOf(72f, 128f)) {
            val up = if (cx < 100f) pose.footL else pose.footR
            val r = RectF(cx - 17f, 168f - up, cx + 17f, 184f - up)
            part(r) { c.drawOval(r, fill) }; c.drawOval(r, edge)
        }
        for ((cx, rot) in listOf(30f to -30f, 170f to 30f)) {
            if (raise > 0f && cx > 100f) {
                // the right arm, part way (by [raise]) from resting to raised and swinging by [wave] degrees.
                // Every part of the pose blends, so lifting and lowering it is one smooth movement.
                val a = Math.toRadians(wave?.toDouble() ?: -40.0)
                val ux = 18f; val uy = -4f // the raised hand's centre, from the shoulder (160, 116)
                val hx = 160f + (ux * kotlin.math.cos(a) - uy * kotlin.math.sin(a)).toFloat()
                val hy = 116f + (ux * kotlin.math.sin(a) + uy * kotlin.math.cos(a)).toFloat()
                val k = raise.coerceIn(0f, 1f)
                val ccx = 170f + (hx - 170f) * k
                val ccy = 132f + (hy - 132f) * k
                val ang = 30f + ((wave ?: -40f) - 30f) * k
                val rx = 12f + 3f * k
                val ry = 8f + 2f * k
                c.save()
                c.rotate(-pose.armR * (1f - k), 158f, 126f) // the idle sway, fading out as the arm lifts
                c.rotate(ang, ccx, ccy)
                val r = RectF(ccx - rx, ccy - ry, ccx + rx, ccy + ry)
                part(r) { c.drawOval(r, fill) }; c.drawOval(r, edge)
                c.restore()
                continue
            }
            c.save()
            // the arm hangs from the shoulder: lifting it turns it about there
            if (cx < 100f) c.rotate(pose.armL, 42f, 126f) else c.rotate(-pose.armR, 158f, 126f)
            c.rotate(rot, cx, 132f)
            val r = RectF(cx - 12f, 124f, cx + 12f, 140f)
            part(r) { c.drawOval(r, fill) }; c.drawOval(r, edge)
            c.restore()
        }
        part(BODY_BOX) { c.drawPath(SPROUT, fill) }
        c.drawPath(SPROUT, edge)

        // the soft shine, as in the house
        c.save(); c.translate(-pose.faceDx * 0.35f, -pose.faceDy * 0.35f); c.rotate(25f, 128f, 62f)
        fill.color = Color.argb(128, 255, 255, 255); c.drawOval(RectF(113f, 54f, 143f, 70f), fill)
        c.restore()

        drawHat(c, hat)

        // the face moves together, a little, as if he turns his head
        c.save()
        c.translate(pose.faceDx, pose.faceDy)
        val gaze = if (pose.gazeX != 0f || pose.gazeY != 0f) Pair(pose.gazeX, pose.gazeY) else null
        // [joy] melts his usual face into a beaming one: the eyes squeeze into happy curves and the
        // mouth opens into a big smile, all as one soft blend so nothing snaps
        val j = if (face == Face.HAPPY || face == Face.RUB) 0f else joy.coerceIn(0f, 1f)
        val shut = (j * 2f).coerceAtMost(1f) // how far the usual eyes have squeezed shut
        val beam = ((j - 0.5f) * 2f).coerceIn(0f, 1f) // how far the happy curves have grown
        val oldFace = shut < 1f
        if (oldFace) {
        c.save(); c.scale(1f, 1f - shut, 100f, 96f)
        when (face) {
            Face.RUB -> { stroke(5f); c.drawPath(RUB_EYES, line) }
            Face.HAPPY -> {
                stroke(5f)
                c.save(); c.scale(1f, 1f - 0.55f * pose.squint, 100f, 94f)
                c.drawPath(HAPPY_EYES, line)
                c.restore()
            }
            Face.SLEEPY -> { stroke(5f); c.drawPath(SLEEPY_EYES, line) }
            Face.LOOK, Face.CALM, Face.HUNGRY -> openEyes(c, look, blink, 0f, color, gaze = gaze)
            Face.FOCUSED -> openEyes(c, look, blink, 0.38f, color, gaze = gaze)
            Face.WORRIED -> { openEyes(c, look, blink, 0f, color, pupil = 7f, gaze = gaze); stroke(4f); c.drawPath(WORRIED_BROWS, line) }
        }
        c.restore()
        }
        if (beam > 0f) {
            c.save(); c.scale(1f, beam * (1f - 0.3f * pose.squint), 100f, 94f)
            stroke(5f); c.drawPath(HAPPY_EYES, line)
            c.restore()
        }
        // the mouth breathes a little wider and narrower
        c.save(); c.scale(pose.mouth, 1f + (pose.mouth - 1f) * 0.6f, 100f, 127f)
        val blush = ((if (face == Face.WORRIED) 70 else 128) + (210 - 128) * j).toInt()
        if (oldFace) {
        c.save(); c.scale(1f, 1f - shut, 100f, 127f)
        when (face) {
            Face.RUB -> {
                fill.color = INK; c.drawPath(OPEN_MOUTH, fill)
                fill.color = Color.parseColor("#FF7A9C"); c.drawPath(TONGUE, fill)
            }
            Face.SLEEPY -> { fill.color = INK; c.drawOval(RectF(93f, 122f, 107f, 136f), fill) }
            Face.WORRIED -> { stroke(4.5f); c.drawPath(WOBBLY_MOUTH, line) }
            Face.FOCUSED -> { stroke(4.5f); c.drawPath(FLAT_MOUTH, line) }
            Face.HUNGRY -> {
                fill.color = INK; c.drawOval(RectF(86f, 116f, 114f, 146f), fill)
                fill.color = Color.parseColor("#FF7A9C"); c.drawOval(RectF(92f, 132f, 108f, 144f), fill)
            }
            Face.HAPPY -> { stroke(4.5f); c.drawPath(CAT_MOUTH, line) }
            else -> { stroke(4.5f); c.drawPath(SMILE, line) }
        }
        c.restore()
        }
        if (beam > 0f) {
            // the big open smile grows out of the little one
            c.save(); c.scale(0.7f + 0.4f * beam, 1.15f * beam, 100f, 121f)
            fill.color = INK; c.drawPath(OPEN_MOUTH, fill)
            fill.color = Color.parseColor("#FF7A9C"); c.drawPath(TONGUE, fill)
            c.restore()
        }
        c.restore()
        if (face == Face.RUB) {
            fill.color = Color.argb(204, 255, 111, 145)
            c.drawOval(RectF(42f, 109f, 74f, 127f), fill); c.drawOval(RectF(126f, 109f, 158f, 127f), fill)
        } else {
            fill.color = Color.argb(blush, 255, 126, 157)
            c.drawOval(RectF(46f, 110f, 74f, 126f), fill); c.drawOval(RectF(126f, 110f, 154f, 126f), fill)
        }
        c.restore() // face
        c.restore()

        if (sparkleMillis != null) drawSparkles(c, sparkleMillis)
        c.restore()
    }

    /**
     * The open eyes from the house: big, dark and glossy.
     * [blink] 1 = open, 0 = shut. [lid] 0..1 lowers the upper lids (a focused look). [pupil] 8 = full size.
     */
    private fun openEyes(c: Canvas, look: Pair<Float, Float>?, blink: Float, lid: Float, color: BlobColor, pupil: Float = 8f, gaze: Pair<Float, Float>? = null) {
        val open = blink.coerceIn(0f, 1f)
        if (open < 0.2f) { stroke(5f); c.drawPath(SHUT_EYES, line); return }
        // big, glossy dark eyes with a large sparkle up top and a little one below (as in the house)
        val k = pupil / 8f
        for (ex in floatArrayOf(78f, 122f)) {
            var px = ex
            var py = 96f
            if (look != null) {
                val dx = look.first - ex
                val dy = look.second - 96f
                val d = max(hypot(dx, dy), 1f)
                val m = min(3.5f, d / 20f)
                px += dx / d * m
                py += dy / d * m * 1.2f
            } else if (gaze != null) {
                px += gaze.first
                py += gaze.second
            }
            val rx = 13f * k
            val ry = 13f * k * open
            val r = RectF(px - rx, py - ry, px + rx, py + ry)
            fill.color = INK; c.drawOval(r, fill)
            fill.color = Color.WHITE
            c.drawCircle(px + 4f * k, py - 4.5f * k * open, 5f * k, fill)
            c.drawCircle(px - 4.5f * k, py + 5f * k * open, 2.2f * k, fill)
            if (lid > 0f) {
                // a soft, sleepy-focused lid in his body colour
                c.save()
                c.clipPath(Path().apply { addOval(RectF(r.left - 1f, r.top - 1f, r.right + 1f, r.bottom + 1f), Path.Direction.CW) })
                fill.color = color.main.toArgb()
                c.drawRect(r.left - 1f, r.top - 1f, r.right + 1f, r.top + r.height() * lid, fill)
                c.restore()
                stroke(4f); c.drawLine(r.left + 1f, r.top + r.height() * lid, r.right - 1f, r.top + r.height() * lid, line)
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
                c.drawRoundRect(RectF(30f, 80f, 52f, 118f), 10f, 10f, fill); c.drawRoundRect(RectF(148f, 80f, 170f, 118f), 10f, 10f, fill)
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
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = Color.argb(46, 59, 42, 107) }
    private val INK = Color.parseColor("#1F1B4D")
    private val PLUM = Color.parseColor("#5B4BD6")

    private fun p(d: String): Path = PathParser.createPathFromPathData(d)
    private val BODY_BOX = RectF(26f, 34f, 174f, 178f)
    private val SPROUT = p("M100 34C136 34 156 60 158 92C160 116 176 130 174 152C172 172 146 178 100 178C54 178 28 172 26 152C24 130 40 116 42 92C44 60 64 34 100 34Z")
    private val HAPPY_EYES = p("M66 100Q78 82 90 100M110 100Q122 82 134 100")
    private val SLEEPY_EYES = p("M66 96Q78 106 90 96M110 96Q122 106 134 96")
    private val SHUT_EYES = p("M64 96Q78 102 92 96M108 96Q122 102 136 96")
    private val WORRIED_BROWS = p("M62 70L88 60M138 70L112 60")
    private val WOBBLY_MOUTH = p("M84 132Q92 124 100 130Q108 136 116 128")
    private val FLAT_MOUTH = p("M88 128Q100 134 112 128")
    private val RUB_EYES = p("M68 88L86 97L68 106M132 88L114 97L132 106")
    private val SMILE = p("M91 125Q100 133 109 125")
    private val CAT_MOUTH = p("M88 124Q94 132 100 125Q106 132 112 124")
    private val OPEN_MOUTH = p("M90 121H110Q108 137 100 137Q92 137 90 121Z")
    private val TONGUE = p("M94 132Q100 128 106 132Q103 136 100 136Q97 136 94 132Z")
    private val PHONES_BAND = p("M44 94Q44 28 100 28Q156 28 156 94")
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
