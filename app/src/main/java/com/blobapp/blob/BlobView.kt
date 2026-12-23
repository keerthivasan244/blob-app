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
import androidx.compose.animation.core.keyframes
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

enum class BlobMood { HAPPY, CALM, WORRIED, SLEEPY, FOCUSED, HUNGRY }

data class BlobColor(val id: String, val name: String, val light: Color, val main: Color, val unlockLevel: Int)

val BlobColors = listOf(
    // yours from the start: Mochi's own peach, and the four favourite colours (blue, purple, green, pink)
    BlobColor("peach", "Peach", Color(0xFFFFE2D0), Color(0xFFFF9466), 1),
    BlobColor("sky", "Sky", Color(0xFFDDF0FF), Color(0xFF5AAEF0), 1),
    BlobColor("lilac", "Lilac", Color(0xFFEEE6FF), Color(0xFFA48BFA), 1),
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
) {
    val motion = rememberInfiniteTransition(label = "mochi")
    // a happy little wave: the raised arm swings to and fro
    val swing by motion.animateFloat(
        -15f, -65f,
        infiniteRepeatable(tween(320, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wave",
    )
    val breath by motion.animateFloat(
        if (breathing) 0.9f else 0.985f,
        if (breathing) 1.08f else 1.015f,
        infiniteRepeatable(tween(if (breathing) 2500 else 1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath",
    )
    val blink by motion.animateFloat(
        1f, 1f,
        infiniteRepeatable(keyframes { durationMillis = 4300; 1f at 3950; 0.05f at 4050; 1f at 4200 }),
        label = "blink",
    )
    val bob by motion.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(if (mood == BlobMood.HAPPY) 420 else 1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob",
    )
    val lift = if (breathing) 0f else bob * if (mood == BlobMood.HAPPY) 7f else 3f
    Canvas(modifier.semantics { contentDescription = description }) {
        drawMochi(mood, color, hat, blink = blink, stretch = breath, lift = lift, wave = if (wave > 0f) -40f + (swing + 40f) * wave else null, raise = wave)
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
internal fun DrawScope.drawMochi(mood: BlobMood, color: BlobColor, hat: BlobHat, blink: Float = 1f, stretch: Float = 1f, lift: Float = 0f, wave: Float? = null, raise: Float = 0f) {
    val side = size.minDimension
    drawIntoCanvas { canvas ->
        val c = canvas.nativeCanvas
        c.save()
        c.translate((size.width - side) / 2f, size.height - side - lift * side / 200f)
        MochiArt.draw(c, side, color, hat, mood.face(), stretch = stretch, blink = blink, shadow = lift == 0f, wave = wave, raise = raise)
        c.restore()
    }
}
