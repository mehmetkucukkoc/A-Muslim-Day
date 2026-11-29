package com.example.util

import java.util.Calendar
import kotlin.math.*

data class CityLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffset: Double = 3.0, // Turkey standard time (UTC+3)
    val neighborhood: String? = null,
    val district: String? = null,
    val province: String? = null,
    val countryCode: String? = null
)

data class PrayerTimesData(
    val fajr: String,      // İmsak / Sabah
    val sunrise: String,   // Güneş
    val dhuhr: String,     // Öğle
    val asr: String,       // İkindi
    val maghrib: String,   // Akşam (İftar)
    val isha: String,      // Yatsı
    val tahajjud: String,  // Gece son 3'te 1 (Teheccüd / Sahur)
    val nextPrayerName: String,
    val remainingTimeFormatted: String,
    val remainingMinutes: Long,
    val activePrayerIndex: Int // 0..5
)

object PrayerTimesCalculator {

    val defaultCities = listOf(
        CityLocation("İstanbul", 41.0082, 28.9784),
        CityLocation("Ankara", 39.9334, 32.8597),
        CityLocation("İzmir", 38.4237, 27.1428),
        CityLocation("Bursa", 40.1885, 29.0610),
        CityLocation("Antalya", 36.8969, 30.7133),
        CityLocation("Konya", 37.8746, 32.4932),
        CityLocation("Çumra (Konya)", 37.5731, 32.7744, district = "Çumra", province = "Konya"),
        CityLocation("Akşehir (Konya)", 38.3575, 31.4164, district = "Akşehir", province = "Konya"),
        CityLocation("Adana", 37.0000, 35.3213),
        CityLocation("Adıyaman", 37.7648, 38.2786),
        CityLocation("Afyonkarahisar", 38.7507, 30.5567),
        CityLocation("Ağrı", 39.7191, 43.0503),
        CityLocation("Aksaray", 38.3687, 34.0370),
        CityLocation("Amasya", 40.6501, 35.8353),
        CityLocation("Ardahan", 41.1105, 42.7022),
        CityLocation("Artvin", 41.1828, 41.8183),
        CityLocation("Aydın", 37.8560, 27.8416),
        CityLocation("Balıkesir", 39.6484, 27.8826),
        CityLocation("Bartın", 41.6344, 32.3375),
        CityLocation("Batman", 37.8812, 41.1293),
        CityLocation("Bayburt", 40.2552, 40.2249),
        CityLocation("Bilecik", 40.1451, 29.9799),
        CityLocation("Bingöl", 38.8853, 40.4983),
        CityLocation("Bitlis", 38.4006, 42.1095),
        CityLocation("Bolu", 40.7358, 31.6061),
        CityLocation("Burdur", 37.7203, 30.2908),
        CityLocation("Çanakkale", 40.1553, 26.4142),
        CityLocation("Çankırı", 40.6013, 33.6134),
        CityLocation("Çorum", 40.5506, 34.9556),
        CityLocation("Denizli", 37.7765, 29.0864),
        CityLocation("Diyarbakır", 37.9144, 40.2306),
        CityLocation("Düzce", 40.8438, 31.1565),
        CityLocation("Edirne", 41.6771, 26.5557),
        CityLocation("Elazığ", 38.6810, 39.2264),
        CityLocation("Erzincan", 39.7500, 39.5000),
        CityLocation("Erzurum", 39.9043, 41.2678),
        CityLocation("Eskişehir", 39.7767, 30.5206),
        CityLocation("Gaziantep", 37.0662, 37.3833),
        CityLocation("Giresun", 40.9128, 38.3895),
        CityLocation("Gümüşhane", 40.4600, 39.4700),
        CityLocation("Hakkâri", 37.5833, 43.7333),
        CityLocation("Hatay", 36.2023, 36.1606),
        CityLocation("Iğdır", 39.9196, 44.0450),
        CityLocation("Isparta", 37.7648, 30.5566),
        CityLocation("Kahramanmaraş", 37.5858, 36.9371),
        CityLocation("Karabük", 41.2061, 32.6204),
        CityLocation("Karaman", 37.1759, 33.2287),
        CityLocation("Kars", 40.6013, 43.0975),
        CityLocation("Kastamonu", 41.3887, 33.7827),
        CityLocation("Kayseri", 38.7312, 35.4787),
        CityLocation("Kırıkkale", 39.8468, 33.5153),
        CityLocation("Kırklareli", 41.7333, 27.2167),
        CityLocation("Kırşehir", 39.1425, 34.1709),
        CityLocation("Kilis", 36.7184, 37.1212),
        CityLocation("Kocaeli (İzmit)", 40.7654, 29.9408),
        CityLocation("Kütahya", 39.4167, 29.9833),
        CityLocation("Malatya", 38.3552, 38.3095),
        CityLocation("Manisa", 38.6191, 27.4289),
        CityLocation("Mardin", 37.3212, 40.7245),
        CityLocation("Mersin", 36.8121, 34.6415),
        CityLocation("Muğla", 37.2153, 28.3636),
        CityLocation("Muş", 38.7432, 41.5064),
        CityLocation("Nevşehir", 38.6244, 34.7239),
        CityLocation("Niğde", 37.9667, 34.6833),
        CityLocation("Ordu", 40.9839, 37.8764),
        CityLocation("Osmaniye", 37.0742, 36.2467),
        CityLocation("Rize", 41.0201, 40.5234),
        CityLocation("Sakarya", 40.7569, 30.3783),
        CityLocation("Samsun", 41.2867, 36.3300),
        CityLocation("Siirt", 37.9333, 41.9500),
        CityLocation("Sinop", 42.0231, 35.1531),
        CityLocation("Sivas", 39.7477, 37.0179),
        CityLocation("Şanlıurfa", 37.1674, 38.7955),
        CityLocation("Şırnak", 37.5164, 42.4594),
        CityLocation("Tekirdağ", 40.9833, 27.5167),
        CityLocation("Tokat", 40.3167, 36.5500),
        CityLocation("Trabzon", 41.0027, 39.7168),
        CityLocation("Tunceli", 39.1079, 39.5401),
        CityLocation("Uşak", 38.6823, 29.4082),
        CityLocation("Van", 38.4891, 43.4089),
        CityLocation("Yalova", 40.6550, 29.2769),
        CityLocation("Yozgat", 39.8181, 34.8147),
        CityLocation("Zonguldak", 41.4564, 31.7987),
        CityLocation("Mekke-i Mükerreme", 21.4225, 39.8262),
        CityLocation("Medine-i Münevvere", 24.4672, 39.6111),
        CityLocation("Kudüs-i Şerif", 31.7683, 35.2137)
    )

