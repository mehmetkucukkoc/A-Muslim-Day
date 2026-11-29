package com.example.core.time

import android.content.Context
import android.util.Log
import com.example.core.model.DayTimes
import com.example.core.model.Madhhab
import com.example.core.model.Profile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Prayer times keyed by DATE. A whole month is fetched at once from api.aladhan.com (which
 * implements the official methods, Diyanet included) and kept on the device. When a date is
 * not in the cache, the offline calculator answers, so the app never shows stale times.
 */
class PrayerTimesRepository(context: Context) {

    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("core_prayer_times", Context.MODE_PRIVATE)
    val diyanet = DiyanetSource(app)

    fun timesFor(date: LocalDate, profile: Profile): DayTimes? {
        val place = profile.place ?: return null
        val base = diyanetTimes(date, profile)
            ?: cached(date, profile)
            ?: PrayerCalculator.calculate(date, place, profile.method, profile.madhhab)
        return PrayerOffsets.apply(app, base)
    }

    /** Diyanet's own table for Turkish districts, when the user is in Turkey on the Diyanet method. */
    private fun diyanetTimes(date: LocalDate, profile: Profile): DayTimes? {
        val place = profile.place ?: return null
        if (!diyanet.appliesTo(profile)) return null
        val row = diyanet.cached(date, place)?.times ?: return null
        return DayTimes(date, row[0], row[1], row[2], row[3], row[4], row[5], fromNetwork = true)
    }

    private fun monthKey(month: YearMonth, profile: Profile): String {
        val place = profile.place!!
        val lat = String.format(Locale.US, "%.2f", place.latitude)
        val lng = String.format(Locale.US, "%.2f", place.longitude)
        val school = if (profile.madhhab == Madhhab.HANAFI) 1 else 0
        val zone = java.time.ZoneId.systemDefault().id
        return "$lat,$lng,${profile.method.aladhanId},$school,$zone,$month"
    }

    private fun cached(date: LocalDate, profile: Profile): DayTimes? {
        val json = prefs.getString(monthKey(YearMonth.from(date), profile), null) ?: return null
        return try {
            val day = JSONObject(json).optJSONArray(date.toString()) ?: return null
            DayTimes(
                date = date,
                fajr = LocalTime.parse(day.getString(0)),
                sunrise = LocalTime.parse(day.getString(1)),
                dhuhr = LocalTime.parse(day.getString(2)),
                asr = LocalTime.parse(day.getString(3)),
                maghrib = LocalTime.parse(day.getString(4)),
                isha = LocalTime.parse(day.getString(5)),
                fromNetwork = true
            )
        } catch (e: Exception) {
            null
        }
    }

    /** Downloads this month and the next if they are not cached yet. Returns true if anything was fetched. */
    suspend fun refresh(profile: Profile, today: LocalDate = LocalDate.now()): Boolean = withContext(Dispatchers.IO) {
        val place = profile.place ?: return@withContext false
        var fetched = false
        if (diyanet.appliesTo(profile)) {
            fetched = runCatching { diyanet.refresh(place, today) }.getOrDefault(false)
        }
        val months = listOf(YearMonth.from(today), YearMonth.from(today).plusMonths(1))
        for (month in months) {
            val key = monthKey(month, profile)
            if (prefs.contains(key)) continue
            val data = fetchMonth(month, profile) ?: continue
            prefs.edit().putString(key, data.toString()).apply()
            fetched = true
        }
        pruneOldMonths(today)
        fetched
    }

    private fun fetchMonth(month: YearMonth, profile: Profile): JSONObject? {
        val place = profile.place ?: return null
        val school = if (profile.madhhab == Madhhab.HANAFI) 1 else 0
        // Only a rounded location (about 1 km) leaves the phone; prayer times do not change at that scale.
        val url = String.format(
            Locale.US,
            "https://api.aladhan.com/v1/calendar/%d/%d?latitude=%.2f&longitude=%.2f&method=%d&school=%d",
            month.year, month.monthValue, place.latitude, place.longitude, profile.method.aladhanId, school
        )
        var conn: HttpURLConnection? = null
        return try {
            conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            if (conn.responseCode != 200) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val days: JSONArray = JSONObject(body).getJSONArray("data")
            // aladhan returns clock times in the PLACE's time zone. Alarms and the UI work in the
            // phone's zone, so convert when they differ (e.g. a manually chosen city abroad).
            val deviceZone = java.time.ZoneId.systemDefault()
            val parser = DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.US)
            val out = JSONObject()
            for (i in 0 until days.length()) {
                val item = days.getJSONObject(i)
                val timings = item.getJSONObject("timings")
                val gDate = LocalDate.parse(item.getJSONObject("date").getJSONObject("gregorian").getString("date"), parser)
                val arr = JSONArray()
                val placeZone = runCatching {
                    java.time.ZoneId.of(item.getJSONObject("meta").getString("timezone"))
                }.getOrNull()
                listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha").forEach { name ->
                    val raw = LocalTime.parse(timings.getString(name).take(5))
                    val local = if (placeZone == null || placeZone.rules == deviceZone.rules) raw
                    else gDate.atTime(raw).atZone(placeZone).withZoneSameInstant(deviceZone).toLocalTime()
                    arr.put(local.toString().take(5))
                }
                out.put(gDate.toString(), arr)
            }
            out
        } catch (e: Exception) {
            Log.w("PrayerTimesRepository", "Month fetch failed: ${e.message}")
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun pruneOldMonths(today: LocalDate) {
        val oldest = YearMonth.from(today).minusMonths(1)
        val editor = prefs.edit()
        prefs.all.keys.forEach { key ->
            val month = runCatching { YearMonth.parse(key.substringAfterLast(',')) }.getOrNull()
            if (month != null && month.isBefore(oldest)) editor.remove(key)
        }
        editor.apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
