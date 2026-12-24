package com.blobapp.blob

import android.content.Intent
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale

private fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Hello, night owl"
}

@Composable
fun TodayScreen(store: BlobStore) {
    val context = LocalContext.current
    dataVersion()
    val name = store.name()
    val watcherOn = PhoneAccess.isWatcherEnabled(context)
    val mood = BlobMoods.current(context, store)
    val xp = store.xp()
    val level = BlobLevel.levelFor(xp)
    val tasks = store.todaysTasks()
    val pending = store.pendingRewards().firstOrNull()
    val today = store.stats(LocalDate.now())

    Page(title = greeting(), subtitle = "$name is ${moodWord(mood)} today") {
        WeekStrip(store, store.color())

        SceneBox(Modifier.fillMaxWidth().height(250.dp)) {
            Blob(
                modifier = Modifier.size(200.dp).align(Alignment.BottomCenter).padding(bottom = 6.dp),
                level = level,
                mood = mood,
                color = store.color(),
                hat = store.hat(),
                description = "$name, ${moodWord(mood)}",
            )
            SpeechBubble(BlobMoods.line(mood, watcherOn), Modifier.align(Alignment.TopEnd).padding(14.dp))
        }

        // Level and glow
        BlobCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Level $level", style = Type.Heading)
                    val next = BlobLevel.xpToReach(level + 1)
                    Text("${next - xp} XP to level ${level + 1}", style = Type.Small)
                }
                Pill("+${today.xpGained} XP today", Palette.Lilac, Palette.PlumDark)
            }
            Spacer(Modifier.height(10.dp))
            ProgressBar(BlobLevel.progress(xp))
        }

        if (!watcherOn) SetupCard()

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(Modifier.weight(1f), "${today.resisted}", "walk-aways", Palette.MintBg, Palette.MintText)
            StatTile(Modifier.weight(1f), "${today.focusMinutes}", "focus min", Palette.PeachTint, Palette.Orange)
            StatTile(
                Modifier.weight(1f),
                "${tasks.count { it.done }}/${tasks.size}",
                "tasks",
                Palette.Lilac,
                Palette.PlumDark,
            )
        }

        if (pending != null) {
            val mins = ((pending.dueAtMillis - System.currentTimeMillis()) / 60_000L + 1).coerceAtLeast(1)
            BlobCard(color = Palette.MintBg) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LineIcon(Icons.Sprout, Palette.MintText, 26.dp)
                    Column {
                        Text("+${BlobStore.RESIST_XP} XP on its way", style = Type.BodyBold)
                        Text(
                            "Stay off ${PhoneAccess.appLabel(context, pending.pkg)} for $mins more min",
                            style = Type.Small,
                        )
                    }
                }
            }
        }

        StatsHistory(store)
    }
}

fun moodWord(mood: BlobMood) = when (mood) {
    BlobMood.HAPPY -> "glowing"
    BlobMood.CALM -> "calm"
    BlobMood.WORRIED -> "a little worried"
    BlobMood.SLEEPY -> "sleepy"
    BlobMood.FOCUSED -> "focusing"
    BlobMood.HUNGRY -> "hungry"
}

/** This week, Sunday to Saturday. Only today is picked out; days still to come wait, empty. */
@Composable
private fun WeekStrip(store: BlobStore, color: BlobColor) {
    val today = LocalDate.now()
    val start = weekStart(today)
    BlobCard(padding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (0L..6L).map { start.plusDays(it) }.forEach { day ->
                val isToday = day == today
                val future = day.isAfter(today)
                Column(
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isToday) Palette.Lilac else Color.Transparent)
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    androidx.compose.material3.Text(
                        day.dayOfWeek.getDisplayName(TextStyle.SHORT, Lang.locale).take(2),
                        style = Type.Label.copy(fontSize = 11.sp, color = if (isToday) Palette.Plum else Palette.Muted),
                    )
                    Spacer(Modifier.height(4.dp))
                    val m = if (future) null else BlobMoods.forDay(store.stats(day))
                    if (m == null) {
                        Box(
                            Modifier.size(30.dp).clip(CircleShape)
                                .border(2.dp, if (future) Palette.LilacLine.copy(alpha = 0.5f) else Palette.LilacLine, CircleShape),
                        )
                    } else {
                        StaticBlob(Modifier.size(32.dp), level = 1, mood = m, color = color)
                    }
                    Spacer(Modifier.height(2.dp))
                    androidx.compose.material3.Text(
                        "${day.dayOfMonth}",
                        style = Type.Label.copy(fontSize = 10.sp, color = if (isToday) Palette.Plum else Palette.Muted.copy(alpha = if (future) 0.5f else 1f)),
                    )
                }
            }
        }
    }
}

