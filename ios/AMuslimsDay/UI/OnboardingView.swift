import SwiftUI

enum OnboardingStore {
    private static let prefs = Prefs(name: "core_onboarding")
    static var done: Bool { prefs.bool("done") }
    static func markDone() { prefs.set("done", true) }
}

private let obGold = Color(hex: 0xFFD27A)

/// Three short steps before any permission is asked: what the app promises, the two choices that
/// change the times and reminders, and why location and notifications are needed.
struct OnboardingView: View {
    @ObservedObject var model: TodayModel
    let onFinish: () -> Void
    @State private var step = 0
    private let steps = 4

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                ZStack {
                    if step > 0 {
                        Button { withAnimation { step -= 1 } } label: {
                            Image(systemName: "chevron.backward").foregroundColor(.white).frame(width: 40, height: 40)
                                .background(Circle().fill(Color.white.opacity(0.08))).overlay(Circle().stroke(Color.white.opacity(0.12)))
                        }
                        .accessibilityLabel(L("tool_back"))
                    }
                }
                .frame(width: 40, height: 40)
                HStack(spacing: 6) {
                    ForEach(0..<steps, id: \.self) { i in
                        Capsule().fill(i <= step ? obGold : Color.white.opacity(0.16)).frame(height: 4)
                    }
                }
                .padding(.horizontal, 14)
                ZStack(alignment: .trailing) {
                    if step < steps - 1 {
                        Button(L("ob_skip")) { withAnimation { step = steps - 1 } }
                            .font(.system(size: 14, weight: .medium)).foregroundColor(.white.opacity(0.7))
                    }
                }
                .frame(width: 64, alignment: .trailing)
            }
            .padding(.top, 12).padding(.bottom, 4)

            ScrollView {
                VStack(spacing: 0) {
                    switch step {
                    case 0: welcome
                    case 1: prefs
                    case 2: calendarStep
                    default: permissions
                    }
                }
                .padding(.bottom, 12)
                .id(step)
                .transition(.asymmetric(insertion: .move(edge: .trailing).combined(with: .opacity), removal: .opacity))
            }

            Button {
                if step < steps - 1 { withAnimation { step += 1 } } else { finish() }
            } label: {
                Text(L(step < steps - 1 ? "ob_next" : "ob_start")).font(.system(size: 16, weight: .semibold)).foregroundColor(Color(hex: 0x14204A))
                    .frame(maxWidth: .infinity).frame(height: 56).background(Capsule().fill(obGold))
            }
            .padding(.bottom, 12)
        }
        .padding(.horizontal, 22)
        .background(LinearGradient(colors: [Color(hex: 0x0E1735), Color(hex: 0x1A2757), Color(hex: 0x262C66)], startPoint: .top, endPoint: .bottom).ignoresSafeArea())
    }

    /// The questions come only now, one after the other: location, then notifications.
    private func finish() {
        Task {
            await LocationService.shared.requestPermission()
            await model.locate()
            _ = await Notifier.requestPermission()
            await Notifier.rescheduleAll()
            onFinish()
        }
    }

    private var welcome: some View {
        VStack(spacing: 0) {
            Emblem(icon: "moon.stars")
            Text(L("intro_app_name").uppercased()).font(.system(size: 12, weight: .semibold)).tracking(2).foregroundColor(obGold)
            Title(text: L("ob_welcome_title")).padding(.top, 10)
            BodyText(text: L("ob_welcome_body")).padding(.top, 10)
            VStack(spacing: 10) {
                HStack(spacing: 10) {
                    PromiseTile(icon: "nosign", text: L("promise_point_no_ads"))
                    PromiseTile(icon: "hand.raised", text: L("promise_point_no_subs"))
                }
                HStack(spacing: 10) {
                    PromiseTile(icon: "person.crop.circle.badge.xmark", text: L("promise_point_no_account"))
                    PromiseTile(icon: "iphone", text: L("promise_point_no_tracking"))
                }
            }
            .padding(.top, 22)
        }
    }

    private var prefs: some View {
        let p = model.profile
        return VStack(spacing: 0) {
            Emblem(icon: "slider.horizontal.3", size: 170)
            Title(text: L("ob_prefs_title"))
            BodyText(text: L("ob_prefs_body")).padding(.top, 8)
            Label(text: L("set_madhhab")).padding(.top, 20)
            LazyVGrid(columns: [GridItem(.flexible(), spacing: 10), GridItem(.flexible(), spacing: 10)], spacing: 10) {
                ForEach(Madhhab.allCases, id: \.self) { m in
                    ChoiceCard(title: madhhabName(m), icon: nil, selected: m == p.madhhab) { var q = p; q.madhhab = m; model.saveProfile(q) }
                }
            }
            Text(L(p.madhhab == .hanafi ? "madhhab_hanafi_d" : "madhhab_others_d")).font(.system(size: 13)).foregroundColor(.white.opacity(0.6))
                .multilineTextAlignment(.center).padding(.top, 10).padding(.bottom, 18)
            Label(text: L("set_gender"))
            HStack(spacing: 10) {
                ForEach(Gender.allCases, id: \.self) { g in
                    ChoiceCard(title: genderName(g), icon: g == .male ? "figure.stand" : g == .female ? "figure.stand.dress" : "person",
                               selected: g == p.gender) { var q = p; q.gender = g; model.saveProfile(q) }
                }
            }
            Text(L("ob_method_note")).font(.system(size: 13)).foregroundColor(.white.opacity(0.55)).multilineTextAlignment(.center).padding(.top, 18)
        }
    }

    /// Which calendar leads on the Today screen; the other is shown small underneath.
    private var calendarStep: some View {
        let p = model.profile
        return VStack(spacing: 0) {
            Emblem(icon: "calendar", size: 170)
            Title(text: L("ob_calendar_title"))
            BodyText(text: L("ob_calendar_body")).padding(.top, 8)
            HStack(spacing: 10) {
                ForEach(CalendarType.allCases, id: \.self) { c in
                    ChoiceCard(title: calendarName(c), icon: nil, selected: c == p.calendar) { var q = p; q.calendar = c; model.saveProfile(q) }
                }
            }
            .padding(.top, 20)
            Text(L(p.calendar == .hijri ? "calendar_hijri_d" : "calendar_gregorian_d")).font(.system(size: 13)).foregroundColor(.white.opacity(0.6))
                .multilineTextAlignment(.center).padding(.top, 14)
        }
    }

    private var permissions: some View {
        VStack(spacing: 12) {
            Emblem(icon: "bell.badge")
            Title(text: L("ob_perm_title")).padding(.bottom, 10)
            PermissionCard(icon: "location", text: L("ob_perm_location"))
            PermissionCard(icon: "bell", text: L("ob_perm_notif"))
        }
    }
}

