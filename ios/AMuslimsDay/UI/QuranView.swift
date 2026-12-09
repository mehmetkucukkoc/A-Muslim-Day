import SwiftUI

let qGold = Color(hex: 0xF2C14E)
let qGoldDeep = Color(hex: 0xB7791F)
let headerGradient = LinearGradient(colors: [Sky.headerTop, Sky.headerBottom], startPoint: .topLeading, endPoint: .bottomTrailing)

/// The Qur'an tab: verse-by-verse reader, or the mushaf page when that was opened.
struct QuranTab: View {
    @EnvironmentObject var router: Router
    @State private var surah = max(1, ReadingStore.lastSurah)
    @State private var mushafPage: Int?
    @State private var verse = 1

    var body: some View {
        Group {
            if let p = mushafPage {
                MushafReader(startPage: p, onOpenSurah: { s in mushafPage = nil; surah = s }, onClose: { mushafPage = nil })
            } else {
                QuranReaderView(surah: $surah, focusVerse: $verse, onOpenMushaf: { mushafPage = $0 }, onClose: nil)
            }
        }
        .onAppear(perform: consume)
        .onChange(of: router.quranRequest?.surah) { _ in consume() }
        .onChange(of: router.mushafRequest) { _ in consume() }
    }

    private func consume() {
        if let r = router.quranRequest {
            mushafPage = nil
            surah = r.surah
            verse = r.verse
            router.quranRequest = nil
        }
        if let p = router.mushafRequest {
            mushafPage = p
            router.mushafRequest = nil
        }
    }
}

struct QuranReaderView: View {
    @Binding var surah: Int
    @Binding var focusVerse: Int
    let onOpenMushaf: ((Int) -> Void)?
    let onClose: (() -> Void)?
    @ObservedObject private var store = QuranStore.shared
    @ObservedObject private var audio = QuranAudio.shared
    @State private var showSurahs = false
    @State private var showQari = false
    @State private var showTopics = false
    @State private var topic: QuranTopic?
    @State private var lastPlayingSurah: Int?

    var body: some View {
        Group {
            if !store.loaded {
                ProgressView().frame(maxWidth: .infinity, maxHeight: .infinity).background(Sky.ground)
            } else if let t = topic {
                TopicVersesView(topic: t) { topic = nil }
            } else {
                reader
            }
        }
        .task { await store.load() }
    }

    private var reader: some View {
        let info = QuranStore.info(surah)
        let current = store.surah(surah)
        return VStack(spacing: 0) {
            VStack(spacing: 10) {
                HStack(spacing: 6) {
                    if let close = onClose {
                        Button(action: close) { Image(systemName: "chevron.backward").font(.system(size: 18, weight: .semibold)).foregroundColor(.white) }
                            .accessibilityLabel(L("tool_back")).padding(.trailing, 4)
                    }
                    Button { showSurahs = true } label: {
                        VStack(alignment: .leading, spacing: 2) {
                            HStack(spacing: 4) {
                                Text("\(surah). \(info.name)").font(.system(size: 24, weight: .semibold, design: .serif)).foregroundColor(.white)
                                    .lineLimit(1).minimumScaleFactor(0.6)
                                Image(systemName: "chevron.down").foregroundColor(Color(hex: 0xC9D2EE))
                            }
                            Text("\(info.meaning) · \(L("q_verses_fmt", current?.verseCount ?? 0)) · \(info.place)")
                                .font(.system(size: 12)).foregroundColor(Color(hex: 0xC9D2EE)).lineLimit(1)
                        }
                    }
                    .accessibilityLabel(L("q_all_surahs"))
                    Spacer(minLength: 4)
                    if let open = onOpenMushaf {
                        HeaderIcon(icon: "book.pages", label: L("q_open_mushaf")) { open(current?.startPage ?? 1) }
                    }
                    HeaderIcon(icon: "person.wave.2", label: L("q_reciter")) { showQari = true }
                    HeaderIcon(icon: "bookmark", label: L("q_topics")) { showTopics = true }
                }
                HStack(spacing: 8) {
                    StepPill(text: surah > 1 ? QuranStore.info(surah - 1).name : nil, leading: true) { surah = max(1, surah - 1) }
                    StepPill(text: surah < 114 ? QuranStore.info(surah + 1).name : nil, leading: false) { surah = min(114, surah + 1) }
                }
            }
            .padding(.horizontal, 16).padding(.top, 8).padding(.bottom, 16)
            .background(headerGradient.ignoresSafeArea(edges: .top))
            .clipShape(UnevenRoundedCornersShape(bottom: 28))

            TabView(selection: $surah) {
                ForEach(1...114, id: \.self) { n in
                    SurahPageView(number: n, isCurrent: n == surah, focusVerse: $focusVerse) {
                        if n < 114 { withAnimation { surah = n + 1 } }
                    }
                    .tag(n)
                }
            }
            .tabViewStyle(.page(indexDisplayMode: .never))
            .overlay(alignment: .bottom) {
                if audio.active { PlayerBar() }
            }
        }
        .background(Sky.ground)
        .onChange(of: surah) { s in ReadingStore.saveSurah(s) }
        .onChange(of: audio.surah) { new in
            // When the recitation runs on into the next surah, turn the page with it if the reader followed along.
            if let new, let old = lastPlayingSurah, new != old, surah == old { withAnimation { surah = new } }
            lastPlayingSurah = new
        }
        .sheet(isPresented: $showSurahs) {
            SurahListSheet(current: surah) { n in surah = n; showSurahs = false }
        }
        .sheet(isPresented: $showQari) {
            ReciterSheet { q in
                audio.qari = q
                showQari = false
                if audio.playing, let s = audio.surah, let v = audio.verse { audio.start(s, v) }
            }
        }
        .sheet(isPresented: $showTopics) {
            TopicsSheet { t in topic = t; showTopics = false }
        }
    }
}

