import Foundation

struct QuranVerse: Identifiable, Equatable {
    let surah: Int
    let number: Int
    let arabic: String
    let page: Int
    let juz: Int
    var reading: String = ""
    var meaning: String = ""
    var id: String { "\(surah):\(number)" }
}

struct QuranSurah: Identifiable {
    let number: Int
    let nameArabic: String
    let englishName: String
    let medinan: Bool
    let verses: [QuranVerse]
    var id: Int { number }
    var verseCount: Int { verses.count }
    var startPage: Int { verses.first?.page ?? 1 }
    var juz: Int { verses.first?.juz ?? 1 }
}

/// Surah name, meaning and place of revelation in the app language (five-language set, as on Android).
struct SurahInfo { let name: String; let meaning: String; let place: String }

/// The whole Qur'an from the bundled Tanzil Uthmani text (shared with Android), the bundled
/// Diyanet Turkish meaning, and other meanings from api.alquran.cloud cached on the phone.
@MainActor
final class QuranStore: ObservableObject {
    static let shared = QuranStore()
    static let pageCount = 604
    static let bismillah = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"

    @Published private(set) var surahs: [QuranSurah] = []
    @Published private(set) var loaded = false
    private var turkish: [String: String] = [:]
    private var pageIndex: [Int: [QuranVerse]] = [:]
    private var meaningCache: [String: [Int: String]] = [:]


    func load() async {
        if loaded { return }
        let result = await Task.detached(priority: .userInitiated) { () -> ([QuranSurah], [String: String]) in
            QuranStore.parse()
        }.value
        surahs = result.0
        turkish = result.1
        var pages: [Int: [QuranVerse]] = [:]
        for s in surahs { for v in s.verses { pages[v.page, default: []].append(v) } }
        pageIndex = pages
        loaded = true
    }

    nonisolated private static func parse() -> ([QuranSurah], [String: String]) {
        func surahList(_ name: String) -> [[String: Any]] {
            guard let url = Bundle.main.url(forResource: name, withExtension: "json"),
                  let data = try? Data(contentsOf: url),
                  let root = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
                  let d = root["data"] as? [String: Any], let list = d["surahs"] as? [[String: Any]] else { return [] }
            return list
        }
        var tr: [String: String] = [:]
        for s in surahList("quran_turkish") {
            let n = s["number"] as? Int ?? 0
            for a in s["ayahs"] as? [[String: Any]] ?? [] {
                tr["\(n):\(a["numberInSurah"] as? Int ?? 0)"] = a["text"] as? String ?? ""
            }
        }
        let prefixes = ["بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"]
        var out: [QuranSurah] = []
        for s in surahList("quran_uthmani") {
            let n = s["number"] as? Int ?? 0
            var verses: [QuranVerse] = []
            for a in s["ayahs"] as? [[String: Any]] ?? [] {
                let v = a["numberInSurah"] as? Int ?? 0
                var text = (a["text"] as? String ?? "").replacingOccurrences(of: "\u{FEFF}", with: "").trimmingCharacters(in: .whitespaces)
                // The bismillah of verse 1 is shown once above the surah (except al-Fatihah and at-Tawbah).
                if n != 1 && n != 9 && v == 1 {
                    for p in prefixes where text.hasPrefix(p) { text = String(text.dropFirst(p.count)).trimmingCharacters(in: .whitespaces) }
                }
                if !(text.hasSuffix("۝") || text.hasSuffix("۞")) { text += " ۝" }
                verses.append(QuranVerse(surah: n, number: v, arabic: text, page: a["page"] as? Int ?? 1, juz: a["juz"] as? Int ?? 1,
                                         reading: QuranStatic.readings["\(n):\(v)"]?["read"] ?? "", meaning: ""))
            }
            out.append(QuranSurah(number: n, nameArabic: s["name"] as? String ?? "", englishName: s["englishName"] as? String ?? "",
                                  medinan: (s["revelationType"] as? String ?? "").lowercased().contains("medin"), verses: verses))
        }
        return (out, tr)
    }

    func surah(_ n: Int) -> QuranSurah? { surahs.first { $0.number == n } }

    func versesOn(page: Int) -> [QuranVerse] { pageIndex[page] ?? [] }

    func juzOf(page: Int) -> Int { versesOn(page: page).first?.juz ?? 1 }

    func juzRange(_ juz: Int) -> (Int, Int) {
        let pages = pageIndex.filter { $0.value.first?.juz == juz || $0.value.contains { $0.juz == juz } }.keys
        return (pages.min() ?? 1, pages.max() ?? 1)
    }

