import re

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'r') as f:
    content = f.read()

fetch_func = """    private fun fetchExactTimes(city: CityLocation) {
        viewModelScope.launch {
            val exactTimes = repository.getExactPrayerTimes(city)
            if (exactTimes != null) {
                PrayerAlarmScheduler.saveExactTimes(getApplication(), exactTimes)
                _uiState.update { it.copy(prayerTimes = exactTimes) }
                PrayerAlarmScheduler.scheduleNextPrayerAlarm(getApplication(), exactTimes, city)
            }
        }
    }
"""

if "fun fetchExactTimes" not in content:
    content = content.replace("    fun fetchCurrentLocation(", fetch_func + "\n    fun fetchCurrentLocation(")

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'w') as f:
    f.write(content)