private struct Emblem: View {
    let icon: String
    var size: CGFloat = 240
    @State private var pulse = false
    var body: some View {
        ZStack {
            Circle().fill(RadialGradient(colors: [obGold.opacity(0.24), .clear], center: .center, startRadius: 0, endRadius: size * 0.46))
                .frame(width: size * 0.92, height: size * 0.92).scaleEffect(pulse ? 1.06 : 0.9)
            Circle().stroke(Color.white.opacity(0.1)).frame(width: size * 0.66, height: size * 0.66)
            Circle().stroke(obGold.opacity(0.18)).frame(width: size * 0.52, height: size * 0.52)
            Circle().fill(LinearGradient(colors: [Color(hex: 0x34418A), Color(hex: 0x18214D)], startPoint: .topLeading, endPoint: .bottomTrailing))
                .overlay(Circle().stroke(obGold.opacity(0.6), lineWidth: 1.5)).frame(width: size * 0.4, height: size * 0.4)
            Image(systemName: icon).font(.system(size: size * 0.16)).foregroundColor(obGold)
            Circle().fill(obGold.opacity(pulse ? 0.9 : 0.25)).frame(width: 6, height: 6).offset(x: -size * 0.36, y: -size * 0.26)
            Circle().fill(obGold.opacity(pulse ? 0.25 : 0.9)).frame(width: 4, height: 4).offset(x: size * 0.33, y: -size * 0.33)
            Circle().fill(obGold.opacity(pulse ? 0.9 : 0.25)).frame(width: 5, height: 5).offset(x: size * 0.4, y: size * 0.18)
        }
        .frame(maxWidth: .infinity).frame(height: size)
        .onAppear { withAnimation(.easeInOut(duration: 2.6).repeatForever(autoreverses: true)) { pulse = true } }
    }
}

