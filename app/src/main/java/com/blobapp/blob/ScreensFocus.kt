package com.blobapp.blob

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ---------------------------------------------------------------- Focus

@Composable
fun FocusScreen(store: BlobStore, onOpenTasks: () -> Unit) {
    val context = LocalContext.current
    dataVersion()
    val focus = store.focus()
    val name = store.name()

    // Ticks once a second while a session runs.
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(focus.running, focus.endAt) {
        while (focus.running) {
            now = System.currentTimeMillis()
            if (now >= focus.endAt) {
                store.checkFocusFinished()
                break
            }
            delay(1000)
        }
    }

    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    Page(title = "Focus with $name", subtitle = if (focus.active) focus.task ?: "Just being present" else "Phone down, blob up") {
        if (focus.active) {
            val left = focus.remainingMillis(now)
            val total = (focus.totalMinutes * 60_000L).coerceAtLeast(1L)
            Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                TimerRing(1f - left.toFloat() / total, Modifier.size(290.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Blob(
                        Modifier.size(150.dp),
                        level = store.level(),
                        mood = if (focus.paused) BlobMood.CALM else BlobMood.FOCUSED,
                        color = store.color(),
                        hat = store.hat(),
                        breathing = focus.running,
                        description = "$name, focusing with you",
                    )
                    Text(clock(left), style = Type.Title.copy(fontSize = 40.sp))
                    Text(if (focus.paused) "paused" else "of ${focus.totalMinutes} min", style = Type.Small)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftButton(if (focus.paused) "Resume" else "Pause", Modifier.weight(1f)) {
                    if (focus.paused) store.resumeFocus() else store.pauseFocus()
                }
                SoftButton("+5 min", Modifier.weight(1f)) { store.addFocusMinutes(5) }
                SoftButton("End", Modifier.weight(1f)) { store.endFocusEarly() }
            }
            BlobCard(color = Palette.MintBg) {
                Text(
                    "Finish to earn ${focus.totalMinutes / 5 + BlobStore.FOCUS_BONUS_XP} XP. Ending early still counts the minutes you did.",
                    style = Type.Small.copy(color = Palette.MintText),
                )
            }
        } else {
            var minutes by rememberSaveable { mutableIntStateOf(25) }
            val openTasks = store.todaysTasks().filter { !it.done }
            var taskIndex by rememberSaveable { mutableIntStateOf(0) }
            val task = openTasks.getOrNull(taskIndex)

            SceneBox(Modifier.fillMaxWidth().height(220.dp)) {
                Blob(
                    Modifier.size(180.dp).align(Alignment.BottomCenter),
                    level = store.level(),
                    mood = BlobMood.CALM,
                    color = store.color(),
                    hat = store.hat(),
                )
                SpeechBubble("I'll keep you company.", Modifier.align(Alignment.TopEnd).padding(14.dp))
            }

            Text("How long?", style = Type.Section)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 25, 45, 60).forEach { m ->
                    Segment("$m", "min", minutes == m) { minutes = m }
                }
            }

            Text("Working on", style = Type.Section)
            BlobCard(
                onClick = {
                    if (openTasks.isEmpty()) onOpenTasks() else taskIndex = (taskIndex + 1) % (openTasks.size + 1)
                },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LineIcon(Icons.Tasks, Palette.Plum, 22.dp)
                    Column(Modifier.weight(1f)) {
                        Text(task?.title ?: "Nothing in particular", style = Type.BodyBold, maxLines = 1)
                        Text(
                            if (openTasks.isEmpty()) "Tap to add tasks" else "Tap to switch task",
                            style = Type.Small,
                        )
                    }
                }
            }

            PrimaryButton("Start $minutes minutes") {
                if (Build.VERSION.SDK_INT >= 33 && !FocusAlarm.canNotify(context)) {
                    askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                store.startFocus(minutes, task?.title)
            }

            val sessions = store.focusSessionsToday()
            val todayMin = store.focusMinutes(java.time.LocalDate.now())
            Text(
                if (sessions == 0) "No focus sessions yet today." else "Today: $sessions session${if (sessions == 1) "" else "s"}, ${formatMinutes(todayMin)} focused.",
                style = Type.Small,
            )
        }
    }
}

