package com.example.core.hijri

import android.icu.util.IslamicCalendar
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class HijriDate(val year: Int, val month: Int, val day: Int) {
    val monthName: String get() = HijriCalendar.MONTHS[(month - 1).coerceIn(0, 11)]
    override fun toString(): String = "$day $monthName $year"
}

/**
 * Hijri dates from the Umm al-Qura tables shipped with Android (android.icu), shifted by the
 * user's adjustment so the app can follow a local announcement (for example Diyanet in Türkiye).
 * The Hijri day used here is the daytime date; the coming night belongs to the next Hijri day.
 */
object HijriCalendar {

    val MONTHS = listOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani", "Jumada al-Ula",
        "Jumada al-Akhirah", "Rajab", "Sha'ban", "Ramadan", "Shawwal",
        "Dhu al-Qa'dah", "Dhu al-Hijjah"
    )

    private fun newCalendar(): IslamicCalendar {
        val cal = IslamicCalendar()
        cal.calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
        return cal
    }

    fun fromGregorian(date: LocalDate, adjustDays: Int = 0): HijriDate {
        val shifted = date.plusDays(adjustDays.toLong())
        val millis = shifted.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val cal = newCalendar()
        cal.timeInMillis = millis
        return HijriDate(
            year = cal.get(IslamicCalendar.YEAR),
            month = cal.get(IslamicCalendar.MONTH) + 1,
            day = cal.get(IslamicCalendar.DAY_OF_MONTH)
        )
    }

    /** Gregorian date of a Hijri date, honouring the same adjustment. */
    fun toGregorian(hijri: HijriDate, adjustDays: Int = 0): LocalDate {
        val cal = newCalendar()
        cal.clear()
        cal.set(hijri.year, hijri.month - 1, hijri.day, 12, 0, 0)
        val date = Instant.ofEpochMilli(cal.timeInMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.minusDays(adjustDays.toLong())
    }

    /** Every day of a Hijri month with its Gregorian date. */
    fun monthDays(year: Int, month: Int, adjustDays: Int = 0): List<Pair<HijriDate, LocalDate>> {
        val first = toGregorian(HijriDate(year, month, 1), adjustDays)
        val result = mutableListOf<Pair<HijriDate, LocalDate>>()
        var date = first
        while (true) {
            val h = fromGregorian(date, adjustDays)
            if (h.month != month) break
            result.add(h to date)
            date = date.plusDays(1)
            if (result.size > 31) break
        }
        return result
    }
}

/** What kind of period the day belongs to. Drives the colour and header of the Today screen. */
enum class DayMode {
    NORMAL, SACRED_MONTHS, RAMADAN, LAST_TEN_NIGHTS, EID_AL_FITR, DHUL_HIJJAH_TEN, ARAFAH, EID_AL_ADHA, ASHURA
}

enum class HolyNight { MAWLID, RAGHAIB, MIRAJ, BARAAH, QADR }

object SacredCalendar {

    /** Days on which fasting is prohibited (tahrimi makruh in the Hanafi school). */
    fun isForbiddenFast(h: HijriDate): Boolean =
        (h.month == 10 && h.day == 1) || (h.month == 12 && h.day in 10..13)

    fun isWhiteDay(h: HijriDate): Boolean = h.day in 13..15 && !isForbiddenFast(h) && h.month != 9

    fun mode(h: HijriDate): DayMode = when {
        h.month == 9 && h.day >= 21 -> DayMode.LAST_TEN_NIGHTS
        h.month == 9 -> DayMode.RAMADAN
        h.month == 10 && h.day == 1 -> DayMode.EID_AL_FITR
        h.month == 12 && h.day == 9 -> DayMode.ARAFAH
        h.month == 12 && h.day in 10..13 -> DayMode.EID_AL_ADHA
        h.month == 12 && h.day <= 8 -> DayMode.DHUL_HIJJAH_TEN
        h.month == 1 && h.day in 9..11 -> DayMode.ASHURA
        h.month == 7 || h.month == 8 -> DayMode.SACRED_MONTHS
        else -> DayMode.NORMAL
    }

    /**
     * The holy night that begins on the evening of a Gregorian date, if any. [tomorrowHijri] is the
     * Hijri date of the following day and [tomorrowWeekday] its weekday.
     */
    fun holyNightBefore(tomorrowHijri: HijriDate, tomorrowWeekday: DayOfWeek): HolyNight? = when {
        tomorrowHijri.month == 3 && tomorrowHijri.day == 12 -> HolyNight.MAWLID
        tomorrowHijri.month == 7 && tomorrowHijri.day in 1..7 && tomorrowWeekday == DayOfWeek.FRIDAY -> HolyNight.RAGHAIB
        tomorrowHijri.month == 7 && tomorrowHijri.day == 27 -> HolyNight.MIRAJ
        tomorrowHijri.month == 8 && tomorrowHijri.day == 15 -> HolyNight.BARAAH
        tomorrowHijri.month == 9 && tomorrowHijri.day == 27 -> HolyNight.QADR
        else -> null
    }
}
