import re

with open('app/src/main/java/com/example/util/HijriCalendarHelper.kt', 'r') as f:
    content = f.read()

replacement = """package com.example.util

import java.util.Calendar
import java.util.Date

data class HijriDateInfo(
    val day: Int,
    val monthName: String,
    val year: Int,
    val isRamadan: Boolean,
    val isFriday: Boolean,
    val isMondayOrThursday: Boolean,
    val isWhiteDays: Boolean,
    val specialDayTitle: String?,
    val specialDayDescription: String?
)

object HijriCalendarHelper {
    private val hijriMonths = listOf(
        "Muharrem", "Safer", "Rebîülevvel", "Rebîülâhir",
        "Cemâziyelevvel", "Cemâziyelâhir", "Recep", "Şaban",
        "Ramazan", "Şevval", "Zilkade", "Zilhicce"
    )

    private data class HijriRaw(val hYear: Int, val hMonth: Int, val hDay: Int, val isThursday: Boolean)

    private fun getHijriRaw(calendar: Calendar): HijriRaw {
        val gYear = calendar.get(Calendar.YEAR)
        val gMonth = calendar.get(Calendar.MONTH) + 1
        val gDay = calendar.get(Calendar.DAY_OF_MONTH)
        val isThursday = calendar.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY

        var a = (14 - gMonth) / 12
        var y = gYear + 4800 - a
        var m = gMonth + 12 * a - 3
        val jdn = gDay + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        val l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        val l1 = l - 10631 * n + 354
        val j = ((10985 - l1) / 5316) * ((50 * l1) / 17719) + (l1 / 5670) * ((43 * l1) / 15238)
        val l2 = l1 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hMonth = (24 * l2) / 709
        val hDay = l2 - (709 * hMonth) / 24
        val hYear = 30 * n + j - 30
        
        return HijriRaw(hYear, hMonth, hDay, isThursday)
    }

    fun getHijriDate(calendar: Calendar = Calendar.getInstance()): HijriDateInfo {
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val isFriday = dayOfWeek == Calendar.FRIDAY
        val isMondayOrThursday = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
        
        val rawToday = getHijriRaw(calendar)
        
        val tomorrowCal = Calendar.getInstance().apply { 
            time = calendar.time
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val rawTomorrow = getHijriRaw(tomorrowCal)

        val monthIndex = (rawToday.hMonth - 1).coerceIn(0, 11)
        val monthName = hijriMonths[monthIndex]
        val hDay = rawToday.hDay
        val hYear = rawToday.hYear

        val isRamadan = monthIndex == 8
        val isWhiteDays = hDay in 13..15

        var specialTitle: String? = null
        var specialDesc: String? = null

        // Diyanet takvimine göre kandiller, ilgili gecenin bir önceki gününün gündüzünde (akşamında idrak edildiği için) gösterilir.
        when {
            monthIndex == 0 && hDay == 1 -> {
                specialTitle = "Hicri Yılbaşı"
                specialDesc = "Yeni Hicri yılınız mübarek olsun."
            }
            monthIndex == 0 && hDay == 10 -> {
                specialTitle = "Aşure Günü"
                specialDesc = "Peygamberlerin pek çok sıkıntıdan kurtulduğu mübarek gün."
            }
            monthIndex == 2 && hDay == 11 -> { // 12'ye bağlayan gece
                specialTitle = "Mevlid Kandili"
                specialDesc = "Peygamber Efendimiz (s.a.v.)'in dünyayı şereflendirdiği kutlu gece."
            }
            monthIndex == 6 && hDay == 1 -> {
                specialTitle = "Üç Ayların Başlangıcı"
                specialDesc = "Rahmet ve bereket iklimi mübarek üç aylar başladı."
            }
            monthIndex == 6 && rawToday.isThursday && hDay <= 7 -> { // Recep ayının ilk Perşembesi (Cuma gecesi)
                specialTitle = "Regaib Kandili"
                specialDesc = "Üç ayların ilk kandili, rahmet ve mağfiret gecesi."
            }
            monthIndex == 6 && hDay == 26 -> { // 27'ye bağlayan gece
                specialTitle = "Mirac Kandili"
                specialDesc = "Peygamber Efendimiz'in (s.a.v.) semaya yükselişi ve namazın farz kılındığı gece."
            }
            monthIndex == 7 && hDay == 14 -> { // 15'e bağlayan gece
                specialTitle = "Berat Kandili"
                specialDesc = "Günahlardan arınma, af ve ilahi rahmet gecesi."
            }
            monthIndex == 8 && hDay == 1 -> {
                specialTitle = "Ramazan-ı Şerif Başlangıcı"
                specialDesc = "On bir ayın sultanı, oruç ve rahmet ayı başladı."
            }
            isRamadan && hDay != 1 && rawTomorrow.hMonth == 10 && rawTomorrow.hDay == 1 -> {
                // Eğer yarın Şevval ayının 1'iyse bugün Ramazan Bayramı Arefesidir
                specialTitle = "Ramazan Bayramı Arefesi"
                specialDesc = "Ramazan'ın son günü, bayram heyecanı ve arefe duaları."
            }
            isRamadan && hDay != 1 && !(rawTomorrow.hMonth == 10 && rawTomorrow.hDay == 1) -> {
                if (hDay == 26) {
                    specialTitle = "Kadir Gecesi"
                    specialDesc = "Bin aydan daha hayırlı mübarek gece. Kur'an'ın indirilmeye başlandığı gece."
                } else {
                    specialTitle = "Mübarek Ramazan-ı Şerif ($hDay. Gün)"
                    specialDesc = "Oruç, Teravih, Mukabele, İftar ve Seher vakti duaları ile dolu rahmet ayı."
                }
            }
            monthIndex == 9 && hDay in 1..3 -> {
                specialTitle = "Ramazan Bayramı (${hDay}. Gün)"
                specialDesc = "Müslümanların sevinç ve yardımlaşma bayramı."
            }
            monthIndex == 11 && hDay == 9 -> {
                specialTitle = "Kurban Bayramı Arefesi"
                specialDesc = "Hacıların Arafat'ta vakfeye durduğu, arefe orucunun çok faziletli olduğu gün."
            }
            monthIndex == 11 && hDay in 10..13 -> {
                val bDay = hDay - 9
                specialTitle = "Kurban Bayramı (${bDay}. Gün)"
                specialDesc = "Hz. İbrahim ve İsmail'in teslimiyetini anma ve kurban ibadeti günleri."
            }
            isWhiteDays -> {
                specialTitle = "Eyyâm-ı Bîz (Aydınlık Günler) - $hDay. Gün"
                specialDesc = "Her hicri ayın 13, 14 ve 15. günlerinde nafile oruç tutmak sünnettir."
            }
        }

        return HijriDateInfo(
            day = hDay,
            monthName = monthName,
            year = hYear,
            isRamadan = isRamadan,
            isFriday = isFriday,
            isMondayOrThursday = isMondayOrThursday,
            isWhiteDays = isWhiteDays,
            specialDayTitle = specialTitle,
            specialDayDescription = specialDesc
        )
    }

    data class UpcomingSpecialDay(
        val title: String,
        val description: String,
        val gregorianDate: Date,
        val remainingDays: Int
    )

    fun getUpcomingSpecialDays(count: Int = 15): List<UpcomingSpecialDay> {
        val list = mutableListOf<UpcomingSpecialDay>()
        val calendar = Calendar.getInstance()
        
        for (i in 0..365) {
            val testCal = Calendar.getInstance()
            testCal.add(Calendar.DAY_OF_YEAR, i)
            val info = getHijriDate(testCal)
            
            if (info.specialDayTitle != null && 
                !info.specialDayTitle.contains("Gün)") && 
                !info.specialDayTitle.contains("Eyyâm-ı")) {
                
                // Remove the " (X. Gün)" or similar from the title for deduplication
                var cleanTitle = info.specialDayTitle
                if (cleanTitle.contains("Bayramı (")) {
                    cleanTitle = cleanTitle.substringBefore(" (")
                }
                
                if (list.none { it.title == cleanTitle }) {
                    list.add(
                        UpcomingSpecialDay(
                            title = cleanTitle,
                            description = info.specialDayDescription ?: "",
                            gregorianDate = testCal.time,
                            remainingDays = i
                        )
                    )
                }
            }
        }
        return list.take(count)
    }
}"""

with open('app/src/main/java/com/example/util/HijriCalendarHelper.kt', 'w') as f:
    f.write(replacement)