private fun clock(millis: Long): String {
    val s = (millis + 999) / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

@Composable
private fun TimerRing(progress: Float, modifier: Modifier) {
    Canvas(modifier) {
        val w = 14.dp.toPx()
        val d = size.minDimension - w
        val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
        drawCircle(Palette.Scene, size.minDimension / 2f - w)
        drawArc(Palette.LilacLine, 0f, 360f, false, tl, Size(d, d), style = Stroke(w))
        drawArc(Palette.Plum, -90f, 360f * progress.coerceIn(0f, 1f), false, tl, Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
    }
}

// ---------------------------------------------------------------- Tasks

private val TaskTags = listOf("Study", "Work", "Home", "Me")

private fun tagColors(tag: String): Pair<Color, Color> = when (tag) {
    "Study" -> Palette.Lilac to Palette.PlumDark
    "Work" -> Palette.PeachTint to Palette.Orange
    "Home" -> Palette.MintTint to Palette.MintText
    else -> Palette.RoseTint to Palette.Rose
}

@Composable
fun TasksScreen(store: BlobStore, onFocusOn: () -> Unit) {
    dataVersion()
    val tasks = store.todaysTasks()
    val done = tasks.count { it.done }
    var text by rememberSaveable { mutableStateOf("") }
    var tag by rememberSaveable { mutableStateOf(TaskTags[0]) }

    fun add() {
        if (text.isNotBlank()) {
            store.addTask(text, tag)
            text = ""
        }
    }

    Page(
        title = "Today's tasks",
        subtitle = if (tasks.isEmpty()) "Small steps feed ${store.name()}" else "$done of ${tasks.size} done · +${BlobStore.TASK_XP} XP each",
    ) {
        if (tasks.isNotEmpty()) ProgressBar(done.toFloat() / tasks.size, height = 12.dp)

        BlobCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Palette.LilacSoft)
                        .border(2.dp, Palette.LilacLine, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                ) {
                    if (text.isEmpty()) Text("Add a task…", style = Type.Body.copy(color = Palette.Muted))
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it.take(80) },
                        singleLine = true,
                        textStyle = Type.Body,
                        cursorBrush = SolidColor(Palette.Plum),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { add() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (text.isBlank()) Palette.Periwinkle else Palette.Plum)
                        .clickable(enabled = text.isNotBlank(), role = Role.Button, onClickLabel = "Add task") { add() },
                    contentAlignment = Alignment.Center,
                ) {
                    LineIcon(Icons.Plus, Color.White, 24.dp, "Add task")
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskTags.forEach { t ->
                    val (bg, fg) = tagColors(t)
                    val on = t == tag
                    Text(
                        t,
                        style = Type.Label.copy(color = if (on) Color.White else fg),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (on) fg else bg)
                            .clickable(role = Role.RadioButton) { tag = t }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        if (tasks.isEmpty()) {
            BlobCard(color = Palette.LilacSoft) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StaticBlob(Modifier.size(56.dp), mood = BlobMood.HUNGRY, color = store.color(), hat = store.hat())
                    Text("${store.name()} is hungry for a tiny win. What's one thing you'd like to do today?", style = Type.Body, modifier = Modifier.weight(1f))
                }
            }
        }

        tasks.sortedBy { it.done }.forEach { t -> TaskRow(t, store) }

        if (tasks.any { !it.done }) {
            SoftButton("Focus on a task", Modifier.fillMaxWidth(), subtext = "start a timer with ${store.name()}", onClick = onFocusOn)
        }
    }
}

@Composable
private fun TaskRow(task: BlobTask, store: BlobStore) {
    val (bg, fg) = tagColors(task.tag)
    BlobCard(padding = PaddingValues(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Checkbox, onClickLabel = if (task.done) "Mark not done" else "Mark done") { store.toggleTask(task.id) },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (task.done) Palette.Mint else Color.White)
                        .border(2.5.dp, if (task.done) Palette.Mint else Palette.Periwinkle, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (task.done) LineIcon(Icons.Check, Color.White, 16.dp)
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = Type.BodyBold.copy(
                        color = if (task.done) Palette.Muted else Palette.Ink,
                        textDecoration = if (task.done) TextDecoration.LineThrough else null,
                    ),
                )
                Spacer(Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (task.tag.isNotBlank()) Pill(task.tag, bg, fg)
                    Pill("+${task.xp} XP", if (task.done) Palette.MintTint else Palette.Butter, if (task.done) Palette.MintText else Palette.Orange)
                }
            }
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClickLabel = "Delete task") { store.deleteTask(task.id) },
                contentAlignment = Alignment.Center,
            ) {
                LineIcon(Icons.Trash, Palette.Muted, 20.dp, "Delete ${task.title}")
            }
        }
    }
}
