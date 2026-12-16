import SwiftUI

enum Tool: String, CaseIterable, Identifiable {
    case prayerTracker, kaza, khatam, dhikrTracker, esma, zakat, hadith, cevsen, ilmihal, favorites
    /// Opened from Settings, the end of Today and the gratitude card; not listed with the tools.
    case support
    /// Opened from the promise card in Settings; not listed with the tools.
    case promise
    var id: String { rawValue }

    var titleKey: String {
        switch self {
        case .prayerTracker: return "tool_prayer_tracker"
        case .kaza: return "tool_kaza"
        case .khatam: return "tool_khatam"
        case .dhikrTracker: return "tool_dhikr_tracker"
        case .esma: return "tool_esma"
        case .zakat: return "tool_zakat"
        case .hadith: return "tool_hadith"
        case .cevsen: return "tool_cevsen"
        case .ilmihal: return "tool_ilmihal"
        case .favorites: return "tool_favorites"
        case .support: return "tool_support"
        case .promise: return "promise_title"
        }
    }
    var detailKey: String { self == .promise ? "promise_card_title" : titleKey + "_d" }
    var icon: String {
        switch self {
        case .prayerTracker: return "checkmark.seal"
        case .kaza: return "arrow.triangle.2.circlepath"
        case .khatam: return "book"
        case .dhikrTracker: return "hand.tap"
        case .esma: return "star" // drawn as an eight-pointed star by ToolGlyph
        case .zakat: return "function"
        case .hadith: return "quote.opening"
        case .cevsen: return "text.book.closed"
        case .ilmihal: return "graduationcap"
        case .favorites: return "heart"
        case .support, .promise: return "hands.and.sparkles"
        }
    }
    static var listed: [Tool] { allCases.filter { $0 != .support && $0 != .promise } }
}

private let toolTints: [Color] = [Color(hex: 0x3FA796), Color(hex: 0xE08A3C), Color(hex: 0x6C7BF0), Color(hex: 0xB073E6),
                                  Color(hex: 0xE0A33C), Color(hex: 0x3F8FD6), Color(hex: 0x4CAF7A), Color(hex: 0xD9667A)]

struct ToolsTab: View {
    @EnvironmentObject var router: Router
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                Text(L("tools_title")).font(.system(size: 30, weight: .semibold, design: .serif)).foregroundColor(.white)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.leading, 24).padding(.top, 72).padding(.bottom, 26)
                    .background(HeroBackground())
                    .clipShape(UnevenRoundedCornersShape(bottom: 32))
                VStack(spacing: 0) {
                    ForEach(Array(Tool.listed.enumerated()), id: \.element) { i, tool in
                        if i > 0 { Divider().padding(.leading, 70) }
                        Button { router.openTool = tool } label: {
                            HStack(spacing: 14) {
                                let tint = toolTints[i % toolTints.count]
                                ToolGlyph(tool: tool, tint: tint)
                                    .frame(width: 40, height: 40).background(RoundedRectangle(cornerRadius: 12).fill(tint.opacity(0.14)))
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(L(tool.titleKey)).font(.system(size: 15, weight: .medium)).foregroundColor(Sky.ink)
                                    Text(L(tool.detailKey)).font(.system(size: 12)).foregroundColor(Sky.muted).multilineTextAlignment(.leading)
                                }
                                Spacer()
                                Image(systemName: "chevron.forward").foregroundColor(Sky.muted)
                            }
                            .padding(.horizontal, 16).padding(.vertical, 12).contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                    }
                }
                .background(RoundedRectangle(cornerRadius: 24).fill(Sky.card))
                .overlay(RoundedRectangle(cornerRadius: 24).stroke(Sky.line.opacity(0.7)))
                .padding(.horizontal, 16).padding(.top, 12)
                Spacer().frame(height: 32)
            }
        }
        .background(Sky.ground)
        .ignoresSafeArea(edges: .top)
    }
}

/// A tool's icon in the list; the Beautiful Names get an eight-pointed star (the sparkles looked AI-made).
struct ToolGlyph: View {
    let tool: Tool
    let tint: Color
    var body: some View {
        if tool == .esma {
            ZStack {
                EightPointStar().stroke(tint, style: StrokeStyle(lineWidth: 1.7, lineJoin: .round))
                Circle().stroke(tint, lineWidth: 1.5).frame(width: 6, height: 6)
            }
            .frame(width: 21, height: 21)
        } else {
            Image(systemName: tool.icon).font(.system(size: 19)).foregroundColor(tint)
        }
    }
}

/// Two squares, one turned 45 degrees: the eight-pointed star of Islamic art.
struct EightPointStar: Shape {
    func path(in r: CGRect) -> Path {
        var p = Path()
        let c = CGPoint(x: r.midX, y: r.midY)
        let radius = min(r.width, r.height) / 2
        for k in 0..<2 {
            for i in 0..<4 {
                let a = Double(k) * .pi / 4 + Double(i) * .pi / 2 - .pi / 2
                let pt = CGPoint(x: c.x + radius * CGFloat(cos(a)), y: c.y + radius * CGFloat(sin(a)))
                if i == 0 { p.move(to: pt) } else { p.addLine(to: pt) }
            }
            p.closeSubpath()
        }
        return p
    }
}

/// A hand holding a heart, by the title of the support screen.
struct HandHeartGlyph: View {
    var body: some View {
        ZStack {
            Image(systemName: "hand.raised.fill").font(.system(size: 24)).foregroundColor(Sky.sun)
            Image(systemName: "heart.fill").font(.system(size: 10)).foregroundColor(Color(hex: 0xE0565B)).offset(y: 4)
        }
        .accessibilityHidden(true)
    }
}

/// An open book with a heart: "Read our promise".
struct BookHeartGlyph: View {
    let tint: Color
    var body: some View {
        ZStack {
            Image(systemName: "book").font(.system(size: 18)).foregroundColor(tint)
            Image(systemName: "heart.fill").font(.system(size: 7)).foregroundColor(tint).offset(y: -9)
        }
        .frame(width: 24, height: 24)
        .accessibilityHidden(true)
    }
}

