import re

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'r') as f:
    content = f.read()

new_func = """    private fun updatePrayerTimes() {
        val currentState = _uiState.value
        val p = currentState.prayerTimes
        val updatedTimes = com.example.util.PrayerTimesCalculator.calculateTimesFromStrings(
            p.fajr, p.sunrise, p.dhuhr, p.asr, p.maghrib, p.isha
        )
        _uiState.update { it.copy(prayerTimes = updatedTimes) }
    }"""

content = re.sub(r'private fun updatePrayerTimes\(\) \{[\s\S]*?\}', new_func, content, count=1)

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'w') as f:
    f.write(content)
