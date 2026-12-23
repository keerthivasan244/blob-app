package com.blobapp.blob

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.os.Build
import android.util.Base64
import android.view.HapticFeedbackConstants
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

/** Where a tap in the house leads. */
sealed interface HouseAction {
    data class GoTab(val tab: Tab) : HouseAction
    data class Open(val sub: SubScreen) : HouseAction
}

/**
 * Mochi's house: two floors joined by stairs, seen from inside. The house is drawn by the same
 * generator as the design (design/house), shipped as assets/house, and shown in a WebView.
 * Taps on things in the house come back here and open the matching part of the app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HouseScreen(store: BlobStore, visible: Boolean = true, onAction: (HouseAction) -> Unit) {
    val context = LocalContext.current
    val v = dataVersion()
    var sheet by rememberSaveable { mutableStateOf<String?>(null) }
    var web by remember { mutableStateOf<WebView?>(null) }
    var ready by remember { mutableStateOf(false) }

    // Live weather, refreshed while the house is open.
    LaunchedEffect(Unit) {
        while (true) {
            Weather.refreshIfDue(context)
            delay(5 * 60_000L)
        }
    }

    val owner = LocalLifecycleOwner.current
    // A page over the house pauses it; coming back resumes it where it was (and closes the locker).
    LaunchedEffect(visible, web) {
        val w = web ?: return@LaunchedEffect
        if (visible) {
            w.onResume()
            w.evaluateJavascript("window.house&&house.resume()", null)
        } else {
            w.onPause()
        }
    }
    val shown by rememberUpdatedState(visible)
    DisposableEffect(owner, web) {
        val observer = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME && shown) web?.evaluateJavascript("window.house&&house.resume()", null) }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    val bridge = remember {
        HouseBridge(
            onOpen = { key ->
                when (key) {
                    "window" -> sheet = "window"
                    "piggy" -> sheet = "shop"
                    else -> houseRoute(key)?.let(onAction)
                }
            },
            onReady = { ready = true },
        )
    }

    // Send the app's data to the house whenever it changes.
    val weather = Weather.current(context)
    val json = remember(v, weather, Lang.code) { houseJson(context, store, weather) }
    LaunchedEffect(json, ready, web) {
        val w = web ?: return@LaunchedEffect
        if (ready) w.evaluateJavascript("house.set(${JSONObject.quote(json)})", null)
    }

    // The house is drawn edge to edge; it keeps its top bar clear of the status bar and Mochi clear
    // of the navigation bar using these.
    val density = LocalDensity.current
    val insetTop = with(density) { WindowInsets.safeDrawing.getTop(this).toDp().value }
    val insetBottom = with(density) { WindowInsets.safeDrawing.getBottom(this).toDp().value }
    LaunchedEffect(insetTop, insetBottom, ready, web) {
        val w = web ?: return@LaunchedEffect
        if (ready) w.evaluateJavascript("house.set({insetTop:$insetTop,insetBottom:$insetBottom})", null)
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF3B2F6E))) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx -> makeHouseView(ctx, bridge).also { web = it; HouseControl.web = it } },
            onRelease = { if (HouseControl.web === it) HouseControl.web = null; it.destroy() },
        )
    }

    SideEffect { HouseControl.sheet = sheet }
    DisposableEffect(Unit) { onDispose { HouseControl.sheet = null } }

    when (sheet) {
        "window" -> ModalBottomSheet(onDismissRequest = { sheet = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Color.White) {
            WindowSheet(weather)
        }
        "shop" -> ModalBottomSheet(onDismissRequest = { sheet = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Color.White) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                ShopSheet(store, onSee = { item ->
                    sheet = null
                    web?.evaluateJavascript("window.house&&house.celebrate&&house.celebrate('${item.id}','${item.floor}')", null)
                })
            }
        }
    }
}

/** For the tour: where things are in the house, and walking Mochi between floors. */
object HouseControl {
    var web: WebView? = null
    /** The floor the house is on: "g" (ground) or "f" (first). */
    var floor by mutableStateOf("g")
    /** True from the moment Mochi sets off for the other floor until he stands in his spot there. */
    var moving by mutableStateOf(false)
    /** The sheet open over the house ("window" or "shop"), or null. */
    var sheet by mutableStateOf<String?>(null)

