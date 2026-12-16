import SwiftUI

func countdown(_ from: Date, _ to: Date) -> String {
    let mins = max(0, Int(to.timeIntervalSince(from) / 60))
    return mins >= 60 ? L("countdown_h_m", mins / 60, mins % 60) : L("countdown_m", mins)
}

func skyPhase(_ now: Date, _ t: DayTimes) -> SkyPhase {
    if now < t.at(.fajr) || now >= t.at(.isha) { return .night }
    if now < t.at(.sunrise).adding(minutes: 30) { return .dawn }
    if now < t.at(.asr) { return .day }
    if now < t.at(.maghrib).adding(minutes: -20) { return .afternoon }
    return .dusk
}

/// The parts of the day the Today list is grouped into.
enum DaySection: Int, CaseIterable {
    case night, morning, forenoon, noon, afternoon, evening, isha
    var titleKey: String {
        switch self {
        case .night: return "sec_night"
        case .morning: return "sec_morning"
        case .forenoon: return "sec_forenoon"
        case .noon: return "sec_noon"
        case .afternoon: return "sec_afternoon"
        case .evening: return "sec_evening"
        case .isha: return "sec_isha"
        }
    }
}

func sectionOf(_ t: Date, _ d: DayTimes) -> DaySection {
    if t < d.at(.fajr) { return .night }
    if t < d.at(.sunrise).adding(minutes: 30) { return .morning }
    if t < d.at(.dhuhr) { return .forenoon }
    if t < d.at(.asr) { return .noon }
    if t < d.at(.maghrib) { return .afternoon }
    if t < d.at(.isha) { return .evening }
    return .isha
}

/// Sections the user opened or closed by hand stay that way for the rest of the day.
@MainActor
final class SectionMemory: ObservableObject {
    static let shared = SectionMemory()
    private var day: LocalDay?
    @Published var open: [DaySection: Bool] = [:]
    func forDay(_ d: LocalDay) { if day != d { open = [:]; day = d } }
}

struct TodayView: View {
    @EnvironmentObject var model: TodayModel
    @EnvironmentObject var router: Router
    @ObservedObject private var sections = SectionMemory.shared
    @State private var showNudge = false
    @State private var calendarOpen = true

    private var dark: Bool { model.mode == .ramadan || model.mode == .lastTenNights }
    private var ink: Color { dark ? Color(hex: 0xEAF0FF) : Sky.ink }
    private var muted: Color { dark ? Color(hex: 0xA9B6DA) : Sky.muted }

    var body: some View {
        Group {
            if model.profile.place == nil || model.today == nil || model.tomorrow == nil {
                LocationPrompt(locating: model.locating) { model.requestLocation() }
            } else {
                content(model.today!, model.tomorrow!)
            }
        }
        .onAppear {
            showNudge = DonationNudge.shouldShow() && Donations.shared.available
        }
    }

