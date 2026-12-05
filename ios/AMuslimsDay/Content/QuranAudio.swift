import Foundation
import AVFoundation
import MediaPlayer

/// The reciters, with the same everyayah.com recordings as the Android app.
enum Qari: String, CaseIterable, Identifiable {
    case alafasy, abdulsamad, ghamdi, muaiqly
    var id: String { rawValue }
    var displayName: String {
        switch self {
        case .alafasy: return "Mişari Râşid el-Afâsî"
        case .abdulsamad: return "Abdülbâsit Abdüssamed"
        case .ghamdi: return "Sâad el-Gâmidî"
        case .muaiqly: return "Mâhir el-Muaykılî"
        }
    }
    var baseUrl: String {
        switch self {
        case .alafasy: return "https://everyayah.com/data/Alafasy_128kbps/"
        case .abdulsamad: return "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/"
        case .ghamdi: return "https://everyayah.com/data/Ghamadi_40kbps/"
        case .muaiqly: return "https://everyayah.com/data/MaherAlMuaiqly128kbps/"
        }
    }
    /// Verse 0 is the bismillah (recorded as 001001).
    func url(_ surah: Int, _ verse: Int) -> URL {
        let s = verse == 0 ? "001" : String(format: "%03d", surah)
        let v = verse == 0 ? "001" : String(format: "%03d", verse)
        return URL(string: "\(baseUrl)\(s)\(v).mp3")!
    }
}

/// Verse-by-verse recitation that runs on into the next verse and the next surah, also with the
/// screen locked (background audio), with the lock-screen controls.
@MainActor
final class QuranAudio: ObservableObject {
    static let shared = QuranAudio()

    @Published var qari: Qari {
        didSet { UserDefaults.standard.set(qari.rawValue, forKey: "core_audio.qari") }
    }
    @Published private(set) var surah: Int?
    @Published private(set) var verse: Int?
    @Published private(set) var playing = false
    @Published private(set) var loading = false

    private var player: AVPlayer?
    private var endObserver: NSObjectProtocol?
    private var statusObserver: NSKeyValueObservation?
    private var remoteReady = false

    private init() {
        qari = Qari(rawValue: UserDefaults.standard.string(forKey: "core_audio.qari") ?? "") ?? .alafasy
    }

    var active: Bool { surah != nil }

    func play(_ s: Int, _ v: Int) {
        if surah == s && verse == v {
            playing ? pause() : resume()
            return
        }
        start(s, v)
    }

    func start(_ s: Int, _ v: Int) {
        setupSession()
        surah = s
        verse = v
        loading = true
        let item = AVPlayerItem(url: qari.url(s, v))
        if player == nil { player = AVPlayer() }
        player?.replaceCurrentItem(with: item)
        statusObserver = item.observe(\.status, options: [.new]) { [weak self] it, _ in
            Task { @MainActor in
                guard let self else { return }
                if it.status == .readyToPlay { self.loading = false }
                if it.status == .failed { self.loading = false; self.playing = false }
            }
        }
        if let o = endObserver { NotificationCenter.default.removeObserver(o) }
        endObserver = NotificationCenter.default.addObserver(forName: .AVPlayerItemDidPlayToEndTime, object: item, queue: .main) { [weak self] _ in
            Task { @MainActor in self?.advance() }
        }
        player?.play()
        playing = true
        updateNowPlaying()
    }

    func pause() { player?.pause(); playing = false; updateNowPlaying() }
    func resume() {
        guard player?.currentItem != nil else { if let s = surah { start(s, verse ?? 1) }; return }
        setupSession(); player?.play(); playing = true; updateNowPlaying()
    }

    func stop() {
        player?.pause()
        player?.replaceCurrentItem(with: nil)
        playing = false; loading = false
        surah = nil; verse = nil
        MPNowPlayingInfoCenter.default().nowPlayingInfo = nil
        // Closing ends the session: the lock-screen player goes away and other audio may resume.
        try? AVAudioSession.sharedInstance().setActive(false, options: .notifyOthersOnDeactivation)
    }

    func next() {
        guard let s = surah, let v = verse, let count = QuranStore.shared.surah(s)?.verseCount else { return }
        if v < count { start(s, v + 1) }
    }

    func previous() {
        guard let s = surah, let v = verse, v > 1 else { return }
        start(s, v - 1)
    }

    /// Goes on to the next verse; after the last verse, the next surah (with its bismillah).
    private func advance() {
        guard let s = surah, let v = verse else { return }
        let count = QuranStore.shared.surah(s)?.verseCount ?? 0
        if v < count {
            start(s, v + 1)
        } else if s < 114 {
            start(s + 1, (s + 1 == 9) ? 1 : 0)
        } else {
            stop()
        }
    }

    private func setupSession() {
        try? AVAudioSession.sharedInstance().setCategory(.playback, mode: .spokenAudio)
        try? AVAudioSession.sharedInstance().setActive(true)
        if remoteReady { return }
        remoteReady = true
        let c = MPRemoteCommandCenter.shared()
        c.playCommand.addTarget { [weak self] _ in Task { @MainActor in self?.resume() }; return .success }
        c.pauseCommand.addTarget { [weak self] _ in Task { @MainActor in self?.pause() }; return .success }
        c.nextTrackCommand.addTarget { [weak self] _ in Task { @MainActor in self?.next() }; return .success }
        c.previousTrackCommand.addTarget { [weak self] _ in Task { @MainActor in self?.previous() }; return .success }
        c.stopCommand.addTarget { [weak self] _ in Task { @MainActor in self?.stop() }; return .success }
    }

    private func updateNowPlaying() {
        guard let s = surah else { return }
        let name = QuranStore.info(s).name
        MPNowPlayingInfoCenter.default().nowPlayingInfo = [
            MPMediaItemPropertyTitle: "\(name) · \(L("q_verse_fmt", verse ?? 1))",
            MPMediaItemPropertyArtist: qari.displayName,
            MPNowPlayingInfoPropertyPlaybackRate: playing ? 1.0 : 0.0
        ]
    }
}