    /** A thing's box on screen, in dp from the top-left, or null if it isn't showing. */
    fun rect(key: String, onResult: (androidx.compose.ui.geometry.Rect?) -> Unit) {
        val w = web ?: return onResult(null)
        w.evaluateJavascript("window.house&&house.rectOf?house.rectOf('$key'):''") { raw ->
            val r = runCatching {
                val text = org.json.JSONArray("[$raw]").getString(0)
                if (text.isEmpty()) null else JSONObject(text).let {
                    val x = it.getDouble("x").toFloat()
                    val y = it.getDouble("y").toFloat()
                    androidx.compose.ui.geometry.Rect(x, y, x + it.getDouble("w").toFloat(), y + it.getDouble("h").toFloat())
                }
            }.getOrNull()
            onResult(r)
        }
    }

    fun climb(f: String) {
        web?.evaluateJavascript("window.house&&house.climb&&house.climb('$f')", null)
    }
}

/** Exactly one thing in the house opens each page (the window and the piggy bank open sheets). */
private fun houseRoute(key: String): HouseAction? = when (key) {
    "desk" -> HouseAction.GoTab(Tab.FOCUS)
    "fridge" -> HouseAction.GoTab(Tab.TASKS)
    "wardrobe" -> HouseAction.GoTab(Tab.BLOB)
    "mailbox" -> HouseAction.GoTab(Tab.FRIENDS)
    "locker" -> HouseAction.Open(SubScreen.GUARD)
    "bed" -> HouseAction.Open(SubScreen.DREAM)
    "jar" -> HouseAction.Open(SubScreen.STATS)
    "settings" -> HouseAction.Open(SubScreen.SETTINGS)
    else -> null
}

/** Calls from the page. They arrive on a background thread, so hop to the main one. */
private class HouseBridge(val onOpen: (String) -> Unit, val onReady: () -> Unit) {
    var view: View? = null

    @JavascriptInterface
    fun open(key: String) {
        view?.post { onOpen(key) }
    }

