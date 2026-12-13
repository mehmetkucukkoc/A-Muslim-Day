import SwiftUI
import AVFoundation

enum DhikrSection: Int { case tesbihat = 0, duas = 1, dhikr = 2 }

private let gold = Color(hex: 0xFFD27A)
private let goldDeep = Color(hex: 0xE8B04A)
private let mint = Color(hex: 0x5FD3B8)
private let prayerShort = ["pt_s_fajr", "pt_s_dhuhr", "pt_s_asr", "pt_s_maghrib", "pt_s_isha"]
private let prayerKeys = ["fajr", "dhuhr", "asr", "maghrib", "isha"]

/// Daily counts of remembrance (the Android DhikrStore): today's counts per item, daily totals.
final class DhikrStore: ObservableObject {
    static let shared = DhikrStore()
    private let prefs = Prefs(name: "core_dhikr")
    @Published private(set) var version = 0

    private var today: String { LocalDay.today.description }

    func count(_ id: String) -> Int { prefs.int("c:\(today):\(id)") }

    func setCount(_ id: String, _ value: Int) {
        let delta = value - count(id)
        prefs.set("c:\(today):\(id)", value)
        if delta != 0 {
            prefs.set("t:\(today)", max(0, total(LocalDay.today) + delta))
            prefs.set("t:all", max(0, allTime() + delta))
        }
        version += 1
    }

    func total(_ d: LocalDay) -> Int { prefs.int("t:\(d)") }
    func allTime() -> Int { prefs.int("t:all") }
    func monthTotal(_ d: LocalDay) -> Int { (1...d.day).reduce(0) { $0 + total(LocalDay(year: d.year, month: d.month, day: $1)) } }

    func streak(_ d: LocalDay) -> Int {
        var day = total(d) > 0 ? d : d.plus(-1)
        var n = 0
        while total(day) > 0 { n += 1; day = day.plus(-1) }
        return n
    }

    func bestStreak() -> Int {
        let days = prefs.keys.compactMap { k -> LocalDay? in
            guard k.hasPrefix("t:"), k != "t:all" else { return nil }
            return LocalDay(iso: String(k.dropFirst(2)))
        }.filter { total($0) > 0 }.sorted()
        var best = 0, run = 0
        var prev: LocalDay?
        for d in days {
            run = (prev.map { $0.plus(1) == d } ?? false) ? run + 1 : 1
            best = max(best, run)
            prev = d
        }
        return best
    }

    /// Remembrances the user added (same JSON key and shape as Android, so backups move between phones).
    func customs() -> [CustomDhikr] {
        guard let s = prefs.string("custom_dhikr"), let d = s.data(using: .utf8),
              let list = try? JSONDecoder().decode([CustomDhikr].self, from: d) else { return [] }
        return list.map { var c = $0; c.target = min(max(c.target, 1), 100_000); return c }
    }
    private func saveCustoms(_ list: [CustomDhikr]) {
        if let d = try? JSONEncoder().encode(list) { prefs.set("custom_dhikr", String(decoding: d, as: UTF8.self)) }
        version += 1
    }
    @discardableResult
    func addCustom(name: String, arabic: String, target: Int) -> CustomDhikr {
        let c = CustomDhikr(id: "custom_\(Int(Date().timeIntervalSince1970 * 1000))", name: name.trimmingCharacters(in: .whitespaces),
                            arabic: arabic.trimmingCharacters(in: .whitespaces), target: min(max(target, 1), 100_000))
        saveCustoms(customs() + [c])
        return c
    }
    func updateCustom(_ c: CustomDhikr) { saveCustoms(customs().map { $0.id == c.id ? c : $0 }) }
    func deleteCustom(_ id: String) { saveCustoms(customs().filter { $0.id != id }) }
    /// The user's own dhikr first, then the built-in counters.
    var counters: [Dhikr] { customs().map(Dhikr.init(custom:)) + Adhkar.counters }

    var selected: String {
        get { prefs.string("selected") ?? "" }
        set { prefs.set("selected", newValue) }
    }

    func prune() {
        let keepFrom = LocalDay.today.plus(-400).description
        for k in prefs.keys {
            if k.hasPrefix("c:") && !k.hasPrefix("c:\(today):") { prefs.remove(k) }
            else if k.hasPrefix("t:") && k != "t:all", String(k.dropFirst(2)) < keepFrom { prefs.remove(k) }
        }
    }
}

/// A rough guess of the prayer just prayed, used only when the tab is opened without a choice.
private func guessPrayer() -> Int {
    let c = Calendar.current.dateComponents([.hour, .minute], from: Date())
    let m = (c.hour ?? 0) * 60 + (c.minute ?? 0)
    if m < 11 * 60 { return 0 }
    if m < 15 * 60 { return 1 }
    if m < 17 * 60 + 45 { return 2 }
    if m < 19 * 60 + 45 { return 3 }
    return 4
}

