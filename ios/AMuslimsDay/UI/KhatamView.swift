import SwiftUI

private let mGold = Color(hex: 0xFFD27A)
private let mGoldDeep = Color(hex: 0xE8B04A)
private let pages = QuranStore.pageCount

/// Pages and surahs marked as read for the khatm (the Android hatim_progress table).
final class KhatamStore: ObservableObject {
    static let shared = KhatamStore()
    private let prefs = Prefs(name: "core_khatam")
    @Published private(set) var readPages: Set<Int>
    @Published private(set) var readSurahs: Set<Int>

    private init() {
        readPages = Set((UserDefaults.standard.array(forKey: "core_khatam.pages") as? [Int]) ?? [])
        readSurahs = Set((UserDefaults.standard.array(forKey: "core_khatam.surahs") as? [Int]) ?? [])
    }

    private func save() {
        prefs.set("pages", Array(readPages).sorted())
        prefs.set("surahs", Array(readSurahs).sorted())
    }

    func setPage(_ p: Int, _ read: Bool) {
        let before = juzDone
        if read { readPages.insert(p) } else { readPages.remove(p) }
        save()
        celebrate(before)
    }
    func togglePage(_ p: Int) { setPage(p, !readPages.contains(p)) }

    func setRange(_ a: Int, _ b: Int, _ read: Bool) {
        let before = juzDone
        for p in a...b { if read { readPages.insert(p) } else { readPages.remove(p) } }
        save()
        celebrate(before)
    }

    @MainActor func setSurah(_ n: Int, _ read: Bool) {
        if read { readSurahs.insert(n) } else { readSurahs.remove(n) }
        if let s = QuranStore.shared.surah(n) {
            setRange(s.startPage, s.verses.last?.page ?? s.startPage, read)
        }
        save()
    }

    func markUpTo(_ p: Int) { setRange(1, p, true) }
    func reset() { readPages = []; readSurahs = []; save() }

    var juzDone: Int {
        (1...30).filter { j in let (a, b) = KhatamStore.juzRanges[j - 1]; return (a...b).allSatisfy { readPages.contains($0) } }.count
    }

    /// The first page of each juz in the Madani mushaf (604 pages).
    static let juzStarts = [1, 22, 42, 62, 82, 102, 121, 142, 162, 182, 201, 222, 242, 262, 282, 302, 322, 342, 362, 382, 402, 422, 442, 462, 482, 502, 522, 542, 562, 582]
    static let juzRanges: [(Int, Int)] = (0..<30).map { i in (juzStarts[i], i == 29 ? 604 : juzStarts[i + 1] - 1) }

    private func celebrate(_ before: Int) {
        let after = juzDone
        if before < 30 && after == 30 { Task { @MainActor in Gratitude.shared.show(.khatam) } }
    }
}

private struct KhatamSurah { let number: Int; let name: String; let arabic: String; let place: String; let verses: Int; let startPage: Int; let endPage: Int }

@MainActor
private func khatamSurahs() -> [KhatamSurah] {
    let all = QuranStore.shared.surahs
    return all.map { s in
        let end = s.verses.last?.page ?? s.startPage
        let info = QuranStore.info(s.number)
        return KhatamSurah(number: s.number, name: info.name, arabic: s.nameArabic, place: info.place, verses: s.verseCount, startPage: s.startPage, endPage: end)
    }
}

struct KhatamView: View {
    let onBack: () -> Void
    @EnvironmentObject var router: Router
    @ObservedObject private var store = KhatamStore.shared
    @ObservedObject private var quran = QuranStore.shared
    @State private var tab = 0
    @State private var pageFilter = 0
    @State private var surahFilter = 0
    @State private var query = ""
    @State private var confirmReset = false
    @State private var mushafPage: Int?
    @State private var goTo: Int?
    @State private var readerSurah: Int?

    var body: some View {
        if let p = mushafPage {
            MushafReader(startPage: p, onOpenSurah: { s in mushafPage = nil; readerSurah = s }, onClose: { mushafPage = nil })
        } else if let s = readerSurah {
            QuranReaderView(surah: Binding(get: { s }, set: { readerSurah = $0 }), focusVerse: .constant(1),
                            onOpenMushaf: { mushafPage = $0; readerSurah = nil }, onClose: { readerSurah = nil })
        } else {
            tracker.task { await quran.load() }
        }
    }

    private var nextPage: Int {
        let maxRead = store.readPages.max() ?? 0
        return (1...pages).first { !store.readPages.contains($0) && $0 > maxRead } ?? (1...pages).first { !store.readPages.contains($0) } ?? 1
    }