    @ViewBuilder
    private func content(_ today: DayTimes, _ tomorrow: DayTimes) -> some View {
        let now = model.now
        let (period, periodEnd) = DayPlanner.currentPeriod(now, today, tomorrow)
        let (next, nextAt) = DayPlanner.nextPrayer(now, today, tomorrow)
        let currentId = period?.rawValue.lowercased()
        let current = model.reminders.first { $0.ruleId == currentId && $0.kind == .prayer }
        // The list grows through the day: an act appears once the prayer time it belongs to has begun
        // (Tahajjud, then Fajr up to Dhuhr, then Dhuhr up to Asr, and so on), and stays there so a missed
        // act can still be ticked later. Time-window warnings disappear once their moment has passed;
        // kerahat is shown in its own card instead of on the list.
        let tahajjudStart = model.reminders.first { $0.ruleId == "tahajjud" }?.time
        let wholeDay = model.reminders.filter {
            !$0.ruleId.hasPrefix("kerahat_") && ($0.kind != .warning || $0.time > now) &&
                periodGate($0.time, today, tahajjudStart) <= now
        }
        let kerahat = Kerahat.current(now, today)
        let gregorian = model.profile.calendar == .gregorian
        let nowSection = sectionOf(now, today)
        let groups = Dictionary(grouping: wholeDay) { sectionOf($0.time, today) }
        let title = model.fastingToday && period == .isha && now < today.at(.fajr) ? L("r_suhoor") : prayerName(period)

        ScrollView {
            LazyVStack(alignment: .leading, spacing: 0) {
                SkyHeader(title: title, subtitle: L("next_in", prayerName(next), countdown(now, nextAt)), today: today)
                if !today.fromNetwork {
                    Text(L("offline_times")).font(.system(size: 12)).foregroundColor(muted)
                        .padding(.leading, 24).padding(.top, 10)
                }
                if let k = kerahat {
                    KerahatCard(window: k, now: now, dark: dark)
                }
                if let c = current {
                    NowCard(reminder: c, periodEnd: periodEnd, done: model.done.contains(c.id), dark: dark) { model.toggleDone(c) }
                }
                Text(L("coming_up").uppercased())
                    .font(.system(size: 12, weight: .semibold)).tracking(0.8).foregroundColor(muted)
                    .padding(.leading, 24).padding(.top, 20).padding(.bottom, 4)
                    .tourTarget("list")
                if wholeDay.isEmpty {
                    Text(L("nothing_left")).foregroundColor(muted).padding(.horizontal, 24).padding(.vertical, 12)
                }
                ForEach(DaySection.allCases, id: \.self) { sec in
                    if let list = groups[sec] {
                        let countable = list.filter(\.isTickable)
                        let doneN = countable.filter { model.done.contains($0.id) }.count
                        let isPast = sec.rawValue < nowSection.rawValue
                        let pending = isPast ? countable.count - doneN : 0
                        let open = sections.open[sec] ?? !(isPast && pending == 0)
                        SectionHeader(title: L(sec.titleKey), isNow: sec == nowSection, done: doneN, total: countable.count,
                                      pending: pending, open: open, dark: dark) {
                            sections.open[sec] = !open
                        }
                        if open {
                            ForEach(list) { r in
                                ReminderRow(
                                    reminder: r,
                                    done: model.done.contains(r.id),
                                    planned: r.fastDate.map { model.profile.plannedFasts.contains($0.description) } ?? false,
                                    past: r.time < now && model.done.contains(r.id),
                                    dark: dark,
                                    onToggle: { model.toggleDone(r) },
                                    onPlanFast: { if let d = r.fastDate { model.planFast(d) } },
                                    onOpen: (r.kind == .dhikr || r.kind == .quran) ? { router.openFromToday(r) } : nil
                                )
                            }
                        }
                    }
                }
                ContinueReadingCard(dark: dark)
                VStack(spacing: 0) {
                    if calendarOpen {
                        CalendarView(hijriAdjust: model.profile.hijriAdjust, plannedFasts: model.profile.plannedFasts, embedded: true, gregorian: gregorian)
                        Button(L("cal_hide_month")) { calendarOpen = false }
                            .foregroundColor(dark ? Color(hex: 0xC9D6FF) : Sky.inkSoft)
                            .frame(maxWidth: .infinity).padding(.vertical, 8)
                    } else {
                        CalendarStrip(hijriAdjust: model.profile.hijriAdjust, plannedFasts: model.profile.plannedFasts, gregorian: gregorian) { calendarOpen = true }
                    }
                }
                .tourTarget("calendar")
                if DonationNudge.mayAsk() && Donations.shared.available {
                    SupportStrip(dark: dark) { router.openTool = .support }
                }
                if showNudge {
                    DonationNudgeCard(dark: dark,
                        onSupport: { DonationNudge.later(); showNudge = false; router.openTool = .support },
                        onLater: { DonationNudge.later(); showNudge = false },
                        onNever: { DonationNudge.never(); showNudge = false })
                }
                Spacer().frame(height: 24)
            }
        }
        .background((dark ? Sky.night : Sky.ground).ignoresSafeArea())
        .ignoresSafeArea(edges: .top)
        .onAppear { sections.forDay(model.date) }
    }
}

// MARK: - Header and dial

struct DialMark { let label: String; let time: Date }

private let dialPrayers: [(String, String)] = [
    ("tahajjud", "dial_tahajjud"), ("fajr", "pt_s_fajr"), ("ishraq", "dial_ishraq"), ("duha", "dial_duha"),
    ("dhuhr", "pt_s_dhuhr"), ("asr", "pt_s_asr"), ("maghrib", "pt_s_maghrib"), ("awwabin", "dial_awwabin"),
    ("isha", "pt_s_isha"), ("witr", "dial_witr")
]

