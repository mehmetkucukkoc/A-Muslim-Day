import re

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'r') as f:
    content = f.read()

import_str = """
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
"""

if "kotlinx.coroutines.launch" not in content:
    content = content.replace("import kotlinx.coroutines.flow.update", "import kotlinx.coroutines.flow.update\n" + import_str)

# In init block, fetch exact
init_replacement = """
        android.util.Log.i("AppStartup", "WorshipViewModel: After getPrayerTimes")
        _uiState.update {
            it.copy(
                selectedDateFormatted = formatDisplayDate(Date(), savedLang),
                selectedCity = savedCity,
                prayerTimes = initialPrayerTimes,
                hijriInfo = initialHijri,
                isRamadanModeEnabled = initialHijri.isRamadan,
                userProfile = it.userProfile.copy(language = savedLang)
            )
        }
        fetchExactTimes(savedCity)
"""

if "fetchExactTimes(savedCity)" not in content:
    content = re.sub(
        r'android\.util\.Log\.i\("AppStartup", "WorshipViewModel: After getPrayerTimes"\)[\s\S]*?userProfile = it\.userProfile\.copy\(language = savedLang\)\n\s*\)\n\s*\}',
        init_replacement,
        content
    )

fetch_func = """
    private fun fetchExactTimes(city: CityLocation) {
        viewModelScope.launch {
            val exactTimes = repository.getExactPrayerTimes(city)
            if (exactTimes != null) {
                _uiState.update { it.copy(prayerTimes = exactTimes) }
            }
        }
    }
"""

if "fun fetchExactTimes" not in content:
    content = content.replace("    fun fetchCurrentLocation(context: Context) {", fetch_func + "\n    fun fetchCurrentLocation(context: Context) {")

# Also in updateSelectedCity
city_update_pattern = r'fun updateSelectedCity\(city: CityLocation\) \{[\s\S]*?val updatedTimes = repository\.getPrayerTimes\(city\)[\s\S]*?\}'
city_update_replacement = """fun updateSelectedCity(city: CityLocation) {
        val updatedTimes = repository.getPrayerTimes(city)
        _uiState.update { 
            it.copy(
                selectedCity = city,
                prayerTimes = updatedTimes
            ) 
        }
        fetchExactTimes(city)
    }"""
content = re.sub(city_update_pattern, city_update_replacement, content)

# In onLocationResult
loc_update_pattern = r'val updatedTimes = repository\.getPrayerTimes\(city\)[\s\S]*?_uiState\.update \{[\s\S]*?it\.copy\([\s\S]*?selectedCity = city,[\s\S]*?prayerTimes = updatedTimes[\s\S]*?\)[\s\S]*?\}'
loc_update_replacement = """val updatedTimes = repository.getPrayerTimes(city)
                _uiState.update { 
                    it.copy(
                        selectedCity = city,
                        prayerTimes = updatedTimes
                    ) 
                }
                fetchExactTimes(city)"""
# actually let's just do a simpler replace for onLocationResult
content = content.replace("val updatedTimes = repository.getPrayerTimes(city)", "val updatedTimes = repository.getPrayerTimes(city)\n                fetchExactTimes(city)")


with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'w') as f:
    f.write(content)