    private var tracker: some View {
        let surahs = khatamSurahs()
        let read = store.readPages
        let surahDone: (KhatamSurah) -> Bool = { s in store.readSurahs.contains(s.number) || (s.startPage...s.endPage).allSatisfy { read.contains($0) } }
        let surahsDone = surahs.filter(surahDone).count
        let progress = Double(min(read.count, pages)) / Double(pages)
        let next = nextPage
        return ToolScaffold(title: L("tool_khatam"), onBack: onBack, header: {
            VStack(spacing: 16) {
                HStack(spacing: 18) {
                    ZStack {
                        Circle().stroke(Color.white.opacity(0.14), lineWidth: 8)
                        Circle().trim(from: 0, to: progress).stroke(mGold, style: StrokeStyle(lineWidth: 8, lineCap: .round)).rotationEffect(.degrees(-90))
                        VStack(spacing: 0) {
                            Text("\(Int(progress * 100))%").font(.system(size: 24, weight: .bold, design: .serif)).foregroundColor(.white)
                            Text("\(read.count)/\(pages)").font(.system(size: 11)).foregroundColor(.white.opacity(0.6))
                        }
                    }
                    .frame(width: 104, height: 104)
                    VStack(spacing: 10) {
                        HeroStat(label: L("kh_tab_pages"), value: read.count, total: pages)
                        HeroStat(label: L("kh_tab_juz"), value: store.juzDone, total: 30)
                        HeroStat(label: L("kh_tab_surahs"), value: surahsDone, total: max(114, surahs.count))
                    }
                }
                Button { mushafPage = next } label: {
                    HStack(spacing: 10) {
                        Image(systemName: "book").foregroundColor(Sky.deepInk)
                        Text(L("kh_continue_fmt", next)).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.deepInk).lineLimit(1)
                        Spacer()
                        Image(systemName: "arrow.forward").foregroundColor(mGold).frame(width: 36, height: 36).background(Circle().fill(Sky.deepInk))
                    }
                    .padding(.leading, 18).padding(.trailing, 8).padding(.vertical, 8)
                    .background(LinearGradient(colors: [Color(hex: 0xFFE3A3), mGold, mGoldDeep], startPoint: .leading, endPoint: .trailing))
                    .clipShape(RoundedRectangle(cornerRadius: 18))
                }
            }
            .padding(.trailing, 4)
        }) {
            VStack(alignment: .leading, spacing: 8) {
                Text(L("kh_goto_title").uppercased()).font(.system(size: 11, weight: .semibold)).tracking(1).foregroundColor(Sky.muted).padding(.leading, 4)
                HStack(spacing: 10) {
                    GoTile(icon: "book.pages", label: L("kh_goto_page")) { goTo = 0 }
                    GoTile(icon: "book", label: L("kh_goto_surah")) { goTo = 1 }
                    GoTile(icon: "square.grid.2x2", label: L("kh_goto_juz")) { goTo = 2 }
                    GoTile(icon: "headphones", label: L("kh_listen")) { goTo = 3 }
                }
            }
            .padding(.horizontal, 16).padding(.vertical, 6)
            Chips(options: [L("kh_tab_pages"), L("kh_tab_juz"), L("kh_tab_surahs")], selected: tab) { tab = $0 }.padding(.top, 10)
            switch tab {
            case 0:
                Chips(options: [L("kh_filter_all_fmt", pages), L("kh_filter_read_fmt", read.count), L("kh_filter_left_fmt", pages - read.count)], selected: pageFilter) { pageFilter = $0 }
                NoteText(text: L("kh_pages_hint"))
                ForEach(1...30, id: \.self) { j in
                    let (a, b) = KhatamStore.juzRanges[j - 1]
                    let shown = (a...b).filter { p in pageFilter == 1 ? read.contains(p) : pageFilter == 2 ? !read.contains(p) : true }
                    if !shown.isEmpty {
                        let total = b - a + 1
                        let r = (a...b).filter { read.contains($0) }.count
                        KitCard {
                            HStack {
                                Text(L("q_juz_fmt", j)).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink)
                                Spacer()
                                Text("\(r)/\(total)").font(.system(size: 12, weight: .semibold)).foregroundColor(r == total ? Sky.teal : Sky.muted)
                            }
                            ProgressView(value: Double(r), total: Double(total)).tint(r == total ? Sky.teal : mGoldDeep)
                            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 6), count: 6), spacing: 6) {
                                ForEach(shown, id: \.self) { p in
                                    PageCell(page: p, read: read.contains(p), next: p == next, onOpen: { mushafPage = p }, onToggle: { store.togglePage(p) })
                                }
                            }
                        }
                    }
                }
            case 1:
                LazyVGrid(columns: [GridItem(.flexible(), spacing: 10), GridItem(.flexible(), spacing: 10)], spacing: 10) {
                    ForEach(1...30, id: \.self) { j in
                        let (a, b) = KhatamStore.juzRanges[j - 1]
                        let total = b - a + 1
                        let r = (a...b).filter { read.contains($0) }.count
                        JuzTile(juz: j, read: r, total: total, start: a, end: b, onOpen: { mushafPage = a }, onToggle: { store.setRange(a, b, r != total) })
                    }
                }
                .padding(.horizontal, 16).padding(.vertical, 5)
            default:
                SearchField(text: $query)
                Chips(options: [L("kh_filter_all_fmt", surahs.count), L("kh_filter_read_fmt", surahsDone), L("kh_filter_left_fmt", surahs.count - surahsDone)], selected: surahFilter) { surahFilter = $0 }
                let q = query.trimmingCharacters(in: .whitespaces)
                let list = surahs.filter { s in
                    (q.isEmpty || s.name.localizedCaseInsensitiveContains(q) || s.arabic.contains(q) || "\(s.number)" == q) &&
                    (surahFilter == 1 ? surahDone(s) : surahFilter == 2 ? !surahDone(s) : true)
                }
                if list.isEmpty { NoteText(text: L("kit_empty")) }
                ForEach(list, id: \.number) { s in
                    let done = surahDone(s)
                    Button { mushafPage = s.startPage } label: {
                        HStack(spacing: 10) {
                            Text("\(s.number)").font(.system(size: 13, weight: .bold)).foregroundColor(done ? .white : Sky.amberInk)
                                .frame(width: 34, height: 34).background(Circle().fill(done ? Sky.teal : .clear)).overlay(Circle().stroke(done ? .clear : qGoldDeep, lineWidth: 1.5))
                            VStack(alignment: .leading, spacing: 2) {
                                Text(s.name).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink).lineLimit(1)
                                Text("\(s.place) · \(L("q_verses_fmt", s.verses)) · \(L("q_page_fmt", s.startPage))").font(.system(size: 11)).foregroundColor(Sky.muted).lineLimit(1)
                            }
                            Spacer()
                            Text(s.arabic).font(quranFont(18)).foregroundColor(Sky.inkSoft)
                            Button { listen(s.number) } label: { Image(systemName: "headphones").foregroundColor(Sky.amberInk).frame(width: 36, height: 36) }
                                .accessibilityLabel(L("kh_listen"))
                            Button { store.setSurah(s.number, !done) } label: {
                                Image(systemName: done ? "checkmark.circle.fill" : "circle").font(.system(size: 20)).foregroundColor(done ? Sky.teal : Sky.muted).frame(width: 36, height: 36)
                            }
                            .accessibilityLabel(L(done ? "kh_unmark" : "kh_mark_done"))
                        }
                        .padding(.leading, 10).padding(.trailing, 4).padding(.vertical, 10)
                        .background(RoundedRectangle(cornerRadius: 22).fill(Sky.card))
                        .overlay(RoundedRectangle(cornerRadius: 22).stroke(done ? Sky.teal.opacity(0.45) : Sky.line.opacity(0.7)))
                    }
                    .buttonStyle(.plain)
                    .padding(.horizontal, 16).padding(.vertical, 4)
                }
            }
            Button(L("kh_reset")) { confirmReset = true }.foregroundColor(Sky.critical).padding(.horizontal, 24).padding(.vertical, 16)
        }
        .alert(L("kh_reset"), isPresented: $confirmReset) {
            Button(L("kh_reset_yes"), role: .destructive) { store.reset() }
            Button(L("kit_cancel"), role: .cancel) {}
        } message: { Text(L("kh_reset_confirm")) }
        .sheet(item: Binding(get: { goTo.map { GoToMode(rawValue: $0) ?? .page } }, set: { goTo = $0?.rawValue })) { mode in
            GoToSheet(mode: mode, current: next) { page in goTo = nil; mushafPage = page } onListen: { n in goTo = nil; listen(n) }
        }
    }

    private func listen(_ n: Int) {
        QuranAudio.shared.start(n, 1)
        readerSurah = n
    }
}

