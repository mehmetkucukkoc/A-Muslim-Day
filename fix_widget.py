import re

with open('app/src/main/java/com/example/widget/PrayerTimesWidgetProvider.kt', 'r') as f:
    content = f.read()

content = content.replace("import com.example.util.PrayerTimesCalculator", "import com.example.util.PrayerTimesCalculator\nimport com.example.util.PrayerAlarmScheduler")

replacement = """
                val city = PrayerAlarmScheduler.getSavedCity(context)
                val times = PrayerAlarmScheduler.getCachedExactTimes(context, now) ?: PrayerTimesCalculator.calculateTimes(city, now)
"""

content = re.sub(
    r'val city = [\s\S]*?\n\s*val times = PrayerTimesCalculator\.calculateTimes\(city, now\)',
    replacement,
    content
)

with open('app/src/main/java/com/example/widget/PrayerTimesWidgetProvider.kt', 'w') as f:
    f.write(content)
