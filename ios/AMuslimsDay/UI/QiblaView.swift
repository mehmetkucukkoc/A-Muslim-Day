import SwiftUI
import CoreLocation

/// The phone's compass heading (true north when available).
final class HeadingSource: NSObject, ObservableObject, CLLocationManagerDelegate {
    @Published var heading: Double?
    private let manager = CLLocationManager()
    var available: Bool { CLLocationManager.headingAvailable() }

    override init() {
        super.init()
        manager.delegate = self
        manager.headingFilter = 1
    }
    func start() { if available { manager.startUpdatingHeading() } }
    func stop() { manager.stopUpdatingHeading() }

    func locationManager(_ manager: CLLocationManager, didUpdateHeading h: CLHeading) {
        heading = h.trueHeading >= 0 ? h.trueHeading : h.magneticHeading
    }
    func locationManagerShouldDisplayHeadingCalibration(_ manager: CLLocationManager) -> Bool { true }
}

struct QiblaView: View {
    @EnvironmentObject var model: TodayModel
    @Environment(\.dismiss) private var dismiss
    @StateObject private var compass = HeadingSource()

    var body: some View {
        let place = model.profile.place
        let bearing = place.map { Qibla.bearing(lat: $0.latitude, lng: $0.longitude) } ?? 0
        let distance = place.map { Qibla.distanceKm(lat: $0.latitude, lng: $0.longitude) } ?? 0
        let heading = compass.heading
        let delta = heading.map { ((bearing - $0).truncatingRemainder(dividingBy: 360) + 540).truncatingRemainder(dividingBy: 360) - 180 }
        let aligned = delta.map { abs($0) < 5 } ?? false
        ToolScaffold(title: L("qibla"), onBack: { dismiss() }) {
            if place == nil {
                NoteText(text: L("mosques_no_location")).padding(.top, 20)
            } else {
                KitCard {
                    ZStack {
                        Circle().fill(aligned ? Sky.tealBg : Sky.ground)
                        Circle().stroke(aligned ? Sky.teal : Sky.line, lineWidth: 2)
                        // The dial turns with the phone; the Kaaba marker sits at the Qibla bearing.
                        ZStack {
                            ForEach(0..<72) { i in
                                Rectangle().fill(Sky.muted.opacity(i % 18 == 0 ? 0.9 : 0.35))
                                    .frame(width: i % 18 == 0 ? 2 : 1, height: i % 18 == 0 ? 14 : 7)
                                    .offset(y: -128).rotationEffect(.degrees(Double(i) * 5))
                            }
                            Text("N").font(.system(size: 14, weight: .bold)).foregroundColor(Sky.critical).offset(y: -104)
                            Image(systemName: "cube.fill").font(.system(size: 26)).foregroundColor(aligned ? Sky.teal : Sky.ink)
                                .offset(y: -100).rotationEffect(.degrees(bearing))
                        }
                        .rotationEffect(.degrees(-(heading ?? 0)))
                        .animation(.easeOut(duration: 0.25), value: heading)
                        Image(systemName: "location.north.fill").font(.system(size: 44)).foregroundColor(aligned ? Sky.teal : Sky.amber)
                    }
                    .frame(width: 280, height: 280)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 8)
                    Text(compass.available ? L(aligned ? "qibla_aligned" : "qibla_turn_kaaba") : L("qibla_no_sensor"))
                        .font(.system(size: 16, weight: .semibold)).foregroundColor(aligned ? Sky.teal : Sky.ink)
                        .multilineTextAlignment(.center).frame(maxWidth: .infinity)
                }
                HStack(spacing: 12) {
                    InfoTile(label: L("qibla_angle_label"), value: "\(Int(bearing.rounded()))°")
                    InfoTile(label: L("qibla_distance_label"), value: "\(Int(distance.rounded()).formatted()) km")
                }
                .padding(.horizontal, 16).padding(.vertical, 6)
                if compass.available { NoteText(text: L("qibla_calibrate")) }
            }
        }
        .onAppear { compass.start() }
        .onDisappear { compass.stop() }
        .onChange(of: aligned) { a in if a { UINotificationFeedbackGenerator().notificationOccurred(.success) } }
    }
}

private struct InfoTile: View {
    let label: String
    let value: String
    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(label).font(.system(size: 12)).foregroundColor(Sky.muted)
            Text(value).font(.system(size: 22, weight: .semibold, design: .serif)).foregroundColor(Sky.ink)
        }
        .padding(16).frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 20).fill(Sky.card))
        .overlay(RoundedRectangle(cornerRadius: 20).stroke(Sky.line.opacity(0.7)))
    }
}
