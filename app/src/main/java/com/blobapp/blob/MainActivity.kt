package com.blobapp.blob

import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val Purple = Color(0xFF6C4CF1)
private val InkColor = Color(0xFF2B2140)

@Composable
fun BlobTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Purple,
            onPrimary = Color.White,
            background = Color(0xFFF7F3FF),
            surface = Color.White,
            onSurface = InkColor,
        ),
        content = content,
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlobTheme {
                var picking by remember { mutableStateOf(false) }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .safeDrawingPadding()
                ) {
                    if (picking) {
                        AppPickerScreen(onDone = { picking = false })
                    } else {
                        HomeScreen(onChooseApps = { picking = true })
                    }
                }
            }
        }
    }
}

/** Re-reads data whenever the screen comes back, and every 15 s while it is open. */
@Composable
private fun rememberRefreshTick(): Int {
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

private data class HomeData(
    val xp: Int,
    val watcherOn: Boolean,
    val usageAccess: Boolean,
    val limited: List<Pair<String, String>>, // package to label
    val blobOpens: Map<String, Int>,
    val systemOpens: Map<String, Int>,
    val attemptsToday: Int,
    val resistedToday: Int,
    val pending: List<BlobStore.PendingReward>,
    val colorIndex: Int,
    val status: BlobStore.WatcherStatus,
    val lastSeenLabel: String?,
    val mood: BlobMood,
    val widgetPlaced: Boolean,
)

private fun loadHome(context: Context, store: BlobStore): HomeData {
    store.processPendingRewards()
    val limited = store.limitedApps()
    return HomeData(
        xp = store.xp(),
        watcherOn = PhoneAccess.isWatcherEnabled(context),
        usageAccess = PhoneAccess.hasUsageAccess(context),
        limited = limited.map { it to PhoneAccess.appLabel(context, it) }.sortedBy { it.second.lowercase() },
        blobOpens = limited.associateWith { store.opensToday(it) },
        systemOpens = PhoneAccess.systemOpensToday(context, limited),
        attemptsToday = store.attemptsToday(),
        resistedToday = store.resistedToday(),
        pending = store.pendingRewards(),
        colorIndex = store.colorIndex(),
        status = store.watcherStatus(),
        lastSeenLabel = store.watcherStatus().lastSeenPkg?.let { PhoneAccess.appLabel(context, it) },
        mood = BlobMoods.current(context, store),
        widgetPlaced = BlobWidget.isOnHomeScreen(context),
    ).also { BlobWidget.refresh(context) } // e.g. the watcher was just switched on
}

private fun ago(millis: Long): String {
    if (millis == 0L) return "never"
    val minutes = (System.currentTimeMillis() - millis) / 60_000L
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "$minutes min ago"
        minutes < 24 * 60 -> "${minutes / 60} h ago"
        else -> "${minutes / (24 * 60)} days ago"
    }
}

