import re

with open('app/src/main/java/com/example/util/PrayerAlarmScheduler.kt', 'r') as f:
    content = f.read()

funcs = """
    fun saveExactTimes(context: Context, times: PrayerTimesData) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("fajr", times.fajr)
            .putString("sunrise", times.sunrise)
            .putString("dhuhr", times.dhuhr)
            .putString("asr", times.asr)
            .putString("maghrib", times.maghrib)
            .putString("isha", times.isha)
            .apply()
    }

    fun getCachedExactTimes(context: Context, calendar: java.util.Calendar = java.util.Calendar.getInstance()): PrayerTimesData? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val fajr = prefs.getString("fajr", null) ?: return null
        val sunrise = prefs.getString("sunrise", null) ?: return null
        val dhuhr = prefs.getString("dhuhr", null) ?: return null
        val asr = prefs.getString("asr", null) ?: return null
        val maghrib = prefs.getString("maghrib", null) ?: return null
        val isha = prefs.getString("isha", null) ?: return null
        
        return PrayerTimesCalculator.calculateTimesFromStrings(
            fajr, sunrise, dhuhr, asr, maghrib, isha, calendar
        )
    }
"""

if "saveExactTimes" not in content:
    content = content.replace("    fun getSavedCity(context: Context): CityLocation {", funcs + "\n    fun getSavedCity(context: Context): CityLocation {")

with open('app/src/main/java/com/example/util/PrayerAlarmScheduler.kt', 'w') as f:
    f.write(content)
