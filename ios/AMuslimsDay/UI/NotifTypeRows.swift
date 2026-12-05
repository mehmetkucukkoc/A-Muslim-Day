import SwiftUI

/// Which kinds of reminders arrive; folded by default since most people keep the defaults.
struct NotifTypeRows: View {
    @State private var open = false
    @State private var tick = 0

    var body: some View {
        let on = NotifType.allCases.filter { $0.enabled }.count
        VStack(spacing: 0) {
            Button { withAnimation { open.toggle() } } label: {
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(L("nt_title")).font(.system(size: 15)).foregroundColor(Sky.ink)
                        Text(L("nt_on_count", on, NotifType.allCases.count)).font(.system(size: 13)).foregroundColor(Sky.muted)
                    }
                    Spacer()
                    Image(systemName: open ? "chevron.up" : "chevron.down").foregroundColor(Sky.muted)
                }
                .padding(16)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            if open {
                Text(L("nt_subtitle")).font(.system(size: 13)).foregroundColor(Sky.muted)
                    .frame(maxWidth: .infinity, alignment: .leading).padding(.horizontal, 16).padding(.bottom, 4)
                ForEach(NotifType.allCases) { t in
                    Toggle(isOn: Binding(get: { _ = tick; return t.enabled }, set: { v in
                        t.enabled = v; tick += 1
                        Task { await Notifier.rescheduleAll() }
                    })) {
                        Text(L(t.title)).font(.system(size: 15)).foregroundColor(Sky.ink)
                    }
                    .tint(Sky.ink)
                    .padding(.horizontal, 16).padding(.vertical, 8)
                }
                .padding(.bottom, 8)
            }
        }
        .id(tick)
    }
}