private struct HeroStat: View {
    let label: String
    let value: Int
    let total: Int
    var body: some View {
        VStack(spacing: 4) {
            HStack(alignment: .lastTextBaseline, spacing: 0) {
                Text(label).font(.system(size: 12)).foregroundColor(.white.opacity(0.7)).lineLimit(1)
                Spacer()
                Text("\(value)").font(.system(size: 14, weight: .bold)).foregroundColor(.white)
                Text("/\(total)").font(.system(size: 11)).foregroundColor(.white.opacity(0.5))
            }
            GeometryReader { g in
                ZStack(alignment: .leading) {
                    Capsule().fill(Color.white.opacity(0.12))
                    Capsule().fill(mGold).frame(width: g.size.width * min(1, CGFloat(value) / CGFloat(max(total, 1))))
                }
            }
            .frame(height: 4)
        }
    }
}

private struct GoTile: View {
    let icon: String
    let label: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            VStack(spacing: 8) {
                Image(systemName: icon).foregroundColor(Sky.amberInk).frame(width: 40, height: 40).background(Circle().fill(Sky.amberBg))
                Text(label).font(.system(size: 12, weight: .semibold)).foregroundColor(Sky.ink).lineLimit(1).minimumScaleFactor(0.7)
            }
            .frame(maxWidth: .infinity).padding(.vertical, 14).padding(.horizontal, 4)
            .background(RoundedRectangle(cornerRadius: 20).fill(Sky.card))
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(Sky.line.opacity(0.7)))
        }
        .buttonStyle(.plain)
    }
}

