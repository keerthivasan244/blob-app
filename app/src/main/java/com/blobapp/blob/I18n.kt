package com.blobapp.blob

import android.content.Context
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import java.util.Locale

/**
 * The app's language, chosen in Settings (English by default).
 *
 * Every text the app shows goes through [tr]: the English text is the key, and each language has a
 * table of translations (Translations.kt). Texts with numbers or names in them are matched against
 * templates such as "{0} XP to level {1}", and the parts that fill them are translated too.
 * Anything without a translation (a task you typed, your blob's name) shows as it is.
 */
object Lang {
    data class Option(val code: String, val name: String)

    val options = listOf(
        Option("en", "English"),
        Option("hi", "हिन्दी"),
        Option("ta", "தமிழ்"),
        Option("es", "Español"),
    )

    /** The current language. A Compose state, so every text on screen follows a change at once. */
    var code by mutableStateOf("en")
        private set
    private var loaded = false

    fun ensure(context: Context) {
        if (loaded) return
        loaded = true
        code = prefs(context).getString(KEY, "en") ?: "en"
    }

    fun set(context: Context, value: String) {
        loaded = true
        code = value
        prefs(context).edit().putString(KEY, value).apply()
    }

    val locale: Locale get() = Locale.forLanguageTag(code)

    private const val KEY = "language"
    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences("blob_settings", Context.MODE_PRIVATE)
}

private class Table(val exact: Map<String, String>) {
    /** Keys with {n} holes, turned into patterns; the more specific (more fixed text) first. */
    val templates: List<Triple<Regex, String, Int>> = exact.keys
        .filter { HOLE.containsMatchIn(it) }
        .map { key ->
            val parts = key.split(HOLE)
            val order = HOLE.findAll(key).map { it.groupValues[1].toInt() }.toList()
            val pattern = buildString {
                append('^')
                parts.forEachIndexed { i, p ->
                    append(Regex.escape(p))
                    if (i < order.size) append("(.*?)")
                }
                append('$')
            }
            Triple(Regex(pattern, RegexOption.DOT_MATCHES_ALL), key, parts.sumOf { it.length })
        }
        .sortedByDescending { it.third }

    companion object { val HOLE = Regex("""\{(\d+)\}""") }
}

private val tables = HashMap<String, Table>()
private val cache = HashMap<String, HashMap<String, String>>()
private val ORDINAL = Regex("""^(\d+)(st|nd|rd|th)$""")

private fun tableFor(code: String): Table? = tables[code] ?: Translations.forLanguage(code)?.let { Table(it).also { t -> tables[code] = t } }

/** [text] in the current language. */
fun tr(text: String): String = translate(text, Lang.code, 0)

private fun translate(text: String, code: String, depth: Int): String {
    if (code == "en" || text.isBlank()) return text
    val table = tableFor(code) ?: return text
    val memo = cache.getOrPut(code) { HashMap() }
    memo[text]?.let { return it }
    val out = table.exact[text] ?: fromTemplate(table, text, code, depth) ?: text
    if (memo.size > 2000) memo.clear()
    memo[text] = out
    return out
}

private fun fromTemplate(table: Table, text: String, code: String, depth: Int): String? {
    if (depth > 2) return null
    for ((regex, key, _) in table.templates) {
        val m = regex.matchEntire(text) ?: continue
        val order = Table.HOLE.findAll(key).map { it.groupValues[1].toInt() }.toList()
        val args = HashMap<Int, String>()
        order.forEachIndexed { i, n -> args[n] = arg(m.groupValues[i + 1], code, depth) }
        return Table.HOLE.replace(table.exact.getValue(key)) { args[it.groupValues[1].toInt()] ?: "" }
    }
    return null
}

/** A part that fills a template: "3rd" becomes "3", and words like "sleepy" are translated. */
private fun arg(value: String, code: String, depth: Int): String {
    ORDINAL.matchEntire(value)?.let { return it.groupValues[1] }
    return translate(value, code, depth + 1)
}

/** Text that follows the chosen language. Same as Material's Text, which it draws with. */
@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    androidx.compose.material3.Text(
        text = tr(text),
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}