struct UnevenRoundedCornersShape: Shape {
    var bottom: CGFloat
    func path(in rect: CGRect) -> Path {
        var p = Path()
        p.move(to: CGPoint(x: rect.minX, y: rect.minY - 200))
        p.addLine(to: CGPoint(x: rect.maxX, y: rect.minY - 200))
        p.addLine(to: CGPoint(x: rect.maxX, y: rect.maxY - bottom))
        p.addQuadCurve(to: CGPoint(x: rect.maxX - bottom, y: rect.maxY), control: CGPoint(x: rect.maxX, y: rect.maxY))
        p.addLine(to: CGPoint(x: rect.minX + bottom, y: rect.maxY))
        p.addQuadCurve(to: CGPoint(x: rect.minX, y: rect.maxY - bottom), control: CGPoint(x: rect.minX, y: rect.maxY))
        p.closeSubpath()
        return p
    }
}

struct HeaderIcon: View {
    let icon: String
    let label: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Image(systemName: icon).font(.system(size: 17)).foregroundColor(.white)
                .frame(width: 42, height: 42)
                .background(Circle().fill(Color.white.opacity(0.10)))
                .overlay(Circle().stroke(Color.white.opacity(0.14)))
        }
        .accessibilityLabel(label)
    }
}

struct StepPill: View {
    let text: String?
    let leading: Bool
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack(spacing: 6) {
                if leading { Image(systemName: "chevron.backward") }
                if !leading { Spacer(minLength: 0) }
                Text(text ?? "").lineLimit(1)
                if leading { Spacer(minLength: 0) }
                if !leading { Image(systemName: "chevron.forward") }
            }
            .font(.system(size: 14, weight: .semibold))
            .foregroundColor(.white.opacity(text == nil ? 0.3 : 1))
            .padding(.horizontal, 14).frame(height: 40)
            .background(Capsule().fill(Color.white.opacity(text == nil ? 0.04 : 0.08)))
            .overlay(Capsule().stroke(Color.white.opacity(text == nil ? 0 : 0.14)))
        }
        .disabled(text == nil)
        .accessibilityLabel(leading ? L("q_prev") : L("q_next"))
    }
}

struct SurahPageView: View {
    let number: Int
    let isCurrent: Bool
    @Binding var focusVerse: Int
    let onNext: () -> Void
    @ObservedObject private var store = QuranStore.shared
    @ObservedObject private var audio = QuranAudio.shared
    @ObservedObject private var favorites = FavoritesStore.shared
    @State private var verses: [QuranVerse] = []
    @State private var loading = false
    @State private var failed = false
    @State private var retry = 0
    @State private var copied = false

