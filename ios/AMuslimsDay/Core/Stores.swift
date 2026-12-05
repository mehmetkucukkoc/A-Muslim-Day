import Foundation

/// Small helper over UserDefaults with a prefix per store, like Android's SharedPreferences files.
struct Prefs {
    let name: String
    private var d: UserDefaults { .standard }
    private func k(_ key: String) -> String { name + "." + key }

    func string(_ key: String) -> String? { d.string(forKey: k(key)) }
    func int(_ key: String, _ def: Int = 0) -> Int { d.object(forKey: k(key)) == nil ? def : d.integer(forKey: k(key)) }
    func double(_ key: String) -> Double? { d.object(forKey: k(key)) == nil ? nil : d.double(forKey: k(key)) }
    func bool(_ key: String, _ def: Bool = false) -> Bool { d.object(forKey: k(key)) == nil ? def : d.bool(forKey: k(key)) }
    func stringSet(_ key: String) -> Set<String> { Set(d.stringArray(forKey: k(key)) ?? []) }
    func has(_ key: String) -> Bool { d.object(forKey: k(key)) != nil }

    func set(_ key: String, _ v: Any?) {
        if let v = v { d.set(v, forKey: k(key)) } else { d.removeObject(forKey: k(key)) }
    }
    func setSet(_ key: String, _ v: Set<String>) { d.set(Array(v).sorted(), forKey: k(key)) }
    func remove(_ key: String) { d.removeObject(forKey: k(key)) }

    /// Every key of this store, without the prefix.
    var keys: [String] {
        let p = name + "."
        return d.dictionaryRepresentation().keys.filter { $0.hasPrefix(p) }.map { String($0.dropFirst(p.count)) }
    }
    func clear() { keys.forEach { remove($0) } }
}

/// Device-only storage of the profile and of what the user marked as done. No account, no cloud.
final class ProfileStore {
    static let shared = ProfileStore()
    private let prefs = Prefs(name: "core_profile")
    private let done = Prefs(name: "core_done")

    func load() -> Profile {
        var place: Place? = nil
        if let lat = prefs.double("place_lat"), let lng = prefs.double("place_lng") {
            place = Place(name: prefs.string("place_name") ?? "", latitude: lat, longitude: lng,
                          zoneId: prefs.string("place_zone") ?? TimeZone.current.identifier,
                          countryCode: prefs.string("place_country"))
        }
        var p = Profile()
        p.place = place
        p.method = CalcMethod(rawValue: prefs.string("method") ?? "") ?? CalcMethod.forCountry(place?.countryCode)
        p.madhhab = Madhhab(rawValue: prefs.string("madhhab") ?? "") ?? .hanafi
        p.gender = Gender(rawValue: prefs.string("gender") ?? "") ?? .unspecified
        p.density = Density(rawValue: prefs.string("density") ?? "") ?? .standard
        p.hijriAdjust = prefs.int("hijri_adjust")
        p.traveling = prefs.bool("traveling")
        p.excused = prefs.bool("excused")
        p.bedtime = ClockTime(prefs.string("bedtime") ?? "22:30") ?? ClockTime(22, 30)
        p.disabledRules = prefs.stringSet("disabled_rules")
        p.plannedFasts = prefs.stringSet("planned_fasts")
        p.calendar = CalendarType(rawValue: prefs.string("calendar") ?? "") ?? .hijri
        return p
    }

    func save(_ p: Profile) {
        if let pl = p.place {
            prefs.set("place_name", pl.name)
            prefs.set("place_lat", pl.latitude)
            prefs.set("place_lng", pl.longitude)
            prefs.set("place_zone", pl.zoneId)
            prefs.set("place_country", pl.countryCode)
        }
        prefs.set("method", p.method.rawValue)
        prefs.set("madhhab", p.madhhab.rawValue)
        prefs.set("gender", p.gender.rawValue)
        prefs.set("density", p.density.rawValue)
        prefs.set("hijri_adjust", p.hijriAdjust)
        prefs.set("traveling", p.traveling)
        prefs.set("excused", p.excused)
        TrackerStore.shared.setExcused(p.excused)
        prefs.set("bedtime", p.bedtime.text)
        prefs.setSet("disabled_rules", p.disabledRules)
        prefs.set("calendar", p.calendar.rawValue)
        // Keep only upcoming planned fasts.
        let today = LocalDay.today.description
        prefs.setSet("planned_fasts", p.plannedFasts.filter { $0 >= today })
    }

