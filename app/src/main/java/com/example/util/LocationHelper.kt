package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): CityLocation? {
        var detectedLocation: Location? = null

        // 1. Google Play Services Fused Location Provider - Active High Accuracy Request
        try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()

            detectedLocation = withTimeoutOrNull(5000L) {
                suspendCancellableCoroutine<Location?> { cont ->
                    fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                        .addOnSuccessListener { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                        .addOnCanceledListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
            }

            // 1b. Fallback to Fused lastLocation if active request timed out or returned null
            if (detectedLocation == null) {
                detectedLocation = withTimeoutOrNull(2000L) {
                    suspendCancellableCoroutine<Location?> { cont ->
                        fusedClient.lastLocation
                            .addOnSuccessListener { loc ->
                                if (cont.isActive) cont.resume(loc)
                            }
                            .addOnFailureListener {
                                if (cont.isActive) cont.resume(null)
                            }
                    }
                }
            }
        } catch (_: Exception) {}

        // 2. Fallback to Android Native LocationManager
        if (detectedLocation == null) {
            try {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                if (locationManager != null) {
                    // Check last known locations
                    val providers = listOf(
                        LocationManager.GPS_PROVIDER,
                        LocationManager.NETWORK_PROVIDER,
                        LocationManager.PASSIVE_PROVIDER
                    )

                    for (provider in providers) {
                        if (locationManager.isProviderEnabled(provider)) {
                            val lastLoc = locationManager.getLastKnownLocation(provider)
                            if (lastLoc != null) {
                                if (detectedLocation == null || lastLoc.accuracy < (detectedLocation?.accuracy ?: Float.MAX_VALUE)) {
                                    detectedLocation = lastLoc
                                }
                            }
                        }
                    }

                    // If still null, request single update from available provider
                    if (detectedLocation == null) {
                        val activeProvider = when {
                            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                            else -> null
                        }

                        if (activeProvider != null) {
                            detectedLocation = withTimeoutOrNull(4000L) {
                                suspendCancellableCoroutine<Location?> { cont ->
                                    val listener = object : LocationListener {
                                        override fun onLocationChanged(location: Location) {
                                            locationManager.removeUpdates(this)
                                            if (cont.isActive) cont.resume(location)
                                        }
                                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                                        override fun onProviderEnabled(provider: String) {}
                                        override fun onProviderDisabled(provider: String) {
                                            if (cont.isActive) cont.resume(null)
                                        }
                                    }

                                    try {
                                        locationManager.requestSingleUpdate(activeProvider, listener, Looper.getMainLooper())
                                    } catch (_: Exception) {
                                        if (cont.isActive) cont.resume(null)
                                    }

                                    cont.invokeOnCancellation {
                                        try {
                                            locationManager.removeUpdates(listener)
                                        } catch (_: Exception) {}
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        // 4. If location found, resolve details and return CityLocation
        return if (detectedLocation != null) {
            getLocationDetails(context, detectedLocation.latitude, detectedLocation.longitude)
        } else {
            null
        }
    }

    fun getLocationDetails(context: Context, latitude: Double, longitude: Double): CityLocation {
        var cityName: String? = null
        var neighborhoodName: String? = null
        var districtName: String? = null
        var provinceName: String? = null
        var countryCode: String? = null

        try {
            val geocoder = Geocoder(context, com.example.core.i18n.AppLanguage.locale(context))
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(latitude, longitude, 3)
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 3)
            }

            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                countryCode = addr.countryCode?.trim()?.uppercase()
                val subLocality = addr.subLocality?.trim()?.takeIf { it.isNotBlank() } // Mahalle (örn: Abditolu)
                val thoroughfare = addr.thoroughfare?.trim()?.takeIf { it.isNotBlank() } // Sokak / Cadde / Mahalle
                val feature = addr.featureName?.trim()?.takeIf { it.isNotBlank() && !it.all { ch -> ch.isDigit() } }
                val subAdmin = addr.subAdminArea?.trim()?.takeIf { it.isNotBlank() } // İlçe (örn: Çumra, Akşehir, Meram)
                val admin = addr.adminArea?.trim()?.takeIf { it.isNotBlank() } // İl (örn: Konya)
                val locality = addr.locality?.trim()?.takeIf { it.isNotBlank() } // Şehir / Belde

                neighborhoodName = subLocality ?: feature ?: thoroughfare
                districtName = subAdmin ?: locality
                provinceName = admin

                // Short label ("Meram, Konya", "Lahore"); the long form below is only a fallback.
                cityName = com.example.core.data.PlaceNamer.format(addr) ?: when {
                    !neighborhoodName.isNullOrBlank() && !districtName.isNullOrBlank() && !provinceName.isNullOrBlank() -> {
                        if (neighborhoodName.contains("mah", ignoreCase = true)) {
                            "$neighborhoodName, $districtName"
                        } else {
                            "$neighborhoodName, $districtName"
                        }
                    }
                    !neighborhoodName.isNullOrBlank() && !districtName.isNullOrBlank() -> {
                        "$neighborhoodName, $districtName"
                    }
                    !districtName.isNullOrBlank() && !provinceName.isNullOrBlank() && !districtName.equals(provinceName, ignoreCase = true) -> {
                        "$districtName ($provinceName)"
                    }
                    !districtName.isNullOrBlank() -> districtName
                    !provinceName.isNullOrBlank() -> provinceName
                    !locality.isNullOrBlank() -> locality
                    else -> null
                }
            }
        } catch (_: Exception) {}

        if (cityName.isNullOrBlank()) {
            val closestCity = findClosestDefaultCity(latitude, longitude)
            cityName = closestCity.name
            districtName = closestCity.district
            provinceName = closestCity.province
        }

        return CityLocation(
            name = cityName,
            latitude = latitude,
            longitude = longitude,
            neighborhood = neighborhoodName,
            district = districtName,
            province = provinceName,
            countryCode = countryCode
        )
    }

    fun findClosestDefaultCity(lat: Double, lng: Double): CityLocation {
        var closest = PrayerTimesCalculator.defaultCities[0]
        var minDistance = Double.MAX_VALUE

        for (city in PrayerTimesCalculator.defaultCities) {
            val d = calculateDistance(lat, lng, city.latitude, city.longitude)
            if (d < minDistance) {
                minDistance = d
                closest = city
            }
        }
        return closest
    }

    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth's radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
