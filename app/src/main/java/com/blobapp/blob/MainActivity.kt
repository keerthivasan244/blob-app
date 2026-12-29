package com.blobapp.blob

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.ui.graphics.toArgb
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay

/** The app's pages. TODAY is the house itself; each of the others is opened by one thing in it. */
enum class Tab { TODAY, FOCUS, TASKS, BLOB, FRIENDS }

enum class SubScreen { NONE, DREAM, GUARD, PICKER, STATS, SETTINGS }

class MainActivity : ComponentActivity() {

    /** Where a widget or the pause screen asked us to go. */
    private val requestedTab = mutableStateOf<Tab?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Lang.ensure(this)
        Settings.ensure(this)
        // the window behind the app takes the chosen theme's page colour, so nothing flashes
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Themes.current.bg.toArgb()))
        enableEdgeToEdge()
        handle(intent)
        setContent {
            BlobTheme {
                BlobApp(requestedTab)
            }
        }
    }

    // The house music plays while the app is in front, and fades away when you leave it.
    override fun onStart() {
        super.onStart()
        Sound.init(this)
        Sound.resumeMusic(this)
    }

    override fun onStop() {
        Sound.pauseMusic()
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent?) {
        if (intent == null) return
        val store = BlobStore(this)
        val minutes = intent.getIntExtra(BlobWidget.EXTRA_START_FOCUS, 0)
        if (minutes > 0 && store.isOnboarded() && !store.focus().active) {
            store.startFocus(minutes, store.firstOpenTask()?.title)
        }
        when (intent.getStringExtra(BlobWidget.EXTRA_TAB)) {
            "focus" -> requestedTab.value = Tab.FOCUS
            "tasks" -> requestedTab.value = Tab.TASKS
            "today" -> requestedTab.value = Tab.TODAY
        }
        intent.removeExtra(BlobWidget.EXTRA_START_FOCUS)
        intent.removeExtra(BlobWidget.EXTRA_TAB)
    }
}

/** Re-reads data whenever the screen comes back, and every 15 s while it is open. */
@Composable
fun rememberRefreshTick(): Int {
    var tick by remember { mutableIntStateOf(0) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) tick++
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            tick++
        }
    }
    return tick
}

/** Read this in a screen so it redraws when Blob's data changes. */
@Composable
fun dataVersion(): Int {
    val tick = rememberRefreshTick()
    return BlobState.version.intValue + tick
}

@Composable
private fun BlobApp(requestedTab: MutableState<Tab?>) {
    val context = LocalContext.current
    val store = remember { BlobStore(context) }
    val v = dataVersion()

    // Pay out finished rewards and focus sessions whenever the app is looked at.
    LaunchedEffect(v) {
        store.processPendingRewards()
        store.checkFocusFinished()
    }

    if (!store.isOnboarded()) {
        Box(
            Modifier.fillMaxSize().background(OnboardingPaper).windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(Modifier.fillMaxHeight().widthIn(max = 600.dp).fillMaxWidth()) { Onboarding(store) }
        }
        return
    }

    var tab by rememberSaveable { mutableStateOf(Tab.TODAY) }
    var sub by rememberSaveable { mutableStateOf(SubScreen.NONE) }

    val asked = requestedTab.value
    LaunchedEffect(asked) {
        if (asked != null) {
            tab = asked
            sub = SubScreen.NONE
            requestedTab.value = null
        }
    }

    // The house is the only way around the app: every page is one object in it, and every page
    // leads back to it (the link at the top, or the system back gesture).
    val home = { tab = Tab.TODAY; sub = SubScreen.NONE }
    val inHouse = sub == SubScreen.NONE && tab == Tab.TODAY

    // The tour runs once, right after setting up (and again from Settings).
    LaunchedEffect(Unit) { if (!Tour.isDone(context) && Tour.step < 0) Tour.start() }
    BackHandler(enabled = !inHouse) {
        if (sub == SubScreen.PICKER) sub = SubScreen.GUARD else home()
    }

    // The house stays alive underneath at all times, so coming back to it is instant: no reload,
    // no flash. Pages slide in over it and slide away again.
    Box(Modifier.fillMaxSize()) {
        HouseScreen(store, visible = inHouse) { action ->
            when (action) {
                is HouseAction.GoTab -> { tab = action.tab; sub = SubScreen.NONE }
                is HouseAction.Open -> sub = action.sub
            }
        }
        AnimatedContent(
            targetState = if (inHouse) null else Pair(tab, sub),
            transitionSpec = {
                val opening = initialState == null || (targetState?.second == SubScreen.PICKER)
                val closing = targetState == null || (initialState?.second == SubScreen.PICKER && targetState?.second == SubScreen.GUARD)
                when {
                    opening -> (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 5 } + fadeIn(tween(220))) togetherWith fadeOut(tween(180))
                    closing -> fadeIn(tween(200)) togetherWith (slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 5 } + fadeOut(tween(220)))
                    else -> fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                }
            },
            label = "page",
        ) { page ->
            if (page != null) PageFrame(page.first, page.second, store, home = home, onSub = { sub = it }, onReplayTour = { home(); Tour.start() })
        }

        TourOverlay(store, here = if (inHouse) null else Dest(tab, sub)) { dest ->
            if (dest == null) home() else { tab = dest.first; sub = dest.second }
        }
    }
}

