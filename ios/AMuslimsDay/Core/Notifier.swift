import Foundation
import UserNotifications

/// Schedules the reminders that are still ahead, recomputed from the rule engine every time, so
/// changed settings, a new place or a new day never leave stale notifications behind.
///
/// iOS cannot wake the app at midnight the way Android's alarms do, so several days are planned at
/// once, up to the system's limit of 64 pending notifications. Every app start refreshes them.
enum Notifier {
    static let maxPending = 60
    static let daysAhead = 6
    private static let prefix = "core."

    static func requestPermission() async -> Bool {
        (try? await UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge])) ?? false
    }

    static func isAuthorized() async -> Bool {
        let s = await UNUserNotificationCenter.current().notificationSettings()
        return s.authorizationStatus == .authorized || s.authorizationStatus == .provisional
    }

    static func rescheduleAll() async {
        let center = UNUserNotificationCenter.current()
        let pending = await center.pendingNotificationRequests()
        center.removePendingNotificationRequests(withIdentifiers: pending.map(\.identifier).filter { $0.hasPrefix(prefix) })

        let store = ProfileStore.shared
        let profile = store.load()
        guard profile.place != nil, await isAuthorized() else { return }

        let now = Date()
        let today = LocalDay.today
        var list: [Reminder] = []
        for i in 0...daysAhead {
            list += CoreRepository.plan(today.plus(i), profile)
        }
        let upcoming = list
            .filter { NotifType.shouldNotify($0) && $0.time > now && !store.isDone($0.id) }
            .sorted { $0.time < $1.time }
            .prefix(maxPending)

        for r in upcoming {
            let content = UNMutableNotificationContent()
            content.title = L(r.title)
            if let d = r.detail { content.body = L(d) }
            // Prayer times arrive as ordinary notifications with the phone's own sound.
            content.sound = r.level.rank <= Level.sunnah.rank ? .default : nil
            if #available(iOS 15.0, *) {
                content.interruptionLevel = r.level.rank <= Level.sunnah.rank ? .active : .passive
            }
            content.threadIdentifier = r.level.rank <= Level.wajib.rank ? "fard" : "sunnah"
            let comps = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute], from: r.time)
            let trigger = UNCalendarNotificationTrigger(dateMatching: comps, repeats: false)
            try? await center.add(UNNotificationRequest(identifier: prefix + r.id, content: content, trigger: trigger))
        }
    }

    /// Removes the notification of something the user already ticked off.
    static func cancel(_ reminderId: String) {
        UNUserNotificationCenter.current().removePendingNotificationRequests(withIdentifiers: [prefix + reminderId])
    }
}


/// Kinds of notification the user can switch on and off one by one in Settings. Each kind covers a
/// set of planner rules. `defaultOn` keeps the behaviour the app had before the switches existed;
/// kinds that are off by default (`optIn`) turn on reminders that are otherwise only listed on the
/// Today screen. Same list as the Android app.
enum NotifType: String, CaseIterable, Identifiable {
    case fard, jumuah, tahajjud, ishraq, duha, awwabin, witr, sunnah, morning, evening, bedtime, fasting, special, kerahat

    var id: String { rawValue }
    var title: String { "nt_" + rawValue }

    var rules: Set<String> {
        switch self {
        case .fard: return ["fajr", "dhuhr", "asr", "maghrib", "isha"]
        case .jumuah: return ["jumuah_prep", "kahf", "friday_hour", "friday_night", "friday_salawat"]
        case .tahajjud: return ["tahajjud"]
        case .ishraq: return ["ishraq"]
        case .duha: return ["duha"]
        case .awwabin: return ["awwabin"]
        case .witr: return ["witr", "taraweeh"]
        case .sunnah: return ["asr_sunnah", "isha_sunnah_before"]
        case .morning: return ["morning_adhkar", "daily_quran"]
        case .evening: return ["evening_adhkar"]
        case .bedtime: return ["bedtime", "mulk", "baqarah_end", "isra_zumar"]
        case .fasting: return ["suhoor", "iftar", "fast_mon", "fast_thu", "fast_white", "arafah_eve", "ashura_eve", "shawwal"]
        case .special: return ["ramadan_eve", "last_ten", "fitr_zakat", "eid_prayer", "qurbani", "holy_night"]
        case .kerahat: return ["kerahat_sunrise", "kerahat_zenith", "kerahat_sunset"]
        }
    }

    var optIn: Bool { [.awwabin, .witr, .sunnah, .morning, .evening].contains(self) }
    var defaultOn: Bool { !optIn }

    private static let prefs = Prefs(name: "core_notif_types")

    static func of(_ ruleId: String) -> NotifType? { allCases.first { $0.rules.contains(ruleId) } }

    var enabled: Bool {
        get { NotifType.prefs.bool(rawValue, defaultOn) }
        nonmutating set { NotifType.prefs.set(rawValue, newValue) }
    }

    /// Whether this reminder should ring the phone, given the user's switches.
    static func shouldNotify(_ r: Reminder) -> Bool {
        guard let type = of(r.ruleId) else { return r.notify }
        return type.enabled && (r.notify || type.optIn)
    }
}
