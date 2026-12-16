import SwiftUI
import UIKit

extension Color {
    init(hex: UInt32, alpha: Double = 1) {
        self.init(.sRGB, red: Double((hex >> 16) & 0xFF) / 255, green: Double((hex >> 8) & 0xFF) / 255,
                  blue: Double(hex & 0xFF) / 255, opacity: alpha)
    }

    /// A colour that follows light and dark mode.
    static func dyn(_ light: UInt32, _ dark: UInt32) -> Color {
        Color(UIColor { t in
            let v = t.userInterfaceStyle == .dark ? dark : light
            return UIColor(red: CGFloat((v >> 16) & 0xFF) / 255, green: CGFloat((v >> 8) & 0xFF) / 255,
                           blue: CGFloat(v & 0xFF) / 255, alpha: 1)
        })
    }
}

/// The palette of the Android app (CoreTheme.kt Sky object).
enum Sky {
    static let ink = Color.dyn(0x0E1A2B, 0xE8EDF5)
    static let inkSoft = Color.dyn(0x3A4657, 0xC2CBD8)
    static let muted = Color.dyn(0x5A6779, 0x94A0B2)
    static let line = Color.dyn(0xE3E7EC, 0x2A3446)
    static let ground = Color.dyn(0xF2F4F6, 0x0D131C)
    static let card = Color.dyn(0xFFFFFF, 0x18202C)
    static let onInk = Color.dyn(0xFFFFFF, 0x0E1A2B)
    static let amber = Color.dyn(0xB7791F, 0xE0A43A)
    static let amberBg = Color.dyn(0xFDEFD6, 0x3A2C12)
    static let amberInk = Color.dyn(0x7A4E10, 0xF2C77A)
    static let teal = Color.dyn(0x1B6B5F, 0x2E9A88)
    static let tealBg = Color.dyn(0xE6F1EF, 0x15302C)
    static let violet = Color.dyn(0x5B4BC4, 0x9C8CFF)
    static let critical = Color.dyn(0xB42318, 0xF2766B)

    static let sun = Color(hex: 0xFFD27A)
    static let sunText = Color(hex: 0xFFE2B8)
    static let night = Color(hex: 0x0B1226)
    static let nightCard = Color(hex: 0x141E3D)
    static let moon = Color(hex: 0xF7C873)
    static let deepInk = Color(hex: 0x0E1A2B)
    static let gold = Color(hex: 0xE8B04A)

    /// The deep blue header used by the Qur'an and Dhikr tabs.
    static let headerTop = Color(hex: 0x1B2350)
    static let headerBottom = Color(hex: 0x2A3270)
}

enum SkyPhase { case night, dawn, day, afternoon, dusk }

func skyColors(_ phase: SkyPhase, _ mode: DayMode) -> [Color] {
    let ramadanNight = mode == .ramadan || mode == .lastTenNights
    switch phase {
    case .night: return ramadanNight ? [Color(hex: 0x050A1C), Color(hex: 0x111C42), Color(hex: 0x24306A)]
        : [Color(hex: 0x070D20), Color(hex: 0x14204A), Color(hex: 0x2B3A6E)]
    case .dawn: return [Color(hex: 0x1B2A55), Color(hex: 0x6A5B8E), Color(hex: 0xF0A27A)]
    case .day: return [Color(hex: 0x1F5FA8), Color(hex: 0x4F8FD0), Color(hex: 0xBFDDF4)]
    case .afternoon: return [Color(hex: 0x0F2747), Color(hex: 0x35577F), Color(hex: 0xE9A85F)]
    case .dusk: return [Color(hex: 0x1A1B45), Color(hex: 0x7A3E6A), Color(hex: 0xF08A4B)]
    }
}

struct LevelStyle { let bg: Color; let fg: Color; let outlined: Bool }

func levelStyle(_ level: Level, dark: Bool) -> LevelStyle {
    switch level {
    case .fard:
        return dark ? LevelStyle(bg: .white, fg: Sky.night, outlined: false) : LevelStyle(bg: Sky.ink, fg: Sky.onInk, outlined: false)
    case .wajib:
        return LevelStyle(bg: .clear, fg: dark ? .white : Sky.ink, outlined: true)
    case .sunnahMuakkadah, .sunnah:
        return dark ? LevelStyle(bg: Color(hex: 0x3B2E12), fg: Sky.moon, outlined: false) : LevelStyle(bg: Sky.amberBg, fg: Sky.amberInk, outlined: false)
    case .nafl, .adab:
        return dark ? LevelStyle(bg: Color(hex: 0x1E3A36), fg: Color(hex: 0x9FD8CC), outlined: false) : LevelStyle(bg: Sky.tealBg, fg: Sky.teal, outlined: false)
    }
}

