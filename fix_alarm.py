import re

with open('app/src/main/java/com/example/util/PrayerAlarmScheduler.kt', 'r') as f:
    content = f.read()

replacement = """                val city = getSavedCity(context)
                val todayTimes = getCachedExactTimes(context, Calendar.getInstance()) ?: PrayerTimesCalculator.calculateTimes(city, Calendar.getInstance())
                val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
                val tomorrowTimes = getCachedExactTimes(context, tomorrowCal) ?: PrayerTimesCalculator.calculateTimes(city, tomorrowCal)"""

content = re.sub(
    r'val city = getSavedCity\(context\)[\s\S]*?val tomorrowTimes = PrayerTimesCalculator\.calculateTimes\(city, tomorrowCal\)',
    replacement,
    content
)

with open('app/src/main/java/com/example/util/PrayerAlarmScheduler.kt', 'w') as f:
    f.write(content)

