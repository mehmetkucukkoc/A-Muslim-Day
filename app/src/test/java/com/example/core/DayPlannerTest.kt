package com.example.core

import com.example.core.hijri.HijriCalendar
import com.example.core.hijri.HijriDate
import com.example.core.hijri.SacredCalendar
import com.example.core.model.CalcMethod
import com.example.core.model.Density
import com.example.core.model.Gender
import com.example.core.model.Madhhab
import com.example.core.model.Place
import com.example.core.model.Profile
import com.example.core.rules.DayContext
import com.example.core.rules.DayPlanner
import com.example.core.rules.Kind
import com.example.core.time.PrayerCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.DayOfWeek
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DayPlannerTest {

    private val istanbul = Place("Istanbul", 41.0082, 28.9784, "Europe/Istanbul", "TR")
    private val base = Profile(
        place = istanbul,
        method = CalcMethod.TURKEY_DIYANET,
        madhhab = Madhhab.HANAFI,
        gender = Gender.MALE,
        density = Density.COMPLETE
    )

    private fun ctx(date: LocalDate, profile: Profile = base): DayContext {
        fun t(d: LocalDate) = PrayerCalculator.calculate(d, istanbul, profile.method, profile.madhhab)
        return DayContext(date, t(date), t(date.plusDays(1)), t(date.minusDays(1)), profile)
    }

    @Test
    fun `prayer times are in order`() {
        val t = PrayerCalculator.calculate(LocalDate.of(2026, 6, 21), istanbul, CalcMethod.MWL, Madhhab.SHAFII)
        assertTrue(t.fajr < t.sunrise && t.sunrise < t.dhuhr && t.dhuhr < t.asr)
        assertTrue(t.asr < t.maghrib && t.maghrib < t.isha)
        // Istanbul summer solstice: sunrise around 05:30, sunset around 20:40.
        assertEquals(5, t.sunrise.hour)
        assertEquals(20, t.maghrib.hour)
    }

    @Test
    fun `hijri round trip`() {
        val h = HijriDate(1448, 9, 1)
        val g = HijriCalendar.toGregorian(h)
        assertEquals(h, HijriCalendar.fromGregorian(g))
    }

    @Test
    fun `white days skip the 13th of Dhu al-Hijjah`() {
        val day12 = HijriCalendar.toGregorian(HijriDate(1448, 12, 12))
        val day13 = HijriCalendar.toGregorian(HijriDate(1448, 12, 13))
        assertFalse(DayPlanner.plan(ctx(day12)).any { it.ruleId == "fast_white" })
        assertTrue(DayPlanner.plan(ctx(day13)).any { it.ruleId == "fast_white" })
    }

    @Test
    fun `no fasting on eid even if planned`() {
        val eid = HijriCalendar.toGregorian(HijriDate(1448, 10, 1))
        assertTrue(SacredCalendar.isForbiddenFast(HijriCalendar.fromGregorian(eid)))
        val c = ctx(eid, base.copy(plannedFasts = setOf(eid.toString())))
        assertFalse(c.fastingToday)
        assertFalse(DayPlanner.plan(c).any { it.ruleId == "suhoor" })
    }

    @Test
    fun `ramadan day has suhoor iftar and taraweeh`() {
        val day = HijriCalendar.toGregorian(HijriDate(1448, 9, 10))
        val ids = DayPlanner.plan(ctx(day)).map { it.ruleId }
        assertTrue("suhoor" in ids && "iftar" in ids && "taraweeh" in ids)
    }

    @Test
    fun `friday shows jumuah for men and dhuhr for travellers`() {
        var friday = LocalDate.of(2026, 11, 27)
        while (friday.dayOfWeek != DayOfWeek.FRIDAY) friday = friday.plusDays(1)
        val man = DayPlanner.plan(ctx(friday)).first { it.ruleId == "dhuhr" }
        val traveller = DayPlanner.plan(ctx(friday, base.copy(traveling = true))).first { it.ruleId == "dhuhr" }
        assertTrue(man.title != traveller.title)
    }

    @Test
    fun `excused pauses prayers but keeps remembrance`() {
        val plan = DayPlanner.plan(ctx(LocalDate.of(2026, 11, 25), base.copy(excused = true, gender = Gender.FEMALE)))
        assertFalse(plan.any { it.kind == Kind.PRAYER })
        assertTrue(plan.any { it.kind == Kind.DHIKR })
    }

    @Test
    fun `essential density notifies only fard and wajib but the list keeps everything`() {
        val c = ctx(LocalDate.of(2026, 11, 25), base.copy(density = Density.ESSENTIAL))
        val notified = DayPlanner.plan(c, forNotifications = true)
        assertTrue(notified.isNotEmpty())
        assertTrue(notified.all { it.level.rank <= 1 })
        // The density setting is about reminders only; the Today list still shows the whole day.
        assertTrue(DayPlanner.plan(c).any { it.level.rank > 1 })
    }

    @Test
    fun `dhuhr rakat text follows the madhhab`() {
        val day = LocalDate.of(2026, 11, 25)
        val hanafi = DayPlanner.plan(ctx(day)).first { it.ruleId == "dhuhr" }
        val shafii = DayPlanner.plan(ctx(day, base.copy(madhhab = Madhhab.SHAFII))).first { it.ruleId == "dhuhr" }
        assertTrue(hanafi.title != shafii.title)
    }

    @Test
    fun `witr is wajib only for hanafi`() {
        val day = LocalDate.of(2026, 11, 25)
        val h = DayPlanner.plan(ctx(day)).first { it.ruleId == "witr" }
        val s = DayPlanner.plan(ctx(day, base.copy(madhhab = Madhhab.SHAFII))).first { it.ruleId == "witr" }
        assertTrue(h.level.rank < s.level.rank)
    }

    @Test
    fun `plan is sorted by time and ids are unique`() {
        for (offset in 0L until 400L step 7) {
            val plan = DayPlanner.plan(ctx(LocalDate.of(2026, 1, 1).plusDays(offset)))
            assertEquals(plan.map { it.time }.sorted(), plan.map { it.time })
            assertEquals(plan.size, plan.map { it.ruleId }.toSet().size)
        }
    }
}
