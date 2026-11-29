package com.example.core

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.core.content.Adhkar
import com.example.core.content.DailyContent
import com.example.core.content.QuranSnippets
import com.example.core.content.Source
import com.example.core.data.PlaceNamer
import com.example.core.hijri.HijriDate
import com.example.core.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ContentTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val allVerses = DailyContent.GENERAL_VERSES + DailyContent.RAMADAN_VERSES + DailyContent.FRIDAY_VERSES +
        DailyContent.DHUL_HIJJAH_VERSES + DailyContent.SACRED_MONTH_VERSES

    @Test
    fun everyCuratedVerseShipsWithArabicAndTurkish() {
        for (ref in allVerses) {
            assertFalse("Arabic missing for $ref", QuranSnippets.arabic[ref.key].isNullOrBlank())
            assertFalse("Turkish missing for $ref", QuranSnippets.turkish[ref.key].isNullOrBlank())
            assertNotNull("Surah name missing for $ref", QuranSnippets.surahNames[ref.surah])
        }
    }

    @Test
    fun basmalaIsNotRepeatedInsideFirstVerses() {
        val ikhlas = QuranSnippets.arabic["112:1"]!!
        assertFalse(ikhlas.startsWith("بِسْمِ"))
    }

    @Test
    fun ramadanUsesRamadanVerses() {
        val date = LocalDate.of(2027, 2, 15)
        val ref = DailyContent.verseRefFor(date, HijriDate(1448, 9, 10))
        assertTrue(ref in DailyContent.RAMADAN_VERSES)
    }

    @Test
    fun fridayUsesFridayVerses() {
        val friday = LocalDate.of(2026, 11, 27)
        val ref = DailyContent.verseRefFor(friday, HijriDate(1448, 6, 17))
        assertTrue(ref in DailyContent.FRIDAY_VERSES)
    }

    @Test
    fun selectionIsStableForADayAndChangesAcrossDays() {
        val h = HijriDate(1448, 6, 16)
        val d = LocalDate.of(2026, 11, 26)
        assertEquals(DailyContent.hadithRefFor(d, h), DailyContent.hadithRefFor(d, h))
        val week = (0L until 7L).map { DailyContent.hadithRefFor(d.plusDays(it), h) }.toSet()
        assertTrue(week.size > 1)
    }

    @Test
    fun turkishVerseIsAvailableOffline() {
        val ref = DailyContent.GENERAL_VERSES.first()
        val verse = DailyContent.cachedVerse(context, ref, AppLanguage.TURKISH)
        assertFalse(verse.translation.isNullOrBlank())
        assertEquals("Diyanet İşleri", verse.translator)
    }

    @Test
    fun everyDhikrHasTextMeaningAndSource() {
        for (d in Adhkar.ALL) {
            assertFalse("Arabic missing for ${d.id}", d.arabic.isBlank())
            assertFalse("Meaning missing for ${d.id}", context.getString(d.meaning).isBlank())
            assertTrue("Source missing for ${d.id}", d.sources.isNotEmpty())
            assertTrue("Count must be positive for ${d.id}", d.count > 0)
        }
        assertEquals(100, Adhkar.AFTER_PRAYER.sumOf { it.count })
    }

    @Test
    fun quranicDuasComeFromTheBundledText() {
        for (d in Adhkar.DUAS) {
            d.sources.filterIsInstance<Source.Quran>().forEach { src ->
                val full = QuranSnippets.arabic[src.ref]
                assertNotNull("No bundled text for ${src.ref}", full)
                assertTrue("${d.id} is not part of ${src.ref}", full!!.contains(d.arabic.take(12)) || d.id == "ayat_kursi")
            }
        }
    }

    @Test
    fun idsAreUnique() {
        val ids = Adhkar.ALL.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun legacyPlaceLabelsAreShortened() {
        assertTrue(PlaceNamer.looksLegacy("Abditolu Mah., Meram (Konya)"))
        assertEquals("Abditolu, Meram", PlaceNamer.tidy("Abditolu Mah., Meram (Konya)"))
        assertFalse(PlaceNamer.looksLegacy("Lahore"))
        assertTrue(PlaceNamer.tidy("Very Long Neighbourhood Road Mah., Some District (Province)").length <= 26)
    }

    @Test
    fun languagesMatchPhoneLocale() {
        assertEquals(AppLanguage.TURKISH, AppLanguage.fromLocale(Locale("tr", "TR")))
        assertEquals(AppLanguage.INDONESIAN, AppLanguage.fromLocale(Locale.forLanguageTag("id")))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLocale(Locale.GERMANY))
    }

    @Test
    @Config(qualifiers = "tr")
    fun turkishResourcesLoad() {
        assertEquals("Günün âyeti", context.getString(R.string.verse_of_day))
        assertEquals("Ramazan", context.resources.getStringArray(R.array.hijri_months)[8])
    }
}