    /// True once the user (not the country default) picked a method or school.
    var customizedRules: Bool {
        get { prefs.bool("customized_rules") }
        set { prefs.set("customized_rules", newValue) }
    }

    var onboarded: Bool {
        get { prefs.bool("onboarded") }
        set { prefs.set("onboarded", newValue) }
    }

    func isDone(_ id: String) -> Bool { done.bool(id) }

    func setDone(_ id: String, _ value: Bool) {
        done.set(id, value ? true : nil)
        // The five obligatory prayers also feed the prayer tracker (ids look like "dhuhr@2026-11-26").
        let parts = id.split(separator: "@", maxSplits: 1).map(String.init)
        if parts.count == 2, let index = TrackerStore.prayerIds.firstIndex(of: parts[0]), let date = LocalDay(iso: parts[1]) {
            TrackerStore.shared.setPrayed(date, index, value)
        }
    }

    /// Drops completion marks older than a week. Ids end with "@yyyy-MM-dd".
    func pruneDone() {
        let cutoff = LocalDay.today.plus(-7).description
        for key in done.keys {
            if let d = key.split(separator: "@").last, String(d) < cutoff { done.remove(key) }
        }
    }
}

/// Per-prayer minute corrections the user can set (−15…+15), applied on top of any source.
enum PrayerOffsets {
    private static let prefs = Prefs(name: "core_prayer_offsets")
    static let limit = 15

    static func get(_ p: Prayer) -> Int { max(-limit, min(limit, prefs.int(p.rawValue))) }
    static func set(_ p: Prayer, _ minutes: Int) { prefs.set(p.rawValue, max(-limit, min(limit, minutes))) }
    static var any: Bool { Prayer.allCases.contains { get($0) != 0 } }
    static func reset() { prefs.clear() }

    static func apply(_ t: DayTimes) -> DayTimes {
        if !any { return t }
        var o = t
        o.fajr = t.fajr.plus(minutes: get(.fajr))
        o.sunrise = t.sunrise.plus(minutes: get(.sunrise))
        o.dhuhr = t.dhuhr.plus(minutes: get(.dhuhr))
        o.asr = t.asr.plus(minutes: get(.asr))
        o.maghrib = t.maghrib.plus(minutes: get(.maghrib))
        o.isha = t.isha.plus(minutes: get(.isha))
        return o
    }
}

/// Device-only history for the prayer tracker and the fasting tracker.
/// Prayers: one bit mask per day (bit 0 = Fajr … bit 4 = Isha). Excused periods are date ranges
/// that neither count nor break a streak. Fasts: a list of missed fasts with a reason.
final class TrackerStore {
    static let shared = TrackerStore()
    static let prayerIds = ["fajr", "dhuhr", "asr", "maghrib", "isha"]
    static let prayerCount = 5
    static let full = 0b11111

    private let prayers = Prefs(name: "core_prayer_log")
    private let fasts = Prefs(name: "core_fast_log")

    func mask(_ d: LocalDay) -> Int { prayers.int(d.description) }
    func isPrayed(_ d: LocalDay, _ p: Int) -> Bool { mask(d) & (1 << p) != 0 }
    func count(_ d: LocalDay) -> Int { mask(d).nonzeroBitCount }

    func setPrayed(_ d: LocalDay, _ p: Int, _ value: Bool) {
        guard (0..<TrackerStore.prayerCount).contains(p) else { return }
        let old = mask(d)
        let new = value ? old | (1 << p) : old & ~(1 << p)
        prayers.set(d.description, new == 0 ? nil : new)
        if new == TrackerStore.full {
            let s = currentStreak(.today)
            if s > bestStreak() { prayers.set("best_streak", s) }
        }
    }

    func setExcused(_ on: Bool, today: LocalDay = .today) {
        let since = prayers.string("excused_since")
        if on && since == nil {
            prayers.set("excused_since", today.description)
        } else if !on, let since = since, let start = LocalDay(iso: since) {
            var ranges = excusedRanges()
            let end = today.plus(-1)
            if !(end < start) { ranges.append((start, end)) }
            prayers.remove("excused_since")
            let encoded = ranges.suffix(60).map { "\($0.0)/\($0.1)" }
            prayers.set("excused_ranges", encoded)
        }
    }

