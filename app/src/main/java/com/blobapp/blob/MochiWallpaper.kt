package com.blobapp.blob

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.PathParser
import java.io.File
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin

/**
 * Mochi on the home screen, as a live wallpaper: just Mochi, standing on your own photo.
 * Rub him for a moment and he wiggles, blushes and sparkles. Press and hold anywhere empty on
 * the home screen and his eyes follow your finger. Draws only while the home screen is showing.
 */
class MochiWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = MochiEngine()

    private inner class MochiEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var width = 0
        private var height = 0
        private var background: Bitmap? = null
        private var backgroundStamp = 0L
        private var look: Pair<Float, Float>? = null
        private var downAt: Pair<Float, Float>? = null
        private var rubbedUntil = 0L
        private val rub = RubTracker()
        private val drawer = MochiDrawer()

        private val frame = object : Runnable {
            override fun run() {
                draw()
                if (visible) handler.postDelayed(this, 40)
            }
        }
        private val startLook = Runnable { downAt?.let { look = it } }

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            handler.removeCallbacks(frame)
            if (visible) {
                drawer.load(applicationContext)
                handler.post(frame)
            } else {
                look = null
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            this.width = width
            this.height = height
            background = null
            draw()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(frame)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            handler.removeCallbacksAndMessages(null)
            super.onDestroy()
        }

        // Launchers pass on touches that land on empty parts of the home screen.
        override fun onTouchEvent(event: MotionEvent) {
            val x = event.x
            val y = event.y
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    if (drawer.hit(x, y)) {
                        rub.start(x, y)
                    } else {
                        downAt = x to y
                        handler.postDelayed(startLook, 160)
                    }
                }
                MotionEvent.ACTION_MOVE -> {
                    if (rub.active) {
                        if (rub.move(x, y, drawer.unit)) {
                            rubbedUntil = SystemClock.uptimeMillis() + 2600
                            buzz()
                        }
                    } else {
                        downAt = x to y
                        if (look != null) look = x to y
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    rub.active = false
                    handler.removeCallbacks(startLook)
                    downAt = null
                    look = null
                }
            }
        }

        private fun buzz() {
            val v = applicationContext.getSystemService(Vibrator::class.java) ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            else v.vibrate(VibrationEffect.createOneShot(20, 120))
        }

        private fun backgroundFor(): Bitmap? {
            val file = MochiWallpaper.photoFile(applicationContext)
            val stamp = if (file.exists()) file.lastModified() else 0L
            if (background != null && stamp == backgroundStamp) return background
            backgroundStamp = stamp
            background = if (stamp == 0L) null else BitmapFactory.decodeFile(file.path)
            return background
        }

        private fun draw() {
            if (width == 0 || height == 0) return
            val holder = surfaceHolder
            val canvas = runCatching { holder.lockHardwareCanvas() }.getOrNull() ?: runCatching { holder.lockCanvas() }.getOrNull() ?: return
            try {
                val bg = backgroundFor()
                if (bg != null) {
                    // centre-crop the photo to the screen
                    val s = max(width / bg.width.toFloat(), height / bg.height.toFloat())
                    val w = bg.width * s
                    val h = bg.height * s
                    canvas.drawBitmap(bg, null, RectF((width - w) / 2, (height - h) / 2, (width + w) / 2, (height + h) / 2), MochiDrawer.smooth)
                } else {
                    MochiDrawer.fill.shader = LinearGradient(0f, 0f, 0f, height.toFloat(), Color.parseColor("#EEEAFE"), Color.parseColor("#CFC3FF"), Shader.TileMode.CLAMP)
                    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), MochiDrawer.fill)
                    MochiDrawer.fill.shader = null
                }
                val now = SystemClock.uptimeMillis()
                drawer.draw(canvas, width, height, now, look, now < rubbedUntil)
            } finally {
                runCatching { holder.unlockCanvasAndPost(canvas) }
            }
        }
    }
}

/** Counts back-and-forth strokes over Mochi; a short, real rub sets him off. */
private class RubTracker {
    var active = false
    private var x = 0f
    private var y = 0f
    private var dist = 0f
    private var turns = 0
    private var dir = 0
    private var since = 0L

