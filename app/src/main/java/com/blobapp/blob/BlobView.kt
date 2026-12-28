package com.blobapp.blob

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import kotlin.random.Random
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

enum class BlobMood { HAPPY, CALM, WORRIED, SLEEPY, FOCUSED, HUNGRY }

data class BlobColor(val id: String, val name: String, val light: Color, val main: Color, val unlockLevel: Int)

val BlobColors = listOf(
    // yours from the start: Mochi's own lilac jelly first (the default), then peach, blue, green and pink
    BlobColor("lilac", "Lilac", Color(0xFFE2C9E2), Color(0xFFA893C5), 1),
    BlobColor("peach", "Peach", Color(0xFFFFE2D0), Color(0xFFFF9466), 1),
    BlobColor("sky", "Sky", Color(0xFFDDF0FF), Color(0xFF5AAEF0), 1),
    BlobColor("mint", "Mint", Color(0xFFDDF7E8), Color(0xFF5FCF95), 1),
    BlobColor("rose", "Rose", Color(0xFFFFE0EC), Color(0xFFF06FA8), 1),
    // unlocked as your blob grows
    BlobColor("butter", "Butter", Color(0xFFFFF6D1), Color(0xFFF5BF3C), 2),
    BlobColor("coral", "Coral", Color(0xFFFFE3DC), Color(0xFFFF7A66), 2),
    BlobColor("aqua", "Aqua", Color(0xFFD9FAF6), Color(0xFF2EC4B6), 3),
    BlobColor("cherry", "Cherry", Color(0xFFFFE0E4), Color(0xFFEF4F66), 3),
    BlobColor("grape", "Grape", Color(0xFFEDE3FF), Color(0xFF7C5CE6), 4),
    BlobColor("ocean", "Ocean", Color(0xFFDDE7FF), Color(0xFF4A78EE), 4),
    BlobColor("lime", "Lime", Color(0xFFF0FAD8), Color(0xFF8CCB3E), 5),
    BlobColor("bubblegum", "Bubblegum", Color(0xFFFFE6F8), Color(0xFFF58ED6), 5),
    BlobColor("tangerine", "Tangerine", Color(0xFFFFEBD3), Color(0xFFFF9A1F), 6),
    BlobColor("cocoa", "Cocoa", Color(0xFFF4E6DB), Color(0xFFB27B57), 6),
    BlobColor("cloud", "Cloud", Color(0xFFFFFFFF), Color(0xFFC5CBE0), 7),
    BlobColor("midnight", "Midnight", Color(0xFFE1E0F7), Color(0xFF4F4C9C), 8),
    BlobColor("gold", "Gold", Color(0xFFFFF3C9), Color(0xFFE0A91E), 10),
)

enum class BlobHat(val label: String, val unlockLevel: Int) {
    NONE("None", 1),
    BERET("Beret", 2),
    FLOWERS("Flowers", 3),
    PHONES("Headphones", 5), // stored as PHONES in saved data; shown as Headphones
    CROWN("Crown", 8),
}

/** Which of Mochi's faces goes with each mood. */
fun BlobMood.face(): MochiArt.Face = when (this) {
    BlobMood.HAPPY -> MochiArt.Face.HAPPY
    BlobMood.CALM -> MochiArt.Face.CALM
    BlobMood.WORRIED -> MochiArt.Face.WORRIED
    BlobMood.SLEEPY -> MochiArt.Face.SLEEPY
    BlobMood.FOCUSED -> MochiArt.Face.FOCUSED
    BlobMood.HUNGRY -> MochiArt.Face.HUNGRY
}

/**
 * Mochi, exactly as he looks in the house (drawn by [MochiArt]), gently alive: he bobs, blinks
 * (when his eyes are open) and, with [breathing], slowly swells and settles for the pause screen.
 * [level] is kept for callers; Mochi is the same size at every level, as in the house.
 */
