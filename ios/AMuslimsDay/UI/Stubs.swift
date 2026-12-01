import SwiftUI

// Temporary placeholders while the screens are ported one by one.



enum OnboardingStore {
    private static let prefs = Prefs(name: "core_onboarding")
    static var done: Bool { prefs.bool("done") }
    static func markDone() { prefs.set("done", true) }
}

struct QiblaView: View { @Environment(\.dismiss) var dismiss; var body: some View { Button(L("qibla")) { dismiss() } } }
struct ContinueReadingCard: View { let dark: Bool; var body: some View { EmptyView() } }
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
struct KhatamView: View { let onBack: () -> Void; var body: some View { Button(L("tool_khatam"), action: onBack) } }
struct ZakatView: View { let onBack: () -> Void; var body: some View { Button(L("tool_zakat"), action: onBack) } }
struct HadithView: View { let onBack: () -> Void; var body: some View { Button(L("tool_hadith"), action: onBack) } }
struct CevsenView: View { let onBack: () -> Void; var body: some View { Button(L("tool_cevsen"), action: onBack) } }
struct IlmihalView: View { let onBack: () -> Void; var body: some View { Button(L("tool_ilmihal"), action: onBack) } }
