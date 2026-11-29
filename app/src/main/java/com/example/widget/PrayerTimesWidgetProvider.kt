package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.core.data.CoreRepository
import com.example.core.hijri.HijriCalendar
import com.example.core.i18n.AppLanguage
import com.example.core.model.Prayer
import com.example.core.rules.DayPlanner
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Home-screen widget. It reads the same place, method and cached times as the app (core
 * repository), in the app's language, and shows the next prayer with its clock time rather than a
 * countdown, because Android refreshes widgets only every 30 minutes or so.
 */
class PrayerTimesWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateAppWidget(context, appWidgetManager, id)
    }

    companion object {
        private val HM = DateTimeFormatter.ofPattern("HH:mm")

        /** Called by the scheduler whenever times or settings change. */
        fun updateAll(context: Context) {
            runCatching {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, PrayerTimesWidgetProvider::class.java))
                for (id in ids) updateAppWidget(context, mgr, id)
            }.onFailure { Log.w("Widget", "Update failed", it) }
            // The other home-screen widgets follow the same refreshes.
            NextPrayerWidgetProvider.updateAll(context)
            PrayerTrackerWidgetProvider.updateAll(context)
        }

        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val ctx = AppLanguage.wrap(context)
            val views = RemoteViews(context.packageName, R.layout.prayer_times_widget_layout)
            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)

            views.setTextViewText(R.id.widget_label_imsak, ctx.getString(R.string.prayer_fajr))
            views.setTextViewText(R.id.widget_label_gunes, ctx.getString(R.string.prayer_sunrise))
            views.setTextViewText(R.id.widget_label_ogle, ctx.getString(R.string.prayer_dhuhr))
            views.setTextViewText(R.id.widget_label_ikindi, ctx.getString(R.string.prayer_asr))
            views.setTextViewText(R.id.widget_label_aksam, ctx.getString(R.string.prayer_maghrib))
            views.setTextViewText(R.id.widget_label_yatsi, ctx.getString(R.string.prayer_isha))

            runCatching {
                val repo = CoreRepository(context)
                val profile = repo.profiles.load()
                val place = profile.place
                val today = LocalDate.now()
                val hijri = HijriCalendar.fromGregorian(today, profile.hijriAdjust)
                val months = ctx.resources.getStringArray(R.array.hijri_months)
                views.setTextViewText(R.id.widget_hijri_date, "${hijri.day} ${months[(hijri.month - 1).coerceIn(0, 11)]} ${hijri.year}")
                if (place == null) {
                    views.setTextViewText(R.id.widget_city_name, ctx.getString(R.string.location_needed_title))
                    views.setTextViewText(R.id.widget_next_prayer_badge, ctx.getString(R.string.use_my_location))
                } else {
                    views.setTextViewText(R.id.widget_city_name, place.name)
                    val t = repo.times.timesFor(today, profile)
                    val tomorrow = repo.times.timesFor(today.plusDays(1), profile)
                    if (t != null) {
                        views.setTextViewText(R.id.widget_time_imsak, t.fajr.format(HM))
                        views.setTextViewText(R.id.widget_time_gunes, t.sunrise.format(HM))
                        views.setTextViewText(R.id.widget_time_ogle, t.dhuhr.format(HM))
                        views.setTextViewText(R.id.widget_time_ikindi, t.asr.format(HM))
                        views.setTextViewText(R.id.widget_time_aksam, t.maghrib.format(HM))
                        views.setTextViewText(R.id.widget_time_yatsi, t.isha.format(HM))
                        if (tomorrow != null) {
                            val (p, at) = DayPlanner.nextPrayer(LocalDateTime.now(), t, tomorrow)
                            views.setTextViewText(R.id.widget_next_prayer_badge, "${ctx.getString(prayerName(p))} · ${at.toLocalTime().format(HM)}")
                        }
                    }
                }
            }.onFailure { Log.w("Widget", "Could not fill widget", it) }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun prayerName(p: Prayer): Int = when (p) {
            Prayer.FAJR -> R.string.prayer_fajr
            Prayer.SUNRISE -> R.string.prayer_sunrise
            Prayer.DHUHR -> R.string.prayer_dhuhr
            Prayer.ASR -> R.string.prayer_asr
            Prayer.MAGHRIB -> R.string.prayer_maghrib
            Prayer.ISHA -> R.string.prayer_isha
        }
    }
}
