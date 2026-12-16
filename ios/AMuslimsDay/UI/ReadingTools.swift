import SwiftUI
import UIKit

// MARK: - Zakat

struct ZakatView: View {
    let onBack: () -> Void
    @State private var values: [String: String] = [:]
    @State private var basis = 0
    private let prefs = Prefs(name: "core_zakat")
    private let keys = ["cash", "gold", "silver", "trade", "debts", "goldPrice", "silverPrice"]

    private func num(_ k: String) -> Double { Double((values[k] ?? "").replacingOccurrences(of: ",", with: ".")) ?? 0 }
    private func binding(_ k: String) -> Binding<String> {
        Binding(get: { values[k] ?? "" }, set: { values[k] = $0; prefs.set(k, $0) })
    }

    var body: some View {
        let goldPrice = num("goldPrice"), silverPrice = num("silverPrice")
        let wealth = num("cash") + num("trade") + num("gold") * goldPrice + num("silver") * silverPrice - num("debts")
        let nisab = basis == 0 ? 85.0 * goldPrice : basis == 1 ? 80.18 * goldPrice : 595.0 * silverPrice
        let f: (Double) -> String = { $0.formatted(.number.precision(.fractionLength(0...2))) }
        ToolScaffold(title: L("tool_zakat"), subtitle: L("zakat_intro"), onBack: onBack) {
            SectionLabel(text: L("zakat_assets"))
            KitCard {
                NumberField(label: L("zakat_cash"), text: binding("cash"))
                NumberField(label: L("zakat_trade"), text: binding("trade"))
                NumberField(label: L("zakat_gold_g"), text: binding("gold"))
                NumberField(label: L("zakat_silver_g"), text: binding("silver"))
                NumberField(label: L("zakat_debts"), text: binding("debts"))
            }
            SectionLabel(text: L("zakat_prices"))
            KitCard {
                Text(L("zakat_prices_note")).font(.system(size: 13)).foregroundColor(Sky.muted)
                NumberField(label: L("zakat_gold_price"), text: binding("goldPrice"))
                NumberField(label: L("zakat_silver_price"), text: binding("silverPrice"))
            }
            SectionLabel(text: L("zakat_nisab_basis"))
            Chips(options: [L("zakat_nisab_gold"), L("zakat_nisab_gold_diyanet"), L("zakat_nisab_silver")], selected: basis) {
                basis = $0; prefs.set("basis", "\($0)")
            }
            KitCard {
                ResultLine(label: L("zakat_net"), value: f(max(0, wealth)))
                ResultLine(label: L("zakat_nisab_value"), value: nisab > 0 ? f(nisab) : "—")
                if nisab <= 0 {
                    Text(L("zakat_need_price")).font(.system(size: 14)).foregroundColor(Sky.amberInk)
                } else if wealth < nisab {
                    Text(L("zakat_below")).font(.system(size: 14)).foregroundColor(Sky.inkSoft)
                } else {
                    Text(L("zakat_due")).font(.system(size: 13)).foregroundColor(Sky.muted)
                    Text(f(wealth * 0.025)).font(.system(size: 34, weight: .bold)).foregroundColor(Sky.teal).lineLimit(1)
                }
            }
            NoteText(text: L("zakat_disclaimer"))
        }
        .onAppear {
            for k in keys { values[k] = prefs.string(k) ?? "" }
            basis = Int(prefs.string("basis") ?? "") ?? 0
        }
    }
}

struct NumberField: View {
    let label: String
    @Binding var text: String
    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(label).font(.system(size: 13)).foregroundColor(Sky.muted)
            TextField("0", text: $text).keyboardType(.decimalPad).font(.system(size: 16)).foregroundColor(Sky.ink)
                .padding(12).background(RoundedRectangle(cornerRadius: 12).fill(Sky.ground))
        }
    }
}

private struct ResultLine: View {
    let label: String
    let value: String
    var body: some View {
        HStack {
            Text(label).font(.system(size: 14)).foregroundColor(Sky.inkSoft)
            Spacer()
            Text(value).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink).lineLimit(1)
        }
    }
}

// MARK: - Legacy catalogs (hadith, cevsen, ilmihal) in five languages, exported from Android

enum LegacyContent {
    /// The first version's catalogs exist in tr, en, ar, id, ur (Malay reads Indonesian), as on Android.
    static var code: String { Lang.shared.effective.legacyCode }
    static let strings: [String: [String: String]] = (ContentFile.json("legacy_strings") as? [String: [String: String]]) ?? [:]
    static func s(_ key: String) -> String { strings[code]?[key] ?? strings["tr"]?[key] ?? key }
}

