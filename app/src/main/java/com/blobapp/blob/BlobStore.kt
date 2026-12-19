package com.blobapp.blob

import android.content.Context
import androidx.compose.runtime.mutableIntStateOf
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** Bumped whenever stored data changes, so open screens redraw. */
object BlobState {
    val version = mutableIntStateOf(0)
    fun bump() { version.intValue++ }
}

data class BlobTask(val id: Long, val title: String, val tag: String, val xp: Int, val doneDay: String?) {
    val done: Boolean get() = doneDay != null
}

data class DayStats(
    val day: LocalDate,
    val attempts: Int,
    val resisted: Int,
    val focusMinutes: Int,
    val tasksDone: Int,
    val xpGained: Int,
)

data class FocusState(
    val running: Boolean,
    val paused: Boolean,
    val endAt: Long,
    val leftMillis: Long,
    val totalMinutes: Int,
    val task: String?,
) {
    val active: Boolean get() = running || paused
    fun remainingMillis(now: Long = System.currentTimeMillis()): Long =
        if (paused) leftMillis else (endAt - now).coerceAtLeast(0L)
}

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

    companion object {
        const val RESIST_XP = 10
        const val DAILY_RESIST_XP_CAP = 100
        const val RESIST_HOLD_MINUTES = 20L
        const val TASK_XP = 15
        const val FOCUS_BONUS_XP = 10
        const val START_COINS = 20
        /** Today's deal: this much off, in percent. */
        const val DEAL_OFF = 30
        const val TASK_COINS = 3
        const val FOCUS_COINS = 10
        const val WALK_AWAY_COINS = 5
        /** Renames after the first naming: two are free, then each costs coins. */
        const val FREE_RENAMES = 2
        const val RENAME_COINS = 30
        const val MINUTES_SAVED_PER_WALK_AWAY = 10
        const val BUD_STREAK_DAYS = 30
        private const val HOLD_MILLIS = RESIST_HOLD_MINUTES * 60_000L
    }

    private fun now() = System.currentTimeMillis()
    private fun today() = LocalDate.now().toString()

    /** Tell open screens and the widget that something changed. */
    private fun changed() {
        BlobState.bump()
        BlobWidget.refresh(appContext)
    }

    // ---- Profile ----

    fun isOnboarded(): Boolean = prefs.getBoolean("onboarded", false)

    fun setOnboarded() {
        prefs.edit().putBoolean("onboarded", true).apply()
        changed()
    }

    fun name(): String = prefs.getString("name", null)?.takeIf { it.isNotBlank() } ?: "Mochi"

    /** Sets the name with no charge (used when you first name your blob). */
    fun setName(name: String) {
        prefs.edit().putString("name", name.trim().take(16)).apply()
        changed()
    }

    fun freeRenamesLeft(): Int = (FREE_RENAMES - prefs.getInt("renames_used", 0)).coerceAtLeast(0)

    /** What the next rename costs in coins: nothing while free renames are left. */
    fun renameCost(): Int = if (freeRenamesLeft() > 0) 0 else RENAME_COINS

    /**
     * Renames the blob from the wardrobe. The first [FREE_RENAMES] are free; after that each costs
     * [RENAME_COINS]. Returns false (and changes nothing) if there are not enough coins.
     */
    fun rename(name: String): Boolean {
        val clean = name.trim().take(16)
        if (clean.isEmpty()) return false
        if (clean == name()) return true
        val free = freeRenamesLeft() > 0
        if (!free && coins() < RENAME_COINS) return false
        val e = prefs.edit().putString("name", clean)
        if (free) e.putInt("renames_used", prefs.getInt("renames_used", 0) + 1) else e.putInt("coins", coins() - RENAME_COINS)
        e.apply()
        changed()
        return true
    }

    fun color(): BlobColor {
        val id = prefs.getString("color_id", null)
        return BlobColors.firstOrNull { it.id == id } ?: BlobColors[0]
    }

    fun setColor(id: String) {
        prefs.edit().putString("color_id", id).apply()
        changed()
    }

    fun hat(): BlobHat = runCatching { BlobHat.valueOf(prefs.getString("hat", "NONE")!!) }.getOrDefault(BlobHat.NONE)

    fun setHat(hat: BlobHat) {
        prefs.edit().putString("hat", hat.name).apply()
        changed()
    }

    // ---- XP and level ----

    fun xp(): Int = prefs.getInt("xp", 0)

    fun level(): Int = BlobLevel.levelFor(xp())

    private fun gainXp(amount: Int) {
        if (amount == 0) return
        val day = today()
        prefs.edit()
            .putInt("xp", (xp() + amount).coerceAtLeast(0))
            .putInt("xp_gain_$day", xpGained(LocalDate.now()) + amount)
            .apply()
    }

    // ---- Coins and the house shop ----
    // Coins come from the same good habits as XP: +3 a task, +10 a finished focus
    // session, +5 a walk-away. They buy things for Mochi's house.

    fun coins(): Int {
        if (!prefs.getBoolean("coins_started", false)) {
            prefs.edit().putBoolean("coins_started", true).putInt("coins", START_COINS).apply()
        }
        return prefs.getInt("coins", 0)
    }

    private fun addCoins(amount: Int) {
        if (amount == 0) return
        val now = coins()
        prefs.edit().putInt("coins", (now + amount).coerceAtLeast(0)).apply()
    }

    fun ownedItems(): Set<String> = prefs.getStringSet("owned_items", null)?.toSet() ?: emptySet()

    /**
     * Today's deal: one thing you can already buy, at [DEAL_OFF] percent off until midnight.
     * Picked once a day and kept, so buying it doesn't bring another deal the same day.
     */
    fun dealToday(): ShopItem? {
        val day = today()
        if (prefs.getString("deal_day", null) != day) {
            val owned = ownedItems()
            val level = level()
            val open = HouseShop.filter { it.id !in owned && it.level <= level }
            val pick = if (open.isEmpty()) null else open[Math.floorMod(LocalDate.now().toEpochDay() * 7 + 3, open.size.toLong()).toInt()]
            prefs.edit().putString("deal_day", day).putString("deal_id", pick?.id ?: "").apply()
        }
        val id = prefs.getString("deal_id", "") ?: ""
        return HouseShop.firstOrNull { it.id == id }
    }

    /** What a thing costs today (less if it's today's deal). */
    fun priceOf(item: ShopItem): Int =
        if (dealToday()?.id == item.id) Math.round(item.price * (100 - DEAL_OFF) / 100f) else item.price

    /** Buys a house item. Returns false if it is already owned, still locked or too dear. */
    fun buy(item: ShopItem): Boolean {
        val price = priceOf(item)
        if (item.id in ownedItems() || level() < item.level || coins() < price) return false
        prefs.edit()
            .putInt("coins", coins() - price)
            .putStringSet("owned_items", ownedItems() + item.id)
            .apply()
        changed()
        return true
    }

    /** Small bonus for setting things up, so the blob grows on day one. */
    fun claimWelcomeXpOnce() {
        if (!prefs.getBoolean("welcome", false)) {
            prefs.edit().putBoolean("welcome", true).apply()
            gainXp(20)
            changed()
        }
    }

    // ---- Guarded apps ----

    fun limitedApps(): Set<String> = prefs.getStringSet("limited", null)?.toSet() ?: emptySet()

    /** Apps the user has ever guarded; the Guard screen shows each with an on/off switch. */
    fun knownApps(): Set<String> = (prefs.getStringSet("known", null)?.toSet() ?: emptySet()) + limitedApps()

    fun setLimitedApps(packages: Set<String>) {
        prefs.edit()
            .putStringSet("limited", HashSet(packages))
            .putStringSet("known", HashSet(knownApps() + packages))
            .apply()
        changed()
    }

    fun setGuarded(pkg: String, on: Boolean) {
        setLimitedApps(if (on) limitedApps() + pkg else limitedApps() - pkg)
    }

    fun forgetApp(pkg: String) {
        prefs.edit()
            .putStringSet("limited", HashSet(limitedApps() - pkg))
            .putStringSet("known", HashSet(knownApps() - pkg))
            .apply()
        changed()
    }

    enum class Strength(val label: String, val first: Int, val second: Int, val after: Int) {
        GENTLE("Gentle", 5, 10, 15),
        FIRM("Firm", 10, 15, 20),
        STRICT("Strict", 15, 20, 30),
    }

    fun strength(): Strength = runCatching { Strength.valueOf(prefs.getString("strength", "GENTLE")!!) }.getOrDefault(Strength.GENTLE)

    fun setStrength(strength: Strength) {
        prefs.edit().putString("strength", strength.name).apply()
        changed()
    }

    /** How long the pause lasts; it grows with each open of the same app today. */
    fun pauseSeconds(opensToday: Int): Int {
        val s = strength()
        return when {
            opensToday <= 1 -> s.first
            opensToday == 2 -> s.second
            else -> s.after
        }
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
        changed()
    }

    fun opensToday(pkg: String): Int = prefs.getInt("opens_${today()}_$pkg", 0)

    fun attemptsToday(): Int = attempts(LocalDate.now())

    fun resistedToday(): Int = resisted(LocalDate.now())

    fun resistedToday(pkg: String): Int = prefs.getInt("resisted_${today()}_$pkg", 0)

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
        changed()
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
        val day = today()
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
                    editor.putInt("resisted_${day}_$pkg", resistedToday(pkg) + 1)
                    iterator.remove()
                }
            }
        }
        editor.putStringSet("pending", pending)
        if (resistedCount > 0) editor.putInt("resisted_$day", resistedToday() + resistedCount)
        if (granted > 0) editor.putInt("resist_xp_$day", resistXpToday() + granted)
        editor.apply()
        gainXp(granted)
        addCoins(resistedCount * WALK_AWAY_COINS)
        if (pending.size != countBefore) changed()
        return granted
    }

    // ---- Task tags ----

    /** Your task tags in order: the four starters, then any you made. Each has its own colour. */
    fun tags(): List<TaskTag> {
        val raw = prefs.getString("task_tags", null) ?: return TaskTag.DEFAULTS
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i -> arr.getJSONObject(i).let { TaskTag(it.getString("name"), it.getInt("color")) } }
        }.getOrDefault(TaskTag.DEFAULTS)
    }

    private fun saveTags(tags: List<TaskTag>) {
        val arr = JSONArray()
        tags.forEach { arr.put(JSONObject().put("name", it.name).put("color", it.color)) }
        prefs.edit().putString("task_tags", arr.toString()).apply()
        changed()
    }

    /** Why a tag can't be saved as it is, or null if it can. [editing] is the tag being changed. */
    fun tagProblem(name: String, color: Int, editing: String? = null): String? {
        val clean = name.trim()
        val others = tags().filter { it.name != editing }
        return when {
            clean.isEmpty() -> "Give your tag a name"
            others.any { it.name.equals(clean, ignoreCase = true) } -> "You already have a tag called $clean"
            others.any { it.color == color } -> "That colour is already used"
            else -> null
        }
    }

    fun addTag(name: String, color: Int): Boolean {
        if (tagProblem(name, color) != null) return false
        saveTags(tags() + TaskTag(name.trim().take(TaskTag.MAX_NAME), color))
        return true
    }

    /** Renames and recolours a tag; its tasks follow the new name. */
    fun updateTag(old: String, name: String, color: Int): Boolean {
        if (tagProblem(name, color, editing = old) != null) return false
        val clean = name.trim().take(TaskTag.MAX_NAME)
        saveTags(tags().map { if (it.name == old) TaskTag(clean, color) else it })
        if (clean != old) {
            val tasks = loadTasks()
            saveTasks(tasks.map { if (it.tag == old) it.copy(tag = clean) else it })
        }
        return true
    }

    /** Removes a tag. Its tasks stay, without a tag. */
    fun deleteTag(name: String) {
        saveTags(tags().filter { it.name != name })
        val tasks = loadTasks()
        if (tasks.any { it.tag == name }) saveTasks(tasks.map { if (it.tag == name) it.copy(tag = "") else it })
    }

    // ---- Tasks ----

    private fun loadTasks(): MutableList<BlobTask> {
        val raw = prefs.getString("tasks", null) ?: return mutableListOf()
        return runCatching {
            val arr = JSONArray(raw)
            MutableList(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                BlobTask(
                    id = o.getLong("id"),
                    title = o.getString("title"),
                    tag = o.optString("tag", ""),
                    xp = o.optInt("xp", TASK_XP),
                    doneDay = if (o.isNull("done")) null else o.optString("done").ifBlank { null },
                )
            }
        }.getOrDefault(mutableListOf())
    }

    private fun saveTasks(tasks: List<BlobTask>) {
        val arr = JSONArray()
        tasks.forEach { t ->
            arr.put(
                JSONObject()
                    .put("id", t.id).put("title", t.title).put("tag", t.tag).put("xp", t.xp)
                    .put("done", t.doneDay ?: JSONObject.NULL)
            )
        }
        prefs.edit().putString("tasks", arr.toString()).apply()
    }

    /** Open tasks, plus the ones finished today. Tasks finished on earlier days drop off. */
    fun todaysTasks(): List<BlobTask> {
        val day = today()
        return loadTasks().filter { it.doneDay == null || it.doneDay == day }
    }

    fun addTask(title: String, tag: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val tasks = loadTasks()
        tasks.add(BlobTask(now(), clean.take(80), tag, TASK_XP, null))
        saveTasks(tasks)
        changed()
    }

    fun toggleTask(id: Long) {
        val tasks = loadTasks()
        val i = tasks.indexOfFirst { it.id == id }
        if (i < 0) return
        val t = tasks[i]
        val day = today()
        val doneKey = "tasks_done_$day"
        if (t.doneDay == null) {
            tasks[i] = t.copy(doneDay = day)
            prefs.edit().putInt(doneKey, prefs.getInt(doneKey, 0) + 1).apply()
            gainXp(t.xp)
            addCoins(TASK_COINS)
        } else {
            tasks[i] = t.copy(doneDay = null)
            if (t.doneDay == day) {
                prefs.edit().putInt(doneKey, (prefs.getInt(doneKey, 0) - 1).coerceAtLeast(0)).apply()
                gainXp(-t.xp)
                addCoins(-TASK_COINS)
            }
        }
        saveTasks(tasks)
        changed()
    }

    fun deleteTask(id: Long) {
        saveTasks(loadTasks().filterNot { it.id == id })
        changed()
    }

    fun firstOpenTask(): BlobTask? = todaysTasks().firstOrNull { !it.done }

    // ---- Focus sessions ----

    fun focus(): FocusState {
        val end = prefs.getLong("focus_end", 0L)
        val paused = prefs.getBoolean("focus_paused", false)
        return FocusState(
            running = !paused && end > 0L,
            paused = paused,
            endAt = end,
            leftMillis = prefs.getLong("focus_left", 0L),
            totalMinutes = prefs.getInt("focus_total", 0),
            task = prefs.getString("focus_task", null),
        )
    }

    fun startFocus(minutes: Int, task: String?) {
        val end = now() + minutes * 60_000L
        prefs.edit()
            .putLong("focus_end", end)
            .putBoolean("focus_paused", false)
            .putLong("focus_left", 0L)
            .putInt("focus_total", minutes)
            .putString("focus_task", task)
            .apply()
        FocusAlarm.schedule(appContext, end)
        changed()
    }

    fun pauseFocus() {
        val f = focus()
        if (!f.running) return
        prefs.edit()
            .putBoolean("focus_paused", true)
            .putLong("focus_left", f.remainingMillis(now()))
            .apply()
        FocusAlarm.cancel(appContext)
        changed()
    }

    fun resumeFocus() {
        val f = focus()
        if (!f.paused) return
        val end = now() + f.leftMillis
        prefs.edit().putBoolean("focus_paused", false).putLong("focus_end", end).apply()
        FocusAlarm.schedule(appContext, end)
        changed()
    }

    fun addFocusMinutes(minutes: Int) {
        val f = focus()
        if (!f.active) return
        val edit = prefs.edit().putInt("focus_total", f.totalMinutes + minutes)
        if (f.paused) {
            edit.putLong("focus_left", f.leftMillis + minutes * 60_000L).apply()
        } else {
            val end = f.endAt + minutes * 60_000L
            edit.putLong("focus_end", end).apply()
            FocusAlarm.schedule(appContext, end)
        }
        changed()
    }

    private fun clearFocus() {
        prefs.edit()
            .remove("focus_end").remove("focus_paused").remove("focus_left")
            .remove("focus_total").remove("focus_task")
            .apply()
        FocusAlarm.cancel(appContext)
    }

    private fun creditFocus(minutes: Int, bonus: Int): Int {
        val day = today()
        prefs.edit()
            .putInt("focus_min_$day", prefs.getInt("focus_min_$day", 0) + minutes)
            .putInt("focus_sessions_$day", prefs.getInt("focus_sessions_$day", 0) + 1)
            .apply()
        val xp = minutes / 5 + bonus
        gainXp(xp)
        if (bonus > 0) addCoins(FOCUS_COINS)
        return xp
    }

    /** Stops early: the minutes done still count, without the finishing bonus. Returns minutes done. */
    fun endFocusEarly(): Int {
        val f = focus()
        if (!f.active) return 0
        val doneMillis = f.totalMinutes * 60_000L - f.remainingMillis(now())
        val minutes = (doneMillis / 60_000L).toInt().coerceIn(0, f.totalMinutes)
        clearFocus()
        if (minutes > 0) creditFocus(minutes, 0)
        changed()
        return minutes
    }

    /** If the running session has reached its end, credit it in full. Returns minutes credited (0 if not finished). */
    fun checkFocusFinished(): Int {
        val f = focus()
        if (!f.running || f.endAt > now()) return 0
        val minutes = f.totalMinutes
        clearFocus()
        creditFocus(minutes, FOCUS_BONUS_XP)
        changed()
        return minutes
    }

    fun focusSessionsToday(): Int = prefs.getInt("focus_sessions_${today()}", 0)

    // ---- History ----

    /** The first day Blob was on this phone: the history goes back no further. */
    fun firstDay(): LocalDate {
        prefs.getString("first_day", null)?.let { return LocalDate.parse(it) }
        val installed = runCatching {
            appContext.packageManager.getPackageInfo(appContext.packageName, 0).firstInstallTime
        }.getOrDefault(System.currentTimeMillis())
        val day = java.time.Instant.ofEpochMilli(installed).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        prefs.edit().putString("first_day", day.toString()).apply()
        return day
    }

    fun attempts(day: LocalDate): Int = prefs.getInt("attempts_$day", 0)
    fun resisted(day: LocalDate): Int = prefs.getInt("resisted_$day", 0)
    fun focusMinutes(day: LocalDate): Int = prefs.getInt("focus_min_$day", 0)
    fun tasksDone(day: LocalDate): Int = prefs.getInt("tasks_done_$day", 0)
    fun xpGained(day: LocalDate): Int = prefs.getInt("xp_gain_$day", 0)

    fun stats(day: LocalDate) = DayStats(day, attempts(day), resisted(day), focusMinutes(day), tasksDone(day), xpGained(day))

    /** The last [n] days, oldest first, ending today. */
    fun lastDays(n: Int = 7): List<DayStats> {
        val today = LocalDate.now()
        return (n - 1 downTo 0).map { stats(today.minusDays(it.toLong())) }
    }

    /** Days in a row (ending today, or yesterday if today has nothing yet) with any good deed. */
    fun streak(): Int {
        fun good(d: LocalDate) = resisted(d) > 0 || focusMinutes(d) > 0 || tasksDone(d) > 0
        var day = LocalDate.now()
        if (!good(day)) day = day.minusDays(1)
        var count = 0
        while (good(day) && count < 3650) {
            count++
            day = day.minusDays(1)
        }
        return count
    }

    // ---- Diagnostics, shown in Guard settings to help with setup ----

    fun noteWatcherConnected() {
        prefs.edit().putLong("watcher_connected_at", now()).apply()
        changed() // the blob wakes up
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

/** Which shelf of the shop a thing is on. */
enum class ShopShelf(val label: String) { COSY("Cosy"), GLOW("Glow"), FUN("Fun") }

/** How rare a thing is, by its price: the dearer, the rarer. */
enum class Rarity(val label: String) { COMMON("Common"), RARE("Rare"), EPIC("Epic"), LEGENDARY("Legendary") }

/**
 * A thing for Mochi's house. Each one shows up in the house once bought: [floor] is "g" (ground)
 * or "f" (upstairs), and [alive] things move. Its picture is res/drawable/shop_<id>.xml, made
 * with its drawing in the house by design/house/items.py.
 */
data class ShopItem(
    val id: String,
    val name: String,
    val price: Int,
    val level: Int,
    val description: String,
    val shelf: ShopShelf,
    val floor: String,
    val alive: Boolean = false,
) {
    val rarity: Rarity
        get() = when {
            price <= 60 -> Rarity.COMMON
            price <= 150 -> Rarity.RARE
            price <= 300 -> Rarity.EPIC
            else -> Rarity.LEGENDARY
        }
    val where: String get() = if (floor == "f") "Upstairs" else "Ground floor"
}

val HouseShop = listOf(
    ShopItem("cactus", "Cactus pal", 25, 1, "A tiny smiling cactus and a flower on the bedroom window sill.", ShopShelf.COSY, "f"),
    ShopItem("balloons", "Party balloons", 35, 1, "Three balloons tied to the toolbox. They bob about all day.", ShopShelf.FUN, "f", alive = true),
    ShopItem("sunny", "Sunny wallpaper", 60, 1, "Warm yellow walls in the study.", ShopShelf.COSY, "g"),
    ShopItem("bookshelf", "Bookshelf", 70, 1, "Books, a globe and a little plant on the wall by the stairs.", ShopShelf.COSY, "g"),
    ShopItem("lights", "Fairy lights", 80, 1, "Strung along the ceiling. They glow at night.", ShopShelf.GLOW, "g", alive = true),
    ShopItem("glowstars", "Glow stars", 65, 2, "Stars and a moon on the bedroom walls. They shine in the dark.", ShopShelf.GLOW, "f", alive = true),
    ShopItem("starrug", "Star rug", 90, 2, "A soft rug with gold stars, right where your blob stands.", ShopShelf.COSY, "g"),
    ShopItem("beanbag", "Beanbag", 100, 2, "A squishy purple beanbag for lazy afternoons.", ShopShelf.COSY, "f"),
    ShopItem("portrait", "Golden portrait", 110, 2, "A painting of your blob in its own colour, in a gold frame.", ShopShelf.COSY, "g"),
    ShopItem("lavalamp", "Lava lamp", 130, 3, "Slow glowing blobs drift up and down on the desk.", ShopShelf.GLOW, "g", alive = true),
    ShopItem("neon", "Neon heart", 140, 3, "A pink neon heart in the bedroom. It glows brightest at night.", ShopShelf.GLOW, "f", alive = true),
    ShopItem("fishbowl", "Goldfish", 160, 3, "A goldfish of your own. It swims and blows bubbles all day.", ShopShelf.FUN, "g", alive = true),
    ShopItem("record", "Record player", 180, 4, "Spins a record and sends little music notes into the air.", ShopShelf.FUN, "f", alive = true),
    ShopItem("moonlamp", "Moon lamp", 200, 4, "A sleepy moon that hangs from the ceiling and glows at night.", ShopShelf.GLOW, "f", alive = true),
    ShopItem("kitty", "Sleepy kitty", 240, 5, "A ginger cat that naps on the bed, breathing softly and dreaming.", ShopShelf.FUN, "f", alive = true),
    ShopItem("disco", "Disco ball", 280, 5, "Hangs in the study and throws sparkles of colour round the room.", ShopShelf.GLOW, "g", alive = true),
    ShopItem("trophy", "Golden blob", 500, 7, "A solid gold statue of your blob on the fridge. Only for focus legends.", ShopShelf.FUN, "g", alive = true),
)
