package com.blobapp.blob

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import java.util.Date

/**
 * The home-screen widget: a picture of your blob in its current mood and outfit,
 * its name and level, an XP bar and a line about today. Tapping it opens Blob.
 *
 * It refreshes whenever Blob's data changes (see [BlobWidget.refresh]) and every
 * 30 minutes, so night-time sleepiness and finished rewards show up on their own.
 */
class BlobWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val store = BlobStore(context)
        store.processPendingRewards()
        store.checkFocusFinished()
        appWidgetIds.forEach { BlobWidget.draw(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        BlobWidget.draw(context, manager, appWidgetId) // resized
    }
}

/** A one-tap "Focus 25 min" shortcut that opens Blob and starts a session. */
class FocusWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { BlobWidget.drawFocus(context, manager, it) }
    }
}

object BlobWidget {

    const val EXTRA_TAB = "tab"
    const val EXTRA_START_FOCUS = "start_focus"

    private fun provider(context: Context) = ComponentName(context, BlobWidgetProvider::class.java)
    private fun focusProvider(context: Context) = ComponentName(context, FocusWidgetProvider::class.java)

    /** Redraw every Blob widget on the home screen. Cheap; call after any change. */
    fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context) ?: return
        try {
            manager.getAppWidgetIds(provider(context)).forEach { draw(context, manager, it) }
            manager.getAppWidgetIds(focusProvider(context)).forEach { drawFocus(context, manager, it) }
        } catch (_: Exception) {
            // No launcher or no widgets: nothing to draw.
        }
    }

    fun isOnHomeScreen(context: Context): Boolean = try {
        AppWidgetManager.getInstance(context).getAppWidgetIds(provider(context)).isNotEmpty()
    } catch (_: Exception) {
        false
    }

    /** Asks the launcher to place a widget. Returns false if the launcher doesn't support it. */
    fun requestPin(context: Context, focus: Boolean = false): Boolean {
        val manager = AppWidgetManager.getInstance(context) ?: return false
        if (!manager.isRequestPinAppWidgetSupported) return false
        return manager.requestPinAppWidget(if (focus) focusProvider(context) else provider(context), null, null)
    }

    internal fun draw(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val store = BlobStore(context)
        val xp = store.xp()
        val level = BlobLevel.levelFor(xp)
        val watcherOn = PhoneAccess.isWatcherEnabled(context)
        val mood = BlobMoods.current(context, store)

        // Small widgets (around 2x1 or 1x1) show only the blob and level.
        val options = manager.getAppWidgetOptions(widgetId)
        val minHeightDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0) ?: 0
        val compact = minHeightDp in 1 until 140

        val views = RemoteViews(context.packageName, R.layout.widget_blob)
        views.setImageViewBitmap(R.id.blob_image, BlobBitmap.render(320, level, mood, store.color(), store.hat()))
        views.setTextViewText(R.id.level_text, if (compact) "Lv $level" else "${store.name()} · Level $level")
        views.setProgressBar(R.id.xp_bar, 100, (BlobLevel.progress(xp) * 100).toInt(), false)
        views.setTextViewText(R.id.stats_text, statsLine(context, store, mood, watcherOn))

        val detail = if (compact) View.GONE else View.VISIBLE
        views.setViewVisibility(R.id.xp_bar, detail)
        views.setViewVisibility(R.id.stats_text, detail)
        views.setOnClickPendingIntent(R.id.widget_root, openApp(context, 0, null, false))

        manager.updateAppWidget(widgetId, views)
    }

    internal fun drawFocus(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val store = BlobStore(context)
        val focus = store.focus()
        val views = RemoteViews(context.packageName, R.layout.widget_focus)
        val mood = if (focus.running) BlobMood.FOCUSED else BlobMood.CALM
        views.setImageViewBitmap(R.id.focus_blob, BlobBitmap.render(160, store.level(), mood, store.color(), store.hat()))
        val label = when {
            focus.running -> {
                val at = DateFormat.getTimeFormat(context).format(Date(focus.endAt))
                "Focusing · until $at"
            }
            focus.paused -> "Focus paused"
            else -> "Focus with ${store.name()}"
        }
        views.setTextViewText(R.id.focus_button, label)
        views.setOnClickPendingIntent(R.id.focus_root, openApp(context, 1, "focus", !focus.active))
        manager.updateAppWidget(widgetId, views)
    }

    private fun openApp(context: Context, requestCode: Int, tab: String?, startFocus: Boolean): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        if (tab != null) intent.putExtra(EXTRA_TAB, tab)
        if (startFocus) intent.putExtra(EXTRA_START_FOCUS, 25)
        return PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun statsLine(context: Context, store: BlobStore, mood: BlobMood, watcherOn: Boolean): String {
        if (!watcherOn) return BlobMoods.line(mood, watcherOn = false)
        val focus = store.focus()
        if (focus.running) {
            val at = DateFormat.getTimeFormat(context).format(Date(focus.endAt))
            return "Focusing until $at"
        }
        val pending = store.pendingRewards().firstOrNull()
        if (pending != null) {
            // A clock time, because widgets don't redraw every minute.
            val at = DateFormat.getTimeFormat(context).format(Date(pending.dueAtMillis))
            return "+${BlobStore.RESIST_XP} XP at $at"
        }
        val resisted = store.resistedToday()
        val tasks = store.todaysTasks()
        val done = tasks.count { it.done }
        return when {
            tasks.isNotEmpty() && done < tasks.size -> "$done of ${tasks.size} tasks done"
            resisted > 0 -> "$resisted walk-away${if (resisted == 1) "" else "s"} today"
            else -> BlobMoods.line(mood, watcherOn = true)
        }
    }
}
