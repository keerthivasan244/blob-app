package com.blobapp.blob

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

/**
 * Draws the pause screen directly on top of the app that was opened, as an
 * accessibility overlay. Unlike opening a new screen from the background, Android
 * (Samsung included) does not block this, and it needs no extra permission.
 */
class PauseOverlay(private val service: AccessibilityService) {

    private val windowManager = service.getSystemService(WindowManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var root: FrameLayout? = null
    private var owner: OverlayLifecycleOwner? = null

    /** The app this overlay is currently covering, if any. */
    var target: String? = null
        private set

    val isShowing: Boolean get() = root != null

    fun show(pkg: String) {
        hide()
        val store = BlobStore(service)
        val lifecycleOwner = OverlayLifecycleOwner().also { it.start() }

        Lang.ensure(service)
        Settings.ensure(service)
        val compose = ComposeView(service).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setContent {
                BlobTheme {
                    PauseFlow(
                        pkg = pkg,
                        store = store,
                        onEnter = { minutes ->
                            store.grantPass(pkg, minutes)
                            hideSoon() // the app is already underneath
                        },
                        onWalkAway = {
                            store.scheduleResistReward(pkg)
                            goHomeAndHide()
                        },
                        onFocusInstead = {
                            store.scheduleResistReward(pkg)
                            openFocusAndHide(startMinutes = if (store.focus().active) 0 else 25)
                        },
                    )
                }
            }
        }

        // Back never sneaks you into the app: it takes you home instead.
        val frame = BackCatchingFrame(service) { goHomeAndHide() }
        frame.setViewTreeLifecycleOwner(lifecycleOwner)
        frame.setViewTreeSavedStateRegistryOwner(lifecycleOwner)
        frame.addView(
            compose,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
        )

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.OPAQUE,
        ).apply {
            // The pause screen stays upright, like the rest of Blob, even over a sideways app.
            screenOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        try {
            windowManager.addView(frame, params)
            root = frame
            owner = lifecycleOwner
            target = pkg
            BlobStore(service).noteOverlay("shown")
        } catch (e: Exception) {
            lifecycleOwner.destroy()
            BlobStore(service).noteOverlay("failed: ${e.javaClass.simpleName}")
        }
    }

    fun hide() {
        root?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
                // Already gone.
            }
        }
        owner?.destroy()
        root = null
        owner = null
        target = null
    }

    private fun hideSoon() = mainHandler.post { hide() }

    /** Leaves the app for Blob's focus timer, starting a session if none is running. */
    private fun openFocusAndHide(startMinutes: Int) {
        val intent = Intent(service, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(BlobWidget.EXTRA_TAB, "focus")
        if (startMinutes > 0) intent.putExtra(BlobWidget.EXTRA_START_FOCUS, startMinutes)
        try {
            service.startActivity(intent)
            hideSoon()
        } catch (_: Exception) {
            goHomeAndHide()
        }
    }

    private fun goHomeAndHide() {
        service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
        hideSoon()
    }
}

/** A frame that catches the Back key. */
private class BackCatchingFrame(context: Context, private val onBack: () -> Unit) : FrameLayout(context) {
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.action == KeyEvent.ACTION_UP) onBack()
            return true
        }
        return super.dispatchKeyEvent(event)
    }
}

/** Compose needs a lifecycle; a window drawn by a service has none, so we provide one. */
private class OverlayLifecycleOwner : SavedStateRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val savedState = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry: SavedStateRegistry get() = savedState.savedStateRegistry

    fun start() {
        savedState.performRestore(null)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun destroy() {
        if (registry.currentState != Lifecycle.State.INITIALIZED) {
            registry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        }
    }
}
