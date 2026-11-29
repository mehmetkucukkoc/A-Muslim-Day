package com.example.core

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import com.example.core.model.DayTimes
import com.example.core.model.Prayer
import com.example.core.time.DiyanetSource
import com.example.core.time.PrayerOffsets
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DiyanetSourceTest {

    private val sample = JSONArray(
        """[{"MiladiTarihKisa":"26.11.2026","Imsak":"06:21","Gunes":"07:48","Ogle":"12:57","Ikindi":"15:22","Aksam":"17:45","Yatsi":"19:06"},
            {"MiladiTarihKisa":"27.11.2026","Imsak":"06:22","Gunes":"07:49","Ogle":"12:57","Ikindi":"15:21","Aksam":"17:44","Yatsi":"19:06"}]"""
    )

    @Test fun normalizeMatchesTurkishSpellings() {
        assertEquals(DiyanetSource.normalize("KADIKÖY"), DiyanetSource.normalize("Kadıköy"))
        assertEquals(DiyanetSource.normalize("İSTANBUL"), DiyanetSource.normalize("Istanbul"))
        assertEquals(DiyanetSource.normalize("ŞANLIURFA"), DiyanetSource.normalize("Şanlıurfa"))
        assertEquals("AFYONKARAHISAR", DiyanetSource.normalize("Afyon-karahisar"))
    }

    @Test fun parsesTimesInTurkey() {
        val out = DiyanetSource.parseTimes(sample, ZoneId.of("Europe/Istanbul"))!!
        val day = out.getJSONArray("2026-11-26")
        assertEquals("06:21", day.getString(0))
        assertEquals("12:57", day.getString(2))
        assertEquals("19:06", day.getString(5))
        assertTrue(out.has("2026-11-27"))
    }

    @Test fun convertsToDeviceZoneAbroad() {
        // Istanbul is UTC+3 all year; Berlin is UTC+1 in November.
        val out = DiyanetSource.parseTimes(sample, ZoneId.of("Europe/Berlin"))!!
        assertEquals("04:21", out.getJSONArray("2026-11-26").getString(0))
    }

    @Test fun offsetsShiftOnlyChosenPrayer() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        PrayerOffsets.reset(ctx)
        val d = DayTimes(LocalDate.of(2026, 11, 26), LocalTime.of(6, 21), LocalTime.of(7, 48), LocalTime.of(12, 57),
            LocalTime.of(15, 22), LocalTime.of(17, 45), LocalTime.of(19, 6), fromNetwork = true)
        assertEquals(d, PrayerOffsets.apply(ctx, d))
        PrayerOffsets.set(ctx, Prayer.MAGHRIB, 2)
        PrayerOffsets.set(ctx, Prayer.FAJR, -40) // clamped to -15
        val a = PrayerOffsets.apply(ctx, d)
        assertEquals(LocalTime.of(17, 47), a.maghrib)
        assertEquals(LocalTime.of(6, 6), a.fajr)
        assertEquals(d.dhuhr, a.dhuhr)
        PrayerOffsets.reset(ctx)
        assertFalse(PrayerOffsets.any(ctx))
    }
}
