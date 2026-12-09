import Foundation
import StoreKit
import SwiftUI

/// Moments worth a quiet "may Allah accept it".
enum Milestone: String {
    case day = "DAY", khatam = "KHATAM", dhikr = "DHIKR", kazaDay = "KAZA_DAY", kazaWeek = "KAZA_WEEK", kazaMonth = "KAZA_MONTH", kazaDone = "KAZA_DONE"
    var bodyKey: String {
        switch self {
        case .day: return "gr_day"
        case .khatam: return "gr_khatam"
        case .dhikr: return "gr_dhikr"
        case .kazaDay: return "gr_kaza_day"
        case .kazaWeek: return "gr_kaza_week"
        case .kazaMonth: return "gr_kaza_month"
        case .kazaDone: return "gr_kaza_done"
        }
    }
}

/// A small card that congratulates the user when they finish something. Now and then (at most once
/// every 21 days, never after "don't ask again" or a recent gift) it adds one line about supporting.
@MainActor
final class Gratitude: ObservableObject {
    static let shared = Gratitude()
    struct Shown: Equatable { let milestone: Milestone; let askSupport: Bool; let stamp = UUID() }

    @Published var pending: Shown?
    private let prefs = Prefs(name: "core_gratitude")

    func show(_ m: Milestone, today: LocalDay = .today) {
        if m == .day || m == .dhikr {
            let key = "last_" + m.rawValue
            if prefs.string(key) == today.description { return }
            prefs.set(key, today.description)
        }
        var ask = DonationNudge.mayAsk(today) && Donations.shared.available
        // Finishing the day's dhikr may ask once a day (it already shows at most once a day);
        // other moments at most once every 21 days.
        if m != .dhikr, let last = prefs.string("last_ask").flatMap(LocalDay.init(iso:)), today.epochDay - last.epochDay < 21 { ask = false }
        if ask { prefs.set("last_ask", today.description) }
        let s = Shown(milestone: m, askSupport: ask)
        pending = s
        Task {
            try? await Task.sleep(nanoseconds: UInt64((ask ? 14 : 7) * 1_000_000_000))
            if self.pending == s { self.pending = nil }
        }
    }

    func dismiss() { pending = nil }

    func onKazaMadeUp(remaining: Int) {
        let n = prefs.int("kaza_made") + 1
        prefs.set("kaza_made", n)
        if remaining == 0 { show(.kazaDone) }
        else if n == 6 { show(.kazaDay) }
        else if n == 42 { show(.kazaWeek) }
        else if n % 180 == 0 { show(.kazaMonth) }
    }

    func onKazaAdded() { prefs.set("kaza_made", max(0, prefs.int("kaza_made") - 1)) }
}

/// When the gentle "support the app" card may appear (same rules as Android).
enum DonationNudge {
    private static let prefs = Prefs(name: "core_support")
    private static func date(_ key: String) -> LocalDay? { prefs.string(key).flatMap(LocalDay.init(iso:)) }

    static func recordActiveDay(_ today: LocalDay = .today) {
        if prefs.string("last_active") == today.description { return }
        prefs.set("last_active", today.description)
        prefs.set("active_days", prefs.int("active_days") + 1)
        if !prefs.has("first_seen") { prefs.set("first_seen", today.description) }
    }

    static func shouldShow(_ today: LocalDay = .today) -> Bool {
        if prefs.bool("never") { return false }
        if prefs.int("active_days") < 10 { return false }
        guard let first = date("first_seen"), today.epochDay - first.epochDay >= 14 else { return false }
        if let d = date("donated"), today.epochDay - d.epochDay < 365 { return false }
        if let d = date("dismissed"), today.epochDay - d.epochDay < 90 { return false }
        if let shown = date("shown_on"), today.epochDay - shown.epochDay >= 7 {
            prefs.set("dismissed", today.description); prefs.remove("shown_on")
            return false
        }
        if date("shown_on") == nil { prefs.set("shown_on", today.description) }
        return true
    }

    static func later(_ today: LocalDay = .today) { prefs.set("dismissed", today.description); prefs.remove("shown_on") }
    static func never() { prefs.set("never", true) }
    static func donated(_ today: LocalDay = .today) { prefs.set("donated", today.description) }

    static func mayAsk(_ today: LocalDay = .today) -> Bool {
        if prefs.bool("never") { return false }
        if let d = date("donated"), today.epochDay - d.epochDay < 365 { return false }
        return true
    }
}

/// "Buy us a tea / coffee / meal": one-time consumable in-app purchases through the App Store.
/// They unlock nothing; the app is complete and free without them. When the products are not set
/// up in App Store Connect (or the store cannot be reached), every support entry point hides itself.
@MainActor
final class Donations: ObservableObject {
    static let shared = Donations()

    enum Tier: String, CaseIterable { case small = "support_tea_25", medium = "support_coffee_50", large = "support_feast_100" }
    enum Status { case connecting, ready, unavailable, purchasing, thanks, cancelled, failed }

    @Published var status: Status = .connecting
    @Published var products: [Tier: Product] = [:]
    private var updates: Task<Void, Never>?

    var available: Bool { !products.isEmpty }

    func load() async {
        if updates == nil {
            updates = Task {
                for await result in Transaction.updates {
                    if case .verified(let t) = result { await t.finish() }
                }
            }
        }
        do {
            let list = try await Product.products(for: Tier.allCases.map(\.rawValue))
            var map: [Tier: Product] = [:]
            for p in list { if let t = Tier(rawValue: p.id) { map[t] = p } }
            products = map
            status = map.isEmpty ? .unavailable : .ready
        } catch {
            status = .unavailable
        }
    }

    func buy(_ tier: Tier) async {
        guard let product = products[tier] else { return }
        status = .purchasing
        do {
            let result = try await product.purchase()
            switch result {
            case .success(let verification):
                if case .verified(let t) = verification {
                    await t.finish()
                    DonationNudge.donated()
                    status = .thanks
                } else { status = .failed }
            case .userCancelled: status = .cancelled
            case .pending: status = .ready
            @unknown default: status = .ready
            }
        } catch {
            status = .failed
        }
    }
}
