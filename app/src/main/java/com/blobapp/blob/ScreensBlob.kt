package com.blobapp.blob

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------- Wardrobe

private enum class Wardrobe(val label: String) { COLOUR("Colour"), HAT("Hat"), NAME("Name") }

/**
 * Dress up Mochi. Mochi stays in view at the top; pick what to change (colour, hat or name)
 * and only those choices open underneath, so every change shows on him straight away.
 */
@Composable
fun WardrobeScreen(store: BlobStore) {
    dataVersion()
    val level = store.level()
    val xp = store.xp()
    val color = store.color()
    val hat = store.hat()
    var open by rememberSaveable { mutableStateOf<Wardrobe?>(null) }

    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp).padding(top = 4.dp)) {
        Text("Dress up ${store.name()}", style = Type.Title)
        Spacer(Modifier.height(10.dp))

        // Mochi stays in view while you dress him
        SceneBox(Modifier.fillMaxWidth().height(210.dp)) {
            MochiPreview(
                Modifier.fillMaxSize().padding(top = 8.dp),
                color = color,
                hat = hat,
                description = "${store.name()}, wearing ${if (hat == BlobHat.NONE) "no hat" else hat.label.lowercase()}. Tap to say hi",
            )
        }
        Spacer(Modifier.height(10.dp))

        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScrollCompat().padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 1. what to change, right under him: nothing is open until you pick
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Wardrobe.entries.forEach { w ->
                    val on = open == w
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(shape)
                            .background(if (on) Palette.Plum else Color.White)
                            .border(2.dp, if (on) Palette.Plum else Palette.LilacLine, shape)
                            .clickable(role = Role.Tab) { open = if (on) null else w },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(w.label, style = Type.BodyBold.copy(color = if (on) Color.White else Palette.Ink))
                    }
                }
            }

            // 2. the choices for it
            when (open) {
                null -> Text(
                    "Pick Colour, Hat or Name to change how ${store.name()} looks. Tap ${store.name()} to say hi.",
                    style = Type.Small,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Wardrobe.COLOUR -> ColourChoices(level, color) { store.setColor(it) }
                Wardrobe.HAT -> HatChoices(level, color, hat) { store.setHat(it) }
                Wardrobe.NAME -> NameEditor(store.name(), store.freeRenamesLeft(), store.renameCost(), store.coins(), onDone = { if (store.rename(it)) open = null })
            }

            // 3. everything else comes after
            Spacer(Modifier.height(6.dp))
            BlobCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Level $level", style = Type.Heading)
                        Text("${BlobLevel.xpToReach(level + 1) - xp} XP to level ${level + 1}", style = Type.Small)
                    }
                    Pill("${BlobColors.count { level >= it.unlockLevel }}/${BlobColors.size} colours · ${BlobHat.entries.count { level >= it.unlockLevel }}/${BlobHat.entries.size} hats", Palette.Lilac, Palette.PlumDark)
                }
                Spacer(Modifier.height(10.dp))
                ProgressBar(BlobLevel.progress(xp))
                Spacer(Modifier.height(8.dp))
                Text("New colours and hats unlock as you level up.", style = Type.Small)
            }
        }
    }
}

