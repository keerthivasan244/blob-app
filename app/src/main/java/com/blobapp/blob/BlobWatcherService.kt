package com.blobapp.blob

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.inputmethod.InputMethodManager

/**
 * Notices when an app comes to the front. If it is one the user chose to limit,
 * Blob's pause screen is shown on top of it.
 *
 * It only reads the package name of the app in front (e.g. "com.instagram.android"),
 * never the content of the screen.
 */
class BlobWatcherService : AccessibilityService() {

    private lateinit var store: BlobStore
    private var lastPackage: String? = null
    private var ignoredPackages: Set<String> = emptySet()

    override fun onServiceConnected() {
        super.onServiceConnected()
        store = BlobStore(this)
        refreshIgnoredPackages()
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

        store.processPendingRewards()

        if (pkg in store.limitedApps() && !store.hasActivePass(pkg)) {
            store.recordOpenAttempt(pkg)
            showPause(pkg)
        }
    }

    private fun showPause(pkg: String) {
        val intent = Intent(this, PauseActivity::class.java).apply {
            putExtra(PauseActivity.EXTRA_PACKAGE, pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        }
        // Android lets accessibility services start screens from the background.
        startActivity(intent)
    }

    override fun onInterrupt() = Unit
}
