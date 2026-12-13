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
 * The home-screen widget: a picture of your blob in its current mood, your level,
 * an XP bar and today's progress. Tapping it opens Blob.
 *
 * It refreshes whenever Blob's data changes (see [BlobWidget.refresh]) and every
 * 30 minutes, so night-time sleepiness and finished rewards show up on their own.
 */
class BlobWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        // Pays out finished rewards; this refreshes widgets itself when it grants XP.
        BlobStore(context).processPendingRewards()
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

object BlobWidget {

    private fun provider(context: Context) = ComponentName(context, BlobWidgetProvider::class.java)

    /** Redraw every Blob widget on the home screen. Cheap; call after any change. */
    fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context) ?: return
        val ids = try {
            manager.getAppWidgetIds(provider(context))
        } catch (_: Exception) {
            return
        }
        ids.forEach { draw(context, manager, it) }
    }

    fun isOnHomeScreen(context: Context): Boolean = try {
        AppWidgetManager.getInstance(context).getAppWidgetIds(provider(context)).isNotEmpty()
    } catch (_: Exception) {
        false
    }

    /** Asks the launcher to place the widget. Returns false if the launcher doesn't support it. */
    fun requestPin(context: Context): Boolean {
        val manager = AppWidgetManager.getInstance(context) ?: return false
        if (!manager.isRequestPinAppWidgetSupported) return false
        return manager.requestPinAppWidget(provider(context), null, null)
    }

    internal fun draw(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val store = BlobStore(context)
        val xp = store.xp()
        val level = BlobLevel.levelFor(xp)
        val watcherOn = PhoneAccess.isWatcherEnabled(context)
        val mood = BlobMoods.current(context, store)
        val color = BlobColors[store.colorIndex() % BlobColors.size]

        // Small widgets (around 2x1 or 1x1) show only the blob and level.
        val options = manager.getAppWidgetOptions(widgetId)
        val minHeightDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0) ?: 0
        val compact = minHeightDp in 1 until 140

        val views = RemoteViews(context.packageName, R.layout.widget_blob)
        views.setImageViewBitmap(R.id.blob_image, BlobBitmap.render(320, level, mood, color))
        views.setTextViewText(R.id.level_text, "Level $level")
        views.setProgressBar(R.id.xp_bar, 100, (BlobLevel.progress(xp) * 100).toInt(), false)
        views.setTextViewText(R.id.stats_text, statsLine(context, store, mood, watcherOn))

        val detail = if (compact) View.GONE else View.VISIBLE
        views.setViewVisibility(R.id.xp_bar, detail)
        views.setViewVisibility(R.id.stats_text, detail)

        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        views.setOnClickPendingIntent(R.id.widget_root, open)

        manager.updateAppWidget(widgetId, views)
    }

    private fun statsLine(context: Context, store: BlobStore, mood: BlobMood, watcherOn: Boolean): String {
        if (!watcherOn) return BlobMoods.line(mood, watcherOn = false)
        val pending = store.pendingRewards().firstOrNull()
        if (pending != null) {
            // A clock time, because widgets don't redraw every minute.
            val at = DateFormat.getTimeFormat(context).format(Date(pending.dueAtMillis))
            return "⏳ +${BlobStore.RESIST_XP} XP at $at"
        }
        val resisted = store.resistedToday()
        val pauses = store.attemptsToday()
        return when {
            resisted > 0 -> "💪 $resisted walk-away${if (resisted == 1) "" else "s"} today"
            pauses > 0 -> "🛑 $pauses pause${if (pauses == 1) "" else "s"} today"
            else -> BlobMoods.line(mood, watcherOn = true)
        }
    }
}