struct DhikrTab: View {
    @EnvironmentObject var router: Router
    @ObservedObject private var store = DhikrStore.shared
    @ObservedObject private var favorites = FavoritesStore.shared
    @State private var morning = Calendar.current.component(.hour, from: Date()) < 14
    @State private var prayer = guessPrayer()
    @State private var selectedId = ""
    @State private var editing: CustomDhikr?
    @State private var highlight: String?

    var body: some View {
        let _ = store.version
        ScrollViewReader { proxy in
            ScrollView {
                LazyVStack(alignment: .leading, spacing: 0) {
                    header.id("top")
                    switch router.dhikrSection {
                    case .tesbihat: tesbihat
                    case .duas: duas
                    case .dhikr: dhikr(proxy)
                    }
                    Text(L("content_sources_note")).font(.system(size: 11)).foregroundColor(Sky.muted)
                        .padding(.horizontal, 24).padding(.vertical, 20)
                }
            }
            .background(Sky.ground)
            .ignoresSafeArea(edges: .top)
            .sheet(item: $editing) { e in
                CustomDhikrSheet(initial: e, onSave: { name, arabic, target in
                    if e.id.isEmpty {
                        let c = store.addCustom(name: name, arabic: arabic, target: target)
                        selectedId = c.id; store.selected = c.id
                    } else {
                        var u = e; u.name = name.trimmingCharacters(in: .whitespaces); u.arabic = arabic.trimmingCharacters(in: .whitespaces); u.target = target
                        store.updateCustom(u)
                    }
                    withAnimation { proxy.scrollTo("counter", anchor: .top) }
                }, onDelete: e.id.isEmpty ? nil : {
                    store.deleteCustom(e.id)
                    if selectedId == e.id { selectedId = Adhkar.counters.first?.id ?? ""; store.selected = selectedId }
                })
            }
            .onAppear {
                store.prune()
                if selectedId.isEmpty {
                    selectedId = store.counters.contains { $0.id == store.selected } ? store.selected : (Adhkar.counters.first?.id ?? "")
                }
                applyFocus(proxy)
            }
            .onChange(of: router.dhikrFocus) { _ in applyFocus(proxy) }
        }
    }

