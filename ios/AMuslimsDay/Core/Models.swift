import Foundation

/// A civil date without a time (the Android app's LocalDate).
struct LocalDay: Hashable, Comparable, Codable, CustomStringConvertible {
    let year: Int
    let month: Int
    let day: Int

    static var cal: Calendar {
        var c = Calendar(identifier: .gregorian)
        c.timeZone = .current
        return c
    }

    init(year: Int, month: Int, day: Int) {
        self.year = year; self.month = month; self.day = day
    }

    init(_ date: Date) {
        let c = LocalDay.cal.dateComponents([.year, .month, .day], from: date)
        self.init(year: c.year!, month: c.month!, day: c.day!)
    }

    static var today: LocalDay { LocalDay(Date()) }

    /// "yyyy-MM-dd"
    init?(iso: String) {
        let p = iso.split(separator: "-").compactMap { Int($0) }
        guard p.count == 3 else { return nil }
        self.init(year: p[0], month: p[1], day: p[2])
    }

    var description: String { String(format: "%04d-%02d-%02d", year, month, day) }

    /// Noon of this day in the phone's zone; a safe anchor for date arithmetic.
    var noon: Date { at(hour: 12, minute: 0) }

    func at(hour: Int, minute: Int) -> Date {
        LocalDay.cal.date(from: DateComponents(year: year, month: month, day: day, hour: hour, minute: minute))!
    }

    func plus(_ days: Int) -> LocalDay { LocalDay(LocalDay.cal.date(byAdding: .day, value: days, to: noon)!) }

    /// 1 = Sunday … 7 = Saturday (Calendar convention).
    var weekday: Int { LocalDay.cal.component(.weekday, from: noon) }
    var isFriday: Bool { weekday == 6 }

    /// Days since 1970-01-01, like LocalDate.toEpochDay().
    var epochDay: Int {
        var c = Calendar(identifier: .gregorian)
        c.timeZone = TimeZone(identifier: "UTC")!
        let d = c.date(from: DateComponents(year: year, month: month, day: day))!
        return Int(floor(d.timeIntervalSince1970 / 86400))
    }

    var daysInMonth: Int { LocalDay.cal.range(of: .day, in: .month, for: noon)!.count }

    static func < (a: LocalDay, b: LocalDay) -> Bool { a.description < b.description }
}

/// A clock time "HH:mm".
struct ClockTime: Hashable, Codable {
    var hour: Int
    var minute: Int

    init(_ hour: Int, _ minute: Int) {
        let total = ((hour * 60 + minute) % 1440 + 1440) % 1440
        self.hour = total / 60; self.minute = total % 60
    }

    init?(_ s: String) {
        let p = s.prefix(5).split(separator: ":").compactMap { Int($0) }
        guard p.count == 2 else { return nil }
        self.init(p[0], p[1])
    }

    var text: String { String(format: "%02d:%02d", hour, minute) }
    func plus(minutes: Int) -> ClockTime { ClockTime(hour, minute + minutes) }
}

/// The five daily prayers plus sunrise, in the order they occur.
enum Prayer: String, CaseIterable, Codable {
    case fajr = "FAJR", sunrise = "SUNRISE", dhuhr = "DHUHR", asr = "ASR", maghrib = "MAGHRIB", isha = "ISHA"
}

/// Ruling level of a reminder; drives notification importance and filtering.
enum Level: Int, Codable {
    case fard = 0, wajib = 1, sunnahMuakkadah = 2, sunnah = 3, nafl = 4, adab = 5
    var rank: Int { rawValue }
}

enum Madhhab: String, CaseIterable, Codable { case hanafi = "HANAFI", shafii = "SHAFII", maliki = "MALIKI", hanbali = "HANBALI" }

enum Gender: String, CaseIterable, Codable { case male = "MALE", female = "FEMALE", unspecified = "UNSPECIFIED" }

/// How many reminders the user wants.
enum Density: String, CaseIterable, Codable {
    case essential = "ESSENTIAL", standard = "STANDARD", complete = "COMPLETE"
    var maxRank: Int {
        switch self {
        case .essential: return Level.wajib.rank
        case .standard: return Level.sunnah.rank
        case .complete: return Level.adab.rank
        }
    }
}

/// Prayer time calculation methods; aladhanId is the method id on api.aladhan.com.
enum CalcMethod: String, CaseIterable, Codable {
    case mwl = "MWL", isna = "ISNA", egypt = "EGYPT", ummAlQura = "UMM_AL_QURA", karachi = "KARACHI",
         turkeyDiyanet = "TURKEY_DIYANET", indonesiaKemenag = "INDONESIA_KEMENAG"

