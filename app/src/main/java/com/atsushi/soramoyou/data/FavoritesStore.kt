package com.atsushi.soramoyou.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class FavoritesStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("soramoyou", Context.MODE_PRIVATE)

    fun loadFavorites(): List<Place> {
        val s = prefs.getString("favorites", null) ?: return emptyList()
        return try {
            val arr = JSONArray(s)
            (0 until arr.length()).mapNotNull { placeFromJson(arr.optJSONObject(it)) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveFavorites(places: List<Place>) {
        val arr = JSONArray()
        places.forEach { arr.put(placeToJson(it)) }
        prefs.edit().putString("favorites", arr.toString()).apply()
    }

    fun loadLastPlace(): Place? {
        val s = prefs.getString("last_place", null) ?: return null
        return try {
            placeFromJson(JSONObject(s))
        } catch (e: Exception) {
            null
        }
    }

    fun saveLastPlace(place: Place) {
        prefs.edit().putString("last_place", placeToJson(place).toString()).apply()
    }

    fun saveWidgetWeather(placeName: String, weatherText: String, temperature: Double, iconName: String) {
        prefs.edit()
            .putString("widget_place_name", placeName)
            .putString("widget_weather_text", weatherText)
            .putFloat("widget_temperature", temperature.toFloat())
            .putString("widget_icon_name", iconName)
            .apply()
    }

    private fun placeToJson(p: Place): JSONObject = JSONObject()
        .put("name", p.name)
        .put("latitude", p.latitude)
        .put("longitude", p.longitude)
        .put("isCurrentLocation", p.isCurrentLocation)

    private fun placeFromJson(o: JSONObject?): Place? {
        if (o == null || !o.has("name") || !o.has("latitude") || !o.has("longitude")) return null
        return Place(
            name = o.getString("name"),
            latitude = o.getDouble("latitude"),
            longitude = o.getDouble("longitude"),
            isCurrentLocation = o.optBoolean("isCurrentLocation", false)
        )
    }
}
