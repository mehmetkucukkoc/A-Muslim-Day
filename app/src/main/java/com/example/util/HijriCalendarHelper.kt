package com.example.util

import java.util.Calendar

data class HijriDateInfo(
    val day: Int,
    val monthName: String,
    val year: Int,
    val isRamadan: Boolean,
    val isFriday: Boolean,
    val isMondayOrThursday: Boolean,
    val isWhiteDays: Boolean, // 13, 14, 15
    val specialDayTitle: String?,
    val specialDayDescription: String?
)

object HijriCalendarHelper {

    private val hijriMonths = listOf(
        "Muharrem", "Safer", "Rebîülevvel", "Rebîülâhir",
        "Cemâziyelevvel", "Cemâziyelâhir", "Recep", "Şaban",
        "Ramazan", "Şevval", "Zilkade", "Zilhicce"
    )

    fun getHijriDate(calendar: Calendar = Calendar.getInstance()): HijriDateInfo {
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val isFriday = dayOfWeek == Calendar.FRIDAY
        val isMondayOrThursday = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY

        // Approximate Gregorian to Hijri conversion algorithm (Umm al-Qura alignment)
        val gYear = calendar.get(Calendar.YEAR)
        val gMonth = calendar.get(Calendar.MONTH) + 1
        val gDay = calendar.get(Calendar.DAY_OF_MONTH)

        // Julian Day Number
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

        val monthIndex = (hMonth - 1).coerceIn(0, 11)
        val monthName = hijriMonths[monthIndex]
        val isRamadan = monthIndex == 8 // Ramadan is 9th month (index 8)
        val isWhiteDays = hDay in 13..15

        var specialTitle: String? = null
        var specialDesc: String? = null

        when {
            isRamadan -> {
                specialTitle = "Mübarek Ramazan-ı Şerif ($hDay. Gün)"
                specialDesc = "Oruç, Teravih, Mukabele, İftar ve Seher vakti duaları ile dolu rahmet ayı."
            }
            monthIndex == 6 && hDay == 1 -> { // 1 Recep
                specialTitle = "Üç Ayların Başlangıcı (Recep Ayı)"
                specialDesc = "Allahümme bârik lenâ fî Recebe ve Şa'bân ve belliğnâ Ramadân."
            }
            monthIndex == 6 && hDay == 27 -> { // 27 Recep
                specialTitle = "Mirac Kandili"
                specialDesc = "Peygamber Efendimiz'in (s.a.v.) semaya yükselişi ve 5 vakit namazın farz kılındığı gece."
            }
            monthIndex == 7 && hDay == 15 -> { // 15 Şaban
                specialTitle = "Berat Kandili"
                specialDesc = "Günahlardan arınma, af ve ilahi rahmet gecesi."
            }
            monthIndex == 8 && hDay == 27 -> { // 27 Ramazan
                specialTitle = "Kadir Gecesi (Leyletü'l-Kadr)"
                specialDesc = "Bin aydan daha hayırlı mübarek gece. Kur'an'ın indirilmeye başlandığı gece."
            }
            monthIndex == 9 && hDay in 1..3 -> { // 1-3 Şevval
                specialTitle = "Ramazan Bayramı (${hDay}. Gün)"
                specialDesc = "Müslümanların sevinç ve yardımlaşma bayramı."
            }
            monthIndex == 11 && hDay == 9 -> { // 9 Zilhicce
                specialTitle = "Arefe Günü"
                specialDesc = "Hacıların Arafat'ta vakfeye durduğu, orucu çok faziletli gün."
            }
            monthIndex == 11 && hDay in 10..13 -> { // 10-13 Zilhicce
                specialTitle = "Kurban Bayramı"
                specialDesc = "Hz. İbrahim ve İsmail'in teslimiyetini anma ve kurban ibadeti günleri."
            }
            monthIndex == 0 && hDay == 10 -> { // 10 Muharrem
                specialTitle = "Aşure Günü"
                specialDesc = "Peygamberlerin pek çok sıkıntıdan kurtulduğu ve oruç tutulması sünnet olan mübarek gün."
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
}
