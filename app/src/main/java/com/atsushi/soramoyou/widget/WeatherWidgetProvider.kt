package com.atsushi.soramoyou.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.atsushi.soramoyou.MainActivity
import com.atsushi.soramoyou.R
import kotlin.math.roundToInt

class WeatherWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id -> appWidgetManager.updateAppWidget(id, buildViews(context, id)) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            updateAll(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.atsushi.soramoyou.widget.ACTION_REFRESH"

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, WeatherWidgetProvider::class.java))
            ids.forEach { id -> manager.updateAppWidget(id, buildViews(context, id)) }
        }

        private fun buildViews(context: Context, appWidgetId: Int): RemoteViews {
            val prefs = context.getSharedPreferences("soramoyou", Context.MODE_PRIVATE)
            val placeName = prefs.getString("widget_place_name", null)
            val weatherText = prefs.getString("widget_weather_text", null)
            val iconName = prefs.getString("widget_icon_name", null)
            val temperature: Double? = when (val raw = prefs.all["widget_temperature"]) {
                is Number -> raw.toDouble()
                is String -> raw.toDoubleOrNull()
                else -> null
            }

            val views = RemoteViews(context.packageName, R.layout.widget_weather)
            views.setTextViewText(R.id.widget_place, placeName ?: "空模様")
            views.setTextViewText(R.id.widget_text, weatherText ?: "アプリを開いて更新")
            views.setTextViewText(
                R.id.widget_temp,
                temperature?.let { "${it.roundToInt()}°" } ?: "--°"
            )
            views.setTextViewText(R.id.widget_icon, emojiFor(iconName))

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            val refreshIntent = Intent(context, WeatherWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            val refreshPending = PendingIntent.getBroadcast(
                context, appWidgetId, refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_refresh, refreshPending)
            return views
        }

        private fun emojiFor(iconName: String?): String = when {
            iconName == null -> "☁"
            iconName.startsWith("clear-day") -> "☀"
            iconName.startsWith("clear-night") -> "🌙"
            iconName.startsWith("partly-cloudy") -> "⛅"
            iconName == "cloudy" || iconName == "overcast" -> "☁"
            iconName == "fog" -> "🌫"
            iconName == "drizzle" || iconName == "rain" -> "🌧"
            iconName == "snow" -> "❄"
            iconName == "sleet" -> "🌨"
            iconName == "thunderstorms" -> "⛈"
            iconName == "hail" -> "🌨"
            iconName == "wind" -> "💨"
            else -> "☁"
        }
    }
}