    static func info(_ n: Int) -> SurahInfo {
        let code = Lang.shared.effective.legacyCode
        let base = QuranStatic.info["tr"]?[String(n)] ?? ["Surah \(n)", "Surah \(n)", "Mekke"]
        if let row = QuranStatic.info[code]?[String(n)], row.count == 3 { return SurahInfo(name: row[0], meaning: row[1], place: row[2]) }
        let medinan = base[2] == "Medine"
        let place: String
        switch code {
        case "en": place = medinan ? "Medina" : "Mecca"
        case "ar": place = medinan ? "مدنية" : "مكية"
        case "id": place = medinan ? "Madaniyah" : "Makkiyah"
        case "ur": place = medinan ? "مدنی" : "مکی"
        default: place = base[2]
        }
        return SurahInfo(name: base[0], meaning: base[1], place: place)
    }

    func turkishMeaning(_ s: Int, _ v: Int) -> String { turkish["\(s):\(v)"] ?? "" }

    /// The meaning edition for the app language (Arabic readers get the Muyassar tafsir).
    static var meaningEdition: String? {
        let l = Lang.shared.effective
        if l == .turkish { return nil }
        if l == .arabic { return "ar.muyassar" }
        return l.quranEdition ?? "en.sahih"
    }

    /// Verses of a surah with the meaning in the app language: Turkish from the app, others from
    /// the network once and then from the phone.
    func verses(_ s: Int) async -> (verses: [QuranVerse], failed: Bool) {
        guard let surah = surah(s) else { return ([], true) }
        guard let edition = QuranStore.meaningEdition else {
            return (surah.verses.map { var v = $0; v.meaning = turkishMeaning(s, v.number); return v }, false)
        }
        if let m = await meanings(s, edition) {
            return (surah.verses.map { var v = $0; v.meaning = m[v.number] ?? ""; v.reading = ""; return v }, false)
        }
        return (surah.verses.map { var v = $0; v.reading = ""; return v }, true)
    }

    func meanings(_ s: Int, _ edition: String) async -> [Int: String]? {
        let key = "\(s)-\(edition)"
        if let m = meaningCache[key] { return m }
        let file = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0].appendingPathComponent("meaning_\(s)_\(edition)_v1.json")
        if let data = try? Data(contentsOf: file), let m = try? JSONDecoder().decode([Int: String].self, from: data) {
            meaningCache[key] = m
            return m
        }
        guard let url = URL(string: "https://api.alquran.cloud/v1/surah/\(s)/\(edition)"),
              let data = await Net.get(url, accept: "application/json", timeout: 10),
              let root = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let d = root["data"] as? [String: Any], let ayahs = d["ayahs"] as? [[String: Any]] else { return nil }
        var m: [Int: String] = [:]
        for a in ayahs { if let n = a["numberInSurah"] as? Int { m[n] = a["text"] as? String ?? "" } }
        if m.isEmpty { return nil }
        meaningCache[key] = m
        if let out = try? JSONEncoder().encode(m) { try? out.write(to: file) }
        return m
    }
}

/// Read-only catalogs used off the main thread too.
enum QuranStatic {
    static let info: [String: [String: [String]]] = (ContentFile.json("surah_info") as? [String: [String: [String]]]) ?? [:]
    static let readings: [String: [String: String]] = (ContentFile.json("quran_readings") as? [String: [String: String]]) ?? [:]
}

/// Where the reader stopped: the last surah opened, or the last mushaf page.
enum ReadingStore {
    private static let prefs = Prefs(name: "core_reading")
    static var lastSurah: Int { prefs.int("surah") }
    static var lastPage: Int { prefs.int("page") }
    static var lastWasPage: Bool { prefs.string("mode") == "page" }
    static func saveSurah(_ s: Int) { if s > 0 { prefs.set("surah", s); prefs.set("mode", "surah") } }
    static func savePage(_ p: Int) { if p > 0 { prefs.set("page", p); prefs.set("mode", "page") } }
}

/// Topics of the thematic index.
struct QuranTopic: Identifiable {
    let id: String
    let tr: String
    let en: String
    let verses: [(Int, Int)]
    var title: String { Lang.shared.effective == .turkish ? tr : en }

    static let all: [QuranTopic] = (ContentFile.json("topics") as? [[String: Any]] ?? []).map {
        QuranTopic(id: $0["id"] as? String ?? "", tr: $0["tr"] as? String ?? "", en: $0["en"] as? String ?? "",
                   verses: ($0["verses"] as? [[Int]] ?? []).map { ($0[0], $0[1]) })
    }
}
