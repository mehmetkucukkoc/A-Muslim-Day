package com.example.core.notify

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.core.data.CoreRepository
import com.example.core.i18n.AppLanguage
import com.example.core.model.Level
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Schedules only the reminders of today and tomorrow that are still ahead, plus one refresh just
 * after midnight. Everything is recomputed from the rule engine on every reschedule, so changed
 * settings, a new location or a new day never leave stale alarms behind.
 */
object ReminderScheduler {

    const val ACTION_REMIND = "com.example.core.REMIND"
    const val ACTION_REFRESH = "com.example.core.REFRESH"
    const val EXTRA_ID = "id"
    const val EXTRA_TITLE = "title"
    const val EXTRA_DETAIL = "detail"
    const val EXTRA_LEVEL = "level"
    const val EXTRA_AT = "at"

    /** A reminder delivered this much later than its time is stale (the phone slept, rebooted or
     *  the clock changed) and is dropped, so several old reminders never arrive at once. */
    const val STALE_AFTER_MS = 20 * 60 * 1000L

    const val CHANNEL_FARD = "core_fard"
    const val CHANNEL_SUNNAH = "core_sunnah"
    const val CHANNEL_GENTLE = "core_gentle"

    private const val PREFS = "core_alarms"
    private const val KEY_CODES = "codes"
    private const val REFRESH_CODE = 9_000_001
    private const val TICK_CODE = 9_000_002

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun rescheduleAll(context: Context) {
        val app = context.applicationContext
        scope.launch {
            try {
                reschedule(app)
            } catch (e: Exception) {
                Log.e("ReminderScheduler", "Reschedule failed", e)
            }
            // Keep the home-screen widget in step with the app's times and language.
            com.example.widget.PrayerTimesWidgetProvider.updateAll(app)
        }
    }

    private suspend fun reschedule(context: Context) {
        val repo = CoreRepository(context)
        val profile = repo.profiles.load()
        if (profile.place == null) return
        runCatching { repo.times.refresh(profile) }

        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPrevious(context, alarms)

        val now = LocalDateTime.now()
        val today = LocalDate.now()
        val reminders = (repo.plan(today, profile) + repo.plan(today.plusDays(1), profile))
            .filter { NotifType.shouldNotify(context, it) && it.time.isAfter(now) && !repo.profiles.isDone(it.id) }
            // One alarm per rule and moment, even if two rules produce the same entry.
            .distinctBy { it.id }

        val codes = mutableSetOf<String>()
        reminders.forEach { r ->
            val code = r.id.hashCode()
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_REMIND
                putExtra(EXTRA_ID, r.id)
                putExtra(EXTRA_TITLE, r.title)
                putExtra(EXTRA_DETAIL, r.detail ?: 0)
                putExtra(EXTRA_LEVEL, r.level.name)
                putExtra(EXTRA_AT, millis(r.time))
            }
            val pi = PendingIntent.getBroadcast(context, code, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            setAlarm(alarms, millis(r.time), pi, exact = true)
            codes += code.toString()
        }

        // Refresh shortly after midnight so the next day is always planned.
        val refresh = PendingIntent.getBroadcast(
            context, REFRESH_CODE,
            Intent(context, ReminderReceiver::class.java).setAction(ACTION_REFRESH),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        setAlarm(alarms, millis(today.plusDays(1).atTime(0, 5)), refresh, exact = false)

        // Wake again just after the next prayer begins, so the "next prayer" notification and the
        // home-screen widgets move on to the following prayer on time.
        NextPrayerNotifier.update(context, repo)
        val todayTimes = repo.times.timesFor(today, profile)
        val tomorrowTimes = repo.times.timesFor(today.plusDays(1), profile)
        if (todayTimes != null && tomorrowTimes != null) {
            val (_, nextAt) = com.example.core.rules.DayPlanner.nextPrayer(now, todayTimes, tomorrowTimes)
            val tick = PendingIntent.getBroadcast(
                context, TICK_CODE,
                Intent(context, ReminderReceiver::class.java).setAction(ACTION_REFRESH),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            setAlarm(alarms, millis(nextAt) + 1_000, tick, exact = NextPrayerNotifier.enabled(context))
        }

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(KEY_CODES, codes).apply()
        Log.i("ReminderScheduler", "Scheduled ${codes.size} reminders")
    }

    private fun cancelPrevious(context: Context, alarms: AlarmManager) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getStringSet(KEY_CODES, emptySet())?.forEach { code ->
            val intent = Intent(context, ReminderReceiver::class.java).setAction(ACTION_REMIND)
            val pi = PendingIntent.getBroadcast(
                context, code.toIntOrNull() ?: return@forEach, intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
            )
            if (pi != null) {
                alarms.cancel(pi)
                pi.cancel()
            }
        }
    }

    private fun setAlarm(alarms: AlarmManager, atMillis: Long, pi: PendingIntent, exact: Boolean) {
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()
            if (exact && canExact) {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            } else {
                alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            }
        } catch (e: SecurityException) {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        }
    }

