import re

with open('app/src/main/java/com/example/data/repository/WorshipRepository.kt', 'r') as f:
    content = f.read()

import_str = """
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
"""

if "java.net.HttpURLConnection" not in content:
    content = content.replace("import com.example.util.PrayerTimesData", "import com.example.util.PrayerTimesData" + import_str)

suspend_func = """
    suspend fun getExactPrayerTimes(city: CityLocation, calendar: Calendar = Calendar.getInstance()): PrayerTimesData? {
        return withContext(Dispatchers.IO) {
            try {
                val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.US)
                val dateStr = sdf.format(calendar.time)
                val urlString = "https://api.aladhan.com/v1/timings/\$dateStr?latitude=\${city.latitude}&longitude=\${city.longitude}&method=13"
                
                val url = URL(urlString)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                
                if (conn.responseCode == 200) {
                    val response = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(response)
                    val data = json.getJSONObject("data")
                    val timings = data.getJSONObject("timings")
                    
                    val fajr = timings.getString("Fajr")
                    val sunrise = timings.getString("Sunrise")
                    val dhuhr = timings.getString("Dhuhr")
                    val asr = timings.getString("Asr")
                    val maghrib = timings.getString("Maghrib")
                    val isha = timings.getString("Isha")
                    
                    return@withContext PrayerTimesCalculator.calculateTimesFromStrings(
                        fajr, sunrise, dhuhr, asr, maghrib, isha, calendar
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return@withContext null
        }
    }
"""

if "getExactPrayerTimes" not in content:
    content = content.replace("fun getPrayerTimes(", suspend_func + "\n    fun getPrayerTimes(")

with open('app/src/main/java/com/example/data/repository/WorshipRepository.kt', 'w') as f:
    f.write(content)

