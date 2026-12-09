import SwiftUI

private let calGradient = LinearGradient(colors: [Color(hex: 0x101A3A), Color(hex: 0x1C2A5C), Color(hex: 0x2A2F6B)], startPoint: .topLeading, endPoint: .bottomTrailing)
private let calGold = Color(hex: 0xFFD27A)
private let calMoon = Color(hex: 0xBFD3FF)
private let calNight = Color(hex: 0xB79CFF)
private let calAmber = Color(hex: 0xFFB55C)
private let calRed = Color(hex: 0xFF7A7A)
private let calTeal = Color(hex: 0x5FE0C2)

private func fmt(_ d: LocalDay, _ template: String) -> String {
    let f = DateFormatter()
    f.locale = Lang.shared.effective.locale
    f.setLocalizedDateFormatFromTemplate(template)
    return f.string(from: d.noon)
}

/// Monday-first short weekday names in the app language.
private func weekdayNames() -> [String] {
    var cal = Calendar(identifier: .gregorian)
    cal.locale = Lang.shared.effective.locale
    let s = cal.shortWeekdaySymbols // Sunday first
    return Array(s[1...] + s[..<1]).map { String($0.prefix(2)).uppercased(with: Lang.shared.effective.locale) }
}

/// 0 = Monday … 6 = Sunday.
private func mondayIndex(_ d: LocalDay) -> Int { (d.weekday + 5) % 7 }

private func holyName(_ n: HolyNight) -> String {
    switch n {
    case .mawlid: return L("ev_mawlid")
    case .raghaib: return L("ev_raghaib")
    case .miraj: return L("ev_miraj")
    case .baraah: return L("ev_baraah")
    case .qadr: return L("ev_qadr")
    }
}

struct CalendarView: View {
    let hijriAdjust: Int
    let plannedFasts: Set<String>
    let embedded: Bool
    /// Months and day numbers follow the Gregorian calendar, with the Hijri date small underneath.
    var gregorian: Bool = false
    @State private var year = 0
    @State private var month = 0

    private struct Event: Hashable { let title: String; let when: String; let accentHex: UInt32 }

