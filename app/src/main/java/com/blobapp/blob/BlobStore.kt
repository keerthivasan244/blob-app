package com.blobapp.blob

import android.content.Context
import java.time.LocalDate

/**
 * Everything Blob remembers, kept on the phone only.
 *
 * Anti-farming rules for the "walk away" reward:
 *  - The XP is not given when you tap "No". It is given only if you then stay away
 *    from that app for [RESIST_HOLD_MINUTES]. Opening it again cancels the reward.
 *  - Only one pending reward per app at a time.
 *  - At most [DAILY_RESIST_XP_CAP] XP per day from walking away.
 */
class BlobStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("blob", Context.MODE_PRIVATE)

    /** Keep the home-screen widget in step with the data. */
    private fun refreshWidget() = BlobWidget.refresh(appContext)

    companion object {
        const val RESIST_XP = 10
        const val DAILY_RESIST_XP_CAP = 100
        const val RESIST_HOLD_MINUTES = 20L
        private const val HOLD_MILLIS = RESIST_HOLD_MINUTES * 60_000L
    }

    private fun now() = System.currentTimeMillis()
    private fun today() = LocalDate.now().toString()

    // ---- Apps the user wants to limit ----

    fun limitedApps(): Set<String> =
        prefs.getStringSet("limited", null)?.toSet() ?: emptySet()

    fun setLimitedApps(packages: Set<String>) {
        prefs.edit().putStringSet("limited", HashSet(packages)).apply()
    }

    // ---- Passes: "Yes, let me in for N minutes" ----

    fun hasActivePass(pkg: String): Boolean = prefs.getLong("pass_$pkg", 0L) > now()

    fun grantPass(pkg: String, minutes: Int) {
        prefs.edit().putLong("pass_$pkg", now() + minutes * 60_000L).apply()
    }

    // ---- Open attempts ----

    fun recordOpenAttempt(pkg: String) {
        val day = today()
        prefs.edit()
            .putInt("opens_${day}_$pkg", opensToday(pkg) + 1)
            .putInt("attempts_$day", attemptsToday() + 1)
            .putLong("last_open_$pkg", now())
            .apply()
        refreshWidget()
    }

    fun opensToday(pkg: String): Int = prefs.getInt("opens_${today()}_$pkg", 0)

    fun attemptsToday(): Int = prefs.getInt("attempts_${today()}", 0)

    // ---- XP and level ----

    fun xp(): Int = prefs.getInt("xp", 0)

    private fun addXp(amount: Int) {
        prefs.edit().putInt("xp", xp() + amount).apply()
    }

    fun resistedToday(): Int = prefs.getInt("resisted_${today()}", 0)

    private fun resistXpToday(): Int = prefs.getInt("resist_xp_${today()}", 0)

    // ---- Delayed "walk away" rewards ----

    data class PendingReward(val pkg: String, val dueAtMillis: Long)

    fun scheduleResistReward(pkg: String) {
        val pending = prefs.getStringSet("pending", null)?.toMutableSet() ?: mutableSetOf()
        if (pkg in pending) return // one pending reward per app
        pending.add(pkg)
        prefs.edit()
            .putStringSet("pending", pending)
            .putLong("pending_at_$pkg", now())
            .apply()
        refreshWidget()
    }

    fun pendingRewards(): List<PendingReward> {
        val pending = prefs.getStringSet("pending", null) ?: return emptyList()
        return pending.map { PendingReward(it, prefs.getLong("pending_at_$it", 0L) + HOLD_MILLIS) }
            .sortedBy { it.dueAtMillis }
    }

    /** Pays out rewards that are due and cancels ones where the app was opened again. Returns XP granted. */
    fun processPendingRewards(): Int {
        val pending = prefs.getStringSet("pending", null)?.toMutableSet() ?: return 0
        if (pending.isEmpty()) return 0
        val countBefore = pending.size
        var granted = 0
        var resistedCount = 0
        val editor = prefs.edit()
        val iterator = pending.iterator()
        while (iterator.hasNext()) {
            val pkg = iterator.next()
            val resistedAt = prefs.getLong("pending_at_$pkg", 0L)
            val openedAgain = prefs.getLong("last_open_$pkg", 0L) > resistedAt
            when {
                openedAgain -> iterator.remove()
                now() - resistedAt >= HOLD_MILLIS -> {
                    val room = (DAILY_RESIST_XP_CAP - resistXpToday() - granted).coerceAtLeast(0)
                    granted += minOf(RESIST_XP, room)
                    resistedCount++
                    iterator.remove()
                }
            }
        }
        editor.putStringSet("pending", pending)
        if (resistedCount > 0) {
            editor.putInt("resisted_${today()}", resistedToday() + resistedCount)
        }
        if (granted > 0) {
            editor.putInt("resist_xp_${today()}", resistXpToday() + granted)
            editor.putInt("xp", xp() + granted)
        }
        editor.apply()
        if (pending.size != countBefore) refreshWidget()
        return granted
    }

    // ---- Diagnostics, shown on the home screen to help with setup ----

    fun noteWatcherConnected() {
        prefs.edit().putLong("watcher_connected_at", now()).apply()
        refreshWidget() // the blob wakes up
    }

    fun noteSeen(pkg: String) {
        prefs.edit().putString("seen_pkg", pkg).putLong("seen_at", now()).apply()
    }

    fun noteOverlay(result: String) {
        prefs.edit().putString("overlay_result", result).putLong("overlay_at", now()).apply()
    }

    data class WatcherStatus(
        val connectedAt: Long,
        val lastSeenPkg: String?,
        val lastSeenAt: Long,
        val overlayResult: String?,
        val overlayAt: Long,
    )

    fun watcherStatus() = WatcherStatus(
        connectedAt = prefs.getLong("watcher_connected_at", 0L),
        lastSeenPkg = prefs.getString("seen_pkg", null),
        lastSeenAt = prefs.getLong("seen_at", 0L),
        overlayResult = prefs.getString("overlay_result", null),
        overlayAt = prefs.getLong("overlay_at", 0L),
    )

    // ---- Customisation ----

    fun colorIndex(): Int = prefs.getInt("color", 0)

    fun setColorIndex(index: Int) {
        prefs.edit().putInt("color", index).apply()
        refreshWidget()
    }

    /** Small bonus for setting things up, so the blob grows on day one. */
    fun claimWelcomeXpOnce() {
        if (!prefs.getBoolean("welcome", false)) {
            prefs.edit().putBoolean("welcome", true).apply()
            addXp(20)
            refreshWidget()
        }
    }
}

object BlobLevel {
    /** Total XP needed to reach [level]: 0, 50, 150, 300, 500, ... */
    fun xpToReach(level: Int): Int = 25 * (level - 1) * level

    fun levelFor(xp: Int): Int {
        var level = 1
        while (xpToReach(level + 1) <= xp) level++
        return level
    }

    /** Progress 0..1 from the current level to the next one. */
    fun progress(xp: Int): Float {
        val level = levelFor(xp)
        val start = xpToReach(level)
        val end = xpToReach(level + 1)
        return (xp - start).toFloat() / (end - start)
    }
}