struct HadithItem: Identifiable {
    let id: String
    let number: Int
    let arabic: String
    let text: String
    let narrator: String
    let source: String
    let categoryKey: String
    let lesson: String
}

enum HadithCatalog {
    private static let raw = (ContentFile.json("hadiths") as? [String: [[String: Any]]]) ?? [:]
    static func items() -> [HadithItem] {
        (raw[LegacyContent.code] ?? raw["tr"] ?? []).map {
            HadithItem(id: $0["id"] as? String ?? "", number: $0["number"] as? Int ?? 0, arabic: $0["arabic"] as? String ?? "",
                       text: $0["text"] as? String ?? "", narrator: $0["narrator"] as? String ?? "", source: $0["source"] as? String ?? "",
                       categoryKey: $0["categoryKey"] as? String ?? "", lesson: $0["lesson"] as? String ?? "")
        }
    }
    static let categories = ["all", "faith", "prayer", "morals", "knowledge", "mercy", "family", "tongue", "repentance"]
    static func categoryName(_ k: String) -> String {
        let field: String
        switch k {
        case "all": field = "hadithCatAll"; case "faith": field = "hadithCatFaith"; case "prayer": field = "hadithCatPrayer"
        case "morals": field = "hadithCatMorals"; case "knowledge": field = "hadithCatKnowledge"; case "mercy": field = "hadithCatMercy"
        case "family": field = "hadithCatFamily"; case "tongue": field = "hadithCatTongue"; default: field = "hadithCatRepentance"
        }
        return LegacyContent.s(field)
    }
}

struct HadithView: View {
    let onBack: () -> Void
    @ObservedObject private var favorites = FavoritesStore.shared
    @State private var category = 0
    @State private var query = ""

    var body: some View {
        let all = HadithCatalog.items()
        let cat = HadithCatalog.categories[category]
        let list = all.filter { (cat == "all" || $0.categoryKey == cat) &&
            (query.isEmpty || $0.text.localizedCaseInsensitiveContains(query) || $0.lesson.localizedCaseInsensitiveContains(query) || $0.arabic.contains(query)) }
        ToolScaffold(title: L("tool_hadith"), subtitle: L("tool_hadith_d"), onBack: onBack) {
            SearchField(text: $query)
            Chips(options: HadithCatalog.categories.map(HadithCatalog.categoryName), selected: category) { category = $0 }
            if list.isEmpty { NoteText(text: L("kit_empty")) }
            ForEach(list) { h in
                let favId = "hadith_\(h.id)"
                let source = "\(h.narrator) · \(h.source)"
                KitCard {
                    HStack {
                        Text(HadithCatalog.categoryName(h.categoryKey).uppercased()).font(.system(size: 11, weight: .semibold)).tracking(0.8).foregroundColor(Sky.amberInk)
                        Spacer()
                        Text("#\(h.number)").font(.system(size: 12)).foregroundColor(Sky.muted)
                    }
                    if !h.arabic.isEmpty { ArabicText(text: h.arabic, size: 22) }
                    Text(h.text).font(.system(size: 15)).foregroundColor(Sky.ink)
                    if !h.lesson.isEmpty {
                        Text(L("hadith_lesson") + ": " + h.lesson).font(.system(size: 13, weight: .semibold)).foregroundColor(Sky.teal)
                    }
                    CardActions(source: source, favorite: favorites.contains(favId),
                                shareText: [L("tool_hadith"), h.arabic, h.text, source, L("shared_from_app")].filter { !$0.isEmpty }.joined(separator: "\n\n"),
                                onFavorite: {
                                    favorites.toggle(Favorite(id: favId, type: "HADITH", title: L("tool_hadith") + " #\(h.number)", arabic: h.arabic,
                                                              meaning: h.text, source: source, category: L("tool_hadith")))
                                })
                }
            }
        }
    }
}

struct CevsenBab: Identifiable {
    let number: Int
    let title: String
    let arabic: String
    let refrainArabic: String
    let reading: String
    let refrainReading: String
    let meaning: String
    let refrainMeaning: String
    var id: Int { number }
}

enum CevsenCatalog {
    private static let raw = (ContentFile.json("cevsen") as? [String: [[String: Any]]]) ?? [:]
    static func babs() -> [CevsenBab] {
        (raw[LegacyContent.code] ?? raw["tr"] ?? []).map {
            CevsenBab(number: $0["n"] as? Int ?? 0, title: $0["title"] as? String ?? "", arabic: $0["ar"] as? String ?? "",
                      refrainArabic: $0["refAr"] as? String ?? "", reading: $0["read"] as? String ?? "", refrainReading: $0["refRead"] as? String ?? "",
                      meaning: $0["mean"] as? String ?? "", refrainMeaning: $0["refMean"] as? String ?? "")
        }
    }
}

