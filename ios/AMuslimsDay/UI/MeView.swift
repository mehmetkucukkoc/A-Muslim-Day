import SwiftUI
import UniformTypeIdentifiers

func methodName(_ m: CalcMethod) -> String { L(m.labelKey) }
var autoBackupLine: String {
    let i = AutoBackup.interval
    guard i != .off, let l = AutoBackup.last else { return L(i.title) }
    let f = DateFormatter(); f.dateStyle = .short; f.timeStyle = .short; f.locale = Lang.shared.effective.locale
    return L(i.title) + " · " + L("ab_last", f.string(from: l))
}

func calendarName(_ c: CalendarType) -> String { L(c == .hijri ? "calendar_hijri" : "calendar_gregorian") }

func madhhabName(_ m: Madhhab) -> String {
    switch m { case .hanafi: return L("madhhab_hanafi"); case .shafii: return L("madhhab_shafii"); case .maliki: return L("madhhab_maliki"); case .hanbali: return L("madhhab_hanbali") }
}
func genderName(_ g: Gender) -> String {
    switch g { case .male: return L("gender_male"); case .female: return L("gender_female"); case .unspecified: return L("gender_unspecified") }
}
func densityTitle(_ d: Density) -> String {
    switch d { case .essential: return L("density_essential_t"); case .standard: return L("density_standard_t"); case .complete: return L("density_complete_t") }
}
func densityDetail(_ d: Density) -> String {
    switch d { case .essential: return L("density_essential_d"); case .standard: return L("density_standard_d"); case .complete: return L("density_complete_d") }
}

struct SheetOption: Identifiable {
    let id = UUID()
    let title: String
    var detail: String? = nil
    var icon: String? = nil
    var scale: CGFloat = 1
}

/// A bottom sheet with one choice per row (the Android ChoiceSheet).
struct ChoiceSheet: View {
    let title: String
    let subtitle: String?
    let options: [SheetOption]
    let selected: Int
    let onSelect: (Int) -> Void
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 8) {
                    if let s = subtitle { Text(s).font(.system(size: 13)).foregroundColor(Sky.muted).padding(.bottom, 4) }
                    ForEach(options.indices, id: \.self) { i in
                        let o = options[i]
                        Button { onSelect(i); dismiss() } label: {
                            HStack(spacing: 12) {
                                if let ic = o.icon { Image(systemName: ic).foregroundColor(Sky.inkSoft).frame(width: 24) }
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(o.title).font(.system(size: 15 * o.scale, weight: i == selected ? .semibold : .regular)).foregroundColor(Sky.ink)
                                    if let d = o.detail { Text(d).font(.system(size: 12)).foregroundColor(Sky.muted).multilineTextAlignment(.leading) }
                                }
                                Spacer()
                                if i == selected { Image(systemName: "checkmark.circle.fill").foregroundColor(Sky.teal) }
                            }
                            .padding(14)
                            .background(RoundedRectangle(cornerRadius: 14).fill(i == selected ? Sky.tealBg : Sky.card))
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(16)
            }
            .background(Sky.ground)
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
        }
        .presentationDetents([.medium, .large])
    }
}

struct MeView: View {
    @EnvironmentObject var model: TodayModel
    @EnvironmentObject var router: Router
    @EnvironmentObject var lang: Lang
    @EnvironmentObject var theme: ThemeSettings
    @State private var sheet: MeSheet?
    @State private var showTune = false
    @State private var showSources = false
    @State private var exporting = false
    @State private var importing = false
    @State private var restoreURL: URL?
    @State private var message: String?
    @State private var notifOK = true

    enum MeSheet: String, Identifiable { case method, madhhab, gender, density, language, theme, textSize, calendar, autoBackup; var id: String { rawValue } }

