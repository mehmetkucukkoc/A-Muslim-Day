import Foundation

/// Offline astronomical prayer times (the PrayTimes algorithm), line for line the Android
/// calculator. Used when the network source is unavailable. Results are clock times in the place's
/// zone using that zone's real UTC offset on that date (daylight saving included).
enum PrayerCalculator {

    static func calculate(date: LocalDay, place: Place, method: CalcMethod, madhhab: Madhhab) -> DayTimes {
        let lat = place.latitude
        let lng = place.longitude
        var cal = Calendar(identifier: .gregorian)
        cal.timeZone = place.zone
        let noonInPlace = cal.date(from: DateComponents(year: date.year, month: date.month, day: date.day, hour: 12)) ?? date.noon
        let offsetHours = Double(place.zone.secondsFromGMT(for: noonInPlace)) / 3600.0
        let jDate = julian(date.year, date.month, date.day) - lng / (15.0 * 24.0)

        func midDay(_ t: Double) -> Double {
            let eqt = sunPosition(jDate + t).eqt
            return fixHour(12.0 - eqt)
        }

        func sunAngleTime(_ angle: Double, _ t: Double, ccw: Bool) -> Double {
            let decl = sunPosition(jDate + t).decl
            let noon = midDay(t)
            let cosT = (-dsin(angle) - dsin(decl) * dsin(lat)) / (dcos(decl) * dcos(lat))
            if cosT < -1.0 || cosT > 1.0 { return .nan }
            let hourAngle = darccos(cosT) / 15.0
            return noon + (ccw ? -hourAngle : hourAngle)
        }

        func asrTime(_ factor: Double, _ t: Double) -> Double {
            let decl = sunPosition(jDate + t).decl
            let angle = -darccot(factor + dtan(abs(lat - decl)))
            return sunAngleTime(angle, t, ccw: false)
        }

        let asrFactor = madhhab == .hanafi ? 2.0 : 1.0

        var fajr = sunAngleTime(method.fajrAngle, 5.0 / 24.0, ccw: true)
        let sunrise = sunAngleTime(0.833, 6.0 / 24.0, ccw: true)
        let dhuhr = midDay(12.0 / 24.0)
        let asr = asrTime(asrFactor, 13.0 / 24.0)
        let sunset = sunAngleTime(0.833, 18.0 / 24.0, ccw: false)
        var isha: Double
        if let m = method.ishaMinutes {
            isha = sunset + Double(m) / 60.0
        } else {
            isha = sunAngleTime(method.ishaAngle, 18.0 / 24.0, ccw: false)
        }

        // High latitudes: when the sun never reaches the angle, use the angle-based portion of the night.
        let night = timeDiff(sunset, sunrise)
        let fajrPortion = method.fajrAngle / 60.0 * night
        if fajr.isNaN || timeDiff(fajr, sunrise) > fajrPortion { fajr = sunrise - fajrPortion }
        if method.ishaMinutes == nil {
            let ishaPortion = method.ishaAngle / 60.0 * night
            if isha.isNaN || timeDiff(sunset, isha) > ishaPortion { isha = sunset + ishaPortion }
        }

        let shift = offsetHours - lng / 15.0
        let adj = adjustments(method)
        let raw = DayTimes(
            date: date,
            fajr: toTime(fajr + shift, adj[0]),
            sunrise: toTime(sunrise + shift, adj[1]),
            dhuhr: toTime(dhuhr + shift, adj[2]),
            asr: toTime(asr + shift, adj[3]),
            maghrib: toTime(sunset + shift, adj[4]),
            isha: toTime(isha + shift, adj[5]),
            fromNetwork: false
        )
        return convertZone(raw, from: place.zone)
    }

    /// The calculator works in the place's zone; the app and the alarms work in the phone's zone.
    static func convertZone(_ t: DayTimes, from zone: TimeZone) -> DayTimes {
        let device = TimeZone.current
        if zone.identifier == device.identifier { return t }
        var src = Calendar(identifier: .gregorian)
        src.timeZone = zone
        var dst = Calendar(identifier: .gregorian)
        dst.timeZone = device
        func conv(_ c: ClockTime) -> ClockTime {
            guard let d = src.date(from: DateComponents(year: t.date.year, month: t.date.month, day: t.date.day, hour: c.hour, minute: c.minute)) else { return c }
            let comps = dst.dateComponents([.hour, .minute], from: d)
            return ClockTime(comps.hour ?? c.hour, comps.minute ?? c.minute)
        }
        return DayTimes(date: t.date, fajr: conv(t.fajr), sunrise: conv(t.sunrise), dhuhr: conv(t.dhuhr),
                        asr: conv(t.asr), maghrib: conv(t.maghrib), isha: conv(t.isha), fromNetwork: t.fromNetwork)
    }

    /// Minute adjustments per prayer (fajr, sunrise, dhuhr, asr, maghrib, isha).
    private static func adjustments(_ method: CalcMethod) -> [Int] {
        // Approximate Diyanet precautionary minutes (temkin); the network source is exact.
        method == .turkeyDiyanet ? [0, -7, 5, 4, 7, 0] : [0, 0, 1, 0, 1, 0]
    }

    private static func toTime(_ hours: Double, _ extra: Int) -> ClockTime {
        let total = Int((hours * 60.0).rounded()) + extra
        return ClockTime(0, ((total % 1440) + 1440) % 1440)
    }

    private static func sunPosition(_ jd: Double) -> (decl: Double, eqt: Double) {
        let d = jd - 2451545.0
        let g = fixAngle(357.529 + 0.98560028 * d)
        let q = fixAngle(280.459 + 0.98564736 * d)
        let l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        let e = 23.439 - 0.00000036 * d
        let ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        let eqt = q / 15.0 - fixHour(ra)
        let decl = darcsin(dsin(e) * dsin(l))
        return (decl, eqt)
    }

    private static func julian(_ year: Int, _ month: Int, _ day: Int) -> Double {
        var y = Double(year)
        var m = Double(month)
        if m <= 2 { y -= 1; m += 12 }
        let a = floor(y / 100.0)
        let b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + Double(day) + b - 1524.5
    }

    private static func timeDiff(_ t1: Double, _ t2: Double) -> Double { fixHour(t2 - t1) }
    private static func fixAngle(_ a: Double) -> Double { a - 360.0 * floor(a / 360.0) }
    private static func fixHour(_ a: Double) -> Double { a - 24.0 * floor(a / 24.0) }
    private static func rad(_ d: Double) -> Double { d * .pi / 180.0 }
    private static func deg(_ r: Double) -> Double { r * 180.0 / .pi }
    private static func dsin(_ d: Double) -> Double { sin(rad(d)) }
    private static func dcos(_ d: Double) -> Double { cos(rad(d)) }
    private static func dtan(_ d: Double) -> Double { tan(rad(d)) }
    private static func darcsin(_ x: Double) -> Double { deg(asin(x)) }
    private static func darccos(_ x: Double) -> Double { deg(acos(x)) }
    private static func darctan2(_ y: Double, _ x: Double) -> Double { deg(atan2(y, x)) }
    private static func darccot(_ x: Double) -> Double { deg(atan(1.0 / x)) }
}