    var body: some View {
        let todayH = HijriCalendar.fromGregorian(.today, adjust: hijriAdjust)
        let todayG = LocalDay.today
        let y = year == 0 ? (gregorian ? todayG.year : todayH.year) : year
        let m = month == 0 ? (gregorian ? todayG.month : todayH.month) : month
        let days = gregorian ? gregorianMonth(y, m) : HijriCalendar.monthDays(year: y, month: m, adjust: hijriAdjust)
        let events = monthEvents(days)
        VStack(alignment: .leading, spacing: 0) {
            VStack(spacing: 0) {
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        HStack(alignment: .lastTextBaseline, spacing: 8) {
                            Text(gregorian ? gregorianMonthName(m) : hijriMonthName(m)).font(.system(size: 26, weight: .semibold, design: .serif)).foregroundColor(.white)
                            Text(verbatim: String(y)).font(.system(size: 15, weight: .semibold)).foregroundColor(calGold)
                        }
                        if let first = days.first, let last = days.last {
                            Text(verbatim: gregorian
                                 ? "\(first.0.day) \(hijriMonthName(first.0.month)) – \(last.0.day) \(hijriMonthName(last.0.month)) \(last.0.year)"
                                 : "\(fmt(first.1, "dMMMyyyy")) – \(fmt(last.1, "dMMMyyyy"))").font(.system(size: 12)).foregroundColor(.white.opacity(0.55))
                        }
                    }
                    Spacer()
                    GlassArrow(icon: "chevron.left", label: L("prev_month")) { shift(-1, y, m) }
                    GlassArrow(icon: "chevron.right", label: L("next_month")) { shift(1, y, m) }
                }
                .padding(.horizontal, 4)
                HStack(spacing: 0) {
                    ForEach(weekdayNames(), id: \.self) { w in
                        Text(w).font(.system(size: 10, weight: .semibold)).tracking(0.6).foregroundColor(.white.opacity(0.45)).frame(maxWidth: .infinity)
                    }
                }
                .padding(.top, 18).padding(.bottom, 8)
                let leading = days.first.map { mondayIndex($0.1) } ?? 0
                let cells: [(HijriDate, LocalDay)?] = Array(repeating: nil, count: leading) + days.map { Optional($0) }
                let rows = stride(from: 0, to: cells.count, by: 7).map { Array(cells[$0..<min($0 + 7, cells.count)]) }
                ForEach(rows.indices, id: \.self) { r in
                    HStack(spacing: 0) {
                        ForEach(0..<7) { i in
                            ZStack {
                                if i < rows[r].count, let c = rows[r][i] {
                                    DayCell(h: c.0, g: c.1, isToday: c.1 == .today, planned: plannedFasts.contains(c.1.description), adjust: hijriAdjust, gregorian: gregorian)
                                }
                            }
                            .frame(maxWidth: .infinity).frame(height: 50)
                        }
                    }
                    .padding(.vertical, 3)
                }
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 6) {
                        Legend(color: calMoon, label: L("legend_white"), style: 0)
                        Legend(color: calAmber, label: L("legend_monthu"), style: 1)
                        Legend(color: calNight, label: L("legend_holy"), style: 2)
                        Legend(color: calRed, label: L("legend_noFast"), style: 1)
                    }
                }
                .padding(.top, 12)
            }
            .padding(.horizontal, 14).padding(.vertical, 18)
            .background(calGradient)
            .clipShape(RoundedRectangle(cornerRadius: 28, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: 28).stroke(Color.white.opacity(0.08)))

            if !events.isEmpty {
                Text(L("this_month").uppercased()).font(.system(size: 11, weight: .semibold)).tracking(1).foregroundColor(Sky.muted)
                    .padding(.leading, 6).padding(.top, 14).padding(.bottom, 8)
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 10) {
                        ForEach(events, id: \.self) { e in
                            VStack(alignment: .leading, spacing: 6) {
                                RoundedRectangle(cornerRadius: 2).fill(Color(hex: e.accentHex)).frame(width: 26, height: 4)
                                Text(e.title).font(.system(size: 14, weight: .semibold)).foregroundColor(.white).lineLimit(2)
                                Text(e.when).font(.system(size: 12)).foregroundColor(.white.opacity(0.6)).lineLimit(1)
                            }
                            .padding(14).frame(width: 168, alignment: .leading)
                            .background(calGradient).clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
                        }
                    }
                }
            }
        }
        .padding(.horizontal, 16).padding(.vertical, 8)
    }

    private func shift(_ delta: Int, _ y: Int, _ m: Int) {
        var nm = m + delta, ny = y
        if nm < 1 { nm = 12; ny -= 1 }
        if nm > 12 { nm = 1; ny += 1 }
        month = nm; year = ny
    }

    private func gregorianMonth(_ y: Int, _ m: Int) -> [(HijriDate, LocalDay)] {
        let first = LocalDay(year: y, month: m, day: 1)
        let n = LocalDay.cal.range(of: .day, in: .month, for: first.noon)?.count ?? 30
        return (0..<n).map { first.plus($0) }.map { (HijriCalendar.fromGregorian($0, adjust: hijriAdjust), $0) }
    }

    private func gregorianMonthName(_ m: Int) -> String {
        let f = DateFormatter()
        f.locale = Lang.shared.effective.locale
        return f.standaloneMonthSymbols[m - 1].capitalized(with: f.locale)
    }

    private func monthEvents(_ days: [(HijriDate, LocalDay)]) -> [Event] {
        var out: [Event] = []
        for (i, d) in days.enumerated() {
            let (h, g) = d
            let next = i + 1 < days.count ? days[i + 1].0 : HijriCalendar.fromGregorian(g.plus(1), adjust: hijriAdjust)
            if let n = SacredCalendar.holyNightBefore(next, tomorrowIsFriday: g.plus(1).isFriday) {
                out.append(Event(title: holyName(n), when: L("evening_of", fmt(g, "EEEdMMM")), accentHex: 0xB79CFF))
            }
            let w = fmt(g, "EEEdMMM")
            if h.month == 9 && h.day == 1 { out.append(Event(title: L("ev_ramadan_start"), when: w, accentHex: 0xFFD27A)) }
            if h.month == 10 && h.day == 1 { out.append(Event(title: L("ev_eid_fitr"), when: w, accentHex: 0xFFD27A)) }
            if h.month == 12 && h.day == 9 { out.append(Event(title: L("ev_arafah"), when: w, accentHex: 0xFFD27A)) }
            if h.month == 12 && h.day == 10 { out.append(Event(title: L("ev_eid_adha"), when: w, accentHex: 0xFFD27A)) }
            if h.month == 1 && h.day == 10 { out.append(Event(title: L("ev_ashura"), when: w, accentHex: 0xFFD27A)) }
        }
        let white = days.filter { SacredCalendar.isWhiteDay($0.0) }
        if let a = white.first, let b = white.last {
            out.append(Event(title: L("ev_white_days"), when: "\(fmt(a.1, "dMMM")) – \(fmt(b.1, "dMMM"))", accentHex: 0xBFD3FF))
        }
        return out
    }
}