    fun start(x: Float, y: Float) {
        active = true; this.x = x; this.y = y; dist = 0f; turns = 0; dir = 0; since = SystemClock.uptimeMillis()
    }

    /** Returns true when the rub has gone on long enough for Mochi to react. [unit] converts pixels to design units. */
    fun move(nx: Float, ny: Float, unit: Float): Boolean {
        val dx = (nx - x) / unit
        val dy = (ny - y) / unit
        dist += hypot(dx, dy)
        val d = if (abs(dx) >= abs(dy)) sign(dx).toInt() else 2 * sign(dy).toInt()
        if (d != 0 && dir != 0 && d != dir) turns++
        if (d != 0) dir = d
        x = nx; y = ny
        if (dist > 240 && turns >= 3 && SystemClock.uptimeMillis() - since > 500) {
            dist = 0f; turns = 0; since = SystemClock.uptimeMillis()
            return true
        }
        return false
    }
}

/**
 * Draws Mochi exactly as in the house: the same shapes, in the house's 200 x 200 design units,
 * scaled to the screen. Mochi stands centred, a little below the middle.
 */
private class MochiDrawer {
    private var light = Color.parseColor("#FFE2D0")
    private var main = Color.parseColor("#FF9466")
    private var hat = BlobHat.NONE

    // where Mochi is on screen, set each frame
    private var ox = 0f
    private var oy = 0f
    var unit = 1f
        private set

    fun load(context: Context) {
        val store = BlobStore(context)
        val c = store.color()
        light = c.light.toArgb()
        main = c.main.toArgb()
        hat = store.hat()
    }

    fun hit(x: Float, y: Float): Boolean {
        val lx = (x - ox) / unit
        val ly = (y - oy) / unit
        return lx in 10f..190f && ly in 20f..195f
    }

    fun draw(c: Canvas, w: Int, h: Int, now: Long, look: Pair<Float, Float>?, rubbed: Boolean) {
        val size = min(w * 0.46f, h * 0.3f)
        unit = size / 200f
        val bob = if (rubbed) 0f else (sin(now / 2600.0 * 2 * Math.PI).toFloat() * 0.5f - 0.5f) * 5f * (200f / 130f)
        ox = (w - size) / 2f
        oy = h * 0.6f - size / 2f

        // ground shadow (does not bob)
        c.save()
        c.translate(ox, oy)
        c.scale(unit, unit)
        fill.color = Color.argb(41, 31, 27, 77)
        c.drawOval(RectF(28f, 184f, 172f, 208f), fill)

        c.translate(0f, bob)
        if (rubbed) {
            // squash and stretch from the feet, like the house's wiggle
            val t = (now % 700) / 700f
            val (sx, sy) = wiggle(t)
            c.scale(sx, sy, 100f, 184f)
        }

        val body = RadialGradient(70f, 60f, 160f, light, main, Shader.TileMode.CLAMP)
        fun blobFill(draw: () -> Unit) { fill.shader = body; draw(); fill.shader = null }

        // feet, arms, body
        for (cx in floatArrayOf(72f, 128f)) {
            val r = RectF(cx - 17f, 168f, cx + 17f, 184f)
            blobFill { c.drawOval(r, fill) }; c.drawOval(r, edge)
        }
        for ((cx, rot) in listOf(30f to -30f, 170f to 30f)) {
            c.save(); c.rotate(rot, cx, 132f)
            val r = RectF(cx - 12f, 124f, cx + 12f, 140f)
            blobFill { c.drawOval(r, fill) }; c.drawOval(r, edge)
            c.restore()
        }
        blobFill { c.drawPath(SPROUT, fill) }
        c.drawPath(SPROUT, edge)
        // shine
        c.save(); c.rotate(-25f, 72f, 62f)
        fill.color = Color.argb(166, 255, 255, 255); c.drawOval(RectF(57f, 54f, 87f, 70f), fill)
        c.restore()

        drawHat(c)

        // face
        val looking = look != null && !rubbed
        when {
            rubbed -> {
                stroke(7f, INK); c.drawPath(RUB_EYES, line)
            }
            looking -> {
                val (lx, ly) = toLocal(look!!.first, look.second - bob * unit)
                for (ex in floatArrayOf(78f, 122f)) {
                    fill.color = Color.WHITE; c.drawOval(RectF(ex - 14f, 78f, ex + 14f, 110f), fill)
                    stroke(3f, INK); c.drawOval(RectF(ex - 14f, 78f, ex + 14f, 110f), line)
                    val dx = lx - ex
                    val dy = ly - 94f
                    val d = max(hypot(dx, dy), 1f)
                    val m = min(6f, d / 14f)
                    val px = ex + dx / d * m
                    val py = 94f + dy / d * m * 1.2f
                    fill.color = INK; c.drawCircle(px, py, 8f, fill)
                    fill.color = Color.WHITE; c.drawCircle(px - 2.6f, py - 3f, 2.6f, fill)
                }
            }
            else -> {
                stroke(8f, INK); c.drawPath(HAPPY_EYES, line)
            }
        }
        if (rubbed) {
            fill.color = INK; c.drawPath(OPEN_MOUTH, fill)
            fill.color = Color.parseColor("#FF7A9C"); c.drawPath(TONGUE, fill)
            fill.color = Color.argb(204, 255, 111, 145)
            c.drawOval(RectF(40f, 110f, 72f, 130f), fill); c.drawOval(RectF(128f, 110f, 160f, 130f), fill)
        } else {
            fill.color = INK; c.drawPath(SMILE, fill)
            fill.color = Color.argb(115, 255, 111, 145)
            c.drawOval(RectF(45f, 112f, 71f, 128f), fill); c.drawOval(RectF(129f, 112f, 155f, 128f), fill)
        }
        c.restore()

        if (rubbed) drawSparkles(c, now)
    }