struct HeroBackground: View {
    var body: some View {
        ZStack(alignment: .topTrailing) {
            headerGradient
            Circle().fill(RadialGradient(colors: [Color(hex: 0xFFD27A, alpha: 0.2), .clear], center: .center, startRadius: 0, endRadius: 100))
                .frame(width: 200, height: 200).offset(x: 60, y: -50)
        }
    }
}

/// The hero header and list shared by every tool screen (the Android ToolScaffold).
struct ToolScaffold<Header: View, Content: View>: View {
    let title: String
    var subtitle: String? = nil
    var titleHeart = false
    let onBack: () -> Void
    @ViewBuilder var header: () -> Header
    @ViewBuilder var content: () -> Content

    var body: some View {
        VStack(spacing: 0) {
            VStack(alignment: .leading, spacing: 0) {
                Button(action: onBack) {
                    Image(systemName: "chevron.backward").font(.system(size: 17, weight: .semibold)).foregroundColor(.white)
                        .frame(width: 40, height: 40).background(Circle().fill(Color.white.opacity(0.1)))
                        .overlay(Circle().stroke(Color.white.opacity(0.14)))
                }
                .accessibilityLabel(L("tool_back"))
                HStack(spacing: 10) {
                    Text(title).font(.system(size: 28, weight: .semibold, design: .serif)).foregroundColor(.white).lineLimit(2)
                    if titleHeart { HandHeartGlyph() }
                }
                .padding(.leading, 4).padding(.top, 14)
                if let s = subtitle {
                    Text(s).font(.system(size: 13)).foregroundColor(.white.opacity(0.65)).padding(.leading, 4).padding(.top, 6)
                }
                header().padding(.leading, 4).padding(.top, 14)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.leading, 16).padding(.trailing, 20).padding(.top, 8).padding(.bottom, 22)
            .background(HeroBackground().ignoresSafeArea(edges: .top))
            .clipShape(UnevenRoundedCornersShape(bottom: 32))
            ScrollView {
                VStack(alignment: .leading, spacing: 0) { content() }
                    .padding(.top, 12).padding(.bottom, 28)
            }
        }
        .background(Sky.ground.ignoresSafeArea())
    }
}

extension ToolScaffold where Header == EmptyView {
    init(title: String, subtitle: String? = nil, titleHeart: Bool = false, onBack: @escaping () -> Void, @ViewBuilder content: @escaping () -> Content) {
        self.title = title; self.subtitle = subtitle; self.titleHeart = titleHeart; self.onBack = onBack
        self.header = { EmptyView() }; self.content = content
    }
}

/// A soft card: large radius, hairline border (the Android KitCard).
struct KitCard<Content: View>: View {
    var action: (() -> Void)? = nil
    @ViewBuilder var content: () -> Content
    var body: some View {
        let inner = VStack(alignment: .leading, spacing: 10) { content() }
            .padding(16).frame(maxWidth: .infinity, alignment: .leading)
            .background(RoundedRectangle(cornerRadius: 24).fill(Sky.card))
            .overlay(RoundedRectangle(cornerRadius: 24).stroke(Sky.line.opacity(0.7)))
        Group {
            if let a = action { Button(action: a) { inner }.buttonStyle(.plain) } else { inner }
        }
        .padding(.horizontal, 16).padding(.vertical, 6)
    }
}

struct SectionLabel: View {
    let text: String
    var body: some View {
        Text(text.uppercased()).font(.system(size: 12, weight: .semibold)).tracking(0.8).foregroundColor(Sky.muted)
            .padding(.leading, 24).padding(.top, 18).padding(.bottom, 4)
    }
}

struct NoteText: View {
    let text: String
    var body: some View {
        Text(text).font(.system(size: 13)).foregroundColor(Sky.muted).padding(.horizontal, 24).padding(.vertical, 8)
    }
}

/// Shows one tool full screen.
struct ToolScreen: View {
    let tool: Tool
    @Environment(\.dismiss) private var dismiss
    @EnvironmentObject var router: Router
    @State private var shown: Tool?

    var body: some View {
        let current = shown ?? tool
        let back: () -> Void = { if shown != nil && shown != tool { shown = tool } else { dismiss() } }
        Group {
            switch current {
            case .prayerTracker: PrayerTrackerView(onBack: back)
            case .kaza: KazaView(onBack: back)
            case .khatam: KhatamView(onBack: back)
            case .dhikrTracker: DhikrTrackerView(onBack: back) { dismiss(); router.dhikrSection = .dhikr; router.tab = 2 }
            case .esma: EsmaView(onBack: back)
            case .zakat: ZakatView(onBack: back)
            case .hadith: HadithView(onBack: back)
            case .cevsen: CevsenView(onBack: back)
            case .ilmihal: IlmihalView(onBack: back)
            case .favorites: FavoritesView(onBack: back)
            case .support: SupportView(onBack: back) { shown = .promise }
            case .promise: PromiseView(onBack: back) { shown = .support }
            }
        }
    }
}

// MARK: - Prayer tracker

private let prayerShortKeys = ["pt_s_fajr", "pt_s_dhuhr", "pt_s_asr", "pt_s_maghrib", "pt_s_isha"]

func shortDay(_ d: LocalDay, _ template: String) -> String {
    let f = DateFormatter()
    f.locale = Lang.shared.effective.locale
    f.setLocalizedDateFormatFromTemplate(template)
    return f.string(from: d.noon)
}

func heatColor(_ count: Int, _ excused: Bool, dark: Bool) -> Color {
    if dark {
        if excused { return Color(hex: 0x5A4520) }
        switch count { case ...0: return Color(hex: 0x263247); case 1: return Color(hex: 0x1F4D47); case 2: return Color(hex: 0x226A5F)
        case 3: return Color(hex: 0x2A8A7A); case 4: return Color(hex: 0x36AA95); default: return Color(hex: 0x55CDB3) }
    }
    if excused { return Sky.amberBg }
    switch count { case ...0: return Sky.line; case 1: return Color(hex: 0xCFE5E1); case 2: return Color(hex: 0xA3CEC6)
    case 3: return Color(hex: 0x6FB0A4); case 4: return Color(hex: 0x3C8C7F); default: return Sky.teal }
}