    /// A Today item opens the matching part: the tesbihat of that prayer, the du'a (framed in gold
    /// for a moment), a counter, or the morning or evening remembrances.
    private func applyFocus(_ proxy: ScrollViewProxy) {
        guard let focus = router.dhikrFocus else { return }
        router.dhikrFocus = nil
        if focus.hasPrefix("@p"), let p = Int(focus.dropFirst(2)) { prayer = min(4, max(0, p)) }
        else if focus == "@morning" { morning = true }
        else if focus == "@evening" { morning = false }
        else if store.counters.contains(where: { $0.id == focus }) { selectedId = focus; store.selected = focus }
        Task {
            try? await Task.sleep(nanoseconds: 350_000_000)
            if router.dhikrSection == .duas && Adhkar.duas.contains(where: { $0.id == focus }) {
                highlight = focus
                withAnimation { proxy.scrollTo("dua_" + focus, anchor: .top) }
                try? await Task.sleep(nanoseconds: 2_600_000_000)
                highlight = nil
            } else if router.dhikrSection == .dhikr && (focus == "@morning" || focus == "@evening") {
                withAnimation { proxy.scrollTo("me_head", anchor: .top) }
            }
        }
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack(alignment: .bottom) {
                Text(L("dhikr_title")).font(.system(size: 30, weight: .semibold, design: .serif)).foregroundColor(.white)
                Spacer()
                let total = store.total(.today)
                if total > 0 {
                    Text(L("dhikr_today_total", total)).font(.system(size: 13, weight: .semibold)).foregroundColor(gold)
                        .padding(.horizontal, 12).padding(.vertical, 6).background(Capsule().fill(Color.white.opacity(0.1)))
                }
            }
            Segmented(options: [L("dhikr_tab_tesbihat"), L("dhikr_tab_duas"), L("dhikr_tab_dhikr")], selected: router.dhikrSection.rawValue) {
                router.dhikrSection = DhikrSection(rawValue: $0) ?? .tesbihat
            }
        }
        .padding(.horizontal, 20).padding(.top, 64).padding(.bottom, 20)
        .background(
            ZStack(alignment: .topTrailing) {
                headerGradient
                Circle().fill(RadialGradient(colors: [gold.opacity(0.2), .clear], center: .center, startRadius: 0, endRadius: 100))
                    .frame(width: 200, height: 200).offset(x: 60, y: -50)
            }
        )
        .clipShape(UnevenRoundedCornersShape(bottom: 32))
    }

    // MARK: Tesbihat

    @ViewBuilder private var tesbihat: some View {
        let steps = Adhkar.tesbihat(prayer)
        let keyOf: (Dhikr) -> String = { $0.id + "@" + prayerKeys[prayer] }
        let done = steps.filter { store.count(keyOf($0)) >= $0.count }.count
        VStack(spacing: 12) {
            HStack(spacing: 6) {
                ForEach(0..<5) { i in
                    Button { prayer = i } label: {
                        Text(L(prayerShort[i])).font(.system(size: 13, weight: .semibold)).lineLimit(1).minimumScaleFactor(0.7)
                            .foregroundColor(i == prayer ? Sky.onInk : Sky.ink)
                            .frame(maxWidth: .infinity).frame(height: 40)
                            .background(Capsule().fill(i == prayer ? Sky.ink : Sky.card))
                            .overlay(Capsule().stroke(i == prayer ? .clear : Sky.line))
                    }
                }
            }
            VStack(alignment: .leading, spacing: 10) {
                Text(L("tsb_intro")).font(.system(size: 13)).foregroundColor(Sky.inkSoft)
                HStack(spacing: 12) {
                    ProgressLine(done: done, total: steps.count)
                    Text(L("dhikr_progress", done, steps.count)).font(.system(size: 12, weight: .semibold)).foregroundColor(Sky.inkSoft)
                    SoundToggle()
                    RoundAction(icon: "arrow.counterclockwise", label: L("dhikr_reset"), tint: Sky.inkSoft) {
                        steps.forEach { store.setCount(keyOf($0), 0) }
                    }
                }
            }
            .padding(16).frame(maxWidth: .infinity, alignment: .leading)
            .background(RoundedRectangle(cornerRadius: 20).fill(Sky.card))
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(Sky.line.opacity(0.7)))
        }
        .padding(.horizontal, 16).padding(.top, 16).padding(.bottom, 4)
        ForEach(steps) { d in
            let key = keyOf(d)
            DhikrCardView(d: d, count: store.count(key), onCount: {
                // A counted item (33, 34...) does not stop at its number: it goes on in rounds (34 starts round 2 at 1).
                let next = d.count > 1 ? store.count(key) + 1 : min(d.count, store.count(key) + 1)
                store.setCount(key, next)
                BeadClick.shared.play()
                if next % max(1, d.count) == 0 {
                    UINotificationFeedbackGenerator().notificationOccurred(.success)
                    if next == d.count && steps.allSatisfy({ store.count(keyOf($0)) >= $0.count }) { Gratitude.shared.show(.dhikr) }
                } else {
                    UIImpactFeedbackGenerator(style: .light).impactOccurred()
                }
            })
        }
    }

    // MARK: Du'as

    @ViewBuilder private var duas: some View {
        ForEach(DuaGroup.allCases, id: \.self) { group in
            GroupTitle(text: L(group.titleKey))
            ForEach(Adhkar.duas.filter { $0.group == group }) { d in
                DuaCard(d: d, favorite: favorites.contains("dua_" + d.id), highlight: highlight == d.id)
                    .id("dua_" + d.id)
            }
        }
    }

    // MARK: Counter and morning/evening

    @ViewBuilder private func dhikr(_ proxy: ScrollViewProxy) -> some View {
        let counters = store.counters
        let customs = store.customs()
        let current = counters.first { $0.id == selectedId } ?? Adhkar.counters.first
        if let c = current {
            CounterCard(current: c, count: store.count(c.id)) { store.setCount(c.id, $0) }.id("counter")
        }
        GroupTitle(text: L("dhikr_choose"))
        AddCustomRow { editing = CustomDhikr(id: "", name: "", arabic: "", target: 100) }
        ForEach(counters) { d in
            let custom = customs.first { $0.id == d.id }
            CounterRow(d: d, count: store.count(d.id), selected: d.id == current?.id, onEdit: custom.map { c in { editing = c } }) {
                selectedId = d.id
                store.selected = d.id
                withAnimation { proxy.scrollTo("counter", anchor: .top) }
            }
        }
        TrackerLink { router.openTool = .dhikrTracker }
        let list = Adhkar.morningEvening.filter { $0.time == .both || ($0.time == .morning) == morning }
        let meKey: (Dhikr) -> String = { $0.id + (morning ? "@m" : "@e") }
        let meDone = list.filter { store.count(meKey($0)) >= $0.count }.count
        VStack(alignment: .leading, spacing: 12) {
            GroupTitle(text: L("dhikr_tab_morning_evening"), padded: false)
            HStack(spacing: 10) {
                TimeToggle(icon: "sun.max", label: L("dhikr_morning"), selected: morning) { morning = true }
                TimeToggle(icon: "moon.stars", label: L("dhikr_evening"), selected: !morning) { morning = false }
            }
            VStack(alignment: .leading, spacing: 10) {
                Text(L(morning ? "dhikr_morning_d" : "dhikr_evening_d")).font(.system(size: 13)).foregroundColor(Sky.inkSoft)
                HStack(spacing: 12) {
                    ProgressLine(done: meDone, total: list.count)
                    Text(L("dhikr_progress", meDone, list.count)).font(.system(size: 12, weight: .semibold)).foregroundColor(Sky.inkSoft)
                }
            }
            .padding(16).frame(maxWidth: .infinity, alignment: .leading)
            .background(RoundedRectangle(cornerRadius: 20).fill(Sky.card))
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(Sky.line.opacity(0.7)))
        }
        .padding(.horizontal, 16).padding(.top, 16).padding(.bottom, 4)
        .id("me_head")
        ForEach(list) { d in
            let key = meKey(d)
            DhikrCardView(d: d, count: store.count(key), onCount: { store.setCount(key, min(d.count, store.count(key) + 1)) })
        }
    }
}

