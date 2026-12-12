package com.atsushi.soramoyou

import com.atsushi.soramoyou.data.parseForecast
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ParserTest {

    private fun openMeteoSample(): String {
        val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:00")
        val start = LocalDateTime.now().minusHours(1)
        val times = (0 until 72).map { start.plusHours(it.toLong()).format(fmt) }
        val timesJson = times.joinToString(",") { "\"$it\"" }
        val temps = (0 until 72).joinToString(",") { (10 + it % 5).toString() }
        val pops = (0 until 72).joinToString(",") { ((it * 5) % 100).toString() }
        val codes = (0 until 72).joinToString(",") { "3" }
        val days = (0 until 72).joinToString(",") { "1" }
        val nowStr = LocalDateTime.now().format(fmt)
        return """
        {
          "latitude": 35.68, "longitude": 139.76, "utc_offset_seconds": 32400,
          "timezone": "Asia/Tokyo",
          "current": {
            "time": "$nowStr", "interval": 900,
            "temperature_2m": 8.5, "relative_humidity_2m": 70, "apparent_temperature": 6.2,
            "is_day": 1, "weather_code": 61, "wind_speed_10m": 3.4, "wind_direction_10m": 270
          },
          "hourly": {
            "time": [$timesJson],
            "temperature_2m": [$temps],
            "precipitation_probability": [$pops],
            "weather_code": [$codes],
            "is_day": [$days]
          },
          "daily": {
            "time": ["2024-12-20","2024-12-21","2024-12-22","2024-12-23","2024-12-24","2024-12-25","2024-12-26"],
            "weather_code": [61,3,0,1,71,80,95],
            "temperature_2m_max": [12.0,13.0,14.0,11.0,9.0,10.0,12.0],
            "temperature_2m_min": [4.0,5.0,6.0,3.0,1.0,2.0,4.0],
            "precipitation_probability_max": [80,40,10,20,60,70,50],
            "sunrise": ["2024-12-20T06:47","2024-12-21T06:48","2024-12-22T06:48","2024-12-23T06:49","2024-12-24T06:49","2024-12-25T06:50","2024-12-26T06:50"],
            "sunset": ["2024-12-20T16:33","2024-12-21T16:33","2024-12-22T16:34","2024-12-23T16:34","2024-12-24T16:35","2024-12-25T16:35","2024-12-26T16:36"]
          }
        }
        """.trimIndent()
    }

    @Test
    fun openMeteoCurrent() {
        val r = parseForecast(openMeteoSample())
        assertEquals("rain", r.current.iconName)
        assertTrue(r.current.weatherText.isNotBlank())
        assertEquals(8.5, r.current.temperature, 0.001)
        assertEquals(6.2, r.current.apparentTemperature, 0.001)
        assertEquals(70, r.current.humidity)
        assertEquals(3.4, r.current.windSpeed, 0.001)
        assertEquals(270, r.current.windDirection)
        assertEquals(12.0, r.current.tempMax ?: Double.NaN, 0.001)
        assertEquals(4.0, r.current.tempMin ?: Double.NaN, 0.001)
        assertEquals("06:47", r.current.sunrise)
        assertEquals("16:33", r.current.sunset)
    }

    @Test
    fun openMeteoHourlyAndDaily() {
        val r = parseForecast(openMeteoSample())
        assertEquals(24, r.hourly.size)
        assertEquals("overcast", r.hourly.first().iconName)
        assertEquals(7, r.daily.size)
        assertEquals("12/20(金)", r.daily.first().dateLabel)
        assertEquals("snow", r.daily[4].iconName)
        assertEquals(80, r.daily.first().precipitationProbability)
    }

    private val jmaSample = """
    [
      {
        "publishingOffice": "気象庁",
        "reportDatetime": "2024-12-20T05:00:00+09:00",
        "timeSeries": [
          {
            "timeDefines": ["2024-12-20T05:00:00+09:00","2024-12-21T00:00:00+09:00","2024-12-22T00:00:00+09:00"],
            "areas": [
              {
                "area": {"name": "東京地方", "code": "130010"},
                "weatherCodes": ["101","200","202"],
                "weathers": ["晴れ　時々　くもり","くもり","くもり　時々　雨"],
                "winds": ["北の風","北の風","南の風"]
              }
            ]
          },
          {
            "timeDefines": ["2024-12-20T06:00:00+09:00","2024-12-20T12:00:00+09:00","2024-12-20T18:00:00+09:00","2024-12-21T00:00:00+09:00"],
            "areas": [
              {
                "area": {"name": "東京地方", "code": "130010"},
                "pops": ["10","20","30","40"]
              }
            ]
          },
          {
            "timeDefines": ["2024-12-20T09:00:00+09:00","2024-12-21T00:00:00+09:00","2024-12-21T09:00:00+09:00"],
            "areas": [
              {
                "area": {"name": "東京", "code": "44132"},
                "temps": ["12","5","13"]
              }
            ]
          }
        ]
      },
      {
        "publishingOffice": "気象庁",
        "reportDatetime": "2024-12-20T11:00:00+09:00",
        "timeSeries": [
          {
            "timeDefines": ["2024-12-21T00:00:00+09:00","2024-12-22T00:00:00+09:00","2024-12-23T00:00:00+09:00","2024-12-24T00:00:00+09:00","2024-12-25T00:00:00+09:00","2024-12-26T00:00:00+09:00","2024-12-27T00:00:00+09:00"],
            "areas": [
              {
                "area": {"name": "東京地方", "code": "130010"},
                "weatherCodes": ["200","202","101","100","300","101","200"],
                "pops": ["","30","40","50","30","20","20"],
                "reliabilities": ["","","","C","B","A","A"]
              }
            ]
          },
          {
            "timeDefines": ["2024-12-21T00:00:00+09:00","2024-12-22T00:00:00+09:00","2024-12-23T00:00:00+09:00","2024-12-24T00:00:00+09:00","2024-12-25T00:00:00+09:00","2024-12-26T00:00:00+09:00","2024-12-27T00:00:00+09:00"],
            "areas": [
              {
                "area": {"name": "東京", "code": "44132"},
                "tempsMin": ["","7","8","6","5","6","7"],
                "tempsMax": ["","16","17","15","14","15","16"]
              }
            ]
          }
        ]
      }
    ]
    """.trimIndent()

    @Test
    fun jmaShortTerm() {
        val r = parseForecast(jmaSample, true)
        assertTrue(r.weatherText.isNotBlank())
        assertTrue(r.iconName.isNotBlank())
        assertNotNull(r.precipitationProbability)
        val max = r.tempMax
        if (max != null) assertTrue(max in -50.0..50.0)
    }

    @Test
    fun jmaWeekly() {
        val r = parseForecast(jmaSample, true)
        assertTrue(r.daily.isNotEmpty())
        assertTrue(r.daily.size <= 7)
        assertTrue(r.daily.all { it.iconName.isNotBlank() })
        assertTrue(r.daily.all { d -> d.precipitationProbability?.let { it in 0..100 } ?: true })
        assertTrue(r.daily.any { it.tempMax == 16.0 })
    }
}
