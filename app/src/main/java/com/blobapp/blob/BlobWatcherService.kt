package com.blobapp.blob

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.inputmethod.InputMethodManager

/**
 * Notices when an app comes to the front. If it is one the user chose to limit,
 * Blob's pause screen is drawn on top of it (see [PauseOverlay]).
 *
 * It only reads the package name of the app in front (e.g. "com.instagram.android"),
 * never the content of the screen.
 */
class BlobWatcherService : AccessibilityService() {

    private lateinit var store: BlobStore
    private var lastPackage: String? = null
    private var ignoredPackages: Set<String> = emptySet()
    private var overlay: PauseOverlay? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        store = BlobStore(this)
        overlay = PauseOverlay(this)
        refreshIgnoredPackages()
        store.noteWatcherConnected()
    }

    override fun onDestroy() {
        overlay?.hide()
        overlay = null
        super.onDestroy()
    }

    /** Keyboards and the system UI show windows over apps; they must not count as "leaving" the app. */
    private fun refreshIgnoredPackages() {
        val keyboards = getSystemService(InputMethodManager::class.java)
            ?.enabledInputMethodList
            ?.map { it.packageName }
            ?.toSet()
            ?: emptySet()
        ignoredPackages = keyboards + setOf(packageName, "com.android.systemui", "android")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (!::store.isInitialized) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg in ignoredPackages || pkg == lastPackage) return
        lastPackage = pkg
        store.noteSeen(pkg)

        // Left the app some other way (e.g. home gesture) while Blob was showing.
        val pause = overlay
        if (pause != null && pause.isShowing && pause.target != pkg) pause.hide()

        store.processPendingRewards()
        store.checkFocusFinished()

        if (pkg in store.limitedApps() && !store.hasActivePass(pkg)) {
            store.recordOpenAttempt(pkg)
            pause?.show(pkg)
        }
    }

    override fun onInterrupt() = Unit
}