    var body: some View {
        let info = QuranStore.info(number)
        let surah = store.surah(number)
        ScrollViewReader { proxy in
            ScrollView {
                LazyVStack(spacing: 12) {
                    intro(info, surah).id("intro")
                    if failed && verses.allSatisfy({ $0.meaning.isEmpty }) {
                        Card {
                            Text(L("q_load_error")).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink)
                            Text(L("q_load_error_d")).font(.system(size: 13)).foregroundColor(Sky.muted)
                            PrimaryButton(title: L("kit_retry")) { retry += 1 }
                        }
                    }
                    ForEach(verses) { v in
                        let on = audio.surah == number && audio.verse == v.number
                        let favId = "ayah_\(number)_\(v.number)"
                        let title = "\(info.name), \(L("q_verse_fmt", v.number))"
                        VerseCard(verse: v, showReading: Lang.shared.effective == .turkish, active: on, playing: on && audio.playing,
                                  favorite: favorites.contains(favId),
                                  onPlay: { audio.play(number, v.number) },
                                  onFavorite: {
                                      favorites.toggle(Favorite(id: favId, type: "AYAH", title: title, arabic: v.arabic, meaning: v.meaning,
                                                                source: "\(title) (\(L("q_juz_fmt", v.juz)))", category: L("tab_quran")))
                                  },
                                  onCopy: {
                                      UIPasteboard.general.string = [v.arabic, v.reading, v.meaning, "(\(title))"].filter { !$0.isEmpty }.joined(separator: "\n\n")
                                      copied = true
                                  },
                                  shareText: [v.arabic, v.reading, v.meaning, "— \(title)"].filter { !$0.isEmpty }.joined(separator: "\n\n"))
                        .id(v.number)
                    }
                    if number < 114 {
                        PrimaryButton(title: L("q_next_surah_fmt", QuranStore.info(number + 1).name), action: onNext)
                    } else {
                        Text(L("q_end_of_quran")).font(.system(size: 14, weight: .semibold)).foregroundColor(Sky.teal)
                            .frame(maxWidth: .infinity).padding(16)
                            .background(RoundedRectangle(cornerRadius: 16).fill(Sky.tealBg))
                    }
                }
                .padding(.horizontal, 16).padding(.top, 12).padding(.bottom, audio.active ? 120 : 32)
            }
            .task(id: "\(number)-\(retry)-\(Lang.shared.effective.rawValue)") {
                guard let s = surah else { return }
                // Show the Arabic at once; the meaning in other languages arrives when loaded.
                if verses.isEmpty { verses = s.verses }
                loading = true
                let r = await store.verses(number)
                verses = r.verses
                failed = r.failed
                loading = false
                if isCurrent && focusVerse > 1 {
                    let target = focusVerse
                    focusVerse = 1
                    try? await Task.sleep(nanoseconds: 300_000_000)
                    withAnimation { proxy.scrollTo(target, anchor: .top) }
                }
            }
            .onChange(of: audio.verse) { v in
                // Follow the recitation: keep the verse being read in view.
                if isCurrent, audio.surah == number, let v {
                    withAnimation { if v == 0 { proxy.scrollTo("intro", anchor: .top) } else { proxy.scrollTo(v, anchor: .top) } }
                }
            }
        }
        .overlay(alignment: .top) {
            if copied {
                Text(L("q_copied")).font(.system(size: 13, weight: .semibold)).foregroundColor(.white)
                    .padding(.horizontal, 14).padding(.vertical, 8).background(Capsule().fill(Color.black.opacity(0.75)))
                    .padding(.top, 8)
                    .task { try? await Task.sleep(nanoseconds: 1_500_000_000); copied = false }
            }
        }
    }

    @ViewBuilder
    private func intro(_ info: SurahInfo, _ surah: QuranSurah?) -> some View {
        VStack(spacing: 4) {
            Text(surah?.nameArabic ?? "").font(quranFont(40)).foregroundColor(qGold)
            HStack(spacing: 8) {
                Rectangle().fill(qGold.opacity(0.5)).frame(width: 28, height: 1)
                Circle().fill(qGold).frame(width: 5, height: 5)
                Rectangle().fill(qGold.opacity(0.5)).frame(width: 28, height: 1)
            }.padding(.vertical, 6)
            Text("\(info.meaning) · \(L("q_verses_fmt", surah?.verseCount ?? 0)) · \(info.place)")
                .font(.system(size: 13)).foregroundColor(.white.opacity(0.85)).multilineTextAlignment(.center)
            Text("\(L("q_juz_fmt", surah?.juz ?? 1)) · \(L("q_page_fmt", surah?.startPage ?? 1))")
                .font(.system(size: 12)).foregroundColor(.white.opacity(0.55))
            if loading {
                HStack(spacing: 6) { ProgressView().tint(qGold).scaleEffect(0.7); Text(L("q_loading")).font(.system(size: 12)).foregroundColor(.white.opacity(0.7)) }
                    .padding(.top, 8)
            }
            if number != 1 && number != 9 {
                let on = audio.surah == number && audio.verse == 0
                Button { audio.play(number, 0) } label: {
                    VStack(spacing: 4) {
                        Text(QuranStore.bismillah).font(quranFont(26)).foregroundColor(.white).multilineTextAlignment(.center)
                        Text(L("q_bismillah_meaning")).font(.system(size: 12)).foregroundColor(.white.opacity(0.6)).multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity).padding(14)
                    .background(RoundedRectangle(cornerRadius: 20).fill(on ? qGold.opacity(0.18) : Color.white.opacity(0.07)))
                    .overlay(RoundedRectangle(cornerRadius: 20).stroke(on ? qGold.opacity(0.6) : Color.white.opacity(0.1)))
                }
                .padding(.top, 16)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.horizontal, 18).padding(.vertical, 22)
        .background(headerGradient)
        .clipShape(RoundedRectangle(cornerRadius: 28, style: .continuous))
        .shadow(color: .black.opacity(0.15), radius: 4, y: 2)
    }
}

