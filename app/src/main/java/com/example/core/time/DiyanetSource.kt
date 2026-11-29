package com.example.core.time

import android.content.Context
import android.location.Geocoder
import android.util.Log
import com.example.core.model.CalcMethod
import com.example.core.model.Place
import com.example.core.model.Profile
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.Normalizer
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The exact times published by Diyanet İşleri Başkanlığı for a Turkish district (ilçe), taken from
 * the ezanvakti.emushaf.net mirror of Diyanet's own tables. Used only when the user is in Turkey and
 * picked the Diyanet method; everywhere else the app keeps calculating with aladhan / offline.
 *
 * The district is found once from the location (province + district names from the geocoder) and
 * remembered; the times are fetched about a month at a time and cached on the phone.
 */
class DiyanetSource(context: Context) {

    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("core_diyanet", Context.MODE_PRIVATE)

    fun appliesTo(profile: Profile): Boolean =
        profile.method == CalcMethod.TURKEY_DIYANET && profile.place?.countryCode.equals("TR", ignoreCase = true)

    /** The district the times come from, e.g. "KADIKÖY, İSTANBUL", once it has been found. */
    fun districtLabel(place: Place): String? = prefs.getString(labelKey(place), null)

    /** Cached Diyanet times for [date], already in the phone's time zone. */
    fun cached(date: LocalDate, place: Place): DayTimesRow? {
        val id = prefs.getString(placeKey(place), null) ?: return null
        val json = prefs.getString(timesKey(id), null) ?: return null
        return runCatching {
            val arr = JSONObject(json).optJSONArray(date.toString()) ?: return null
            DayTimesRow((0 until 6).map { LocalTime.parse(arr.getString(it)) })
        }.getOrNull()
    }

    /**
     * Makes sure the next week is cached. Network and geocoder work; call off the main thread.
     * Returns true when new times were stored.
     */
    fun refresh(place: Place, today: LocalDate = LocalDate.now()): Boolean {
        val id = prefs.getString(placeKey(place), null) ?: resolveDistrict(place) ?: return false
        if ((0L..7L).all { cachedById(id, today.plusDays(it)) }) return false
        val days = fetchJsonArray("$BASE/vakitler/$id") ?: return false
        val parsed = parseTimes(days, ZoneId.systemDefault()) ?: return false
        // Keep what we already have for the last few days, add the new ones.
        val merged = prefs.getString(timesKey(id), null)?.let { runCatching { JSONObject(it) }.getOrNull() } ?: JSONObject()
        parsed.keys().forEach { merged.put(it, parsed.getJSONArray(it)) }
        val cutoff = today.minusDays(3).toString()
        merged.keys().asSequence().toList().filter { it < cutoff }.forEach { merged.remove(it) }
        prefs.edit().putString(timesKey(id), merged.toString()).apply()
        return true
    }

    private fun cachedById(id: String, date: LocalDate): Boolean =
        prefs.getString(timesKey(id), null)?.let { runCatching { JSONObject(it).has(date.toString()) }.getOrNull() } ?: false

    /** Finds the Diyanet district id for a place in Turkey and remembers it. */
    private fun resolveDistrict(place: Place): String? {
        val address = runCatching {
            @Suppress("DEPRECATION")
            Geocoder(app, Locale("tr", "TR")).getFromLocation(place.latitude, place.longitude, 1)?.firstOrNull()
        }.getOrNull() ?: return null
        val province = address.adminArea ?: return null
        val district = address.subAdminArea ?: address.locality

        val cities = fetchJsonArray("$BASE/sehirler/$TURKEY_ID") ?: return null
        val city = pick(cities, "SehirAdi", "SehirAdiEn", province) ?: return null
        val cityId = city.getString("SehirID")
        val districts = fetchJsonArray("$BASE/ilceler/$cityId") ?: return null
        val chosen = district?.let { pick(districts, "IlceAdi", "IlceAdiEn", it) }
            ?: pick(districts, "IlceAdi", "IlceAdiEn", province) // Diyanet's "city centre" entry
            ?: districts.optJSONObject(0) ?: return null
        val id = chosen.getString("IlceID")
        val label = "${chosen.getString("IlceAdi")}, ${city.getString("SehirAdi")}"
        prefs.edit().putString(placeKey(place), id).putString(labelKey(place), label).apply()
        return id
    }

    private fun pick(list: JSONArray, field: String, fieldEn: String, wanted: String): JSONObject? {
        val target = normalize(wanted)
        for (i in 0 until list.length()) {
            val o = list.getJSONObject(i)
            if (normalize(o.optString(field)) == target || normalize(o.optString(fieldEn)) == target) return o
        }
        return null
    }

    private fun fetchJsonArray(url: String): JSONArray? {
        var conn: HttpURLConnection? = null
        return try {
            conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("Accept", "application/json")
            if (conn.responseCode != 200) return null
            JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
        } catch (e: Exception) {
            Log.w("DiyanetSource", "Request failed: ${e.message}")
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun placeKey(place: Place) = "district@" + String.format(Locale.US, "%.2f,%.2f", place.latitude, place.longitude)
    private fun labelKey(place: Place) = "label@" + String.format(Locale.US, "%.2f,%.2f", place.latitude, place.longitude)
    private fun timesKey(id: String) = "times@$id"

    /** Six clock times in order: Fajr (imsak), sunrise, Dhuhr, Asr, Maghrib, Isha. */
    data class DayTimesRow(val times: List<LocalTime>)

    companion object {
        private const val BASE = "https://ezanvakti.emushaf.net"
        private const val TURKEY_ID = "2"
        private val TURKEY: ZoneId = ZoneId.of("Europe/Istanbul")
        private val DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.US)

        /** Upper-case, Turkish-aware, without accents or spaces: "Kadıköy" and "KADIKOY" match. */
        fun normalize(s: String): String {
            val upper = s.trim().uppercase(Locale("tr", "TR"))
                .replace('İ', 'I').replace('Ş', 'S').replace('Ğ', 'G')
                .replace('Ü', 'U').replace('Ö', 'O').replace('Ç', 'C')
            return Normalizer.normalize(upper, Normalizer.Form.NFD)
                .replace(Regex("\\p{M}+"), "")
                .replace(Regex("[^A-Z0-9]"), "")
        }

        /**
         * Turns the /vakitler response into date → [fajr, sunrise, dhuhr, asr, maghrib, isha] ("HH:mm"),
         * converted from Turkey time to [deviceZone] when the phone is set to another zone.
         */
        fun parseTimes(days: JSONArray, deviceZone: ZoneId): JSONObject? = runCatching {
            val out = JSONObject()
            for (i in 0 until days.length()) {
                val d = days.getJSONObject(i)
                val date = LocalDate.parse(d.getString("MiladiTarihKisa"), DATE)
                val arr = JSONArray()
                listOf("Imsak", "Gunes", "Ogle", "Ikindi", "Aksam", "Yatsi").forEach { key ->
                    val raw = LocalTime.parse(d.getString(key).take(5))
                    val local = if (deviceZone.rules == TURKEY.rules) raw
                    else date.atTime(raw).atZone(TURKEY).withZoneSameInstant(deviceZone).toLocalTime()
                    arr.put(local.toString().take(5))
                }
                out.put(date.toString(), arr)
            }
            out
        }.getOrNull()
    }
}
