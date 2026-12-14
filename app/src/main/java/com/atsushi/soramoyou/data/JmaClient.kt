package com.atsushi.soramoyou.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

data class JmaResult(
    val weatherText: String,
    val iconName: String,
    val precipitationProbability: Int?,
    val tempMax: Double?,
    val tempMin: Double?,
    val daily: List<DailyForecast>
)

private fun JSONObject.firstArea(): JSONObject? = optJSONArray("areas")?.optJSONObject(0)

private fun JSONArray?.strAt(i: Int): String? {
    if (this == null || i !in 0 until length() || isNull(i)) return null
    return optString(i).trim().takeIf { it.isNotEmpty() && it != "null" }
}

private fun jmaDateLabel(iso: String): String {
    return try {
        val d = LocalDate.parse(iso.take(10))
        val dow = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.JAPANESE)
        "${d.monthValue}/${d.dayOfMonth}($dow)"
    } catch (e: Exception) {
        iso
    }
}

internal fun parseForecast(json: String, isDay: Boolean): JmaResult {
    val root = JSONArray(json)
    val short = root.getJSONObject(0)
    val ts = short.getJSONArray("timeSeries")

    val area0 = ts.getJSONObject(0).firstArea()
    val code0 = area0?.optJSONArray("weatherCodes").strAt(0)?.toIntOrNull()
    val text = if (code0 != null) {
        WeatherCodes.textForJma(code0)
    } else {
        area0?.optJSONArray("weathers").strAt(0)?.replace("　", " ") ?: "--"
    }
    val icon = if (code0 != null) WeatherCodes.iconNameForJma(code0, isDay) else "cloudy"

    var pop: Int? = null
    ts.optJSONObject(1)?.firstArea()?.optJSONArray("pops")?.let { pops ->
        for (i in 0 until pops.length()) {
            val v = pops.strAt(i)?.toIntOrNull()
            if (v != null) {
                pop = v
                break
            }
        }
    }

    var tMax: Double? = null
    var tMin: Double? = null
    val tsTemp = ts.optJSONObject(2)
    if (tsTemp != null) {
        val defs = tsTemp.optJSONArray("timeDefines")
        val temps = tsTemp.firstArea()?.optJSONArray("temps")
        if (defs != null && temps != null && defs.length() > 0) {
            val today = defs.optString(0).take(10)
            for (i in 0 until minOf(defs.length(), temps.length())) {
                val def = defs.optString(i)
                if (def.take(10) != today) continue
                val v = temps.strAt(i)?.toDoubleOrNull() ?: continue
                val hour = def.substringAfter('T', "").take(2)
                if (hour == "00") tMin = v else if (hour == "09") tMax = v
            }
        }
    }

    val daily = ArrayList<DailyForecast>()
    if (root.length() > 1) {
        val week = root.optJSONObject(1)
        val wts = week?.optJSONArray("timeSeries")
        val w0 = wts?.optJSONObject(0)
        val defs = w0?.optJSONArray("timeDefines")
        val a0 = w0?.firstArea()
        val codes = a0?.optJSONArray("weatherCodes")
        val pops = a0?.optJSONArray("pops")
        val a1 = wts?.optJSONObject(1)?.firstArea()
        val mins = a1?.optJSONArray("tempsMin")
        val maxs = a1?.optJSONArray("tempsMax")
        if (defs != null && codes != null) {
            val today = LocalDate.now(ZoneId.of("Asia/Tokyo"))
            for (i in 0 until defs.length()) {
                // 週間予報は前日から始まることがあるため、今日より前は除外する
                val date = try {
                    LocalDate.parse(defs.optString(i).take(10))
                } catch (e: Exception) {
                    null
                }
                if (date != null && date.isBefore(today)) continue
                val c = codes.strAt(i)?.toIntOrNull() ?: continue
                daily.add(
                    DailyForecast(
                        dateLabel = jmaDateLabel(defs.optString(i)),
                        iconName = WeatherCodes.iconNameForJma(c, true),
                        weatherText = WeatherCodes.textForJma(c),
                        tempMax = maxs.strAt(i)?.toDoubleOrNull(),
                        tempMin = mins.strAt(i)?.toDoubleOrNull(),
                        precipitationProbability = pops.strAt(i)?.toIntOrNull()
                    )
                )
            }
        }
    }

    if (tMax == null) tMax = daily.firstOrNull()?.tempMax
    if (tMin == null) tMin = daily.firstOrNull()?.tempMin

    return JmaResult(text, icon, pop, tMax, tMin, daily)
}

class JmaClient {

    suspend fun fetchForecast(place: Place): JmaResult = withContext(Dispatchers.IO) {
        val office = JmaAreas.officeCodeFor(place.latitude, place.longitude)
        val url = "https://www.jma.go.jp/bosai/forecast/data/forecast/$office.json"
        val hour = LocalTime.now(ZoneId.of("Asia/Tokyo")).hour
        parseForecast(httpGet(url), hour in 6..17)
    }
}
