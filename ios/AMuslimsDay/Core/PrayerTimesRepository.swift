import Foundation
import CoreLocation

/// Prayer times keyed by date. A whole month is fetched at once from api.aladhan.com (which
/// implements the official methods, Diyanet included) and kept on the phone. When a date is not in
/// the cache, the offline calculator answers, so the app never shows stale times.
final class PrayerTimesRepository {
    static let shared = PrayerTimesRepository()
    private let prefs = Prefs(name: "core_prayer_times")
    let diyanet = DiyanetSource()

    func timesFor(_ date: LocalDay, _ profile: Profile) -> DayTimes? {
        guard let place = profile.place else { return nil }
        let base = diyanetTimes(date, profile)
            ?? cached(date, profile)
            ?? PrayerCalculator.calculate(date: date, place: place, method: profile.method, madhhab: profile.madhhab)
        return PrayerOffsets.apply(base)
    }

    private func diyanetTimes(_ date: LocalDay, _ profile: Profile) -> DayTimes? {
        guard let place = profile.place, diyanet.applies(to: profile), let row = diyanet.cached(date, place) else { return nil }
        return DayTimes(date: date, fajr: row[0], sunrise: row[1], dhuhr: row[2], asr: row[3], maghrib: row[4], isha: row[5], fromNetwork: true)
    }

    private func monthKey(year: Int, month: Int, _ profile: Profile) -> String {
        let place = profile.place!
        let school = profile.madhhab == .hanafi ? 1 : 0
        return String(format: "%.2f,%.2f,%d,%d,%@,%04d-%02d", locale: Locale(identifier: "en_US_POSIX"),
                      place.latitude, place.longitude, profile.method.aladhanId, school, TimeZone.current.identifier, year, month)
    }

    private func cached(_ date: LocalDay, _ profile: Profile) -> DayTimes? {
        guard let json = prefs.string(monthKey(year: date.year, month: date.month, profile)),
              let data = json.data(using: .utf8),
              let obj = try? JSONSerialization.jsonObject(with: data) as? [String: [String]],
              let day = obj[date.description], day.count == 6 else { return nil }
        let t = day.compactMap { ClockTime($0) }
        guard t.count == 6 else { return nil }
        return DayTimes(date: date, fajr: t[0], sunrise: t[1], dhuhr: t[2], asr: t[3], maghrib: t[4], isha: t[5], fromNetwork: true)
    }

    /// Downloads this month and the next if they are not cached yet. Returns true if anything was fetched.
    func refresh(_ profile: Profile, today: LocalDay = .today) async -> Bool {
        guard let place = profile.place else { return false }
        var fetched = false
        if diyanet.applies(to: profile) {
            fetched = await diyanet.refresh(place, today: today)
        }
        let first = today
        let nextMonth = LocalDay(year: first.month == 12 ? first.year + 1 : first.year, month: first.month == 12 ? 1 : first.month + 1, day: 1)
        for (y, m) in [(first.year, first.month), (nextMonth.year, nextMonth.month)] {
            let key = monthKey(year: y, month: m, profile)
            if prefs.has(key) { continue }
            if let json = await fetchMonth(year: y, month: m, profile) {
                prefs.set(key, json)
                fetched = true
            }
        }
        pruneOldMonths(today)
        return fetched
    }