    private fun toLocal(x: Float, y: Float) = ((x - ox) / unit) to ((y - oy) / unit)

    private fun wiggle(t: Float): Pair<Float, Float> {
        val keys = floatArrayOf(0f, 0.2f, 0.4f, 0.6f, 0.8f, 1f)
        val sx = floatArrayOf(1f, 1.08f, 0.94f, 1.05f, 0.98f, 1f)
        val sy = floatArrayOf(1f, 0.92f, 1.06f, 0.95f, 1.02f, 1f)
        var i = 0
        while (i < keys.size - 2 && t > keys[i + 1]) i++
        val f = (t - keys[i]) / (keys[i + 1] - keys[i])
        val e = 0.5f - 0.5f * kotlin.math.cos(Math.PI.toFloat() * f)
        return (sx[i] + (sx[i + 1] - sx[i]) * e) to (sy[i] + (sy[i + 1] - sy[i]) * e)
    }

    private fun drawHat(c: Canvas) {
        when (hat) {
            BlobHat.BERET -> {
                fill.color = PLUM
                c.save(); c.rotate(-10f, 100f, 34f); c.drawOval(RectF(54f, 21f, 146f, 47f), fill); c.restore()
                c.drawCircle(100f, 20f, 7f, fill)
            }
            BlobHat.FLOWERS -> {
                fill.color = Color.parseColor("#FF8FB1"); c.drawCircle(62f, 46f, 11f, fill); c.drawCircle(138f, 46f, 11f, fill)
                fill.color = Color.parseColor("#FFD66B"); c.drawCircle(100f, 32f, 11f, fill)
                fill.color = Color.WHITE; c.drawCircle(81f, 37f, 9f, fill); c.drawCircle(119f, 37f, 9f, fill)
            }
            BlobHat.PHONES -> {
                stroke(9f, PLUM); c.drawPath(PHONES_BAND, line)
                fill.color = Color.parseColor("#F06FA8")
                c.drawRoundRect(RectF(30f, 80f, 52f, 118f), 10f, 10f, fill); c.drawRoundRect(RectF(148f, 80f, 170f, 118f), 10f, 10f, fill)
            }
            BlobHat.CROWN -> {
                fill.shader = LinearGradient(0f, 8f, 0f, 46f, Color.parseColor("#FFE58A"), Color.parseColor("#F5B82E"), Shader.TileMode.CLAMP)
                c.drawPath(CROWN, fill); fill.shader = null
                stroke(3f, Color.parseColor("#C98A12")); c.drawPath(CROWN, line)
                fill.color = Color.parseColor("#F06FA8"); c.drawCircle(100f, 30f, 4f, fill)
            }
            BlobHat.NONE -> Unit
        }
    }