    var body: some View {
        let p = model.profile
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                Text(L("me_title")).font(.system(size: 30, weight: .bold)).foregroundColor(Sky.ink)
                    .padding(.leading, 24).padding(.top, 16).padding(.bottom, 12)
                PromiseCard(onOpen: { router.openTool = .promise }, onSupport: Donations.shared.available ? { router.openTool = .support } : nil)

                VStack(spacing: 0) {
                    NavRow(title: L("set_location"), value: model.locating ? L("locating") : (p.place?.name ?? "—")) { model.requestLocation() }
                    RowDivider()
                    NavRow(title: L("set_method"), value: methodName(p.method)) { sheet = .method }
                    RowDivider()
                    let diyanet = p.place != nil && PrayerTimesRepository.shared.diyanet.applies(to: p)
                    let source = diyanet
                        ? (PrayerTimesRepository.shared.diyanet.districtLabel(p.place!).map { L("set_times_source_diyanet", $0) } ?? L("set_times_source_diyanet_pending"))
                        : L("set_times_source_calc")
                    InfoRow(title: L("set_times_source"), value: source)
                    RowDivider()
                    NavRow(title: L("set_fine_tune"), value: L(PrayerOffsets.any ? "set_fine_tune_some" : "set_fine_tune_d")) { showTune = true }
                    RowDivider()
                    NavRow(title: L("set_madhhab"), value: madhhabName(p.madhhab)) { sheet = .madhhab }
                    RowDivider()
                    NavRow(title: L("set_gender"), value: genderName(p.gender)) { sheet = .gender }
                    RowDivider()
                    NavRow(title: L("set_density"), value: densityTitle(p.density)) { sheet = .density }
                    RowDivider()
                    HStack {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(L("set_hijri_adjust")).font(.system(size: 15)).foregroundColor(Sky.ink)
                            Text(L("days_fmt", p.hijriAdjust)).font(.system(size: 13)).foregroundColor(Sky.muted)
                        }
                        Spacer()
                        Stepper("", value: Binding(get: { p.hijriAdjust }, set: { v in var q = p; q.hijriAdjust = v; model.saveProfile(q) }), in: -2...2)
                            .labelsHidden()
                    }
                    .padding(16)
                    RowDivider()
                    NavRow(title: L("set_calendar"), value: calendarName(p.calendar)) { sheet = .calendar }
                }
                .settingsGroup()

                NotifTypeRows().settingsGroup()

                VStack(spacing: 0) {
                    NavRow(title: L("set_language"), value: lang.stored == .system ? L("lang_system") : lang.stored.nativeName) { sheet = .language }
                    RowDivider()
                    NavRow(title: L("set_theme"), value: themeName(theme.mode)) { sheet = .theme }
                    RowDivider()
                    NavRow(title: L("set_text_size"), value: textSizeName(theme.textSize)) { sheet = .textSize }
                }
                .settingsGroup()

                VStack(spacing: 0) {
                    NavRow(title: L("set_backup"), value: L("set_backup_d")) { exporting = true }
                    RowDivider()
                    NavRow(title: L("set_restore"), value: L("set_restore_d")) { importing = true }
                    RowDivider()
                    NavRow(title: L("ab_title"), value: autoBackupLine) { sheet = .autoBackup }
                }
                .settingsGroup()

                VStack(spacing: 0) {
                    ToggleRow(title: L("set_traveling"), detail: L("set_traveling_d"), isOn: p.traveling) { v in var q = p; q.traveling = v; model.saveProfile(q) }
                    if p.gender != .male {
                        RowDivider()
                        ToggleRow(title: L("set_excused"), detail: L("set_excused_d"), isOn: p.excused) { v in var q = p; q.excused = v; model.saveProfile(q) }
                    }
                }
                .settingsGroup()

