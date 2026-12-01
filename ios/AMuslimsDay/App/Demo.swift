import Foundation

/// Screenshot mode, started by the build machine with "-demo YES". It sets a sample place so every
/// screen has content and skips the permission questions. Never active in a normal start.
enum Demo {
    static var on: Bool { UserDefaults.standard.bool(forKey: "demo") }
    static var tab: Int { UserDefaults.standard.integer(forKey: "demoTab") }

    static func prepare() {
        guard on else { return }
        let store = ProfileStore.shared
        var p = store.load()
        if p.place == nil {
            p.place = Place(name: "Üsküdar, İstanbul", latitude: 41.0255, longitude: 29.0153,
                            zoneId: TimeZone.current.identifier, countryCode: "TR")
            p.method = .turkeyDiyanet
            p.madhhab = .hanafi
            p.gender = .male
            store.save(p)
        }
        OnboardingStore.markDone()
    }
}
