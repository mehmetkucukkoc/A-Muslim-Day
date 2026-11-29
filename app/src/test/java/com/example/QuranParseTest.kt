package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.util.QuranCatalog
import com.example.util.QuranRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
class QuranParseTest {

    @Test
    fun testUnifiedQuranDataPipeline() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // 1. Test Page 1 (Hatim reader)
        val page1 = QuranRepository.getVersesForPage(context, 1, "tr")
        assertTrue("Page 1 should not be empty", page1.isNotEmpty())
        val page1Surah = page1.first().first
        val page1Verses = page1.first().second
        assertEquals(1, page1Surah.number)
        assertEquals(7, page1Verses.size)

        // 2. Test Surah 1 (Quran reader)
        val surah1Verses = QuranRepository.getVersesForSurah(context, 1, QuranCatalog.surahs[0], "tr")
        assertEquals(7, surah1Verses.size)

        // 3. Verify that both sources match identically!
        for (i in 0 until 7) {
            assertEquals(
                "Verse $i arabic text must match identically between Surah and Page readers",
                surah1Verses[i].arabicText,
                page1Verses[i].arabicText
            )
            assertEquals(
                "Verse $i verseNumber must match identically",
                surah1Verses[i].verseNumber,
                page1Verses[i].verseNumber
            )
        }

        // 4. Test Page 604 (Surah 112, 113, 114)
        val page604 = QuranRepository.getVersesForPage(context, 604, "tr")
        assertTrue("Page 604 should have surahs", page604.isNotEmpty())
        assertEquals(3, page604.size) // Ikhlas, Falaq, Nas

        // 5. Test Surah 114
        val surah114Verses = QuranRepository.getVersesForSurah(context, 114, QuranCatalog.surahs[113], "tr")
        assertEquals(6, surah114Verses.size)
        assertTrue(surah114Verses[0].arabicText.isNotEmpty())
    }
}
