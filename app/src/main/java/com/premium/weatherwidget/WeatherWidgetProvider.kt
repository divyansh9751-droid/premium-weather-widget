
package com.premium.weatherwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class WeatherWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        Thread {
            try {
                val url = URL(
                    "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=25.2138&longitude=75.8648" +
                    "&current=temperature_2m,relative_humidity_2m," +
                    "apparent_temperature,weather_code,wind_speed_10m,is_day"
                )

                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                val response = connection.inputStream.bufferedReader().use {
                    it.readText()
                }

                connection.disconnect()

                val current = JSONObject(response).getJSONObject("current")

                val temperature = current.getDouble("temperature_2m")
                val humidity = current.getInt("relative_humidity_2m")
                val wind = current.getDouble("wind_speed_10m")
                val code = current.getInt("weather_code")

                val condition = when (code) {
                    0 -> "Clear sky"
                    1, 2 -> "Partly cloudy"
                    3 -> "Cloudy"
                    45, 48 -> "Fog"
                    in 51..67 -> "Drizzle / Rain"
                    in 71..77 -> "Snow"
                    in 80..82 -> "Rain showers"
                    in 95..99 -> "Thunderstorm"
                    else -> "Current weather"
                }

                for (id in ids) {
                    val views = RemoteViews(
                        context.packageName,
                        R.layout.weather_widget
                    )

                    views.setTextViewText(
                        R.id.city, "Kota"
                    )

                    views.setTextViewText(
                        R.id.temperature,
                        "${temperature.toInt()}°C"
                    )

                    views.setTextViewText(
                        R.id.condition,
                        "$condition  •  Humidity $humidity%  •  Wind ${wind.toInt()} km/h"
                    )

                    manager.updateAppWidget(id, views)
                }

            } catch (e: Exception) {
                for (id in ids) {
                    val views = RemoteViews(
                        context.packageName,
                        R.layout.weather_widget
                    )
                    views.setTextViewText(
                        R.id.condition,
                        "Weather unavailable"
                    )
                    manager.updateAppWidget(id, views)
                }
            }
        }.start()
    }
}
