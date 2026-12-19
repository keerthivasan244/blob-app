package com.blobapp.blob

import androidx.compose.ui.graphics.Color

/** A task tag: a name and one of [TagColors] (by index). No two tags share a colour. */
data class TaskTag(val name: String, val color: Int) {
    companion object {
        const val MAX_NAME = 16
        val DEFAULTS = listOf(TaskTag("Study", 0), TaskTag("Work", 1), TaskTag("Home", 2), TaskTag("Me", 3))
    }
}

/** A tag colour: a soft tint for the chip and a deep shade for its text (white text sits on it too). */
data class TagColor(val tint: Color, val deep: Color)

val TagColors = listOf(
    TagColor(Color(0xFFE6E0FF), Color(0xFF4535B8)), // plum
    TagColor(Color(0xFFFFEBDD), Color(0xFFA6431A)), // orange
    TagColor(Color(0xFFDDF3E8), Color(0xFF1F7A50)), // mint
    TagColor(Color(0xFFFFD9E4), Color(0xFFA0294F)), // rose
    TagColor(Color(0xFFFDE2E0), Color(0xFFB3261E)), // red
    TagColor(Color(0xFFFFF0C2), Color(0xFF855A00)), // amber
    TagColor(Color(0xFFEAF5D3), Color(0xFF4A7A0C)), // lime
    TagColor(Color(0xFFD3F4EF), Color(0xFF0F766E)), // teal
    TagColor(Color(0xFFD7F1F8), Color(0xFF0E7490)), // cyan
    TagColor(Color(0xFFDCEEFB), Color(0xFF0369A1)), // sky
    TagColor(Color(0xFFDFE6FD), Color(0xFF1D4ED8)), // blue
    TagColor(Color(0xFFDDE3F4), Color(0xFF1E3A8A)), // navy
    TagColor(Color(0xFFF0E3FD), Color(0xFF7E22CE)), // violet
    TagColor(Color(0xFFF9E0FA), Color(0xFFA21CAF)), // magenta
    TagColor(Color(0xFFFCE1EE), Color(0xFFBE185D)), // pink
    TagColor(Color(0xFFFFE1D6), Color(0xFFC2410C)), // coral
    TagColor(Color(0xFFF1E5DB), Color(0xFF7C4A2D)), // brown
    TagColor(Color(0xFFEDEFD3), Color(0xFF5B6612)), // olive
    TagColor(Color(0xFFDCF1E1), Color(0xFF166534)), // forest
    TagColor(Color(0xFFE5E9EF), Color(0xFF334155)), // slate
)

/** The colours of a tag by its name; a task whose tag was removed gets a quiet grey. */
fun tagColorsFor(tags: List<TaskTag>, name: String): TagColor =
    tags.firstOrNull { it.name == name }?.let { TagColors.getOrNull(it.color) }
        ?: TagColor(Color(0xFFEDEBF5), Color(0xFF5E5A80))