@Composable
private fun ColourChoices(level: Int, color: BlobColor, onPick: (String) -> Unit) {
    // four to a row, in the order they unlock
    BlobCard {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BlobColors.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { c -> ColourSwatch(c, locked = level < c.unlockLevel, on = c.id == color.id, Modifier.weight(1f)) { onPick(c.id) } }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun ColourSwatch(c: BlobColor, locked: Boolean, on: Boolean, modifier: Modifier, onPick: () -> Unit) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(54.dp)
                .clip(CircleShape)
                .border(3.dp, if (on) Palette.Plum else Color.Transparent, CircleShape)
                .padding(5.dp)
                .clip(CircleShape)
                // shaded exactly like the blob's body, so the swatch is the colour it will be
                .drawBehind {
                    drawCircle(
                        Brush.radialGradient(
                            listOf(c.light, c.main),
                            center = Offset(size.width * 0.35f, size.height * 0.30f),
                            radius = size.minDimension * 0.8f,
                        ),
                    )
                    drawOval(
                        Color.White.copy(alpha = 0.5f),
                        topLeft = Offset(size.width * 0.56f, size.height * 0.2f),
                        size = Size(size.width * 0.22f, size.height * 0.12f),
                    )
                    // locked colours are shown, gently veiled
                    if (locked) drawCircle(Color(0xFF1F1B4D).copy(alpha = 0.28f))
                }
                .clickable(enabled = !locked, role = Role.RadioButton, onClickLabel = c.name) { onPick() },
            contentAlignment = Alignment.Center,
        ) {
            if (locked) LineIcon(Icons.Lock, Color.White, 18.dp, "Locked")
        }
        Spacer(Modifier.height(4.dp))
        Text(c.name, style = Type.Label.copy(fontSize = 12.sp, color = if (on) Palette.Plum else if (locked) Palette.Muted else Palette.Ink), maxLines = 1)
        if (locked) Text("Lv ${c.unlockLevel}", style = Type.Small.copy(fontSize = 11.sp))
    }
}

@Composable
private fun HatChoices(level: Int, color: BlobColor, hat: BlobHat, onPick: (BlobHat) -> Unit) {
    BlobHat.entries.chunked(3).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { h ->
                val locked = level < h.unlockLevel
                val on = h == hat
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (on) Palette.Lilac else Color.White)
                        .border(2.dp, if (on) Palette.Plum else Color.Transparent, RoundedCornerShape(20.dp))
                        .clickable(enabled = !locked, role = Role.RadioButton) { onPick(h) }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        MochiStill(Modifier.size(64.dp), if (locked) BlobColors.first { it.id == "lilac" }.copy(main = Palette.Periwinkle) else color, h)
                        if (locked) LineIcon(Icons.Lock, Palette.PlumDark, 20.dp, "Locked")
                    }
                    Text(h.label, style = Type.Label)
                    Text(
                        if (locked) "Level ${h.unlockLevel}" else if (on) "Wearing" else "Tap to wear",
                        style = Type.Small.copy(fontSize = 12.sp),
                    )
                }
            }
            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

/** Mochi as in the house, gently bobbing. Tap him and he squeezes his eyes shut and sparkles. */
@Composable
fun MochiPreview(modifier: Modifier, color: BlobColor, hat: BlobHat, description: String) {
    var reactSince by remember { mutableLongStateOf(0L) }
    var now by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) withFrameMillis { now = it }
    }
    val reacting = reactSince != 0L && now - reactSince < 2400L
    Canvas(
        modifier
            .semantics { contentDescription = description }
            .clickable(onClickLabel = "Say hi") { reactSince = now },
    ) {
        val box = min(size.width, size.height) * 0.92f
        val bob = if (reacting) 0f else ((sin(now / 2600.0 * 2 * PI) * 0.5 - 0.5) * 7.0).toFloat()
        drawIntoCanvas { c ->
            val nc = c.nativeCanvas
            nc.save()
            nc.translate((size.width - box) / 2f, size.height - box + bob * box / 200f)
            MochiArt.draw(
                nc, box, color, hat,
                face = if (reacting) MochiArt.Face.RUB else MochiArt.Face.HAPPY,
                sparkleMillis = if (reacting) now - reactSince else null,
                stretch = if (reacting) 1f + 0.05f * sin((now - reactSince) / 110.0).toFloat() * (1f - (now - reactSince) / 2400f) else 1f,
            )
            nc.restore()
        }
    }
}

/** A still Mochi, for the hat choices. */
@Composable
fun MochiStill(modifier: Modifier, color: BlobColor, hat: BlobHat) {
    Canvas(modifier) {
        val box = min(size.width, size.height)
        drawIntoCanvas { c ->
            c.nativeCanvas.save()
            c.nativeCanvas.translate((size.width - box) / 2f, (size.height - box) / 2f)
            MochiArt.draw(c.nativeCanvas, box, color, hat, shadow = false)
            c.nativeCanvas.restore()
        }
    }
}