    private fun drawSparkles(c: Canvas, now: Long) {
        val cx = ox + 100f * unit
        val cy = oy + 95f * unit
        val k = unit * 200f / 130f // the house's sparkle offsets are in screen units around a 130-unit Mochi
        c.save()
        for (s in SPARKLES) {
            val t = (((now + 1100 - s.delay) % 1100) / 1100f)
            val scale = when {
                t < 0.3f -> t / 0.3f * 1.2f
                t < 0.7f -> 1.2f - (t - 0.3f) / 0.4f * 0.3f
                else -> 0.9f * (1f - (t - 0.7f) / 0.3f)
            }
            if (scale <= 0f) continue
            val sz = s.size * k * scale
            c.save()
            c.translate(cx + s.dx * k, cy + s.dy * k)
            c.rotate(if (t > 0.7f) (t - 0.7f) / 0.3f * 60f else 0f)
            c.scale(sz / 20f, sz / 20f)
            c.translate(-10f, -10f)
            fill.color = s.color
            c.drawPath(STAR, fill)
            c.restore()
        }
        for (hh in HEARTS) {
            val t = (((now + 1600 - hh.delay) % 1600) / 1600f)
            val alpha = if (t < 0.2f) t / 0.2f else 1f - (t - 0.2f) / 0.8f
            val sc = 0.6f + 0.5f * t
            c.save()
            c.translate(cx + hh.dx * k, cy + (hh.dy - 36f * t) * k)
            c.scale(18f / 24f * k * sc, 18f / 24f * k * sc)
            fill.color = Color.argb((alpha * 255).toInt().coerceIn(0, 255), 240, 111, 168)
            c.drawPath(HEART, fill)
            c.restore()
        }
        c.restore()
    }

    private fun stroke(width: Float, color: Int) {
        line.strokeWidth = width
        line.color = color
    }

    private class Spark(val dx: Float, val dy: Float, val size: Float, val delay: Long, val color: Int)
    private class Heart(val dx: Float, val dy: Float, val delay: Long)

    companion object {
        val smooth = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
        private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = Color.argb(46, 59, 42, 107) }
        private val INK = Color.parseColor("#1F1B4D")
        private val PLUM = Color.parseColor("#5B4BD6")

        private fun p(d: String): Path = PathParser.createPathFromPathData(d)
        private val SPROUT = p("M100 34C136 34 156 60 158 92C160 116 176 130 174 152C172 172 146 178 100 178C54 178 28 172 26 152C24 130 40 116 42 92C44 60 64 34 100 34Z")
        private val HAPPY_EYES = p("M66 98Q78 84 90 98M110 98Q122 84 134 98")
        private val RUB_EYES = p("M66 86L88 97L66 108M134 86L112 97L134 108")
        private val SMILE = p("M82 122Q100 148 118 122Z")
        private val OPEN_MOUTH = p("M78 118Q100 160 122 118Z")
        private val TONGUE = p("M90 136Q100 146 110 136Q100 132 90 136Z")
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
}

/** The photo Mochi stands on, kept inside the app. */
object MochiWallpaper {
    fun photoFile(context: Context) = File(context.filesDir, "wallpaper_photo.jpg")

    /** Copies the picked photo in, scaled down to about screen size. Returns false if it could not be read. */
    fun savePhoto(context: Context, uri: Uri): Boolean = runCatching {
        val metrics = context.resources.displayMetrics
        val target = max(metrics.widthPixels, metrics.heightPixels)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= target) sample *= 2
        val bmp = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return false
        // camera photos are often stored sideways, with the turn written in their EXIF data
        val turn = context.contentResolver.openInputStream(uri)?.use {
            when (android.media.ExifInterface(it).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, 1)) {
                android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
        val upright = if (turn == 0f) bmp else Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(turn) }, true)
        photoFile(context).outputStream().use { upright.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        true
    }.getOrDefault(false)

    fun clearPhoto(context: Context) {
        photoFile(context).delete()
    }

    fun isActive(context: Context): Boolean {
        val info = android.app.WallpaperManager.getInstance(context).wallpaperInfo ?: return false
        return info.packageName == context.packageName
    }
}