struct Stat: View {
    let label: String
    let value: String
    var unit: String? = nil
    var body: some View {
        VStack(spacing: 2) {
            Text(value).font(.system(size: 32, weight: .semibold, design: .serif)).foregroundColor(Sky.ink).lineLimit(1).minimumScaleFactor(0.6)
            if let u = unit { Text(u).font(.system(size: 12)).foregroundColor(Sky.muted) }
            Text(label).font(.system(size: 12)).foregroundColor(Sky.inkSoft).multilineTextAlignment(.center).lineLimit(2)
        }
        .frame(maxWidth: .infinity)
    }
}

struct PrayerTrackerView: View {
    let onBack: () -> Void
    @EnvironmentObject var model: TodayModel
    @Environment(\.colorScheme) private var scheme
    @State private var version = 0
    private let tracker = TrackerStore.shared

    var body: some View {
        let _ = version
        let today = LocalDay.today
        ToolScaffold(title: L("tool_prayer_tracker"), subtitle: L("pt_intro"), onBack: onBack) {
            KitCard {
                HStack {
                    Stat(label: L("pt_streak"), value: "\(tracker.currentStreak(today))", unit: L("pt_days"))
                    Stat(label: L("pt_best"), value: "\(tracker.bestStreak())", unit: L("pt_days"))
                    Stat(label: L("pt_month"), value: tracker.completion(today).map { "\($0)%" } ?? "–")
                }
            }
            if tracker.isExcused(today) { NoteText(text: L("pt_excused_note")) }
            SectionLabel(text: L("pt_week"))
            KitCard {
                HStack(spacing: 0) {
                    Spacer().frame(width: 64)
                    ForEach(prayerShortKeys, id: \.self) { k in
                        Text(L(k)).font(.system(size: 11)).foregroundColor(Sky.muted).lineLimit(1).frame(maxWidth: .infinity)
                    }
                }
                ForEach(0..<7) { back in
                    let date = today.plus(-back)
                    HStack(spacing: 0) {
                        Text(shortDay(date, "EEEd")).font(.system(size: 13, weight: back == 0 ? .bold : .regular)).foregroundColor(Sky.ink)
                            .lineLimit(1).frame(width: 64, alignment: .leading)
                        if tracker.isExcused(date) {
                            Text(L("pt_excused_day")).font(.system(size: 13)).foregroundColor(Sky.amberInk).frame(maxWidth: .infinity)
                        } else {
                            ForEach(0..<5) { p in
                                let on = tracker.isPrayed(date, p)
                                Button {
                                    ProfileStore.shared.setDone("\(TrackerStore.prayerIds[p])@\(date)", !on)
                                    version += 1
                                    model.reload()
                                } label: {
                                    ZStack {
                                        Circle().fill(on ? Sky.teal : Sky.card)
                                        Circle().stroke(on ? .clear : Color(hex: 0xAEB7C2), lineWidth: 1.5)
                                        if on { Image(systemName: "checkmark").font(.system(size: 14, weight: .bold)).foregroundColor(.white) }
                                    }
                                    .frame(width: 34, height: 34)
                                }
                                .accessibilityLabel(L(prayerShortKeys[p]))
                                .frame(maxWidth: .infinity)
                            }
                        }
                    }
                }
            }
            NoteText(text: L("pt_tap_hint"))
            SectionLabel(text: L("pt_history"))
            KitCard {
                let start = today.plus(-34)
                ForEach(0..<5) { w in
                    HStack(spacing: 6) {
                        ForEach(0..<7) { d in
                            let date = start.plus(w * 7 + d)
                            let count = tracker.count(date)
                            let ex = tracker.isExcused(date)
                            Text("\(date.day)").font(.system(size: 10))
                                .foregroundColor(scheme == .dark ? (count >= 1 || ex ? .white : Sky.inkSoft) : (count >= 4 && !ex ? .white : (count >= 1 && !ex ? Color(hex: 0x24443F) : Sky.muted)))
                                .frame(maxWidth: .infinity).aspectRatio(1, contentMode: .fit)
                                .background(RoundedRectangle(cornerRadius: 10).fill(heatColor(count, ex, dark: scheme == .dark)))
                        }
                    }
                }
                HStack(spacing: 6) {
                    Text(L("pt_legend_none")).font(.system(size: 11)).foregroundColor(Sky.muted)
                    ForEach(0..<6) { Circle().fill(heatColor($0, false, dark: scheme == .dark)).frame(width: 12, height: 12) }
                    Text(L("pt_legend_all")).font(.system(size: 11)).foregroundColor(Sky.muted)
                    Circle().fill(heatColor(0, true, dark: scheme == .dark)).frame(width: 12, height: 12).padding(.leading, 8)
                    Text(L("pt_excused_day")).font(.system(size: 11)).foregroundColor(Sky.muted).lineLimit(1)
                }
            }
        }
    }
}

// MARK: - Dhikr tracker

struct DhikrTrackerView: View {
    let onBack: () -> Void
    let onOpenDhikr: () -> Void
    @Environment(\.colorScheme) private var scheme
    private let store = DhikrStore.shared

