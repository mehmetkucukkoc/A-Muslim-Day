package com.example.core.ui

import kotlinx.coroutines.launch
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import com.example.util.LocationHelper
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import android.Manifest
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.util.CityLocation
import com.example.util.QiblaHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.NumberFormat
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------- Nearby mosques

data class Mosque(val name: String?, val latitude: Double, val longitude: Double, val meters: Int)

/** Mosques near a point, from OpenStreetMap (Overpass API). Names are shown as mapped, never invented. */
object MosqueFinder {
    const val RADIUS_M = 5000

    /**
     * Public Overpass servers, asked all at once; the first good answer wins. The main server
     * (overpass-api.de) now refuses many clients with "406", so it is only one of several.
     */
    private val SERVERS = listOf(
        "https://maps.mail.ru/osm/tools/overpass/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter",
        "https://overpass.private.coffee/api/interpreter",
        "https://overpass-api.de/api/interpreter"
    )
    private const val UA = "MuslimaninBirGunu/1.0 (Android prayer-times app)"
    private val MOSQUE_NAME = Regex("cami|camii|mescid|mosque|masjid|mesjid|masjed|مسجد|جامع", RegexOption.IGNORE_CASE)
    private val background = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** null = nothing answered (no connection); empty = no mosque within the radius. */
    suspend fun near(lat: Double, lon: Double, radius: Int = RADIUS_M): List<Mosque>? = withContext(Dispatchers.IO) {
        // The search area is centred on a rounded point (about 100 m), not the exact position;
        // it reaches a little further so nothing at the edge is lost, then results are cut at [radius].
        val qLat = String.format(java.util.Locale.US, "%.3f", lat)
        val qLon = String.format(java.util.Locale.US, "%.3f", lon)
        val around = "(around:${radius + 200},$qLat,$qLon)"
        val names = "[Cc]ami|[Mm]escid|[Mm]osque|[Mm]asjid|[Mm]esjid|[Mm]asjed|مسجد|جامع"
        val q = "[out:json][timeout:20];(" +
            "nwr[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"]$around;" +
            "nwr[\"building\"=\"mosque\"]$around;" +
            "nwr[\"amenity\"=\"place_of_worship\"][\"name\"~\"$names\"]$around;" +
            ");out center tags 300;"
        val query = "?data=" + URLEncoder.encode(q, "UTF-8")

        // Slow servers keep running in the background and are simply ignored once one has answered.
        val answers = Channel<List<Mosque>?>(Channel.UNLIMITED)
        SERVERS.forEach { server ->
            background.launch { answers.send(runCatching { parse(get(server + query), lat, lon, radius) }.getOrNull()) }
        }
        val fromOverpass = withTimeoutOrNull(22_000) {
            var result: List<Mosque>? = null
            var heard = 0
            while (result == null && heard < SERVERS.size) {
                result = answers.receive()
                heard++
            }
            result
        }
        fromOverpass ?: runCatching { nominatim(lat, lon, radius) }.getOrNull()
    }

    /** Fallback: OpenStreetMap's search service, limited to a box around the point. */
    private fun nominatim(lat: Double, lon: Double, radius: Int): List<Mosque> {
        val dLat = radius / 111_320.0
        val dLon = radius / (111_320.0 * kotlin.math.cos(Math.toRadians(lat)).coerceAtLeast(0.1))
        val box = String.format(java.util.Locale.US, "%.4f,%.4f,%.4f,%.4f", lon - dLon, lat + dLat, lon + dLon, lat - dLat)
        val found = ArrayList<Mosque>()
        for (term in listOf("mosque", "cami")) {
            val url = "https://nominatim.openstreetmap.org/search?format=jsonv2&extratags=1&bounded=1&limit=50&viewbox=$box&q=" + URLEncoder.encode(term, "UTF-8")
            val arr = runCatching { org.json.JSONArray(get(url)) }.getOrNull() ?: continue
            for (k in 0 until arr.length()) {
                val o = arr.getJSONObject(k)
                val la = o.optString("lat").toDoubleOrNull() ?: continue
                val lo = o.optString("lon").toDoubleOrNull() ?: continue
                val m = distanceMeters(lat, lon, la, lo)
                if (m > radius) continue
                val name = o.optString("name").ifBlank { null }
                // Free-text search also returns churches and shops: keep only places mapped as a
                // mosque, or whose name says so.
                val extra = o.optJSONObject("extratags")
                val isMosque = extra?.optString("religion") == "muslim" ||
                    extra?.optString("building") == "mosque" ||
                    (name != null && MOSQUE_NAME.containsMatchIn(name))
                if (!isMosque) continue
                found += Mosque(name, la, lo, m)
            }
        }
        return dedupe(found)
    }

    private fun get(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        return try {
            conn.connectTimeout = 8000
            conn.readTimeout = 20000
            conn.setRequestProperty("User-Agent", UA)
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("Accept-Language", java.util.Locale.getDefault().language)
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    /** The same mosque is often mapped twice (a point and the building outline): keep one per 40 m. */
    private fun dedupe(found: List<Mosque>): List<Mosque> {
        val kept = ArrayList<Mosque>()
        for (m in found.sortedWith(compareBy({ it.name == null }, { it.meters }))) {
            if (kept.none { distanceMeters(it.latitude, it.longitude, m.latitude, m.longitude) < 40 }) kept += m
        }
        return kept.sortedBy { it.meters }
    }

    private fun parse(body: String, lat: Double, lon: Double, radius: Int): List<Mosque> {
        val els = JSONObject(body).getJSONArray("elements")
        val found = ArrayList<Mosque>()
        for (i in 0 until els.length()) {
            val e = els.getJSONObject(i)
            val tags = e.optJSONObject("tags") ?: JSONObject()
            // A church or temple matched only by a building tag is not a mosque.
            val religion = tags.optString("religion")
            if (religion.isNotBlank() && religion != "muslim") continue
            val center = e.optJSONObject("center")
            val la = if (e.has("lat")) e.getDouble("lat") else center?.optDouble("lat") ?: continue
            val lo = if (e.has("lon")) e.getDouble("lon") else center?.optDouble("lon") ?: continue
            val m = distanceMeters(lat, lon, la, lo)
            if (m > radius) continue
            val name = tags.optString("name").ifBlank { tags.optString("name:tr") }.ifBlank { tags.optString("name:en") }.ifBlank { null }
            found += Mosque(name, la, lo, m)
        }
        return dedupe(found)
    }

    fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
        return (r * 2 * atan2(sqrt(a), sqrt(1 - a))).roundToInt()
    }
}