    func isExcused(_ d: LocalDay) -> Bool {
        if let s = prayers.string("excused_since"), let start = LocalDay(iso: s), !(d < start) { return true }
        return excusedRanges().contains { !(d < $0.0) && !($0.1 < d) }
    }

    private func excusedRanges() -> [(LocalDay, LocalDay)] {
        let raw = UserDefaults.standard.stringArray(forKey: "core_prayer_log.excused_ranges") ?? []
        return raw.compactMap { s in
            let p = s.split(separator: "/").map(String.init)
            guard p.count == 2, let a = LocalDay(iso: p[0]), let b = LocalDay(iso: p[1]) else { return nil }
            return (a, b)
        }
    }

    /// Consecutive full days counting back from today; an unfinished today does not break it.
    func currentStreak(_ today: LocalDay) -> Int {
        var day = mask(today) == TrackerStore.full ? today : today.plus(-1)
        var streak = 0
        var guardCount = 0
        while guardCount < 3650 {
            guardCount += 1
            if isExcused(day) {
            } else if mask(day) == TrackerStore.full {
                streak += 1
            } else { break }
            day = day.plus(-1)
        }
        return streak
    }

    func bestStreak() -> Int { max(prayers.int("best_streak"), currentStreak(.today)) }

    /// Share of the obligatory prayers marked as prayed in the last [days] days.
    func completion(_ today: LocalDay, days: Int = 30) -> Int? {
        var possible = 0, done = 0
        for i in 0..<days {
            let d = today.plus(-i)
            if isExcused(d) { continue }
            possible += TrackerStore.prayerCount
            done += count(d)
        }
        return possible == 0 ? nil : Int((Double(done) * 100.0 / Double(possible)).rounded())
    }

    // ---- fasts

    enum Reason: String, CaseIterable, Codable { case illness = "ILLNESS", travel = "TRAVEL", menstruation = "MENSTRUATION", pregnancy = "PREGNANCY", other = "OTHER" }

    struct MissedFast: Codable, Identifiable, Equatable {
        let id: Int64
        let date: String
        let reason: Reason
        var madeUp: String?
    }

    func missedFasts() -> [MissedFast] {
        guard let raw = fasts.string("fasts"), let data = raw.data(using: .utf8),
              let list = try? JSONDecoder().decode([MissedFast].self, from: data) else { return [] }
        return list.sorted { $0.date > $1.date }
    }

    @discardableResult
    func addMissedFast(_ date: LocalDay, _ reason: Reason) -> MissedFast {
        let item = MissedFast(id: Int64(Date().timeIntervalSince1970 * 1000), date: date.description, reason: reason, madeUp: nil)
        save(missedFasts() + [item])
        return item
    }

    func setMadeUp(_ id: Int64, _ date: LocalDay?) {
        save(missedFasts().map { var f = $0; if f.id == id { f.madeUp = date?.description }; return f })
    }

    func removeMissedFast(_ id: Int64) { save(missedFasts().filter { $0.id != id }) }

    private func save(_ list: [MissedFast]) {
        if let data = try? JSONEncoder().encode(list) { fasts.set("fasts", String(data: data, encoding: .utf8)) }
    }
}

/// Saved verses, hadiths, du'as and names (the Android favorites table), kept on the phone.
struct Favorite: Codable, Identifiable, Equatable {
    let id: String       // e.g. "ayah_2_255", "esma_3"
    let type: String     // AYAH, HADITH, DUA, TASBIHAT, CEVSEN, ESMAUL_HUSNA
    let title: String
    let arabic: String
    let meaning: String
    let source: String
    let category: String
    var createdAt: Double = Date().timeIntervalSince1970
}

final class FavoritesStore: ObservableObject {
    static let shared = FavoritesStore()
    private let key = "core_favorites.list"
    @Published private(set) var items: [Favorite] = []

    private init() {
        if let data = UserDefaults.standard.data(forKey: key), let list = try? JSONDecoder().decode([Favorite].self, from: data) {
            items = list
        }
    }

    func contains(_ id: String) -> Bool { items.contains { $0.id == id } }

    func toggle(_ f: Favorite) {
        if contains(f.id) { items.removeAll { $0.id == f.id } } else { items.insert(f, at: 0) }
        save()
    }

    func remove(_ id: String) { items.removeAll { $0.id == id }; save() }

    private func save() {
        if let data = try? JSONEncoder().encode(items) { UserDefaults.standard.set(data, forKey: key) }
    }
}
