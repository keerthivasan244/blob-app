package com.blobapp.blob

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Works out what to show for [pkg], then shows the pause screen. */
@Composable
internal fun PauseFlow(
    pkg: String,
    store: BlobStore,
    onEnter: (minutes: Int) -> Unit,
    onWalkAway: () -> Unit,
    onFocusInstead: () -> Unit,
) {
    val context = LocalContext.current
    val opens = remember(pkg) { store.opensToday(pkg) }
    val focus = remember { store.focus() }
    PauseScreen(
        name = remember { store.name() },
        appName = remember(pkg) { PhoneAccess.appLabel(context, pkg) },
        opensToday = opens,
        countdownSeconds = remember(pkg) { store.pauseSeconds(opens) },
        level = remember { store.level() },
        color = remember { store.color() },
        hat = remember { store.hat() },
        focusMinutesLeft = if (focus.active) ((focus.remainingMillis() + 59_999L) / 60_000L).toInt() else null,
        nextTask = remember { store.firstOpenTask()?.title },
        onEnter = onEnter,
        onWalkAway = onWalkAway,
        onFocusInstead = onFocusInstead,
    )
}

@Composable
internal fun PauseScreen(
    name: String,
    appName: String,
    opensToday: Int,
    countdownSeconds: Int,
    level: Int,
    color: BlobColor,
    hat: BlobHat,
    focusMinutesLeft: Int?,
    nextTask: String?,
    onEnter: (minutes: Int) -> Unit,
    onWalkAway: () -> Unit,
    onFocusInstead: () -> Unit,
) {
    var remaining by remember { mutableIntStateOf(countdownSeconds) }
    var leaving by remember { mutableStateOf(false) }
    val focusing = focusMinutesLeft != null

    LaunchedEffect(Unit) {
        while (remaining > 0) {
            delay(1000)
            remaining--
        }
    }

    val walkAway = {
        if (!leaving) {
            leaving = true
            onWalkAway()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Lavender)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Pill(
            if (focusing) "Focus session · $focusMinutesLeft min left" else "Opened ${ordinal(opensToday)} time today",
            background = if (focusing) Palette.MintTint else Color.White,
            color = if (focusing) Palette.MintText else Palette.Plum,
        )
        Spacer(Modifier.height(14.dp))

        Box(Modifier.size(250.dp), contentAlignment = Alignment.Center) {
            BreathingRings(Modifier.fillMaxSize())
            Blob(
                modifier = Modifier.size(190.dp),
                level = level,
                mood = if (leaving) BlobMood.HAPPY else if (focusing) BlobMood.FOCUSED else BlobMood.CALM,
                color = color,
                hat = hat,
                breathing = !leaving,
                description = "$name, breathing slowly",
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            when {
                leaving -> "Yay! Proud of you."
                focusing -> "We're focusing, remember?"
                else -> "Take a breath with $name"
            },
            style = Type.Title.copy(fontSize = 27.sp),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            when {
                leaving -> "Stay away for ${BlobStore.RESIST_HOLD_MINUTES} minutes and $name gets +${BlobStore.RESIST_XP} XP."
                focusing -> "$appName can wait $focusMinutesLeft more minutes. $name is right here with you."
                else -> "Do you really want to open $appName right now?"
            },
            style = Type.Body.copy(color = Palette.Muted),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(18.dp))

        PrimaryButton(if (focusing) "Back to focus" else "No, take me back", enabled = !leaving) {
            if (focusing) {
                if (!leaving) {
                    leaving = true
                    onFocusInstead()
                }
            } else {
                walkAway()
            }
        }

        Spacer(Modifier.height(12.dp))

        if (remaining > 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LineIcon(Icons.Clock, Palette.Muted, 18.dp)
                Text("You can choose in $remaining…", style = Type.Small)
            }
        } else {
            AnimatedVisibility(visible = !leaving, enter = fadeIn()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SoftButton("Yes, 2 min", Modifier.weight(1f), subtext = "a quick look") { onEnter(2) }
                    SoftButton("Yes, 10 min", Modifier.weight(1f), subtext = "then I'll ask again") { onEnter(10) }
                }
            }
        }

        if (!focusing && !leaving) {
            Spacer(Modifier.height(16.dp))
            BlobCard(color = Palette.PeachTint, onClick = { if (!leaving) { leaving = true; onFocusInstead() } }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LetterTile("25", Palette.PeachDeep, Palette.Orange, 44.dp)
                    Column(Modifier.weight(1f)) {
                        Text("Focus with $name instead", style = Type.BodyBold)
                        Text(
                            if (nextTask != null) "25 minutes on “$nextTask”" else "25 calm minutes, +${BlobStore.FOCUS_BONUS_XP} bonus XP",
                            style = Type.Small,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** Soft rings that grow and fade, in time with the blob's breathing. */
@Composable
private fun BreathingRings(modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "rings")
    val grow by t.animateFloat(
        0.62f, 1f,
        infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "grow",
    )
    Canvas(modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Palette.Scene, r * grow, c)
        drawCircle(Palette.SceneDeep.copy(alpha = 0.6f), r * grow, c, style = Stroke(2.dp.toPx()))
        drawCircle(Palette.SceneDeep.copy(alpha = 0.35f), r * grow * 0.8f, c, style = Stroke(2.dp.toPx()))
        sparkle(Offset(size.width * 0.86f, size.height * 0.18f), r * 0.14f, Color(0xFF8F7FF0))
        sparkle(Offset(size.width * 0.12f, size.height * 0.7f), r * 0.08f, Color.White)
    }
}

internal fun ordinal(n: Int): String {
    val suffix = if (n % 100 in 11..13) "th" else when (n % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
    return "$n$suffix"
}