struct CevsenView: View {
    let onBack: () -> Void
    @ObservedObject private var favorites = FavoritesStore.shared
    @State private var index = 0
    @State private var showList = false

    var body: some View {
        let babs = CevsenCatalog.babs()
        if babs.isEmpty {
            ToolScaffold(title: L("tool_cevsen"), onBack: onBack) { NoteText(text: L("kit_empty")) }
        } else {
            let b = babs[min(index, babs.count - 1)]
            let favId = "cevsen_\(b.number)"
            ToolScaffold(title: L("tool_cevsen"), subtitle: L("tool_cevsen_d"), onBack: onBack, header: {
                Button { showList = true } label: {
                    HStack {
                        Text(b.title).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.sun)
                        Image(systemName: "chevron.down").foregroundColor(Sky.sun)
                    }
                }
            }) {
                KitCard {
                    Text(L("cevsen_part", b.number)).font(.system(size: 11, weight: .semibold)).tracking(0.8).foregroundColor(Sky.amberInk)
                    // v24: justified on both sides (right to left), so the lines no longer end ragged.
                    JustifiedText(text: b.arabic, font: amiriUIFont(24), color: Sky.ink, rtl: true, lineSpacing: 24 * 0.6)
                    JustifiedText(text: b.refrainArabic, font: amiriUIFont(20), color: Sky.amber, rtl: true, lineSpacing: 20 * 0.6)
                }
                // v24: the Latin reading of every bab (Turkish style in Turkish, scholarly in English and Indonesian);
                // Arabic-script languages read the Arabic itself. The meanings stay hidden until verified.
                if !b.reading.isEmpty {
                    SectionLabel(text: L("cevsen_reading"))
                    KitCard {
                        JustifiedText(text: b.reading, font: .italicSystemFont(ofSize: 15), color: Sky.ink, lineSpacing: 6)
                        if !b.refrainReading.isEmpty {
                            JustifiedText(text: b.refrainReading, font: .systemFont(ofSize: 14), color: Sky.teal, lineSpacing: 5)
                        }
                    }
                }
                KitCard {
                    CardActions(source: b.title, favorite: favorites.contains(favId),
                                shareText: [L("tool_cevsen"), b.title, b.arabic, b.refrainArabic, L("shared_from_app")].joined(separator: "\n\n"),
                                onFavorite: {
                                    favorites.toggle(Favorite(id: favId, type: "CEVSEN", title: b.title, arabic: b.arabic + "\n" + b.refrainArabic,
                                                              meaning: "", source: L("tool_cevsen"), category: L("tool_cevsen")))
                                })
                }
                HStack(spacing: 10) {
                    PillButton(icon: "chevron.backward", label: L("cevsen_prev")) { if index > 0 { index -= 1 } }.disabled(index == 0)
                    PillButton(icon: "chevron.forward", label: L("cevsen_next")) { if index < babs.count - 1 { index += 1 } }.disabled(index >= babs.count - 1)
                }
                .padding(.horizontal, 16).padding(.vertical, 8)
            }
            .sheet(isPresented: $showList) {
                NavigationStack {
                    List(babs) { x in
                        Button { index = x.number - 1; showList = false } label: {
                            Text(x.title).foregroundColor(x.number - 1 == index ? Sky.amberInk : Sky.ink)
                        }
                    }
                    .navigationTitle(L("tool_cevsen")).navigationBarTitleDisplayMode(.inline)
                }
            }
        }
    }
}

struct IlmihalItem: Identifiable {
    let id: String
    let category: String
    let title: String
    let summary: String
    let details: [String]
    let evidences: String?
}

enum IlmihalCatalog {
    private static let raw = (ContentFile.json("ilmihal") as? [String: Any]) ?? [:]
    static func items() -> [IlmihalItem] {
        let topics = raw["topics"] as? [String: [[String: Any]]] ?? [:]
        return (topics[LegacyContent.code] ?? topics["tr"] ?? []).map {
            IlmihalItem(id: $0["id"] as? String ?? "", category: $0["category"] as? String ?? "", title: $0["title"] as? String ?? "",
                        summary: $0["summary"] as? String ?? "", details: $0["details"] as? [String] ?? [], evidences: $0["evidences"] as? String)
        }
    }
    static func categories() -> [String] {
        let c = raw["categories"] as? [String: [String]] ?? [:]
        return c[LegacyContent.code] ?? c["tr"] ?? []
    }
}