@Composable
fun MosquesToolScreen(place: CityLocation, hasPlace: Boolean, onOpenQibla: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var loading by remember { mutableStateOf(true) }
    var mosques by remember { mutableStateOf<List<Mosque>?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    var center by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    LaunchedEffect(attempt, place.latitude, place.longitude) {
        loading = true
        // "Nearest" means nearest to where the phone is now, not to the saved city centre.
        val here = if (hasLocationPermission(context)) {
            runCatching { withTimeoutOrNull(9000) { LocationHelper.getCurrentLocation(context) } }.getOrNull()
        } else null
        val c = when {
            here != null -> here.latitude to here.longitude
            hasPlace -> place.latitude to place.longitude
            else -> null
        }
        center = c
        mosques = c?.let { MosqueFinder.near(it.first, it.second) }
        loading = false
    }
    ToolScaffold(
        title = stringResource(R.string.tool_mosques),
        onBack = onBack,
        subtitle = stringResource(R.string.mosques_radius, MosqueFinder.RADIUS_M / 1000)
    ) {
        when {
            loading -> item {
                Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Sky.Ink) }
            }
            center == null -> item { EmptyState(stringResource(R.string.mosques_no_location)) }
            mosques == null -> item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    EmptyState(stringResource(R.string.mosques_error))
                    TextButton(onClick = { attempt++ }) { Text(stringResource(R.string.kit_retry), color = Sky.Ink) }
                }
            }
            mosques!!.isEmpty() -> item { EmptyState(stringResource(R.string.mosques_empty)) }
            else -> items(mosques!!) { m ->
                KitCard(onClick = { openMap(context, m) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(m.name ?: stringResource(R.string.mosque_unnamed), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(distanceText(m.meters), fontSize = 13.sp, color = Sky.Muted)
                        }
                        IconButton(onClick = { openMap(context, m) }) {
                            Icon(Icons.Outlined.Directions, contentDescription = stringResource(R.string.kit_open_maps), tint = Sky.Teal)
                        }
                    }
                }
            }
        }
        item {
            Column(Modifier.padding(16.dp)) {
                PrimaryButton(stringResource(R.string.qibla), onClick = onOpenQibla)
            }
        }
        item { NoteText(stringResource(R.string.mosques_osm)) }
    }
}

private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

@Composable
private fun distanceText(meters: Int): String =
    if (meters < 1000) stringResource(R.string.distance_m, meters)
    else stringResource(R.string.distance_km, NumberFormat.getNumberInstance().apply { maximumFractionDigits = 1 }.format(meters / 1000.0))

private fun openMap(context: Context, m: Mosque) {
    val label = Uri.encode(m.name ?: context.getString(R.string.mosque_unnamed))
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:${m.latitude},${m.longitude}?q=${m.latitude},${m.longitude}($label)"))
    runCatching { context.startActivity(intent) }
}

// The qibla compass lives in QiblaScreen.kt.