                // On iPhone only the notification permission matters for reliable reminders.
                VStack(spacing: 0) {
                    HStack(alignment: .top, spacing: 12) {
                        Image(systemName: notifOK ? "checkmark.circle.fill" : "exclamationmark.triangle.fill")
                            .foregroundColor(notifOK ? Sky.teal : Sky.amber)
                        VStack(alignment: .leading, spacing: 4) {
                            Text(L("rel_notifications")).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink)
                            Text(L(notifOK ? "rel_notifications_ok" : "rel_notifications_off")).font(.system(size: 13)).foregroundColor(Sky.muted)
                            if !notifOK {
                                Button(L("set_notifications")) {
                                    if let url = URL(string: UIApplication.openSettingsURLString) { UIApplication.shared.open(url) }
                                }
                                .font(.system(size: 13, weight: .semibold)).foregroundColor(Sky.amber)
                            }
                        }
                        Spacer()
                    }
                    .padding(16)
                }
                .settingsGroup()

                VStack(spacing: 0) {
                    NavRow(title: L("set_tour"), value: L("set_tour_d")) { TourStore.shared.startAgain() }
                    RowDivider()
                    NavRow(title: L("src_title"), value: L("src_row_d")) { showSources = true }
                }
                .settingsGroup()
                Spacer().frame(height: 32)
            }
        }
        .background(Sky.ground)
        .task { notifOK = await Notifier.isAuthorized() }
        .sheet(item: $sheet) { s in sheetView(s, p) }
        .sheet(isPresented: $showTune, onDismiss: { model.saveProfile(model.profile) }) { FineTuneSheet() }
        .sheet(isPresented: $showSources) { SourcesSheet().presentationDetents([.large]) }
        .fileExporter(isPresented: $exporting, document: BackupDocument(data: Backup.export()), contentType: .json,
                      defaultFilename: Backup.fileName()) { result in
            message = (try? result.get()) != nil ? L("backup_done") : L("backup_failed")
        }
        .fileImporter(isPresented: $importing, allowedContentTypes: [.json]) { result in
            restoreURL = try? result.get()
        }
        .alert(L("restore_confirm_title"), isPresented: Binding(get: { restoreURL != nil }, set: { if !$0 { restoreURL = nil } })) {
            Button(L("restore_yes"), role: .destructive) {
                if let u = restoreURL, Backup.restore(from: u) {
                    model.reload()
                    Task { await model.refreshTimes() }
                    message = L("backup_done")
                } else { message = L("restore_failed") }
                restoreURL = nil
            }
            Button(L("kit_cancel"), role: .cancel) { restoreURL = nil }
        } message: { Text(L("restore_confirm_body")) }
        .alert(message ?? "", isPresented: Binding(get: { message != nil }, set: { if !$0 { message = nil } })) {
            Button("OK") { message = nil }
        }
    }

    @ViewBuilder
    private func sheetView(_ s: MeSheet, _ p: Profile) -> some View {
        switch s {
        case .method:
            ChoiceSheet(title: L("set_method"), subtitle: L("ob_method_note"), options: CalcMethod.allCases.map { SheetOption(title: methodName($0)) },
                        selected: CalcMethod.allCases.firstIndex(of: p.method) ?? 0) { i in var q = p; q.method = CalcMethod.allCases[i]; model.saveProfile(q, userChoseRules: true) }
        case .calendar:
            ChoiceSheet(title: L("set_calendar"), subtitle: L("set_calendar_d"),
                        options: CalendarType.allCases.map { SheetOption(title: calendarName($0), detail: L($0 == .hijri ? "calendar_hijri_d" : "calendar_gregorian_d")) },
                        selected: CalendarType.allCases.firstIndex(of: p.calendar) ?? 0) { i in var q = p; q.calendar = CalendarType.allCases[i]; model.saveProfile(q) }
        case .autoBackup:
            ChoiceSheet(title: L("ab_title"), subtitle: L("ab_subtitle"),
                        options: AutoBackup.Interval.allCases.map { SheetOption(title: L($0.title)) },
                        selected: AutoBackup.Interval.allCases.firstIndex(of: AutoBackup.interval) ?? 0) { i in
                AutoBackup.interval = AutoBackup.Interval.allCases[i]
                AutoBackup.runIfDue()
            }
        case .madhhab:
            ChoiceSheet(title: L("set_madhhab"), subtitle: L("set_madhhab_d"),
                        options: Madhhab.allCases.map { SheetOption(title: madhhabName($0), detail: L($0 == .hanafi ? "madhhab_hanafi_d" : "madhhab_others_d")) },
                        selected: Madhhab.allCases.firstIndex(of: p.madhhab) ?? 0) { i in var q = p; q.madhhab = Madhhab.allCases[i]; model.saveProfile(q, userChoseRules: true) }
        case .gender:
            ChoiceSheet(title: L("set_gender"), subtitle: L("set_gender_d"),
                        options: [SheetOption(title: genderName(.male), detail: L("gender_male_d"), icon: "figure.stand"),
                                  SheetOption(title: genderName(.female), detail: L("gender_female_d"), icon: "figure.stand.dress"),
                                  SheetOption(title: genderName(.unspecified), detail: L("gender_unspecified_d"), icon: "person")],
                        selected: Gender.allCases.firstIndex(of: p.gender) ?? 2) { i in var q = p; q.gender = Gender.allCases[i]; model.saveProfile(q) }
        case .density:
            ChoiceSheet(title: L("set_density"), subtitle: L("set_density_d"),
                        options: [SheetOption(title: densityTitle(.essential), detail: densityDetail(.essential), icon: "bell"),
                                  SheetOption(title: densityTitle(.standard), detail: densityDetail(.standard), icon: "bell.fill"),
                                  SheetOption(title: densityTitle(.complete), detail: densityDetail(.complete), icon: "bell.badge.fill")],
                        selected: Density.allCases.firstIndex(of: p.density) ?? 1) { i in var q = p; q.density = Density.allCases[i]; model.saveProfile(q) }
        case .language:
            ChoiceSheet(title: L("set_language"), subtitle: nil,
                        options: AppLanguage.allCases.map { SheetOption(title: $0 == .system ? L("lang_system") : $0.nativeName) },
                        selected: AppLanguage.allCases.firstIndex(of: lang.stored) ?? 0) { i in
                lang.set(AppLanguage.allCases[i])
                model.reload()
                Task { await Notifier.rescheduleAll() }
            }
        case .theme:
            ChoiceSheet(title: L("set_theme"), subtitle: nil,
                        options: [SheetOption(title: themeName(.system), icon: "circle.lefthalf.filled"), SheetOption(title: themeName(.light), icon: "sun.max"),
                                  SheetOption(title: themeName(.dark), icon: "moon")],
                        selected: ThemeMode.allCases.firstIndex(of: theme.mode) ?? 0) { i in theme.mode = ThemeMode.allCases[i] }
        case .textSize:
            ChoiceSheet(title: L("set_text_size"), subtitle: nil,
                        options: TextSize.allCases.map { SheetOption(title: textSizeName($0), scale: $0.scale) },
                        selected: TextSize.allCases.firstIndex(of: theme.textSize) ?? 1) { i in theme.textSize = TextSize.allCases[i] }
        }
    }
}