struct SkyHeader: View {
    @EnvironmentObject var model: TodayModel
    @EnvironmentObject var router: Router
    let title: String
    let subtitle: String
    let today: DayTimes

    private var marks: [DialMark] {
        dialPrayers.compactMap { id, key in
            model.reminders.first { $0.ruleId == id }.map { DialMark(label: L(key), time: $0.time) }
        }.sorted { $0.time < $1.time }
    }

    var body: some View {
        let colors = skyColors(skyPhase(model.now, today), model.mode)
        ZStack(alignment: .top) {
            LinearGradient(colors: colors, startPoint: .top, endPoint: .bottom)
            SkyDial(now: model.now, today: today, marks: marks)
            VStack(spacing: 0) {
                HStack(alignment: .top) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(dateLine).font(.system(size: 13, weight: .medium)).foregroundColor(.white.opacity(0.8))
                    }
                    Spacer(minLength: 8)
                    VStack(alignment: .trailing, spacing: 8) {
                        HeaderPill(icon: "mappin.and.ellipse", text: model.profile.place?.name ?? "") { model.requestLocation() }
                            .accessibilityLabel(L("change_location"))
                        HeaderPill(icon: "safari", text: L("qibla")) { router.showQibla = true }
                    }
                }
                .padding(.horizontal, 24).padding(.top, 56)
                Spacer()
                // The current prayer time and what is left of it sit in the empty space inside the arc,
                // so they never cover the prayer names drawn along it.
                VStack(spacing: 2) {
                    Text(title).font(.system(size: 34, weight: .bold)).foregroundColor(.white)
                        .lineLimit(1).minimumScaleFactor(0.55)
                    Text(subtitle).font(.system(size: 14, weight: .semibold)).foregroundColor(Sky.sunText)
                        .lineLimit(1).minimumScaleFactor(0.7)
                }
                .frame(maxWidth: 210)
                .padding(.bottom, 22)
                if model.hijri != nil {
                    Text(modeLabel).font(.system(size: 12, weight: .semibold)).foregroundColor(.white)
                        .padding(.bottom, 14)
                }
            }
        }
        .frame(height: 340 + 44)
        .clipped()
        .tourTarget("dial")
    }

    private var dateLine: String {
        let f = DateFormatter()
        f.locale = Lang.shared.effective.locale
        f.setLocalizedDateFormatFromTemplate("EEEEdMMMM")
        return f.string(from: model.now)
    }

    private var modeLabel: String {
        guard let h = model.hijri else { return "" }
        let dateText = "\(h.day) \(hijriMonthName(h.month)) \(h.year)"
        switch model.mode {
        case .ramadan: return L("mode_ramadan", h.day)
        case .lastTenNights: return L("mode_last_ten", h.day)
        case .eidAlFitr: return L("mode_eid_fitr")
        case .dhulHijjahTen: return L("mode_dhul_hijjah")
        case .arafah: return L("mode_arafah")
        case .eidAlAdha: return L("mode_eid_adha")
        case .ashura: return L("mode_ashura")
        case .sacredMonths: return L("mode_sacred", dateText)
        case .normal: return SacredCalendar.isWhiteDay(h) ? L("mode_white_day", h.day - 12, dateText) : L("mode_normal", dateText)
        }
    }
}

struct HeaderPill: View {
    let icon: String
    let text: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack(spacing: 6) {
                Image(systemName: icon).font(.system(size: 13))
                Text(text).font(.system(size: 13)).lineLimit(1).minimumScaleFactor(0.7)
            }
            .foregroundColor(.white)
            .padding(.horizontal, 12).padding(.vertical, 8)
            .frame(maxWidth: 160)
            .background(Capsule().fill(Color.white.opacity(0.12)))
            .overlay(Capsule().stroke(Color.white.opacity(0.35)))
        }
    }
}

/// The worship day as an arc from tahajjud to witr: each prayer a dot with its name, and a glowing,
/// breathing ring for the present moment.
struct SkyDial: View {
    let now: Date
    let today: DayTimes
    let marks: [DialMark]
    @State private var pulse = false

