package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.util.Log
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.core.data.CoreRepository
import com.example.core.i18n.AppLanguage
import com.example.core.notify.NextPrayerNotifier
import com.example.core.rules.DayPlanner
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Small widget: the next prayer, its time and a live countdown. The countdown is a Chronometer
 * that the launcher ticks by itself; the scheduler refreshes the widget when the prayer begins.
 */
class NextPrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) update(context, appWidgetManager, id)
    }

    companion object {
        private val HM = DateTimeFormatter.ofPattern("HH:mm")

        fun updateAll(context: Context) {
            runCatching {
                val mgr = AppWidgetManager.getInstance(context)
                mgr.getAppWidgetIds(ComponentName(context, NextPrayerWidgetProvider::class.java)).forEach { update(context, mgr, it) }
            }.onFailure { Log.w("NextPrayerWidget", "Update failed", it) }
        }

        private fun update(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val ctx = AppLanguage.wrap(context)
            val views = RemoteViews(context.packageName, R.layout.widget_next_prayer)
            val open = PendingIntent.getActivity(
                context, 10, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.wnp_root, open)
            views.setTextViewText(R.id.wnp_label, ctx.getString(R.string.widget_next_title))
            runCatching {
                val repo = CoreRepository(context)
                val profile = repo.profiles.load()
                val place = profile.place
                val today = LocalDate.now()
                val t = repo.times.timesFor(today, profile)
                val tomorrow = repo.times.timesFor(today.plusDays(1), profile)
                if (place == null || t == null || tomorrow == null) {
                    views.setTextViewText(R.id.wnp_prayer, ctx.getString(R.string.location_needed_title))
                    views.setTextViewText(R.id.wnp_time, "")
                    views.setTextViewText(R.id.wnp_city, "")
                    views.setChronometer(R.id.wnp_countdown, SystemClock.elapsedRealtime(), null, false)
                } else {
                    val (prayer, at) = DayPlanner.nextPrayer(LocalDateTime.now(), t, tomorrow)
                    views.setTextViewText(R.id.wnp_prayer, ctx.getString(NextPrayerNotifier.prayerName(prayer)))
                    views.setTextViewText(R.id.wnp_time, at.toLocalTime().format(HM))
                    views.setTextViewText(R.id.wnp_city, place.name)
                    val left = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() - System.currentTimeMillis()
                    views.setChronometer(R.id.wnp_countdown, SystemClock.elapsedRealtime() + left, null, true)
                    views.setChronometerCountDown(R.id.wnp_countdown, true)
                }
            }.onFailure { Log.w("NextPrayerWidget", "Could not fill widget", it) }
            mgr.updateAppWidget(widgetId, views)
        }
    }
}