struct Chips: View {
    let options: [String]
    let selected: Int
    let onSelect: (Int) -> Void
    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(options.indices, id: \.self) { i in
                    Button { onSelect(i) } label: {
                        Text(options[i]).font(.system(size: 13, weight: .semibold)).foregroundColor(i == selected ? Sky.onInk : Sky.ink)
                            .padding(.horizontal, 14).padding(.vertical, 8)
                            .background(Capsule().fill(i == selected ? Sky.ink : Sky.card))
                            .overlay(Capsule().stroke(i == selected ? .clear : Sky.line))
                    }
                }
            }
            .padding(.horizontal, 16).padding(.vertical, 4)
        }
    }
}

private struct PageCell: View {
    let page: Int
    let read: Bool
    let next: Bool
    let onOpen: () -> Void
    let onToggle: () -> Void
    var body: some View {
        Text("\(page)").font(.system(size: 12, weight: next ? .bold : .semibold))
            .foregroundColor(read ? .white : (next ? Sky.amberInk : Sky.ink))
            .frame(maxWidth: .infinity).frame(height: 36)
            .background(RoundedRectangle(cornerRadius: 10).fill(read ? Sky.teal : (next ? Sky.amberBg : Sky.ground)))
            .overlay(RoundedRectangle(cornerRadius: 10).stroke(next ? mGoldDeep : .clear, lineWidth: 1.5))
            .onTapGesture(perform: onOpen)
            .onLongPressGesture(perform: onToggle)
            .accessibilityLabel(L("q_page_fmt", page))
            .accessibilityAction(named: L(read ? "kh_unmark" : "kh_mark_done"), onToggle)
    }
}

private struct JuzTile: View {
    let juz: Int
    let read: Int
    let total: Int
    let start: Int
    let end: Int
    let onOpen: () -> Void
    let onToggle: () -> Void
    var body: some View {
        let done = read == total
        HStack(spacing: 10) {
            ZStack {
                Circle().stroke(Sky.line, lineWidth: 4)
                Circle().trim(from: 0, to: CGFloat(read) / CGFloat(total)).stroke(done ? Sky.teal : mGoldDeep, style: StrokeStyle(lineWidth: 4, lineCap: .round)).rotationEffect(.degrees(-90))
                if done { Image(systemName: "checkmark").font(.system(size: 15, weight: .bold)).foregroundColor(Sky.teal) }
                else { Text("\(juz)").font(.system(size: 15, weight: .bold)).foregroundColor(Sky.ink) }
            }
            .frame(width: 46, height: 46)
            VStack(alignment: .leading, spacing: 2) {
                Text(L("q_juz_fmt", juz)).font(.system(size: 14, weight: .semibold)).foregroundColor(Sky.ink).lineLimit(1)
                Text(L("kh_page_range_fmt", start, end)).font(.system(size: 11)).foregroundColor(Sky.muted).lineLimit(1)
            }
            Spacer(minLength: 0)
            Button(action: onToggle) {
                Image(systemName: done ? "checkmark.circle.fill" : "circle").foregroundColor(done ? Sky.teal : Sky.muted)
            }
            .accessibilityLabel(L(done ? "kh_unmark" : "kh_mark_done"))
        }
        .padding(.leading, 12).padding(.trailing, 8).padding(.vertical, 12)
        .background(RoundedRectangle(cornerRadius: 22).fill(Sky.card))
        .overlay(RoundedRectangle(cornerRadius: 22).stroke(done ? Sky.teal.opacity(0.5) : Sky.line.opacity(0.7)))
        .onTapGesture(perform: onOpen)
    }
}

enum GoToMode: Int, Identifiable { case page = 0, surah = 1, juz = 2, listen = 3; var id: Int { rawValue } }

