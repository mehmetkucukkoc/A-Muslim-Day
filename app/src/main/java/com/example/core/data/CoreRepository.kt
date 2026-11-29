package com.example.core.data

import android.content.Context
import com.example.core.model.Profile
import com.example.core.rules.DayContext
import com.example.core.rules.DayPlanner
import com.example.core.rules.Reminder
import com.example.core.time.PrayerTimesRepository
import java.time.LocalDate

/** One entry point for the screens and the alarm scheduler. */
class CoreRepository(context: Context) {
    val profiles = ProfileStore(context)
    val times = PrayerTimesRepository(context)

    fun dayContext(date: LocalDate, profile: Profile = profiles.load()): DayContext? {
        val today = times.timesFor(date, profile) ?: return null
        val tomorrow = times.timesFor(date.plusDays(1), profile) ?: return null
        val yesterday = times.timesFor(date.minusDays(1), profile) ?: return null
        return DayContext(date, today, tomorrow, yesterday, profile)
    }

    fun plan(date: LocalDate, profile: Profile = profiles.load()): List<Reminder> =
        dayContext(date, profile)?.let { DayPlanner.plan(it, forNotifications = true) } ?: emptyList()
}
