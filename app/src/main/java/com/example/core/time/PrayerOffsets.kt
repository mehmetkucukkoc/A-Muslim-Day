package com.example.core.time

import android.content.Context
import com.example.core.model.DayTimes
import com.example.core.model.Prayer

/**
 * Per-prayer minute corrections the user can set (−15…+15), e.g. to match the local mosque.
 * Applied on top of whichever source produced the times (Diyanet, aladhan or the calculator).
 */
object PrayerOffsets {
    private const val PREFS = "core_prayer_offsets"
    const val LIMIT = 15

    fun get(context: Context, prayer: Prayer): Int =
        prefs(context).getInt(prayer.name, 0).coerceIn(-LIMIT, LIMIT)

    fun set(context: Context, prayer: Prayer, minutes: Int) {
        prefs(context).edit().putInt(prayer.name, minutes.coerceIn(-LIMIT, LIMIT)).apply()
    }

    fun any(context: Context): Boolean = Prayer.values().any { get(context, it) != 0 }

    fun reset(context: Context) = prefs(context).edit().clear().apply()

    fun apply(context: Context, t: DayTimes): DayTimes {
        if (!any(context)) return t
        fun adj(p: Prayer) = t.timeOf(p).plusMinutes(get(context, p).toLong())
        return t.copy(
            fajr = adj(Prayer.FAJR), sunrise = adj(Prayer.SUNRISE), dhuhr = adj(Prayer.DHUHR),
            asr = adj(Prayer.ASR), maghrib = adj(Prayer.MAGHRIB), isha = adj(Prayer.ISHA)
        )
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
