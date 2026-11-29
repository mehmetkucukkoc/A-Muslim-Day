package com.example.core

import androidx.test.core.app.ApplicationProvider
import com.example.core.hijri.HijriCalendar
import com.example.core.model.CalcMethod
import com.example.core.model.Density
import com.example.core.model.Gender
import com.example.core.model.Madhhab
import com.example.core.model.Place
import com.example.core.model.Profile
import com.example.core.rules.DayContext
import com.example.core.rules.DayPlanner
import com.example.core.time.PrayerCalculator
import com.example.core.ui.DhikrStore
import com.example.ui.theme.arabicEsmaTranslations
import com.example.ui.theme.englishEsmaTranslations
import com.example.ui.theme.indonesianEsmaTranslations
import com.example.ui.theme.urduEsmaTranslations
import com.example.util.EsmaulHusnaCatalog
import com.example.util.QuranQari
import com.example.util.QuranRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** Logic behind the features added in versions 18–19: dial, khatm ranges, dhikr, 99 Names, prayer times. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FeatureLogicTest {

    private val istanbul = Place("Istanbul", 41.0082, 28.9784, "Europe/Istanbul", "TR")
    private val oslo = Place("Oslo", 59.9139, 10.7522, "Europe/Oslo", "NO")
    private val jakarta = Place("Jakarta", -6.2088, 106.8456, "Asia/Jakarta", "ID")
    private val base = Profile(place = istanbul, method = CalcMethod.TURKEY_DIYANET, madhhab = Madhhab.HANAFI, gender = Gender.MALE, density = Density.COMPLETE)

    private fun ctx(date: LocalDate, profile: Profile = base, place: Place = istanbul): DayContext {
        fun t(d: LocalDate) = PrayerCalculator.calculate(d, place, profile.method, profile.madhhab)
        return DayContext(date, t(date), t(date.plusDays(1)), t(date.minusDays(1)), profile.copy(place = place))
    }

    // ------------------------------------------------------------------ the home dial

    private val dialOrder = listOf("tahajjud", "fajr", "ishraq", "duha", "dhuhr", "asr", "maghrib", "awwabin", "isha", "witr")

    @Test
    fun `dial prayers are all planned and run from tahajjud to witr`() {
        // An ordinary weekday (not Friday) in each season.
        for (date in listOf(LocalDate.of(2026, 1, 13), LocalDate.of(2026, 4, 14), LocalDate.of(2026, 7, 14), LocalDate.of(2026, 10, 13))) {
            val plan = DayPlanner.plan(ctx(date))
            val byId = plan.associateBy { it.ruleId }
            for (id in dialOrder) assertTrue("$id missing on $date", id in byId)
            val times = dialOrder.map { byId.getValue(it).time }
            assertEquals("dial order broken on $date", times.sorted(), times)
            assertEquals("tahajjud must open the day on $date", times.first(), times.min())
        }
    }

    @Test
    fun `excused days drop the prayers but the plan still builds`() {
        val plan = DayPlanner.plan(ctx(LocalDate.of(2026, 3, 10), base.copy(gender = Gender.FEMALE, excused = true)))
        assertFalse(plan.any { it.ruleId == "fajr" })
        assertTrue(plan.isNotEmpty())
    }

    // ------------------------------------------------------------------ prayer times

    @Test
    fun `hanafi asr is later than shafii asr`() {
        val d = LocalDate.of(2026, 6, 1)
        val h = PrayerCalculator.calculate(d, istanbul, CalcMethod.MWL, Madhhab.HANAFI)
        val s = PrayerCalculator.calculate(d, istanbul, CalcMethod.MWL, Madhhab.SHAFII)
        assertTrue(h.asr > s.asr)
        assertEquals(h.dhuhr, s.dhuhr)
    }

    @Test
    fun `times stay in order all year in istanbul jakarta and oslo`() {
        for (place in listOf(istanbul, jakarta, oslo)) {
            var d = LocalDate.of(2026, 1, 1)
            while (d.year == 2026) {
                val t = PrayerCalculator.calculate(d, place, CalcMethod.MWL, Madhhab.HANAFI)
                assertTrue("${place.name} $d sunrise/dhuhr", t.sunrise < t.dhuhr && t.dhuhr < t.asr)
                assertTrue("${place.name} $d asr/maghrib", t.asr < t.maghrib)
                if (place != oslo) assertTrue("${place.name} $d fajr/isha", t.fajr < t.sunrise && t.maghrib < t.isha)
                d = d.plusDays(7)
            }
        }
    }

    // ------------------------------------------------------------------ hijri

    @Test
    fun `hijri conversion round trips every day for five years`() {
        var d = LocalDate.of(2025, 1, 1)
        while (d.isBefore(LocalDate.of(2030, 1, 1))) {
            val h = HijriCalendar.fromGregorian(d)
            assertEquals("round trip $d", d, HijriCalendar.toGregorian(h))
            d = d.plusDays(1)
        }
    }

    // ------------------------------------------------------------------ khatm

    @Test
    fun `juz page ranges cover the whole mushaf without gaps`() {
        var expected = 1
        for (juz in 1..30) {
            val (a, b) = QuranRepository.getJuzPageRange(juz)
            assertEquals("juz $juz starts where the previous ended", expected, a)
            assertTrue(b >= a)
            for (p in a..b) assertEquals("page $p", juz, QuranRepository.getJuzForPage(p))
            expected = b + 1
        }
        assertEquals(605, expected)
    }

    @Test
    fun `recitation urls point to everyayah with padded numbers`() {
        for (q in QuranQari.entries) {
            assertTrue(q.baseUrl.startsWith("https://everyayah.com/data/"))
            assertEquals(q.baseUrl + "002255.mp3", q.getAudioUrl(2, 255))
            assertEquals(q.baseUrl + "114006.mp3", q.getAudioUrl(114, 6))
        }
    }

    // ------------------------------------------------------------------ dhikr

    @Test
    fun `dhikr counts add up to the daily and all time totals`() {
        val c = ApplicationProvider.getApplicationContext<android.content.Context>()
        c.getSharedPreferences("core_dhikr", 0).edit().clear().commit()
        val store = DhikrStore(c)
        store.setCount("esma_2", 10)
        store.setCount("subhanallah", 33)
        store.setCount("esma_2", 12)
        assertEquals(12, DhikrStore(c).count("esma_2"))
        assertEquals(45, store.total(LocalDate.now()))
        assertEquals(45L, store.allTime())
        assertEquals(1, store.streak(LocalDate.now()))
        store.setCount("esma_2", 0)
        assertEquals(33, store.total(LocalDate.now()))
    }

    // ------------------------------------------------------------------ 99 Names

    @Test
    fun `the 99 names are complete with their abjad values`() {
        val names = EsmaulHusnaCatalog.names
        assertEquals(99, names.size)
        assertEquals((1..99).toList(), names.map { it.id })
        assertTrue(names.all { it.zikrCount > 0 && it.arabic.isNotBlank() })
        assertEquals(66, names.first().zikrCount) // Allah
    }

    @Test
    fun `every language has a real meaning for every name`() {
        for ((lang, map) in mapOf("en" to englishEsmaTranslations, "id" to indonesianEsmaTranslations, "ar" to arabicEsmaTranslations, "ur" to urduEsmaTranslations)) {
            assertEquals("$lang size", (1..99).toSet(), map.keys)
            assertTrue("$lang blank", map.values.all { it.isNotBlank() })
            // No placeholder repeated for every name.
            assertTrue("$lang looks like a placeholder", map.values.toSet().size > 90)
        }
        // The English list follows the catalog order (it once was shifted by one).
        assertEquals("The Most Gracious", englishEsmaTranslations[2])
        assertEquals("The Patient", englishEsmaTranslations[99])
    }
}