// MARK: - Pieces

struct Segmented: View {
    let options: [String]
    let selected: Int
    let onSelect: (Int) -> Void
    var body: some View {
        HStack(spacing: 0) {
            ForEach(options.indices, id: \.self) { i in
                Button { onSelect(i) } label: {
                    Text(options[i]).font(.system(size: 13, weight: .semibold)).lineLimit(1).minimumScaleFactor(0.68)
                        .foregroundColor(i == selected ? Sky.deepInk : .white.opacity(0.85))
                        .frame(maxWidth: .infinity).frame(height: 38)
                        .background(Capsule().fill(i == selected ? Color.white : .clear))
                }
            }
        }
        .padding(4)
        .background(Capsule().fill(Color.white.opacity(0.1)))
    }
}

struct ProgressLine: View {
    let done: Int
    let total: Int
    var body: some View {
        GeometryReader { g in
            ZStack(alignment: .leading) {
                Capsule().fill(Sky.line)
                Capsule().fill(done == total && total > 0 ? Sky.teal : goldDeep)
                    .frame(width: total == 0 ? 0 : g.size.width * CGFloat(done) / CGFloat(total))
                    .animation(.easeOut, value: done)
            }
        }
        .frame(height: 8)
    }
}

struct RoundAction: View {
    let icon: String
    let label: String
    let tint: Color
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Image(systemName: icon).font(.system(size: 15)).foregroundColor(tint)
                .frame(width: 38, height: 38).background(Circle().fill(Sky.ground))
        }
        .accessibilityLabel(label)
    }
}

struct GroupTitle: View {
    let text: String
    var padded = true
    var body: some View {
        HStack(spacing: 8) {
            RoundedRectangle(cornerRadius: 2).fill(goldDeep).frame(width: 14, height: 3)
            Text(text.uppercased()).font(.system(size: 11, weight: .semibold)).tracking(1.1).foregroundColor(Sky.muted)
        }
        .padding(.leading, padded ? 22 : 6).padding(.top, padded ? 22 : 6).padding(.bottom, padded ? 6 : 0)
    }
}

struct ArabicText: View {
    let text: String
    var size: CGFloat = 23
    var color: Color = Sky.ink
    var center = false
    var body: some View {
        Text(text).font(arabicFont(size)).lineSpacing(size * 0.6).foregroundColor(color)
            .multilineTextAlignment(center ? .center : .trailing)
            .frame(maxWidth: .infinity, alignment: center ? .center : .trailing)
            .environment(\.layoutDirection, .rightToLeft)
    }
}

struct DhikrCardView: View {
    let d: Dhikr
    let count: Int?
    let onCount: (() -> Void)?
    var highlight = false

    var body: some View {
        let done = count.map { $0 >= d.count } ?? false
        VStack(alignment: .leading, spacing: 10) {
            ArabicText(text: d.arabic, color: done ? Sky.inkSoft : Sky.ink)
            Text(d.translit).font(.system(size: 13)).italic().foregroundColor(Sky.inkSoft)
            Text(d.meaning).font(.system(size: 14)).foregroundColor(Sky.ink)
            if let n = d.noteKey { Text(L(n)).font(.system(size: 13)).foregroundColor(Sky.inkSoft) }
            Divider()
            HStack {
                Text(d.sourcesText).font(.system(size: 12)).foregroundColor(Sky.muted)
                Spacer()
                if let c = count {
                    CountBadge(count: c, target: d.count, onCount: (d.count > 1 || !done) ? onCount : nil)
                } else {
                    ShareLink(item: shareText(d)) {
                        Image(systemName: "square.and.arrow.up").foregroundColor(Sky.inkSoft).frame(width: 38, height: 38).background(Circle().fill(Sky.ground))
                    }
                }
            }
        }
        .padding(18)
        .background(RoundedRectangle(cornerRadius: 24).fill(Sky.card))
        .overlay(RoundedRectangle(cornerRadius: 24).stroke(highlight ? goldDeep : (done ? Sky.teal.opacity(0.55) : Sky.line.opacity(0.7)), lineWidth: highlight ? 2 : 1))
        .padding(.horizontal, 16).padding(.vertical, 6)
    }
}

func shareText(_ d: Dhikr, title: String? = nil) -> String {
    [title ?? "", d.arabic, d.translit, d.meaning, d.sourcesText, L("shared_from_app")].filter { !$0.isEmpty }.joined(separator: "\n\n")
}

