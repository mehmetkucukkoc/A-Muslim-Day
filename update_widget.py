import re

with open('app/src/main/java/com/example/widget/PrayerTimesWidgetProvider.kt', 'r') as f:
    content = f.read()

replacement = """
                val city = PrayerAlarmScheduler.getSavedCity(context)
                val cachedTimes = PrayerAlarmScheduler.getCachedExactTimes(context, now)
                val times = cachedTimes ?: PrayerTimesCalculator.calculateTimes(city, now)
"""

content = re.sub(
    r'val city = PrayerTimesCalculator\.defaultCities\.first\(\)\s*val times = PrayerTimesCalculator\.calculateTimes\(city, now\)',
    replacement,
    content
)
# Wait, let's check what the actual code is
