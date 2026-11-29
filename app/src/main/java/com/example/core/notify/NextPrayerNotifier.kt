package com.example.core.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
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
import com.example.core.model.DayTimes
import com.example.core.model.Prayer
import com.example.core.rules.DayPlanner
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * A quiet, always-visible notification with the next prayer, a live countdown and today's five
 * times. It is refreshed by the scheduler at every prayer time (and on boot, time-zone change and
 * settings changes), so it never needs a running service.
 */
object NextPrayerNotifier {
    const val CHANNEL = "core_next_prayer"
    private const val PREFS = "core_next_prayer"
    private const val NOTIFICATION_ID = 7_000_002
    private val HM = DateTimeFormatter.ofPattern("HH:mm")

    fun enabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("enabled", false)

    fun setEnabled(context: Context, value: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("enabled", value).apply()
        if (!value) cancel(context)
        ReminderScheduler.rescheduleAll(context)
    }

    fun cancel(context: Context) = NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(CHANNEL, context.getString(R.string.channel_next_prayer), NotificationManager.IMPORTANCE_LOW).apply {
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
        }
        nm.createNotificationChannel(channel)
    }

    /** Posts or refreshes the notification. Returns the moment of the next prayer, or null. */
    fun update(context: Context, repo: CoreRepository = CoreRepository(context)): LocalDateTime? {
        if (!enabled(context)) { cancel(context); return null }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return null
        val profile = repo.profiles.load()
        if (profile.place == null) { cancel(context); return null }
        val now = LocalDateTime.now()
        val todayDate = LocalDate.now()
        val today = repo.times.timesFor(todayDate, profile) ?: return null
        val tomorrow = repo.times.timesFor(todayDate.plusDays(1), profile) ?: return null
        val (prayer, at) = DayPlanner.nextPrayer(now, today, tomorrow)
        val ctx = AppLanguage.wrap(context)
        createChannel(ctx)

        val atMillis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val open = PendingIntent.getActivity(
            context, 3,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val title = ctx.getString(R.string.next_prayer_fmt, ctx.getString(prayerName(prayer)), at.toLocalTime().format(HM))
        val line = dayLine(ctx, if (at.toLocalDate() == todayDate) today else tomorrow)
        val builder = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setContentTitle(title)
            .setContentText(line)
            .setSubText(profile.place?.name)
            .setStyle(NotificationCompat.BigTextStyle().bigText(line))
            .setWhen(atMillis)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setContentIntent(open)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
        } catch (e: SecurityException) {
            Log.w("NextPrayerNotifier", "Notification permission missing")
        }
        return at
    }

    private fun dayLine(ctx: Context, t: DayTimes): String = listOf(
        Prayer.FAJR to R.string.pt_s_fajr,
        Prayer.SUNRISE to R.string.pt_s_sunrise,
        Prayer.DHUHR to R.string.pt_s_dhuhr,
        Prayer.ASR to R.string.pt_s_asr,
        Prayer.MAGHRIB to R.string.pt_s_maghrib,
        Prayer.ISHA to R.string.pt_s_isha
    ).joinToString("  ·  ") { (p, name) -> "${ctx.getString(name)} ${t.timeOf(p).format(HM)}" }

    fun prayerName(p: Prayer): Int = when (p) {
        Prayer.FAJR -> R.string.prayer_fajr
        Prayer.SUNRISE -> R.string.prayer_sunrise
        Prayer.DHUHR -> R.string.prayer_dhuhr
        Prayer.ASR -> R.string.prayer_asr
        Prayer.MAGHRIB -> R.string.prayer_maghrib
        Prayer.ISHA -> R.string.prayer_isha
    }
}