/** A page shown over the house, with the way back to it at the top. */
@Composable
private fun PageFrame(tab: Tab, sub: SubScreen, store: BlobStore, home: () -> Unit, onSub: (SubScreen) -> Unit, onReplayTour: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Palette.Lavender)
            // the house underneath never sees touches meant for the page
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent(PointerEventPass.Final).changes.forEach { it.consume() } } }
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Phones use the full width; tablets and landscape keep a comfortable reading column.
        Column(Modifier.fillMaxHeight().widthIn(max = 600.dp).fillMaxWidth()) {
            if (sub != SubScreen.PICKER) {
                Box(Modifier.padding(start = 10.dp, top = 4.dp)) { BackLink("House", home) }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (sub) {
                    SubScreen.DREAM -> DreamScreen(store)
                    SubScreen.GUARD -> GuardScreen(store, onAddApps = { onSub(SubScreen.PICKER) })
                    SubScreen.PICKER -> AppPickerScreen(store, onDone = { onSub(SubScreen.GUARD) })
                    SubScreen.STATS -> TodayScreen(store)
                    SubScreen.SETTINGS -> SettingsScreen(store, onReplayTour)
                    SubScreen.NONE -> when (tab) {
                        Tab.TODAY -> Unit
                        Tab.FOCUS -> FocusScreen(store)
                        Tab.TASKS -> TasksScreen(store)
                        Tab.BLOB -> WardrobeScreen(store)
                        Tab.FRIENDS -> FriendsScreen(store)
                    }
                }
            }
        }
    }
}

/** The usual page layout: a title block, then content, scrolling together. */
@Composable
fun Page(
    title: String,
    subtitle: String? = null,
    top: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScrollCompat()
            .padding(horizontal = 18.dp)
            .padding(top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        top?.invoke()
        Column {
            Text(title, style = Type.Title)
            if (subtitle != null) Text(subtitle, style = Type.Body.copy(color = Palette.Muted))
        }
        content()
    }
}

@Composable
fun Modifier.verticalScrollCompat(): Modifier =
    this.verticalScroll(androidx.compose.foundation.rememberScrollState())

fun ago(millis: Long): String {
    if (millis == 0L) return "never"
    val minutes = (System.currentTimeMillis() - millis) / 60_000L
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "$minutes min ago"
        minutes < 24 * 60 -> "${minutes / 60} h ago"
        else -> "${minutes / (24 * 60)} days ago"
    }
}
