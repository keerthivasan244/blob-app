package com.blobapp.blob

import android.content.Intent
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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

/** A still blob, cheap enough to draw many times (week strip, hat previews). */
@Composable
fun StaticBlob(
    modifier: Modifier,
    level: Int = 3,
    mood: BlobMood = BlobMood.CALM,
    color: BlobColor = BlobColors[0],
    hat: BlobHat = BlobHat.NONE,
) {
    Canvas(modifier) {
        drawBlobFrame(level, mood, color, hat, phase = 0.8f, breath = 1f, blink = 1f, bob = 0.5f, breathing = false)
    }
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Hello, night owl"
}

@Composable
fun TodayScreen(
    store: BlobStore,
    onOpenDream: () -> Unit,
    onOpenGuard: () -> Unit,
    onGoTo: (Tab) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    dataVersion()
    val name = store.name()
    val watcherOn = PhoneAccess.isWatcherEnabled(context)
    val mood = BlobMoods.current(context, store)
    val xp = store.xp()
    val level = BlobLevel.levelFor(xp)
    val days = store.lastDays(7)
    val tasks = store.todaysTasks()
    val focus = store.focus()
    val pending = store.pendingRewards().firstOrNull()
    val today = days.last()

    Page(title = greeting(), subtitle = "$name is ${moodWord(mood)} today", top = onBack?.let { back -> { BackLink("Home", back) } }) {
        WeekStrip(days, store.color())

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

        val next = tasks.firstOrNull { !it.done }
        BlobCard(color = Palette.PeachTint, onClick = { onGoTo(Tab.FOCUS) }) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LetterTile(if (focus.active) "▶" else "25", Palette.PeachDeep, Palette.Orange, 46.dp)
                Column(Modifier.weight(1f)) {
                    Text(if (focus.active) "Focus session in progress" else "Focus with $name", style = Type.BodyBold)
                    Text(
                        when {
                            focus.active -> "Tap to see the timer"
                            next != null -> "Next up: ${next.title}"
                            else -> "25 calm minutes, +${BlobStore.FOCUS_BONUS_XP} bonus XP"
                        },
                        style = Type.Small,
                        maxLines = 1,
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LinkTile(Modifier.weight(1f), Icons.Star, "Weekly dream", "Your week with $name", onOpenDream)
            LinkTile(Modifier.weight(1f), Icons.Shield, "Guarded apps", "${store.limitedApps().size} guarded", onOpenGuard)
        }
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

@Composable
private fun WeekStrip(days: List<DayStats>, color: BlobColor) {
    BlobCard(padding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            days.forEach { d ->
                val isToday = d.day == LocalDate.now()
                Column(
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isToday) Palette.Lilac else Color.Transparent)
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        d.day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(2),
                        style = Type.Label.copy(fontSize = 11.sp, color = if (isToday) Palette.Plum else Palette.Muted),
                    )
                    Spacer(Modifier.height(4.dp))
                    val m = BlobMoods.forDay(d)
                    if (m == null) {
                        Box(Modifier.size(30.dp).clip(CircleShape).border(2.dp, Palette.LilacLine, CircleShape))
                    } else {
                        StaticBlob(Modifier.size(32.dp), level = 1, mood = m, color = color)
                    }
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

@Composable
private fun LinkTile(modifier: Modifier, icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    BlobCard(modifier, onClick = onClick) {
        LineIcon(icon, Palette.Plum, 24.dp)
        Spacer(Modifier.height(8.dp))
        Text(title, style = Type.BodyBold)
        Text(subtitle, style = Type.Small, maxLines = 1)
    }
}

/** Shown until the watcher is on: how to switch it on, including Android's restricted-settings step. */
@Composable
fun SetupCard() {
    val context = LocalContext.current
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
        PrimaryButton("Open Accessibility settings") { PhoneAccess.openAccessibilitySettings(context) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Switch greyed out? Open App info, tap ⋮ (top right), choose “Allow restricted settings”, then try again.",
                style = Type.Small,
            )
            Spacer(Modifier.height(8.dp))
            SoftButton("Open App info", Modifier.fillMaxWidth()) { PhoneAccess.openAppInfo(context) }
        }
    }
}

// ---------------------------------------------------------------- Weekly dream

@Composable
fun DreamScreen(store: BlobStore, onBack: () -> Unit) {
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
        top = { BackLink("Today", onBack) },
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
                            "Best day: ${best.day.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())}"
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

fun formatMinutes(m: Int): String = when {
    m < 60 -> "${m}m"
    m % 60 == 0 -> "${m / 60}h"
    else -> "${m / 60}h ${m % 60}m"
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
                    d.day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(2),
                    style = Type.Label.copy(fontSize = 11.sp, color = if (isToday) Palette.Plum else Palette.Muted),
                )
            }
        }
    }
}
