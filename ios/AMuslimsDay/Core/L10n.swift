import Foundation
import SwiftUI

/// The languages the app is translated into (same list and editions as the Android app).
enum AppLanguage: String, CaseIterable, Identifiable {
    case system = ""
    case english = "en"
    case arabic = "ar"
    case turkish = "tr"
    case urdu = "ur"
    case indonesian = "id"
    case bengali = "bn"
    case persian = "fa"
    case malay = "ms"
    case french = "fr"
    case russian = "ru"

    var id: String { rawValue }

    var labelKey: String {
        switch self {
        case .system: return "lang_system"
        case .english: return "lang_en"
        case .arabic: return "lang_ar"
        case .turkish: return "lang_tr"
        case .urdu: return "lang_ur"
        case .indonesian: return "lang_id"
        case .bengali: return "lang_bn"
        case .persian: return "lang_fa"
        case .malay: return "lang_ms"
        case .french: return "lang_fr"
        case .russian: return "lang_ru"
        }
    }

    var nativeName: String {
        switch self {
        case .system: return ""
        case .english: return "English"
        case .arabic: return "العربية"
        case .turkish: return "Türkçe"
        case .urdu: return "اردو"
        case .indonesian: return "Bahasa Indonesia"
        case .bengali: return "বাংলা"
        case .persian: return "فارسی"
        case .malay: return "Bahasa Melayu"
        case .french: return "Français"
        case .russian: return "Русский"
        }
    }

    /// Translation edition on api.alquran.cloud for the Qur'an meaning and the verse of the day.
    var quranEdition: String? {
        switch self {
        case .english: return "en.sahih"
        case .turkish: return "tr.diyanet"
        case .urdu: return "ur.jalandhry"
        case .indonesian: return "id.indonesian"
        case .bengali: return "bn.bengali"
        case .persian: return "fa.makarem"
        case .malay: return "ms.basmeih"
        case .french: return "fr.hamidullah"
        case .russian: return "ru.kuliev"
        default: return nil
        }
    }

    /// Language prefix of the hadith-api editions (fawazahmed0).
    var hadithLang: String? {
        switch self {
        case .english: return "eng"
        case .turkish: return "tur"
        case .urdu: return "urd"
        case .indonesian: return "ind"
        case .bengali: return "ben"
        case .french: return "fra"
        case .russian: return "rus"
        default: return nil
        }
    }

    var isRTL: Bool { self == .arabic || self == .urdu || self == .persian }

    var locale: Locale { Locale(identifier: rawValue.isEmpty ? "en" : rawValue) }

    /// The screens carried over from the first version had their own texts in five languages.
    var legacyCode: String {
        switch self {
        case .turkish: return "tr"
        case .arabic: return "ar"
        case .indonesian, .malay: return "id"
        case .urdu: return "ur"
        default: return "en"
        }
    }

    static func fromCode(_ code: String) -> AppLanguage {
        let c = code.lowercased()
        if c.hasPrefix("in") { return .indonesian }
        return AppLanguage.allCases.first { $0 != .system && c.hasPrefix($0.rawValue) } ?? .english
    }
}

/// Picks the strings bundle for the chosen language and answers every text lookup.
final class Lang: ObservableObject {
    static let shared = Lang()
    private static let key = "core_language.code"

    @Published private(set) var stored: AppLanguage
    @Published private(set) var bundle: Bundle = .main

    private init() {
        stored = AppLanguage(rawValue: UserDefaults.standard.string(forKey: Lang.key) ?? "") ?? .system
        bundle = Lang.bundle(for: effectiveFor(stored))
    }

    /// The language in use: the stored choice, else the closest match to the phone's language.
    var effective: AppLanguage { effectiveFor(stored) }

    private func effectiveFor(_ l: AppLanguage) -> AppLanguage {
        if l != .system { return l }
        let preferred = Locale.preferredLanguages.first ?? "en"
        return AppLanguage.fromCode(preferred)
    }

    func set(_ language: AppLanguage) {
        UserDefaults.standard.set(language.rawValue, forKey: Lang.key)
        stored = language
        bundle = Lang.bundle(for: effectiveFor(language))
    }

    private static func bundle(for l: AppLanguage) -> Bundle {
        let code = l.rawValue.isEmpty ? "en" : l.rawValue
        if let path = Bundle.main.path(forResource: code, ofType: "lproj"), let b = Bundle(path: path) { return b }
        if let path = Bundle.main.path(forResource: "en", ofType: "lproj"), let b = Bundle(path: path) { return b }
        return .main
    }

    func string(_ key: String) -> String {
        let value = bundle.localizedString(forKey: key, value: "\u{1}", table: nil)
        if value != "\u{1}" { return value }
        return key
    }
}

/// A text from the shared Android string files.
func L(_ key: String) -> String { Lang.shared.string(key) }

/// A formatted text: Android's %1$s / %1$d placeholders were converted to %1$@ / %1$d at build time.
func L(_ key: String, _ args: CVarArg...) -> String {
    String(format: Lang.shared.string(key), locale: Lang.shared.effective.locale, arguments: args)
}

/// Hijri month names in the app language.
func hijriMonthName(_ month: Int) -> String {
    L("hijri_months_\(max(0, min(11, month - 1)))")
}
