import Foundation

enum Kind { case prayer, fast, quran, dhikr, night, event, warning }

/// One thing to do (or to know) at one moment of the day.
struct Reminder: Identifiable, Equatable {
    let ruleId: String
    let date: LocalDay
    let time: Date
    let title: String      // string key
    let detail: String?    // string key
    let level: Level
    let kind: Kind
    /// Whether a notification is sent; the rest only appear on the Today screen.
    let notify: Bool
    let endTime: Date?
    /// Set on reminders that are "tap to plan" fasts for the given date.
    let fastDate: LocalDay?

    var id: String { "\(ruleId)@\(date)" }

    var isTickable: Bool {
        fastDate == nil && (kind == .prayer || kind == .quran || kind == .dhikr || kind == .night)
    }
}

/// The inputs every rule looks at.
struct DayContext {
    let date: LocalDay
    let today: DayTimes
    let tomorrow: DayTimes
    let yesterday: DayTimes
    let profile: Profile

    var hijri: HijriDate { HijriCalendar.fromGregorian(date, adjust: profile.hijriAdjust) }
    var hijriTomorrow: HijriDate { HijriCalendar.fromGregorian(date.plus(1), adjust: profile.hijriAdjust) }
    var isFriday: Bool { date.isFriday }
    var tomorrowWeekday: Int { date.plus(1).weekday }
    var excused: Bool { profile.excused }
    var traveling: Bool { profile.traveling }
    var male: Bool { profile.gender == .male }
    /// Friday prayer and the Eid prayers apply unless the user said she is a woman.
    var notFemale: Bool { profile.gender != .female }
    var hanafi: Bool { profile.madhhab == .hanafi }
    var ramadan: Bool { hijri.month == 9 }

    /// Fasting today: Ramadan, or a voluntary fast the user planned, never on a prohibited day.
    var fastingToday: Bool {
        !excused && !SacredCalendar.isForbiddenFast(hijri) && (ramadan || profile.plannedFasts.contains(date.description))
    }

    var holyNightTonight: HolyNight? { SacredCalendar.holyNightBefore(hijriTomorrow, tomorrowIsFriday: tomorrowWeekday == 6) }

    func at(_ p: Prayer, _ minutes: Int = 0) -> Date { today.at(p).adding(minutes: minutes) }

    /// Start of the last third of the night that ends at today's Fajr.
    var lastThirdStart: Date {
        let start = yesterday.at(.maghrib)
        let end = today.at(.fajr)
        return end.addingTimeInterval(-end.timeIntervalSince(start) / 3)
    }
}

/// The three times of day in which no prayer is performed (kerahat).
enum Kerahat {
    struct Window { let id: String; let start: Date; let end: Date; let title: String; let detail: String }

    private static let minutes = 45

    static func windows(_ day: DayTimes) -> [Window] {
        let sunrise = day.at(.sunrise), dhuhr = day.at(.dhuhr), maghrib = day.at(.maghrib)
        return [
            Window(id: "kerahat_sunrise", start: sunrise, end: sunrise.adding(minutes: minutes), title: "r_kerahat_sunrise", detail: "r_kerahat_sunrise_d"),
            Window(id: "kerahat_zenith", start: dhuhr.adding(minutes: -minutes), end: dhuhr, title: "r_kerahat_zenith", detail: "r_kerahat_zenith_d"),
            Window(id: "kerahat_sunset", start: maghrib.adding(minutes: -minutes), end: maghrib, title: "r_kerahat_sunset", detail: "r_kerahat_sunset_d"),
        ]
    }

    /// The kerahat window `now` falls in, if any.
    static func current(_ now: Date, _ day: DayTimes) -> Window? {
        windows(day).first { now >= $0.start && now < $0.end }
    }
}

/// Builds the list of reminders for one day. Every rule states its ruling level; the density
/// setting, mode switches and disabled rules filter the result. Same rules as the Android app.
enum DayPlanner {

