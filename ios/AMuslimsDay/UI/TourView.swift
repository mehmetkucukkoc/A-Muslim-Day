import SwiftUI

/// A short guided tour over the main screen: the screen is dimmed and one part at a time is lit up
/// with a line on what it does. Shown once after the first setup; it can be skipped, and shown again
/// from the Me tab. Same steps as the Android app.
@MainActor
final class TourStore: ObservableObject {
    static let shared = TourStore()
    private let prefs = Prefs(name: "core_tour")
    @Published var active = false
    /// Where each lit-up part sits on the screen, in global coordinates.
    @Published var rects: [String: CGRect] = [:]

    var done: Bool { prefs.bool("done") }
    func markDone() { prefs.set("done", true); active = false }
    func startAgain() { active = true }
}

extension View {
    /// Marks this view as a part the tour can light up.
    func tourTarget(_ key: String) -> some View {
        background(GeometryReader { g in
            Color.clear
                .onAppear { TourStore.shared.rects[key] = g.frame(in: .global) }
                .onChange(of: g.frame(in: .global)) { TourStore.shared.rects[key] = $0 }
        })
    }
}

private struct TourStep { let target: String; let title: String; let body: String; var tab: Int? = nil }

private let tourSteps: [TourStep] = [
    TourStep(target: "dial", title: "tour_dial_t", body: "tour_dial_b"),
    TourStep(target: "list", title: "tour_list_t", body: "tour_list_b"),
    TourStep(target: "calendar", title: "tour_cal_t", body: "tour_cal_b"),
    TourStep(target: "tab", title: "tour_quran_t", body: "tour_quran_b", tab: 1),
    TourStep(target: "tab", title: "tour_dhikr_t", body: "tour_dhikr_b", tab: 2),
    TourStep(target: "tab", title: "tour_tools_t", body: "tour_tools_b", tab: 3),
    TourStep(target: "tab", title: "tour_me_t", body: "tour_me_b", tab: 4),
]

struct TourOverlay: View {
    @ObservedObject private var store = TourStore.shared
    @State private var index = 0
    private let tabCount = 5

    var body: some View {
        GeometryReader { geo in
            let full = geo.frame(in: .global)
            let step = tourSteps[index]
            let hole = holeRect(step, full: full, safeBottom: windowSafeBottom)
            ZStack(alignment: .topLeading) {
                // Dim everything but the lit part.
                Path { p in
                    p.addRect(CGRect(origin: .zero, size: full.size))
                    if let h = hole { p.addRoundedRect(in: h, cornerSize: CGSize(width: 16, height: 16)) }
                }
                .fill(Color.black.opacity(0.68), style: FillStyle(eoFill: true))
                .contentShape(Rectangle())
                .onTapGesture {}
                if let h = hole {
                    RoundedRectangle(cornerRadius: 16).stroke(Sky.sun, lineWidth: 2.5)
                        .frame(width: h.width, height: h.height).position(x: h.midX, y: h.midY)
                }
                card(step)
                    .frame(maxWidth: 360)
                    .padding(.horizontal, 20)
                    .frame(width: full.width)
                    .position(x: full.width / 2, y: cardY(hole, height: full.height))
            }
            .ignoresSafeArea()
        }
        .ignoresSafeArea()
        .transition(.opacity)
    }

    private var windowSafeBottom: CGFloat {
        let scene = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }.first
        return scene?.windows.first { $0.isKeyWindow }?.safeAreaInsets.bottom ?? 0
    }

    /// The lit part in this overlay's coordinates; nil when it is off screen (the calendar at the
    /// bottom of the page), then the card is shown in the middle without a frame.
    private func holeRect(_ step: TourStep, full: CGRect, safeBottom: CGFloat) -> CGRect? {
        if let tab = step.tab {
            let w = full.width / CGFloat(tabCount)
            let barH: CGFloat = 49
            return CGRect(x: w * CGFloat(tab) + 4, y: full.height - safeBottom - barH, width: w - 8, height: barH).insetBy(dx: 0, dy: -2)
        }
        guard var r = store.rects[step.target] else { return nil }
        r.origin.x -= full.minX
        r.origin.y -= full.minY
        if step.target == "list" { r.size.height = max(r.height, 190) } // the header plus the first rows
        let visible = r.intersection(CGRect(origin: .zero, size: full.size))
        guard !visible.isNull, visible.height > 24 else { return nil }
        return visible.insetBy(dx: -4, dy: -4)
    }

    private func cardY(_ hole: CGRect?, height: CGFloat) -> CGFloat {
        guard let h = hole else { return height / 2 }
        return h.midY > height / 2 ? max(140, h.minY - 120) : min(height - 140, h.maxY + 120)
    }

    private func card(_ step: TourStep) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Text(L("tour_step", index + 1, tourSteps.count)).font(.system(size: 12, weight: .semibold)).foregroundColor(Color(hex: 0x6B7A99))
            Text(L(step.title)).font(.system(size: 18, weight: .bold)).foregroundColor(Color(hex: 0x14204A))
            Text(L(step.body)).font(.system(size: 14)).foregroundColor(Color(hex: 0x3B4766)).fixedSize(horizontal: false, vertical: true)
            HStack {
                Button(L("tour_skip")) { store.markDone() }
                    .font(.system(size: 14, weight: .semibold)).foregroundColor(Color(hex: 0x6B7A99))
                Spacer()
                if index > 0 {
                    Button(L("tour_back")) { withAnimation { index -= 1 } }
                        .font(.system(size: 14, weight: .semibold)).foregroundColor(Color(hex: 0x14204A))
                        .padding(.trailing, 8)
                }
                Button {
                    if index < tourSteps.count - 1 { withAnimation { index += 1 } } else { store.markDone() }
                } label: {
                    Text(L(index < tourSteps.count - 1 ? "tour_next" : "tour_done"))
                        .font(.system(size: 14, weight: .bold)).foregroundColor(Color(hex: 0x14204A))
                        .padding(.horizontal, 16).padding(.vertical, 9)
                        .background(Capsule().fill(Color(hex: 0xFFD27A)))
                }
            }
            .padding(.top, 4)
        }
        .padding(18)
        .background(RoundedRectangle(cornerRadius: 22).fill(Color.white))
        .shadow(color: .black.opacity(0.25), radius: 14, y: 6)
    }
}