struct CountBadge: View {
    let count: Int
    let target: Int
    var onCount: (() -> Void)? = nil
    var body: some View {
        let t = max(1, target)
        let round = count <= 0 ? 1 : (count - 1) / t + 1
        let inRound = count <= 0 ? 0 : (count - 1) % t + 1
        // Done shows the green check at the end of each round; in the middle of a later round the ring fills again.
        let done = target > 1 ? inRound == t : count >= target
        let content = HStack(spacing: 8) {
            if target > 1 || !done {
                VStack(alignment: .trailing, spacing: 1) {
                    Text(target > 1 ? "\(inRound) / \(target)" : L("dhikr_mark_read"))
                        .font(.system(size: 12, weight: .semibold)).foregroundColor(done ? Sky.teal : Sky.amberInk)
                    if target > 1 && round > 1 {
                        Text(L("dhikr_round", round)).font(.system(size: 11)).foregroundColor(Sky.muted)
                    }
                }
            }
            ZStack {
                if done {
                    Circle().fill(Sky.teal)
                    Image(systemName: "checkmark").font(.system(size: 15, weight: .bold)).foregroundColor(.white)
                } else {
                    Circle().stroke(Sky.line, lineWidth: 3)
                    Circle().trim(from: 0, to: CGFloat(inRound) / CGFloat(t))
                        .stroke(goldDeep, style: StrokeStyle(lineWidth: 3, lineCap: .round)).rotationEffect(.degrees(-90))
                        .animation(.easeOut(duration: 0.2), value: count)
                    Image(systemName: "hand.tap").font(.system(size: 13)).foregroundColor(Sky.amberInk)
                }
            }
            .frame(width: 34, height: 34)
        }
        .padding(.leading, 10).padding(.vertical, 4).padding(.trailing, 4)
        if let tap = onCount {
            Button(action: tap) { content.contentShape(Capsule()) }
                .buttonStyle(.plain)
                .accessibilityLabel(L("dhikr_tap"))
        } else {
            content
        }
    }
}

struct DuaCard: View {
    let d: Dhikr
    let favorite: Bool
    let highlight: Bool

    var body: some View {
        let title = d.titleKey.map { L($0) } ?? L("dhikr_tab_duas")
        let body = [d.translit, d.meaning].filter { !$0.isEmpty }.joined(separator: "\n\n")
        VStack(alignment: .leading, spacing: 10) {
            Text(title).font(.system(size: 17, weight: .semibold, design: .serif)).foregroundColor(Sky.amberInk)
            ArabicText(text: d.arabic)
            Text(d.translit).font(.system(size: 13)).italic().foregroundColor(Sky.inkSoft)
            Text(d.meaning).font(.system(size: 14)).foregroundColor(Sky.ink)
            if let n = d.noteKey { Text(L(n)).font(.system(size: 13)).foregroundColor(Sky.inkSoft) }
            Divider()
            HStack(spacing: 8) {
                Text(d.sourcesText).font(.system(size: 12)).foregroundColor(Sky.muted)
                Spacer()
                RoundAction(icon: favorite ? "heart.fill" : "heart", label: L(favorite ? "kit_favorite_remove" : "kit_favorite_add"),
                            tint: favorite ? Color(hex: 0xE0566B) : Sky.inkSoft) {
                    FavoritesStore.shared.toggle(Favorite(id: "dua_" + d.id, type: L("dhikr_tab_duas"), title: title, arabic: d.arabic,
                                                          meaning: body, source: d.sourcesText, category: L("dhikr_tab_duas")))
                }
                ShareLink(item: shareText(d, title: title)) {
                    Image(systemName: "square.and.arrow.up").foregroundColor(Sky.inkSoft).frame(width: 38, height: 38).background(Circle().fill(Sky.ground))
                }
                .accessibilityLabel(L("share"))
            }
        }
        .padding(18)
        .background(RoundedRectangle(cornerRadius: 24).fill(Sky.card))
        .overlay(RoundedRectangle(cornerRadius: 24).stroke(highlight ? goldDeep : Sky.line.opacity(0.7), lineWidth: highlight ? 2 : 1))
        .padding(.horizontal, 16).padding(.vertical, 6)
    }
}

struct CounterCard: View {
    let current: Dhikr
    let count: Int
    let onSet: (Int) -> Void
    @State private var pulse = false

    private func countOnce() {
        let next = count + 1
        onSet(next)
        BeadClick.shared.play()
        withAnimation(.spring(response: 0.15, dampingFraction: 0.45)) { pulse = true }
        withAnimation(.spring(response: 0.3, dampingFraction: 0.45).delay(0.1)) { pulse = false }
        if next % max(1, current.count) == 0 {
            UINotificationFeedbackGenerator().notificationOccurred(.success)
            if next == current.count { Gratitude.shared.show(.dhikr) }
        } else {
            UIImpactFeedbackGenerator(style: .light).impactOccurred()
        }
    }

