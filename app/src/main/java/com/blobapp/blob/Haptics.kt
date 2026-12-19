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

    /**
     * The purr when Mochi coos while being rubbed: three short beats, strong enough to be felt on
     * any phone but over in a quarter of a second. Phones with crisp haptics (Android 11+) play
     * their own click primitives; others play short pulses at a clear strength.
     */
    fun purr(context: Context) {
        play(context) { v ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                v.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK)
            ) {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.75f, 70)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.6f, 70)
                    .compose()
            } else if (v.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(
                    longArrayOf(0, 40, 60, 35, 60, 30),
                    intArrayOf(0, 210, 0, 175, 0, 140),
                    -1,
                )
            } else {
                VibrationEffect.createWaveform(longArrayOf(0, 35, 60, 30, 60, 25), -1)
            }
        }
    }

    /** A light tick for each stroke while Mochi is being rubbed, so you feel the rub all along. */
    fun stroke(context: Context) {
        play(context) { v ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                v.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK)
            ) {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 1f)
                    .compose()
            } else if (v.hasAmplitudeControl()) {
                VibrationEffect.createOneShot(28, 150)
            } else {
                VibrationEffect.createOneShot(22, VibrationEffect.DEFAULT_AMPLITUDE)
            }
        }
    }

    private fun play(context: Context, make: (Vibrator) -> VibrationEffect) {
        if (!Settings.haptics) return
        val v = vibrator(context) ?: return
        if (!v.hasVibrator()) return
        runCatching {
            val effect = make(v)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // media usage: felt even when the phone's touch feedback is turned off
                v.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_MEDIA))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(effect, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
            }
        }
    }
}