struct IlmihalView: View {
    let onBack: () -> Void
    @State private var category = 0
    @State private var query = ""
    @State private var open: String?

    var body: some View {
        let cats = IlmihalCatalog.categories()
        let all = IlmihalCatalog.items()
        let list = all.filter { (category == 0 || $0.category == cats[safe: category]) &&
            (query.isEmpty || $0.title.localizedCaseInsensitiveContains(query) || $0.summary.localizedCaseInsensitiveContains(query)) }
        ToolScaffold(title: L("tool_ilmihal"), subtitle: L("tool_ilmihal_d"), onBack: onBack) {
            SearchField(text: $query)
            Chips(options: cats, selected: category) { category = $0 }
            if list.isEmpty { NoteText(text: L("kit_empty")) }
            ForEach(list) { item in
                KitCard(action: { withAnimation { open = open == item.id ? nil : item.id } }) {
                    Text(item.category.uppercased()).font(.system(size: 11, weight: .semibold)).tracking(0.8).foregroundColor(Sky.amberInk)
                    HStack(alignment: .top) {
                        Text(item.title).font(.system(size: 16, weight: .semibold)).foregroundColor(Sky.ink).multilineTextAlignment(.leading)
                        Spacer()
                        Image(systemName: "chevron.down").foregroundColor(Sky.muted).rotationEffect(.degrees(open == item.id ? 180 : 0))
                    }
                    Text(item.summary).font(.system(size: 13)).foregroundColor(Sky.inkSoft).multilineTextAlignment(.leading)
                    if open == item.id {
                        ForEach(item.details, id: \.self) { d in
                            Text(d).font(.system(size: 14)).foregroundColor(Sky.ink).multilineTextAlignment(.leading)
                        }
                        if let e = item.evidences, !e.isEmpty {
                            VStack(alignment: .leading, spacing: 4) {
                                Text(L("ilmihal_evidence")).font(.system(size: 12, weight: .semibold)).foregroundColor(Sky.teal)
                                Text(e).font(.system(size: 13)).italic().foregroundColor(Sky.inkSoft).multilineTextAlignment(.leading)
                            }
                            .padding(12).frame(maxWidth: .infinity, alignment: .leading)
                            .background(RoundedRectangle(cornerRadius: 14).fill(Sky.tealBg))
                        }
                    }
                }
            }
        }
    }
}

extension Array {
    subscript(safe i: Int) -> Element? { indices.contains(i) ? self[i] : nil }
}

// MARK: - Justified text

/// Amiri as a UIKit font (the PostScript name first, then the family), for text that UIKit lays out.
func amiriUIFont(_ size: CGFloat) -> UIFont {
    if let f = UIFont(name: "Amiri-Regular", size: size) ?? UIFont(name: "Amiri", size: size) { return f }
    if let name = UIFont.fontNames(forFamilyName: "Amiri").first, let f = UIFont(name: name, size: size) { return f }
    return .systemFont(ofSize: size)
}

/// Text justified on both sides (SwiftUI's Text cannot do this), right to left for Arabic.
struct JustifiedText: UIViewRepresentable {
    let text: String
    let font: UIFont
    let color: Color
    var rtl = false
    var lineSpacing: CGFloat = 4

    func makeUIView(context: Context) -> UILabel {
        let l = UILabel()
        l.numberOfLines = 0
        l.lineBreakMode = .byWordWrapping
        l.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        l.setContentHuggingPriority(.defaultLow, for: .horizontal)
        return l
    }

    func updateUIView(_ l: UILabel, context: Context) {
        l.attributedText = attributed
        l.semanticContentAttribute = rtl ? .forceRightToLeft : .forceLeftToRight
    }

    private var attributed: NSAttributedString {
        let p = NSMutableParagraphStyle()
        p.alignment = .justified
        p.baseWritingDirection = rtl ? .rightToLeft : .leftToRight
        p.lineSpacing = lineSpacing
        return NSAttributedString(string: text, attributes: [.font: font, .foregroundColor: UIColor(color), .paragraphStyle: p])
    }

    func sizeThatFits(_ proposal: ProposedViewSize, uiView: UILabel, context: Context) -> CGSize? {
        var w = UIScreen.main.bounds.width - 64
        if let pw = proposal.width, pw.isFinite, pw > 0 { w = pw }
        let h = attributed.boundingRect(with: CGSize(width: w, height: .greatestFiniteMagnitude),
                                        options: [.usesLineFragmentOrigin, .usesFontLeading], context: nil).height
        return CGSize(width: w, height: ceil(h) + 2)
    }
}
