package com.blobapp.blob

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ---------------------------------------------------------------- Guard settings

@Composable
fun GuardScreen(store: BlobStore, onAddApps: () -> Unit) {
    val context = LocalContext.current
    dataVersion()
    val watcherOn = PhoneAccess.isWatcherEnabled(context)
    val usageAccess = PhoneAccess.hasUsageAccess(context)
    val limited = store.limitedApps()
    val known = store.knownApps().map { it to PhoneAccess.appLabel(context, it) }.sortedBy { it.second.lowercase() }
    val systemOpens = remember(limited, usageAccess) { PhoneAccess.systemOpensToday(context, limited) }
    val strength = store.strength()

    Page(title = "Guarded apps", subtitle = "${store.name()} pauses you before these") {
        if (!watcherOn) {
            SetupCard()
        } else {
            BlobCard(color = Palette.MintBg) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LineIcon(Icons.Shield, Palette.MintText, 26.dp)
                    Column {
                        Text("Blob Watcher is on", style = Type.BodyBold.copy(color = Palette.MintText))
                        val status = store.watcherStatus()
                        val seen = status.lastSeenPkg?.let { "Last saw ${PhoneAccess.appLabel(context, it)} ${ago(status.lastSeenAt)}" }
                        Text(seen ?: "Waiting for you to open an app", style = Type.Small.copy(color = Palette.MintText))
                        if (status.overlayResult?.startsWith("failed") == true) {
                            Text("Pause screen ${status.overlayResult}. Try switching the watcher off and on.", style = Type.Small.copy(color = Palette.Rose))
                        }
                    }
                }
            }
        }

        BlobCard(padding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
            if (known.isEmpty()) {
                Text("No apps yet. Add the ones you'd like to use less.", style = Type.Body, modifier = Modifier.padding(vertical = 10.dp))
            }
            known.forEach { (pkg, label) ->
                val on = pkg in limited
                val (bg, fg) = tileColorsFor(pkg)
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    LetterTile(label.take(1).uppercase(), bg, fg, 42.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(label, style = Type.BodyBold, maxLines = 1)
                        val opens = systemOpens[pkg]
                        Text(
                            buildString {
                                append(tr("${store.opensToday(pkg)} pauses"))
                                val r = store.resistedToday(pkg)
                                if (r > 0) append(" · " + tr("$r walk-aways"))
                                if (opens != null) append(" · " + tr("opened $opens×"))
                            },
                            style = Type.Small,
                        )
                    }
                    Switch(
                        checked = on,
                        onCheckedChange = { Sound.tap(); store.setGuarded(pkg, it) },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Palette.Plum,
                            uncheckedTrackColor = Palette.LilacSoft,
                            uncheckedBorderColor = Palette.LilacLine,
                            uncheckedThumbColor = Palette.Periwinkle,
                        ),
                    )
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClickLabel = "Remove $label") { store.forgetApp(pkg) },
                        contentAlignment = Alignment.Center,
                    ) {
                        LineIcon(Icons.Trash, Palette.Muted, 18.dp, "Remove $label")
                    }
                }
            }
        }
        SoftButton("Add apps", Modifier.fillMaxWidth(), onClick = onAddApps)

        Text("Pause strength", style = Type.Section)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BlobStore.Strength.entries.forEach { s ->
                Segment(s.label, "${s.first}–${s.after}s", s == strength) { store.setStrength(s) }
            }
        }
        Text(
            "The pause starts at ${strength.first} seconds and grows to ${strength.after} the more you open the same app in a day.",
            style = Type.Small,
        )

        if (!usageAccess) {
            BlobCard {
                Text("Usage access (optional)", style = Type.BodyBold)
                Text("Lets Blob show how many times you really opened each app today.", style = Type.Small)
                Spacer(Modifier.height(10.dp))
                SoftButton("Open Usage access settings", Modifier.fillMaxWidth()) { PhoneAccess.openUsageAccessSettings(context) }
            }
        }

        BlobCard {
            Text("Home-screen widgets", style = Type.BodyBold)
            Text("See ${store.name()} on your home screen, or start focus in one tap.", style = Type.Small)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftButton("Add blob", Modifier.weight(1f)) { BlobWidget.requestPin(context) }
                SoftButton("Add focus", Modifier.weight(1f)) { BlobWidget.requestPin(context, focus = true) }
            }
        }

        BlobCard(color = Palette.LilacSoft) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LineIcon(Icons.Lock, Palette.Plum, 20.dp)
                Text(
                    "Blob only notices which app is opened, never what's on your screen. Everything stays on your phone.",
                    style = Type.Small,
                )
            }
        }
    }
}

// ---------------------------------------------------------------- App picker

@Composable
fun AppPickerScreen(store: BlobStore, onDone: () -> Unit) {
    AppPicker(
        store = store,
        title = "Add apps to guard",
        subtitle = "Tick the apps ${store.name()} should pause you before.",
        doneLabel = "Save",
        onDone = { picked ->
            store.setLimitedApps(picked)
            if (picked.isNotEmpty()) store.claimWelcomeXpOnce()
            onDone()
        },
        onBack = onDone,
    )
}

@Composable
internal fun AppPicker(
    store: BlobStore,
    title: String,
    subtitle: String,
    doneLabel: String,
    onDone: (Set<String>) -> Unit,
    onBack: () -> Unit,
    background: Color = Palette.Lavender,
    showBack: Boolean = true,
) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<PhoneAccess.LaunchableApp>?>(null) }
    var selected by remember { mutableStateOf(store.limitedApps()) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.Default) { PhoneAccess.launchableApps(context) }
    }

    Column(Modifier.fillMaxSize().background(background)) {
        Column(Modifier.padding(horizontal = 18.dp).padding(top = 8.dp)) {
            if (showBack) BackLink("Back", onBack)
            Text(title, style = Type.Title.copy(fontSize = 26.sp))
            Spacer(Modifier.height(10.dp))
            Text(subtitle, style = Type.Body.copy(color = Palette.Muted))
            Spacer(Modifier.height(10.dp))
        }

        val list = apps
        if (list == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Palette.Plum)
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(list, key = { it.pkg }) { app ->
                    val checked = app.pkg in selected
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (checked) Palette.Lilac else Color.White)
                            .clickable(role = Role.Checkbox) {
                                selected = if (checked) selected - app.pkg else selected + app.pkg
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(app.icon, contentDescription = null, modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)))
                        Spacer(Modifier.width(14.dp))
                        Text(app.label, style = Type.BodyBold, modifier = Modifier.weight(1f), maxLines = 1)
                        Box(
                            Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(if (checked) Palette.Plum else Color.White)
                                .border(2.dp, if (checked) Palette.Plum else Palette.Periwinkle, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (checked) LineIcon(Icons.Check, Color.White, 16.dp)
                        }
                    }
                }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .background(background)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(18.dp),
        ) {
            PrimaryButton(if (selected.isEmpty()) "Skip for now" else "$doneLabel · ${selected.size} app${if (selected.size == 1) "" else "s"}") {
                onDone(selected)
            }
        }
    }
}
