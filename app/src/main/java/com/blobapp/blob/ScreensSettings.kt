package com.blobapp.blob

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Settings: language, how loud things are, vibration, and the tour again. Every change applies at once. */
@Composable
fun SettingsScreen(store: BlobStore, onReplayTour: () -> Unit) {
    dataVersion()
    val context = LocalContext.current
    val name = store.name()
    Page("Settings", "Make $name's house feel just right.") {

        // ---- Colour theme: each one chosen for how it helps you feel and work
        Text("Colour theme", style = Type.Section)
        BlobCard(padding = PaddingValues(6.dp)) {
            Themes.all.forEach { ThemeRow(it) { Themes.set(context, it) } }
            Text(
                "Every theme uses soft, light colours, which feel calm, with one gentle accent so your eye knows where to go. None is built on red, which tends to make tasks feel more stressful.",
                style = Type.Small.copy(fontSize = 12.sp),
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp),
            )
        }

        // ---- Language: the four main ones, then the rest behind a drop-down
        Text("Language", style = Type.Section)
        val inMore = Lang.more.any { it.code == Lang.code }
        var showMore by rememberSaveable { mutableStateOf(inMore) }
        BlobCard(padding = PaddingValues(6.dp)) {
            Lang.main.forEach { LanguageRow(it) { Lang.set(context, it.code) } }
            val turn by animateFloatAsState(if (showMore) 180f else 0f, tween(260), label = "chevron")
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button) { showMore = !showMore }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("More languages", style = Type.BodyBold.copy(color = Palette.Plum))
                    if (inMore && !showMore) {
                        androidx.compose.material3.Text(Lang.more.first { it.code == Lang.code }.name, style = Type.Small)
                    }
                }
                Canvas(Modifier.size(20.dp).rotate(turn)) {
                    val w = size.width
                    val h = size.height
                    drawLine(Palette.Plum, Offset(w * 0.22f, h * 0.38f), Offset(w * 0.5f, h * 0.66f), 2.4.dp.toPx(), StrokeCap.Round)
                    drawLine(Palette.Plum, Offset(w * 0.5f, h * 0.66f), Offset(w * 0.78f, h * 0.38f), 2.4.dp.toPx(), StrokeCap.Round)
                }
            }
            AnimatedVisibility(
                visible = showMore,
                enter = expandVertically(tween(280)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(240)) + fadeOut(tween(160)),
            ) {
                Column {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(1.dp).background(Palette.LilacLine))
                    Lang.more.forEach { LanguageRow(it) { Lang.set(context, it.code) } }
                }
            }
        }

        // ---- Sound
        Text("Sound", style = Type.Section)
        BlobCard {
            VolumeRow("Music", Settings.musicVolume, onChange = { Settings.setMusic(context, it) }, onDone = {})
            Spacer(Modifier.height(14.dp))
            VolumeRow("Sound effects", Settings.soundVolume, onChange = { Settings.setSounds(context, it) }, onDone = { Sound.tap() })
        }

        // ---- Touch
        Text("Touch", style = Type.Section)
        BlobCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Vibration", style = Type.BodyBold)
                    Text("A buzz when you rub $name, and soft ticks on touch", style = Type.Small)
                }
                Spacer(Modifier.width(10.dp))
                Switch(
                    checked = Settings.haptics,
                    onCheckedChange = {
                        Sound.tap()
                        Settings.setHaptics(context, it)
                        if (it) Haptics.purr(context)
                    },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Palette.Plum,
                        uncheckedTrackColor = Palette.LilacSoft,
                        uncheckedBorderColor = Palette.LilacLine,
                        uncheckedThumbColor = Palette.Periwinkle,
                    ),
                )
            }
        }

        // ---- Help
        Text("Help", style = Type.Section)
        BlobCard(onClick = onReplayTour) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Take the tour again", style = Type.BodyBold)
                    Text("$name shows you around the house, step by step", style = Type.Small)
                }
                LineIcon(Icons.Star, Palette.Plum, 22.dp)
            }
        }

        // ---- Privacy
        Text("Privacy", style = Type.Section)
        BlobCard(onClick = {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Privacy policy", style = Type.BodyBold)
                    Text("What Blob keeps, and why almost nothing leaves your phone", style = Type.Small)
                }
                LineIcon(Icons.Shield, Palette.Plum, 22.dp)
            }
        }
    }
}

const val PRIVACY_POLICY_URL = "https://keerthivasan244.github.io/blob-app/privacy"

@Composable
private fun ThemeRow(theme: Themes.AppTheme, onPick: () -> Unit) {
    val selected = Themes.current.id == theme.id
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Palette.Lilac else Color.Transparent)
            .clickable(role = Role.RadioButton, onClick = onPick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // a little preview of the theme: its page, a card on it, and its accent
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(theme.bg)
                .border(1.dp, theme.line, RoundedCornerShape(12.dp)),
        ) {
            Box(Modifier.padding(start = 7.dp, top = 8.dp).size(width = 22.dp, height = 14.dp).clip(RoundedCornerShape(4.dp)).background(theme.card))
            Box(Modifier.align(Alignment.BottomEnd).padding(end = 7.dp, bottom = 7.dp).size(14.dp).clip(CircleShape).background(theme.accent))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(theme.name, style = Type.BodyBold)
            Text(theme.why, style = Type.Small.copy(fontSize = 12.sp, lineHeight = 16.sp))
        }
        Spacer(Modifier.width(10.dp))
        RadioDot(selected)
    }
}

