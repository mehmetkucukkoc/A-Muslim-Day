import Foundation
import CoreLocation

/// One-shot location while the app is open ("when in use" only; never in the background).
final class LocationService: NSObject, CLLocationManagerDelegate {
    static let shared = LocationService()
    private let manager = CLLocationManager()
    private var continuation: CheckedContinuation<CLLocation?, Never>?
    private var authContinuation: CheckedContinuation<Void, Never>?

    override init() {
        super.init()
        manager.delegate = self
        manager.desiredAccuracy = kCLLocationAccuracyKilometer
    }

    var status: CLAuthorizationStatus { manager.authorizationStatus }
    var hasPermission: Bool { status == .authorizedWhenInUse || status == .authorizedAlways }
    var canAsk: Bool { status == .notDetermined }

    /// Asks for "while using the app" permission once. Returns when the user has answered.
    @MainActor
    func requestPermission() async {
        guard status == .notDetermined else { return }
        await withCheckedContinuation { (c: CheckedContinuation<Void, Never>) in
            authContinuation = c
            manager.requestWhenInUseAuthorization()
        }
    }

    @MainActor
    func currentLocation() async -> CLLocation? {
        guard hasPermission else { return nil }
        if let c = continuation { c.resume(returning: nil); continuation = nil }
        return await withCheckedContinuation { (c: CheckedContinuation<CLLocation?, Never>) in
            continuation = c
            manager.requestLocation()
        }
    }

    func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        if manager.authorizationStatus != .notDetermined, let c = authContinuation {
            authContinuation = nil
            c.resume()
        }
    }

    func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        continuation?.resume(returning: locations.last)
        continuation = nil
    }

    func locationManager(_ manager: CLLocationManager, didFailWithError error: Error) {
        continuation?.resume(returning: nil)
        continuation = nil
    }
}

/// Turns coordinates into a short place label such as "Meram, Konya" or "Lahore".
enum PlaceNamer {
    static let maxLength = 26

    static func describe(_ loc: CLLocation, locale: Locale) async -> (name: String?, country: String?) {
        guard let a = try? await CLGeocoder().reverseGeocodeLocation(loc, preferredLocale: locale).first else { return (nil, nil) }
        func clean(_ s: String?) -> String? {
            guard let t = s?.trimmingCharacters(in: .whitespaces), !t.isEmpty, !t.allSatisfy({ $0.isNumber }) else { return nil }
            return t
        }
        let country = a.isoCountryCode?.uppercased()
        let locality = clean(a.locality)
        let district = clean(a.subAdministrativeArea)
        let region = clean(a.administrativeArea)
        // In Türkiye the district (ilçe) is what people say; elsewhere the town or city.
        let primary = country == "TR" ? (district ?? locality) : (locality ?? district)
        var name: String?
        if primary == nil {
            name = region ?? clean(a.country)
        } else if let r = region, r.lowercased() != primary!.lowercased(), primary!.count + r.count + 2 <= maxLength {
            name = "\(primary!), \(r)"
        } else {
            name = primary
        }
        return (name.map(tidy), country)
    }

    static func tidy(_ name: String) -> String {
        var s = name.replacingOccurrences(of: " Mah.", with: "")
        s = s.replacingOccurrences(of: "\\s*\\(.*?\\)", with: "", options: .regularExpression).trimmingCharacters(in: .whitespaces)
        if s.count <= maxLength { return s }
        return String(s.split(separator: ",").first ?? Substring(s)).trimmingCharacters(in: .whitespaces).prefix(maxLength).description
    }
}

/// Direction and distance to the Kaaba.
enum Qibla {
    static let kaabaLat = 21.4225
    static let kaabaLng = 39.8262

    static func bearing(lat: Double, lng: Double) -> Double {
        let φ1 = lat * .pi / 180, φ2 = kaabaLat * .pi / 180
        let Δλ = (kaabaLng - lng) * .pi / 180
        let y = sin(Δλ)
        let x = cos(φ1) * tan(φ2) - sin(φ1) * cos(Δλ)
        let b = atan2(y, x) * 180 / .pi
        return (b + 360).truncatingRemainder(dividingBy: 360)
    }

    static func distanceKm(lat: Double, lng: Double) -> Double {
        CLLocation(latitude: lat, longitude: lng).distance(from: CLLocation(latitude: kaabaLat, longitude: kaabaLng)) / 1000
    }
}