/// A page, a surah, a juz, or a surah to listen to.
struct GoToSheet: View {
    let mode: GoToMode
    let current: Int
    let onPage: (Int) -> Void
    let onListen: (Int) -> Void
    @State private var tab = 0
    @State private var pageText = ""
    @State private var query = ""
    @ObservedObject private var quran = QuranStore.shared

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                if mode != .listen {
                    Chips(options: [L("kh_goto_page"), L("kh_goto_surah"), L("kh_goto_juz")], selected: tab) { tab = $0 }
                }
                ScrollView {
                    VStack(alignment: .leading, spacing: 8) {
                        if mode == .listen || tab == 1 {
                            SearchField(text: $query)
                            if mode == .listen { NoteText(text: L("kh_goto_hint")) }
                            ForEach(khatamSurahs().filter { query.isEmpty || $0.name.localizedCaseInsensitiveContains(query) || "\($0.number)" == query }, id: \.number) { s in
                                Button { mode == .listen ? onListen(s.number) : onPage(s.startPage) } label: {
                                    HStack {
                                        Text("\(s.number). \(s.name)").foregroundColor(Sky.ink)
                                        Spacer()
                                        Text(mode == .listen ? "" : L("q_page_fmt", s.startPage)).font(.system(size: 12)).foregroundColor(Sky.muted)
                                        if mode == .listen { Image(systemName: "headphones").foregroundColor(Sky.amberInk) }
                                    }
                                    .padding(14).background(RoundedRectangle(cornerRadius: 14).fill(Sky.card))
                                }
                                .padding(.horizontal, 16)
                            }
                        } else if tab == 0 {
                            Text(L("kh_page_number_hint")).font(.system(size: 13)).foregroundColor(Sky.muted).padding(.horizontal, 16)
                            HStack {
                                TextField("\(current)", text: $pageText).keyboardType(.numberPad).font(.system(size: 22, weight: .semibold))
                                    .padding(14).background(RoundedRectangle(cornerRadius: 14).fill(Sky.card))
                                Button(L("kh_open_page")) {
                                    if let p = Int(pageText), (1...pages).contains(p) { onPage(p) }
                                }
                                .font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.onInk)
                                .padding(.horizontal, 18).frame(height: 52).background(RoundedRectangle(cornerRadius: 14).fill(Sky.ink))
                            }
                            .padding(.horizontal, 16)
                        } else {
                            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: 5), spacing: 8) {
                                ForEach(1...30, id: \.self) { j in
                                    Button { onPage(KhatamStore.juzRanges[j - 1].0) } label: {
                                        Text("\(j)").font(.system(size: 16, weight: .semibold)).foregroundColor(Sky.ink)
                                            .frame(maxWidth: .infinity).frame(height: 48).background(RoundedRectangle(cornerRadius: 12).fill(Sky.card))
                                    }
                                }
                            }
                            .padding(.horizontal, 16)
                        }
                    }
                    .padding(.vertical, 12)
                }
            }
            .background(Sky.ground)
            .navigationTitle(L(mode == .listen ? "kh_listen" : "kh_goto_title"))
            .navigationBarTitleDisplayMode(.inline)
        }
        .presentationDetents([.medium, .large])
        .onAppear { tab = mode == .listen ? 1 : mode.rawValue }
    }
}

// MARK: - Mushaf page reader

enum MushafLook: Int { case paper, app, night }

private struct MushafColors { let ground, page, ink, accent, plate, line: Color }

private func mushafColors(_ l: MushafLook) -> MushafColors {
    switch l {
    case .paper: return MushafColors(ground: Color(hex: 0xF4EEE2), page: Color(hex: 0xFDFAF3), ink: Color(hex: 0x231C18), accent: Color(hex: 0x8C6D23), plate: Color(hex: 0xF3EAD5), line: Color(hex: 0xE2D3AE))
    case .app: return MushafColors(ground: Sky.ground, page: Sky.card, ink: Sky.ink, accent: Sky.amber, plate: Sky.amberBg, line: Sky.line)
    case .night: return MushafColors(ground: Color(hex: 0x0B1226), page: Color(hex: 0x141E3D), ink: Color(hex: 0xEDE9E3), accent: Color(hex: 0xF7C873), plate: Color(hex: 0x1F2A4F), line: Color(hex: 0x2B3A6E))
    }
}

