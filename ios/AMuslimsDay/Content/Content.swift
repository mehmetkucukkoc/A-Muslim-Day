import Foundation

/// Loads the content catalogs exported from the Android app (Scripts/gen_content.py).
enum ContentFile {
    static func data(_ name: String) -> Data? {
        guard let url = Bundle.main.url(forResource: name, withExtension: "json") else { return nil }
        return try? Data(contentsOf: url)
    }
    static func json(_ name: String) -> Any? {
        data(name).flatMap { try? JSONSerialization.jsonObject(with: $0) }
    }
}

// MARK: - Remembrances

enum DhikrTime: String { case morning = "MORNING", evening = "EVENING", both = "BOTH" }

enum DuaGroup: String, CaseIterable {
    case daily = "DAILY", fasting = "FASTING", forgiveness = "FORGIVENESS", quran = "QURAN"
    var titleKey: String {
        switch self {
        case .daily: return "dua_group_daily"
        case .fasting: return "dua_group_fasting"
        case .forgiveness: return "dua_group_forgiveness"
        case .quran: return "dua_group_quran"
        }
    }
}

struct DhikrSource: Equatable {
    let kind: String   // Quran, Bukhari, Muslim, AbuDawud, Tirmidhi
    let ref: String

    var label: String {
        switch kind {
        case "Quran": return L("src_quran", ref)
        case "Bukhari": return L("src_bukhari", Int(ref) ?? 0)
        case "Muslim": return L("src_muslim", Int(ref) ?? 0)
        case "AbuDawud": return L("src_abudawud", Int(ref) ?? 0)
        case "Tirmidhi": return L("src_tirmidhi", Int(ref) ?? 0)
        default: return ref
        }
    }
}

/// One remembrance or supplication (the Android Dhikr): texts keyed by the shared string files.
struct Dhikr: Identifiable, Equatable {
    let id: String
    let arabic: String
    let translit: String
    let meaningKey: String
    let count: Int
    let sources: [DhikrSource]
    let noteKey: String?
    let time: DhikrTime
    let group: DuaGroup?
    let titleKey: String?

    var meaning: String { L(meaningKey) }
    var sourcesText: String { sources.map(\.label).joined(separator: " · ") }

    init?(_ o: Any?) {
        guard let d = o as? [String: Any], let id = d["id"] as? String else { return nil }
        self.id = id
        arabic = d["arabic"] as? String ?? ""
        translit = d["translit"] as? String ?? ""
        meaningKey = d["meaning"] as? String ?? ""
        count = d["count"] as? Int ?? 1
        sources = (d["sources"] as? [[String: Any]] ?? []).map {
            DhikrSource(kind: $0["src"] as? String ?? "", ref: anyString($0["ref"]) ?? "")
        }
        noteKey = d["note"] as? String
        time = DhikrTime(rawValue: d["time"] as? String ?? "") ?? .both
        group = DuaGroup(rawValue: d["group"] as? String ?? "")
        titleKey = d["title"] as? String
    }

    /// A remembrance the user added: no meaning text or sources, counted like the built-in ones.
    init(custom c: CustomDhikr) {
        id = c.id
        arabic = c.arabic.isEmpty ? c.name : c.arabic
        translit = c.arabic.isEmpty ? "" : c.name
        meaningKey = ""; count = c.target; sources = []; noteKey = nil
        time = .both; group = nil; titleKey = nil
    }
}

struct CustomDhikr: Codable, Identifiable, Equatable {
    var id: String
    var name: String
    var arabic: String
    var target: Int
}

enum Adhkar {
    private static let raw: [String: Any] = (ContentFile.json("adhkar") as? [String: Any]) ?? [:]
    private static func one(_ k: String) -> Dhikr? { Dhikr(raw[k]) }
    private static func list(_ k: String) -> [Dhikr] { (raw[k] as? [Any] ?? []).compactMap { Dhikr($0) } }

    static let afterPrayer = list("AFTER_PRAYER")
    static let laIlaha = one("LA_ILAHA")
    static let tasbih = list("TASBIH")
    static let morningEvening = list("MORNING_EVENING")
    static let duas = list("DUAS")

    /// The tesbihat of one obligatory prayer: 0 Fajr, 1 Dhuhr, 2 Asr, 3 Maghrib, 4 Isha.
    static func tesbihat(_ prayer: Int) -> [Dhikr] {
        let base = ["TSB_ISTIGHFAR", "TSB_SALAM", "TSB_KURSI", "TSB_SUBHANALLAH", "TSB_ALHAMDULILLAH", "TSB_ALLAHUAKBAR", "TSB_TAHLIL"].compactMap(one)
        let extra = (prayer == 0 || prayer == 3) ? ["TSB_TAHLIL10", "TSB_QULS"] : ["TSB_QULS"]
        return base + extra.compactMap(one)
    }

    /// The counted remembrances on the Dhikr tab, each with its number.
    static var counters: [Dhikr] { afterPrayer + [laIlaha].compactMap { $0 } + tasbih }

    static var all: [Dhikr] { afterPrayer + [laIlaha].compactMap { $0 } + tasbih + morningEvening + duas + tesbihat(0) }
    static func byId(_ id: String) -> Dhikr? { all.first { $0.id == id } }
}

// MARK: - 99 Names

struct EsmaName: Identifiable {
    let id: Int
    let name: String
    let arabic: String
    let meaningTr: String
    let count: Int

    /// The meaning in the app language; the five-language set of the first version, as on Android.
    var meaning: String {
        let code = Lang.shared.effective.legacyCode
        if code == "tr" { return meaningTr }
        return Esma.translations[code]?[String(id)] ?? Esma.translations["en"]?[String(id)] ?? meaningTr
    }
}

enum Esma {
    private static let raw = (ContentFile.json("esma") as? [String: Any]) ?? [:]
    static let names: [EsmaName] = (raw["names"] as? [[String: Any]] ?? []).map {
        EsmaName(id: $0["id"] as? Int ?? 0, name: $0["name"] as? String ?? "", arabic: $0["arabic"] as? String ?? "",
                 meaningTr: $0["tr"] as? String ?? "", count: $0["count"] as? Int ?? 0)
    }
    static let translations: [String: [String: String]] = {
        var out: [String: [String: String]] = [:]
        for l in ["en", "ar", "id", "ur"] { out[l] = raw[l] as? [String: String] ?? [:] }
        return out
    }()
}

// MARK: - Qur'anic snippets

enum QuranSnippets {
    private static let raw = (ContentFile.json("snippets") as? [String: Any]) ?? [:]
    static let arabic = raw["arabic"] as? [String: String] ?? [:]
    static let turkish = raw["turkish"] as? [String: String] ?? [:]
    static let surahNames = raw["surahNames"] as? [String: String] ?? [:]
}
