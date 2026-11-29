sed -i '429i\
\
    const val KEY_KAZA_REMINDER = "KAZA_REMINDER"\
    const val KEY_FASTING_DEBT_REMINDER = "FASTING_DEBT_REMINDER"\
\
    private fun scheduleKazaReminder(context: Context, alarmManager: AlarmManager, now: Long) {\
        val cal = Calendar.getInstance().apply {\
            set(Calendar.HOUR_OF_DAY, 13)\
            set(Calendar.MINUTE, 0)\
            set(Calendar.SECOND, 0)\
            set(Calendar.MILLISECOND, 0)\
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)\
        }\
        setDirectAlarm(context, alarmManager, KEY_KAZA_REMINDER, cal.timeInMillis)\
    }\
\
    private fun cancelKazaReminder(context: Context, alarmManager: AlarmManager) {\
        cancelDirectAlarm(context, alarmManager, KEY_KAZA_REMINDER)\
    }\
\
    private fun scheduleFastingReminder(context: Context, alarmManager: AlarmManager, now: Long) {\
        val calSun = Calendar.getInstance().apply {\
            set(Calendar.HOUR_OF_DAY, 20)\
            set(Calendar.MINUTE, 0)\
            set(Calendar.SECOND, 0)\
            set(Calendar.MILLISECOND, 0)\
            set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)\
            if (timeInMillis <= now) add(Calendar.WEEK_OF_YEAR, 1)\
        }\
        val calWed = Calendar.getInstance().apply {\
            set(Calendar.HOUR_OF_DAY, 20)\
            set(Calendar.MINUTE, 0)\
            set(Calendar.SECOND, 0)\
            set(Calendar.MILLISECOND, 0)\
            set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY)\
            if (timeInMillis <= now) add(Calendar.WEEK_OF_YEAR, 1)\
        }\
        val nextTrigger = minOf(calSun.timeInMillis, calWed.timeInMillis)\
        setDirectAlarm(context, alarmManager, KEY_FASTING_DEBT_REMINDER, nextTrigger)\
    }\
\
    private fun cancelFastingReminder(context: Context, alarmManager: AlarmManager) {\
        cancelDirectAlarm(context, alarmManager, KEY_FASTING_DEBT_REMINDER)\
    }\
\
    private fun setDirectAlarm(context: Context, alarmManager: AlarmManager, key: String, triggerTime: Long) {\
        val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {\
            action = ACTION_PRAYER_NOTIFICATION\
            putExtra(EXTRA_PRAYER_KEY, key)\
            putExtra(EXTRA_OFFSET_MINUTES, 0)\
            putExtra(EXTRA_SOUND_ENABLED, true)\
            putExtra(EXTRA_VIBRATION_ENABLED, true)\
            putExtra(EXTRA_TRIGGER_TIME, triggerTime)\
            putExtra(EXTRA_DISPLAY_NAME, if (key == KEY_KAZA_REMINDER) "Kaza Hatırlatıcısı" else "Oruç Kazası Hatırlatıcısı")\
        }\
        val pendingIntent = PendingIntent.getBroadcast(context, Math.abs(key.hashCode()), intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)\
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) return\
        try {\
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)\
        } catch (e: SecurityException) {\
            Log.e("PrayerAlarmScheduler", "Exact alarm permission missing", e)\
        }\
    }\
\
    private fun cancelDirectAlarm(context: Context, alarmManager: AlarmManager, key: String) {\
        val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {\
            action = ACTION_PRAYER_NOTIFICATION\
            putExtra(EXTRA_PRAYER_KEY, key)\
        }\
        val pendingIntent = PendingIntent.getBroadcast(context, Math.abs(key.hashCode()), intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE)\
        if (pendingIntent != null) {\
            alarmManager.cancel(pendingIntent)\
            pendingIntent.cancel()\
        }\
    }' app/src/main/java/com/example/util/PrayerAlarmScheduler.kt
