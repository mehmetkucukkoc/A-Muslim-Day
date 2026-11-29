package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
        assertEquals("A Muslim's Day", appName)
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
}