    private func fetchMonth(year: Int, month: Int, _ profile: Profile) async -> String? {
        guard let place = profile.place else { return nil }
        let school = profile.madhhab == .hanafi ? 1 : 0
        // Only a rounded location (about 1 km) leaves the phone; prayer times do not change at that scale.
        let url = String(format: "https://api.aladhan.com/v1/calendar/%d/%d?latitude=%.2f&longitude=%.2f&method=%d&school=%d",
                         locale: Locale(identifier: "en_US_POSIX"), year, month, place.latitude, place.longitude, profile.method.aladhanId, school)
        guard let u = URL(string: url), let data = await Net.get(u),
              let root = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let days = root["data"] as? [[String: Any]] else { return nil }
        var out: [String: [String]] = [:]
        let device = TimeZone.current
        for item in days {
            guard let timings = item["timings"] as? [String: String],
                  let dateObj = item["date"] as? [String: Any],
                  let greg = dateObj["gregorian"] as? [String: Any],
                  let gs = greg["date"] as? String else { continue }
            let p = gs.split(separator: "-").compactMap { Int($0) }
            guard p.count == 3 else { continue }
            let gDate = LocalDay(year: p[2], month: p[1], day: p[0])
            let zoneName = (item["meta"] as? [String: Any])?["timezone"] as? String
            let placeZone = zoneName.flatMap { TimeZone(identifier: $0) }
            var arr: [String] = []
            for name in ["Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha"] {
                guard let raw = ClockTime(String((timings[name] ?? "").prefix(5))) else { continue }
                // aladhan returns clock times in the PLACE's zone; the app works in the phone's zone.
                var local = raw
                if let z = placeZone, z.identifier != device.identifier {
                    var src = Calendar(identifier: .gregorian); src.timeZone = z
                    var dst = Calendar(identifier: .gregorian); dst.timeZone = device
                    if let d = src.date(from: DateComponents(year: gDate.year, month: gDate.month, day: gDate.day, hour: raw.hour, minute: raw.minute)) {
                        let c = dst.dateComponents([.hour, .minute], from: d)
                        local = ClockTime(c.hour ?? raw.hour, c.minute ?? raw.minute)
                    }
                }
                arr.append(local.text)
            }
            if arr.count == 6 { out[gDate.description] = arr }
        }
        guard !out.isEmpty, let data = try? JSONSerialization.data(withJSONObject: out) else { return nil }
        return String(data: data, encoding: .utf8)
    }

    private func pruneOldMonths(_ today: LocalDay) {
        let oldest = today.month == 1 ? String(format: "%04d-12", today.year - 1) : String(format: "%04d-%02d", today.year, today.month - 1)
        for key in prefs.keys {
            if let m = key.split(separator: ",").last, m.count == 7, String(m) < oldest { prefs.remove(key) }
        }
    }

    func clear() { prefs.clear() }
}

/// The exact times published by Diyanet İşleri Başkanlığı for a Turkish district, from the
/// ezanvakti.emushaf.net mirror of Diyanet's tables. Used only in Turkey on the Diyanet method.
final class DiyanetSource {
    private let prefs = Prefs(name: "core_diyanet")
    private static let base = "https://ezanvakti.emushaf.net"
    private static let turkey = TimeZone(identifier: "Europe/Istanbul")!

    func applies(to p: Profile) -> Bool {
        p.method == .turkeyDiyanet && (p.place?.countryCode?.uppercased() == "TR")
    }

    private func pk(_ p: Place) -> String { String(format: "%.2f,%.2f", locale: Locale(identifier: "en_US_POSIX"), p.latitude, p.longitude) }

    func districtLabel(_ place: Place) -> String? { prefs.string("label@" + pk(place)) }

    func cached(_ date: LocalDay, _ place: Place) -> [ClockTime]? {
        guard let id = prefs.string("district@" + pk(place)), let obj = table(id), let arr = obj[date.description] else { return nil }
        let t = arr.compactMap { ClockTime($0) }
        return t.count == 6 ? t : nil
    }

    private func table(_ id: String) -> [String: [String]]? {
        guard let json = prefs.string("times@" + id), let data = json.data(using: .utf8) else { return nil }
        return try? JSONSerialization.jsonObject(with: data) as? [String: [String]]
    }

    func refresh(_ place: Place, today: LocalDay = .today) async -> Bool {
        var id = prefs.string("district@" + pk(place))
        if id == nil { id = await resolveDistrict(place) }
        guard let id = id else { return false }
        let existing = table(id) ?? [:]
        if (0...7).allSatisfy({ existing[today.plus($0).description] != nil }) { return false }
        guard let url = URL(string: "\(DiyanetSource.base)/vakitler/\(id)"), let data = await Net.get(url, accept: "application/json"),
              let days = try? JSONSerialization.jsonObject(with: data) as? [[String: Any]] else { return false }
        var merged = existing
        let device = TimeZone.current
        for d in days {
            guard let ds = d["MiladiTarihKisa"] as? String else { continue }
            let p = ds.split(separator: ".").compactMap { Int($0) }
            guard p.count == 3 else { continue }
            let date = LocalDay(year: p[2], month: p[1], day: p[0])
            var arr: [String] = []
            for key in ["Imsak", "Gunes", "Ogle", "Ikindi", "Aksam", "Yatsi"] {
                guard let raw = ClockTime(String(((d[key] as? String) ?? "").prefix(5))) else { continue }
                var local = raw
                if device.identifier != DiyanetSource.turkey.identifier {
                    var src = Calendar(identifier: .gregorian); src.timeZone = DiyanetSource.turkey
                    var dst = Calendar(identifier: .gregorian); dst.timeZone = device
                    if let dt = src.date(from: DateComponents(year: date.year, month: date.month, day: date.day, hour: raw.hour, minute: raw.minute)) {
                        let c = dst.dateComponents([.hour, .minute], from: dt)
                        local = ClockTime(c.hour ?? raw.hour, c.minute ?? raw.minute)
                    }
                }
                arr.append(local.text)
            }
            if arr.count == 6 { merged[date.description] = arr }
        }
        let cutoff = today.plus(-3).description
        merged = merged.filter { $0.key >= cutoff }
        if let data = try? JSONSerialization.data(withJSONObject: merged) {
            prefs.set("times@" + id, String(data: data, encoding: .utf8))
        }
        return true
    }