@Composable
fun StatTile(modifier: Modifier, value: String, label: String, background: Color, color: Color) {
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = Type.Big.copy(color = color))
        Text(label, style = Type.Small.copy(color = color), textAlign = TextAlign.Center)
    }
}

/** Shown until the watcher is on: how to switch it on, including Android's restricted-settings step. */
@Composable
fun SetupCard() {
    val context = LocalContext.current
    var asking by remember { mutableStateOf(false) }
    BlobCard(color = Palette.Butter) {
        Text("Wake up your blob", style = Type.Heading)
        Spacer(Modifier.height(4.dp))
        Text(
            "Turn on Blob Watcher so it can pause you before the apps you chose. It only notices which app opens, never what's on screen, and nothing leaves your phone.",
            style = Type.Body,
        )
        Spacer(Modifier.height(6.dp))
        Text("In the list, tap “Blob Watcher” (maybe under “Downloaded apps”) and switch it on.", style = Type.Small)
        Spacer(Modifier.height(10.dp))
        PrimaryButton("Turn on Blob Watcher") {
            if (PhoneAccess.hasWatcherConsent(context)) PhoneAccess.openAccessibilitySettings(context) else asking = true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !PhoneAccess.fromPlayStore(context)) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Switch greyed out? Open App info, tap ⋮ (top right), choose “Allow restricted settings”, then try again.",
                style = Type.Small,
            )
            Spacer(Modifier.height(8.dp))
            SoftButton("Open App info", Modifier.fillMaxWidth()) { PhoneAccess.openAppInfo(context) }
        }
    }
    if (asking) {
        WatcherConsent(
            onAgree = {
                asking = false
                PhoneAccess.setWatcherConsent(context, true)
                PhoneAccess.openAccessibilitySettings(context)
            },
            onDecline = { asking = false },
        )
    }
}

/**
 * The prominent disclosure Google Play asks for before an app sends you to turn on an
 * Accessibility service: what Blob Watcher sees, what it does with it, and that you choose.
 */
@Composable
fun WatcherConsent(onAgree: () -> Unit, onDecline: () -> Unit) {
    Dialog(onDismissRequest = onDecline, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .padding(20.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Palette.Card)
                .verticalScrollCompat()
                .padding(22.dp),
        ) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(Palette.MintBg), contentAlignment = Alignment.Center) {
                LineIcon(Icons.Shield, Palette.MintText, 28.dp)
            }
            Spacer(Modifier.height(12.dp))
            Text("Blob Watcher uses Accessibility", style = Type.Heading)
            Spacer(Modifier.height(6.dp))
            Text(
                "To pause you before the apps you chose, Blob uses Android's Accessibility service. Please read what it does before you turn it on.",
                style = Type.Body.copy(color = Palette.Muted),
            )
            Spacer(Modifier.height(14.dp))
            ConsentPoint(Icons.Check, "What it sees", "Only the name of the app that opens, such as “YouTube”. It never reads what's on your screen, what you type, your messages or your passwords.")
            ConsentPoint(Icons.Clock, "What it does", "When one of your guarded apps opens, it shows the pause screen first. If you choose to walk away, it takes you to your home screen.")
            ConsentPoint(Icons.Heart, "Where it goes", "Nowhere. Which apps you open stays on your phone, only for your blob and your numbers. Nothing is sent or shared.")
            ConsentPoint(Icons.Lock, "You're in charge", "You can turn Blob Watcher off any time in Android's Accessibility settings. Blob works without it, just without the pause.")
            Spacer(Modifier.height(16.dp))
            PrimaryButton("I agree, open settings", onClick = onAgree)
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier.fillMaxWidth().heightIn(min = 46.dp).clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onDecline),
                contentAlignment = Alignment.Center,
            ) { Text("Not now", style = Type.BodyBold.copy(color = Palette.Plum)) }
        }
    }
}

@Composable
private fun ConsentPoint(icon: ImageVector, title: String, body: String) {
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(Palette.Lilac), contentAlignment = Alignment.Center) {
            LineIcon(icon, Palette.Plum, 16.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = Type.BodyBold)
            Text(body, style = Type.Small)
        }
    }
}

