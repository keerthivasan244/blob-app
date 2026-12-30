package com.blobapp.blob

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * The app's colour themes. Focus blue is the default.
 *
 * Every theme follows the same rules, taken from colour research:
 * - backgrounds are light and low in saturation (soft, bright colours are felt as pleasant and calm,
 *   strong saturated ones as arousing: Valdez and Mehrabian, 1994);
 * - there is one calm accent for buttons and selections, so the eye always knows where to go;
 * - text is a deep shade of the theme's own hue, dark enough to read easily;
 * - no theme is built on red, which people link with danger and mistakes and which can make
 *   tasks feel more stressful (Elliot and others, 2007).
 * Each theme says, in a line, what it is good for.
 */
object Themes {
    data class AppTheme(
        val id: String,
        val name: String,
        val why: String,
        val bg: Color,          // the page behind everything
        val scene: Color,       // soft panels and tracks
        val sceneDeep: Color,   // a deeper panel tone
        val ink: Color,         // text
        val muted: Color,       // secondary text
        val accent: Color,      // buttons, selections
        val accentDark: Color,  // the accent's pressed and shadow tone
        val chip: Color,        // selected rows, chips
        val line: Color,        // borders and dividers
        val soft: Color,        // the lightest tint
        val second: Color,      // a soft secondary accent
        val card: Color,        // cards
        val paper: Color,       // full-page paper (welcome and setup)
    )

    val FocusBlue = AppTheme(
        "blue", "Focus blue",
        "Calm, steady blue. People tend to feel relaxed and alert in blue, and it has been linked with clearer, more open thinking. Good for most work.",
        bg = Color(0xFFEEF3F9), scene = Color(0xFFDDE7F2), sceneDeep = Color(0xFFC3D3E6),
        ink = Color(0xFF1E2B3C), muted = Color(0xFF536176),
        accent = Color(0xFF3B6BA5), accentDark = Color(0xFF2C5384),
        chip = Color(0xFFE1E9F4), line = Color(0xFFCCD9E9), soft = Color(0xFFF6F9FC),
        second = Color(0xFF9CB5D3), card = Color(0xFFFBFDFF), paper = Color(0xFFF9FBFE),
    )

    val RestoreGreen = AppTheme(
        "green", "Restful green",
        "The colour of nature. Even a short look at green can help tired attention recover, so it suits long study days.",
        bg = Color(0xFFEEF3EC), scene = Color(0xFFDFE8DA), sceneDeep = Color(0xFFC7D6BF),
        ink = Color(0xFF22301F), muted = Color(0xFF56664F),
        accent = Color(0xFF44704A), accentDark = Color(0xFF355739),
        chip = Color(0xFFE2EBDE), line = Color(0xFFCFDCC8), soft = Color(0xFFF6F9F4),
        second = Color(0xFFA7C19E), card = Color(0xFFFCFDFB), paper = Color(0xFFFAFCF8),
    )

    val ClearTeal = AppTheme(
        "teal", "Clear teal",
        "Between blue and green: the focus of blue with the rest of green. Clear-headed but unhurried.",
        bg = Color(0xFFECF4F3), scene = Color(0xFFDAEAE8), sceneDeep = Color(0xFFBFD8D4),
        ink = Color(0xFF1C3432), muted = Color(0xFF4F6966),
        accent = Color(0xFF2B7169), accentDark = Color(0xFF215851),
        chip = Color(0xFFDFEDEB), line = Color(0xFFCADFDC), soft = Color(0xFFF5FAF9),
        second = Color(0xFF94C0BA), card = Color(0xFFFBFEFD), paper = Color(0xFFF8FCFB),
    )

    val CalmLavender = AppTheme(
        "lavender", "Calm lavender",
        "Soft, quiet violet with little visual energy. Good for winding down and gentle evening sessions.",
        bg = Color(0xFFF2EFF8), scene = Color(0xFFE5E0F1), sceneDeep = Color(0xFFD0C7E6),
        ink = Color(0xFF2A2440), muted = Color(0xFF615A76),
        accent = Color(0xFF6656A3), accentDark = Color(0xFF504287),
        chip = Color(0xFFE9E4F4), line = Color(0xFFDAD2EC), soft = Color(0xFFF8F6FC),
        second = Color(0xFFB3A7D7), card = Color(0xFFFDFCFF), paper = Color(0xFFFBFAFE),
    )

    val CosySand = AppTheme(
        "sand", "Cosy sand",
        "Warm and soft, like Mochi's house. Gentle warmth feels safe and homely, for relaxed days.",
        bg = Color(0xFFF5EDE1), scene = Color(0xFFEADCC9), sceneDeep = Color(0xFFD9C4A6),
        ink = Color(0xFF3A2F28), muted = Color(0xFF6E5E50),
        accent = Color(0xFF5E6B47), accentDark = Color(0xFF47522F),
        chip = Color(0xFFECE2D2), line = Color(0xFFE0D0B9), soft = Color(0xFFFAF5EC),
        second = Color(0xFFC7B08C), card = Color(0xFFFFFCF7), paper = Color(0xFFFFFCF7),
    )

    val all = listOf(FocusBlue, RestoreGreen, ClearTeal, CalmLavender, CosySand)

    /** The theme in use: a Compose state, so every screen recolours at once when it changes. */
    var current by mutableStateOf(FocusBlue)
        private set

    fun load(context: Context) {
        val id = prefs(context).getString("theme", FocusBlue.id)
        current = all.firstOrNull { it.id == id } ?: FocusBlue
    }

    fun set(context: Context, theme: AppTheme) {
        current = theme
        prefs(context).edit().putString("theme", theme.id).apply()
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences("blob_settings", Context.MODE_PRIVATE)
}