    var aladhanId: Int {
        switch self {
        case .mwl: return 3
        case .isna: return 2
        case .egypt: return 5
        case .ummAlQura: return 4
        case .karachi: return 1
        case .turkeyDiyanet: return 13
        case .indonesiaKemenag: return 20
        }
    }
    var fajrAngle: Double {
        switch self {
        case .mwl: return 18
        case .isna: return 15
        case .egypt: return 19.5
        case .ummAlQura: return 18.5
        case .karachi: return 18
        case .turkeyDiyanet: return 18
        case .indonesiaKemenag: return 20
        }
    }
    var ishaAngle: Double {
        switch self {
        case .mwl: return 17
        case .isna: return 15
        case .egypt: return 17.5
        case .ummAlQura: return 0
        case .karachi: return 18
        case .turkeyDiyanet: return 17
        case .indonesiaKemenag: return 18
        }
    }
    var ishaMinutes: Int? { self == .ummAlQura ? 90 : nil }

    var labelKey: String {
        switch self {
        case .mwl: return "method_mwl"
        case .isna: return "method_isna"
        case .egypt: return "method_egypt"
        case .ummAlQura: return "method_umm_al_qura"
        case .karachi: return "method_karachi"
        case .turkeyDiyanet: return "method_turkey"
        case .indonesiaKemenag: return "method_kemenag"
        }
    }

    /// Default method for a country (ISO 3166 alpha-2), falling back to Muslim World League.
    static func forCountry(_ code: String?) -> CalcMethod {
        switch code?.uppercased() {
        case "TR": return .turkeyDiyanet
        case "ID": return .indonesiaKemenag
        case "PK", "IN", "BD", "AF": return .karachi
        case "EG", "SD", "LY": return .egypt
        case "SA", "YE": return .ummAlQura
        case "US", "CA": return .isna
        default: return .mwl
        }
    }
}

/// Default school of jurisprudence suggested for a country. The user can always change it.
func defaultMadhhab(for code: String?) -> Madhhab {
    switch code?.uppercased() {
    case "ID", "MY", "BN", "SO", "EG", "YE": return .shafii
    case "MA", "DZ", "TN", "LY", "MR", "NG", "SN", "ML", "NE", "SD": return .maliki
    case "SA", "QA": return .hanbali
    default: return .hanafi
    }
}

struct Place: Codable, Equatable {
    var name: String
    var latitude: Double
    var longitude: Double
    var zoneId: String = TimeZone.current.identifier
    var countryCode: String? = nil

    var zone: TimeZone { TimeZone(identifier: zoneId) ?? .current }
}

/// Prayer times for one civil date, as clock times in the phone's zone.
struct DayTimes: Equatable {
    let date: LocalDay
    var fajr: ClockTime
    var sunrise: ClockTime
    var dhuhr: ClockTime
    var asr: ClockTime
    var maghrib: ClockTime
    var isha: ClockTime
    let fromNetwork: Bool

    func timeOf(_ p: Prayer) -> ClockTime {
        switch p {
        case .fajr: return fajr
        case .sunrise: return sunrise
        case .dhuhr: return dhuhr
        case .asr: return asr
        case .maghrib: return maghrib
        case .isha: return isha
        }
    }

    func at(_ p: Prayer) -> Date {
        let t = timeOf(p)
        return date.at(hour: t.hour, minute: t.minute)
    }
}

/// Everything about the user that changes which reminders apply. Stored only on the device.
struct Profile: Equatable {
    var place: Place? = nil
    var method: CalcMethod = .mwl
    var madhhab: Madhhab = .hanafi
    var gender: Gender = .unspecified
    var density: Density = .standard
    /// Days added to the computed Hijri date to match the local announcement (-2..+2).
    var hijriAdjust: Int = 0
    var traveling: Bool = false
    /// Menstruation / postnatal bleeding: prayer and fasting reminders pause.
    var excused: Bool = false
    var bedtime: ClockTime = ClockTime(22, 30)
    /// Rule ids the user switched off individually.
    var disabledRules: Set<String> = []
    /// Gregorian dates the user said "yes" to a voluntary fast (yyyy-MM-dd).
    var plannedFasts: Set<String> = []
    /// Which calendar leads on the Today screen; the other one is shown small underneath.
    var calendar: CalendarType = .hijri
}

enum CalendarType: String, CaseIterable, Codable { case hijri = "HIJRI", gregorian = "GREGORIAN" }

extension Date {
    func adding(minutes: Int) -> Date { addingTimeInterval(TimeInterval(minutes * 60)) }
    private static let hmFormatter: DateFormatter = {
        let f = DateFormatter()
        f.dateFormat = "HH:mm"
        f.locale = Locale(identifier: "en_US_POSIX")
        return f
    }()
    var hm: String {
        Date.hmFormatter.timeZone = .current
        return Date.hmFormatter.string(from: self)
    }
    var localDay: LocalDay { LocalDay(self) }
}
