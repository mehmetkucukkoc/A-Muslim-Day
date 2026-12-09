package com.example.core.rules

import androidx.annotation.StringRes
import com.example.R
import com.example.core.hijri.HijriCalendar
import com.example.core.hijri.HijriDate
import com.example.core.hijri.HolyNight
import com.example.core.hijri.SacredCalendar
import com.example.core.model.DayTimes
import com.example.core.model.Gender
import com.example.core.model.Level
import com.example.core.model.Madhhab
import com.example.core.model.Prayer
import com.example.core.model.Profile
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class Kind { PRAYER, FAST, QURAN, DHIKR, NIGHT, EVENT, WARNING }

/** One thing to do (or to know) at one moment of the day. */
data class Reminder(
    val ruleId: String,
    val date: LocalDate,
    val time: LocalDateTime,
    @StringRes val title: Int,
    @StringRes val detail: Int? = null,
    val level: Level,
    val kind: Kind,
    /** Whether a notification is sent; the rest only appear on the Today screen. */
    val notify: Boolean,
    val endTime: LocalDateTime? = null,
    /** Set on reminders that are "tap to plan" fasts for the given date. */
    val fastDate: LocalDate? = null
) {
    val id: String get() = "$ruleId@$date"
}

/** The inputs every rule looks at. */
class DayContext(
    val date: LocalDate,
    val today: DayTimes,
    val tomorrow: DayTimes,
    val yesterday: DayTimes,
    val profile: Profile
) {
    val hijri: HijriDate = HijriCalendar.fromGregorian(date, profile.hijriAdjust)
    val hijriTomorrow: HijriDate = HijriCalendar.fromGregorian(date.plusDays(1), profile.hijriAdjust)
    val weekday: DayOfWeek = date.dayOfWeek
    val tomorrowWeekday: DayOfWeek = date.plusDays(1).dayOfWeek

    val isFriday get() = weekday == DayOfWeek.FRIDAY
    val excused get() = profile.excused
    val traveling get() = profile.traveling
    val male get() = profile.gender == Gender.MALE
    /** Friday prayer and the Eid prayers apply unless the user said she is a woman. */
    val notFemale get() = profile.gender != Gender.FEMALE
    val hanafi get() = profile.madhhab == Madhhab.HANAFI
    val ramadan get() = hijri.month == 9

    /** Fasting today: Ramadan, or a voluntary fast the user planned, never on a prohibited day. */
    val fastingToday: Boolean
        get() = !excused && !SacredCalendar.isForbiddenFast(hijri) &&
            (ramadan || profile.plannedFasts.contains(date.toString()))

    val holyNightTonight: HolyNight? get() = SacredCalendar.holyNightBefore(hijriTomorrow, tomorrowWeekday)

    fun at(prayer: Prayer, minutes: Long = 0): LocalDateTime = today.at(prayer).plusMinutes(minutes)

    /** Start of the last third of the night that ends at today's Fajr. */
    val lastThirdStart: LocalDateTime
        get() {
            val nightStart = yesterday.at(Prayer.MAGHRIB)
            val nightEnd = today.at(Prayer.FAJR)
            val length = Duration.between(nightStart, nightEnd)
            return nightEnd.minus(length.dividedBy(3))
        }
}

/**
 * Builds the list of reminders for one day from the rule catalogue below. Every rule states its
 * ruling level; the user's density setting, mode switches and disabled rules filter the result.
 */
/** The three times of day in which no prayer is performed (kerahat). */
object Kerahat {
    class Window(val id: String, val start: LocalDateTime, val end: LocalDateTime, @StringRes val title: Int, @StringRes val detail: Int)

    private const val MINUTES = 45L

    fun windows(day: DayTimes): List<Window> {
        val sunrise = day.at(Prayer.SUNRISE)
        val dhuhr = day.at(Prayer.DHUHR)
        val maghrib = day.at(Prayer.MAGHRIB)
        return listOf(
            Window("kerahat_sunrise", sunrise, sunrise.plusMinutes(MINUTES), R.string.r_kerahat_sunrise, R.string.r_kerahat_sunrise_d),
            Window("kerahat_zenith", dhuhr.minusMinutes(MINUTES), dhuhr, R.string.r_kerahat_zenith, R.string.r_kerahat_zenith_d),
            Window("kerahat_sunset", maghrib.minusMinutes(MINUTES), maghrib, R.string.r_kerahat_sunset, R.string.r_kerahat_sunset_d)
        )
    }

