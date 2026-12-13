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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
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
fun HouseScreen(store: BlobStore, onAction: (HouseAction) -> Unit) {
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

    // Coming back to the house closes the locker again.
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, web) {
        val observer = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) web?.evaluateJavascript("window.house&&house.resume()", null) }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    val bridge = remember {
        HouseBridge(
            onOpen = { key ->
                when (key) {
                    "window" -> sheet = "window"
                    "piggy", "shop" -> sheet = "shop"
                    else -> houseRoute(key)?.let(onAction)
                }
            },
            onReady = { ready = true },
        )
    }

    // Send the app's data to the house whenever it changes.
    val weather = Weather.current(context)
    val json = remember(v, weather) { houseJson(context, store, weather) }
    LaunchedEffect(json, ready, web) {
        val w = web ?: return@LaunchedEffect
        if (ready) w.evaluateJavascript("house.set(${JSONObject.quote(json)})", null)
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF3B2F6E))) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx -> makeHouseView(ctx, bridge).also { web = it } },
            onRelease = { it.destroy() },
        )
    }

    when (sheet) {
        "window" -> ModalBottomSheet(onDismissRequest = { sheet = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Color.White) {
            WindowSheet(weather)
        }
        "shop" -> ModalBottomSheet(onDismissRequest = { sheet = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Color.White) {
            ShopSheet(store)
        }
    }
}

private fun houseRoute(key: String): HouseAction? = when (key) {
    "desk", "candle" -> HouseAction.GoTab(Tab.FOCUS)
    "fridge" -> HouseAction.GoTab(Tab.TASKS)
    "blob", "wardrobe", "nameplate" -> HouseAction.GoTab(Tab.BLOB)
    "mailbox", "chair", "egg" -> HouseAction.GoTab(Tab.FRIENDS)
    "locker", "nightlight", "toolbox" -> HouseAction.Open(SubScreen.GUARD)
    "bed" -> HouseAction.Open(SubScreen.DREAM)
    "marks", "plant", "jar", "hourglass", "calendar", "basket" -> HouseAction.Open(SubScreen.STATS)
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
        view?.post {
            val effect = if (kind == "rub" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.CLOCK_TICK
            view?.performHapticFeedback(effect)
        }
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
        .put("xpText", "${BlobLevel.xpToReach(level + 1) - xp} XP to level ${level + 1}")
        .put("xpProgress", BlobLevel.progress(xp).toDouble())
        .put("coins", store.coins())
        .put("name", store.name())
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
                else -> "Mochi can show the real weather where you are: rain, storms, clear nights."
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

// ---------------------------------------------------------------- the shop

@Composable
private fun ShopSheet(store: BlobStore) {
    dataVersion()
    val coins = store.coins()
    val level = store.level()
    val owned = store.ownedItems()
    Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Shop", style = Type.Small)
        Text("$coins coins", style = Type.Big)
        Text(
            "Earn coins with good habits: +${BlobStore.TASK_COINS} a task, +${BlobStore.FOCUS_COINS} a finished focus session, +${BlobStore.WALK_AWAY_COINS} a walk-away.",
            style = Type.Body.copy(color = Palette.Muted),
        )
        HouseShop.forEach { item ->
            val have = item.id in owned
            val locked = !have && level < item.level
            val short = !have && !locked && coins < item.price
            BlobCard(color = if (have) Palette.MintBg else Palette.LilacSoft) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(item.name, style = Type.BodyBold)
                        Text(item.description, style = Type.Small)
                    }
                    when {
                        have -> Pill("In your house", Palette.MintTint, Palette.MintText)
                        locked -> Pill("Level ${item.level}", Palette.Lilac, Palette.Muted)
                        else -> {
                            val shape = RoundedCornerShape(14.dp)
                            Box(
                                Modifier
                                    .heightIn(min = 44.dp)
                                    .clip(shape)
                                    .background(if (short) Palette.Lilac else Palette.Plum)
                                    .clickable(enabled = !short, role = Role.Button) { store.buy(item) }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("${item.price} coins", style = Type.Label.copy(color = if (short) Palette.Muted else Color.White))
                            }
                        }
                    }
                }
            }
        }
    }
}
