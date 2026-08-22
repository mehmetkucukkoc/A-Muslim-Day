package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.util.CityLocation
import com.example.util.PrayerTimesCalculator
import java.util.Calendar

class PrayerTimesWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.prayer_times_widget_layout)

            // Click to open main app
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            try {
                val prefs = context.getSharedPreferences("app_settings_prefs", android.content.Context.MODE_PRIVATE)
                val langCode = prefs.getString("app_language", "en") ?: "en"
                val strings = com.example.ui.theme.getStringsForLanguage(langCode)
                val city = PrayerTimesCalculator.defaultCities.first()
                val now = Calendar.getInstance()
                val times = PrayerTimesCalculator.calculateTimes(city, now)

                views.setTextViewText(R.id.widget_hijri_date, strings.appTitle)
                views.setTextViewText(R.id.widget_label_imsak, strings.prayerFajr)
                views.setTextViewText(R.id.widget_label_gunes, strings.prayerSunrise)
                views.setTextViewText(R.id.widget_label_ogle, strings.prayerDhuhr)
                views.setTextViewText(R.id.widget_label_ikindi, strings.prayerAsr)
                views.setTextViewText(R.id.widget_label_aksam, strings.prayerMaghrib)
                views.setTextViewText(R.id.widget_label_yatsi, strings.prayerIsha)
                views.setTextViewText(R.id.widget_city_name, city.name)
                views.setTextViewText(R.id.widget_time_imsak, times.fajr)
                views.setTextViewText(R.id.widget_time_gunes, times.sunrise)
                views.setTextViewText(R.id.widget_time_ogle, times.dhuhr)
                views.setTextViewText(R.id.widget_time_ikindi, times.asr)
                views.setTextViewText(R.id.widget_time_aksam, times.maghrib)
                views.setTextViewText(R.id.widget_time_yatsi, times.isha)

                val translatedName = com.example.ui.components.translatePrayerName(times.nextPrayerName, strings)
                val formattedRem = times.remainingTimeFormatted.replace("sa", strings.hoursShort).replace("dk", strings.minutesShort)
                views.setTextViewText(
                    R.id.widget_next_prayer_badge,
                    "$translatedName: $formattedRem ${strings.timeRemaining}"
                )
            } catch (_: Exception) {}

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
