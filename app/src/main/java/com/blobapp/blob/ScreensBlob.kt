package com.blobapp.blob

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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

@Composable
fun WardrobeScreen(store: BlobStore) {
    dataVersion()
    val level = store.level()
    val xp = store.xp()
    val color = store.color()
    val hat = store.hat()
    var renaming by rememberSaveable { mutableStateOf(false) }

    Page(title = "Dress up ${store.name()}", subtitle = "New colours and hats unlock as you level up") {
        SceneBox(Modifier.fillMaxWidth().height(260.dp)) {
            Blob(
                Modifier.size(220.dp).align(Alignment.BottomCenter),
                level = level,
                mood = BlobMood.HAPPY,
                color = color,
                hat = hat,
                description = "${store.name()} wearing ${hat.label.lowercase()}",
            )
            Pill("Level $level", Color.White, Palette.Plum, Modifier.align(Alignment.TopStart).padding(14.dp))
        }

        if (renaming) {
            NameEditor(store.name(), onDone = { store.setName(it); renaming = false })
        } else {
            BlobCard(onClick = { renaming = true }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(store.name(), style = Type.Heading)
                        Text("${BlobLevel.xpToReach(level + 1) - xp} XP to level ${level + 1}", style = Type.Small)
                    }
                    LineIcon(Icons.Pencil, Palette.Plum, 22.dp, "Rename")
                }
                Spacer(Modifier.height(10.dp))
                ProgressBar(BlobLevel.progress(xp))
            }
        }

        HomeScreenMochiCard()

        Text("Colours", style = Type.Section)
        BlobCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                BlobColors.forEach { c ->
                    val locked = level < c.unlockLevel
                    val on = c.id == color.id
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(3.dp, if (on) Palette.Plum else Color.Transparent, CircleShape)
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(Brush.radialGradient(listOf(c.light, c.main)))
                                .clickable(enabled = !locked, role = Role.RadioButton, onClickLabel = c.name) { store.setColor(c.id) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (locked) LineIcon(Icons.Lock, Color.White, 18.dp, "Locked")
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (locked) "Lv ${c.unlockLevel}" else c.name,
                            style = Type.Label.copy(fontSize = 11.sp, color = if (on) Palette.Plum else Palette.Muted),
                        )
                    }
                }
            }
        }

        Text("Hats", style = Type.Section)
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
                            .clickable(enabled = !locked, role = Role.RadioButton) { store.setHat(h) }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            StaticBlob(Modifier.size(64.dp), level = 3, mood = BlobMood.CALM, color = if (locked) BlobColors[2].copy(main = Palette.Periwinkle) else color, hat = h)
                            if (locked) LineIcon(Icons.Lock, Palette.PlumDark, 20.dp, "Locked")
                        }
                        Text(h.label, style = Type.Label)
                        Text(
                            if (locked) "Level ${h.unlockLevel}" else if (on) "Wearing" else "Tap to wear",
                            style = Type.Small.copy(fontSize = 11.sp),
                        )
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun NameEditor(initial: String, onDone: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial) }
    BlobCard {
        Text("Name your blob", style = Type.Label)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NameField(text, { text = it }, Modifier.weight(1f)) { if (text.isNotBlank()) onDone(text) }
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (text.isBlank()) Palette.Periwinkle else Palette.Plum)
                    .clickable(enabled = text.isNotBlank(), role = Role.Button, onClickLabel = "Save name") { onDone(text) },
                contentAlignment = Alignment.Center,
            ) {
                LineIcon(Icons.Check, Color.White, 24.dp, "Save name")
            }
        }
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
                StaticBlob(Modifier.size(110.dp).offset(x = (-14).dp), level = 2, mood = BlobMood.CALM, color = BlobColors[3].copy(main = Palette.Periwinkle, light = Palette.LilacSoft))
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

// ---------------------------------------------------------------- Mochi on the home screen

/** Sets Mochi as a live wallpaper: just Mochi on your own photo, rub-able, eyes that follow you. */
@Composable
private fun HomeScreenMochiCard() {
    val context = LocalContext.current
    dataVersion()
    val hasPhoto = MochiWallpaper.photoFile(context).exists()
    val active = MochiWallpaper.isActive(context)
    var failed by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            failed = !MochiWallpaper.savePhoto(context, uri)
            BlobState.bump()
        }
    }
    BlobCard(color = Palette.PeachTint) {
        Text("Mochi on your home screen", style = Type.BodyBold)
        Text(
            if (active) "Mochi is on your home screen. Rub him, or press and hold anywhere empty and his eyes follow your finger."
            else "Just Mochi, standing on your own photo. Rub him for a moment, or press and hold anywhere empty and his eyes follow your finger.",
            style = Type.Small,
        )
        if (failed) Text("That photo couldn't be opened. Try another one.", style = Type.Small.copy(color = Palette.Rose))
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SoftButton(if (hasPhoto) "Change photo" else "Pick a photo", Modifier.weight(1f)) {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            SoftButton(if (active) "Set again" else "Put Mochi there", Modifier.weight(1f)) {
                val component = ComponentName(context, MochiWallpaperService::class.java)
                val direct = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
                    .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
                runCatching { context.startActivity(direct) }
                    .onFailure { runCatching { context.startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)) } }
            }
        }
        if (!hasPhoto) {
            Spacer(Modifier.height(6.dp))
            Text("No photo yet: Mochi stands on a soft lilac background until you pick one.", style = Type.Small.copy(fontSize = 12.sp))
        }
    }
}
