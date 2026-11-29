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
import com.example.core.data.ProfileStore
import com.example.core.data.TrackerStore
import com.example.core.i18n.AppLanguage
import com.example.core.notify.ReminderScheduler
import java.time.LocalDate

/**
 * Today's five prayers as circles. Tapping a circle marks or unmarks that prayer, exactly like the
 * check on the Today screen, so streaks and the tracker stay in step.
 */
class PrayerTrackerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) update(context, appWidgetManager, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_TOGGLE) {
            val index = intent.getIntExtra(EXTRA_INDEX, -1)
            if (index in TrackerStore.PRAYER_IDS.indices) {
                val today = LocalDate.now()
                val tracker = TrackerStore(context)
                val value = !tracker.isPrayed(today, index)
                ProfileStore(context).setDone("${TrackerStore.PRAYER_IDS[index]}@$today", value)
                updateAll(context)
                // A prayer marked as done no longer needs its reminder.
                ReminderScheduler.rescheduleAll(context)
            }
            return
        }
        super.onReceive(context, intent)
    }

    companion object {
        private const val ACTION_TOGGLE = "com.example.widget.TOGGLE_PRAYER"
        private const val EXTRA_INDEX = "index"

        private val DOTS = intArrayOf(R.id.wpt_dot0, R.id.wpt_dot1, R.id.wpt_dot2, R.id.wpt_dot3, R.id.wpt_dot4)
        private val CELLS = intArrayOf(R.id.wpt_cell0, R.id.wpt_cell1, R.id.wpt_cell2, R.id.wpt_cell3, R.id.wpt_cell4)
        private val NAMES = intArrayOf(R.id.wpt_name0, R.id.wpt_name1, R.id.wpt_name2, R.id.wpt_name3, R.id.wpt_name4)
        private val LABELS = intArrayOf(R.string.pt_s_fajr, R.string.pt_s_dhuhr, R.string.pt_s_asr, R.string.pt_s_maghrib, R.string.pt_s_isha)

        fun updateAll(context: Context) {
            runCatching {
                val mgr = AppWidgetManager.getInstance(context)
                mgr.getAppWidgetIds(ComponentName(context, PrayerTrackerWidgetProvider::class.java)).forEach { update(context, mgr, it) }
            }.onFailure { Log.w("TrackerWidget", "Update failed", it) }
        }

        private fun update(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val ctx = AppLanguage.wrap(context)
            val views = RemoteViews(context.packageName, R.layout.widget_prayer_tracker)
            val tracker = TrackerStore(context)
            val today = LocalDate.now()
            views.setTextViewText(R.id.wpt_title, ctx.getString(R.string.widget_tracker_title))
            views.setTextViewText(R.id.wpt_streak, ctx.getString(R.string.widget_streak_fmt, tracker.currentStreak(today)))
            views.setOnClickPendingIntent(
                R.id.wpt_header,
                PendingIntent.getActivity(context, 20, Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )
            for (i in 0 until 5) {
                val on = tracker.isPrayed(today, i)
                views.setImageViewResource(DOTS[i], if (on) R.drawable.widget_dot_on else R.drawable.widget_dot_off)
                views.setContentDescription(DOTS[i], ctx.getString(LABELS[i]))
                views.setTextViewText(NAMES[i], ctx.getString(LABELS[i]))
                val toggle = Intent(context, PrayerTrackerWidgetProvider::class.java)
                    .setAction(ACTION_TOGGLE)
                    .putExtra(EXTRA_INDEX, i)
                views.setOnClickPendingIntent(
                    CELLS[i],
                    PendingIntent.getBroadcast(context, 30 + i, toggle, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                )
            }
            mgr.updateAppWidget(widgetId, views)
        }
    }
}
