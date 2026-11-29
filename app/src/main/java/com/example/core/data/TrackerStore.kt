package com.example.core.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Device-only history for the prayer tracker and the fasting tracker. Nothing leaves the phone.
 *
 * Prayers: one small bit mask per day (bit 0 = Fajr … bit 4 = Isha) in prefs "core_prayer_log".
 * Excused periods (menstruation, postnatal bleeding) are stored as date ranges so they neither
 * count nor break a streak.
 * Fasts: a JSON list of missed fasts with a reason and the date they were made up.
 */
class TrackerStore(context: Context) {

    private val prayers = context.applicationContext.getSharedPreferences("core_prayer_log", Context.MODE_PRIVATE)
    private val fasts = context.applicationContext.getSharedPreferences("core_fast_log", Context.MODE_PRIVATE)

    // ------------------------------------------------------------------ prayers

    fun mask(date: LocalDate): Int = prayers.getInt(date.toString(), 0)

    fun isPrayed(date: LocalDate, prayer: Int): Boolean = mask(date) and (1 shl prayer) != 0

    fun setPrayed(date: LocalDate, prayer: Int, value: Boolean) {
        require(prayer in 0 until PRAYER_COUNT)
        val old = mask(date)
        val new = if (value) old or (1 shl prayer) else old and (1 shl prayer).inv()
        val e = prayers.edit()
        if (new == 0) e.remove(date.toString()) else e.putInt(date.toString(), new)
        e.apply()
        if (new == FULL) {
            val streak = currentStreak(LocalDate.now())
            if (streak > bestStreak()) prayers.edit().putInt(KEY_BEST, streak).apply()
        }
    }

    fun count(date: LocalDate): Int = Integer.bitCount(mask(date))

    /** Called when the user switches the excused mode on or off. */
    fun setExcused(on: Boolean, today: LocalDate = LocalDate.now()) {
        val since = prayers.getString(KEY_EXCUSED_SINCE, null)
        if (on && since == null) {
            prayers.edit().putString(KEY_EXCUSED_SINCE, today.toString()).apply()
        } else if (!on && since != null) {
            val ranges = excusedRanges().toMutableList()
            val end = today.minusDays(1)
            val start = LocalDate.parse(since)
            if (!end.isBefore(start)) ranges += start to end
            prayers.edit()
                .remove(KEY_EXCUSED_SINCE)
                .putString(KEY_EXCUSED_RANGES, JSONArray(ranges.takeLast(60).map { "${it.first}/${it.second}" }).toString())
                .apply()
        }
    }

    fun isExcused(date: LocalDate): Boolean {
        prayers.getString(KEY_EXCUSED_SINCE, null)?.let { if (!date.isBefore(LocalDate.parse(it))) return true }
        return excusedRanges().any { (a, b) -> !date.isBefore(a) && !date.isAfter(b) }
    }

    private fun excusedRanges(): List<Pair<LocalDate, LocalDate>> {
        val raw = prayers.getString(KEY_EXCUSED_RANGES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val parts = arr.getString(i).split('/')
                if (parts.size == 2) LocalDate.parse(parts[0]) to LocalDate.parse(parts[1]) else null
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Consecutive days with all five prayers, counting back from today. Today only counts once it is
     * complete, so an unfinished today does not reset the streak. Excused days are skipped.
     */
    fun currentStreak(today: LocalDate): Int {
        var day = if (mask(today) == FULL) today else today.minusDays(1)
        var streak = 0
        var guard = 0
        while (guard++ < MAX_LOOKBACK) {
            when {
                isExcused(day) -> Unit
                mask(day) == FULL -> streak++
                else -> break
            }
            day = day.minusDays(1)
        }
        return streak
    }

    fun bestStreak(): Int = maxOf(prayers.getInt(KEY_BEST, 0), currentStreak(LocalDate.now()))

    /** Share of the obligatory prayers marked as prayed in the last [days] days (excused days left out). */
    fun completion(today: LocalDate, days: Int = 30): Int? {
        var possible = 0
        var done = 0
        for (i in 0 until days) {
            val d = today.minusDays(i.toLong())
            if (isExcused(d)) continue
            possible += PRAYER_COUNT
            done += count(d)
        }
        return if (possible == 0) null else Math.round(done * 100f / possible)
    }

    // ------------------------------------------------------------------ fasts

    enum class Reason { ILLNESS, TRAVEL, MENSTRUATION, PREGNANCY, OTHER }

    data class MissedFast(val id: Long, val date: LocalDate, val reason: Reason, val madeUp: LocalDate?)

    fun missedFasts(): List<MissedFast> {
        val raw = fasts.getString(KEY_FASTS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                MissedFast(
                    id = o.getLong("id"),
                    date = LocalDate.parse(o.getString("date")),
                    reason = runCatching { Reason.valueOf(o.getString("reason")) }.getOrDefault(Reason.OTHER),
                    madeUp = o.optString("madeUp", "").takeIf { it.isNotEmpty() }?.let(LocalDate::parse)
                )
            }.sortedByDescending { it.date }
        }.getOrDefault(emptyList())
    }

    fun addMissedFast(date: LocalDate, reason: Reason): MissedFast {
        val item = MissedFast(System.currentTimeMillis(), date, reason, null)
        save(missedFasts() + item)
        return item
    }

    fun setMadeUp(id: Long, date: LocalDate?) = save(missedFasts().map { if (it.id == id) it.copy(madeUp = date) else it })

    fun removeMissedFast(id: Long) = save(missedFasts().filterNot { it.id == id })

    private fun save(list: List<MissedFast>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id)
                put("date", it.date.toString())
                put("reason", it.reason.name)
                put("madeUp", it.madeUp?.toString() ?: "")
            })
        }
        fasts.edit().putString(KEY_FASTS, arr.toString()).apply()
    }

    companion object {
        /** Rule ids of the five obligatory prayers, in bit order. Friday's Jumu'ah uses "dhuhr". */
        val PRAYER_IDS = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
        const val PRAYER_COUNT = 5
        const val FULL = 0b11111
        private const val MAX_LOOKBACK = 3650
        private const val KEY_BEST = "best_streak"
        private const val KEY_EXCUSED_SINCE = "excused_since"
        private const val KEY_EXCUSED_RANGES = "excused_ranges"
        private const val KEY_FASTS = "fasts"
    }
}