/// The 604 pages one by one, marking each page as read, with an optional meaning under every verse.
struct MushafReader: View {
    let startPage: Int
    let onOpenSurah: (Int) -> Void
    let onClose: () -> Void
    @ObservedObject private var store = KhatamStore.shared
    @ObservedObject private var quran = QuranStore.shared
    @State private var page = 1
    @AppStorage("core_mushaf.look") private var lookRaw = 0
    @AppStorage("core_mushaf.meaning") private var withMeaning = false
    @AppStorage("core_mushaf.arabic") private var arabicSize = 26.0
    @AppStorage("core_mushaf.meaningSize") private var meaningSize = 15.0
    @State private var showLook = false
    @State private var showJump = false
    @State private var confirmBulk = false

    var body: some View {
        let c = mushafColors(MushafLook(rawValue: lookRaw) ?? .paper)
        let read = store.readPages
        VStack(spacing: 0) {
            VStack(spacing: 12) {
                HStack(spacing: 8) {
                    GlassButton(icon: "chevron.backward", label: L("tool_back"), action: onClose)
                    Button { showJump = true } label: {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(L("kh_page_of_fmt", page, pages)).font(.system(size: 21, weight: .semibold, design: .serif)).foregroundColor(.white)
                            Text("\(L("q_juz_fmt", quran.juzOf(page: page))) · \(L("kh_percent_read_fmt", read.count * 100 / pages))").font(.system(size: 12)).foregroundColor(.white.opacity(0.7))
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    GlassButton(icon: "magnifyingglass", label: L("kh_go_to")) { showJump = true }
                    GlassButton(icon: "slider.horizontal.3", label: L("kh_display")) { showLook = true }
                }
                ProgressView(value: Double(read.count), total: Double(pages)).tint(mGold)
            }
            .padding(.horizontal, 12).padding(.top, 8).padding(.bottom, 14)
            .background(HeroBackground().ignoresSafeArea(edges: .top))
            .clipShape(UnevenRoundedCornersShape(bottom: 28))

            TabView(selection: $page) {
                ForEach(1...pages, id: \.self) { p in
                    MushafPage(page: p, colors: c, withMeaning: withMeaning, arabicSize: arabicSize, meaningSize: meaningSize, onOpenSurah: onOpenSurah)
                        .tag(p)
                }
            }
            .tabViewStyle(.page(indexDisplayMode: .never))
            .environment(\.layoutDirection, .rightToLeft) // pages turn like a printed mushaf

            VStack(spacing: 10) {
                HStack(spacing: 8) {
                    StepCircle(icon: "chevron.left", enabled: page > 1) { withAnimation { page -= 1 } }.accessibilityLabel(L("q_prev"))
                    Button { store.togglePage(page) } label: {
                        HStack(spacing: 6) {
                            Image(systemName: read.contains(page) ? "checkmark.circle.fill" : "checkmark")
                            Text(L(read.contains(page) ? "kh_page_read_fmt" : "kh_mark_page_fmt", page)).fontWeight(.semibold).lineLimit(1)
                        }
                        .foregroundColor(.white).frame(maxWidth: .infinity).frame(minHeight: 50)
                        .background(Capsule().fill(read.contains(page) ? Sky.teal : mGoldDeep))
                    }
                    StepCircle(icon: "chevron.right", enabled: page < pages) { withAnimation { page += 1 } }.accessibilityLabel(L("q_next"))
                }
                HStack(spacing: 8) {
                    MiniPill(icon: "checkmark.circle", text: L("kh_mark_up_to_fmt", page), selected: false) { confirmBulk = true }
                    MiniPill(icon: withMeaning ? "book" : "character.book.closed", text: L(withMeaning ? "kh_plain_mushaf" : "kh_show_meaning"), selected: withMeaning) { withMeaning.toggle() }
                    MiniPill(icon: "headphones", text: L("kh_listen"), selected: false) {
                        if let v = quran.versesOn(page: page).first { QuranAudio.shared.start(v.surah, v.number); onOpenSurah(v.surah) }
                    }
                }
            }
            .padding(.horizontal, 14).padding(.top, 14).padding(.bottom, 8)
            .background(Sky.card.clipShape(RoundedRectangle(cornerRadius: 28)).shadow(radius: 8).ignoresSafeArea(edges: .bottom))
        }
        .background(c.ground.ignoresSafeArea())
        .task { await quran.load() }
        .onAppear { page = min(max(1, startPage), pages) }
        .onChange(of: page) { ReadingStore.savePage($0) }
        .alert(L("kh_mark_up_to_fmt", page), isPresented: $confirmBulk) {
            Button(L("kh_mark_yes")) { store.markUpTo(page) }
            Button(L("kit_cancel"), role: .cancel) {}
        } message: { Text(L("kh_mark_up_to_confirm_fmt", page)) }
        .sheet(isPresented: $showJump) {
            GoToSheet(mode: .page, current: page) { p in showJump = false; page = p } onListen: { n in showJump = false; QuranAudio.shared.start(n, 1); onOpenSurah(n) }
        }
        .sheet(isPresented: $showLook) {
            VStack(alignment: .leading, spacing: 10) {
                Text(L("kh_display")).font(.system(size: 22, weight: .semibold, design: .serif)).foregroundColor(Sky.ink)
                Text(L("kh_page_colour")).font(.system(size: 13)).foregroundColor(Sky.muted)
                Chips(options: [L("kh_look_paper"), L("kh_look_app"), L("kh_look_night")], selected: lookRaw) { lookRaw = $0 }
                Text(L("kh_arabic_size_fmt", Int(arabicSize))).font(.system(size: 13)).foregroundColor(Sky.muted)
                Slider(value: $arabicSize, in: 18...40).tint(mGoldDeep)
                Text(L("kh_meaning_size_fmt", Int(meaningSize))).font(.system(size: 13)).foregroundColor(Sky.muted)
                Slider(value: $meaningSize, in: 12...24).tint(mGoldDeep)
            }
            .padding(24)
            .presentationDetents([.medium])
        }
    }
}

private struct MushafPage: View {
    let page: Int
    let colors: MushafColors
    let withMeaning: Bool
    let arabicSize: Double
    let meaningSize: Double
    let onOpenSurah: (Int) -> Void
    @ObservedObject private var quran = QuranStore.shared
    @State private var meanings: [String: String]?

