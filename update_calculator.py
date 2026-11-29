import re

with open('app/src/main/java/com/example/util/PrayerTimesCalculator.kt', 'r') as f:
    content = f.read()

new_func = """
    fun calculateTimesFromStrings(
        fajrStr: String,
        sunriseStr: String,
        dhuhrStr: String,
        asrStr: String,
        maghribStr: String,
        ishaStr: String,
        calendar: Calendar = Calendar.getInstance()
    ): PrayerTimesData {
        fun parseHour(str: String): Double {
            val parts = str.split(":")
            if (parts.size == 2) {
                return parts[0].toDouble() + (parts[1].toDouble() / 60.0)
            }
            return 0.0
        }
        
        val fajrHour = parseHour(fajrStr)
        val sunriseHour = parseHour(sunriseStr)
        val dhuhrHour = parseHour(dhuhrStr)
        val asrHour = parseHour(asrStr)
        val maghribHour = parseHour(maghribStr)
        val ishaHour = parseHour(ishaStr)
        
        // Tahajjud: 1.25 hours before Fajr
        val tahajjudHour = (fajrHour - 1.25 + 24) % 24
        val tahajjudStr = formatHour(tahajjudHour)
        
        val nowHours = calendar.get(Calendar.HOUR_OF_DAY) + calendar.get(Calendar.MINUTE) / 60.0
        
        val prayerTimesList = listOf(
            Triple("İmsak", fajrHour, 0),
            Triple("Güneş", sunriseHour, 1),
            Triple("Öğle", dhuhrHour, 2),
            Triple("İkindi", asrHour, 3),
            Triple("Akşam", maghribHour, 4),
            Triple("Yatsı", ishaHour, 5)
        )
        
        var nextPrayer = prayerTimesList[0]
        var diffHours = 0.0
        var activeIndex = 5
        
        for (i in prayerTimesList.indices) {
            val prayer = prayerTimesList[i]
            if (nowHours < prayer.second) {
                nextPrayer = prayer
                diffHours = prayer.second - nowHours
                activeIndex = if (i > 0) i - 1 else 5
                break
            }
        }
        
        if (nowHours >= prayerTimesList.last().second) {
            nextPrayer = prayerTimesList[0]
            diffHours = (24.0 - nowHours) + prayerTimesList[0].second
            activeIndex = 5
        }
        
        val totalMinutes = (diffHours * 60).toLong().coerceAtLeast(0)
        val remH = totalMinutes / 60
        val remM = totalMinutes % 60
        val formattedRemaining = String.format("%02d sa %02d dk", remH, remM)
        
        return PrayerTimesData(
            fajr = fajrStr,
            sunrise = sunriseStr,
            dhuhr = dhuhrStr,
            asr = asrStr,
            maghrib = maghribStr,
            isha = ishaStr,
            tahajjud = tahajjudStr,
            nextPrayerName = nextPrayer.first,
            remainingTimeFormatted = formattedRemaining,
            remainingMinutes = totalMinutes,
            activePrayerIndex = activeIndex
        )
    }

    private fun formatHour(hourDec: Double): String {
"""

if "calculateTimesFromStrings" not in content:
    content = content.replace("    private fun formatHour(hourDec: Double): String {", new_func)

with open('app/src/main/java/com/example/util/PrayerTimesCalculator.kt', 'w') as f:
    f.write(content)
