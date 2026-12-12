package com.atsushi.soramoyou

import com.atsushi.soramoyou.data.WeatherCodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherCodesTest {

    @Test
    fun wmoClearDayNight() {
        assertEquals("clear-day", WeatherCodes.iconNameForWmo(0, true))
        assertEquals("clear-night", WeatherCodes.iconNameForWmo(0, false))
    }

    @Test
    fun wmoPartlyCloudy() {
        assertEquals("partly-cloudy-day", WeatherCodes.iconNameForWmo(1, true))
        assertEquals("partly-cloudy-night", WeatherCodes.iconNameForWmo(2, false))
    }

    @Test
    fun wmoOthers() {
        assertEquals("overcast", WeatherCodes.iconNameForWmo(3, true))
        assertEquals("fog", WeatherCodes.iconNameForWmo(45, true))
        assertEquals("drizzle", WeatherCodes.iconNameForWmo(53, true))
        assertEquals("sleet", WeatherCodes.iconNameForWmo(56, true))
        assertEquals("rain", WeatherCodes.iconNameForWmo(63, true))
        assertEquals("sleet", WeatherCodes.iconNameForWmo(66, true))
        assertEquals("snow", WeatherCodes.iconNameForWmo(73, true))
        assertEquals("rain", WeatherCodes.iconNameForWmo(81, true))
        assertEquals("snow", WeatherCodes.iconNameForWmo(85, true))
        assertEquals("thunderstorms", WeatherCodes.iconNameForWmo(95, true))
    }

    @Test
    fun wmoTextNotBlank() {
        listOf(0, 1, 2, 3, 45, 51, 61, 71, 80, 95).forEach {
            assertTrue(WeatherCodes.textForWmo(it).isNotBlank())
        }
    }

    @Test
    fun jmaClear() {
        assertEquals("clear-day", WeatherCodes.iconNameForJma(100, true))
        assertEquals("clear-night", WeatherCodes.iconNameForJma(100, false))
    }

    @Test
    fun jmaCloudyRainSnow() {
        assertTrue(WeatherCodes.iconNameForJma(200, true) in setOf("cloudy", "overcast"))
        assertEquals("rain", WeatherCodes.iconNameForJma(300, true))
        assertEquals("snow", WeatherCodes.iconNameForJma(400, true))
    }

    @Test
    fun jmaText() {
        assertEquals("晴れ", WeatherCodes.textForJma(100))
        assertEquals("くもり時々晴れ", WeatherCodes.textForJma(201))
        assertEquals("雨", WeatherCodes.textForJma(300))
        assertEquals("雪", WeatherCodes.textForJma(400))
    }
}