    private fun millis(time: LocalDateTime): Long = time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarms.canScheduleExactAlarms()
    }

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_FARD, context.getString(R.string.channel_fard), NotificationManager.IMPORTANCE_HIGH)
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_SUNNAH, context.getString(R.string.channel_sunnah), NotificationManager.IMPORTANCE_DEFAULT)
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_GENTLE, context.getString(R.string.channel_gentle), NotificationManager.IMPORTANCE_LOW)
        )
        // The adhan was removed: prayer times now arrive as ordinary notifications with the phone's own sound.
        runCatching { nm.deleteNotificationChannel(AdhanService.CHANNEL) }
        NextPrayerNotifier.createChannel(context)
    }

    fun show(context: Context, id: String, titleRes: Int, detailRes: Int, level: Level) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        createChannels(context)
        val channel = when {
            level.rank <= Level.WAJIB.rank -> CHANNEL_FARD
            level.rank <= Level.SUNNAH.rank -> CHANNEL_SUNNAH
            else -> CHANNEL_GENTLE
        }
        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setContentTitle(context.getString(titleRes))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(if (channel == CHANNEL_FARD) NotificationCompat.CATEGORY_REMINDER else NotificationCompat.CATEGORY_RECOMMENDATION)
            .setPriority(if (channel == CHANNEL_FARD) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
        if (detailRes != 0) builder.setContentText(context.getString(detailRes))
        try {
            NotificationManagerCompat.from(context).notify(id.hashCode(), builder.build())
        } catch (e: SecurityException) {
            Log.w("ReminderScheduler", "Notification permission missing")
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            ReminderScheduler.ACTION_REMIND -> {
                val id = intent.getStringExtra(ReminderScheduler.EXTRA_ID) ?: return
                val title = intent.getIntExtra(ReminderScheduler.EXTRA_TITLE, 0)
                if (title == 0) return
                val detail = intent.getIntExtra(ReminderScheduler.EXTRA_DETAIL, 0)
                val level = runCatching { Level.valueOf(intent.getStringExtra(ReminderScheduler.EXTRA_LEVEL) ?: "") }
                    .getOrDefault(Level.SUNNAH)
                val localized = AppLanguage.wrap(context)
                // Already marked as done in the app: no need to remind.
                if (com.example.core.data.ProfileStore(context).isDone(id)) return
                // Delivered long after its time: drop it instead of piling up old reminders.
                val at = intent.getLongExtra(ReminderScheduler.EXTRA_AT, 0L)
                if (at > 0 && System.currentTimeMillis() - at > ReminderScheduler.STALE_AFTER_MS) return
                ReminderScheduler.show(localized, id, title, detail, level)
            }
            ReminderScheduler.ACTION_REFRESH,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED -> ReminderScheduler.rescheduleAll(context)
        }
    }
}