struct VerseCard: View {
    let verse: QuranVerse
    let showReading: Bool
    let active: Bool
    let playing: Bool
    let favorite: Bool
    let onPlay: () -> Void
    let onFavorite: () -> Void
    let onCopy: () -> Void
    let shareText: String

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                Text("\(verse.number)").font(.system(size: 12, weight: .bold)).foregroundColor(active ? .white : Sky.amberInk)
                    .frame(width: 34, height: 34)
                    .background(Circle().fill(active ? qGoldDeep : .clear))
                    .overlay(Circle().stroke(qGoldDeep, lineWidth: 1.5))
                Spacer()
                Button(action: onPlay) {
                    Image(systemName: playing ? "pause.fill" : "play.fill").font(.system(size: 16))
                        .foregroundColor(active ? .white : Sky.onInk)
                        .frame(width: 38, height: 38).background(Circle().fill(active ? qGoldDeep : Sky.ink))
                }
                .accessibilityLabel(L(playing ? "q_pause" : "q_play"))
            }
            Text(ayahBody(verse.arabic) + " " + ayahMark(verse.number)).font(quranFont(28)).lineSpacing(16).foregroundColor(Sky.ink)
                .multilineTextAlignment(.trailing).frame(maxWidth: .infinity, alignment: .trailing)
                .environment(\.layoutDirection, .rightToLeft)
                .padding(.top, 10)
                .onTapGesture(perform: onPlay)
            if showReading && !verse.reading.isEmpty {
                Text(verse.reading).font(.system(size: 13)).italic().foregroundColor(Sky.teal).padding(.top, 12)
            }
            if !verse.meaning.isEmpty {
                Text(verse.meaning).font(.system(size: 15)).lineSpacing(5).foregroundColor(Sky.ink).padding(.top, 8)
            }
            Divider().padding(.top, 12)
            HStack(spacing: 18) {
                Spacer()
                Button(action: onFavorite) {
                    Image(systemName: favorite ? "star.fill" : "star").foregroundColor(favorite ? qGoldDeep : Sky.muted)
                }.accessibilityLabel(L(favorite ? "kit_favorite_remove" : "kit_favorite_add"))
                Button(action: onCopy) { Image(systemName: "doc.on.doc").foregroundColor(Sky.muted) }.accessibilityLabel(L("q_copy"))
                ShareLink(item: shareText) { Image(systemName: "square.and.arrow.up").foregroundColor(Sky.muted) }.accessibilityLabel(L("q_share"))
            }
            .font(.system(size: 17))
            .padding(.vertical, 10)
        }
        .padding(.horizontal, 18).padding(.top, 14)
        .background(RoundedRectangle(cornerRadius: 24).fill(active ? Sky.amberBg.opacity(0.35) : Sky.card))
        .overlay(RoundedRectangle(cornerRadius: 24).stroke(active ? qGoldDeep : Sky.line.opacity(0.7), lineWidth: active ? 1.5 : 1))
    }
}

