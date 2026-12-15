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

    /** A soft little purr while Mochi is rubbed: a few gentle, low pulses you just feel (about a third of a second). */
    fun purr(context: Context) {
        if (!Settings.haptics) return
        val v = vibrator(context) ?: return
        if (!v.hasVibrator()) return
        val effect = if (v.hasAmplitudeControl()) {
            // 7 x 50 ms = 350 ms, rolling softly between low and lower, fading out at the end
            val timings = LongArray(7) { 50L }
            val amps = intArrayOf(45, 75, 45, 70, 40, 55, 25)
            VibrationEffect.createWaveform(timings, amps, -1)
        } else {
            // phones that can only buzz at full strength: two very short taps instead of a long buzz
            VibrationEffect.createWaveform(longArrayOf(0, 12, 90, 12), -1)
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
