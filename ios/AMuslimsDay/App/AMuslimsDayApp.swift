import SwiftUI
import UserNotifications

@main
struct AMuslimsDayApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate
    @StateObject private var lang = Lang.shared
    @StateObject private var theme = ThemeSettings.shared
    @Environment(\.scenePhase) private var phase

    init() { Demo.prepare() }

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(lang)
                .environmentObject(theme)
                .environment(\.locale, lang.effective.locale)
                .environment(\.layoutDirection, lang.effective.isRTL ? .rightToLeft : .leftToRight)
                .preferredColorScheme(theme.colorScheme)
                .dynamicTypeSize(theme.textSize.dynamicType)
                .id(lang.effective.rawValue) // rebuilds every screen when the language changes
        }
        .onChange(of: phase) { p in
            if p == .active {
                ProfileStore.shared.pruneDone()
                AutoBackup.runIfDue()
                Task { await Notifier.rescheduleAll() }
            }
        }
    }
}

final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
        UNUserNotificationCenter.current().delegate = self
        return true
    }

    /// Shows reminders as banners also while the app is open.
    func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification) async -> UNNotificationPresentationOptions {
        [.banner, .sound, .list]
    }
}