@Composable
fun Blob(
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") level: Int = 1,
    mood: BlobMood = BlobMood.CALM,
    color: BlobColor = BlobColors[0],
    hat: BlobHat = BlobHat.NONE,
    breathing: Boolean = false,
    description: String = "Your blob",
    waving: Boolean = false,
    /** How far the right arm is raised for a wave, 0 (resting) to 1 (waving); animate it for a smooth lift. */
    wave: Float = if (waving) 1f else 0f,
    /** How beaming his face is, 0 (his mood's face) to 1 (overjoyed). Follows [wave] unless set. */
    joy: Float = wave,
) {
    val motion = rememberInfiniteTransition(label = "mochi")
    // a happy little wave: the raised arm swings to and fro
    val swing by motion.animateFloat(
        -5f, -78f,
        infiniteRepeatable(tween(290, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wave",
    )
    // one clock for all his small movements; read only while drawing, so it redraws without recomposing
    val clock = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { clock.floatValue = (it - start) / 1_000_000_000f }
    }
    // each Mochi gets his own rhythm, so two on one screen never move in lockstep
    val seed = remember { Random.nextFloat() * 97f }
    // blinks come at uneven times, now and then twice in a row, like a real blink
    val blink = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2000, 5200))
            blink.animateTo(0.05f, tween(70, easing = LinearEasing))
            blink.animateTo(1f, tween(140, easing = FastOutSlowInEasing))
            if (Random.nextFloat() < 0.25f) {
                delay(90)
                blink.animateTo(0.05f, tween(70, easing = LinearEasing))
                blink.animateTo(1f, tween(140, easing = FastOutSlowInEasing))
            }
        }
    }
    val happy = mood == BlobMood.HAPPY
    Canvas(modifier.semantics { contentDescription = description }) {
        val t = clock.floatValue
        val m = Motion.at(t, seed, happy, breathing)
        val raisedWave = if (wave > 0f) -46f + (swing + 46f) * wave else null
        // while he waves he is overjoyed: he beams, waves his little arm, bounces on his toes
        // with a squash each landing, and his other arm lifts with excitement
        val w = wave.coerceIn(0f, 1f)
        val bounce = kotlin.math.abs(kotlin.math.sin(3.1415927f * 2.3f * t))
        val landing = (1f - bounce).let { it * it * it }
        val p = m.pose.copy(
            armL = m.pose.armL * (1f - w) + w * (24f + 10f * bounce),
            faceDx = m.pose.faceDx * (1f - w) + w * 4f,
            faceDy = m.pose.faceDy * (1f - w) - w * 2f,
            squint = m.pose.squint + w * 0.25f * bounce,
        )
        drawMochi(
            mood, color, hat, blink = blink.value,
            stretch = m.stretch * (1f - w * 0.07f * landing) + w * 0.03f * bounce,
            lift = m.lift + w * 9f * bounce, wave = raisedWave, raise = wave,
            // he stands up straight to wave (no swaying), just bouncing happily on his toes
            lean = m.lean * (1f - w),
            pose = p, joy = joy.coerceIn(0f, 1f),
        )
    }
}

/**
 * Mochi's idle life, worked out from the time alone: he breathes, sways his weight from foot to
 * foot, lets his arms swing loosely, turns his face a little, glances about (quick darts that then
 * rest, as eyes do) and his smile softens and widens. Every movement runs at its own slow pace, so
 * together they never repeat in an obvious loop.
 */
