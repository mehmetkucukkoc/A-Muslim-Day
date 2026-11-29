import re

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'r') as f:
    content = f.read()

new_fetch = """    private fun fetchExactTimes(city: CityLocation) {
        viewModelScope.launch {
            val exactTimes = repository.getExactPrayerTimes(city)
            if (exactTimes != null) {
                PrayerAlarmScheduler.saveExactTimes(getApplication(), exactTimes)
                _uiState.update { it.copy(prayerTimes = exactTimes) }
                PrayerAlarmScheduler.scheduleNextPrayerAlarm(getApplication(), exactTimes, city)
            }
        }
    }"""

content = re.sub(r'private fun fetchExactTimes\(city: CityLocation\) \{[\s\S]*?\}[\s\S]*?\}', new_fetch, content, count=1)

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'w') as f:
    f.write(content)
