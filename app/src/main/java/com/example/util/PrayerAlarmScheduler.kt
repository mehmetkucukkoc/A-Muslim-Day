package com.example.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.local.PrayerNotificationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Calendar

class PrayerNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return

        val action = intent.action
        Log.d("PrayerNotification", "Received action: $action")

        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            // Device rebooted or app updated -> reschedule all alarms
            PrayerAlarmScheduler.scheduleAllAlarms(context.applicationContext)
            return
        }

        val prayerKey = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY) ?: return
        val displayName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_DISPLAY_NAME) ?: "İbadet Vakti"
        val offsetMinutes = intent.getIntExtra(PrayerAlarmScheduler.EXTRA_OFFSET_MINUTES, 0)
        val soundEnabled = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_SOUND_ENABLED, true)
        val vibrationEnabled = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_VIBRATION_ENABLED, true)

        val triggerTime = intent.getLongExtra(PrayerAlarmScheduler.EXTRA_TRIGGER_TIME, 0L)
        if (triggerTime > 0) {
            val diff = System.currentTimeMillis() - triggerTime
            // Eğer alarm 30 dakikadan daha fazla gecikmişse (örneğin cihaz kapalıysa veya Doze moduysa), boşuna bildirim gösterme
            if (diff > 120 * 60 * 1000L) {
                Log.d("PrayerNotification", "Skipping notification because it's late by ${diff / 60000} minutes")
                PrayerAlarmScheduler.scheduleAllAlarms(context.applicationContext)
                return
            }
        }


        // Gün kontrolü: Cuma bildirimi sadece Cuma günü gönderilir
        val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (prayerKey == "FRIDAY_KAHF" && currentDay != Calendar.FRIDAY) {
            Log.d("PrayerNotification", "Skipping FRIDAY_KAHF because today is not Friday (day=$currentDay)")
            PrayerAlarmScheduler.scheduleAllAlarms(context.applicationContext)
            return
        }

        // Gün kontrolü: Sünnet oruç bildirimi sadece Pazar akşamı (Pazartesi orucu) veya Çarşamba akşamı (Perşembe orucu) gönderilir
        if (prayerKey == "FASTING_SUNNAH" && currentDay != Calendar.SUNDAY && currentDay != Calendar.WEDNESDAY && currentDay != Calendar.MONDAY && currentDay != Calendar.THURSDAY) {
            Log.d("PrayerNotification", "Skipping FASTING_SUNNAH because today is not a recommended fasting reminder day (day=$currentDay)")
            PrayerAlarmScheduler.scheduleAllAlarms(context.applicationContext)
            return
        }

        // Show the rich heads-up notification using Foreground Service for reliability
        val serviceIntent = Intent(context, com.example.service.PrayerNotificationService::class.java).apply {
            putExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY, prayerKey)
            putExtra(PrayerAlarmScheduler.EXTRA_DISPLAY_NAME, displayName)
            putExtra(PrayerAlarmScheduler.EXTRA_OFFSET_MINUTES, offsetMinutes)
            putExtra(PrayerAlarmScheduler.EXTRA_SOUND_ENABLED, soundEnabled)
            putExtra(PrayerAlarmScheduler.EXTRA_VIBRATION_ENABLED, vibrationEnabled)
        }
        try {
            androidx.core.content.ContextCompat.startForegroundService(context, serviceIntent)
        } catch (e: Exception) {
            Log.e("PrayerNotification", "Failed to start foreground service", e)
            // Fallback to normal notification
            NotificationHelper.showNotification(
                context = context,
                prayerKey = prayerKey,
                displayName = displayName,
                offsetMinutes = offsetMinutes,
                soundEnabled = soundEnabled,
                vibrationEnabled = vibrationEnabled
            )
        }

        // Reschedule alarms for upcoming times
        PrayerAlarmScheduler.scheduleAllAlarms(context.applicationContext)
    }
}

object PrayerAlarmScheduler {

    const val ACTION_PRAYER_NOTIFICATION = "com.example.action.PRAYER_NOTIFICATION"
    const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    const val EXTRA_DISPLAY_NAME = "extra_display_name"
    const val EXTRA_OFFSET_MINUTES = "extra_offset_minutes"
    const val EXTRA_SOUND_ENABLED = "extra_sound_enabled"
    const val EXTRA_VIBRATION_ENABLED = "extra_vibration_enabled"
        const val EXTRA_TRIGGER_TIME = "extra_trigger_time"

    private val scope = CoroutineScope(Dispatchers.IO)

    fun saveCity(context: Context, city: CityLocation) {
        try {
            val prefs = context.getSharedPreferences("prayer_alarm_prefs", Context.MODE_PRIVATE)
            prefs.edit()
                .putString("city_name", city.name)
                .putFloat("city_lat", city.latitude.toFloat())
                .putFloat("city_lng", city.longitude.toFloat())
                .putFloat("city_tz", city.timeZoneOffset.toFloat())
                .apply()
        } catch (e: Exception) {
            Log.e("PrayerAlarmScheduler", "Error saving city for alarm", e)
        }
    }