    static func plan(_ ctx: DayContext, forNotifications: Bool = false) -> [Reminder] {
        var out: [Reminder] = []
        func add(_ id: String, _ time: Date, _ title: String, _ level: Level, _ kind: Kind,
                 notify: Bool = true, detail: String? = nil, end: Date? = nil, fastDate: LocalDay? = nil) {
            out.append(Reminder(ruleId: id, date: ctx.date, time: time, title: title, detail: detail, level: level,
                                kind: kind, notify: notify, endTime: end, fastDate: fastDate))
        }

        let h = ctx.hijri
        let ht = ctx.hijriTomorrow
        let prays = !ctx.excused
        let witrLevel: Level = ctx.hanafi ? .wajib : .sunnahMuakkadah

        // ---- Night and dawn ----
        if prays { add("tahajjud", ctx.lastThirdStart, "r_tahajjud", .nafl, .night, detail: "r_tahajjud_d", end: ctx.at(.fajr)) }
        add("wake_dua", ctx.at(.fajr, -15), "r_wake_dua", .sunnah, .dhikr, notify: false, detail: "r_wake_dua_d")
        if ctx.fastingToday { add("suhoor", ctx.at(.fajr, -45), "r_suhoor", .sunnah, .fast, detail: "r_suhoor_d", end: ctx.at(.fajr)) }
        if prays {
            add("adhan_dua", ctx.at(.fajr), "r_adhan_dua", .sunnah, .dhikr, notify: false, detail: "r_adhan_dua_d")
            add("fajr_sunnah", ctx.at(.fajr), "r_fajr_sunnah", .sunnahMuakkadah, .prayer, notify: false, detail: "r_fajr_sunnah_d")
            add("fajr", ctx.at(.fajr), "r_fajr", .fard, .prayer, end: ctx.at(.sunrise))
            add("after_prayer_dhikr", ctx.at(.fajr, 8), "r_tesbihat_fajr", .sunnah, .dhikr, notify: false, detail: "r_after_prayer_dhikr_d")
            add("fajr_warn", ctx.at(.sunrise, -20), "r_fajr_warn", .fard, .warning, notify: false)
        }
        add("morning_adhkar", ctx.at(.fajr, 20), "r_morning_adhkar", .sunnah, .dhikr, notify: false, detail: "r_morning_adhkar_d")
        add("daily_quran", ctx.at(.fajr, 30), "r_daily_quran", .nafl, .quran, notify: false, detail: "r_daily_quran_d")

        // ---- Forenoon ----
        if prays {
            let ishraq = ctx.at(.sunrise, 45)
            let dhuhrStart = ctx.at(.dhuhr)
            let duha = ishraq.addingTimeInterval(dhuhrStart.timeIntervalSince(ishraq) / 2)
            add("ishraq", ishraq, "r_ishraq", .nafl, .prayer, detail: "r_ishraq_d")
            add("duha", duha, "r_duha", .nafl, .prayer, detail: "r_duha_d", end: dhuhrStart.adding(minutes: -45))
        }

        // ---- Kerahat: times when no prayer is performed (warned 10 minutes ahead) ----
        // Sunrise until the sun has risen (about 45 min), the sun at its zenith before Dhuhr, and the
        // sun yellowing before sunset. The fard Asr of the day may still be prayed in the last one.
        for w in Kerahat.windows(ctx.today) {
            add(w.id, w.start.adding(minutes: -10), w.title, .fard, .warning, detail: w.detail, end: w.end)
        }

        // ---- Friday ----
        let jumuah = ctx.isFriday && ctx.notFemale && !ctx.traveling
        if ctx.isFriday {
            add("kahf", ctx.at(.sunrise, 90), "r_kahf", .sunnah, .quran)
            add("friday_salawat", ctx.at(.sunrise, 100), "r_friday_salawat", .sunnah, .dhikr, notify: false, detail: "r_friday_salawat_d")
            if jumuah { add("jumuah_prep", ctx.at(.dhuhr, -75), "r_jumuah_prep", .sunnah, .prayer) }
            add("friday_hour", ctx.at(.maghrib, -60), "r_friday_hour", .sunnah, .dhikr)
        }

        // ---- Daytime prayers ----
        if prays {
            add("dhuhr_sunnah_before", ctx.at(.dhuhr), jumuah ? "r_jumuah_sunnah_before" : (ctx.hanafi ? "r_dhuhr_sunnah_before" : "r_dhuhr_sunnah_before_2"), .sunnahMuakkadah, .prayer, notify: false, detail: "r_dhuhr_sunnah_before_d")
            if jumuah {
                add("dhuhr", ctx.at(.dhuhr), "r_jumuah", .fard, .prayer, end: ctx.at(.asr))
            } else if ctx.traveling {
                add("dhuhr", ctx.at(.dhuhr), "r_dhuhr_travel", .fard, .prayer, end: ctx.at(.asr))
            } else {
                add("dhuhr", ctx.at(.dhuhr), ctx.hanafi ? "r_dhuhr" : "r_dhuhr_2", .fard, .prayer, end: ctx.at(.asr))
            }
            add("dhuhr_sunnah_after", ctx.at(.dhuhr, 1), jumuah ? "r_jumuah_sunnah_after" : "r_dhuhr_sunnah_after", .sunnahMuakkadah, .prayer, notify: false, detail: jumuah ? "r_jumuah_sunnah_after_d" : nil)
            add("tesbihat_dhuhr", ctx.at(.dhuhr, 12), "r_tesbihat_dhuhr", .sunnah, .dhikr, notify: false, detail: "r_after_prayer_dhikr_d")
            add("daily_dhikr", ctx.at(.dhuhr, 30), "r_daily_dhikr", .sunnah, .dhikr, notify: false, detail: "r_daily_dhikr_d")
            if !ctx.traveling { add("asr_sunnah", ctx.at(.asr), "r_asr_sunnah", .sunnah, .prayer, notify: false, detail: "r_asr_sunnah_d") }
            add("asr", ctx.at(.asr), ctx.traveling ? "r_asr_travel" : "r_asr", .fard, .prayer, detail: ctx.traveling ? nil : "r_asr_d", end: ctx.at(.maghrib))
            add("tesbihat_asr", ctx.at(.asr, 8), "r_tesbihat_asr", .sunnah, .dhikr, notify: false, detail: "r_after_prayer_dhikr_d")
            add("asr_warn", ctx.at(.maghrib, -40), "r_asr_warn", .sunnah, .warning, notify: false)
        }
        add("evening_adhkar", ctx.at(.asr, 30), "r_evening_adhkar", .sunnah, .dhikr, notify: false, detail: "r_evening_adhkar_d")

        // ---- Evening ----
        if ctx.fastingToday { add("iftar", ctx.at(.maghrib), "r_iftar", .sunnah, .fast) }
        if prays {
            add("maghrib", ctx.at(.maghrib), "r_maghrib", .fard, .prayer, end: ctx.at(.isha))
            add("maghrib_sunnah", ctx.at(.maghrib, 1), "r_maghrib_sunnah", .sunnahMuakkadah, .prayer, notify: false)
            add("tesbihat_maghrib", ctx.at(.maghrib, 8), "r_tesbihat_maghrib", .sunnah, .dhikr, notify: false, detail: "r_after_prayer_dhikr_d")
            add("awwabin", ctx.at(.maghrib, 25), "r_awwabin", .nafl, .prayer, notify: false)
            // Hanafi: 4 sunnah (ghayr muakkadah) + 4 fard + 2 sunnah, then witr.
            if ctx.hanafi && !ctx.traveling {
                add("isha_sunnah_before", ctx.at(.isha), "r_isha_sunnah_before", .sunnah, .prayer, notify: false, detail: "r_isha_sunnah_before_d")
            }
            add("isha", ctx.at(.isha), ctx.traveling ? "r_isha_travel" : (ctx.hanafi ? "r_isha" : "r_isha_2"), .fard, .prayer)
            add("isha_sunnah", ctx.at(.isha, 1), "r_isha_sunnah", .sunnahMuakkadah, .prayer, notify: false, detail: "r_isha_sunnah_d")
            add("tesbihat_isha", ctx.at(.isha, 8), "r_tesbihat_isha", .sunnah, .dhikr, notify: false, detail: "r_after_prayer_dhikr_d")
            add("witr", ctx.at(.isha, 10), "r_witr", witrLevel, .prayer, notify: false)
            if ht.month == 9 {
                // Taraweeh is prayed on the nights of Ramadan, starting the evening before the 1st.
                add("taraweeh", ctx.at(.isha, 15), "r_taraweeh", .sunnahMuakkadah, .prayer)
            }
        }
        add("baqarah_end", ctx.at(.isha, 20), "r_baqarah_end", .sunnah, .quran, notify: false, detail: "r_baqarah_end_d")
        add("isra_zumar", ctx.at(.isha, 30), "r_isra_zumar", .sunnah, .quran, notify: false, detail: "r_isra_zumar_d")
        let bed = ctx.date.at(hour: ctx.profile.bedtime.hour, minute: ctx.profile.bedtime.minute)
        add("mulk", bed.adding(minutes: 1), "r_mulk", .sunnah, .quran, notify: false, detail: "r_mulk_d")
        add("bedtime", bed.adding(minutes: -5), "r_bedtime_dhikr", .sunnah, .dhikr, detail: "r_bedtime_dhikr_d")

        // ---- Weekly fasts (reminded the evening before) ----
        let tomorrowFastable = !SacredCalendar.isForbiddenFast(ht) && ht.month != 9 && !ctx.excused
        let eveningSlot = ctx.at(.maghrib, 60)
        let tomorrow = ctx.date.plus(1)
        if tomorrowFastable && ctx.tomorrowWeekday == 2 {
            add("fast_mon", eveningSlot, "r_fast_mon_eve", .sunnah, .fast, fastDate: tomorrow)
        }
        if tomorrowFastable && ctx.tomorrowWeekday == 5 {
            add("fast_thu", eveningSlot, "r_fast_thu_eve", .sunnah, .fast, fastDate: tomorrow)
        }
        if ctx.tomorrowWeekday == 6 {
            add("friday_night", ctx.at(.maghrib, 30), "r_friday_night", .sunnah, .dhikr)
        }

        // ---- Monthly: White Days (13th–15th) ----
        let whiteStart = ht.month == 12 ? 14 : 13
        if tomorrowFastable && ht.day == whiteStart {
            add("fast_white", eveningSlot, "r_fast_white_eve", .sunnah, .fast, detail: "r_fast_white_eve_d", fastDate: tomorrow)
        }

        // ---- Yearly ----
        if ht.month == 9 && ht.day == 1 { add("ramadan_eve", ctx.at(.maghrib, 15), "r_ramadan_eve", .fard, .event) }
        if ctx.ramadan && ht.month == 9 && (21...29).contains(ht.day) && ht.day % 2 == 1 {
            add("last_ten", ctx.at(.isha, 60), "r_last_ten", .sunnah, .night)
        }
        if ctx.ramadan && h.day == 27 { add("fitr_zakat", ctx.date.at(hour: 10, minute: 0), "r_fitr_zakat", .wajib, .event) }
        let eidLevel: Level = ctx.hanafi ? .wajib : .sunnahMuakkadah
        if ctx.notFemale && ((h.month == 10 && h.day == 1) || (h.month == 12 && h.day == 10)) {
            add("eid_prayer", ctx.at(.sunrise, 45), "r_eid_prayer", eidLevel, .prayer)
        }
        if h.month == 10 && h.day == 2 { add("shawwal", ctx.at(.sunrise, 60), "r_shawwal", .sunnah, .fast) }
        if h.month == 12 && h.day == 1 { add("qurbani", ctx.date.at(hour: 10, minute: 0), "r_qurbani", eidLevel, .event) }
        if !ctx.excused && ht.month == 12 && ht.day == 9 { add("arafah_eve", eveningSlot, "r_arafah_eve", .sunnah, .fast, fastDate: tomorrow) }
        if !ctx.excused && ht.month == 1 && ht.day == 9 { add("ashura_eve", eveningSlot, "r_ashura_eve", .sunnah, .fast, fastDate: tomorrow) }

        // Takbir al-Tashriq: after every Fard from Fajr of the 9th to Asr of the 13th of Dhu al-Hijjah.
        if prays && h.month == 12 && (9...13).contains(h.day) {
            let list: [Prayer] = h.day == 13 ? [.fajr, .dhuhr, .asr] : [.fajr, .dhuhr, .asr, .maghrib, .isha]
            for p in list {
                add("tashriq_\(p.rawValue.lowercased())", ctx.at(p, 5), "r_tashriq", ctx.hanafi ? .wajib : .sunnah, .dhikr, notify: false)
            }
        }

        // Holy nights start at Maghrib of the evening before.
        if let night = ctx.holyNightTonight {
            let title: String
            switch night {
            case .mawlid: title = "r_night_mawlid"
            case .raghaib: title = "r_night_raghaib"
            case .miraj: title = "r_night_miraj"
            case .baraah: title = "r_night_baraah"
            case .qadr: title = "r_night_qadr"
            }
            add("holy_night", ctx.at(.maghrib, 10), title, .sunnah, .night)
        }

        return out
            .filter { !forNotifications || $0.level.rank <= ctx.profile.density.maxRank }
            .filter { !ctx.profile.disabledRules.contains($0.ruleId) }
            .sorted { $0.time < $1.time }
    }

