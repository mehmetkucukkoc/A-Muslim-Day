import SwiftUI

/// Cross-tab navigation: Today items open their own surah or remembrance (as on Android).
@MainActor
final class Router: ObservableObject {
    @Published var tab = 0
    @Published var openTool: Tool?
    @Published var showQibla = false
    @Published var dhikrSection = DhikrSection.tesbihat
    @Published var dhikrFocus: String?
    /// A surah (and verse) a Today item asked the Qur'an tab to open.
    @Published var quranRequest: (surah: Int, verse: Int)?
    @Published var mushafRequest: Int?

    func openQuran(surah: Int, verse: Int = 1) {
        quranRequest = (surah, verse)
        tab = 1
    }

    func openFromToday(_ r: Reminder) {
        switch r.kind {
        case .quran:
            switch r.ruleId {
            case "kahf": openQuran(surah: 18)
            case "baqarah_end": openQuran(surah: 2, verse: 285)
            case "isra_zumar": openQuran(surah: 17)
            case "mulk": openQuran(surah: 67)
            default: tab = 1
            }
        case .dhikr:
            let pair: (DhikrSection, String?)
            switch r.ruleId {
            case "wake_dua": pair = (.duas, "waking")
            case "adhan_dua": pair = (.duas, "adhan")
            case "bedtime": pair = (.duas, "sleeping")
            case "friday_hour": pair = (.duas, nil)
            case "after_prayer_dhikr": pair = (.tesbihat, "@p0")
            case "tesbihat_dhuhr": pair = (.tesbihat, "@p1")
            case "tesbihat_asr": pair = (.tesbihat, "@p2")
            case "tesbihat_maghrib": pair = (.tesbihat, "@p3")
            case "tesbihat_isha": pair = (.tesbihat, "@p4")
            case "friday_salawat": pair = (.dhikr, "salawat")
            case "morning_adhkar": pair = (.dhikr, "@morning")
            case "evening_adhkar": pair = (.dhikr, "@evening")
            default: pair = (.dhikr, nil)
            }
            dhikrSection = pair.0
            dhikrFocus = pair.1
            tab = 2
        default: break
        }
    }
}

struct RootView: View {
    @StateObject private var model = TodayModel()
    @StateObject private var router = Router()
    @ObservedObject private var gratitude = Gratitude.shared
    @ObservedObject private var tour = TourStore.shared
    @State private var onboarded = OnboardingStore.done || ProfileStore.shared.load().place != nil

    var body: some View {
        Group {
            if !onboarded {
                OnboardingView(model: model) {
                    OnboardingStore.markDone()
                    onboarded = true
                }
            } else {
                tabs
            }
        }
        .environmentObject(model)
        .environmentObject(router)
        .task {
            DonationNudge.recordActiveDay()
            // Donations are off on iOS for the first App Store release: with no products loaded every
            // support entry point hides itself. shortcut: re-enable by restoring `await Donations.shared.load()`
            // once the in-app purchases are set up in App Store Connect.
        }
    }

    private var tabs: some View {
        TabView(selection: $router.tab) {
            TodayView()
                .tabItem { Label(L("tab_today"), systemImage: "sun.horizon") }
                .tag(0)
            QuranTab()
                .tabItem { Label(L("tab_quran"), systemImage: "book") }
                .tag(1)
            DhikrTab()
                .tabItem { Label(L("tab_dhikr"), systemImage: "hand.tap") }
                .tag(2)
            ToolsTab()
                .tabItem { Label(L("tools_title"), systemImage: "square.grid.3x3") }
                .tag(3)
            MeView()
                .tabItem { Label(L("tab_me"), systemImage: "person") }
                .tag(4)
        }
        .tint(Sky.ink)
        .fullScreenCover(item: $router.openTool) { tool in
            ToolScreen(tool: tool)
                .environmentObject(model)
                .environmentObject(router)
        }
        .fullScreenCover(isPresented: $router.showQibla) {
            QiblaView().environmentObject(model)
        }
        .overlay(alignment: .bottom) {
            if let shown = gratitude.pending {
                GratitudeCard(shown: shown) { router.openTool = .support }
                    .padding(.bottom, 70)
                    .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
        .animation(.easeOut, value: gratitude.pending)
        // The guided tour comes once the main screen has its times, after the first setup; it can be
        // shown again from the Me tab, which brings the user back to Today for it.
        .overlay {
            if tour.active && router.tab == 0 { TourOverlay() }
        }
        .onChange(of: model.today != nil) { ready in
            if ready && !tour.done && !Demo.on { tour.active = true }
        }
        .onChange(of: tour.active) { on in if on { router.tab = 0 } }
        .onAppear { if model.today != nil && !tour.done && !Demo.on { tour.active = true } }
        .task {
            if Demo.on { router.tab = Demo.tab; return }
            // Location is refreshed on every start when allowed (times follow the traveller);
            // notifications are asked after it, so the two questions never collide.
            if LocationService.shared.hasPermission {
                await model.locate()
            } else if model.profile.place == nil {
                await LocationService.shared.requestPermission()
                await model.locate()
            }
            _ = await Notifier.requestPermission()
            await Notifier.rescheduleAll()
        }
    }
}

struct GratitudeCard: View {
    let shown: Gratitude.Shown
    let onSupport: () -> Void
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 12) {
                Image(systemName: "sparkles").foregroundColor(Sky.sun)
                    .frame(width: 38, height: 38).background(Circle().fill(Sky.sun.opacity(0.16)))
                VStack(alignment: .leading, spacing: 2) {
                    Text(L("gr_title")).font(.system(size: 17, weight: .semibold, design: .serif)).foregroundColor(.white)
                    Text(L(shown.milestone.bodyKey)).font(.system(size: 13)).foregroundColor(.white.opacity(0.78))
                }
                Spacer()
                Button { Gratitude.shared.dismiss() } label: {
                    Image(systemName: "xmark").foregroundColor(.white.opacity(0.6))
                }.accessibilityLabel(L("a11y_close"))
            }
            if shown.askSupport {
                Divider().background(Color.white.opacity(0.1))
                Text(L("gr_tea_line")).font(.system(size: 12)).foregroundColor(.white.opacity(0.78))
                    .fixedSize(horizontal: false, vertical: true)
                HStack {
                    Button("☕ " + L("gr_tea_button")) { Gratitude.shared.dismiss(); onSupport() }
                        .font(.system(size: 13, weight: .semibold)).foregroundColor(Sky.headerBottom)
                        .padding(.horizontal, 14).padding(.vertical, 7)
                        .background(Capsule().fill(Sky.sun))
                    Spacer()
                    Button(L("gr_never")) { DonationNudge.never(); Gratitude.shared.dismiss() }
                        .font(.system(size: 12)).foregroundColor(.white.opacity(0.55))
                }
            }
        }
        .padding(14)
        .background(LinearGradient(colors: [Sky.headerTop, Sky.headerBottom], startPoint: .topLeading, endPoint: .bottomTrailing))
        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: 24).stroke(Color.white.opacity(0.12)))
        .shadow(radius: 10)
        .padding(.horizontal, 16)
    }
}