    var body: some View {
        let today = LocalDay.today
        let days = (0...6).reversed().map { today.plus(-$0) }
        let week = days.map { store.total($0) }
        let maxWeek = max(1, week.max() ?? 0)
        ToolScaffold(title: L("tool_dhikr_tracker"), subtitle: L("dt_intro"), onBack: onBack) {
            KitCard {
                HStack {
                    Stat(label: L("dt_today"), value: "\(store.total(today))")
                    Stat(label: L("pt_streak"), value: "\(store.streak(today))", unit: L("pt_days"))
                    Stat(label: L("pt_best"), value: "\(store.bestStreak())", unit: L("pt_days"))
                }
                HStack {
                    Stat(label: L("dt_month"), value: "\(store.monthTotal(today))")
                    Stat(label: L("dt_total"), value: "\(store.allTime())")
                }
            }
            PrimaryButton(title: L("dt_go"), action: onOpenDhikr).padding(.horizontal, 16).padding(.vertical, 6)
            SectionLabel(text: L("pt_week"))
            KitCard {
                HStack(alignment: .bottom, spacing: 8) {
                    ForEach(days.indices, id: \.self) { i in
                        let v = week[i]
                        VStack(spacing: 4) {
                            Spacer(minLength: 0)
                            Text(v > 0 ? "\(v)" : "").font(.system(size: 10)).foregroundColor(Sky.muted).lineLimit(1)
                            RoundedRectangle(cornerRadius: 8).fill(v <= 0 ? Sky.line : (days[i] == today ? goldColor : Sky.teal))
                                .frame(height: max(4, 100 * CGFloat(v) / CGFloat(maxWeek)))
                            Text(shortDay(days[i], "EEE")).font(.system(size: 11, weight: days[i] == today ? .bold : .regular)).foregroundColor(Sky.inkSoft).lineLimit(1)
                        }
                        .frame(maxWidth: .infinity)
                    }
                }
                .frame(height: 150)
            }
            SectionLabel(text: L("pt_history"))
            KitCard {
                let start = today.plus(-34)
                ForEach(0..<5) { w in
                    HStack(spacing: 6) {
                        ForEach(0..<7) { d in
                            let date = start.plus(w * 7 + d)
                            let level = dhikrLevel(store.total(date))
                            Text("\(date.day)").font(.system(size: 10))
                                .foregroundColor(level >= 1 ? (scheme == .dark || level >= 4 ? .white : Color(hex: 0x24443F)) : (scheme == .dark ? Sky.inkSoft : Sky.muted))
                                .frame(maxWidth: .infinity).aspectRatio(1, contentMode: .fit)
                                .background(RoundedRectangle(cornerRadius: 10).fill(heatColor(level, false, dark: scheme == .dark)))
                        }
                    }
                }
                HStack(spacing: 6) {
                    Text(L("dt_less")).font(.system(size: 11)).foregroundColor(Sky.muted)
                    ForEach(0..<6) { Circle().fill(heatColor($0, false, dark: scheme == .dark)).frame(width: 12, height: 12) }
                    Text(L("dt_more")).font(.system(size: 11)).foregroundColor(Sky.muted)
                }
            }
        }
    }

    private var goldColor: Color { Color(hex: 0xE8B04A) }

    private func dhikrLevel(_ total: Int) -> Int {
        switch total { case ...0: return 0; case 1..<33: return 1; case 33..<100: return 2; case 100..<300: return 3; case 300..<1000: return 4; default: return 5 }
    }
}

// MARK: - Missed prayers (qada)

struct KazaRecord: Codable, Equatable {
    var fajr = 0, dhuhr = 0, asr = 0, maghrib = 0, isha = 0, witr = 0, fasting = 0

    static func load() -> KazaRecord {
        guard let d = UserDefaults.standard.data(forKey: "core_kaza.record"), let r = try? JSONDecoder().decode(KazaRecord.self, from: d) else { return KazaRecord() }
        return r
    }
    func save() { if let d = try? JSONEncoder().encode(self) { UserDefaults.standard.set(d, forKey: "core_kaza.record") } }
}

/// Make-up counts kept beside the qada record: how many were made up, and on which days.
enum KazaLog {
    private static let p = Prefs(name: "core_kaza_log")
    static func total(_ kind: String) -> Int { p.int("all:" + kind) }
    static func day(_ kind: String, _ d: LocalDay) -> Int { p.int("d:\(kind):\(d)") }
    static func add(_ kind: String, _ n: Int) {
        let d = LocalDay.today
        p.set("all:" + kind, max(0, total(kind) + n))
        p.set("d:\(kind):\(d)", max(0, day(kind, d) + n))
    }
    static var goal: Int { get { p.int("goal", 6) } set { p.set("goal", newValue) } }
    static func clear() { p.clear() }
}

struct KazaView: View {
    let onBack: () -> Void
    @State private var record = KazaRecord.load()
    @State private var version = 0
    @State private var tab = 0
    @State private var editing: Int?
    @State private var editText = ""
    @State private var estimate = false
    @State private var years = ""
    @State private var months = ""
    @State private var ramadans = false
    @State private var ramadanCount = "1"
    @State private var confirmReset = false

    private let rowKeys = ["prayer_fajr", "prayer_dhuhr", "prayer_asr", "prayer_maghrib", "prayer_isha", "kaza_witr"]
    private func value(_ i: Int) -> Int { [record.fajr, record.dhuhr, record.asr, record.maghrib, record.isha, record.witr][i] }
    private func setValue(_ i: Int, _ v: Int) {
        switch i { case 0: record.fajr = v; case 1: record.dhuhr = v; case 2: record.asr = v; case 3: record.maghrib = v; case 4: record.isha = v; default: record.witr = v }
        record.save(); version += 1
    }
    private var total: Int { (0..<6).reduce(0) { $0 + value($1) } }

