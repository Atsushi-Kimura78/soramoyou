package com.atsushi.soramoyou.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

data class OpenMeteoResult(
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>
)

internal fun httpGet(url: String): String {
    val conn = URL(url).openConnection() as HttpURLConnection
    try {
        conn.connectTimeout = 15000
        conn.readTimeout = 15000
        conn.requestMethod = "GET"
        conn.setRequestProperty("User-Agent", "Soramoyou/1.0 (Android)")
        conn.setRequestProperty("Accept", "application/json")
        val code = conn.responseCode
        if (code !in 200..299) {
            throw java.io.IOException("HTTP $code")
        }
        return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    } finally {
        conn.disconnect()
    }
}

private fun JSONArray.doubleOrNull(i: Int): Double? =
    if (i in 0 until length() && !isNull(i)) optDouble(i).takeUnless { it.isNaN() } else null

private fun JSONArray.intOrNull(i: Int): Int? =
    if (i in 0 until length() && !isNull(i)) {
        val d = optDouble(i)
        if (d.isNaN()) null else d.toInt()
    } else null

private fun JSONArray.stringOrNull(i: Int): String? =
    if (i in 0 until length() && !isNull(i)) optString(i).takeIf { it.isNotBlank() } else null

private fun timeOnly(iso: String?): String? {
    if (iso == null) return null
    val idx = iso.indexOf('T')
    return if (idx >= 0 && iso.length >= idx + 6) iso.substring(idx + 1, idx + 6) else iso
}

private fun formatDateLabel(date: String): String {
    return try {
        val d = LocalDate.parse(date.take(10))
        val dow = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.JAPANESE)
        "${d.monthValue}/${d.dayOfMonth}($dow)"
    } catch (e: Exception) {
        date
    }
}

internal fun parseForecast(json: String): OpenMeteoResult {
    val root = JSONObject(json)
    val cur = root.getJSONObject("current")
    val dailyObj = root.getJSONObject("daily")
    val hourlyObj = root.getJSONObject("hourly")

    val dTimes = dailyObj.getJSONArray("time")
    val dCode = dailyObj.optJSONArray("weather_code") ?: JSONArray()
    val dMax = dailyObj.optJSONArray("temperature_2m_max") ?: JSONArray()
    val dMin = dailyObj.optJSONArray("temperature_2m_min") ?: JSONArray()
    val dPop = dailyObj.optJSONArray("precipitation_probability_max") ?: JSONArray()
    val dSunrise = dailyObj.optJSONArray("sunrise") ?: JSONArray()
    val dSunset = dailyObj.optJSONArray("sunset") ?: JSONArray()

    val daily = (0 until dTimes.length()).map { i ->
        val code = dCode.intOrNull(i) ?: 0
        DailyForecast(
            dateLabel = formatDateLabel(dTimes.getString(i)),
            iconName = WeatherCodes.iconNameForWmo(code, true),
            weatherText = WeatherCodes.textForWmo(code),
            tempMax = dMax.doubleOrNull(i),
            tempMin = dMin.doubleOrNull(i),
            precipitationProbability = dPop.intOrNull(i)
        )
    }

    val code = cur.optInt("weather_code", 0)
    val isDay = cur.optInt("is_day", 1) == 1
    val current = CurrentWeather(
        iconName = WeatherCodes.iconNameForWmo(code, isDay),
        weatherText = WeatherCodes.textForWmo(code),
        temperature = cur.optDouble("temperature_2m", 0.0),
        apparentTemperature = cur.optDouble("apparent_temperature", cur.optDouble("temperature_2m", 0.0)),
        humidity = cur.optInt("relative_humidity_2m", 0),
        windSpeed = cur.optDouble("wind_speed_10m", 0.0),
        windDirection = cur.optInt("wind_direction_10m", 0),
        precipitationProbability = dPop.intOrNull(0),
        tempMax = dMax.doubleOrNull(0),
        tempMin = dMin.doubleOrNull(0),
        sunrise = timeOnly(dSunrise.stringOrNull(0)),
        sunset = timeOnly(dSunset.stringOrNull(0))
    )

    val curKey = cur.optString("time", "").take(13)
    val hTimes = hourlyObj.getJSONArray("time")
    val hTemp = hourlyObj.optJSONArray("temperature_2m") ?: JSONArray()
    val hPop = hourlyObj.optJSONArray("precipitation_probability") ?: JSONArray()
    val hCode = hourlyObj.optJSONArray("weather_code") ?: JSONArray()
    val hDay = hourlyObj.optJSONArray("is_day") ?: JSONArray()

    val hourly = ArrayList<HourlyForecast>()
    for (i in 0 until hTimes.length()) {
        val t = hTimes.getString(i)
        if (curKey.isNotEmpty() && t.take(13) < curKey) continue
        val temp = hTemp.doubleOrNull(i) ?: continue
        val hour = t.substringAfter('T', "").take(2).toIntOrNull()
        val label = if (hour != null) "${hour}時" else t
        hourly.add(
            HourlyForecast(
                timeLabel = label,
                iconName = WeatherCodes.iconNameForWmo(hCode.intOrNull(i) ?: 0, (hDay.intOrNull(i) ?: 1) == 1),
                temperature = temp,
                precipitationProbability = hPop.intOrNull(i)
            )
        )
        if (hourly.size >= 24) break
    }

    return OpenMeteoResult(current, hourly, daily)
}

class OpenMeteoClient {

    suspend fun fetchForecast(place: Place): OpenMeteoResult = withContext(Dispatchers.IO) {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=${place.latitude}&longitude=${place.longitude}" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m,wind_direction_10m" +
            "&hourly=temperature_2m,precipitation_probability,weather_code,is_day" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset" +
            "&timezone=auto&forecast_days=7&wind_speed_unit=ms"
        parseForecast(httpGet(url))
    }

    suspend fun searchPlaces(query: String): List<Place> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=10&language=ja&format=json"
        val root = JSONObject(httpGet(url))
        val results = root.optJSONArray("results") ?: return@withContext emptyList()
        (0 until results.length()).mapNotNull { i ->
            val r = results.optJSONObject(i) ?: return@mapNotNull null
            if (!r.has("latitude") || !r.has("longitude")) return@mapNotNull null
            val name = r.optString("name", "").ifBlank { return@mapNotNull null }
            val region = r.optString("admin1", "").ifBlank { r.optString("country", "") }
            val label = if (region.isBlank() || region == name) name else "${name}（${region}）"
            Place(label, r.getDouble("latitude"), r.getDouble("longitude"))
        }
    }
}
