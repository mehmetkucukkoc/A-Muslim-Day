package com.example.core.data

import android.content.Context
import android.location.Address
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Turns coordinates into a short place label such as "Meram, Konya" or "Lahore", in the language
 * the app is shown in. The old helper built long Turkish addresses ("… Mah., District (Province)"),
 * which did not fit the header and looked wrong outside Türkiye.
 */
object PlaceNamer {

    private const val MAX = 26

    suspend fun shortName(context: Context, latitude: Double, longitude: Double, locale: Locale = Locale.getDefault()): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!Geocoder.isPresent()) return@runCatching null
                @Suppress("DEPRECATION")
                val list = Geocoder(context, locale).getFromLocation(latitude, longitude, 1)
                list?.firstOrNull()?.let { format(it) }
            }.getOrNull()
        }

    fun format(a: Address): String? {
        fun clean(s: String?) = s?.trim()?.takeIf { it.isNotBlank() && !it.all { c -> c.isDigit() } }
        val country = a.countryCode?.uppercase()
        val locality = clean(a.locality)
        val district = clean(a.subAdminArea)
        val region = clean(a.adminArea)
        // In Türkiye the district (ilçe) is what people say; elsewhere the town or city.
        val primary = if (country == "TR") district ?: locality else locality ?: district
        val name = when {
            primary == null -> region ?: clean(a.countryName)
            region != null && !region.equals(primary, ignoreCase = true) && primary.length + region.length + 2 <= MAX -> "$primary, $region"
            else -> primary
        }
        return name?.let { tidy(it) }
    }

    /** Labels saved by the previous version may carry address parts; keep only the first part. */
    fun looksLegacy(name: String): Boolean =
        name.length > MAX || name.contains(" Mah.") || name.contains("(") || name.count { it == ',' } > 1

    fun tidy(name: String): String {
        val noSuffix = name.replace(" Mah.", "").replace(Regex("\\s*\\(.*?\\)"), "").trim()
        return if (noSuffix.length <= MAX) noSuffix else noSuffix.substringBefore(',').trim().take(MAX)
    }

    /** Builds the label from the system geocoder when possible, otherwise tidies the old one. */
    suspend fun relabel(context: Context, latitude: Double, longitude: Double, fallback: String): String =
        shortName(context, latitude, longitude) ?: tidy(fallback)
}
