package com.blobapp.blob

import android.content.Context
import java.time.LocalTime

/** One set of rules for the blob's mood, used by the app, the pause screen and the widgets. */
object BlobMoods {

    /** At this many pauses in a day with no walk-aways, the blob starts to look worried. */
    private const val WORRIED_AFTER_PAUSES = 10

    fun current(context: Context, store: BlobStore): BlobMood {
        if (!PhoneAccess.isWatcherEnabled(context)) return BlobMood.SLEEPY
        if (store.focus().running) return BlobMood.FOCUSED
        if (isNight()) return BlobMood.SLEEPY
        if (store.resistedToday() > 0 || store.pendingRewards().isNotEmpty() || store.tasksDone(java.time.LocalDate.now()) > 0) {
            return BlobMood.HAPPY
        }
        if (store.attemptsToday() >= WORRIED_AFTER_PAUSES) return BlobMood.WORRIED
        return BlobMood.CALM
    }

    fun isNight(): Boolean {
        val hour = LocalTime.now().hour
        return hour >= 23 || hour < 6
    }

    /** What the blob "says", in the app and on the widget. */
    fun line(mood: BlobMood, watcherOn: Boolean): String = when {
        !watcherOn -> "Zzz… wake me up in Blob"
        mood == BlobMood.FOCUSED -> "Shh… we're focusing"
        mood == BlobMood.SLEEPY -> "Zzz… it's late. Rest time?"
        mood == BlobMood.HAPPY -> "You're doing great today!"
        mood == BlobMood.WORRIED -> "Lots of scrolling today… walk with me?"
        else -> "I'm keeping watch for you"
    }

    /** Mood for a past day, for the little faces in the week strip. */
    fun forDay(stats: DayStats): BlobMood? = when {
        stats.resisted > 0 || stats.focusMinutes > 0 || stats.tasksDone > 0 -> BlobMood.HAPPY
        stats.attempts >= WORRIED_AFTER_PAUSES -> BlobMood.WORRIED
        stats.attempts > 0 -> BlobMood.CALM
        else -> null
    }
}