    var body: some View {
        let c = colors
        let verses = quran.versesOn(page: page)
        let groups = Dictionary(grouping: verses, by: \.surah).sorted { $0.key < $1.key }
        VStack(spacing: 0) {
            HStack {
                Text(L("q_juz_fmt", verses.first?.juz ?? 1)).font(.system(size: 11, weight: .bold)).foregroundColor(c.accent)
                Text(groups.map { QuranStore.info($0.key).name }.joined(separator: " · ")).font(.system(size: 11, weight: .semibold)).foregroundColor(c.ink)
                    .lineLimit(1).frame(maxWidth: .infinity)
                Text("\(page)").font(.system(size: 11, weight: .bold)).foregroundColor(c.accent)
            }
            .padding(.horizontal, 14).padding(.vertical, 6).background(Capsule().fill(c.plate))
            .environment(\.layoutDirection, .leftToRight)
            if verses.isEmpty {
                ProgressView().tint(c.accent).frame(maxHeight: .infinity)
            } else {
                ScrollView {
                    LazyVStack(spacing: 10) {
                        if withMeaning && QuranStore.meaningEdition != nil && (meanings?.isEmpty ?? true) {
                            Text(L(meanings == nil ? "kh_meaning_loading" : "kh_meaning_offline")).font(.system(size: 12)).foregroundColor(c.ink.opacity(0.6))
                        }
                        ForEach(groups, id: \.key) { s, vs in
                            if vs.contains(where: { $0.number == 1 }) {
                                VStack(spacing: 4) {
                                    HStack(spacing: 6) {
                                        Rectangle().fill(c.accent.opacity(0.5)).frame(width: 24, height: 1)
                                        Circle().fill(c.accent).frame(width: 4, height: 4)
                                        Rectangle().fill(c.accent.opacity(0.5)).frame(width: 24, height: 1)
                                    }
                                    HStack {
                                        Text("سُورَةُ \(quran.surah(s)?.nameArabic ?? "")").font(quranFont(22)).bold().foregroundColor(c.accent)
                                        Button { onOpenSurah(s) } label: { Image(systemName: "arrow.up.forward.square").foregroundColor(c.accent) }
                                            .accessibilityLabel(L("kh_with_meaning"))
                                    }
                                    if s != 1 && s != 9 { Text(QuranStore.bismillah).font(quranFont(19)).foregroundColor(c.accent) }
                                }
                                .frame(maxWidth: .infinity).padding(14)
                                .background(RoundedRectangle(cornerRadius: 18).fill(c.plate))
                                .overlay(RoundedRectangle(cornerRadius: 18).stroke(c.accent.opacity(0.45)))
                            }
                            if !withMeaning {
                                // Without the meaning the verses flow on as one block, like a printed mushaf page.
                                vs.reduce(Text("")) { acc, v in
                                    acc + Text(ayahBody(v.arabic) + " ").font(quranFont(arabicSize)).foregroundColor(c.ink)
                                        + Text(ayahMark(v.number) + " ").font(quranFont(arabicSize)).foregroundColor(c.accent)
                                }
                                .lineSpacing(arabicSize * 0.6).multilineTextAlignment(.trailing).frame(maxWidth: .infinity, alignment: .trailing)
                            } else {
                            ForEach(vs) { v in
                                VStack(alignment: .trailing, spacing: 4) {
                                    (Text(ayahBody(v.arabic) + " ").font(quranFont(arabicSize)).foregroundColor(c.ink)
                                     + Text(ayahMark(v.number)).font(quranFont(arabicSize)).foregroundColor(c.accent))
                                        .lineSpacing(arabicSize * 0.6).multilineTextAlignment(.trailing).frame(maxWidth: .infinity, alignment: .trailing)
                                    let m = QuranStore.meaningEdition == nil ? quran.turkishMeaning(v.surah, v.number) : (meanings?["\(v.surah):\(v.number)"] ?? "")
                                    if withMeaning && !m.isEmpty {
                                        Text("\(v.number). \(m)").font(.system(size: meaningSize)).foregroundColor(c.ink.opacity(0.85))
                                            .frame(maxWidth: .infinity, alignment: .leading).environment(\.layoutDirection, .leftToRight)
                                    }
                                }
                            }
                            }
                        }
                    }
                    .padding(.vertical, 8).padding(.horizontal, 4)
                }
            }
        }
        .padding(10)
        .overlay(RoundedRectangle(cornerRadius: 19).stroke(c.accent.opacity(0.35)).padding(6))
        .background(RoundedRectangle(cornerRadius: 24).fill(c.page).shadow(color: .black.opacity(0.06), radius: 2))
        .overlay(RoundedRectangle(cornerRadius: 24).stroke(c.line))
        .padding(.horizontal, 12).padding(.vertical, 10)
        .task(id: "\(page)-\(withMeaning)") {
            guard withMeaning, let edition = QuranStore.meaningEdition else { meanings = nil; return }
            var out: [String: String] = [:]
            for s in Set(verses.map(\.surah)) {
                if let m = await quran.meanings(s, edition) { for (n, t) in m { out["\(s):\(n)"] = t } }
            }
            meanings = out
        }
    }
}

private struct GlassButton: View {
    let icon: String
    let label: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Image(systemName: icon).font(.system(size: 16, weight: .semibold)).foregroundColor(.white)
                .frame(width: 40, height: 40).background(Circle().fill(Color.white.opacity(0.1))).overlay(Circle().stroke(Color.white.opacity(0.14)))
        }
        .accessibilityLabel(label)
    }
}