    var body: some View {
        GeometryReader { geo in
            let size = geo.size
            let horizonY = size.height * (334.0 / 384.0)
            let r = size.width * (138.0 / 390.0)
            let cx = size.width / 2
            let times = marks.map(\.time)
            let f = frac(now, times)
            let isDay = now >= today.at(.sunrise) && now < today.at(.maghrib)
            let glow = isDay ? Sky.sun : Sky.moon

            ZStack {
                Path { p in p.addArc(center: CGPoint(x: cx, y: horizonY), radius: r, startAngle: .degrees(180), endAngle: .degrees(360), clockwise: false) }
                    .stroke(Color.white.opacity(0.28), style: StrokeStyle(lineWidth: 1.5, lineCap: .round))
                Path { p in p.addArc(center: CGPoint(x: cx, y: horizonY), radius: r, startAngle: .degrees(180), endAngle: .degrees(180 + 180 * f), clockwise: false) }
                    .stroke(glow.opacity(0.6), style: StrokeStyle(lineWidth: 2, lineCap: .round))
                // Kerahat times, when no prayer is performed: a soft red stretch of the arc.
                ForEach(Array(Kerahat.windows(today).enumerated()), id: \.offset) { _, w in
                    let a = frac(w.start, times), b = frac(w.end, times)
                    if b > a {
                        Path { p in p.addArc(center: CGPoint(x: cx, y: horizonY), radius: r, startAngle: .degrees(180 + 180 * a), endAngle: .degrees(180 + 180 * b), clockwise: false) }
                            .stroke(Color(hex: 0xFF8A80).opacity(0.7), style: StrokeStyle(lineWidth: 3, lineCap: .round))
                    }
                }
                Rectangle().fill(Color(hex: 0x0E1A2B).opacity(0.55))
                    .frame(width: size.width, height: max(0, size.height - horizonY))
                    .position(x: cx, y: horizonY + (size.height - horizonY) / 2)

                ForEach(Array(labelPlacements(times: times, r: r, cx: cx, horizonY: horizonY, width: size.width).enumerated()), id: \.offset) { _, item in
                    Circle()
                        .fill(item.passed ? Color.white.opacity(0.92) : Color(hex: 0x0E1A2B).opacity(0.45))
                        .overlay(Circle().stroke(Color.white.opacity(item.passed ? 0 : 0.85), lineWidth: 1.4))
                        .frame(width: item.passed ? 6.4 : 7.2, height: item.passed ? 6.4 : 7.2)
                        .position(item.dot)
                    if let lp = item.label {
                        Text(item.text).font(.system(size: 9, weight: .medium)).foregroundColor(.white.opacity(0.8))
                            .fixedSize()
                            .position(lp)
                    }
                }

                let bodyPt = point(f, r: r, cx: cx, horizonY: horizonY)
                ForEach(1..<5) { k in
                    Circle().fill(glow.opacity((0.05 + 0.07 * (pulse ? 1 : 0)) * Double(5 - k) / 4))
                        .frame(width: 2 * (11 + Double(5 * k) * (pulse ? 1.1 : 0.75)), height: 2 * (11 + Double(5 * k) * (pulse ? 1.1 : 0.75)))
                        .position(bodyPt)
                }
                Circle().stroke(glow.opacity(pulse ? 0.9 : 0.55), lineWidth: 5).frame(width: 26, height: 26).position(bodyPt)
                Circle().stroke(Color.white.opacity(pulse ? 1 : 0.85), lineWidth: 2.5).frame(width: 22, height: 22).position(bodyPt)
            }
        }
        .allowsHitTesting(false)
        .onAppear { withAnimation(.easeInOut(duration: 1.6).repeatForever(autoreverses: true)) { pulse = true } }
    }

    private func frac(_ t: Date, _ times: [Date]) -> Double {
        guard times.count >= 2 else { return 0.5 }
        if t <= times.first! { return 0 }
        if t >= times.last! { return 1 }
        let i = min(max(0, (times.lastIndex { $0 <= t } ?? 0)), times.count - 2)
        let span = max(1, times[i + 1].timeIntervalSince(times[i]))
        let part = min(1, max(0, t.timeIntervalSince(times[i]) / span))
        return (Double(i) + part) / Double(times.count - 1)
    }