    fun calculateTimes(
        city: CityLocation,
        calendar: Calendar = Calendar.getInstance()
    ): PrayerTimesData {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

        // Standard astronomical prayer calculations (Diyanet parameters: Fajr 18°, Isha 17°)
        val lat = city.latitude
        val lng = city.longitude
        val tz = city.timeZoneOffset

        val d = dayOfYear.toDouble()
        // Approximate Sun's declination and equation of time
        val b = 2 * PI * (d - 81) / 365
        val eot = 9.87 * sin(2 * b) - 7.53 * cos(b) - 1.5 * sin(b) // in minutes
        val declination = 23.45 * sin(2 * PI * (284 + d) / 365) * PI / 180 // radians

        val latRad = lat * PI / 180
        val noon = 12.0 + (tz * 15 - lng) / 15.0 - (eot / 60.0)

        // Sunrise & Sunset angles (about 0.833° refraction & radius)
        val sunsetAngle = 0.833 * PI / 180
        val cosHourAngleSun = (-sin(sunsetAngle) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))
        val clampedCosSun = cosHourAngleSun.coerceIn(-1.0, 1.0)
        val sunHourAngle = acos(clampedCosSun) * 180 / PI / 15.0 // in hours

        val sunriseHour = noon - sunHourAngle
        val sunsetHour = noon + sunHourAngle

        // Fajr (18° below horizon)
        val fajrAngle = 18.0 * PI / 180
        val cosHourAngleFajr = (-sin(fajrAngle) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))
        val fajrHourAngle = acos(cosHourAngleFajr.coerceIn(-1.0, 1.0)) * 180 / PI / 15.0
        val fajrHour = noon - fajrHourAngle

        // Isha (17° below horizon)
        val ishaAngle = 17.0 * PI / 180
        val cosHourAngleIsha = (-sin(ishaAngle) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))
        val ishaHourAngle = acos(cosHourAngleIsha.coerceIn(-1.0, 1.0)) * 180 / PI / 15.0
        val ishaHour = noon + ishaHourAngle

        // Asr (Shafi/Hanafi Standard: Shadow = 1 + shadow at noon)
        val noonAlt = (PI / 2) - abs(latRad - declination)
        val asrAlt = atan(1.0 / (1.0 + tan(PI / 2 - noonAlt)))
        val cosHourAngleAsr = (sin(asrAlt) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))
        val asrHourAngle = acos(cosHourAngleAsr.coerceIn(-1.0, 1.0)) * 180 / PI / 15.0
        val asrHour = noon + asrHourAngle

        // Tahajjud: 1.5 hours before Fajr or 2/3 of night
        val tahajjudHour = (fajrHour - 1.25 + 24) % 24

        val fajrStr = formatHour(fajrHour)
        val sunriseStr = formatHour(sunriseHour)
        val dhuhrStr = formatHour(noon + 0.08) // slightly past solar noon for Dhuhr start
        val asrStr = formatHour(asrHour)
        val maghribStr = formatHour(sunsetHour + 0.05) // Maghrib = Sunset + 3 min
        val ishaStr = formatHour(ishaHour)
        val tahajjudStr = formatHour(tahajjudHour)

        // Calculate next prayer and countdown
        val nowHours = calendar.get(Calendar.HOUR_OF_DAY) + calendar.get(Calendar.MINUTE) / 60.0

        val prayerTimesList = listOf(
            Triple("İmsak", fajrHour, 0),
            Triple("Güneş", sunriseHour, 1),
            Triple("Öğle", noon + 0.08, 2),
            Triple("İkindi", asrHour, 3),
            Triple("Akşam", sunsetHour + 0.05, 4),
            Triple("Yatsı", ishaHour, 5)
        )

        var nextPrayer = prayerTimesList[0]
        var diffHours = 0.0
        var activeIndex = 5 // default to after isha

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
            // Next is tomorrow's Fajr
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

        val h = ((hourDec.toInt() % 24) + 24) % 24
        val m = (((hourDec - hourDec.toInt()) * 60).toInt() % 60 + 60) % 60
        return String.format("%02d:%02d", h, m)
    }
}
