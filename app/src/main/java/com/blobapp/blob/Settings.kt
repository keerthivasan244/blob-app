package com.blobapp.blob

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * The few things a person can tune, kept on the phone: how loud the music and the little sounds
 * are, and whether the phone gives a soft tick on touches. Language lives in [Lang].
 * Each value is a Compose state, so the Settings page and the sounds follow a change at once.
 */
object Settings {
    var musicVolume by mutableFloatStateOf(1f)
        private set
    var soundVolume by mutableFloatStateOf(1f)
        private set
    var haptics by mutableStateOf(true)
        private set
    private var loaded = false

    fun ensure(context: Context) {
        if (loaded) return
        loaded = true
        val p = prefs(context)
        musicVolume = p.getFloat("vol_music", 1f)
        soundVolume = p.getFloat("vol_sfx", 1f)
        haptics = p.getBoolean("haptics", true)
        Themes.load(context)
    }

    fun setMusic(context: Context, value: Float) {
        musicVolume = value.coerceIn(0f, 1f)
        prefs(context).edit().putFloat("vol_music", musicVolume).apply()
        Sound.musicLevelChanged()
    }

    fun setSounds(context: Context, value: Float) {
        soundVolume = value.coerceIn(0f, 1f)
        prefs(context).edit().putFloat("vol_sfx", soundVolume).apply()
    }

    fun setHaptics(context: Context, value: Boolean) {
        haptics = value
        prefs(context).edit().putBoolean("haptics", value).apply()
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences("blob_settings", Context.MODE_PRIVATE)
}
