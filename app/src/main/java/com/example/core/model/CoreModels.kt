package com.example.core.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** The five daily prayers plus sunrise, in the order they occur. */
enum class Prayer { FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA }

/** Ruling level of a reminder; drives notification importance and filtering. */
enum class Level(val rank: Int) {
    FARD(0),
    WAJIB(1),
    SUNNAH_MUAKKADAH(2),
    SUNNAH(3),
    NAFL(4),
    ADAB(5)
}

enum class Madhhab { HANAFI, SHAFII, MALIKI, HANBALI }

enum class Gender { MALE, FEMALE, UNSPECIFIED }

/**
 * How many reminders the user wants.
 * ESSENTIAL: fard and wajib only. STANDARD: + emphasised sunnah, fasts, Friday, holy nights.
 * COMPLETE: + nafl prayers (tahajjud, ishraq, duha, awwabin) and etiquette.
 */
enum class Density(val maxRank: Int) {
    ESSENTIAL(Level.WAJIB.rank),
    STANDARD(Level.SUNNAH.rank),
    COMPLETE(Level.ADAB.rank)
}

/**
 * Prayer time calculation methods. [aladhanId] is the method id used by api.aladhan.com.
 * Angles are used by the offline calculator. When [ishaMinutes] is set, Isha is that many
 * minutes after Maghrib instead of an angle.
 */
enum class CalcMethod(
    val aladhanId: Int,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutes: Int? = null
) {
    MWL(3, 18.0, 17.0),
    ISNA(2, 15.0, 15.0),
    EGYPT(5, 19.5, 17.5),
    UMM_AL_QURA(4, 18.5, 0.0, ishaMinutes = 90),
    KARACHI(1, 18.0, 18.0),
    TURKEY_DIYANET(13, 18.0, 17.0),
    INDONESIA_KEMENAG(20, 20.0, 18.0);

    companion object {
        /** Default method for a country (ISO 3166 alpha-2), falling back to Muslim World League. */
        fun forCountry(countryCode: String?): CalcMethod = when (countryCode?.uppercase()) {
            "TR" -> TURKEY_DIYANET
            "ID" -> INDONESIA_KEMENAG
            "PK", "IN", "BD", "AF" -> KARACHI
            "EG", "SD", "LY" -> EGYPT
            "SA", "YE" -> UMM_AL_QURA
            "US", "CA" -> ISNA
            else -> MWL
        }
    }
}

/** Default school of jurisprudence suggested for a country. The user can always change it. */
fun defaultMadhhabFor(countryCode: String?): Madhhab = when (countryCode?.uppercase()) {
    "ID", "MY", "BN", "SO", "EG", "YE" -> Madhhab.SHAFII
    "MA", "DZ", "TN", "LY", "MR", "NG", "SN", "ML", "NE", "SD" -> Madhhab.MALIKI
    "SA", "QA" -> Madhhab.HANBALI
    else -> Madhhab.HANAFI
}

data class Place(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val zoneId: String = ZoneId.systemDefault().id,
    val countryCode: String? = null
) {
    val zone: ZoneId get() = runCatching { ZoneId.of(zoneId) }.getOrDefault(ZoneId.systemDefault())
}

/** Prayer times for one civil date at one place, in that place's local time. */
data class DayTimes(
    val date: LocalDate,
    val fajr: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime,
    val fromNetwork: Boolean
) {
    fun timeOf(prayer: Prayer): LocalTime = when (prayer) {
        Prayer.FAJR -> fajr
        Prayer.SUNRISE -> sunrise
        Prayer.DHUHR -> dhuhr
        Prayer.ASR -> asr
        Prayer.MAGHRIB -> maghrib
        Prayer.ISHA -> isha
    }

    fun at(prayer: Prayer): LocalDateTime = LocalDateTime.of(date, timeOf(prayer))
}

/** Everything about the user that changes which reminders apply. Stored only on the device. */
data class Profile(
    val place: Place? = null,
    val method: CalcMethod = CalcMethod.MWL,
    val madhhab: Madhhab = Madhhab.HANAFI,
    val gender: Gender = Gender.UNSPECIFIED,
    val density: Density = Density.STANDARD,
    /** Days added to the computed Hijri date to match the local announcement (-2..+2). */
    val hijriAdjust: Int = 0,
    val traveling: Boolean = false,
    /** Menstruation / postnatal bleeding: prayer and fasting reminders pause. */
    val excused: Boolean = false,
    val bedtime: LocalTime = LocalTime.of(22, 30),
    /** Rule ids the user switched off individually. */
    val disabledRules: Set<String> = emptySet(),
    /** Gregorian dates the user said "yes" to a voluntary fast (ISO yyyy-MM-dd). */
    val plannedFasts: Set<String> = emptySet(),
    /** Which calendar leads on the Today screen; the other one is shown small underneath. */
    val calendar: CalendarType = CalendarType.HIJRI
)

enum class CalendarType { HIJRI, GREGORIAN }