    var body: some View {
        let finished = count > 0 && count % max(1, current.count) == 0
        VStack(spacing: 14) {
            VStack(spacing: 10) {
                Text(L("dhikr_times", current.count)).font(.system(size: 12, weight: .semibold)).foregroundColor(gold)
                    .padding(.horizontal, 12).padding(.vertical, 5).background(Capsule().fill(Color.white.opacity(0.1)))
                ArabicText(text: current.arabic, size: 30, color: .white, center: true)
                if !current.translit.isEmpty {
                    Text(current.translit).font(.system(size: 14)).italic().foregroundColor(.white.opacity(0.75)).multilineTextAlignment(.center)
                }
                if !current.meaningKey.isEmpty {
                    Text(current.meaning).font(.system(size: 13)).foregroundColor(.white.opacity(0.55)).multilineTextAlignment(.center)
                }
                // Only the ring in the middle counts; it does not stop at the number but goes on in rounds.
                Button(action: countOnce) {
                    Ring(count: count, target: current.count).contentShape(Circle())
                }
                .buttonStyle(.plain)
                .scaleEffect(pulse ? 0.96 : 1).padding(.top, 4)
                .accessibilityLabel(L("dhikr_tap"))
                Text(L(finished ? "dhikr_done" : "dhikr_tap")).font(.system(size: 12, weight: .medium)).foregroundColor(finished ? mint : .white.opacity(0.55))
            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 20).padding(.vertical, 22)
            .background(
                ZStack {
                    headerGradient
                    Circle().fill(RadialGradient(colors: [(finished ? mint : gold).opacity(0.1), .clear], center: .center, startRadius: 0, endRadius: 160)).frame(width: 320, height: 320)
                }
            )
            .overlay(alignment: .topTrailing) { SoundToggle(onDark: true).padding(10) }
            .clipShape(RoundedRectangle(cornerRadius: 28, style: .continuous))
            .shadow(color: .black.opacity(0.15), radius: 6, y: 3)
            HStack(spacing: 10) {
                PillButton(icon: "arrow.uturn.backward", label: L("dhikr_undo")) { if count > 0 { onSet(count - 1) } }
                PillButton(icon: "arrow.counterclockwise", label: L("dhikr_reset")) { onSet(0) }
            }
            if !current.sources.isEmpty {
                Text(current.sourcesText).font(.system(size: 12)).foregroundColor(Sky.muted).frame(maxWidth: .infinity, alignment: .leading).padding(.horizontal, 6)
            }
            if let n = current.noteKey {
                Text(L(n)).font(.system(size: 13)).foregroundColor(Sky.inkSoft).frame(maxWidth: .infinity, alignment: .leading).padding(.horizontal, 6)
            }
        }
        .padding(16)
    }
}

struct Ring: View {
    let count: Int
    let target: Int
    var body: some View {
        let t = max(1, target)
        let round = count <= 0 ? 1 : (count - 1) / t + 1
        let inRound = count <= 0 ? 0 : (count - 1) % t + 1
        let p = CGFloat(inRound) / CGFloat(t)
        ZStack {
            Circle().fill(Color.white.opacity(0.05)).padding(12)
            Circle().stroke(Color.white.opacity(0.12), lineWidth: 12).padding(6)
            Circle().trim(from: 0, to: p)
                .stroke(p >= 1 ? AngularGradient(colors: [mint, mint], center: .center) : AngularGradient(colors: [goldDeep, gold, goldDeep], center: .center),
                        style: StrokeStyle(lineWidth: 12, lineCap: .round))
                .rotationEffect(.degrees(-90)).padding(6)
                .animation(.easeOut(duration: 0.25), value: count)
            VStack(spacing: 0) {
                Text("\(inRound)").font(.system(size: 60, weight: .semibold, design: .serif)).foregroundColor(.white)
                Text("/ \(target)").font(.system(size: 14)).foregroundColor(.white.opacity(0.55))
                if round > 1 {
                    Text(L("dhikr_round", round)).font(.system(size: 12, weight: .semibold)).foregroundColor(gold).padding(.top, 2)
                }
            }
        }
        .frame(width: 210, height: 210)
    }
}

struct PillButton: View {
    let icon: String
    let label: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack(spacing: 8) {
                Image(systemName: icon).foregroundColor(Sky.inkSoft)
                Text(label).font(.system(size: 14, weight: .medium)).foregroundColor(Sky.ink).lineLimit(1)
            }
            .frame(maxWidth: .infinity).frame(height: 48)
            .background(Capsule().fill(Sky.card))
            .overlay(Capsule().stroke(Sky.line))
        }
    }
}

