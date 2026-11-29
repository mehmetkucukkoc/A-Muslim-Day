package com.example.core

import androidx.test.core.app.ApplicationProvider
import com.example.core.data.ProfileStore
import com.example.core.data.TrackerStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TrackerStoreTest {

    private lateinit var store: TrackerStore
    private val today = LocalDate.now()

    @Before
    fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        ctx.getSharedPreferences("core_prayer_log", 0).edit().clear().commit()
        ctx.getSharedPreferences("core_fast_log", 0).edit().clear().commit()
        store = TrackerStore(ctx)
    }

    private fun prayAll(date: LocalDate) = (0 until 5).forEach { store.setPrayed(date, it, true) }

    @Test
    fun maskTracksEachPrayer() {
        store.setPrayed(today, 0, true)
        store.setPrayed(today, 3, true)
        assertTrue(store.isPrayed(today, 0))
        assertFalse(store.isPrayed(today, 1))
        assertEquals(2, store.count(today))
        store.setPrayed(today, 0, false)
        assertEquals(1, store.count(today))
    }

    @Test
    fun unfinishedTodayDoesNotBreakStreak() {
        prayAll(today.minusDays(1))
        prayAll(today.minusDays(2))
        store.setPrayed(today, 0, true)
        assertEquals(2, store.currentStreak(today))
        prayAll(today)
        assertEquals(3, store.currentStreak(today))
    }

    @Test
    fun missingDayBreaksStreak() {
        prayAll(today.minusDays(1))
        prayAll(today.minusDays(3))
        assertEquals(1, store.currentStreak(today))
    }

    @Test
    fun excusedDaysAreSkipped() {
        prayAll(today.minusDays(3))
        store.setExcused(true, today.minusDays(2))
        store.setExcused(false, today)
        assertTrue(store.isExcused(today.minusDays(2)))
        assertTrue(store.isExcused(today.minusDays(1)))
        assertFalse(store.isExcused(today))
        assertEquals(1, store.currentStreak(today))
    }

    @Test
    fun completionLeavesOutExcusedDays() {
        assertEquals(0, store.completion(today, 2))
        prayAll(today)
        assertEquals(50, store.completion(today, 2))
        store.setExcused(true, today.minusDays(1)); store.setExcused(false, today)
        assertEquals(100, store.completion(today, 2))
    }

    @Test
    fun fastsAddMakeUpAndRemove() {
        val f = store.addMissedFast(today.minusDays(10), TrackerStore.Reason.TRAVEL)
        assertEquals(1, store.missedFasts().size)
        assertNull(store.missedFasts().first().madeUp)
        store.setMadeUp(f.id, today)
        assertEquals(today, store.missedFasts().first().madeUp)
        assertEquals(TrackerStore.Reason.TRAVEL, store.missedFasts().first().reason)
        store.removeMissedFast(f.id)
        assertTrue(store.missedFasts().isEmpty())
    }

    @Test
    fun markingObligatoryReminderDoneFeedsTracker() {
        val profiles = ProfileStore(ApplicationProvider.getApplicationContext())
        profiles.setDone("asr@$today", true)
        profiles.setDone("duha@$today", true)
        assertTrue(store.isPrayed(today, 2))
        assertEquals(1, store.count(today))
    }
}
