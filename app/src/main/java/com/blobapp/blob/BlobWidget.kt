package com.blobapp.blob

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.format.DateFormat
import android.widget.RemoteViews
import java.util.Date

/**
 * The Mochi widget: just Mochi, in his colour and hat, with no background at all.
 * Tap him and he reacts like when you rub him in the house: eyes squeezed shut,
 * a big smile, blushing, with sparkles and hearts, then he settles again.
 *
 * Widgets only receive taps (never a finger moving), so rubbing and eye tracking
 * live in the house; the widget answers a tap.
 */
class BlobWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val store = BlobStore(context)
        store.processPendingRewards()
        store.checkFocusFinished()
        appWidgetIds.forEach { BlobWidget.draw(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == BlobWidget.ACTION_TAP) {
            val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) BlobWidget.react(context, id, goAsync())
            return
        }
        super.onReceive(context, intent)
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
    const val ACTION_TAP = "com.blobapp.blob.MOCHI_TAP"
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

    private const val PICTURE_PX = 300

    internal fun draw(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val store = BlobStore(context)
        Lang.ensure(context)
        val views = RemoteViews(context.packageName, R.layout.widget_blob)
        views.setImageViewBitmap(R.id.blob_image, MochiArt.bitmap(PICTURE_PX, store.color(), store.hat()))
        views.setContentDescription(R.id.blob_image, tr("${store.name()}. Tap to make them happy"))
        views.setOnClickPendingIntent(R.id.widget_root, tap(context, widgetId))
        manager.updateAppWidget(widgetId, views)
    }

    /** Plays Mochi's happy reaction on one widget: a few frames over about two and a half seconds. */
    internal fun react(context: Context, widgetId: Int, done: BroadcastReceiver.PendingResult) {
        val app = context.applicationContext
        Thread {
            try {
                val manager = AppWidgetManager.getInstance(app)
                val store = BlobStore(app)
                val color = store.color()
                val hat = store.hat()
                var t = 0L
                while (t <= 2400L) {
                    val views = RemoteViews(app.packageName, R.layout.widget_blob)
                    views.setImageViewBitmap(R.id.blob_image, MochiArt.bitmap(PICTURE_PX, color, hat, MochiArt.Face.RUB, sparkleMillis = t))
                    manager.partiallyUpdateAppWidget(widgetId, views)
                    Thread.sleep(200)
                    t += 200
                }
                draw(app, manager, widgetId)
            } catch (_: Exception) {
                // the widget went away: nothing to do
            } finally {
                done.finish()
            }
        }.start()
    }

    private fun tap(context: Context, widgetId: Int): PendingIntent {
        val intent = Intent(context, BlobWidgetProvider::class.java)
            .setAction(ACTION_TAP)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        return PendingIntent.getBroadcast(context, 1000 + widgetId, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    internal fun drawFocus(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val store = BlobStore(context)
        Lang.ensure(context)
        val focus = store.focus()
        val views = RemoteViews(context.packageName, R.layout.widget_focus)
        val mood = if (focus.running) BlobMood.FOCUSED else BlobMood.CALM
        views.setImageViewBitmap(R.id.focus_blob, BlobBitmap.render(160, store.level(), mood, store.color(), store.hat()))
        views.setContentDescription(R.id.focus_blob, store.name())
        val label = when {
            focus.running -> {
                val at = DateFormat.getTimeFormat(context).format(Date(focus.endAt))
                "Focusing · until $at"
            }
            focus.paused -> "Focus paused"
            else -> "Focus with ${store.name()}"
        }
        views.setTextViewText(R.id.focus_button, tr(label))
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
}