    /** The kerahat window [now] falls in, if any. */
    fun current(now: LocalDateTime, day: DayTimes): Window? =
        windows(day).firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
}

object DayPlanner {

    /**
     * [forNotifications] = the density setting applies (it decides how much the phone reminds you);
     * the Today list always shows every act of worship of the day.
     */
    fun plan(ctx: DayContext, forNotifications: Boolean = false): List<Reminder> {
        val out = mutableListOf<Reminder>()
        fun add(
            id: String, time: LocalDateTime, @StringRes title: Int, level: Level, kind: Kind,
            notify: Boolean = true, @StringRes detail: Int? = null, end: LocalDateTime? = null,
            fastDate: LocalDate? = null
        ) {
            out += Reminder(id, ctx.date, time, title, detail, level, kind, notify, end, fastDate)
        }

        val h = ctx.hijri
        val ht = ctx.hijriTomorrow
        val prays = !ctx.excused
        val witrLevel = if (ctx.hanafi) Level.WAJIB else Level.SUNNAH_MUAKKADAH

        // ---- Night and dawn ----
        if (prays) add("tahajjud", ctx.lastThirdStart, R.string.r_tahajjud, Level.NAFL, Kind.NIGHT, detail = R.string.r_tahajjud_d, end = ctx.at(Prayer.FAJR))
        // On waking (Bukhari 6312).
        add("wake_dua", ctx.at(Prayer.FAJR, -15), R.string.r_wake_dua, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_wake_dua_d)
        if (ctx.fastingToday) add("suhoor", ctx.at(Prayer.FAJR, -45), R.string.r_suhoor, Level.SUNNAH, Kind.FAST, detail = R.string.r_suhoor_d, end = ctx.at(Prayer.FAJR))
        if (prays) {
            // Sunnah prayers and remembrance tied to the five prayers (rawatib: Muslim 728, Tirmidhi 414).
            // Answering the adhan and the dua after it (Bukhari 614; Muslim 384).
            add("adhan_dua", ctx.at(Prayer.FAJR), R.string.r_adhan_dua, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_adhan_dua_d)
            add("fajr_sunnah", ctx.at(Prayer.FAJR), R.string.r_fajr_sunnah, Level.SUNNAH_MUAKKADAH, Kind.PRAYER, notify = false, detail = R.string.r_fajr_sunnah_d)
            add("fajr", ctx.at(Prayer.FAJR), R.string.r_fajr, Level.FARD, Kind.PRAYER, end = ctx.at(Prayer.SUNRISE))
            add("after_prayer_dhikr", ctx.at(Prayer.FAJR, 8), R.string.r_tesbihat_fajr, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_after_prayer_dhikr_d)
            add("fajr_warn", ctx.at(Prayer.SUNRISE, -20), R.string.r_fajr_warn, Level.FARD, Kind.WARNING, notify = false)
        }
        add("morning_adhkar", ctx.at(Prayer.FAJR, 20), R.string.r_morning_adhkar, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_morning_adhkar_d)
        add("daily_quran", ctx.at(Prayer.FAJR, 30), R.string.r_daily_quran, Level.NAFL, Kind.QURAN, notify = false, detail = R.string.r_daily_quran_d)

        // ---- Forenoon ----
        if (prays) {
            val ishraq = ctx.at(Prayer.SUNRISE, 45)
            val dhuhrStart = ctx.at(Prayer.DHUHR)
            val duha = ishraq.plus(Duration.between(ishraq, dhuhrStart).dividedBy(2))
            add("ishraq", ishraq, R.string.r_ishraq, Level.NAFL, Kind.PRAYER, detail = R.string.r_ishraq_d)
            add("duha", duha, R.string.r_duha, Level.NAFL, Kind.PRAYER, detail = R.string.r_duha_d, end = dhuhrStart.minusMinutes(45))
        }

        // ---- Kerahat: times when no prayer is performed (warned 10 minutes ahead) ----
        // Sunrise until the sun has risen (about 45 min), the sun at its zenith before Dhuhr, and the
        // sun yellowing before sunset. The fard Asr of the day may still be prayed in the last one.
        Kerahat.windows(ctx.today).forEach { w ->
            add(w.id, w.start.minusMinutes(10), w.title, Level.FARD, Kind.WARNING, detail = w.detail, end = w.end)
        }

        // ---- Friday ----
        val jumuah = ctx.isFriday && ctx.notFemale && !ctx.traveling
        if (ctx.isFriday) {
            add("kahf", ctx.at(Prayer.SUNRISE, 90), R.string.r_kahf, Level.SUNNAH, Kind.QURAN)
            add("friday_salawat", ctx.at(Prayer.SUNRISE, 100), R.string.r_friday_salawat, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_friday_salawat_d)
            if (jumuah) add("jumuah_prep", ctx.at(Prayer.DHUHR, -75), R.string.r_jumuah_prep, Level.SUNNAH, Kind.PRAYER)
            add("friday_hour", ctx.at(Prayer.MAGHRIB, -60), R.string.r_friday_hour, Level.SUNNAH, Kind.DHIKR)
        }

        // ---- Daytime prayers ----
        if (prays) {
            add("dhuhr_sunnah_before", ctx.at(Prayer.DHUHR), when { jumuah -> R.string.r_jumuah_sunnah_before; ctx.hanafi -> R.string.r_dhuhr_sunnah_before; else -> R.string.r_dhuhr_sunnah_before_2 }, Level.SUNNAH_MUAKKADAH, Kind.PRAYER, notify = false, detail = R.string.r_dhuhr_sunnah_before_d)
            when {
                jumuah -> add("dhuhr", ctx.at(Prayer.DHUHR), R.string.r_jumuah, Level.FARD, Kind.PRAYER, end = ctx.at(Prayer.ASR))
                ctx.traveling -> add("dhuhr", ctx.at(Prayer.DHUHR), R.string.r_dhuhr_travel, Level.FARD, Kind.PRAYER, end = ctx.at(Prayer.ASR))
                else -> add("dhuhr", ctx.at(Prayer.DHUHR), if (ctx.hanafi) R.string.r_dhuhr else R.string.r_dhuhr_2, Level.FARD, Kind.PRAYER, end = ctx.at(Prayer.ASR))
            }
            add("dhuhr_sunnah_after", ctx.at(Prayer.DHUHR, 1), if (jumuah) R.string.r_jumuah_sunnah_after else R.string.r_dhuhr_sunnah_after, Level.SUNNAH_MUAKKADAH, Kind.PRAYER, notify = false, detail = if (jumuah) R.string.r_jumuah_sunnah_after_d else null)
            add("tesbihat_dhuhr", ctx.at(Prayer.DHUHR, 12), R.string.r_tesbihat_dhuhr, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_after_prayer_dhikr_d)
            add("daily_dhikr", ctx.at(Prayer.DHUHR, 30), R.string.r_daily_dhikr, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_daily_dhikr_d)
            if (!ctx.traveling) add("asr_sunnah", ctx.at(Prayer.ASR), R.string.r_asr_sunnah, Level.SUNNAH, Kind.PRAYER, notify = false, detail = R.string.r_asr_sunnah_d)
            add(
                "asr", ctx.at(Prayer.ASR), if (ctx.traveling) R.string.r_asr_travel else R.string.r_asr,
                Level.FARD, Kind.PRAYER, detail = if (ctx.traveling) null else R.string.r_asr_d, end = ctx.at(Prayer.MAGHRIB)
            )
            add("tesbihat_asr", ctx.at(Prayer.ASR, 8), R.string.r_tesbihat_asr, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_after_prayer_dhikr_d)
            add("asr_warn", ctx.at(Prayer.MAGHRIB, -40), R.string.r_asr_warn, Level.SUNNAH, Kind.WARNING, notify = false)
        }
        add("evening_adhkar", ctx.at(Prayer.ASR, 30), R.string.r_evening_adhkar, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_evening_adhkar_d)

        // ---- Evening ----
        if (ctx.fastingToday) add("iftar", ctx.at(Prayer.MAGHRIB), R.string.r_iftar, Level.SUNNAH, Kind.FAST)
        if (prays) {
            add("maghrib", ctx.at(Prayer.MAGHRIB), R.string.r_maghrib, Level.FARD, Kind.PRAYER, end = ctx.at(Prayer.ISHA))
            add("maghrib_sunnah", ctx.at(Prayer.MAGHRIB, 1), R.string.r_maghrib_sunnah, Level.SUNNAH_MUAKKADAH, Kind.PRAYER, notify = false)
            add("tesbihat_maghrib", ctx.at(Prayer.MAGHRIB, 8), R.string.r_tesbihat_maghrib, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_after_prayer_dhikr_d)
            add("awwabin", ctx.at(Prayer.MAGHRIB, 25), R.string.r_awwabin, Level.NAFL, Kind.PRAYER, notify = false)
            // Hanafi: 4 sunnah (ghayr muakkadah) + 4 fard + 2 sunnah, then witr.
            if (ctx.hanafi && !ctx.traveling) add("isha_sunnah_before", ctx.at(Prayer.ISHA), R.string.r_isha_sunnah_before, Level.SUNNAH, Kind.PRAYER, notify = false, detail = R.string.r_isha_sunnah_before_d)
            add(
                "isha", ctx.at(Prayer.ISHA),
                when { ctx.traveling -> R.string.r_isha_travel; ctx.hanafi -> R.string.r_isha; else -> R.string.r_isha_2 },
                Level.FARD, Kind.PRAYER
            )
            add("isha_sunnah", ctx.at(Prayer.ISHA, 1), R.string.r_isha_sunnah, Level.SUNNAH_MUAKKADAH, Kind.PRAYER, notify = false, detail = R.string.r_isha_sunnah_d)
            add("tesbihat_isha", ctx.at(Prayer.ISHA, 8), R.string.r_tesbihat_isha, Level.SUNNAH, Kind.DHIKR, notify = false, detail = R.string.r_after_prayer_dhikr_d)
            add("witr", ctx.at(Prayer.ISHA, 10), R.string.r_witr, witrLevel, Kind.PRAYER, notify = false)
            if (ht.month == 9) {
                // Taraweeh is prayed on the nights of Ramadan, starting the evening before the 1st.
                add("taraweeh", ctx.at(Prayer.ISHA, 15), R.string.r_taraweeh, Level.SUNNAH_MUAKKADAH, Kind.PRAYER)
            }
        }
        // Night recitation (Bukhari 5009; Tirmidhi 2891–2892).
        add("baqarah_end", ctx.at(Prayer.ISHA, 20), R.string.r_baqarah_end, Level.SUNNAH, Kind.QURAN, notify = false, detail = R.string.r_baqarah_end_d)
        add("isra_zumar", ctx.at(Prayer.ISHA, 30), R.string.r_isra_zumar, Level.SUNNAH, Kind.QURAN, notify = false, detail = R.string.r_isra_zumar_d)
        add("mulk", LocalDateTime.of(ctx.date, ctx.profile.bedtime).plusMinutes(1), R.string.r_mulk, Level.SUNNAH, Kind.QURAN, notify = false, detail = R.string.r_mulk_d)
        // One "before sleeping" entry with the whole set of bedtime adhkar; Surat al-Mulk follows on its own.
        add("bedtime", LocalDateTime.of(ctx.date, ctx.profile.bedtime).minusMinutes(5), R.string.r_bedtime_dhikr, Level.SUNNAH, Kind.DHIKR, detail = R.string.r_bedtime_dhikr_d)

        // ---- Weekly fasts (reminded the evening before) ----
        val tomorrowFastable = !SacredCalendar.isForbiddenFast(ht) && ht.month != 9 && !ctx.excused
        val eveningSlot = ctx.at(Prayer.MAGHRIB, 60)
        val tomorrow = ctx.date.plusDays(1)
        if (tomorrowFastable && ctx.tomorrowWeekday == DayOfWeek.MONDAY) {
            add("fast_mon", eveningSlot, R.string.r_fast_mon_eve, Level.SUNNAH, Kind.FAST, fastDate = tomorrow)
        }
        if (tomorrowFastable && ctx.tomorrowWeekday == DayOfWeek.THURSDAY) {
            add("fast_thu", eveningSlot, R.string.r_fast_thu_eve, Level.SUNNAH, Kind.FAST, fastDate = tomorrow)
        }
        if (ctx.tomorrowWeekday == DayOfWeek.FRIDAY) {
            add("friday_night", ctx.at(Prayer.MAGHRIB, 30), R.string.r_friday_night, Level.SUNNAH, Kind.DHIKR)
        }

        // ---- Monthly: White Days (13th–15th) ----
        val whiteStart = if (ht.month == 12) 14 else 13
        if (tomorrowFastable && ht.day == whiteStart) {
            add("fast_white", eveningSlot, R.string.r_fast_white_eve, Level.SUNNAH, Kind.FAST, detail = R.string.r_fast_white_eve_d, fastDate = tomorrow)
        }

        // ---- Yearly ----
        if (ht.month == 9 && ht.day == 1) add("ramadan_eve", ctx.at(Prayer.MAGHRIB, 15), R.string.r_ramadan_eve, Level.FARD, Kind.EVENT)
        if (ctx.ramadan && ht.month == 9 && ht.day in 21..29 && ht.day % 2 == 1) {
            add("last_ten", ctx.at(Prayer.ISHA, 60), R.string.r_last_ten, Level.SUNNAH, Kind.NIGHT)
        }
        if (ctx.ramadan && h.day == 27) add("fitr_zakat", LocalDateTime.of(ctx.date, LocalTime.of(10, 0)), R.string.r_fitr_zakat, Level.WAJIB, Kind.EVENT)
        val eidLevel = if (ctx.hanafi) Level.WAJIB else Level.SUNNAH_MUAKKADAH
        if (ctx.notFemale && ((h.month == 10 && h.day == 1) || (h.month == 12 && h.day == 10))) {
            add("eid_prayer", ctx.at(Prayer.SUNRISE, 45), R.string.r_eid_prayer, eidLevel, Kind.PRAYER)
        }
        if (h.month == 10 && h.day == 2) add("shawwal", ctx.at(Prayer.SUNRISE, 60), R.string.r_shawwal, Level.SUNNAH, Kind.FAST)
        if (h.month == 12 && h.day == 1) add("qurbani", LocalDateTime.of(ctx.date, LocalTime.of(10, 0)), R.string.r_qurbani, eidLevel, Kind.EVENT)
        if (!ctx.excused && ht.month == 12 && ht.day == 9) add("arafah_eve", eveningSlot, R.string.r_arafah_eve, Level.SUNNAH, Kind.FAST, fastDate = tomorrow)
        if (!ctx.excused && ht.month == 1 && ht.day == 9) add("ashura_eve", eveningSlot, R.string.r_ashura_eve, Level.SUNNAH, Kind.FAST, fastDate = tomorrow)

        // Takbir al-Tashriq: after every Fard from Fajr of the 9th to Asr of the 13th of Dhu al-Hijjah.
        if (prays && h.month == 12 && h.day in 9..13) {
            val prayers = if (h.day == 13) listOf(Prayer.FAJR, Prayer.DHUHR, Prayer.ASR)
            else listOf(Prayer.FAJR, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA)
            prayers.forEach { p ->
                add("tashriq_${p.name.lowercase()}", ctx.at(p, 5), R.string.r_tashriq, if (ctx.hanafi) Level.WAJIB else Level.SUNNAH, Kind.DHIKR, notify = false)
            }
        }

        // Holy nights start at Maghrib of the evening before.
        ctx.holyNightTonight?.let { night ->
            val title = when (night) {
                HolyNight.MAWLID -> R.string.r_night_mawlid
                HolyNight.RAGHAIB -> R.string.r_night_raghaib
                HolyNight.MIRAJ -> R.string.r_night_miraj
                HolyNight.BARAAH -> R.string.r_night_baraah
                HolyNight.QADR -> R.string.r_night_qadr
            }
            add("holy_night", ctx.at(Prayer.MAGHRIB, 10), title, Level.SUNNAH, Kind.NIGHT)
        }

        return out
            .filter { !forNotifications || it.level.rank <= ctx.profile.density.maxRank }
            .filter { it.ruleId !in ctx.profile.disabledRules }
            .sortedBy { it.time }
    }

