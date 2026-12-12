package com.atsushi.soramoyou.data

data class Place(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean = false
)

data class CurrentWeather(
    val iconName: String,
    val weatherText: String,
    val temperature: Double,
    val apparentTemperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val windDirection: Int,
    val precipitationProbability: Int?,
    val tempMax: Double?,
    val tempMin: Double?,
    val sunrise: String?,
    val sunset: String?
)

data class HourlyForecast(
    val timeLabel: String,
    val iconName: String,
    val temperature: Double,
    val precipitationProbability: Int?
)

data class DailyForecast(
    val dateLabel: String,
    val iconName: String,
    val weatherText: String,
    val tempMax: Double?,
    val tempMin: Double?,
    val precipitationProbability: Int?
)

data class WeatherBundle(
    val place: Place,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val sourceLabel: String,
    val fetchedAtMillis: Long
)
