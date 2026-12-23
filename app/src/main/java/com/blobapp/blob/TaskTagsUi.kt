package com.blobapp.blob

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The tag chips under "Add a task": tap one to use it, hold one to change it, or make a new one.
 * [selected] is the chosen tag's name.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun TagPicker(store: BlobStore, selected: String, onSelect: (String) -> Unit) {
    dataVersion()
    val tags = store.tags()
    // null: no editor; "": a new tag; a name: changing that tag
    var editing by remember { mutableStateOf<String?>(null) }

    // wraps onto more lines, so every tag and "New tag" are always in view
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tags.forEach { t ->
            val c = TagColors.getOrElse(t.color) { TagColors[0] }
            val on = t.name == selected
            Text(
                t.name,
                style = Type.Label.copy(color = if (on) Color.White else c.deep),
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (on) c.deep else c.tint)
                    .semantics { this.selected = on }
                    .combinedClickable(
                        role = Role.RadioButton,
                        onLongClickLabel = tr("Change tag"),
                        onLongClick = { Sound.tap(); editing = t.name },
                        onClick = { onSelect(t.name); if (editing != null) editing = null },
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            )
        }
        // a dashed "+ New tag" chip
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .dashedBorder(Palette.Periwinkle)
                .clickable(role = Role.Button) { editing = if (editing == "") null else "" }
                .padding(start = 9.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            LineIcon(Icons.Plus, Palette.Plum, 16.dp)
            Text("New tag", style = Type.Label.copy(color = Palette.Plum), maxLines = 1)
        }
    }
    Spacer(Modifier.height(6.dp))
    Text("Hold a tag to change it", style = Type.Small.copy(fontSize = 12.sp))

    AnimatedVisibility(
        visible = editing != null,
        enter = expandVertically(tween(260)) + fadeIn(tween(220)),
        exit = shrinkVertically(tween(220)) + fadeOut(tween(160)),
    ) {
        val key = editing
        if (key != null) {
            // a fresh editor for each tag (or for a new one)
            androidx.compose.runtime.key(key) {
                TagEditor(
                    store = store,
                    editing = key.ifEmpty { null },
                    onDone = { saved ->
                        if (saved != null) onSelect(saved)
                        else if (key.isNotEmpty() && store.tags().none { it.name == selected }) onSelect(store.tags().firstOrNull()?.name ?: "")
                        editing = null
                    },
                )
            }
        }
    }
}

/** Name and colour for a new tag, or for changing [editing]. [onDone] gets the saved name, or null. */
@Composable
private fun TagEditor(store: BlobStore, editing: String?, onDone: (String?) -> Unit) {
    val tags = store.tags()
    val current = tags.firstOrNull { it.name == editing }
    val usedBy = tags.filter { it.name != editing }.associate { it.color to it.name }
    var name by remember { mutableStateOf(current?.name ?: "") }
    var color by remember {
        mutableIntStateOf(current?.color ?: TagColors.indices.firstOrNull { it !in usedBy } ?: -1)
    }
    var tried by remember { mutableStateOf(false) }
    val problem = store.tagProblem(name, color, editing)
    val full = color < 0

    fun save() {
        tried = true
        if (problem != null || full) return
        val ok = if (editing == null) store.addTag(name, color) else store.updateTag(editing, name, color)
        if (ok) { Sound.tap(); onDone(name.trim().take(TaskTag.MAX_NAME)) }
    }

    Column(
        Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Palette.LilacSoft)
            .border(2.dp, Palette.LilacLine, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(if (editing == null) "New tag" else "Change tag", style = Type.Section)

        // name, with a live preview of the chip
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Palette.Card)
                    .border(2.dp, Palette.LilacLine, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                if (name.isEmpty()) Text("Tag name", style = Type.Body.copy(color = Palette.Muted))
                BasicTextField(
                    value = name,
                    onValueChange = { name = it.take(TaskTag.MAX_NAME) },
                    singleLine = true,
                    textStyle = Type.Body,
                    cursorBrush = SolidColor(Palette.Plum),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { save() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            val c = TagColors.getOrNull(color)
            if (c != null) {
                Text(
                    name.trim().ifEmpty { tr("Tag name") },
                    style = Type.Label.copy(color = Color.White),
                    maxLines = 1,
                    modifier = Modifier.widthIn(max = 130.dp).clip(RoundedCornerShape(50)).background(c.deep).padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }

        // the colours: five to a row; a colour another tag uses is faded and crossed out
        Text("Pick a colour", style = Type.Label.copy(color = Palette.Muted))
        TagColors.indices.chunked(5).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                row.forEach { i -> ColorDot(i, chosen = i == color, usedBy = usedBy[i]) { color = i } }
            }
        }
        if (full) Text("Every colour is in use. Remove a tag to free one.", style = Type.Small.copy(color = Palette.Rose))
        else if (tried && problem != null) Text(problem, style = Type.Small.copy(color = Palette.Rose))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (editing != null) {
                SoftButton("Delete", Modifier.weight(1f), height = 48.dp) {
                    store.deleteTag(editing); Sound.tap(); onDone(null)
                }
            } else {
                SoftButton("Cancel", Modifier.weight(1f), height = 48.dp) { onDone(null) }
            }
            val ready = problem == null && !full
            Box(
                Modifier
                    .weight(1.4f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (ready) Palette.Plum else Palette.Periwinkle)
                    .clickable(role = Role.Button) { save() }
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(if (editing == null) "Add tag" else "Save tag", style = Type.BodyBold.copy(color = Color.White))
            }
        }
    }
}

@Composable
private fun ColorDot(index: Int, chosen: Boolean, usedBy: String?, onPick: () -> Unit) {
    val c = TagColors[index]
    val used = usedBy != null
    val grow by animateFloatAsState(if (chosen) 1.12f else 1f, tween(180), label = "dot")
    val label = if (used) tr("Colour ${index + 1}, used by $usedBy") else tr("Colour ${index + 1}")
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(enabled = !used, role = Role.RadioButton) { Sound.tap(); onPick() }
            .semantics(mergeDescendants = true) {
                contentDescription = label
                selected = chosen
                if (used) disabled()
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .scale(grow)
                .size(36.dp)
                .clip(CircleShape)
                .background(if (used) c.deep.copy(alpha = 0.28f) else c.deep)
                .then(if (chosen) Modifier.border(3.dp, Color.White, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (chosen) LineIcon(Icons.Check, Color.White, 18.dp)
            if (used) {
                Canvas(Modifier.size(36.dp)) {
                    drawLine(Color.White, Offset(size.width * 0.25f, size.height * 0.75f), Offset(size.width * 0.75f, size.height * 0.25f), 3.dp.toPx(), StrokeCap.Round)
                }
            }
        }
        if (chosen) {
            Canvas(Modifier.size(46.dp)) { drawCircle(c.deep, style = Stroke(2.5.dp.toPx())) }
        }
    }
}

private fun Modifier.dashedBorder(color: Color): Modifier = this.drawBehind {
    val w = 1.8.dp.toPx()
    drawRoundRect(
        color,
        topLeft = Offset(w / 2, w / 2),
        size = Size(size.width - w, size.height - w),
        cornerRadius = CornerRadius(size.height / 2),
        style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
    )
}
