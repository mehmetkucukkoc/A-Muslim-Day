package com.example.core.data

import android.content.Context
import com.example.core.model.CalcMethod
import com.example.core.model.CalendarType
import com.example.core.model.Density
import com.example.core.model.Gender
import com.example.core.model.Madhhab
import com.example.core.model.Place
import com.example.core.model.Profile
import java.time.LocalDate
import java.time.LocalTime

/** Device-only storage of the profile and of what the user marked as done. No account, no cloud. */
class ProfileStore(context: Context) {

    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("core_profile", Context.MODE_PRIVATE)
    private val done = app.getSharedPreferences("core_done", Context.MODE_PRIVATE)
    private val tracker by lazy { TrackerStore(app) }

    fun load(): Profile {
        val place = if (prefs.contains("place_lat")) {
            Place(
                name = prefs.getString("place_name", "") ?: "",
                latitude = prefs.getFloat("place_lat", 0f).toDouble(),
                longitude = prefs.getFloat("place_lng", 0f).toDouble(),
                zoneId = prefs.getString("place_zone", null) ?: java.time.ZoneId.systemDefault().id,
                countryCode = prefs.getString("place_country", null)
            )
        } else {
            legacyPlace()
        }
        return Profile(
            place = place,
            method = enumOr(prefs.getString("method", null), CalcMethod.forCountry(place?.countryCode)),
            madhhab = enumOr(prefs.getString("madhhab", null), Madhhab.HANAFI),
            gender = enumOr(prefs.getString("gender", null), Gender.UNSPECIFIED),
            density = enumOr(prefs.getString("density", null), Density.STANDARD),
            hijriAdjust = prefs.getInt("hijri_adjust", 0),
            traveling = prefs.getBoolean("traveling", false),
            excused = prefs.getBoolean("excused", false),
            bedtime = runCatching { LocalTime.parse(prefs.getString("bedtime", "22:30")) }.getOrDefault(LocalTime.of(22, 30)),
            disabledRules = prefs.getStringSet("disabled_rules", emptySet())?.toSet() ?: emptySet(),
            plannedFasts = prefs.getStringSet("planned_fasts", emptySet())?.toSet() ?: emptySet(),
            calendar = enumOr(prefs.getString("calendar", null), CalendarType.HIJRI)
        )
    }

    fun save(profile: Profile) {
        val e = prefs.edit()
        profile.place?.let {
            e.putString("place_name", it.name)
            e.putFloat("place_lat", it.latitude.toFloat())
            e.putFloat("place_lng", it.longitude.toFloat())
            e.putString("place_zone", it.zoneId)
            e.putString("place_country", it.countryCode)
        }
        e.putString("method", profile.method.name)
        e.putString("madhhab", profile.madhhab.name)
        e.putString("gender", profile.gender.name)
        e.putString("density", profile.density.name)
        e.putInt("hijri_adjust", profile.hijriAdjust)
        e.putBoolean("traveling", profile.traveling)
        e.putBoolean("excused", profile.excused)
        tracker.setExcused(profile.excused)
        e.putString("bedtime", profile.bedtime.toString())
        e.putStringSet("disabled_rules", profile.disabledRules)
        e.putString("calendar", profile.calendar.name)
        // Keep only upcoming planned fasts.
        val today = LocalDate.now().toString()
        e.putStringSet("planned_fasts", profile.plannedFasts.filter { it >= today }.toSet())
        e.apply()
    }

    /** True once the user (not the country default) picked a method or school. */
    var customizedRules: Boolean
        get() = prefs.getBoolean("customized_rules", false)
        set(value) = prefs.edit().putBoolean("customized_rules", value).apply()

    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(value) = prefs.edit().putBoolean("onboarded", value).apply()

    fun isDone(reminderId: String): Boolean = done.getBoolean(reminderId, false)

    fun setDone(reminderId: String, value: Boolean) {
        done.edit().putBoolean(reminderId, value).apply()
        // The five obligatory prayers also feed the prayer tracker (ids look like "dhuhr@2026-11-26").
        val rule = reminderId.substringBefore('@')
        val index = TrackerStore.PRAYER_IDS.indexOf(rule)
        val date = runCatching { LocalDate.parse(reminderId.substringAfterLast('@')) }.getOrNull()
        if (index >= 0 && date != null) tracker.setPrayed(date, index, value)
    }

    /** Drops completion marks older than a week. Ids end with "@yyyy-MM-dd". */
    fun pruneDone() {
        val cutoff = LocalDate.now().minusDays(7).toString()
        val e = done.edit()
        done.all.keys.forEach { key -> if (key.substringAfterLast('@') < cutoff) e.remove(key) }
        e.apply()
    }

    /** The previous version of the app stored the city here; reuse it so users keep their location. */
    private fun legacyPlace(): Place? {
        val old = app.getSharedPreferences("prayer_alarm_prefs", Context.MODE_PRIVATE)
        val name = old.getString("city_name", null) ?: return null
        return Place(
            name = name,
            latitude = old.getFloat("city_lat", 41.0082f).toDouble(),
            longitude = old.getFloat("city_lng", 28.9784f).toDouble(),
            countryCode = null
        )
    }

    private inline fun <reified T : Enum<T>> enumOr(value: String?, fallback: T): T =
        value?.let { v -> enumValues<T>().firstOrNull { it.name == v } } ?: fallback
}