@Composable
private fun HomeScreen(onChooseApps: () -> Unit) {
    val context = LocalContext.current
    val store = remember { BlobStore(context) }
    val tick = rememberRefreshTick()
    var colorOverride by remember { mutableStateOf<Int?>(null) }
    val data = remember(tick, colorOverride) { loadHome(context, store) }

    val level = BlobLevel.levelFor(data.xp)
    val mood = data.mood

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Blob", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = InkColor)
        Text(
            if (!data.watcherOn) "Zzz… wake me up below so I can help you"
            else BlobMoods.line(mood, watcherOn = true),
            color = InkColor.copy(alpha = 0.6f),
        )

        Blob(
            modifier = Modifier.size(260.dp),
            level = level,
            mood = mood,
            color = BlobColors[data.colorIndex % BlobColors.size],
        )

        Text("Level $level", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = InkColor)
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { BlobLevel.progress(data.xp) },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
        )
        Text(
            "${data.xp} / ${BlobLevel.xpToReach(level + 1)} XP",
            fontSize = 13.sp,
            color = InkColor.copy(alpha = 0.6f),
        )

        Spacer(Modifier.height(14.dp))
        ColorPicker(selected = data.colorIndex) {
            store.setColorIndex(it)
            colorOverride = it
        }

        Spacer(Modifier.height(20.dp))

        if (!data.watcherOn || !data.usageAccess) {
            SetupCard(watcherOn = data.watcherOn, usageAccess = data.usageAccess)
            Spacer(Modifier.height(16.dp))
        }

        if (!data.widgetPlaced) {
            WidgetCard()
            Spacer(Modifier.height(16.dp))
        }

        if (data.watcherOn) {
            WatcherStatusCard(data)
            Spacer(Modifier.height(16.dp))
        }

        BlobCard {
            Text("Today", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Spacer(Modifier.height(6.dp))
            Text("🛑  Blob stepped in ${data.attemptsToday} times")
            Text("💪  You walked away and stayed away ${data.resistedToday} times")
            data.pending.forEach { reward ->
                val minutesLeft = ((reward.dueAtMillis - System.currentTimeMillis()) / 60_000L + 1)
                    .coerceAtLeast(1)
                val label = data.limited.firstOrNull { it.first == reward.pkg }?.second ?: reward.pkg
                Text("⏳  +${BlobStore.RESIST_XP} XP in $minutesLeft min if you stay off $label")
            }
        }

        Spacer(Modifier.height(16.dp))

        BlobCard {
            Text("Apps Blob guards", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Spacer(Modifier.height(6.dp))
            if (data.limited.isEmpty()) {
                Text("None yet. Pick the apps you want to use less.")
            } else {
                data.limited.forEach { (pkg, label) ->
                    val blobCount = data.blobOpens[pkg] ?: 0
                    val systemCount = data.systemOpens[pkg]
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Text(
                            if (systemCount != null) "$blobCount pauses · $systemCount opens"
                            else "$blobCount pauses",
                            color = InkColor.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(onClick = onChooseApps, modifier = Modifier.fillMaxWidth()) {
                Text(if (data.limited.isEmpty()) "Choose apps" else "Change apps")
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Invites the user to put Blob on their home screen, until they have. */
@Composable
private fun WidgetCard() {
    val context = LocalContext.current
    var asked by remember { mutableStateOf(false) }
    BlobCard {
        Text("Put me on your home screen", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Text(
            "See my mood, your level and today's progress every time you unlock your phone.",
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(8.dp))
        if (!asked) {
            Button(onClick = { asked = true; BlobWidget.requestPin(context) }) {
                Text("Add Blob widget")
            }
        } else {
            Text(
                "If nothing popped up: long-press an empty spot on your home screen → Widgets → " +
                    "search \"Blob\" → drag it onto your home screen.",
                fontSize = 14.sp,
                color = InkColor.copy(alpha = 0.7f),
            )
        }
    }
}

/** Shows whether the watcher is really running, to help with setup problems. */
@Composable
private fun WatcherStatusCard(data: HomeData) {
    val status = data.status
    BlobCard {
        Text("Blob Watcher", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(6.dp))
        if (status.lastSeenPkg == null) {
            Text("✅  Switched on, but it hasn't noticed any app yet.")
            Text(
                "Open any app, then come back here. If this message stays, switch Blob Watcher " +
                    "off and on again in Accessibility settings, and set Blob's battery use to Unrestricted.",
                fontSize = 14.sp,
                color = InkColor.copy(alpha = 0.7f),
            )
        } else {
            Text("✅  Running. Last noticed: ${data.lastSeenLabel} (${ago(status.lastSeenAt)})")
        }
        if (status.overlayResult != null) {
            val shown = status.overlayResult == "shown"
            Text(
                if (shown) "🫧  Last pause screen: shown ${ago(status.overlayAt)}"
                else "⚠️  Last pause screen ${status.overlayResult} (${ago(status.overlayAt)})",
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun ColorPicker(selected: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BlobColors.forEachIndexed { index, color ->
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color.main)
                    .border(
                        width = if (index == selected) 3.dp else 0.dp,
                        color = if (index == selected) InkColor else Color.Transparent,
                        shape = CircleShape,
                    )
                    .clickable { onSelect(index) }
            )
        }
    }
}

@Composable
private fun SetupCard(watcherOn: Boolean, usageAccess: Boolean) {
    val context = LocalContext.current
    BlobCard(highlight = true) {
        Text("Set up Blob", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))

        if (!watcherOn) {
            Text("1. Turn on Blob Watcher", fontWeight = FontWeight.Medium)
            Text(
                "Blob uses Android's Accessibility service only to notice when you open an app " +
                    "you chose, so it can show the pause screen. It never reads what's on your screen, " +
                    "and nothing leaves your phone.",
                fontSize = 14.sp,
            )
            Text(
                "In the list, tap \"Blob Watcher\" (it may be under \"Downloaded apps\") and switch it on.",
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(6.dp))
            Button(onClick = { PhoneAccess.openAccessibilitySettings(context) }) {
                Text("Open Accessibility settings")
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Text(
                    "Switch greyed out? Android blocks this for apps installed from a browser. " +
                        "Open App info, tap ⋮ (top right) → \"Allow restricted settings\", then try again.",
                    fontSize = 13.sp,
                    color = InkColor.copy(alpha = 0.7f),
                )
                TextButton(onClick = { PhoneAccess.openAppInfo(context) }) {
                    Text("Open App info")
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (!usageAccess) {
            Text("${if (watcherOn) "1" else "2"}. Usage access (optional)", fontWeight = FontWeight.Medium)
            Text("Lets Blob show how many times you really opened each app today.", fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = { PhoneAccess.openUsageAccessSettings(context) }) {
                Text("Open Usage access settings")
            }
        }
    }
}

@Composable
private fun BlobCard(highlight: Boolean = false, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) Color(0xFFFFF1D6) else Color.White,
            contentColor = InkColor,
        ),
    ) {
        Column(Modifier.padding(18.dp)) { content() }
    }
}

@Composable
private fun AppPickerScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val store = remember { BlobStore(context) }
    var apps by remember { mutableStateOf<List<PhoneAccess.LaunchableApp>?>(null) }
    var selected by remember { mutableStateOf(store.limitedApps()) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.Default) { PhoneAccess.launchableApps(context) }
    }

    fun save() {
        store.setLimitedApps(selected)
        if (selected.isNotEmpty()) store.claimWelcomeXpOnce()
        onDone()
    }
    BackHandler { save() }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onDone) { Text("Cancel") }
            Text(
                "Which apps should Blob guard?",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
            )
            TextButton(onClick = { save() }) { Text("Save") }
        }

        val list = apps
        if (list == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(list, key = { it.pkg }) { app ->
                    val checked = app.pkg in selected
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                selected = if (checked) selected - app.pkg else selected + app.pkg
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(app.icon, contentDescription = null, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(14.dp))
                        Text(app.label, modifier = Modifier.weight(1f), fontSize = 16.sp)
                        Checkbox(
                            checked = checked,
                            onCheckedChange = {
                                selected = if (it) selected + app.pkg else selected - app.pkg
                            },
                        )
                    }
                }
            }
        }
    }
}