struct CounterRow: View {
    let d: Dhikr
    let count: Int
    let selected: Bool
    var onEdit: (() -> Void)? = nil
    let onClick: () -> Void
    var body: some View {
        let done = count >= d.count
        Button(action: onClick) {
            HStack(spacing: 12) {
                VStack(alignment: .leading, spacing: 4) {
                    ArabicText(text: d.arabic, size: 19).lineLimit(1)
                    if !d.translit.isEmpty {
                        Text(d.translit).font(.system(size: 12)).italic().foregroundColor(Sky.inkSoft).lineLimit(1)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                if let e = onEdit {
                    Button(action: e) { Image(systemName: "pencil").foregroundColor(Sky.muted).padding(6) }
                        .buttonStyle(.plain).accessibilityLabel(L("dhikr_custom_edit"))
                }
                VStack(alignment: .trailing, spacing: 4) {
                    Text(L("dhikr_times", d.count)).font(.system(size: 13, weight: .semibold)).foregroundColor(Sky.amberInk)
                        .padding(.horizontal, 10).padding(.vertical, 4).background(Capsule().fill(goldDeep.opacity(0.14)))
                    HStack(spacing: 4) {
                        if done { Image(systemName: "checkmark.circle.fill").font(.system(size: 13)).foregroundColor(Sky.teal) }
                        Text("\(count)/\(d.count)").font(.system(size: 12)).foregroundColor(done ? Sky.teal : Sky.muted)
                    }
                }
            }
            .padding(.horizontal, 16).padding(.vertical, 12)
            .background(RoundedRectangle(cornerRadius: 20).fill(selected ? goldDeep.opacity(0.14) : Sky.card))
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(selected ? goldDeep : Sky.line.opacity(0.7), lineWidth: selected ? 1.5 : 1))
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 16).padding(.vertical, 5)
    }
}

struct TrackerLink: View {
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack(spacing: 14) {
                Image(systemName: "chart.bar").foregroundColor(Sky.teal).frame(width: 40, height: 40)
                    .background(RoundedRectangle(cornerRadius: 12).fill(Sky.teal.opacity(0.14)))
                VStack(alignment: .leading, spacing: 2) {
                    Text(L("tool_dhikr_tracker")).font(.system(size: 15, weight: .medium)).foregroundColor(Sky.ink)
                    Text(L("tool_dhikr_tracker_d")).font(.system(size: 12)).foregroundColor(Sky.muted).multilineTextAlignment(.leading)
                }
                Spacer()
                Image(systemName: "chevron.forward").foregroundColor(Sky.muted)
            }
            .padding(16)
            .background(RoundedRectangle(cornerRadius: 20).fill(Sky.card))
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(Sky.line.opacity(0.7)))
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 16).padding(.top, 14).padding(.bottom, 4)
    }
}

struct TimeToggle: View {
    let icon: String
    let label: String
    let selected: Bool
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack(spacing: 8) {
                Image(systemName: icon).foregroundColor(selected ? gold : Sky.muted)
                Text(label).font(.system(size: 14, weight: .semibold)).foregroundColor(selected ? Sky.onInk : Sky.ink)
            }
            .frame(maxWidth: .infinity).frame(height: 46)
            .background(Capsule().fill(selected ? Sky.ink : Sky.card))
            .overlay(Capsule().stroke(selected ? .clear : Sky.line))
        }
    }
}

/// "Add your own dhikr" above the list of counters.
struct AddCustomRow: View {
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack(spacing: 10) {
                Image(systemName: "plus").foregroundColor(Sky.amberInk)
                VStack(alignment: .leading, spacing: 2) {
                    Text(L("dhikr_custom_add")).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink)
                    Text(L("dhikr_custom_add_d")).font(.system(size: 12)).foregroundColor(Sky.muted)
                }
                Spacer()
            }
            .padding(.horizontal, 16).padding(.vertical, 14)
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(goldDeep.opacity(0.6), lineWidth: 1))
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 16).padding(.vertical, 6)
    }
}

/// Add or edit a user's own remembrance: its name, optional Arabic, and the target count.
struct CustomDhikrSheet: View {
    let initial: CustomDhikr
    let onSave: (String, String, Int) -> Void
    let onDelete: (() -> Void)?
    @State private var name = ""
    @State private var arabic = ""
    @State private var target = ""
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        let count = Int(target)
        let valid = !name.trimmingCharacters(in: .whitespaces).isEmpty && count.map { (1...100_000).contains($0) } == true
        NavigationStack {
            Form {
                TextField(L("dhikr_custom_name"), text: $name, prompt: Text("Subhanallahi ve bihamdihi"))
                    .onChange(of: name) { v in if v.count > 80 { name = String(v.prefix(80)) } }
                TextField(L("dhikr_custom_arabic"), text: $arabic, axis: .vertical)
                    .font(.system(size: 20)).multilineTextAlignment(.trailing)
                    .onChange(of: arabic) { v in if v.count > 200 { arabic = String(v.prefix(200)) } }
                TextField(L("dhikr_custom_count"), text: $target).keyboardType(.numberPad)
                    .onChange(of: target) { v in let f = String(v.filter(\.isNumber).prefix(6)); if f != v { target = f } }
                if let del = onDelete {
                    Button(L("dhikr_custom_delete"), role: .destructive) { del(); dismiss() }
                }
            }
            .navigationTitle(L(initial.id.isEmpty ? "dhikr_custom_add" : "dhikr_custom_edit"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) { Button(L("kit_cancel")) { dismiss() } }
                ToolbarItem(placement: .confirmationAction) {
                    Button(L("dhikr_custom_save")) { if let c = count { onSave(name, arabic, c); dismiss() } }.disabled(!valid)
                }
            }
        }
        .onAppear { name = initial.name; arabic = initial.arabic; target = String(initial.target) }
        .presentationDetents([.medium, .large])
    }
}