struct PlayerBar: View {
    @ObservedObject private var audio = QuranAudio.shared
    @State private var showQari = false

    var body: some View {
        let s = audio.surah ?? 1
        let count = QuranStore.shared.surah(s)?.verseCount ?? 1
        let v = audio.verse ?? 1
        VStack(spacing: 8) {
            HStack(spacing: 4) {
                Button { showQari = true } label: {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("\(QuranStore.info(s).name) · \(L("q_verse_fmt", v))").font(.system(size: 14, weight: .semibold)).foregroundColor(.white).lineLimit(1)
                        Text(audio.qari.displayName).font(.system(size: 12)).foregroundColor(Color(hex: 0xA9B6DA)).lineLimit(1)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                Button { audio.previous() } label: { Image(systemName: "backward.end.fill").foregroundColor(.white.opacity(v > 1 ? 1 : 0.3)).frame(width: 40, height: 40) }
                    .disabled(v <= 1).accessibilityLabel(L("q_prev"))
                ZStack {
                    if audio.loading {
                        ProgressView().tint(qGold)
                    } else {
                        Button { audio.playing ? audio.pause() : audio.resume() } label: {
                            Image(systemName: audio.playing ? "pause.fill" : "play.fill").foregroundColor(Sky.deepInk)
                                .frame(width: 44, height: 44).background(Circle().fill(qGold))
                        }
                        .accessibilityLabel(L(audio.playing ? "q_pause" : "q_play"))
                    }
                }
                .frame(width: 44, height: 44)
                Button { audio.next() } label: { Image(systemName: "forward.end.fill").foregroundColor(.white.opacity(v < count ? 1 : 0.3)).frame(width: 40, height: 40) }
                    .disabled(v >= count).accessibilityLabel(L("q_next"))
                Button { audio.stop() } label: { Image(systemName: "xmark").foregroundColor(.white.opacity(0.85)).frame(width: 32, height: 40) }
                    .accessibilityLabel(L("q_close"))
            }
            ProgressView(value: Double(v), total: Double(max(count, 1))).tint(qGold)
        }
        .padding(.horizontal, 16).padding(.top, 10).padding(.bottom, 12)
        .background(headerGradient)
        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: 24).stroke(Color.white.opacity(0.1)))
        .shadow(radius: 10)
        .padding(.horizontal, 12).padding(.bottom, 8)
        .sheet(isPresented: $showQari) {
            ReciterSheet { q in
                audio.qari = q; showQari = false
                if audio.playing, let s = audio.surah, let v = audio.verse { audio.start(s, v) }
            }
        }
    }
}

struct SurahListSheet: View {
    let current: Int
    let onPick: (Int) -> Void
    @State private var query = ""
    @ObservedObject private var store = QuranStore.shared