private struct Title: View {
    let text: String
    var body: some View {
        Text(text).font(.system(size: 32, weight: .semibold, design: .serif)).foregroundColor(.white).multilineTextAlignment(.center).frame(maxWidth: .infinity)
    }
}

private struct BodyText: View {
    let text: String
    var body: some View {
        Text(text).font(.system(size: 15)).foregroundColor(.white.opacity(0.72)).multilineTextAlignment(.center).padding(.horizontal, 8).frame(maxWidth: .infinity)
    }
}

private struct Label: View {
    let text: String
    var body: some View {
        Text(text.uppercased()).font(.system(size: 11, weight: .semibold)).tracking(1.2).foregroundColor(.white.opacity(0.5))
            .frame(maxWidth: .infinity, alignment: .leading).padding(.leading, 4).padding(.bottom, 10)
    }
}

private struct PromiseTile: View {
    let icon: String
    let text: String
    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Image(systemName: icon).font(.system(size: 19)).foregroundColor(obGold).frame(width: 40, height: 40)
                .background(RoundedRectangle(cornerRadius: 12).fill(obGold.opacity(0.15)))
            Text(text).font(.system(size: 14, weight: .medium)).foregroundColor(.white)
        }
        .padding(16).frame(maxWidth: .infinity, minHeight: 120, alignment: .topLeading)
        .background(RoundedRectangle(cornerRadius: 22).fill(Color.white.opacity(0.06)))
        .overlay(RoundedRectangle(cornerRadius: 22).stroke(Color.white.opacity(0.08)))
    }
}

private struct ChoiceCard: View {
    let title: String
    let icon: String?
    let selected: Bool
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            VStack(spacing: 8) {
                if let i = icon { Image(systemName: i).font(.system(size: 24)).foregroundColor(selected ? obGold : .white.opacity(0.7)) }
                Text(title).font(.system(size: 14, weight: selected ? .semibold : .medium)).foregroundColor(selected ? obGold : .white).multilineTextAlignment(.center)
            }
            .frame(maxWidth: .infinity).padding(.horizontal, 12).padding(.vertical, 16)
            .background(RoundedRectangle(cornerRadius: 20).fill(selected ? obGold.opacity(0.16) : Color.white.opacity(0.06)))
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(selected ? obGold : Color.white.opacity(0.1), lineWidth: selected ? 1.5 : 1))
        }
    }
}

private struct PermissionCard: View {
    let icon: String
    let text: String
    var body: some View {
        HStack(alignment: .top, spacing: 14) {
            Image(systemName: icon).foregroundColor(obGold).frame(width: 40, height: 40).background(Circle().fill(obGold.opacity(0.15)))
            Text(text).font(.system(size: 14)).foregroundColor(.white.opacity(0.85)).frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(16)
        .background(RoundedRectangle(cornerRadius: 20).fill(Color.white.opacity(0.06)))
        .overlay(RoundedRectangle(cornerRadius: 20).stroke(Color.white.opacity(0.08)))
    }
}
