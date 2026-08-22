package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.util.HijriCalendarHelper
import com.example.util.IslamicDataCatalog
import com.example.util.PrayerTimesCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Müslümanın Bir Günü", appName)
    }

    @Test
    fun `calculate prayer times returns valid hours`() {
        val istanbul = PrayerTimesCalculator.defaultCities[0]
        val times = PrayerTimesCalculator.calculateTimes(istanbul)

        assertNotNull(times.fajr)
        assertNotNull(times.dhuhr)
        assertNotNull(times.maghrib)
        assertTrue(times.fajr.contains(":"))
        assertTrue(times.maghrib.contains(":"))
    }

    @Test
    fun `verify islamic catalog has daily worships`() {
        val worships = IslamicDataCatalog.allDefaultWorships
        assertTrue(worships.isNotEmpty())
        assertTrue(worships.any { it.id == "tahajjud_prayer" })
        assertTrue(worships.any { it.id == "fajr_fard" })
        assertTrue(worships.any { it.id == "dhuhr_fard" })
        assertTrue(worships.any { it.id == "asr_fard" })
        assertTrue(worships.any { it.id == "maghrib_fard" })
        assertTrue(worships.any { it.id == "isha_fard" })
        assertTrue(worships.any { it.id == "tarawih_prayer" })
    }

    @Test
    fun `verify hijri helper returns valid month`() {
        val hijri = HijriCalendarHelper.getHijriDate()
        assertNotNull(hijri.monthName)
        assertTrue(hijri.day in 1..30)
    }
}
