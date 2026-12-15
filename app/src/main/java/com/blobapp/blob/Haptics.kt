package com.blobapp.blob

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Vibrations you can feel, beyond the light ticks of touch feedback. All follow the Vibration setting. */
object Haptics {
    private fun vibrator(context: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    /** A one-second purr while Mochi is rubbed: strong enough to feel, with a soft rolling pulse. */
    fun purr(context: Context) {
        if (!Settings.haptics) return
        val v = vibrator(context) ?: return
        if (!v.hasVibrator()) return
        val effect = if (v.hasAmplitudeControl()) {
            // 20 x 50 ms = 1 s, rolling between strong and very strong, easing off at the very end
            val timings = LongArray(20) { 50L }
            val amps = IntArray(20) { i -> if (i >= 18) 170 else if (i % 2 == 0) 255 else 205 }
            VibrationEffect.createWaveform(timings, amps, -1)
        } else {
            VibrationEffect.createOneShot(1000L, VibrationEffect.DEFAULT_AMPLITUDE)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                v.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_MEDIA))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(effect, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
            }
        }
    }
}
