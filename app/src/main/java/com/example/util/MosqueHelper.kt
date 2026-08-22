package com.example.util

import com.example.ui.components.NearbyMosque
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object MosqueHelper {

    /**
     * OpenStreetMap Overpass API üzerinden anlık GPS koordinatlarına göre 100% gerçek camileri çeker.
     * Kullanıcı Abditolu, Çumra veya Türkiye'nin neresinde olursa olsun haritadaki resmi cami isimlerini getirir.
     */
    suspend fun fetchLiveMosquesFromOsm(
        lat: Double,
        lon: Double,
        radiusMeters: Int = 10000
    ): List<NearbyMosque> = withContext(Dispatchers.IO) {
        val result = mutableListOf<NearbyMosque>()
        try {
            val query = """
                [out:json][timeout:6];
                (
                  node["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$lat,$lon);
                  way["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$lat,$lon);
                  node["building"="mosque"](around:$radiusMeters,$lat,$lon);
                  way["building"="mosque"](around:$radiusMeters,$lat,$lon);
                );
                out center 20;
            """.trimIndent()

            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val url = URL("https://overpass-api.de/api/interpreter?data=$encodedQuery")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4500
                readTimeout = 4500
                setRequestProperty("User-Agent", "NamazVaktiApp/1.0 (Android)")
            }

            if (conn.responseCode == 200) {
                val responseStr = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(responseStr)
                val elements = json.optJSONArray("elements")

                if (elements != null) {
                    for (i in 0 until elements.length()) {
                        val el = elements.getJSONObject(i)
                        val tags = el.optJSONObject("tags") ?: JSONObject()

                        val rawName = tags.optString("name").takeIf { it.isNotBlank() }
                            ?: tags.optString("name:tr").takeIf { it.isNotBlank() }
                            ?: tags.optString("description").takeIf { it.isNotBlank() }
                            ?: tags.optString("alt_name").takeIf { it.isNotBlank() }

                        val mosqueName = when {
                            rawName != null && !rawName.contains("cami", ignoreCase = true) && !rawName.contains("mescid", ignoreCase = true) -> "$rawName Camii"
                            rawName != null -> rawName
                            else -> "Mahalle Camii"
                        }

                        val mLat = if (el.has("lat")) {
                            el.getDouble("lat")
                        } else {
                            el.optJSONObject("center")?.optDouble("lat")
                        }

                        val mLon = if (el.has("lon")) {
                            el.getDouble("lon")
                        } else {
                            el.optJSONObject("center")?.optDouble("lon")
                        }

                        if (mLat != null && mLon != null) {
                            val district = tags.optString("addr:suburb", tags.optString("addr:district", "Yakın Çevre"))
                            val city = tags.optString("addr:city", tags.optString("addr:province", "Konya"))

                            result.add(
                                NearbyMosque(
                                    id = "osm_${el.optLong("id", (i + 1000).toLong())}",
                                    name = mosqueName,
                                    district = district,
                                    city = city,
                                    latitude = mLat,
                                    longitude = mLon,
                                    isHistorical = tags.has("historic") || tags.has("heritage"),
                                    hasAblution = true,
                                    hasParking = tags.optString("parking") != "no",
                                    hasWomenSection = tags.optString("female") != "no",
                                    hasDisabledAccess = tags.optString("wheelchair") != "no",
                                    features = listOf("Canlı Harita", "5 Vakit Ezan", "Abdesthane", "Cemaat"),
                                    capacity = tags.optString("capacity", "500 Kişilik"),
                                    description = "OpenStreetMap canlı konum verisiyle tespit edilen aktif ibadethane."
                                )
                            )
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Ağ hatasında veya zaman aşımında yerel yedek listeler devreye girer
        }
        result
    }
}
