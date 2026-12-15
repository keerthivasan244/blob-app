package com.blobapp.blob

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Settings: the language, how loud things are, and touch ticks. Every change applies at once. */
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    Page("Settings", "Make Mochi's house feel just right.") {
        Text("Language", style = Type.Section)
        BlobCard(padding = androidx.compose.foundation.layout.PaddingValues(6.dp)) {
            Lang.options.forEach { option ->
                val selected = Lang.code == option.code
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Palette.Lilac else Color.Transparent)
                        .clickable(role = Role.RadioButton) { Lang.set(context, option.code) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // the language's own name, never translated, so anyone can find theirs
                    androidx.compose.material3.Text(option.name, style = Type.BodyBold, modifier = Modifier.weight(1f))
                    RadioDot(selected)
                }
            }
        }

        Text("Sound", style = Type.Section)
        BlobCard {
            VolumeRow("Music", Settings.musicVolume, onChange = { Settings.setMusic(context, it) }, onDone = {})
            Spacer(Modifier.size(6.dp))
            VolumeRow("Sound effects", Settings.soundVolume, onChange = { Settings.setSounds(context, it) }, onDone = { Sound.tap() })
        }

        Text("Touch", style = Type.Section)
        BlobCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Vibration", style = Type.BodyBold)
                    Text("A soft tick when you touch Mochi or the house", style = Type.Small)
                }
                Spacer(Modifier.width(10.dp))
                Switch(
                    checked = Settings.haptics,
                    onCheckedChange = { Sound.tap(); Settings.setHaptics(context, it) },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Palette.Plum,
                        uncheckedTrackColor = Palette.LilacSoft,
                        uncheckedBorderColor = Palette.LilacLine,
                        uncheckedThumbColor = Palette.Periwinkle,
                    ),
                )
            }
        }
    }
}

@Composable
private fun VolumeRow(label: String, value: Float, onChange: (Float) -> Unit, onDone: () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = Type.BodyBold, modifier = Modifier.weight(1f))
            Text(if (value <= 0.001f) "Off" else "${(value * 100).roundToInt()}%", style = Type.Label.copy(color = Palette.Plum))
        }
        Slider(
            value = value,
            onValueChange = onChange,
            onValueChangeFinished = onDone,
            colors = SliderDefaults.colors(
                thumbColor = Palette.Plum,
                activeTrackColor = Palette.Plum,
                inactiveTrackColor = Palette.Lilac,
            ),
        )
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
