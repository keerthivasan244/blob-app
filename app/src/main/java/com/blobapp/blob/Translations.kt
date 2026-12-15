package com.blobapp.blob

import org.json.JSONObject

/**
 * The app's texts in each language, keyed by the English text (see [tr] in I18n.kt).
 * The tables are built from the files in i18n/ at the top of the project (python3 i18n/build.py)
 * into assets/i18n/<code>.json, and read from there the first time a language is used.
 */
object Translations {
    fun forLanguage(code: String): Map<String, String>? {
        val context = Lang.appContext ?: return null
        return runCatching {
            val text = context.assets.open("i18n/$code.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(text)
            HashMap<String, String>(json.length() * 2).apply {
                json.keys().forEach { k -> put(k, json.getString(k)) }
            }
        }.getOrNull()
    }
}