    var body: some View {
        let _ = version
        let today = LocalDay.today
        let goal = KazaLog.goal
        let madeUpP = KazaLog.total("p"), madeUpF = KazaLog.total("f")
        ToolScaffold(title: L("tool_kaza"), onBack: onBack, header: {
            VStack(alignment: .leading, spacing: 16) {
                HStack(spacing: 0) {
                    ForEach(0..<2) { i in
                        Button { tab = i } label: {
                            Text(L(i == 0 ? "kz_tab_prayers" : "kz_tab_fasts")).font(.system(size: 13, weight: .semibold))
                                .foregroundColor(i == tab ? Sky.deepInk : .white.opacity(0.85)).frame(maxWidth: .infinity).frame(height: 36)
                                .background(Capsule().fill(i == tab ? Color.white : .clear))
                        }
                    }
                }
                .padding(4).background(Capsule().fill(Color.white.opacity(0.1)))
                let shown = tab == 0 ? total : record.fasting
                let made = tab == 0 ? madeUpP : madeUpF
                VStack(alignment: .leading, spacing: 4) {
                    Text("\(shown)").font(.system(size: 44, weight: .bold, design: .serif)).foregroundColor(.white)
                    Text(L(tab == 0 ? "kz_remaining" : "kz_fasts_left")).font(.system(size: 13)).foregroundColor(.white.opacity(0.7))
                    if made > 0 { Text(L("kz_made_up_fmt", made)).font(.system(size: 13, weight: .semibold)).foregroundColor(Sky.sun) }
                    if tab == 0, let note = finishNote(goal: goal, madeUp: madeUpP) {
                        Text(note).font(.system(size: 13)).foregroundColor(.white.opacity(0.8))
                    } else if tab == 1, record.fasting == 0, madeUpF > 0 {
                        Text(L("kz_done_all")).font(.system(size: 13)).foregroundColor(.white.opacity(0.8))
                    }
                }
            }
        }) {
            if tab == 0 {
                KazaAction(title: L("kz_full_day"), detail: L("kz_full_day_d"), icon: "checkmark.circle", enabled: total > 0) { fullDay() }
                KitCard {
                    HStack {
                        Text(L("kz_goal")).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink)
                        Spacer()
                        let todayN = KazaLog.day("p", today)
                        Text(L("kz_today_fmt", todayN) + " / \(goal)").font(.system(size: 13, weight: .semibold)).foregroundColor(todayN >= goal ? Sky.teal : Sky.inkSoft)
                    }
                    ProgressView(value: min(1, Double(KazaLog.day("p", today)) / Double(max(1, goal)))).tint(KazaLog.day("p", today) >= goal ? Sky.teal : Color(hex: 0xE8B04A))
                    HStack(spacing: 8) {
                        ForEach([5, 6, 12, 18, 30], id: \.self) { g in
                            Button { KazaLog.goal = g; version += 1 } label: {
                                Text("\(g)").font(.system(size: 14, weight: .semibold)).foregroundColor(g == goal ? Sky.onInk : Sky.ink)
                                    .frame(maxWidth: .infinity).padding(.vertical, 8)
                                    .background(Capsule().fill(g == goal ? Sky.ink : Sky.ground))
                                    .overlay(Capsule().stroke(g == goal ? .clear : Sky.line))
                            }
                        }
                    }
                }
                SectionLabel(text: L("kaza_prayers"))
                NoteText(text: L("kz_tap_edit"))
                ForEach(0..<6) { i in
                    KazaRow(title: L(rowKeys[i]), value: value(i), doneLabel: L("kz_prayed"),
                            onDone: { prayed(i) }, onAdd: { Gratitude.shared.onKazaAdded(); setValue(i, value(i) + 1) },
                            onEdit: { editText = "\(value(i))"; editing = i })
                }
                KazaWeek(kind: "p")
                VStack(spacing: 8) {
                    PrimaryButton(title: L("kaza_estimate")) { estimate = true }
                    Button(L("kaza_reset")) { confirmReset = true }.foregroundColor(Sky.critical).frame(maxWidth: .infinity).padding(.vertical, 8)
                }
                .padding(16)
            } else {
                KazaAction(title: L("kz_fast_today"), detail: nil, icon: "moon.stars", enabled: record.fasting > 0) { fastedToday() }
                KazaRow(title: L("kz_fasts_left"), value: record.fasting, doneLabel: L("kz_fasted"),
                        onDone: { fastedToday() }, onAdd: { record.fasting += 1; record.save(); version += 1 },
                        onEdit: { editText = "\(record.fasting)"; editing = -1 })
                KitCard(action: { ramadans = true }) {
                    HStack(spacing: 12) {
                        Image(systemName: "calendar").foregroundColor(Sky.amberInk).frame(width: 42, height: 42).background(Circle().fill(Sky.amberBg))
                        VStack(alignment: .leading, spacing: 2) {
                            Text(L("kz_fast_ramadan")).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink)
                            Text(L("kz_fast_ramadan_d")).font(.system(size: 12)).foregroundColor(Sky.muted)
                        }
                        Spacer()
                        Image(systemName: "plus").foregroundColor(Sky.inkSoft)
                    }
                }
                KazaWeek(kind: "f")
            }
        }
        .alert(L("kz_edit_title"), isPresented: Binding(get: { editing != nil }, set: { if !$0 { editing = nil } })) {
            TextField(L("kz_count"), text: $editText).keyboardType(.numberPad)
            Button(L("kz_save")) {
                let n = Int(editText.filter(\.isNumber).prefix(6)) ?? 0
                if editing == -1 { record.fasting = n; record.save(); version += 1 } else if let i = editing { setValue(i, n) }
                editing = nil
            }
            Button(L("kit_cancel"), role: .cancel) { editing = nil }
        } message: { Text(editing == -1 ? L("kz_fasts_left") : (editing.map { L(rowKeys[$0]) } ?? "")) }
        .alert(L("kz_fast_ramadan"), isPresented: $ramadans) {
            TextField(L("kz_count"), text: $ramadanCount).keyboardType(.numberPad)
            Button(L("kaza_apply")) {
                let n = Int(ramadanCount.filter(\.isNumber).prefix(2)) ?? 0
                if n > 0 { record.fasting += n * 30; record.save(); version += 1 }
            }
            Button(L("kit_cancel"), role: .cancel) {}
        } message: { Text(L("kz_fast_ramadan_d")) }
        .alert(L("kaza_estimate_title"), isPresented: $estimate) {
            TextField(L("kaza_years"), text: $years).keyboardType(.numberPad)
            TextField(L("kaza_months"), text: $months).keyboardType(.numberPad)
            Button(L("kaza_apply")) { applyEstimate() }
            Button(L("kit_cancel"), role: .cancel) {}
        } message: { Text(L("kaza_estimate_body")) }
        .alert(L("kaza_reset"), isPresented: $confirmReset) {
            Button(L("kaza_reset"), role: .destructive) { record = KazaRecord(); record.save(); KazaLog.clear(); version += 1 }
            Button(L("kit_cancel"), role: .cancel) {}
        } message: { Text(L("kaza_reset_confirm")) }
    }

    private func finishNote(goal: Int, madeUp: Int) -> String? {
        if total == 0 { return madeUp > 0 ? L("kz_done_all") : nil }
        let days = (total + goal - 1) / max(1, goal)
        let f = DateFormatter(); f.locale = Lang.shared.effective.locale; f.dateStyle = .medium
        return L("kz_finish_fmt", goal, days, f.string(from: LocalDay.today.plus(days).noon))
    }

    private func prayed(_ i: Int) {
        let v = value(i)
        guard v > 0 else { return }
        KazaLog.add("p", 1)
        Gratitude.shared.onKazaMadeUp(remaining: total - 1)
        setValue(i, v - 1)
    }

    private func fullDay() {
        let made = (0..<6).filter { value($0) > 0 }.count
        guard made > 0 else { return }
        for i in 0..<6 { let v = value(i); if v > 0 { setValue(i, v - 1) } }
        KazaLog.add("p", made)
        Gratitude.shared.onKazaMadeUp(remaining: total)
    }

    private func fastedToday() {
        guard record.fasting > 0 else { return }
        KazaLog.add("f", 1)
        record.fasting -= 1; record.save(); version += 1
    }

    /// Years and months of missed worship: five prayers and witr every day, one Ramadan a year.
    private func applyEstimate() {
        let y = Int(years.filter(\.isNumber)) ?? 0, m = Int(months.filter(\.isNumber)) ?? 0
        let days = y * 365 + m * 30
        guard days > 0 else { return }
        for i in 0..<6 { setValue(i, value(i) + days) }
        record.fasting += y * 30 + (m >= 12 ? 30 : 0)
        record.save(); version += 1
        years = ""; months = ""
    }
}

