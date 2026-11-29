package com.example.core.time

import com.example.core.model.CalcMethod
import com.example.core.model.DayTimes
import com.example.core.model.Madhhab
import com.example.core.model.Place
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/**
 * Offline astronomical prayer times (the widely used PrayTimes algorithm). Used when the
 * network source is unavailable. Results are in the place's local time, using the real UTC
 * offset of that place on that date (daylight saving included).
 */
object PrayerCalculator {

    fun calculate(date: LocalDate, place: Place, method: CalcMethod, madhhab: Madhhab): DayTimes {
        val lat = place.latitude
        val lng = place.longitude
        val offsetHours = place.zone.rules.getOffset(date.atTime(12, 0)).totalSeconds / 3600.0
        val jDate = julian(date.year, date.monthValue, date.dayOfMonth) - lng / (15.0 * 24.0)

        fun midDay(t: Double): Double {
            val eqt = sunPosition(jDate + t).second
            return fixHour(12.0 - eqt)
        }

        fun sunAngleTime(angle: Double, t: Double, ccw: Boolean): Double {
            val decl = sunPosition(jDate + t).first
            val noon = midDay(t)
            val cosT = (-dsin(angle) - dsin(decl) * dsin(lat)) / (dcos(decl) * dcos(lat))
            if (cosT < -1.0 || cosT > 1.0) return Double.NaN
            val hourAngle = darccos(cosT) / 15.0
            return noon + if (ccw) -hourAngle else hourAngle
        }

        fun asrTime(factor: Double, t: Double): Double {
            val decl = sunPosition(jDate + t).first
            val angle = -darccot(factor + dtan(abs(lat - decl)))
            return sunAngleTime(angle, t, ccw = false)
        }

        val asrFactor = if (madhhab == Madhhab.HANAFI) 2.0 else 1.0

        var fajr = sunAngleTime(method.fajrAngle, 5.0 / 24.0, ccw = true)
        val sunrise = sunAngleTime(0.833, 6.0 / 24.0, ccw = true)
        val dhuhr = midDay(12.0 / 24.0)
        val asr = asrTime(asrFactor, 13.0 / 24.0)
        val sunset = sunAngleTime(0.833, 18.0 / 24.0, ccw = false)
        var isha = if (method.ishaMinutes != null) {
            sunset + method.ishaMinutes / 60.0
        } else {
            sunAngleTime(method.ishaAngle, 18.0 / 24.0, ccw = false)
        }

        // High latitudes: when the sun never reaches the angle, use the angle-based portion of the night.
        val night = timeDiff(sunset, sunrise)
        val fajrPortion = method.fajrAngle / 60.0 * night
        if (fajr.isNaN() || timeDiff(fajr, sunrise) > fajrPortion) fajr = sunrise - fajrPortion
        if (method.ishaMinutes == null) {
            val ishaPortion = method.ishaAngle / 60.0 * night
            if (isha.isNaN() || timeDiff(sunset, isha) > ishaPortion) isha = sunset + ishaPortion
        }

        val shift = offsetHours - lng / 15.0
        val adj = adjustments(method)
        return DayTimes(
            date = date,
            fajr = toTime(fajr + shift, adj[0]),
            sunrise = toTime(sunrise + shift, adj[1]),
            dhuhr = toTime(dhuhr + shift, adj[2]),
            asr = toTime(asr + shift, adj[3]),
            maghrib = toTime(sunset + shift, adj[4]),
            isha = toTime(isha + shift, adj[5]),
            fromNetwork = false
        )
    }

    /** Minute adjustments per prayer (fajr, sunrise, dhuhr, asr, maghrib, isha). */
    private fun adjustments(method: CalcMethod): IntArray = when (method) {
        // Approximate Diyanet precautionary minutes (temkin); the network source is exact.
        CalcMethod.TURKEY_DIYANET -> intArrayOf(0, -7, 5, 4, 7, 0)
        else -> intArrayOf(0, 0, 1, 0, 1, 0)
    }

    private fun toTime(hours: Double, extraMinutes: Int): LocalTime {
        val total = ((hours * 60.0).roundToInt() + extraMinutes).mod(24 * 60)
        return LocalTime.of(total / 60, total % 60)
    }

    /** (declination in degrees, equation of time in hours) */
    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = darcsin(dsin(e) * dsin(l))
        return decl to eqt
    }

    private fun julian(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun timeDiff(t1: Double, t2: Double): Double = fixHour(t2 - t1)
    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double): Double = a - 24.0 * floor(a / 24.0)
    private fun rad(d: Double) = d * Math.PI / 180.0
    private fun deg(r: Double) = r * 180.0 / Math.PI
    private fun dsin(d: Double) = sin(rad(d))
    private fun dcos(d: Double) = cos(rad(d))
    private fun dtan(d: Double) = tan(rad(d))
    private fun darcsin(x: Double) = deg(asin(x))
    private fun darccos(x: Double) = deg(acos(x))
    private fun darctan2(y: Double, x: Double) = deg(atan2(y, x))
    private fun darccot(x: Double) = deg(atan(1.0 / x))
}
