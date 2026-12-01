import Foundation
import SwiftUI
import CoreLocation

/// The Today screen state, refreshed every 30 seconds (the Android TodayViewModel).
@MainActor
final class TodayModel: ObservableObject {
    @Published var profile = Profile()
    @Published var date = LocalDay.today
    @Published var today: DayTimes?
    @Published var tomorrow: DayTimes?
    @Published var hijri: HijriDate?
    @Published var mode: DayMode = .normal
    @Published var reminders: [Reminder] = []
    @Published var done: Set<String> = []
    @Published var now = Date()
    @Published var locating = false
    @Published var fastingToday = false

    private let store = ProfileStore.shared
    private var timer: Timer?

    init() {
        reload()
        timer = Timer.scheduledTimer(withTimeInterval: 30, repeats: true) { [weak self] _ in
            Task { @MainActor in self?.tick() }
        }
        Task { await refreshTimes() }
    }

    var hasLocationPermission: Bool { LocationService.shared.hasPermission }

    private func tick() {
        if LocalDay.today != date { reload() } else { now = Date() }
    }

    func reload() {
        let p = store.load()
        let d = LocalDay.today
        let ctx = CoreRepository.dayContext(d, p)
        let list = ctx.map { DayPlanner.plan($0) } ?? []
        profile = p
        date = d
        today = ctx?.today
        tomorrow = ctx?.tomorrow
        hijri = ctx?.hijri
        mode = ctx.map { SacredCalendar.mode($0.hijri) } ?? .normal
        reminders = list
        done = Set(list.map(\.id).filter { store.isDone($0) })
        now = Date()
        fastingToday = ctx?.fastingToday ?? false
    }

    func refreshTimes() async {
        let fetched = await PrayerTimesRepository.shared.refresh(store.load())
        if fetched { reload() }
        await Notifier.rescheduleAll()
    }

    /// Asks for location if needed, then takes the current place.
    func requestLocation() {
        Task {
            await LocationService.shared.requestPermission()
            await locate()
        }
    }

    func locate() async {
        guard !locating, LocationService.shared.hasPermission else { return }
        locating = true
        defer { locating = false }
        guard let loc = await LocationService.shared.currentLocation() else { return }
        let info = await PlaceNamer.describe(loc, locale: Lang.shared.effective.locale)
        var p = store.load()
        p.place = Place(name: info.name ?? String(format: "%.2f, %.2f", loc.coordinate.latitude, loc.coordinate.longitude),
                        latitude: loc.coordinate.latitude, longitude: loc.coordinate.longitude,
                        zoneId: TimeZone.current.identifier, countryCode: info.country)
        if !store.customizedRules {
            p.method = CalcMethod.forCountry(info.country)
            p.madhhab = defaultMadhhab(for: info.country)
        }
        store.save(p)
        reload()
        await refreshTimes()
    }

    func toggleDone(_ r: Reminder) {
        let value = !done.contains(r.id)
        store.setDone(r.id, value)
        if value { done.insert(r.id) } else { done.remove(r.id) }
        Task { await Notifier.rescheduleAll() }
        if value {
            let fard = reminders.filter { $0.level == .fard && $0.kind == .prayer }
            if !fard.isEmpty && fard.allSatisfy({ done.contains($0.id) }) { Gratitude.shared.show(.day) }
        }
    }

    func planFast(_ date: LocalDay) {
        var p = store.load()
        let key = date.description
        if p.plannedFasts.contains(key) { p.plannedFasts.remove(key) } else { p.plannedFasts.insert(key) }
        saveProfile(p)
    }

    func saveProfile(_ p: Profile, userChoseRules: Bool = false) {
        if userChoseRules { store.customizedRules = true }
        store.save(p)
        reload()
        Task { await refreshTimes() }
    }
}