    @JavascriptInterface
    fun haptic(kind: String) {
        if (!Settings.haptics) return
        if (kind == "purr") { view?.context?.let { Haptics.purr(it) }; return }
        if (kind == "stroke") { view?.context?.let { Haptics.stroke(it) }; return }
        view?.post {
            val effect = if (kind == "rub" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.CLOCK_TICK
            view?.performHapticFeedback(effect)
        }
    }

    /** The house finished moving to a floor ("g" or "f"). */
    @JavascriptInterface
    fun floor(f: String) {
        view?.post { HouseControl.floor = f }
    }

    /** Mochi set off for floor [f]. */
    @JavascriptInterface
    fun moving(f: String) {
        view?.post { HouseControl.moving = true }
    }

    /** Mochi has fully arrived on floor [f] and stands in his spot. */
    @JavascriptInterface
    fun settled(f: String) {
        view?.post { HouseControl.floor = f; HouseControl.moving = false }
    }

    /** Mochi's little sounds: "hop", "jump" or "rub". */
    @JavascriptInterface
    fun sound(name: String, volume: Float) {
        view?.post { Sound.play(name, volume) }
    }

    @JavascriptInterface
    fun ready() {
        view?.post { onReady() }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun makeHouseView(context: Context, bridge: HouseBridge): WebView = WebView(context).apply {
    setBackgroundColor(AndroidColor.parseColor("#3B2F6E"))
    settings.javaScriptEnabled = true
    settings.setSupportZoom(false)
    settings.builtInZoomControls = false
    settings.allowFileAccess = false
    settings.allowContentAccess = false
    isVerticalScrollBarEnabled = false
    isHorizontalScrollBarEnabled = false
    overScrollMode = View.OVER_SCROLL_NEVER
    isHapticFeedbackEnabled = true
    // no system focus glow over the house when it is tapped
    defaultFocusHighlightEnabled = false
    bridge.view = this
    addJavascriptInterface(bridge, "Android")
    webViewClient = object : WebViewClient() {
        // The house is self-contained: never leave it.
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true
    }
    loadUrl("file:///android_asset/house/index.html")
}

private fun hex(c: Color) = String.format("#%06X", c.toArgb() and 0xFFFFFF)

private val iconCache = HashMap<String, String>()

/** A guarded app's icon as a small PNG data URL, for the locker's shelves. */
private fun iconUrl(context: Context, pkg: String): String? = iconCache[pkg] ?: runCatching {
    val bmp = context.packageManager.getApplicationIcon(pkg).toBitmap(72, 72, Bitmap.Config.ARGB_8888)
    val out = ByteArrayOutputStream()
    bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
    "data:image/png;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
}.getOrNull()?.also { iconCache[pkg] = it }

private fun houseJson(context: Context, store: BlobStore, weather: WindowWeather): String {
    val xp = store.xp()
    val level = BlobLevel.levelFor(xp)
    val color = store.color()
    val focus = store.focus()
    val owned = store.ownedItems()
    return JSONObject()
        .put("level", level)
        .put("xpText", tr("${BlobLevel.xpToReach(level + 1) - xp} XP to level ${level + 1}"))
        .put("xpProgress", BlobLevel.progress(xp).toDouble())
        .put("coins", store.coins())
        .put("name", store.name())
        .put("blobLabel", tr("${store.name()}: tap to say hi, or rub gently"))
        .put("coinText", tr("${store.coins()} coins"))
        .put("levelText", tr("Level $level"))
        .put("color", JSONObject().put("light", hex(color.light)).put("main", hex(color.main)))
        .put("hat", store.hat().name)
        .put("tasks", JSONArray().apply { store.todaysTasks().take(4).forEach { put(JSONObject().put("done", it.done)) } })
        .put("focusing", focus.active)
        .put("weather", weather.kind)
        .put("night", weather.night)
        .put("owned", JSONObject().apply { owned.forEach { put(it, true) } })
        .put("apps", JSONArray().apply {
            store.limitedApps().sorted().take(6).forEach { pkg -> iconUrl(context, pkg)?.let { put(JSONObject().put("icon", it)) } }
        })
        .toString()
}

// ---------------------------------------------------------------- the window card

@Composable
private fun WindowSheet(weather: WindowWeather) {
    val context = LocalContext.current
    dataVersion()
    val live = Weather.isLiveOn(context)
    val picked = Weather.preview(context)
    var asking by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) Weather.setLiveOn(context, true)
        asking = false
    }
    LaunchedEffect(live, picked) { if (live) withContext(Dispatchers.Default) { Weather.refreshIfDue(context, force = true) } }

    Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Window", style = Type.Small)
        Text(weather.label + (weather.tempC?.let { ", $it°" } ?: ""), style = Type.Big)
        Text(
            when {
                picked != "live" -> "A preview. Pick Live to see the real sky again."
                weather.live -> "Live from your area"
                live -> "Looking outside…"
                else -> "The window can show the real weather where you are: rain, storms, clear nights."
            },
            style = Type.Body.copy(color = Palette.Muted),
        )

        if (!live) {
            PrimaryButton("Show my local weather") {
                if (Weather.hasLocationPermission(context)) Weather.setLiveOn(context, true)
                else if (!asking) { asking = true; permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }
            }
            Text(
                "Blob sends your rough area (about 10 km across) to Open-Meteo, a free weather service, every 30 minutes while the house is open. Nothing else leaves your phone.",
                style = Type.Small,
            )
        }

        Text("Preview the weather", style = Type.Label.copy(color = Palette.Muted))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Weather.PREVIEWS.forEach { (id, label) ->
                val on = picked == id
                val shape = RoundedCornerShape(16.dp)
                Box(
                    Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(shape)
                        .background(if (on) Palette.Plum else Color.White)
                        .then(if (on) Modifier else Modifier.border(2.dp, Palette.LilacLine, shape))
                        .clickable(role = Role.RadioButton) { Weather.setPreview(context, id) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = Type.Label.copy(fontSize = 13.sp, color = if (on) Color.White else Palette.Ink))
                }
            }
        }
        if (live) {
            Text(
                "Turn off local weather",
                style = Type.Label.copy(color = Palette.Plum),
                modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button) { Weather.setLiveOn(context, false) }.padding(vertical = 12.dp),
            )
        }
    }
}