    var body: some View {
        NavigationStack {
            List {
                ForEach(store.surahs.filter(matches)) { s in
                    let info = QuranStore.info(s.number)
                    Button { onPick(s.number) } label: {
                        HStack(spacing: 12) {
                            Text("\(s.number)").font(.system(size: 13, weight: .bold)).foregroundColor(Sky.amberInk)
                                .frame(width: 34, height: 34).overlay(Circle().stroke(qGoldDeep, lineWidth: 1.5))
                            VStack(alignment: .leading, spacing: 2) {
                                Text(info.name).font(.system(size: 16, weight: s.number == current ? .bold : .regular)).foregroundColor(Sky.ink)
                                Text("\(info.meaning) · \(L("q_verses_fmt", s.verseCount))").font(.system(size: 12)).foregroundColor(Sky.muted).lineLimit(1)
                            }
                            Spacer()
                            Text(s.nameArabic).font(quranFont(20)).foregroundColor(Sky.ink)
                        }
                    }
                }
            }
            .listStyle(.plain)
            .searchable(text: $query, prompt: L("kit_search"))
            .navigationTitle(L("q_all_surahs"))
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private func matches(_ s: QuranSurah) -> Bool {
        if query.isEmpty { return true }
        let info = QuranStore.info(s.number)
        return "\(s.number)" == query || info.name.localizedCaseInsensitiveContains(query) || info.meaning.localizedCaseInsensitiveContains(query)
            || s.englishName.localizedCaseInsensitiveContains(query)
    }
}

struct ReciterSheet: View {
    let onPick: (Qari) -> Void
    @ObservedObject private var audio = QuranAudio.shared
    var body: some View {
        NavigationStack {
            List(Qari.allCases) { q in
                Button { onPick(q) } label: {
                    HStack {
                        Text(q.displayName).foregroundColor(Sky.ink)
                        Spacer()
                        if q == audio.qari { Image(systemName: "checkmark").foregroundColor(Sky.teal) }
                    }
                }
            }
            .navigationTitle(L("q_reciter"))
            .navigationBarTitleDisplayMode(.inline)
        }
        .presentationDetents([.medium])
    }
}

struct TopicsSheet: View {
    let onPick: (QuranTopic) -> Void
    var body: some View {
        NavigationStack {
            List(QuranTopic.all) { t in
                Button { onPick(t) } label: {
                    HStack {
                        Text(t.title).foregroundColor(Sky.ink)
                        Spacer()
                        Text(L("q_verses_fmt", t.verses.count)).font(.system(size: 12)).foregroundColor(Sky.muted)
                    }
                }
            }
            .navigationTitle(L("q_topics"))
            .navigationBarTitleDisplayMode(.inline)
        }
        .presentationDetents([.medium, .large])
    }
}

struct TopicVersesView: View {
    let topic: QuranTopic
    let onBack: () -> Void
    @ObservedObject private var store = QuranStore.shared
    @ObservedObject private var audio = QuranAudio.shared
    @State private var items: [QuranVerse] = []

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Button(action: onBack) { Image(systemName: "chevron.backward").font(.system(size: 18, weight: .semibold)).foregroundColor(.white) }
                    .accessibilityLabel(L("tool_back"))
                Text(topic.title).font(.system(size: 22, weight: .semibold, design: .serif)).foregroundColor(.white)
                Spacer()
            }
            .padding(16)
            .background(headerGradient.ignoresSafeArea(edges: .top))
            ScrollView {
                LazyVStack(spacing: 12) {
                    ForEach(items) { v in
                        VStack(alignment: .leading, spacing: 6) {
                            Text("\(QuranStore.info(v.surah).name), \(L("q_verse_fmt", v.number))").font(.system(size: 13, weight: .semibold)).foregroundColor(Sky.amberInk)
                            VerseCard(verse: v, showReading: false, active: audio.surah == v.surah && audio.verse == v.number,
                                      playing: audio.playing && audio.surah == v.surah && audio.verse == v.number, favorite: false,
                                      onPlay: { audio.play(v.surah, v.number) }, onFavorite: {}, onCopy: { UIPasteboard.general.string = v.arabic + "\n\n" + v.meaning },
                                      shareText: v.arabic + "\n\n" + v.meaning)
                        }
                    }
                }
                .padding(16)
            }
        }
        .background(Sky.ground)
        .task {
            var out: [QuranVerse] = []
            for (s, n) in topic.verses {
                let r = await store.verses(s)
                if let v = r.verses.first(where: { $0.number == n }) { out.append(v) }
            }
            items = out
        }
    }
}

struct PrimaryButton: View {
    let title: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Text(title).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.onInk)
                .frame(maxWidth: .infinity).frame(height: 50)
                .background(RoundedRectangle(cornerRadius: 14).fill(Sky.ink))
        }
    }
}