/// The speaker button that turns the bead click on or off; the choice is kept.
struct SoundToggle: View {
    var onDark = false
    @State private var on = BeadClick.shared.isOn
    var body: some View {
        Button {
            on.toggle()
            BeadClick.shared.isOn = on
        } label: {
            Image(systemName: on ? "speaker.wave.2" : "speaker.slash")
                .font(.system(size: 15))
                .foregroundColor(onDark ? .white.opacity(0.85) : Sky.inkSoft)
                .frame(width: 38, height: 38)
                .background(Circle().fill(onDark ? Color.white.opacity(0.12) : Sky.ground))
        }
        .buttonStyle(.plain)
        .accessibilityLabel(L(on ? "dhikr_sound_off" : "dhikr_sound_on"))
    }
}

/// A soft wooden "tick" like a prayer bead, made in code. It plays as an ambient sound,
/// so the silent switch mutes it and music from other apps keeps playing.
final class BeadClick {
    static let shared = BeadClick()
    private let prefs = Prefs(name: "core_dhikr")
    private var player: AVAudioPlayer?

    var isOn: Bool {
        get { prefs.bool("bead_sound_on", true) }
        set { prefs.set("bead_sound_on", newValue) }
    }

    @MainActor func play() {
        guard isOn else { return }
        // While the Qur'an player is open it owns the audio session; otherwise the click is ambient.
        let session = AVAudioSession.sharedInstance()
        if QuranAudio.shared.surah == nil && session.category != .ambient {
            try? session.setCategory(.ambient, options: [.mixWithOthers])
        }
        if player == nil { player = try? AVAudioPlayer(data: Self.wav()); player?.volume = 0.6; player?.prepareToPlay() }
        guard let p = player else { return }
        p.currentTime = 0
        p.play()
    }

    private static func wav() -> Data {
        let rate = 44100
        let n = Int(Double(rate) * 0.09)
        var out = [Float](repeating: 0, count: n)
        let partials: [Float] = [2150, 3380, 4870, 6900]
        let gains: [Float] = [1, 0.55, 0.32, 0.16]
        let decays: [Float] = [0.011, 0.0075, 0.0055, 0.0035]
        var seed: UInt64 = 7
        func rnd() -> Float {
            seed = seed &* 6364136223846793005 &+ 1442695040888963407
            return Float((seed >> 33) & 0xFFFFFF) / Float(0xFFFFFF)
        }
        func hit(_ start: Int, _ amp: Float) {
            for i in start..<n {
                let t = Float(i - start) / Float(rate)
                var v: Float = 0
                for k in 0..<partials.count {
                    v += gains[k] * exp(-t / decays[k]) * sin(2 * Float.pi * partials[k] * t)
                }
                if t < 0.0015 { v += (rnd() * 2 - 1) * (1 - t / 0.0015) * 0.7 }
                out[i] += amp * v
            }
        }
        hit(0, 1)
        hit(Int(Double(rate) * 0.012), 0.4)
        let peak = max(out.map { abs($0) }.max() ?? 1, 1e-6)
        var pcm = Data(capacity: n * 2)
        for i in 0..<n {
            let fade: Float = i > n - 200 ? Float(n - i) / 200 : 1
            var v = Int16(max(-32767, min(32767, out[i] / peak * 0.5 * fade * 32767)))
            withUnsafeBytes(of: &v) { pcm.append(contentsOf: $0) }
        }
        var d = Data()
        func u32(_ x: UInt32) { var v = x.littleEndian; withUnsafeBytes(of: &v) { d.append(contentsOf: $0) } }
        func u16(_ x: UInt16) { var v = x.littleEndian; withUnsafeBytes(of: &v) { d.append(contentsOf: $0) } }
        d.append(contentsOf: Array("RIFF".utf8)); u32(UInt32(36 + pcm.count)); d.append(contentsOf: Array("WAVE".utf8))
        d.append(contentsOf: Array("fmt ".utf8)); u32(16); u16(1); u16(1); u32(UInt32(rate)); u32(UInt32(rate * 2)); u16(2); u16(16)
        d.append(contentsOf: Array("data".utf8)); u32(UInt32(pcm.count)); d.append(pcm)
        return d
    }
}