    /** Which prayer period "now" falls in, for the header. Returns the prayer and when its period ends. */
    fun currentPeriod(now: LocalDateTime, today: DayTimes, tomorrow: DayTimes): Pair<Prayer?, LocalDateTime> {
        val order = listOf(Prayer.FAJR, Prayer.SUNRISE, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA)
        val starts = order.map { it to today.at(it) }
        if (now.isBefore(starts.first().second)) return Prayer.ISHA to starts.first().second
        for (i in starts.indices) {
            val end = if (i + 1 < starts.size) starts[i + 1].second else tomorrow.at(Prayer.FAJR)
            if (now.isBefore(end)) {
                val p = starts[i].first
                return (if (p == Prayer.SUNRISE) null else p) to end
            }
        }
        return Prayer.ISHA to tomorrow.at(Prayer.FAJR)
    }

    /** The next prayer start after [now] (sunrise excluded), possibly tomorrow's Fajr. */
    fun nextPrayer(now: LocalDateTime, today: DayTimes, tomorrow: DayTimes): Pair<Prayer, LocalDateTime> {
        val order = listOf(Prayer.FAJR, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA)
        order.forEach { p -> if (today.at(p).isAfter(now)) return p to today.at(p) }
        return Prayer.FAJR to tomorrow.at(Prayer.FAJR)
    }
}
