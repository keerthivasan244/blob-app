package com.blobapp.blob

import android.graphics.Bitmap

/** A still picture of Mochi for the widgets: the same drawing as everywhere else in the app. */
object BlobBitmap {
    fun render(sizePx: Int, @Suppress("UNUSED_PARAMETER") level: Int, mood: BlobMood, color: BlobColor, hat: BlobHat = BlobHat.NONE): Bitmap =
        MochiArt.bitmap(sizePx, color, hat, mood.face())
}