    fun getSavedCity(context: Context): CityLocation {
        return try {
            val prefs = context.getSharedPreferences("prayer_alarm_prefs", Context.MODE_PRIVATE)
            val name = prefs.getString("city_name", null) ?: return PrayerTimesCalculator.defaultCities[0]
            val lat = prefs.getFloat("city_lat", 41.0082f).toDouble()
            val lng = prefs.getFloat("city_lng", 28.9784f).toDouble()
            val tz = prefs.getFloat("city_tz", 3.0f).toDouble()
            CityLocation(name, lat, lng, tz)
        } catch (_: Exception) {
            PrayerTimesCalculator.defaultCities[0]
        }
    }

    
    fun cancelDeprecatedAlarms(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val deprecatedKeys = listOf("FASTING_IFTAR", "FASTING_SAHUR", "EVENING_IFTAR", "IFTAR_DUA", "SAHUR_TIME")
        
        deprecatedKeys.forEach { key ->
            val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                action = ACTION_PRAYER_NOTIFICATION
                putExtra(EXTRA_PRAYER_KEY, key)
            }
            val requestCode = Math.abs(key.hashCode())
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun scheduleAllAlarms(context: Context) {
        cancelDeprecatedAlarms(context)
        scope.launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val settings = db.worshipDao().getAllNotificationSettings().firstOrNull() ?: emptyList()

                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return@launch
                val now = System.currentTimeMillis()

                // Selected city or fallback
                val city = getSavedCity(context)
                val todayTimes = PrayerTimesCalculator.calculateTimes(city, Calendar.getInstance())

                val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
                val tomorrowTimes = PrayerTimesCalculator.calculateTimes(city, tomorrowCal)

                
                val validKeys = setOf("FAJR", "SUNRISE", "DHUHR", "ASR", "MAGHRIB", "ISHA", "TAHAJJUD", "DUHA", "AWWABIN", "IFTAR", "SAHUR", "FASTING_SUNNAH", "FRIDAY_KAHF", "MORNING_DHIKR", "EVENING_DHIKR", "NIGHT_MULK")
                
                settings.forEach { setting ->
                    if (setting.prayerKey in validKeys) {
                        if (setting.isEnabled) {
                            val triggerTime = computeNextTriggerTime(setting, todayTimes, tomorrowTimes, now)
                            if (triggerTime > now) {
                                setAlarm(context, alarmManager, setting, triggerTime)
                            }
                        } else {
                            cancelAlarm(context, alarmManager, setting)
                        }
                    } else {
                        cancelAlarm(context, alarmManager, setting) // Cancel unknown/stale alarms
                    }
                }
            } catch (e: Exception) {
                Log.e("PrayerAlarmScheduler", "Error scheduling alarms", e)
            }
        }
    }

    private fun cancelAlarm(
        context: Context,
        alarmManager: AlarmManager,
        setting: PrayerNotificationEntity
    ) {
        try {
            val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                action = ACTION_PRAYER_NOTIFICATION
                putExtra(EXTRA_PRAYER_KEY, setting.prayerKey)
            }
            val requestCode = Math.abs(setting.prayerKey.hashCode())
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
                Log.d("PrayerAlarmScheduler", "Cancelled alarm for ${setting.displayName}")
            }
        } catch (e: Exception) {
            Log.e("PrayerAlarmScheduler", "Error cancelling alarm for ${setting.displayName}", e)
        }
    }

    private fun setAlarm(
        context: Context,
        alarmManager: AlarmManager,
        setting: PrayerNotificationEntity,
        triggerTimeMillis: Long
    ) {
        val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
            action = ACTION_PRAYER_NOTIFICATION
            putExtra(EXTRA_PRAYER_KEY, setting.prayerKey)
            putExtra(EXTRA_DISPLAY_NAME, setting.displayName)
            putExtra(EXTRA_OFFSET_MINUTES, setting.offsetMinutes)
            putExtra(EXTRA_SOUND_ENABLED, setting.soundEnabled)
            putExtra(EXTRA_VIBRATION_ENABLED, setting.vibrationEnabled)
            putExtra(EXTRA_TRIGGER_TIME, triggerTimeMillis)
        }

        val requestCode = Math.abs(setting.prayerKey.hashCode())
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        try {
            // En güvenilir alarm yöntemi (Doze/App Standby kısıtlamalarını aşar)
            val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTimeMillis, pendingIntent)
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
            Log.d("PrayerAlarmScheduler", "Scheduled AlarmClock for ${setting.displayName} at $triggerTimeMillis")
        } catch (e: Exception) {
            Log.e("PrayerAlarmScheduler", "Failed to set AlarmClock, falling back to setExactAndAllowWhileIdle", e)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTimeMillis,
                            pendingIntent
                        )
                    } else {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTimeMillis,
                            pendingIntent
                        )
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTimeMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerTimeMillis,
                        pendingIntent
                    )
                }
            } catch (ex: Exception) {
                Log.e("PrayerAlarmScheduler", "Fallback alarm failed", ex)
            }
        }
    }

    private fun computeNextTriggerTime(
        setting: PrayerNotificationEntity,
        todayTimes: PrayerTimesData,
        tomorrowTimes: PrayerTimesData,
        nowMillis: Long
    ): Long {
        // Cuma uyarısı: Sadece Cuma günü hedeflenir
        if (setting.prayerKey == "FRIDAY_KAHF") {
            val nowCal = Calendar.getInstance()
            val fridayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 11)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            var daysDiff = (Calendar.FRIDAY - nowCal.get(Calendar.DAY_OF_WEEK) + 7) % 7
            val targetToday = fridayCal.timeInMillis - (setting.offsetMinutes * 60 * 1000L)
            if (daysDiff == 0 && targetToday <= nowMillis + 5000) {
                daysDiff = 7
            }
            fridayCal.add(Calendar.DAY_OF_YEAR, daysDiff)
            return fridayCal.timeInMillis - (setting.offsetMinutes * 60 * 1000L)
        }

        // Sünnet Oruç Tavsiyesi: Pazar akşamı (Pzt orucu için) veya Çarşamba akşamı (Perşembe orucu için) saat 20:30
        if (setting.prayerKey == "FASTING_SUNNAH") {
            val nowCal = Calendar.getInstance()
            val dayOfWeek = nowCal.get(Calendar.DAY_OF_WEEK)

            val candidateSunday = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 20)
                set(Calendar.MINUTE, 30)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                var diff = (Calendar.SUNDAY - dayOfWeek + 7) % 7
                if (diff == 0 && timeInMillis <= nowMillis + 5000) diff = 7
                add(Calendar.DAY_OF_YEAR, diff)
            }
            val candidateWednesday = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 20)
                set(Calendar.MINUTE, 30)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                var diff = (Calendar.WEDNESDAY - dayOfWeek + 7) % 7
                if (diff == 0 && timeInMillis <= nowMillis + 5000) diff = 7
                add(Calendar.DAY_OF_YEAR, diff)
            }
            return if (candidateSunday.timeInMillis < candidateWednesday.timeInMillis) {
                candidateSunday.timeInMillis
            } else {
                candidateWednesday.timeInMillis
            }
        }

        val timeStringToday = getTimeStringForKey(setting.prayerKey, todayTimes)
        val timeStringTomorrow = getTimeStringForKey(setting.prayerKey, tomorrowTimes)

        val todayMillis = parseTimeStringToMillis(timeStringToday, isTomorrow = false) - (setting.offsetMinutes * 60 * 1000L)
        if (todayMillis > nowMillis + 5000) {
            return todayMillis
        }

        return parseTimeStringToMillis(timeStringTomorrow, isTomorrow = true) - (setting.offsetMinutes * 60 * 1000L)
    }

    private fun getTimeStringForKey(key: String, times: PrayerTimesData): String {
        val upperKey = key.uppercase().trim()
        return when {
            upperKey in listOf("FAJR", "IMSAK", "SABAH") -> times.fajr
            upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") -> times.fajr // İmsak / Sahur
            upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> times.sunrise
            upperKey in listOf("DUHA", "KUSLUK") -> addMinutesToTime(times.sunrise, 45) // Kuşluk: Güneşten 45 dk sonra
            upperKey in listOf("DHUHR", "OGLE") -> times.dhuhr
            upperKey in listOf("ASR", "IKINDI") -> times.asr
            upperKey in listOf("MAGHRIB", "AKSAM", "IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") -> times.maghrib // İftar: Akşam ezanı vakti!
            upperKey in listOf("AWWABIN", "EVVABIN") -> addMinutesToTime(times.maghrib, 15) // Evvabin: Akşam namazından 15 dk sonra
            upperKey in listOf("ISHA", "YATSI") -> times.isha
            upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> times.tahajjud
            upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "11:00"
            upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "20:30" // Akşam hatırlatması
            upperKey in listOf("MORNING_DHIKR") -> addMinutesToTime(times.sunrise, 20)
            upperKey in listOf("EVENING_DHIKR") -> addMinutesToTime(times.maghrib, 30)
            upperKey in listOf("NIGHT_MULK") -> "22:30"
            upperKey.contains("IFTAR") || upperKey.contains("AKSAM") || upperKey.contains("MAGHRIB") -> times.maghrib
            upperKey.contains("SAHUR") || upperKey.contains("IMSAK") || upperKey.contains("FAJR") -> times.fajr
            upperKey.contains("ASR") || upperKey.contains("IKINDI") -> times.asr
            upperKey.contains("ISHA") || upperKey.contains("YATSI") -> times.isha
            upperKey.contains("DHUHR") || upperKey.contains("OGLE") -> times.dhuhr
            else -> times.maghrib
        }
    }

    private fun parseTimeStringToMillis(timeStr: String, isTomorrow: Boolean): Long {
        val parts = timeStr.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 12
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

        val cal = Calendar.getInstance().apply {
            if (isTomorrow) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun addMinutesToTime(timeStr: String, minutesToAdd: Int): String {
        val parts = timeStr.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 12
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0

        val totalMinutes = (h * 60 + m + minutesToAdd + 1440) % 1440
        val finalH = totalMinutes / 60
        val finalM = totalMinutes % 60
        return String.format("%02d:%02d", finalH, finalM)
    }
}