// ---------------------------------------------------------------- Weekly dream

@Composable
fun DreamScreen(store: BlobStore) {
    val context = LocalContext.current
    dataVersion()
    val days = store.lastDays(7)
    val name = store.name()
    val resisted = days.sumOf { it.resisted }
    val focus = days.sumOf { it.focusMinutes }
    val tasks = days.sumOf { it.tasksDone }
    val xp = days.sumOf { it.xpGained }
    val saved = resisted * BlobStore.MINUTES_SAVED_PER_WALK_AWAY
    val best = days.maxByOrNull { it.focusMinutes + it.resisted * 10 + it.tasksDone * 15 }
    val streak = store.streak()

    Page(
        title = "$name's weekly dream",
        subtitle = "What you two did these 7 days",
    ) {
        SceneBox(Modifier.fillMaxWidth().height(200.dp), background = Palette.SceneDeep) {
            Blob(
                Modifier.size(170.dp).align(Alignment.BottomCenter),
                level = store.level(),
                mood = if (resisted + focus + tasks > 0) BlobMood.HAPPY else BlobMood.SLEEPY,
                color = store.color(),
                hat = store.hat(),
            )
            SpeechBubble(
                if (saved > 0) "We saved about ${formatMinutes(saved)} this week!" else "Let's make next week dreamy.",
                Modifier.align(Alignment.TopStart).padding(14.dp),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(Modifier.weight(1f), "$resisted", "walk-aways", Palette.MintBg, Palette.MintText)
            StatTile(Modifier.weight(1f), formatMinutes(focus), "focused", Palette.PeachTint, Palette.Orange)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(Modifier.weight(1f), "$tasks", "tasks done", Palette.Lilac, Palette.PlumDark)
            StatTile(Modifier.weight(1f), "+$xp", "XP grown", Palette.Butter, Palette.Orange)
        }

        BlobCard {
            Text("Focus minutes", style = Type.Section)
            Spacer(Modifier.height(12.dp))
            FocusBars(days)
        }

        BlobCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LineIcon(Icons.Heart, Palette.Rose, 26.dp)
                Column {
                    Text(if (streak > 0) "$streak-day streak" else "No streak yet", style = Type.BodyBold)
                    Text(
                        if (best != null && (best.focusMinutes + best.resisted + best.tasksDone) > 0) {
                            "Best day: ${best.day.dayOfWeek.getDisplayName(TextStyle.FULL, Lang.locale)}"
                        } else {
                            "Walk away, focus or tick a task to start one"
                        },
                        style = Type.Small,
                    )
                }
            }
        }

        PrimaryButton("Share my week") {
            val text = "My week with my blob $name: $resisted walk-aways, ${formatMinutes(focus)} of focus, " +
                "$tasks tasks done, about ${formatMinutes(saved)} of scrolling saved."
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            context.startActivity(Intent.createChooser(send, "Share your week"))
        }
    }
}

fun formatMinutes(m: Int): String {
    // short hour and minute marks in the chosen language ("@h" and "@m" in the tables)
    val h = tr("@h").takeIf { it != "@h" } ?: "h"
    val n = tr("@m").takeIf { it != "@m" } ?: "m"
    return when {
        m < 60 -> "$m$n"
        m % 60 == 0 -> "${m / 60}$h"
        else -> "${m / 60}$h ${m % 60}$n"
    }
}

@Composable
private fun FocusBars(days: List<DayStats>) {
    val max = (days.maxOfOrNull { it.focusMinutes } ?: 0).coerceAtLeast(30)
    Row(Modifier.fillMaxWidth().height(140.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
        days.forEach { d ->
            val isToday = d.day == LocalDate.now()
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                if (d.focusMinutes > 0) Text("${d.focusMinutes}", style = Type.Label.copy(fontSize = 10.sp, color = Palette.Muted))
                Box(
                    Modifier
                        .padding(top = 2.dp)
                        .width(18.dp)
                        .height((96f * d.focusMinutes / max).coerceAtLeast(4f).dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isToday) Palette.Plum else Palette.Periwinkle)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    d.day.dayOfWeek.getDisplayName(TextStyle.SHORT, Lang.locale).take(2),
                    style = Type.Label.copy(fontSize = 11.sp, color = if (isToday) Palette.Plum else Palette.Muted),
                )
            }
        }
    }
}