@Composable
fun NameEditor(initial: String, freeLeft: Int, cost: Int, coins: Int, onDone: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial) }
    val changed = text.trim().isNotEmpty() && text.trim() != initial
    val affordable = cost == 0 || coins >= cost
    val can = changed && affordable
    BlobCard {
        Text("Rename your blob", style = Type.Label)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NameField(text, { text = it }, Modifier.weight(1f)) { if (can) onDone(text) }
            Row(
                Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (can) Palette.Plum else Palette.Periwinkle)
                    .clickable(enabled = can, role = Role.Button, onClickLabel = "Save name") { onDone(text) }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (cost > 0) {
                    Coin(18.dp)
                    Text("$cost", style = Type.Label.copy(color = Color.White))
                } else {
                    LineIcon(Icons.Check, Color.White, 24.dp, "Save name")
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                freeLeft >= 2 -> "You can change the name $freeLeft times for free. After that, each change costs ${BlobStore.RENAME_COINS} coins."
                freeLeft == 1 -> "1 free name change left. After that, each change costs ${BlobStore.RENAME_COINS} coins."
                affordable -> "Your free name changes are used up. This change costs $cost coins (you have $coins)."
                else -> "Your free name changes are used up. A change costs $cost coins; you have $coins. Earn more with tasks, focus and walk-aways."
            },
            style = Type.Small,
        )
    }
}

@Composable
fun NameField(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, onDone: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Palette.LilacSoft)
            .border(2.dp, Palette.LilacLine, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        if (value.isEmpty()) Text("Mochi", style = Type.Heading.copy(color = Palette.Periwinkle))
        BasicTextField(
            value = value,
            onValueChange = { onChange(it.take(16)) },
            singleLine = true,
            textStyle = Type.Heading,
            cursorBrush = SolidColor(Palette.Plum),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ---------------------------------------------------------------- Friends

@Composable
fun FriendsScreen(store: BlobStore) {
    val context = LocalContext.current
    dataVersion()
    val name = store.name()
    val streak = store.streak()

    Page(title = "Blob friends", subtitle = "Better together, one pause at a time") {
        SceneBox(Modifier.fillMaxWidth().height(200.dp), plant = false) {
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Blob(Modifier.size(150.dp), level = store.level(), mood = BlobMood.HAPPY, color = store.color(), hat = store.hat())
                StaticBlob(Modifier.size(110.dp).offset(x = (-14).dp), level = 2, mood = BlobMood.CALM, color = BlobColors.first { it.id == "mint" }.copy(main = Palette.Periwinkle, light = Palette.LilacSoft))
            }
            SpeechBubble("I'd love a friend!", Modifier.align(Alignment.TopEnd).padding(14.dp))
        }

        BlobCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LetterTile("+", Palette.Lilac, Palette.Plum, 46.dp)
                Column(Modifier.weight(1f)) {
                    Text("Invite a friend", style = Type.BodyBold)
                    Text("Send them Blob so your blobs can meet", style = Type.Small)
                }
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Send an invite") {
                val text = "I'm growing a little blob called $name by using my phone less. " +
                    "Want to grow one with me? Get Blob and let's keep each other off the scroll."
                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
                context.startActivity(Intent.createChooser(send, "Invite a friend to Blob"))
            }
        }

        BlobCard(color = Palette.PeachTint) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Co-focus", style = Type.Heading, modifier = Modifier.weight(1f))
                Pill("Coming soon", Color.White, Palette.Orange)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Start a focus session together and watch your friend's blob focus next to yours. If either of you opens a guarded app, both blobs notice.",
                style = Type.Body,
            )
        }

        BlobCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LineIcon(Icons.Heart, Palette.Rose, 26.dp)
                Column(Modifier.weight(1f)) {
                    Text("Baby blob", style = Type.BodyBold)
                    Text(
                        "Keep a ${BlobStore.BUD_STREAK_DAYS}-day streak with a friend and your blobs grow a little bud together.",
                        style = Type.Small,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            ProgressBar(streak.toFloat() / BlobStore.BUD_STREAK_DAYS)
            Spacer(Modifier.height(6.dp))
            Text(
                "Your streak: ${minOf(streak, BlobStore.BUD_STREAK_DAYS)} of ${BlobStore.BUD_STREAK_DAYS} days",
                style = Type.Small,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
