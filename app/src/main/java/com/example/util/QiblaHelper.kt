package com.example.util

import kotlin.math.*

object QiblaHelper {

    // Coordinates of the Kaaba in Mecca
    const val MECCA_LATITUDE = 21.422487
    const val MECCA_LONGITUDE = 39.826206

    /**
     * Calculates the Qibla bearing (0°..360° clockwise from True North)
     * using the Great Circle / Spherical Trigonometry formula.
     */
    fun calculateQiblaBearing(userLat: Double, userLng: Double): Float {
        val lat1 = Math.toRadians(userLat)
        val lon1 = Math.toRadians(userLng)
        val lat2 = Math.toRadians(MECCA_LATITUDE)
        val lon2 = Math.toRadians(MECCA_LONGITUDE)

        val dLon = lon2 - lon1

        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)

        val initialBearing = Math.toDegrees(atan2(y, x))
        val normalizedBearing = (initialBearing + 360) % 360
        return normalizedBearing.toFloat()
    }

    /**
     * Calculates direct distance to Kaaba in kilometers.
     */
    fun calculateDistanceToKaaba(userLat: Double, userLng: Double): Int {
        val r = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(MECCA_LATITUDE - userLat)
        val dLon = Math.toRadians(MECCA_LONGITUDE - userLng)

        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(userLat)) * cos(Math.toRadians(MECCA_LATITUDE)) *
                sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).toInt()
    }
}