struct KazaAction: View {
    let title: String
    let detail: String?
    let icon: String
    let enabled: Bool
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack(spacing: 12) {
                Image(systemName: icon).font(.system(size: 20)).foregroundColor(Sky.deepInk).frame(width: 42, height: 42).background(Circle().fill(Sky.sun))
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(.system(size: 16, weight: .semibold)).foregroundColor(.white)
                    if let d = detail { Text(d).font(.system(size: 12)).foregroundColor(.white.opacity(0.7)).multilineTextAlignment(.leading) }
                }
                Spacer()
            }
            .padding(16)
            .background(RoundedRectangle(cornerRadius: 24).fill(headerGradient))
            .opacity(enabled ? 1 : 0.5)
        }
        .disabled(!enabled)
        .padding(.horizontal, 16).padding(.vertical, 6)
    }
}

struct KazaRow: View {
    let title: String
    let value: Int
    let doneLabel: String
    let onDone: () -> Void
    let onAdd: () -> Void
    let onEdit: () -> Void
    var body: some View {
        KitCard {
            HStack(spacing: 10) {
                Button(action: onEdit) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(title).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink)
                        Text("\(value)").font(.system(size: 22, weight: .bold, design: .serif)).foregroundColor(value > 0 ? Sky.ink : Sky.muted)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                .buttonStyle(.plain)
                Button(action: onAdd) {
                    Image(systemName: "plus").foregroundColor(Sky.inkSoft).frame(width: 40, height: 40).background(Circle().fill(Sky.ground))
                }
                .accessibilityLabel(L("a11y_add_one"))
                Button(action: onDone) {
                    Text(doneLabel).font(.system(size: 14, weight: .semibold)).foregroundColor(.white)
                        .padding(.horizontal, 14).frame(height: 40).background(Capsule().fill(value > 0 ? Sky.teal : Sky.muted))
                }
                .disabled(value <= 0)
            }
        }
    }
}

struct KazaWeek: View {
    let kind: String
    var body: some View {
        let today = LocalDay.today
        let days = (0...6).reversed().map { today.plus(-$0) }
        let vals = days.map { KazaLog.day(kind, $0) }
        let mx = max(1, vals.max() ?? 0)
        VStack(alignment: .leading, spacing: 0) {
            SectionLabel(text: L("kz_week"))
            KitCard {
                HStack(alignment: .bottom, spacing: 8) {
                    ForEach(days.indices, id: \.self) { i in
                        VStack(spacing: 4) {
                            Spacer(minLength: 0)
                            Text(vals[i] > 0 ? "\(vals[i])" : "").font(.system(size: 10)).foregroundColor(Sky.muted)
                            RoundedRectangle(cornerRadius: 6).fill(vals[i] > 0 ? Sky.teal : Sky.line).frame(height: max(4, 70 * CGFloat(vals[i]) / CGFloat(mx)))
                            Text(shortDay(days[i], "EEE")).font(.system(size: 11)).foregroundColor(Sky.inkSoft).lineLimit(1)
                        }
                        .frame(maxWidth: .infinity)
                    }
                }
                .frame(height: 110)
            }
        }
    }
}

// MARK: - 99 Names

struct EsmaView: View {
    let onBack: () -> Void
    @ObservedObject private var favorites = FavoritesStore.shared
    @State private var query = ""
    @State private var counting: EsmaName?