func themeName(_ m: ThemeMode) -> String {
    switch m { case .system: return L("theme_system"); case .light: return L("theme_light"); case .dark: return L("theme_dark") }
}
func textSizeName(_ t: TextSize) -> String {
    switch t { case .small: return L("ts_small"); case .normal: return L("ts_normal"); case .large: return L("ts_large"); case .xlarge: return L("ts_xlarge") }
}

extension View {
    func settingsGroup() -> some View {
        VStack(spacing: 0) { self }
            .background(RoundedRectangle(cornerRadius: 16).fill(Sky.card))
            .padding(.horizontal, 16).padding(.vertical, 8)
    }
}

struct RowDivider: View { var body: some View { Divider().padding(.leading, 16) } }

struct NavRow: View {
    let title: String
    let value: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(.system(size: 15)).foregroundColor(Sky.ink)
                    Text(value).font(.system(size: 13)).foregroundColor(Sky.muted).multilineTextAlignment(.leading)
                }
                Spacer()
                Image(systemName: "chevron.forward").foregroundColor(Sky.muted)
            }
            .padding(16).contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}

struct InfoRow: View {
    let title: String
    let value: String
    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(title).font(.system(size: 15)).foregroundColor(Sky.ink)
            Text(value).font(.system(size: 13)).foregroundColor(Sky.muted)
        }
        .frame(maxWidth: .infinity, alignment: .leading).padding(16)
    }
}

