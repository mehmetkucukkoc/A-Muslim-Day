import Foundation

struct HijriDate: Equatable {
    let year: Int
    let month: Int
    let day: Int
}

/// Hijri dates from the Umm al-Qura tables (the same tables Android's ICU uses), shifted by the
/// user's adjustment so the app can follow a local announcement (for example Diyanet in Türkiye).
enum HijriCalendar {
    private static var islamic: Calendar {
        var c = Calendar(identifier: .islamicUmmAlQura)
        c.timeZone = .current
        return c
    }

    static func fromGregorian(_ date: LocalDay, adjust: Int = 0) -> HijriDate {
        let shifted = date.plus(adjust)
        let c = islamic.dateComponents([.year, .month, .day], from: shifted.noon)
        return HijriDate(year: c.year ?? 1448, month: c.month ?? 1, day: c.day ?? 1)
    }

    /// Gregorian date of a Hijri date, honouring the same adjustment.
    static func toGregorian(_ h: HijriDate, adjust: Int = 0) -> LocalDay {
        let d = islamic.date(from: DateComponents(year: h.year, month: h.month, day: h.day, hour: 12)) ?? Date()
        return LocalDay(d).plus(-adjust)
    }

    /// Every day of a Hijri month with its Gregorian date.
    static func monthDays(year: Int, month: Int, adjust: Int = 0) -> [(HijriDate, LocalDay)] {
        var out: [(HijriDate, LocalDay)] = []
        var date = toGregorian(HijriDate(year: year, month: month, day: 1), adjust: adjust)
        // The first of the month may map one day off at the edges; step back to the real first.
        while fromGregorian(date.plus(-1), adjust: adjust).month == month { date = date.plus(-1) }
        while fromGregorian(date, adjust: adjust).month != month && out.count < 3 { date = date.plus(1) }
        while out.count <= 31 {
            let h = fromGregorian(date, adjust: adjust)
            if h.month != month { break }
            out.append((h, date))
            date = date.plus(1)
        }
        return out
    }
}

/// What kind of period the day belongs to. Drives the colour and header of the Today screen.
enum DayMode { case normal, sacredMonths, ramadan, lastTenNights, eidAlFitr, dhulHijjahTen, arafah, eidAlAdha, ashura }

enum HolyNight { case mawlid, raghaib, miraj, baraah, qadr }

enum SacredCalendar {
    /// Days on which fasting is prohibited (tahrimi makruh in the Hanafi school).
    static func isForbiddenFast(_ h: HijriDate) -> Bool {
        (h.month == 10 && h.day == 1) || (h.month == 12 && (10...13).contains(h.day))
    }

    static func isWhiteDay(_ h: HijriDate) -> Bool { (13...15).contains(h.day) && !isForbiddenFast(h) && h.month != 9 }

    static func mode(_ h: HijriDate) -> DayMode {
        if h.month == 9 && h.day >= 21 { return .lastTenNights }
        if h.month == 9 { return .ramadan }
        if h.month == 10 && h.day == 1 { return .eidAlFitr }
        if h.month == 12 && h.day == 9 { return .arafah }
        if h.month == 12 && (10...13).contains(h.day) { return .eidAlAdha }
        if h.month == 12 && h.day <= 8 { return .dhulHijjahTen }
        if h.month == 1 && (9...11).contains(h.day) { return .ashura }
        if h.month == 7 || h.month == 8 { return .sacredMonths }
        return .normal
    }

    /// The holy night that begins on the evening of a date: tomorrowHijri is the next day's Hijri
    /// date and tomorrowIsFriday tells whether that day is a Friday.
    static func holyNightBefore(_ th: HijriDate, tomorrowIsFriday: Bool) -> HolyNight? {
        if th.month == 3 && th.day == 12 { return .mawlid }
        if th.month == 7 && (1...7).contains(th.day) && tomorrowIsFriday { return .raghaib }
        if th.month == 7 && th.day == 27 { return .miraj }
        if th.month == 8 && th.day == 15 { return .baraah }
        if th.month == 9 && th.day == 27 { return .qadr }
        return nil
    }
}