    /// Which prayer period "now" falls in, for the header. nil = forenoon (after sunrise).
    static func currentPeriod(_ now: Date, _ today: DayTimes, _ tomorrow: DayTimes) -> (Prayer?, Date) {
        let order: [Prayer] = [.fajr, .sunrise, .dhuhr, .asr, .maghrib, .isha]
        let starts = order.map { ($0, today.at($0)) }
        if now < starts[0].1 { return (.isha, starts[0].1) }
        for i in starts.indices {
            let end = i + 1 < starts.count ? starts[i + 1].1 : tomorrow.at(.fajr)
            if now < end {
                let p = starts[i].0
                return (p == .sunrise ? nil : p, end)
            }
        }
        return (.isha, tomorrow.at(.fajr))
    }

    /// The next prayer start after now (sunrise excluded), possibly tomorrow's Fajr.
    static func nextPrayer(_ now: Date, _ today: DayTimes, _ tomorrow: DayTimes) -> (Prayer, Date) {
        for p in [Prayer.fajr, .dhuhr, .asr, .maghrib, .isha] where today.at(p) > now { return (p, today.at(p)) }
        return (.fajr, tomorrow.at(.fajr))
    }
}

/// One entry point for the screens and the notification scheduler.
enum CoreRepository {
    static func dayContext(_ date: LocalDay, _ profile: Profile = ProfileStore.shared.load()) -> DayContext? {
        let times = PrayerTimesRepository.shared
        guard let today = times.timesFor(date, profile),
              let tomorrow = times.timesFor(date.plus(1), profile),
              let yesterday = times.timesFor(date.plus(-1), profile) else { return nil }
        return DayContext(date: date, today: today, tomorrow: tomorrow, yesterday: yesterday, profile: profile)
    }

    static func plan(_ date: LocalDay, _ profile: Profile = ProfileStore.shared.load()) -> [Reminder] {
        dayContext(date, profile).map { DayPlanner.plan($0, forNotifications: true) } ?? []
    }
}
