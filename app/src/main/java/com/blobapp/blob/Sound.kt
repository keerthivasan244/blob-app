package com.blobapp.blob

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import android.os.SystemClock

/**
 * The house's music and Mochi's little sounds.
 *
 * The music is a two-minute lullaby that starts from silence and ends in silence (the fades are in
 * the file). When it ends there is a short, quiet breath and then it begins again, so the repeat is
 * a slow fade out and a slow fade in, never a cut. Leaving the app fades it out and pauses it;
 * coming back fades it in again from where it was.
 */
object Sound {
    private val main = Handler(Looper.getMainLooper())
    private var app: Context? = null

    // ---------------------------------------------------------------- effects

    private var pool: SoundPool? = null
    private val ids = HashMap<String, Int>()
    private val lastPlayed = HashMap<String, Long>()

    private fun effects(context: Context): SoundPool = pool ?: SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
        .also { p ->
            pool = p
            ids["hop"] = p.load(context, R.raw.sfx_hop, 1)
            ids["jump"] = p.load(context, R.raw.sfx_jump, 1)
            ids["rub"] = p.load(context, R.raw.sfx_rub, 1)
            ids["tap"] = p.load(context, R.raw.sfx_tap, 1)
            ids["buy"] = p.load(context, R.raw.sfx_buy, 1)
        }

    fun init(context: Context) {
        app = context.applicationContext
        Settings.ensure(context)
        effects(context.applicationContext)
    }

    /** A button was pressed: a soft, short tick. */
    fun tap() = play("tap", 0.22f)

    /** One of Mochi's sounds ("hop", "jump", "rub") or a button "tap". [volume] 0..1. Repeats too close together are skipped. */
    fun play(name: String, volume: Float) {
        val p = pool ?: return
        val id = ids[name] ?: return
        val now = SystemClock.uptimeMillis()
        val gap = when (name) { "tap" -> 60L; "hop" -> 90L; "jump" -> 400L; "buy" -> 300L; else -> 1500L }
        if (now - (lastPlayed[name] ?: 0L) < gap) return
        lastPlayed[name] = now
        val v = (volume * Settings.soundVolume).coerceIn(0f, 1f)
        if (v <= 0f) return
        // a hair of pitch variation so repeated hops don't sound mechanical
        val rate = if (name == "hop") 0.96f + (now % 9) * 0.01f else 1f
        p.play(id, v, v, 1, 0, rate)
    }

    // ---------------------------------------------------------------- music

    private const val MUSIC_VOLUME = 0.55f
    private const val BREATH_MS = 1800L      // quiet gap between the end and the next start
    private const val FADE_MS = 900L         // when leaving or coming back to the app

    private var player: MediaPlayer? = null
    private var wanted = false
    private var level = 0f
    private var fade: Runnable? = null
    private val restart = Runnable { player?.let { if (wanted) { it.seekTo(0); it.start() } } }

    private fun music(context: Context): MediaPlayer = player ?: MediaPlayer.create(
        context,
        R.raw.music_house,
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build(),
        0,
    ).also { mp ->
        player = mp
        mp.isLooping = false
        mp.setVolume(0f, 0f)
        // The track fades itself out; after a short breath it fades itself back in.
        mp.setOnCompletionListener { if (wanted) main.postDelayed(restart, BREATH_MS) }
    }

    /** The app is in front: play (or carry on), fading in. */
    fun resumeMusic(context: Context) {
        wanted = true
        val mp = runCatching { music(context.applicationContext) }.getOrNull() ?: return
        main.removeCallbacks(restart)
        if (!mp.isPlaying) mp.start()
        fadeTo(musicTarget()) {}
    }

    private fun musicTarget() = MUSIC_VOLUME * Settings.musicVolume

    /** The music slider moved: follow it straight away (only while the music is meant to play). */
    fun musicLevelChanged() {
        if (!wanted) return
        fade?.let { main.removeCallbacks(it); fade = null }
        level = musicTarget()
        player?.setVolume(level, level)
    }

    /** The app went to the background: fade out, then pause where it was. */
    fun pauseMusic() {
        wanted = false
        main.removeCallbacks(restart)
        val mp = player ?: return
        fadeTo(0f) { if (!wanted && mp.isPlaying) mp.pause() }
    }

    private fun fadeTo(target: Float, then: () -> Unit) {
        fade?.let { main.removeCallbacks(it) }
        val from = level
        val t0 = SystemClock.uptimeMillis()
        val step = object : Runnable {
            override fun run() {
                val t = ((SystemClock.uptimeMillis() - t0) / FADE_MS.toFloat()).coerceIn(0f, 1f)
                val eased = t * t * (3 - 2 * t)
                level = from + (target - from) * eased
                player?.setVolume(level, level)
                if (t < 1f) main.postDelayed(this, 16) else { fade = null; then() }
            }
        }
        fade = step
        main.post(step)
    }
}