    private func point(_ fr: Double, r: Double, cx: Double, horizonY: Double) -> CGPoint {
        let th = Double.pi * (1 - fr)
        return CGPoint(x: cx + r * cos(th), y: horizonY - r * sin(th))
    }

    private struct Placed { let dot: CGPoint; let label: CGPoint?; let text: String; let passed: Bool }

    /// Names go outside the arc; when two prayers are close, the next goes inside, else only the dot.
    private func labelPlacements(times: [Date], r: Double, cx: Double, horizonY: Double, width: Double) -> [Placed] {
        var lastOut = -1.0, lastIn = -1.0
        let minGap = 0.075
        return marks.enumerated().map { idx, m in
            let fr = times.count < 2 ? 0.5 : Double(idx) / Double(times.count - 1)
            let p = point(fr, r: r, cx: cx, horizonY: horizonY)
            let outside = lastOut < 0 || fr - lastOut >= minGap
            let inside = !outside && (lastIn < 0 || fr - lastIn >= minGap)
            var label: CGPoint? = nil
            if outside || inside {
                let th = Double.pi * (1 - fr)
                let ux = cos(th), uy = -sin(th)
                let w = Double(m.label.count) * 5.0, h = 11.0
                let reach = 7 + abs(ux) * w / 2 + abs(uy) * h / 2
                let dir = outside ? 1.0 : -1.0
                let x = min(max(p.x + ux * reach * dir, w / 2 + 2), width - w / 2 - 2)
                label = CGPoint(x: x, y: p.y + uy * reach * dir)
                if outside { lastOut = fr } else { lastIn = fr }
            }
            return Placed(dot: p, label: label, text: m.label, passed: m.time <= now)
        }
    }
}

// MARK: - Cards and rows

/// When the prayer time a moment belongs to begins: Tahajjud (the last third of the night), Fajr,
/// Dhuhr, Asr, Maghrib or Isha. Moments before Tahajjud count from midnight.
func periodGate(_ t: Date, _ day: DayTimes, _ tahajjud: Date?) -> Date {
    let starts = ([tahajjud] + [Prayer.fajr, .dhuhr, .asr, .maghrib, .isha].map { Optional(day.at($0)) })
        .compactMap { $0 }.sorted()
    return starts.last { $0 <= t } ?? Calendar.current.startOfDay(for: t)
}

/// Shown while a kerahat time is on: no prayer is performed now, and when it ends.
struct KerahatCard: View {
    let window: Kerahat.Window
    let now: Date
    let dark: Bool
    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Text(L("kerahat_now")).font(.system(size: 16, weight: .bold))
                    .foregroundColor(dark ? Color(hex: 0xFFD6DE) : Color(hex: 0x8A2B1C))
                Spacer()
                Text(L("kerahat_ends_in", countdown(now, window.end))).font(.system(size: 12)).lineLimit(1)
                    .foregroundColor(dark ? Color(hex: 0xE9B9C4) : Color(hex: 0x9C4A3B))
            }
            Text(L(window.detail)).font(.system(size: 13))
                .foregroundColor(dark ? Color(hex: 0xE9C9D0) : Color(hex: 0x6B3A31))
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 20).fill(dark ? Color(hex: 0x3A1E2A) : Color(hex: 0xFFEDEA)))
        .overlay(RoundedRectangle(cornerRadius: 20).stroke(dark ? Color(hex: 0x7A3B4F) : Color(hex: 0xF3B9AE)))
        .padding(.horizontal, 16).padding(.top, 16)
    }
}

