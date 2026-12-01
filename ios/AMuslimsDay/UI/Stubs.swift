import SwiftUI

// Temporary placeholders while the screens are ported one by one.

enum DhikrSection: Int { case tesbihat = 0, duas = 1, dhikr = 2 }

enum Tool: String, CaseIterable, Identifiable {
    case prayerTracker, kaza, khatam, dhikrTracker, esma, zakat, hadith, cevsen, ilmihal, favorites, support, promise
    var id: String { rawValue }
}

enum OnboardingStore {
    private static let prefs = Prefs(name: "core_onboarding")
    static var done: Bool { prefs.bool("done") }
    static func markDone() { prefs.set("done", true) }
}

struct QuranTab: View { var body: some View { Text(L("tab_quran")) } }
struct DhikrTab: View { var body: some View { Text(L("tab_dhikr")) } }
struct ToolsTab: View { var body: some View { Text(L("tools_title")) } }
struct MeView: View { var body: some View { Text(L("me_title")) } }
struct QiblaView: View { @Environment(\.dismiss) var dismiss; var body: some View { Button(L("qibla")) { dismiss() } } }
struct ToolScreen: View { let tool: Tool; @Environment(\.dismiss) var dismiss; var body: some View { Button(tool.rawValue) { dismiss() } } }
struct ContinueReadingCard: View { let dark: Bool; var body: some View { EmptyView() } }
struct CalendarView: View { let hijriAdjust: Int; let plannedFasts: Set<String>; let embedded: Bool; var body: some View { EmptyView() } }
struct CalendarStrip: View { let hijriAdjust: Int; let plannedFasts: Set<String>; let onExpand: () -> Void; var body: some View { EmptyView() } }
struct OnboardingView: View {
    @ObservedObject var model: TodayModel
    let onFinish: () -> Void
    var body: some View { Button(L("ob_start"), action: onFinish) }
}
struct MushafReader: View {
    let startPage: Int
    let onOpenSurah: (Int) -> Void
    let onClose: () -> Void
    var body: some View { Button(L("kh_open_page"), action: onClose) }
}