private struct StepCircle: View {
    let icon: String
    let enabled: Bool
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Image(systemName: icon).font(.system(size: 18, weight: .semibold)).foregroundColor(enabled ? Sky.ink : Sky.muted.opacity(0.4))
                .frame(width: 50, height: 50).background(Circle().fill(Sky.ground))
        }
        .disabled(!enabled)
    }
}

private struct MiniPill: View {
    let icon: String
    let text: String
    let selected: Bool
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack(spacing: 4) {
                Image(systemName: icon).font(.system(size: 13))
                Text(text).font(.system(size: 12, weight: .semibold)).lineLimit(1).minimumScaleFactor(0.7)
            }
            .foregroundColor(selected ? Sky.onInk : Sky.ink)
            .frame(maxWidth: .infinity).padding(.vertical, 9)
            .background(Capsule().fill(selected ? Sky.ink : Sky.ground))
        }
    }
}

/// "Continue where you left off": the last surah or page and the khatm so far.
struct ContinueReadingCard: View {
    let dark: Bool
    @EnvironmentObject var router: Router
    @ObservedObject private var khatam = KhatamStore.shared

    var body: some View {
        let page = ReadingStore.lastWasPage ? ReadingStore.lastPage : 0
        let surah = max(1, ReadingStore.lastSurah)
        Button {
            if page > 0 { router.mushafRequest = page; router.tab = 1 } else { router.openQuran(surah: surah) }
        } label: {
            HStack(spacing: 14) {
                Image(systemName: "book").font(.system(size: 20)).foregroundColor(mGold).frame(width: 44, height: 44).background(Circle().fill(Color.white.opacity(0.1)))
                VStack(alignment: .leading, spacing: 3) {
                    Text(L("cont_title")).font(.system(size: 12, weight: .semibold)).foregroundColor(.white.opacity(0.6))
                    Text(page > 0 ? L("cont_page", page) : "\(surah). \(QuranStore.info(surah).name)").font(.system(size: 17, weight: .semibold, design: .serif)).foregroundColor(.white)
                    Text(L("cont_khatam", khatam.readPages.count)).font(.system(size: 12)).foregroundColor(mGold)
                }
                Spacer()
                Image(systemName: "chevron.forward").foregroundColor(.white.opacity(0.6))
            }
            .padding(16)
            .background(RoundedRectangle(cornerRadius: 24).fill(headerGradient))
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 16).padding(.top, 16).padding(.bottom, 4)
    }
}