@Composable
private fun LanguageRow(option: Lang.Option, onPick: () -> Unit) {
    val selected = Lang.code == option.code
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Palette.Lilac else Color.Transparent)
            .clickable(role = Role.RadioButton, onClick = onPick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // the language's own name, never translated, so anyone can find theirs
        Column(Modifier.weight(1f)) {
            androidx.compose.material3.Text(option.name, style = Type.BodyBold)
            if (option.english != option.name) {
                androidx.compose.material3.Text(option.english, style = Type.Small.copy(fontSize = 12.sp))
            }
        }
        RadioDot(selected)
    }
}

@Composable
private fun VolumeRow(label: String, value: Float, onChange: (Float) -> Unit, onDone: () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = Type.BodyBold, modifier = Modifier.weight(1f))
            Text(if (value <= 0.005f) "Off" else "${(value * 100).roundToInt()}%", style = Type.Label.copy(color = Palette.Plum))
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SpeakerIcon(loud = false)
            Spacer(Modifier.width(10.dp))
            SmoothSlider(value, onChange, onDone, label, Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            SpeakerIcon(loud = true)
        }
    }
}

/**
 * A big, easy slider: put your finger anywhere on it and slide. The fill and the knob follow the
 * finger exactly, with no steps.
 */
@Composable
private fun SmoothSlider(value: Float, onChange: (Float) -> Unit, onDone: () -> Unit, label: String, modifier: Modifier = Modifier) {
    val change by rememberUpdatedState(onChange)
    val done by rememberUpdatedState(onDone)
    var dragging by remember { mutableStateOf(false) }
    val knob by animateFloatAsState(if (dragging) 1.15f else 1f, tween(160), label = "knob")
    val density = LocalDensity.current
    val labelText = tr(label)
    BoxWithConstraints(
        modifier
            .height(44.dp)
            .semantics {
                contentDescription = labelText
                progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
                setProgress { v -> change(v.coerceIn(0f, 1f)); done(); true }
            }
            .pointerInput(Unit) {
                val knobRadius = 14.dp.toPx()
                fun at(x: Float) = ((x - knobRadius) / (size.width - 2 * knobRadius)).coerceIn(0f, 1f)
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    dragging = true
                    change(at(down.position.x))
                    while (true) {
                        val event = awaitPointerEvent()
                        val c = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!c.pressed) break
                        if (c.positionChange() != Offset.Zero) change(at(c.position.x))
                        c.consume()
                    }
                    dragging = false
                    done()
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val knobR = 14.dp
        val travel = maxWidth - knobR * 2
        // track
        Box(
            Modifier
                .padding(horizontal = 4.dp)
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Palette.Lilac),
        )
        // fill
        Box(
            Modifier
                .padding(start = 4.dp)
                .width((travel * value + knobR).coerceAtLeast(12.dp))
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Brush.horizontalGradient(listOf(Palette.Periwinkle, Palette.Plum))),
        )
        // knob
        val px = with(density) { (travel * value).toPx() }
        Box(
            Modifier
                .offset(x = with(density) { px.toDp() })
                .size(knobR * 2)
                .graphicsLayer { scaleX = knob; scaleY = knob }
                .shadow(6.dp, CircleShape, ambientColor = Palette.Plum, spotColor = Palette.Plum)
                .clip(CircleShape)
                .background(Palette.Card)
                .border(3.dp, Palette.Plum, CircleShape),
        )
    }
}

@Composable
private fun SpeakerIcon(loud: Boolean) {
    Canvas(Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val body = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.12f, h * 0.38f); lineTo(w * 0.3f, h * 0.38f); lineTo(w * 0.52f, h * 0.18f)
            lineTo(w * 0.52f, h * 0.82f); lineTo(w * 0.3f, h * 0.62f); lineTo(w * 0.12f, h * 0.62f); close()
        }
        drawPath(body, Palette.Plum.copy(alpha = if (loud) 1f else 0.55f))
        val stroke = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round)
        drawArc(Palette.Plum.copy(alpha = if (loud) 1f else 0.55f), -45f, 90f, false, Offset(w * 0.42f, h * 0.32f), androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.36f), style = stroke)
        if (loud) drawArc(Palette.Plum, -50f, 100f, false, Offset(w * 0.4f, h * 0.16f), androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.68f), style = stroke)
    }
}

@Composable
private fun RadioDot(selected: Boolean) {
    Box(
        Modifier
            .size(22.dp)
            .clip(CircleShape)
            .border(2.dp, if (selected) Palette.Plum else Palette.LilacLine, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Box(Modifier.size(11.dp).clip(CircleShape).background(Palette.Plum))
    }
}
