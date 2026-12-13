package com.blobapp.blob

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalTime
import java.util.Locale
import kotlin.coroutines.resume

/** What Mochi sees out of the window. [kind] is one of sun, rain, storm, night. */
data class WindowWeather(
    val kind: String,
    val night: Boolean,
    val label: String,
    val tempC: Int?,
    val live: Boolean,
)

/**
 * The weather outside Mochi's window. Off by default. Once the person turns it on and allows
 * approximate location, Blob asks Open-Meteo (free, no account) for the current weather at a
 * rounded position, about 10 km across. Nothing else is sent, and the answer is kept for 30 min.
 */
object Weather {
    private const val PREFS = "blob_weather"
    private const val MAX_AGE_MILLIS = 30 * 60_000L
    val PREVIEWS = listOf("live" to "Live", "sun" to "Sunny", "rain" to "Rain", "storm" to "Storm", "night" to "Night")

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isLiveOn(context: Context) = prefs(context).getBoolean("live", false)

    fun setLiveOn(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean("live", on).putLong("fetched_at", 0L).apply()
        BlobState.bump()
    }

    /** "live", or a weather the person picked to preview. */
    fun preview(context: Context): String = prefs(context).getString("preview", "live") ?: "live"

    fun setPreview(context: Context, value: String) {
        prefs(context).edit().putString("preview", value).apply()
        BlobState.bump()
    }

    fun hasLocationPermission(context: Context) =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun nightByClock(): Boolean = LocalTime.now().hour.let { it < 6 || it >= 19 }

    /** What the window shows right now, from the preview, the last live reading or the clock. */
    fun current(context: Context): WindowWeather {
        val p = prefs(context)
        when (val picked = preview(context)) {
            "sun" -> return WindowWeather("sun", false, "Sunny (preview)", null, false)
            "rain" -> return WindowWeather("rain", false, "Rain (preview)", null, false)
            "storm" -> return WindowWeather("storm", false, "Thunderstorm (preview)", null, false)
            "night" -> return WindowWeather("night", true, "Clear night (preview)", null, false)
            else -> {}
        }
        val fresh = System.currentTimeMillis() - p.getLong("fetched_at", 0L) < 3 * MAX_AGE_MILLIS
        if (isLiveOn(context) && fresh && p.contains("code")) {
            val code = p.getInt("code", 0)
            val night = !p.getBoolean("is_day", true)
            val kind = kindFor(code, night)
            return WindowWeather(kind, night, labelFor(code, night), p.getInt("temp", 0), true)
        }
        val night = nightByClock()
        return WindowWeather(if (night) "night" else "sun", night, if (night) "Night" else "Daytime", null, false)
    }

    private fun kindFor(code: Int, night: Boolean): String = when (code) {
        95, 96, 99 -> "storm"
        in 51..67, in 80..82 -> "rain"
        else -> if (night) "night" else "sun"
    }

    private fun labelFor(code: Int, night: Boolean): String = when (code) {
        0 -> if (night) "Clear night" else "Sunny"
        1, 2 -> if (night) "Mostly clear" else "Partly cloudy"
        3 -> "Cloudy"
        45, 48 -> "Foggy"
        in 51..57 -> "Drizzle"
        in 61..67 -> "Rain"
        in 71..77, 85, 86 -> "Snow"
        in 80..82 -> "Showers"
        95 -> "Thunderstorm"
        96, 99 -> "Thunderstorm with hail"
        else -> "Weather"
    }

    /** Fetches new weather if live weather is on and the last reading is older than 30 min. */
    suspend fun refreshIfDue(context: Context, force: Boolean = false) {
        if (!isLiveOn(context) || !hasLocationPermission(context)) return
        val p = prefs(context)
        if (!force && System.currentTimeMillis() - p.getLong("fetched_at", 0L) < MAX_AGE_MILLIS) return
        val location = withTimeoutOrNull(10_000) { approximateLocation(context) } ?: return
        val json = withContext(Dispatchers.IO) {
            runCatching {
                // Round to 0.1°, roughly 10 km, so the exact position never leaves the phone.
                val lat = String.format(Locale.US, "%.1f", location.latitude)
                val lon = String.format(Locale.US, "%.1f", location.longitude)
                val url = URL("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code,is_day")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                try {
                    if (conn.responseCode != 200) null else conn.inputStream.bufferedReader().use { it.readText() }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        } ?: return
        val now = runCatching { JSONObject(json).getJSONObject("current") }.getOrNull() ?: return
        p.edit()
            .putInt("code", now.optInt("weather_code", 0))
            .putBoolean("is_day", now.optInt("is_day", 1) == 1)
            .putInt("temp", Math.round(now.optDouble("temperature_2m", 0.0)).toInt())
            .putLong("fetched_at", System.currentTimeMillis())
            .apply()
        BlobState.bump()
    }

    @SuppressLint("MissingPermission")
    private suspend fun approximateLocation(context: Context): Location? {
        if (!hasLocationPermission(context)) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val known = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER, LocationManager.GPS_PROVIDER)
            .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
        if (known != null && System.currentTimeMillis() - known.time < 6 * 60 * 60_000L) return known
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            val fresh = suspendCancellableCoroutine<Location?> { cont ->
                runCatching {
                    lm.getCurrentLocation(LocationManager.NETWORK_PROVIDER, null, ContextCompat.getMainExecutor(context)) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                }.onFailure { if (cont.isActive) cont.resume(null) }
            }
            if (fresh != null) return fresh
        }
        return known
    }
}