    /// Finds the Diyanet district id for a place in Turkey and remembers it.
    private func resolveDistrict(_ place: Place) async -> String? {
        let geocoder = CLGeocoder()
        let loc = CLLocation(latitude: place.latitude, longitude: place.longitude)
        guard let mark = try? await geocoder.reverseGeocodeLocation(loc, preferredLocale: Locale(identifier: "tr_TR")).first,
              let province = mark.administrativeArea else { return nil }
        let district = mark.subAdministrativeArea ?? mark.locality
        guard let cu = URL(string: "\(DiyanetSource.base)/sehirler/2"), let cd = await Net.get(cu, accept: "application/json"),
              let cities = try? JSONSerialization.jsonObject(with: cd) as? [[String: Any]],
              let city = pick(cities, "SehirAdi", "SehirAdiEn", province),
              let cityId = anyString(city["SehirID"]),
              let du = URL(string: "\(DiyanetSource.base)/ilceler/\(cityId)"), let dd = await Net.get(du, accept: "application/json"),
              let districts = try? JSONSerialization.jsonObject(with: dd) as? [[String: Any]] else { return nil }
        let chosen = district.flatMap { pick(districts, "IlceAdi", "IlceAdiEn", $0) }
            ?? pick(districts, "IlceAdi", "IlceAdiEn", province)
            ?? districts.first
        guard let c = chosen, let id = anyString(c["IlceID"]) else { return nil }
        prefs.set("district@" + pk(place), id)
        prefs.set("label@" + pk(place), "\(c["IlceAdi"] as? String ?? ""), \(city["SehirAdi"] as? String ?? "")")
        return id
    }

    private func pick(_ list: [[String: Any]], _ field: String, _ fieldEn: String, _ wanted: String) -> [String: Any]? {
        let target = DiyanetSource.normalize(wanted)
        return list.first {
            DiyanetSource.normalize($0[field] as? String ?? "") == target || DiyanetSource.normalize($0[fieldEn] as? String ?? "") == target
        }
    }

    /// Upper-case, Turkish-aware, without accents or spaces: "Kadıköy" and "KADIKOY" match.
    static func normalize(_ s: String) -> String {
        var u = s.trimmingCharacters(in: .whitespaces).uppercased(with: Locale(identifier: "tr_TR"))
        for (a, b) in [("İ", "I"), ("Ş", "S"), ("Ğ", "G"), ("Ü", "U"), ("Ö", "O"), ("Ç", "C")] { u = u.replacingOccurrences(of: a, with: b) }
        u = u.folding(options: .diacriticInsensitive, locale: Locale(identifier: "en_US_POSIX"))
        return String(u.unicodeScalars.filter { CharacterSet(charactersIn: "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789").contains($0) }.map(Character.init))
    }
}

/// JSON ids may arrive as text or as numbers.
func anyString(_ v: Any?) -> String? {
    if let s = v as? String { return s }
    if let n = v as? NSNumber { return n.stringValue }
    return nil
}

/// Small network helper with the same timeouts as the Android app.
enum Net {
    static let session: URLSession = {
        let c = URLSessionConfiguration.default
        c.timeoutIntervalForRequest = 8
        c.timeoutIntervalForResource = 20
        return URLSession(configuration: c)
    }()

    static func get(_ url: URL, accept: String? = nil, timeout: TimeInterval = 8) async -> Data? {
        var req = URLRequest(url: url, timeoutInterval: timeout)
        if let a = accept { req.setValue(a, forHTTPHeaderField: "Accept") }
        guard let (data, resp) = try? await session.data(for: req), (resp as? HTTPURLResponse)?.statusCode == 200 else { return nil }
        return data
    }
}