    var body: some View {
        if let e = counting {
            EsmaDhikrView(e: e) { counting = nil }
        } else {
            ToolScaffold(title: L("tool_esma"), subtitle: L("esma_intro"), onBack: onBack) {
                SearchField(text: $query)
                ForEach(Esma.names.filter { query.isEmpty || $0.name.localizedCaseInsensitiveContains(query) || $0.meaning.localizedCaseInsensitiveContains(query) || $0.arabic.contains(query) }) { e in
                    let favId = "esma_\(e.id)"
                    KitCard {
                        HStack(alignment: .top) {
                            Text("\(e.id)").font(.system(size: 12, weight: .bold)).foregroundColor(Sky.amberInk)
                                .frame(width: 30, height: 30).overlay(Circle().stroke(qGoldDeep, lineWidth: 1.5))
                            VStack(alignment: .leading, spacing: 2) {
                                Text(e.name).font(.system(size: 17, weight: .semibold, design: .serif)).foregroundColor(Sky.ink)
                                Text(e.meaning).font(.system(size: 13)).foregroundColor(Sky.inkSoft)
                            }
                            Spacer()
                            Text(e.arabic).font(arabicFont(26)).foregroundColor(Sky.ink)
                        }
                        CardActions(source: L("esma_abjad", e.count), favorite: favorites.contains(favId),
                                    shareText: "\(L("tool_esma"))\n\n\(e.arabic)\n\(e.name)\n\n\(e.meaning)\n\n\(L("shared_from_app"))",
                                    onFavorite: {
                                        favorites.toggle(Favorite(id: favId, type: "ESMAUL_HUSNA", title: e.name, arabic: e.arabic, meaning: e.meaning,
                                                                  source: L("esma_abjad", e.count), category: L("tool_esma")))
                                    },
                                    onDhikr: { counting = e })
                    }
                }
            }
        }
    }
}

struct EsmaDhikrView: View {
    let e: EsmaName
    let onBack: () -> Void
    @ObservedObject private var store = DhikrStore.shared

    var body: some View {
        let id = "esma_\(e.id)"
        let count = store.count(id)
        let target = max(1, e.count)
        let done = count >= target
        let ring = count > 0 && count % target == 0 ? 1.0 : Double(count % target) / Double(target)
        ZStack {
            HeroBackground().ignoresSafeArea()
            VStack(spacing: 6) {
                HStack {
                    Button(action: onBack) {
                        Image(systemName: "chevron.backward").font(.system(size: 17, weight: .semibold)).foregroundColor(.white)
                            .frame(width: 40, height: 40).background(Circle().fill(Color.white.opacity(0.1)))
                    }
                    .accessibilityLabel(L("tool_back"))
                    Spacer()
                    Button { store.setCount(id, 0) } label: {
                        Label(L("esma_dhikr_reset"), systemImage: "arrow.counterclockwise").font(.system(size: 13)).foregroundColor(.white)
                            .padding(.horizontal, 14).padding(.vertical, 8).background(Capsule().fill(Color.white.opacity(0.1)))
                    }
                }
                Spacer()
                Text(e.arabic).font(arabicFont(48)).foregroundColor(.white)
                Text(e.name).font(.system(size: 24, weight: .semibold, design: .serif)).foregroundColor(.white)
                Text(e.meaning).font(.system(size: 13)).foregroundColor(.white.opacity(0.7)).multilineTextAlignment(.center).lineLimit(3).padding(.horizontal, 16)
                Text(L("esma_abjad", target)).font(.system(size: 12, weight: .semibold)).foregroundColor(Sky.sun)
                Spacer()
                ZStack {
                    Circle().stroke(Color.white.opacity(0.12), lineWidth: 10)
                    Circle().trim(from: 0, to: ring).stroke(Sky.sun, style: StrokeStyle(lineWidth: 10, lineCap: .round)).rotationEffect(.degrees(-90))
                    VStack {
                        Text("\(count)").font(.system(size: 64, weight: .bold, design: .serif)).foregroundColor(.white)
                        Text(L("esma_dhikr_of_fmt", target)).font(.system(size: 14)).foregroundColor(.white.opacity(0.6))
                    }
                }
                .frame(width: 240, height: 240)
                Spacer()
                Text(L(done ? "esma_dhikr_done" : "esma_dhikr_tap")).font(.system(size: 14)).foregroundColor(done ? Sky.sun : .white.opacity(0.6))
                Spacer().frame(height: 24)
            }
            .padding(.horizontal, 20)
        }
        .contentShape(Rectangle())
        .onTapGesture {
            let n = count + 1
            store.setCount(id, n)
            if n % target == 0 { UINotificationFeedbackGenerator().notificationOccurred(.success) } else { UIImpactFeedbackGenerator(style: .light).impactOccurred() }
        }
    }
}

struct SearchField: View {
    @Binding var text: String
    var body: some View {
        HStack {
            Image(systemName: "magnifyingglass").foregroundColor(Sky.muted)
            TextField(L("kit_search"), text: $text).foregroundColor(Sky.ink)
            if !text.isEmpty { Button { text = "" } label: { Image(systemName: "xmark.circle.fill").foregroundColor(Sky.muted) } }
        }
        .padding(12)
        .background(RoundedRectangle(cornerRadius: 16).fill(Sky.card))
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(Sky.line))
        .padding(.horizontal, 16).padding(.vertical, 6)
    }
}

struct CardActions: View {
    let source: String
    let favorite: Bool
    let shareText: String
    let onFavorite: () -> Void
    var onDhikr: (() -> Void)? = nil
    var body: some View {
        HStack(spacing: 16) {
            Text(source).font(.system(size: 12)).foregroundColor(Sky.muted).lineLimit(2)
            Spacer()
            if let d = onDhikr {
                Button(action: d) { Image(systemName: "hand.tap").foregroundColor(Sky.amber) }.accessibilityLabel(L("esma_dhikr"))
            }
            ShareLink(item: shareText) { Image(systemName: "square.and.arrow.up").foregroundColor(Sky.muted) }.accessibilityLabel(L("share"))
            Button(action: onFavorite) {
                Image(systemName: favorite ? "heart.fill" : "heart").foregroundColor(favorite ? Sky.critical : Sky.muted)
            }
            .accessibilityLabel(L(favorite ? "kit_favorite_remove" : "kit_favorite_add"))
        }
        .font(.system(size: 17))
    }
}

// MARK: - Favorites