struct NowCard: View {
    let reminder: Reminder
    let periodEnd: Date
    let done: Bool
    let dark: Bool
    let onToggle: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(alignment: .center) {
                Text(L(reminder.title)).font(.system(size: 18, weight: .bold)).foregroundColor(dark ? .white : Sky.ink)
                Spacer(minLength: 8)
                Text(L("ends_at", periodEnd.hm)).font(.system(size: 12)).foregroundColor(dark ? Color(hex: 0xA9B6DA) : Sky.muted).lineLimit(1)
            }
            if let d = reminder.detail {
                Text(L(d)).font(.system(size: 13)).foregroundColor(dark ? Color(hex: 0xA9B6DA) : Sky.inkSoft)
            }
            Button(action: onToggle) {
                HStack {
                    Image(systemName: "checkmark")
                    // The button already shows a tick icon, so the label drops the "✓" the text carries.
                    Text(L(done ? "prayed" : "mark_prayed").replacingOccurrences(of: "✓", with: "").trimmingCharacters(in: .whitespaces))
                        .fontWeight(.semibold).lineLimit(1)
                }
                .frame(maxWidth: .infinity).frame(height: 48)
                .foregroundColor(done ? .white : (dark ? Color(hex: 0x2A1B00) : Sky.onInk))
                .background(RoundedRectangle(cornerRadius: 14).fill(done ? Sky.teal : (dark ? Sky.moon : Sky.ink)))
            }
        }
        .padding(16)
        .background(RoundedRectangle(cornerRadius: 20).fill(dark ? Color(hex: 0x1A2650) : Sky.card))
        .overlay(RoundedRectangle(cornerRadius: 20).stroke(dark ? Color(hex: 0x2D3A78) : .clear))
        .padding(.horizontal, 16).padding(.top, 16)
    }
}

struct ReminderRow: View {
    let reminder: Reminder
    let done: Bool
    let planned: Bool
    let past: Bool
    let dark: Bool
    let onToggle: () -> Void
    let onPlanFast: () -> Void
    let onOpen: (() -> Void)?

    var body: some View {
        let ink = dark ? Color(hex: 0xEAF0FF) : Sky.ink
        let muted = dark ? Color(hex: 0xA9B6DA) : Sky.muted
        VStack(spacing: 0) {
            HStack(spacing: 8) {
                Text(reminder.time.hm).font(.system(size: 14, weight: .semibold)).foregroundColor(past ? muted : ink)
                    .frame(width: 52, alignment: .leading)
                Group {
                    if let open = onOpen {
                        Button(action: open) {
                            Text(L(reminder.title)).underline().multilineTextAlignment(.leading)
                        }
                    } else {
                        Text(L(reminder.title))
                    }
                }
                .font(.system(size: 14)).foregroundColor(done ? muted : ink).lineLimit(2)
                .frame(maxWidth: .infinity, alignment: .leading)
                if reminder.fastDate != nil {
                    Button(action: onPlanFast) {
                        Text(L(planned ? "planned" : "plan_fast")).font(.system(size: 12)).lineLimit(1)
                            .foregroundColor(dark ? Sky.moon : Sky.amberInk)
                            .padding(.horizontal, 12).frame(height: 36)
                            .overlay(RoundedRectangle(cornerRadius: 12).stroke(dark ? Sky.moon : Sky.amber))
                    }
                } else {
                    LevelChip(level: reminder.level, dark: dark)
                    if [.prayer, .quran, .dhikr, .night].contains(reminder.kind) {
                        Button(action: onToggle) {
                            ZStack {
                                Circle().fill(done ? Sky.teal : .clear)
                                Circle().stroke(done ? .clear : muted, lineWidth: 1.5)
                                if done { Image(systemName: "checkmark").font(.system(size: 14, weight: .bold)).foregroundColor(.white) }
                            }
                            .frame(width: 32, height: 32)
                        }
                        .accessibilityLabel(L(reminder.title) + ", " + L(done ? "prayed" : "a11y_mark_done"))
                    }
                }
            }
            .frame(minHeight: 52).padding(.vertical, 6)
            Divider().background(dark ? Color(hex: 0x1E2A52) : Sky.line)
        }
        .padding(.horizontal, 16)
    }
}

struct SectionHeader: View {
    let title: String
    let isNow: Bool
    let done: Int
    let total: Int
    let pending: Int
    let open: Bool
    let dark: Bool
    let onClick: () -> Void

