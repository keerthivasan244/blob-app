package com.blobapp.blob

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

/**
 * Draws a still picture of the blob, for the home-screen widget.
 * Widgets can't run animations, so this is one frame of the animated blob in [Blob],
 * drawn with exactly the same code.
 */
object BlobBitmap {
    fun render(sizePx: Int, level: Int, mood: BlobMood, color: BlobColor, hat: BlobHat = BlobHat.NONE): Bitmap {
        val image = ImageBitmap(sizePx, sizePx)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), Size(sizePx.toFloat(), sizePx.toFloat())) {
            drawBlobFrame(level, mood, color, hat, phase = 0.8f, breath = 1f, blink = 1f, bob = 0.5f, breathing = false)
        }
        return image.asAndroidBitmap()
    }
}