struct FavoritesView: View {
    let onBack: () -> Void
    @ObservedObject private var favorites = FavoritesStore.shared
    var body: some View {
        ToolScaffold(title: L("tool_favorites"), subtitle: L("tool_favorites_d"), onBack: onBack) {
            if favorites.items.isEmpty {
                NoteText(text: L("favorites_empty")).padding(.top, 20)
            }
            ForEach(favorites.items) { f in
                KitCard {
                    Text(f.category.uppercased()).font(.system(size: 11, weight: .semibold)).tracking(0.8).foregroundColor(Sky.amberInk)
                    Text(f.title).font(.system(size: 16, weight: .semibold)).foregroundColor(Sky.ink)
                    if !f.arabic.isEmpty { ArabicText(text: f.arabic, size: 22) }
                    if !f.meaning.isEmpty { Text(f.meaning).font(.system(size: 14)).foregroundColor(Sky.inkSoft) }
                    CardActions(source: f.source, favorite: true,
                                shareText: [f.title, f.arabic, f.meaning, f.source, L("shared_from_app")].filter { !$0.isEmpty }.joined(separator: "\n\n"),
                                onFavorite: { favorites.remove(f.id) })
                }
            }
        }
    }
}

// MARK: - Support and promise

struct SupportView: View {
    let onBack: () -> Void
    let onPromise: () -> Void
    @ObservedObject private var donations = Donations.shared

    var body: some View {
        ToolScaffold(title: L("tool_support"), subtitle: L("support_intro"), titleHeart: true, onBack: onBack) {
            let message: String? = {
                switch donations.status {
                case .unavailable: return L("donate_unavailable")
                case .thanks: return L("donate_thanks")
                case .cancelled: return L("donate_cancelled")
                case .failed: return L("donate_failed")
                default: return nil
                }
            }()
            if let m = message {
                Text(m).font(.system(size: 14)).foregroundColor(donations.status == .thanks ? Sky.teal : Sky.amberInk)
                    .padding(14).frame(maxWidth: .infinity, alignment: .leading)
                    .background(RoundedRectangle(cornerRadius: 20).fill(donations.status == .thanks ? Sky.tealBg : Sky.amberBg))
                    .padding(.horizontal, 16).padding(.vertical, 8)
            }
            // tier, text key, emoji (tea, coffee, a meal)
            ForEach([(Donations.Tier.small, "donate_small", "🍵"), (.medium, "donate_medium", "☕"), (.large, "donate_large", "🍽️")], id: \.0) { tier, key, emoji in
                KitCard {
                    HStack(spacing: 12) {
                        Text(emoji).font(.system(size: 26))
                        VStack(alignment: .leading, spacing: 4) {
                            Text(L(key)).font(.system(size: 17, weight: .semibold)).foregroundColor(Sky.ink)
                            Text(L(key + "_d")).font(.system(size: 13)).foregroundColor(Sky.inkSoft)
                        }
                    }
                    HStack {
                        Text(donations.products[tier]?.displayPrice ?? "—").font(.system(size: 16, weight: .bold)).foregroundColor(Sky.ink)
                        Spacer()
                        // A warm green "Support 🎁" button (the dark ink button looked cold here).
                        Button { Task { await donations.buy(tier) } } label: {
                            HStack(spacing: 8) {
                                Text(L("donate_button")).font(.system(size: 15, weight: .semibold)).lineLimit(1)
                                Text("🎁").font(.system(size: 17))
                            }
                            .foregroundColor(.white)
                            .frame(width: 160, height: 48).background(Capsule().fill(Color(hex: 0x1E9E5A)))
                        }
                        .disabled(donations.products[tier] == nil || donations.status == .purchasing)
                        .opacity(donations.products[tier] == nil || donations.status == .purchasing ? 0.4 : 1)
                    }
                }
            }
            NoteText(text: L("support_unlocks_nothing"))
            NoteText(text: L("donate_secure"))
            SectionLabel(text: L("support_other_ways"))
            KitCard(action: onPromise) {
                HStack(spacing: 14) {
                    BookHeartGlyph(tint: Sky.teal)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(L("support_promise_link")).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink)
                        Text(L("promise_card_title")).font(.system(size: 13)).foregroundColor(Sky.muted)
                    }
                    Spacer()
                    Image(systemName: "chevron.forward").foregroundColor(Sky.muted)
                }
            }
        }
        .task { if donations.products.isEmpty { await donations.load() } }
    }
}

struct PromiseView: View {
    let onBack: () -> Void
    let onSupport: () -> Void
    var body: some View {
        ToolScaffold(title: L("promise_title"), subtitle: L("promise_subtitle"), onBack: onBack) {
            PromiseSection(icon: "iphone", title: L("promise_sec_device")) { PBody(L("promise_device_body")) }
            PromiseSection(icon: "icloud.slash", title: L("promise_sec_never")) { PBody(L("promise_never_body")) }
            PromiseSection(icon: "globe", title: L("promise_sec_internet")) {
                PBody(L("promise_internet_intro"))
                ForEach(["promise_net_times", "promise_net_quran", "promise_net_place"], id: \.self) { k in
                    HStack(alignment: .top) { Text("•").foregroundColor(Sky.teal); PBody(L(k)) }
                }
            }
            PromiseSection(icon: "hands.and.sparkles", title: L("promise_sec_funding")) {
                PBody(L("promise_funding_body"))
                if Donations.shared.available { PrimaryButton(title: L("promise_support_button"), action: onSupport) }
            }
        }
    }

    private struct PBody: View {
        let text: String
        init(_ t: String) { text = t }
        var body: some View { Text(text).font(.system(size: 14)).foregroundColor(Sky.inkSoft) }
    }
}

struct PromiseSection<Content: View>: View {
    let icon: String
    let title: String
    @ViewBuilder var content: () -> Content
    var body: some View {
        KitCard {
            HStack(spacing: 12) {
                Image(systemName: icon).foregroundColor(Sky.teal).frame(width: 36, height: 36).background(Circle().fill(Sky.tealBg))
                Text(title).font(.system(size: 16, weight: .semibold)).foregroundColor(Sky.ink)
            }
            content()
        }
    }
}