    var body: some View {
        let ink = dark ? Color(hex: 0xEAF0FF) : Sky.ink
        let muted = dark ? Color(hex: 0xA9B6DA) : Sky.muted
        Button(action: onClick) {
            HStack(spacing: 0) {
                RoundedRectangle(cornerRadius: 2).fill(isNow ? Sky.gold : muted.opacity(0.5)).frame(width: 14, height: 3)
                Text(title).font(.system(size: 16, weight: .semibold, design: .serif)).foregroundColor(ink).padding(.leading, 10)
                if isNow {
                    Text(L("sec_now")).font(.system(size: 11, weight: .semibold))
                        .foregroundColor(dark ? Color(hex: 0x1C2A5C) : .white)
                        .padding(.horizontal, 8).padding(.vertical, 2)
                        .background(Capsule().fill(Sky.gold)).padding(.leading, 8)
                }
                Spacer()
                if pending > 0 {
                    Text(L("sec_pending", pending)).font(.system(size: 12, weight: .semibold))
                        .foregroundColor(dark ? Sky.moon : Sky.amberInk)
                        .padding(.horizontal, 10).padding(.vertical, 3)
                        .background(Capsule().fill(dark ? Color(hex: 0x3B2E12) : Sky.amberBg))
                } else if total > 0 {
                    HStack(spacing: 4) {
                        if done == total { Image(systemName: "checkmark").font(.system(size: 12, weight: .bold)).foregroundColor(Sky.teal) }
                        Text("\(done)/\(total)").font(.system(size: 12, weight: .semibold)).foregroundColor(done == total ? Sky.teal : muted)
                    }
                }
                Image(systemName: "chevron.down").foregroundColor(muted).rotationEffect(.degrees(open ? 180 : 0)).padding(.leading, 6)
            }
            .padding(.leading, 20).padding(.trailing, 16).padding(.top, 16).padding(.bottom, 8)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityHint(L(open ? "a11y_collapse" : "a11y_expand"))
    }
}

struct LocationPrompt: View {
    let locating: Bool
    let onRequest: () -> Void
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Spacer()
            Text(L("location_needed_title")).font(.system(size: 34, weight: .bold)).foregroundColor(.white)
            Text(L("location_needed_body")).font(.system(size: 16)).foregroundColor(.white.opacity(0.85)).padding(.top, 12)
            Button(action: onRequest) {
                Text(L(locating ? "locating" : "use_my_location")).fontWeight(.semibold)
                    .frame(maxWidth: .infinity).frame(height: 52)
                    .foregroundColor(Sky.deepInk)
                    .background(RoundedRectangle(cornerRadius: 14).fill(Color.white))
            }
            .disabled(locating)
            .padding(.top, 24)
            Spacer()
        }
        .padding(28)
        .background(LinearGradient(colors: [Color(hex: 0x0F2747), Color(hex: 0x35577F), Color(hex: 0xE9A85F)], startPoint: .top, endPoint: .bottom).ignoresSafeArea())
    }
}

struct SupportStrip: View {
    let dark: Bool
    let onSupport: () -> Void
    var body: some View {
        HStack {
            Text(L("support_strip")).font(.system(size: 13)).foregroundColor(dark ? Color(hex: 0xA9B6DA) : Sky.muted)
            Spacer()
            Button(L("support_strip_button"), action: onSupport).font(.system(size: 13, weight: .semibold)).foregroundColor(dark ? Sky.moon : Sky.amberInk)
        }
        .padding(.horizontal, 24).padding(.vertical, 12)
    }
}

struct DonationNudgeCard: View {
    let dark: Bool
    let onSupport: () -> Void
    let onLater: () -> Void
    let onNever: () -> Void
    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text(L("nudge_title")).font(.system(size: 16, weight: .semibold)).foregroundColor(dark ? .white : Sky.ink)
            Text(L("nudge_body")).font(.system(size: 13)).foregroundColor(dark ? Color(hex: 0xA9B6DA) : Sky.inkSoft)
            HStack {
                Button(L("nudge_support"), action: onSupport).fontWeight(.semibold).foregroundColor(Sky.deepInk)
                    .padding(.horizontal, 14).padding(.vertical, 8).background(Capsule().fill(Sky.sun))
                Button(L("nudge_later"), action: onLater).foregroundColor(dark ? .white : Sky.ink)
                Spacer()
                Button(L("nudge_never"), action: onNever).font(.system(size: 12)).foregroundColor(dark ? Color(hex: 0xA9B6DA) : Sky.muted)
            }
        }
        .padding(16)
        .background(RoundedRectangle(cornerRadius: 20).fill(dark ? Color(hex: 0x1A2650) : Sky.card))
        .padding(.horizontal, 16).padding(.top, 8)
    }
}
