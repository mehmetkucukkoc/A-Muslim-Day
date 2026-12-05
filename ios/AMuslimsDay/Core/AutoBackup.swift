import Foundation

/// Writes the same backup file as "Back up" into the app's Documents folder on a timer.
/// The folder is visible in the Files app (UIFileSharingEnabled), so iCloud/device backups and the user can reach it.
/// iOS has no reliable background timer, so it runs whenever the app opens or comes to the front and is due.
enum AutoBackup {
    enum Interval: String, CaseIterable {
        case off, h1 = "1h", h3 = "3h", h6 = "6h", h12 = "12h", h24 = "24h", week, month
        var title: String { "ab_" + rawValue }
        var seconds: TimeInterval? {
            switch self {
            case .off: return nil
            case .h1: return 3600
            case .h3: return 3 * 3600
            case .h6: return 6 * 3600
            case .h12: return 12 * 3600
            case .h24: return 24 * 3600
            case .week: return 7 * 86400
            case .month: return 30 * 86400
            }
        }
    }

    private static let prefs = Prefs(name: "core_autobackup")

    static var interval: Interval {
        get { Interval(rawValue: prefs.string("interval") ?? "") ?? .off }
        set { prefs.set("interval", newValue.rawValue) }
    }
    static var last: Date? { prefs.double("last").map { Date(timeIntervalSince1970: $0) } }

    static func isDue(now: Date = Date()) -> Bool {
        guard let s = interval.seconds else { return false }
        guard let l = last else { return true }
        // Daily backups wait for the next day, like Android's "after midnight".
        if interval == .h24 { return !Calendar.current.isDate(l, inSameDayAs: now) }
        return now.timeIntervalSince(l) >= s
    }

    static func runIfDue() {
        guard isDue(),
              let dir = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first else { return }
        // One file, overwritten each time, so the folder does not fill up.
        let url = dir.appendingPathComponent("muslims-day-autobackup.json")
        do {
            try Backup.export().write(to: url, options: .atomic)
            prefs.set("last", Date().timeIntervalSince1970)
        } catch {}
    }
}