struct ToggleRow: View {
    let title: String
    let detail: String
    let isOn: Bool
    let onChange: (Bool) -> Void
    var body: some View {
        Toggle(isOn: Binding(get: { isOn }, set: onChange)) {
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.system(size: 15)).foregroundColor(Sky.ink)
                Text(detail).font(.system(size: 13)).foregroundColor(Sky.muted)
            }
        }
        .tint(Sky.ink)
        .padding(16)
    }
}

struct PromiseCard: View {
    let onOpen: () -> Void
    let onSupport: (() -> Void)?
    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Button(action: onOpen) {
                VStack(alignment: .leading, spacing: 10) {
                    Text(L("promise_card_title")).font(.system(size: 17, weight: .semibold)).foregroundColor(.white)
                    HStack(spacing: 8) {
                        PromisePill(icon: "nosign", text: L("promise_point_no_ads"))
                        PromisePill(icon: "hand.raised", text: L("promise_point_no_subs"))
                    }
                    HStack(spacing: 8) {
                        PromisePill(icon: "person.crop.circle.badge.xmark", text: L("promise_point_no_account"))
                        PromisePill(icon: "eye.slash", text: L("promise_point_no_tracking"))
                    }
                    HStack {
                        Text(L("promise_card_more")).font(.system(size: 13, weight: .semibold)).foregroundColor(Sky.sun)
                        Spacer()
                        Image(systemName: "chevron.forward").foregroundColor(Sky.sun)
                    }
                }
            }
            .buttonStyle(.plain)
            if let s = onSupport {
                Button(action: s) {
                    HStack(spacing: 8) {
                        Image(systemName: "hands.and.sparkles")
                        Text(L("promise_support_button")).font(.system(size: 14, weight: .semibold))
                    }
                    .foregroundColor(Color(hex: 0x1C2A5C))
                    .frame(maxWidth: .infinity).padding(.vertical, 11)
                    .background(Capsule().fill(Sky.sun))
                }
            }
        }
        .padding(16)
        .background(headerGradient)
        .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
        .padding(.horizontal, 16).padding(.vertical, 4)
    }
}

struct PromisePill: View {
    let icon: String
    let text: String
    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: icon).foregroundColor(Sky.sun).font(.system(size: 15))
            Text(text).font(.system(size: 13)).foregroundColor(.white).lineLimit(2).multilineTextAlignment(.leading)
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 10).padding(.vertical, 8)
        .frame(maxWidth: .infinity)
        .background(RoundedRectangle(cornerRadius: 12).fill(Color.white.opacity(0.1)))
    }
}

struct FineTuneSheet: View {
    @State private var version = 0
    @Environment(\.dismiss) private var dismiss
    private let shortNames: [Prayer: String] = [.fajr: "pt_s_fajr", .sunrise: "pt_s_sunrise", .dhuhr: "pt_s_dhuhr", .asr: "pt_s_asr", .maghrib: "pt_s_maghrib", .isha: "pt_s_isha"]

    var body: some View {
        let _ = version
        NavigationStack {
            List {
                Section(footer: Text(L("set_fine_tune_d"))) {
                    ForEach(Prayer.allCases, id: \.self) { p in
                        let v = PrayerOffsets.get(p)
                        HStack {
                            Text(L(shortNames[p] ?? "")).foregroundColor(Sky.ink)
                            Spacer()
                            Text(v == 0 ? "0" : L("minutes_signed_fmt", v)).font(.system(size: 15, weight: .semibold))
                                .foregroundColor(v == 0 ? Sky.muted : Sky.ink).frame(width: 70)
                            Stepper("", value: Binding(get: { v }, set: { PrayerOffsets.set(p, $0); version += 1 }),
                                    in: -PrayerOffsets.limit...PrayerOffsets.limit).labelsHidden()
                        }
                    }
                }
            }
            .navigationTitle(L("set_fine_tune"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) { Button(L("fine_tune_reset")) { PrayerOffsets.reset(); version += 1 } }
                ToolbarItem(placement: .confirmationAction) { Button(L("fine_tune_done")) { dismiss() } }
            }
        }
    }
}