private struct GlassArrow: View {
    let icon: String
    let label: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Image(systemName: icon).font(.system(size: 15, weight: .semibold)).foregroundColor(.white)
                .frame(width: 38, height: 38).background(Circle().fill(Color.white.opacity(0.08))).overlay(Circle().stroke(Color.white.opacity(0.12)))
        }
        .accessibilityLabel(label)
    }
}

private struct DayCell: View {
    let h: HijriDate
    let g: LocalDay
    let isToday: Bool
    let planned: Bool
    let adjust: Int
    var gregorian: Bool = false

    var body: some View {
        let white = SacredCalendar.isWhiteDay(h)
        let forbidden = SacredCalendar.isForbiddenFast(h)
        let next = HijriCalendar.fromGregorian(g.plus(1), adjust: adjust)
        let holy = SacredCalendar.holyNightBefore(next, tomorrowIsFriday: g.plus(1).isFriday) != nil
        let monThu = (g.weekday == 2 || g.weekday == 5) && !white && !forbidden && h.month != 9
        let fg: Color = isToday ? Color(hex: 0x1B1530) : .white
        ZStack {
            if isToday { Circle().fill(calGold.opacity(0.18)).frame(width: 48, height: 48) }
            Circle().fill(isToday ? calGold : (white ? calMoon.opacity(0.22) : .clear)).frame(width: 40, height: 40)
            if holy { Circle().stroke(calNight, lineWidth: 1.5).frame(width: 40, height: 40) }
            else if planned { Circle().stroke(calTeal, lineWidth: 1.5).frame(width: 40, height: 40) }
            VStack(spacing: 0) {
                Text("\(gregorian ? g.day : h.day)").font(.system(size: 15, weight: isToday ? .bold : .medium)).foregroundColor(fg)
                Text("\(gregorian ? h.day : g.day)").font(.system(size: 9)).foregroundColor(fg.opacity(isToday ? 0.7 : 0.45))
            }
            if forbidden || monThu {
                Circle().fill(forbidden ? calRed : calAmber).frame(width: 4, height: 4).offset(y: 23)
            }
        }
    }
}

private struct Legend: View {
    let color: Color
    let label: String
    let style: Int // 0 fill, 1 dot, 2 ring
    var body: some View {
        HStack(spacing: 6) {
            switch style {
            case 0: Circle().fill(color.opacity(0.5)).frame(width: 10, height: 10)
            case 1: Circle().fill(color).frame(width: 6, height: 6)
            default: Circle().stroke(color, lineWidth: 1.5).frame(width: 10, height: 10)
            }
            Text(label).font(.system(size: 11)).foregroundColor(.white.opacity(0.75)).lineLimit(1)
        }
        .padding(.horizontal, 10).padding(.vertical, 6)
        .background(Capsule().fill(Color.white.opacity(0.06)))
    }
}

/// The calendar folded to this week and the next notable day.
struct CalendarStrip: View {
    let hijriAdjust: Int
    let plannedFasts: Set<String>
    var gregorian: Bool = false
    let onExpand: () -> Void