private class Motion(val lift: Float, val stretch: Float, val lean: Float, val pose: MochiArt.Pose) {
    companion object {
        private const val TAU = 6.2831855f
        private fun wave(t: Float, hz: Float, phase: Float) = kotlin.math.sin(TAU * hz * t + phase)
        private fun hash(i: Int, ch: Int): Float {
            var h = i * 374761393 + ch * 668265263
            h = (h xor (h ushr 13)) * 1274126177
            return ((h xor (h ushr 16)) and 0xFFFF) / 32767.5f - 1f // -1..1
        }
        /** Holds a value, then darts to the next one quickly and eases in: how eyes move. */
        private fun dart(x: Float, ch: Int): Float {
            val i = kotlin.math.floor(x).toInt()
            val f = x - i
            val u = (f / 0.16f).coerceIn(0f, 1f)
            val e = u * u * (3f - 2f * u)
            val a = hash(i, ch); val b = hash(i + 1, ch)
            return a + (b - a) * e
        }

        fun at(t: Float, s: Float, happy: Boolean, breathing: Boolean): Motion {
            val calm = if (breathing) 0.5f else 1f
            // breathing: a slow swell, longer on the pause screen
            val breathHz = if (breathing) 0.2f else 0.33f
            val breath = wave(t, breathHz, s)
            val stretch = if (breathing) 0.99f + 0.09f * (0.5f + 0.5f * breath) else 1f + 0.016f * breath
            // happy: little bouncing hops; calm: a gentle float
            val lift: Float
            val squash: Float
            if (breathing) { lift = 0f; squash = 0f }
            else if (happy) {
                val hop = kotlin.math.abs(kotlin.math.sin(TAU * 0.55f * t / 2f + s))
                lift = 7f * hop
                squash = (1f - hop).let { it * it * it } * 0.05f // squashes a touch as he lands
            } else { lift = 3f * (0.5f - 0.5f * wave(t, 0.29f, s)); squash = 0f }
            // weight shifts from foot to foot, his top leaning with it
            val sway = wave(t, 0.17f, s * 1.3f)
            val lean = 5f * sway * calm
            val footL = 2.4f * (if (sway < 0f) -sway else 0f).let { it * it } * calm
            val footR = 2.4f * (if (sway > 0f) sway else 0f).let { it * it } * calm
            // arms swing loosely, a beat behind each other, and lift as he hops
            val armBase = if (happy) 10f * lift / 7f else 0f
            val armL = (6f * wave(t, 0.41f, s) + 2.5f * sway) * calm + armBase
            val armR = (6f * wave(t, 0.41f, s + 2.2f) - 2.5f * sway) * calm + armBase
            // glances: the eyes dart, the face follows a little behind
            val g = t * 0.38f + s
            val gx = 3.2f * dart(g, 1) * calm
            val gy = 1.6f * dart(g, 2) * calm
            val faceDx = gx * 0.8f + 1.6f * wave(t, 0.13f, s) * calm + lean * 0.35f
            val faceDy = gy * 0.5f + 0.9f * wave(t, 0.21f, s + 1f) * calm - breath * 0.6f
            val mouth = 1f + 0.07f * wave(t, 0.27f, s + 0.5f)
            val squint = if (happy) 0.2f * (0.5f + 0.5f * wave(t, 0.23f, s)) + 0.25f * (lift / 7f) else 0f
            return Motion(
                lift, stretch - squash, lean,
                MochiArt.Pose(faceDx, faceDy, gx, gy, armL, armR, footL, footR, mouth, squint),
            )
        }
    }
}

/** A still Mochi, cheap enough to draw many times (week strip, hat previews, small cards). */
@Composable
fun StaticBlob(
    modifier: Modifier,
    @Suppress("UNUSED_PARAMETER") level: Int = 3,
    mood: BlobMood = BlobMood.CALM,
    color: BlobColor = BlobColors[0],
    hat: BlobHat = BlobHat.NONE,
) {
    Canvas(modifier) { drawMochi(mood, color, hat) }
}

/** Mochi fitted into this canvas: centred, standing on its bottom edge. [lift] is in 200-unit design space. */
internal fun DrawScope.drawMochi(
    mood: BlobMood, color: BlobColor, hat: BlobHat, blink: Float = 1f, stretch: Float = 1f, lift: Float = 0f,
    wave: Float? = null, raise: Float = 0f, lean: Float = 0f, pose: MochiArt.Pose = MochiArt.Pose.STILL,
    joy: Float = 0f,
) {
    val side = size.minDimension
    drawIntoCanvas { canvas ->
        val c = canvas.nativeCanvas
        c.save()
        c.translate((size.width - side) / 2f, size.height - side - lift * side / 200f)
        MochiArt.draw(c, side, color, hat, mood.face(), stretch = stretch, blink = blink, shadow = lift == 0f, wave = wave, raise = raise, lean = lean, pose = pose, joy = joy)
        c.restore()
    }
}
