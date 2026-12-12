package com.atsushi.soramoyou.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class WeatherRepository(
    private val openMeteo: OpenMeteoClient = OpenMeteoClient(),
    private val jma: JmaClient = JmaClient()
) {

    suspend fun fetch(place: Place): WeatherBundle = coroutineScope {
        val inJapan = JmaAreas.isInJapan(place.latitude, place.longitude)
        val omDeferred = async { openMeteo.fetchForecast(place) }
        val jmaDeferred = if (inJapan) {
            async {
                try {
                    jma.fetchForecast(place)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
            }
        } else null

        val om = omDeferred.await()
        val jmaResult = jmaDeferred?.await()

        if (jmaResult == null) {
            return@coroutineScope WeatherBundle(
                place = place,
                current = om.current,
                hourly = om.hourly,
                daily = om.daily,
                sourceLabel = if (inJapan) "出典: Open-Meteo" else "出典: Open-Meteo",
                fetchedAtMillis = System.currentTimeMillis()
            )
        }

        val current = om.current.copy(
            iconName = jmaResult.iconName,
            weatherText = jmaResult.weatherText,
            precipitationProbability = jmaResult.precipitationProbability ?: om.current.precipitationProbability,
            tempMax = jmaResult.tempMax ?: om.current.tempMax,
            tempMin = jmaResult.tempMin ?: om.current.tempMin
        )
        val jmaByLabel = jmaResult.daily.associateBy { it.dateLabel }
        val daily = if (jmaResult.daily.isEmpty()) {
            om.daily
        } else {
            om.daily.map { o ->
                val j = jmaByLabel[o.dateLabel]
                if (j == null) o else j.copy(
                    tempMax = j.tempMax ?: o.tempMax,
                    tempMin = j.tempMin ?: o.tempMin,
                    precipitationProbability = j.precipitationProbability ?: o.precipitationProbability
                )
            }
        }
        WeatherBundle(
            place = place,
            current = current,
            hourly = om.hourly,
            daily = daily,
            sourceLabel = "出典: 気象庁 / Open-Meteo",
            fetchedAtMillis = System.currentTimeMillis()
        )
    }

    suspend fun searchPlaces(query: String): List<Place> = openMeteo.searchPlaces(query)
}