    var body: some View {
        let today = LocalDay.today
        let h = HijriCalendar.fromGregorian(today, adjust: hijriAdjust)
        let monday = today.plus(-mondayIndex(today))
        let week = (0..<7).map { monday.plus($0) }
        let names = weekdayNames()
        let upcoming = nextEvent(today)
        Button(action: onExpand) {
            VStack(spacing: 12) {
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        let hijriText = "\(h.day) \(hijriMonthName(h.month)) \(h.year)"
                        let gregorianText = fmt(today, "dMMMMEEEE")
                        Text(gregorian ? gregorianText : hijriText).font(.system(size: 19, weight: .semibold, design: .serif)).foregroundColor(.white).lineLimit(1)
                        Text(gregorian ? hijriText : gregorianText).font(.system(size: 12)).foregroundColor(.white.opacity(0.55))
                    }
                    Spacer()
                    HStack(spacing: 2) {
                        Text(L("cal_show_month")).font(.system(size: 12, weight: .semibold))
                        Image(systemName: "chevron.right").font(.system(size: 12, weight: .semibold))
                    }
                    .foregroundColor(calGold)
                    .padding(.leading, 12).padding(.trailing, 6).padding(.vertical, 6)
                    .background(Capsule().fill(Color.white.opacity(0.08)))
                }
                .padding(.horizontal, 6)
                HStack(spacing: 0) {
                    ForEach(0..<7) { i in
                        VStack(spacing: 4) {
                            Text(names[i]).font(.system(size: 10, weight: .semibold)).foregroundColor(.white.opacity(0.45))
                            DayCell(h: HijriCalendar.fromGregorian(week[i], adjust: hijriAdjust), g: week[i], isToday: week[i] == today,
                                    planned: plannedFasts.contains(week[i].description), adjust: hijriAdjust, gregorian: gregorian)
                                .frame(height: 50)
                        }
                        .frame(maxWidth: .infinity)
                    }
                }
                if let u = upcoming {
                    HStack(spacing: 10) {
                        Circle().fill(calNight).frame(width: 8, height: 8)
                        VStack(alignment: .leading, spacing: 1) {
                            Text(L("cal_upcoming").uppercased()).font(.system(size: 10, weight: .semibold)).tracking(0.8).foregroundColor(.white.opacity(0.5))
                            Text(u.0).font(.system(size: 14, weight: .semibold)).foregroundColor(.white).lineLimit(1)
                        }
                        Spacer()
                        Text(u.1 == 0 ? L("cal_today") : u.1 == 1 ? L("cal_tomorrow") : L("cal_in_days", u.1))
                            .font(.system(size: 12, weight: .semibold)).foregroundColor(calGold)
                    }
                    .padding(.horizontal, 14).padding(.vertical, 10)
                    .background(RoundedRectangle(cornerRadius: 18).fill(Color.white.opacity(0.07)))
                }
            }
            .padding(.horizontal, 12).padding(.vertical, 16)
            .background(calGradient)
            .clipShape(RoundedRectangle(cornerRadius: 28, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: 28).stroke(Color.white.opacity(0.08)))
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 16).padding(.vertical, 8)
    }

    /// The next notable day: holy nights (on their eve), Ramadan, the Eids, Arafah, Ashura.
    private func nextEvent(_ from: LocalDay) -> (String, Int)? {
        var h = HijriCalendar.fromGregorian(from, adjust: hijriAdjust)
        for d in 0...400 {
            let g = from.plus(d)
            let next = HijriCalendar.fromGregorian(g.plus(1), adjust: hijriAdjust)
            var name: String?
            if h.month == 9 && h.day == 1 { name = L("ev_ramadan_start") }
            else if h.month == 10 && h.day == 1 { name = L("ev_eid_fitr") }
            else if h.month == 12 && h.day == 9 { name = L("ev_arafah") }
            else if h.month == 12 && h.day == 10 { name = L("ev_eid_adha") }
            else if h.month == 1 && h.day == 10 { name = L("ev_ashura") }
            else if let n = SacredCalendar.holyNightBefore(next, tomorrowIsFriday: g.plus(1).isFriday) { name = holyName(n) }
            if let n = name { return (n, d) }
            h = next
        }
        return nil
    }
}
