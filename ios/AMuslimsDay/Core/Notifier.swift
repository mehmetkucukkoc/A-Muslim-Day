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
            .filter { $0.notify && $0.time > now && !store.isDone($0.id) }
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
