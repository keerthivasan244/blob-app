package com.blobapp.blob

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import java.time.LocalDate
import java.time.ZoneId

/** Checks for the two permissions Blob needs, and opens the right settings screens. */
object PhoneAccess {

    fun isWatcherEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val me = ComponentName(context, BlobWatcherService::class.java)
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == me }
    }

    fun hasUsageAccess(context: Context): Boolean {
        val ops = context.getSystemService(AppOpsManager::class.java) ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ops.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
            )
        } else {
            legacyCheckOp(ops, context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    @Suppress("DEPRECATION")
    private fun legacyCheckOp(ops: AppOpsManager, pkg: String): Int =
        ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), pkg)

    fun openAccessibilitySettings(context: Context) =
        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

    /** The person agreed to the Blob Watcher disclosure (shown before Accessibility settings). */
    fun hasWatcherConsent(context: Context): Boolean =
        context.getSharedPreferences("blob_access", Context.MODE_PRIVATE).getBoolean("watcher_consent", false)

    fun setWatcherConsent(context: Context, agreed: Boolean) =
        context.getSharedPreferences("blob_access", Context.MODE_PRIVATE).edit().putBoolean("watcher_consent", agreed).apply()

    /** Installed from Google Play: Android's "restricted settings" step doesn't apply then. */
    fun fromPlayStore(context: Context): Boolean = try {
        val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getInstallerPackageName(context.packageName)
        }
        installer == "com.android.vending"
    } catch (_: Exception) {
        false
    }

    fun openUsageAccessSettings(context: Context) =
        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))

    /** App info page, where Android 13+ hides "Allow restricted settings" in the ⋮ menu. */
    fun openAppInfo(context: Context) = context.startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
    )

    fun appLabel(context: Context, pkg: String): String = try {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
    } catch (e: PackageManager.NameNotFoundException) {
        pkg
    }

    data class LaunchableApp(val pkg: String, val label: String, val icon: ImageBitmap)

    private val commonDistractions = listOf(
        "com.instagram.android",
        "com.zhiliaoapp.musically",
        "com.ss.android.ugc.trill",
        "com.google.android.youtube",
        "com.facebook.katana",
        "com.twitter.android",
        "com.snapchat.android",
        "com.reddit.frontpage",
        "com.pinterest",
        "com.netflix.mediaclient",
    )

    /** Every app with a launcher icon, common distractions first. Slow: call off the main thread. */
    fun launchableApps(context: Context): List<LaunchableApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        val activities = pm.queryIntentActivities(intent, 0)
        return activities
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .map {
                LaunchableApp(
                    pkg = it.activityInfo.packageName,
                    label = it.loadLabel(pm).toString(),
                    icon = it.loadIcon(pm).toBitmap(96, 96).asImageBitmap()
                )
            }
            .sortedWith(
                compareBy<LaunchableApp> {
                    val i = commonDistractions.indexOf(it.pkg)
                    if (i == -1) Int.MAX_VALUE else i
                }.thenBy { it.label.lowercase() }
            )
    }

    /** How many times each app was opened today, according to Android (needs usage access). */
    fun systemOpensToday(context: Context, packages: Set<String>): Map<String, Int> {
        if (!hasUsageAccess(context) || packages.isEmpty()) return emptyMap()
        val usm = context.getSystemService(UsageStatsManager::class.java) ?: return emptyMap()
        val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val events = usm.queryEvents(start, System.currentTimeMillis())
        val counts = mutableMapOf<String, Int>()
        val event = UsageEvents.Event()
        var lastPkg: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            @Suppress("DEPRECATION")
            if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                val pkg = event.packageName
                if (pkg != lastPkg && pkg in packages) {
                    counts[pkg] = (counts[pkg] ?: 0) + 1
                }
                if (pkg != context.packageName) lastPkg = pkg
            }
        }
        return counts
    }
}
