package com.blobapp.blob

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay

enum class Tab(val label: String, val icon: ImageVector) {
    TODAY("Home", Icons.Home),
    FOCUS("Focus", Icons.Timer),
    TASKS("Tasks", Icons.Tasks),
    BLOB("Blob", Icons.Blob),
    FRIENDS("Friends", Icons.Friends),
}

enum class SubScreen { NONE, DREAM, GUARD, PICKER, STATS }

class MainActivity : ComponentActivity() {

    /** Where a widget or the pause screen asked us to go. */
    private val requestedTab = mutableStateOf<Tab?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handle(intent)
        setContent {
            BlobTheme {
                BlobApp(requestedTab)
            }
        }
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
        Box(Modifier.fillMaxSize().background(Palette.Lavender)) {
            Onboarding(store)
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

    BackHandler(enabled = sub != SubScreen.NONE || tab != Tab.TODAY) {
        when {
            sub == SubScreen.PICKER -> sub = SubScreen.GUARD
            sub != SubScreen.NONE -> sub = SubScreen.NONE
            else -> tab = Tab.TODAY
        }
    }

    Column(Modifier.fillMaxSize().background(Palette.Lavender)) {
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        ) {
            when (sub) {
                SubScreen.DREAM -> DreamScreen(store, onBack = { sub = SubScreen.NONE })
                SubScreen.GUARD -> GuardScreen(store, onBack = { sub = SubScreen.NONE }, onAddApps = { sub = SubScreen.PICKER })
                SubScreen.PICKER -> AppPickerScreen(store, onDone = { sub = SubScreen.GUARD })
                SubScreen.STATS -> TodayScreen(
                    store,
                    onOpenDream = { sub = SubScreen.DREAM },
                    onOpenGuard = { sub = SubScreen.GUARD },
                    onGoTo = { tab = it; sub = SubScreen.NONE },
                    onBack = { sub = SubScreen.NONE },
                )
                SubScreen.NONE -> when (tab) {
                    Tab.TODAY -> HouseScreen(store) { action ->
                        when (action) {
                            is HouseAction.GoTab -> tab = action.tab
                            is HouseAction.Open -> sub = action.sub
                        }
                    }
                    Tab.FOCUS -> FocusScreen(store, onOpenTasks = { tab = Tab.TASKS })
                    Tab.TASKS -> TasksScreen(store, onFocusOn = { tab = Tab.FOCUS })
                    Tab.BLOB -> WardrobeScreen(store)
                    Tab.FRIENDS -> FriendsScreen(store)
                }
            }
        }
        if (sub != SubScreen.PICKER) {
            BottomBar(tab) { tab = it; sub = SubScreen.NONE }
        }
    }
}

@Composable
private fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp), ambientColor = Palette.Ink.copy(alpha = 0.2f), spotColor = Palette.Ink.copy(alpha = 0.2f))
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .background(Color.White)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        Tab.entries.forEach { tab ->
            val on = tab == selected
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (on) Palette.Lilac else Color.Transparent)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    LineIcon(tab.icon, if (on) Palette.Plum else Palette.Muted, 22.dp)
                }
                Spacer(Modifier.height(2.dp))
                Text(tab.label, style = Type.Label.copy(fontSize = 11.sp, color = if (on) Palette.Plum else Palette.Muted))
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