func levelName(_ level: Level) -> String {
    switch level {
    case .fard: return L("level_fard")
    case .wajib: return L("level_wajib")
    case .sunnahMuakkadah: return L("level_sunnah_muakkadah")
    case .sunnah: return L("level_sunnah")
    case .nafl: return L("level_nafl")
    case .adab: return L("level_adab")
    }
}

func prayerName(_ p: Prayer?) -> String {
    switch p {
    case .fajr: return L("prayer_fajr")
    case .sunrise: return L("prayer_sunrise")
    case .dhuhr: return L("prayer_dhuhr")
    case .asr: return L("prayer_asr")
    case .maghrib: return L("prayer_maghrib")
    case .isha: return L("prayer_isha")
    case nil: return L("period_forenoon")
    }
}

/// The Arabic typeface shipped with the app (Amiri, shared with Android).
func arabicFont(_ size: CGFloat) -> Font { .custom("Amiri", size: size) }

/// The Qur'an typeface (Scheherazade New, SIL Open Font License; the same file as on Android).
func quranFont(_ size: CGFloat) -> Font { .custom("Scheherazade New", size: size) }

private let arabicDigits = Array("٠١٢٣٤٥٦٧٨٩")
/// The end-of-verse mark with the verse number in Arabic-Indic digits, e.g. ۝١٢.
func ayahMark(_ n: Int) -> String { "\u{06DD}" + String(String(n).compactMap { $0.wholeNumberValue.map { arabicDigits[$0] } }) }
/// The verse text without any end mark it may already carry.
func ayahBody(_ text: String) -> String {
    var t = text
    while let last = t.unicodeScalars.last, [" ", "\u{06DD}", "\u{06DE}", "\u{00A0}"].contains(Character(last)) { t.unicodeScalars.removeLast() }
    // The pause (waqf) marks U+06D6..U+06DC stand alone between two spaces in the Tanzil text, so they read as big
    // as a word with a wide gap on both sides. Joined to the word before them, the font sets them small above it.
    return t.replacingOccurrences(of: "[ \\u00A0]+([\\u06D6-\\u06DC])", with: "$1", options: .regularExpression)
}

/// Theme and text size, as in the Android settings.
enum ThemeMode: String, CaseIterable { case system = "SYSTEM", light = "LIGHT", dark = "DARK" }
enum TextSize: String, CaseIterable {
    case small = "SMALL", normal = "NORMAL", large = "LARGE", xlarge = "XLARGE"
    var scale: CGFloat { switch self { case .small: return 0.9; case .normal: return 1; case .large: return 1.15; case .xlarge: return 1.3 } }
    var dynamicType: DynamicTypeSize { switch self { case .small: return .small; case .normal: return .large; case .large: return .xLarge; case .xlarge: return .xxLarge } }
}

final class ThemeSettings: ObservableObject {
    static let shared = ThemeSettings()
    private let prefs = Prefs(name: "core_theme")
    @Published var mode: ThemeMode { didSet { prefs.set("mode", mode.rawValue) } }
    @Published var textSize: TextSize { didSet { prefs.set("text_size", textSize.rawValue) } }

    private init() {
        mode = ThemeMode(rawValue: Prefs(name: "core_theme").string("mode") ?? "") ?? .system
        textSize = TextSize(rawValue: Prefs(name: "core_theme").string("text_size") ?? "") ?? .normal
    }

    var colorScheme: ColorScheme? {
        switch mode { case .system: return nil; case .light: return .light; case .dark: return .dark }
    }
}

/// A rounded card like the Android KitCard.
struct Card<Content: View>: View {
    var padding: CGFloat = 16
    @ViewBuilder var content: () -> Content
    var body: some View {
        VStack(alignment: .leading, spacing: 10) { content() }
            .padding(padding)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Sky.card)
            .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
    }
}

struct LevelChip: View {
    let level: Level
    let dark: Bool
    var body: some View {
        let s = levelStyle(level, dark: dark)
        Text(levelName(level))
            .font(.system(size: 11, weight: .semibold))
            .foregroundColor(s.fg)
            .lineLimit(1)
            .fixedSize()
            .padding(.horizontal, 8).padding(.vertical, 3)
            .background(RoundedRectangle(cornerRadius: 10).fill(s.bg))
            .overlay(RoundedRectangle(cornerRadius: 10).stroke(s.outlined ? s.fg : .clear, lineWidth: 1.5))
    }
}