struct SourcesSheet: View {
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 10) {
                    SourceBlock(title: L("src_audio_t"),
                                text: L("src_audio_d") + "\n\n" + L("src_reciters") + ": " + Qari.allCases.map(\.displayName).joined(separator: " · "),
                                link: "https://everyayah.com")
                    SourceBlock(title: L("src_text_t"),
                                text: L("src_text_d") + "\n\nTanzil Quran Text (Uthmani). Copyright © 2007–2021 Tanzil Project. License: Creative Commons Attribution 3.0.",
                                link: "https://tanzil.net")
                    SourceBlock(title: L("src_meal_t"), text: L("src_meal_d"), link: "https://alquran.cloud")
                    ThanksBlock()
                    Text(L("src_rights")).font(.system(size: 12)).foregroundColor(Sky.muted)
                }
                .padding(20)
            }
            .background(Sky.ground)
            .navigationTitle(L("src_title"))
            .navigationBarTitleDisplayMode(.inline)
        }
    }
}

/// The thank-you part of "Sources and thanks": a soft gold card with a heart.
struct ThanksBlock: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack(spacing: 8) {
                Image(systemName: "heart").foregroundColor(Sky.amber).font(.system(size: 15))
                Text(L("src_thanks_t")).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.amberInk)
            }
            Text(L("src_thanks_d")).font(.system(size: 13)).foregroundColor(Sky.amberInk)
        }
        .padding(16).frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 18).fill(Sky.amberBg))
    }
}

struct SourceBlock: View {
    let title: String
    let text: String
    let link: String
    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title).font(.system(size: 15, weight: .semibold)).foregroundColor(Sky.ink)
            Text(text).font(.system(size: 13)).foregroundColor(Sky.inkSoft)
            if let u = URL(string: link) {
                Link(L("src_visit") + ": " + (u.host ?? link) + " ↗", destination: u).font(.system(size: 13, weight: .semibold)).foregroundColor(Sky.amber)
            }
        }
        .padding(16).frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 18).fill(Sky.card))
    }
}

// MARK: - Backup

/// Backup without an account: every setting and record of the app in one file the user keeps.
enum Backup {
    private static let prefixes = ["core_"]
    static func fileName() -> String { "muslims-day-backup-\(LocalDay.today).json" }

    static func export() -> Data {
        var out: [String: Any] = ["_marker": "muslims-day-backup", "_version": 1]
        for (k, v) in UserDefaults.standard.dictionaryRepresentation() where prefixes.contains(where: { k.hasPrefix($0) }) {
            if let d = v as? Data { out[k] = ["_data": d.base64EncodedString()] }
            else if JSONSerialization.isValidJSONObject([v]) { out[k] = v }
        }
        return (try? JSONSerialization.data(withJSONObject: out, options: [.prettyPrinted, .sortedKeys])) ?? Data()
    }

    static func restore(from url: URL) -> Bool {
        let access = url.startAccessingSecurityScopedResource()
        defer { if access { url.stopAccessingSecurityScopedResource() } }
        guard let data = try? Data(contentsOf: url),
              let obj = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              obj["_marker"] as? String == "muslims-day-backup" else { return false }
        let d = UserDefaults.standard
        for k in d.dictionaryRepresentation().keys where prefixes.contains(where: { k.hasPrefix($0) }) { d.removeObject(forKey: k) }
        for (k, v) in obj where !k.hasPrefix("_") {
            if let m = v as? [String: String], let b64 = m["_data"], let raw = Data(base64Encoded: b64) { d.set(raw, forKey: k) }
            else { d.set(v, forKey: k) }
        }
        return true
    }
}

struct BackupDocument: FileDocument {
    static var readableContentTypes: [UTType] { [.json] }
    let data: Data
    init(data: Data) { self.data = data }
    init(configuration: ReadConfiguration) throws { data = configuration.file.regularFileContents ?? Data() }
    func fileWrapper(configuration: WriteConfiguration) throws -> FileWrapper { FileWrapper(regularFileWithContents: data) }
}
