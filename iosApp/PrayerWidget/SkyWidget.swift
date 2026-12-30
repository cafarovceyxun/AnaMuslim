//
//  SkyWidget.swift
//  PrayerWidget
//
//  «Səma və günəş dairəsi»: the counterpart of the home screen card and of Android's sky widget.
//
//  The extension does not link the shared framework, so the geometry of `SunCircleGeometry.kt`
//  (`sunTurn`, `skyPhase`, `skyColors`, `placeSunLabels`) is repeated here. Change both together.
//

import SwiftUI
import WidgetKit

struct SkyWidget: Widget {
    let kind = "PrayerSkyWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: SkyTimelineProvider()) { entry in
            SkyWidgetView(entry: entry)
        }
        .configurationDisplayName(LocalizedStringKey("widget.sky.title"))
        .description(LocalizedStringKey("widget.sky.description"))
        .supportedFamilies([.systemMedium, .systemLarge])
    }
}

/// The sun moves, so unlike the other prayer widgets this one also needs entries between prayers.
struct SkyTimelineProvider: TimelineProvider {
    private let step: TimeInterval = 20 * 60
    private let horizon: TimeInterval = 24 * 3600

    func placeholder(in context: Context) -> PrayerEntry {
        PrayerEntry(date: Date(), snapshot: PrayerSnapshotStore.placeholder)
    }

    func getSnapshot(in context: Context, completion: @escaping (PrayerEntry) -> Void) {
        // The gallery shows the user's own times and language as soon as the app has written them.
        let stored = PrayerSnapshotStore.load().flatMap { $0.hasTimes ? $0 : nil }
        let snapshot = stored ?? PrayerSnapshotStore.placeholder
        completion(PrayerEntry(date: Date(), snapshot: snapshot))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<PrayerEntry>) -> Void) {
        let now = Date()
        guard let snapshot = PrayerSnapshotStore.load(), snapshot.hasTimes else {
            let entry = PrayerEntry(date: now, snapshot: PrayerSnapshotStore.load())
            completion(Timeline(entries: [entry], policy: .after(now.addingTimeInterval(3600))))
            return
        }

        let end = now.addingTimeInterval(horizon)
        var dates = Array(stride(from: now, to: end, by: step))
        dates += snapshot.allItems.map(\.date).filter { $0 > now && $0 < end }

        let entries = dates.sorted().map { PrayerEntry(date: $0, snapshot: snapshot) }
        completion(Timeline(entries: entries, policy: .atEnd))
    }
}

// MARK: - Geometry

enum SunCircle {
    static let dayMillis: Double = 24 * 3600 * 1000

    /// 0 sunrise (left), 0.25 noon (top), 0.5 sunset (right), 0.75 the middle of the night.
    static func turn(_ at: Int64, sunrise: Int64, sunset: Int64) -> Double {
        let day = min(max(Double(sunset - sunrise), 1), dayMillis - 1)
        var since = Double(at - sunrise).truncatingRemainder(dividingBy: dayMillis)
        if since < 0 { since += dayMillis }
        return since < day ? 0.5 * since / day : 0.5 + 0.5 * (since - day) / (dayMillis - day)
    }

    static func direction(_ turn: Double) -> CGVector {
        let angle = 2 * Double.pi * turn
        return CGVector(dx: -cos(angle), dy: -sin(angle))
    }

    /// Which part of the day the background belongs to.
    static func phase(current: String?, turn: Double) -> String {
        guard let current else { return "isha" }
        return current == "sunrise" && (0.08...0.5).contains(turn) ? "dhuhr" : current
    }

    static func sky(_ phase: String) -> [Color] {
        let stops: [UInt32]
        switch phase {
        case "fajr": stops = [0x141D49, 0x463C78, 0x93506A]
        case "sunrise": stops = [0x2C4A80, 0x80567C, 0xAE573C]
        case "dhuhr": stops = [0x0F5490, 0x2270A0]
        case "asr": stops = [0x28577F, 0x6A6247, 0x93601F]
        case "maghrib": stops = [0x30275A, 0x863250, 0xAE472B]
        default: stops = [0x090F2A, 0x1B2756]
        }
        return stops.map { mix($0, 0x006E45, 0.15) }
    }

    static let sun = mix(0xFFCF66, 0, 0)
    static let setSun = mix(0xFFCF66, 0x1B2756, 0.35)
    static let nextInk = mix(0x141D49, 0, 0)

    private static func mix(_ a: UInt32, _ b: UInt32, _ share: Double) -> Color {
        func part(_ shift: UInt32) -> Double {
            let from = Double((a >> shift) & 0xFF), to = Double((b >> shift) & 0xFF)
            return (from + (to - from) * share) / 255
        }
        return Color(red: part(16), green: part(8), blue: part(0))
    }

    /// Centres of the labels, relative to the centre of the circle.
    static func place(turns: [Double], sizes: [CGSize], radius: CGFloat, halfWidth: CGFloat) -> [CGPoint] {
        let gap: CGFloat = 9, spacing: CGFloat = 5
        var at = zip(turns, sizes).map { turn, size -> CGPoint in
            let d = direction(turn)
            return CGPoint(
                x: d.dx * (radius + gap + size.width / 2),
                y: d.dy * (radius + gap + size.height / 2)
            )
        }

        func clamp() {
            for i in at.indices {
                let limit = max(halfWidth - sizes[i].width / 2, 0)
                at[i].x = min(max(at[i].x, -limit), limit)
            }
        }

        let side = radius / 2
        let right = at.indices.filter { at[$0].x > side }
        let left = at.indices.filter { at[$0].x < -side }
        let bottom = at.indices.filter { abs(at[$0].x) <= side && at[$0].y > 0 }

        func spread(_ group: [Int], _ axis: WritableKeyPath<CGPoint, CGFloat>, _ extent: (Int) -> CGFloat) {
            let sorted = group.sorted { at[$0][keyPath: axis] < at[$1][keyPath: axis] }
            for _ in 0..<12 {
                for (a, b) in zip(sorted, sorted.dropFirst()) {
                    let overlap = (extent(a) + extent(b)) / 2 - (at[b][keyPath: axis] - at[a][keyPath: axis])
                    if overlap > 0 {
                        at[a][keyPath: axis] -= overlap / 2
                        at[b][keyPath: axis] += overlap / 2
                    }
                }
            }
        }
        spread(right, \.y) { sizes[$0].height }
        spread(left, \.y) { sizes[$0].height }
        spread(bottom, \.x) { sizes[$0].width + spacing }

        /// A label pushed aside must not land on the ring.
        func keepOutside(_ ring: CGFloat) {
            for i in at.indices {
                let x = max(abs(at[i].x) - sizes[i].width / 2, 0)
                let y = max(abs(at[i].y) - sizes[i].height / 2, 0)
                if x * x + y * y >= ring * ring { continue }
                if abs(at[i].x) > abs(at[i].y) {
                    at[i].x = ((ring * ring - y * y).squareRoot() + sizes[i].width / 2) * (at[i].x < 0 ? -1 : 1)
                } else {
                    at[i].y = ((ring * ring - x * x).squareRoot() + sizes[i].height / 2) * (at[i].y < 0 ? -1 : 1)
                }
            }
        }

        for _ in 0..<24 {
            keepOutside(radius + gap / 2)
            clamp()
            var moved = false
            for a in at.indices {
                for b in at.indices where b > a {
                    let x = (sizes[a].width + sizes[b].width) / 2 + spacing - abs(at[a].x - at[b].x)
                    let y = (sizes[a].height + sizes[b].height) / 2 - abs(at[a].y - at[b].y)
                    if x <= spacing || y <= 0.5 { continue }
                    moved = true
                    if x < y {
                        let shift = x / 2 * (at[a].x <= at[b].x ? 1 : -1)
                        at[a].x -= shift
                        at[b].x += shift
                    } else {
                        let shift = y / 2 * (at[a].y <= at[b].y ? 1 : -1)
                        at[a].y -= shift
                        at[b].y += shift
                    }
                }
            }
            if !moved { return at }
        }
        clamp()
        return at
    }
}

// MARK: - View

/// Everything one entry shows, resolved from the snapshot.
struct SkyFace {
    struct Label {
        let name: String
        let clock: String
        let turn: Double
        let isMark: Bool
        let isNext: Bool
    }

    let labels: [Label]
    let sun: Double
    let phase: String
    let next: PrayerSnapshot.Item
    /// The nearest three times of the timetable, reaching into tomorrow when the day runs out.
    let upcoming: [PrayerSnapshot.Item]
    let date: Date
    let east: String
    let west: String

    init?(snapshot: PrayerSnapshot, date: Date) {
        guard
            let day = snapshot.day(containing: date),
            let next = snapshot.next(after: date),
            let sunrise = day.items.first(where: { $0.icon == "sunrise" })?.atMillis,
            let sunset = day.items.first(where: { $0.icon == "maghrib" })?.atMillis
        else { return nil }

        let now = Int64(date.timeIntervalSince1970 * 1000)
        func turn(_ at: Int64) -> Double { SunCircle.turn(at, sunrise: sunrise, sunset: sunset) }

        self.next = next
        self.date = date
        upcoming = Array(snapshot.allItems.filter { $0.date > date }.prefix(3))
        sun = turn(now)
        phase = SunCircle.phase(current: snapshot.allItems.last { $0.date <= date }?.icon, turn: sun)
        east = snapshot.eastLabel ?? ""
        west = snapshot.westLabel ?? ""
        labels = day.items.map { item in
            let isNext = item.icon == next.icon
            return Label(
                name: item.label,
                // After Isha the next Fajr is tomorrow's and may differ by a minute.
                clock: isNext ? next.clock : item.clock,
                turn: turn(item.atMillis),
                isMark: false,
                isNext: isNext
            )
        } + snapshot.marks(at: date).map {
            Label(name: $0.label, clock: $0.clock, turn: turn($0.atMillis), isMark: true, isNext: false)
        }
    }
}

struct SkyWidgetView: View {
    @Environment(\.widgetFamily) private var family
    let entry: PrayerEntry

    var body: some View {
        let face = entry.snapshot.flatMap { SkyFace(snapshot: $0, date: entry.date) }

        Group {
            if let face, let snapshot = entry.snapshot {
                if family == .systemLarge {
                    SkyLarge(face: face, snapshot: snapshot)
                } else {
                    SkyMedium(face: face, snapshot: snapshot)
                }
            } else {
                Text(entry.snapshot?.noLocationLabel ?? "")
                    .font(.footnote)
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            }
        }
        // Unlike the other prayer widgets the background is ours: the sky is the content, so white
        // text is safe on it in light mode too.
        .containerBackground(for: .widget) {
            LinearGradient(
                colors: SunCircle.sky(face?.phase ?? "isha"),
                startPoint: .top,
                endPoint: .bottom
            )
        }
    }
}

/// The circle with every time written around it.
struct SkyLarge: View {
    let face: SkyFace
    let snapshot: PrayerSnapshot

    var body: some View {
        VStack(spacing: 4) {
            HStack {
                SkyCountdown(target: face.next.date, now: face.date, label: snapshot.remainingLabel)
                Spacer(minLength: 6)
                Text(snapshot.placeName)
                    .font(.system(size: 13))
                    .foregroundStyle(.white.opacity(0.92))
                    .lineLimit(1)
            }
            SunCircleCanvas(face: face, showsLabels: true)
        }
    }
}

/// Too low for labels all round: the circle on one side, the countdown and the next three times on
/// the other.
struct SkyMedium: View {
    let face: SkyFace
    let snapshot: PrayerSnapshot

    var body: some View {
        HStack(spacing: 14) {
            SunCircleCanvas(face: face, showsLabels: false)
                .aspectRatio(1, contentMode: .fit)

            VStack(alignment: .leading, spacing: 5) {
                SkyCountdown(target: face.next.date, now: face.date, label: snapshot.remainingLabel)
                Spacer(minLength: 0)
                ForEach(face.upcoming) { item in
                    HStack {
                        Text(item.label).lineLimit(1).minimumScaleFactor(0.8)
                        Spacer(minLength: 4)
                        Text(item.clock).fontWeight(.semibold).monospacedDigit()
                    }
                    .font(.system(size: 13))
                    .foregroundStyle(.white.opacity(0.92))
                }
                Spacer(minLength: 0)
                Text(snapshot.placeName)
                    .font(.system(size: 12))
                    .foregroundStyle(.white.opacity(0.75))
                    .lineLimit(1)
            }
        }
    }
}

private struct SkyCountdown: View {
    let target: Date
    /// The entry's own time: views are rendered ahead, so `Date()` says nothing about what is left.
    let now: Date
    let label: String

    /// The timer text takes all the width it is offered, which would push the word next to it away,
    /// so the width follows the number of digits: "11:24:10", "5:24:10" or "24:10".
    private var clockWidth: CGFloat {
        let left = target.timeIntervalSince(now)
        return 13 * (left >= 36_000 ? 4.9 : left >= 3_600 ? 4.2 : 3.1)
    }

    var body: some View {
        HStack(spacing: 4) {
            // No `.fixedSize()` here: it blanks the whole widget (docs/DEVELOPMENT.md, 2026-09-08).
            Text(timerInterval: min(Date(), target)...target, countsDown: true)
                .monospacedDigit()
                .lineLimit(1)
                .frame(maxWidth: clockWidth, alignment: .leading)
            Text(label).lineLimit(1)
        }
        .font(.system(size: 13, weight: .semibold))
        .foregroundStyle(.white)
    }
}

struct SunCircleCanvas: View {
    let face: SkyFace
    let showsLabels: Bool

    var body: some View {
        Canvas { context, size in draw(&context, size) }
            // East stays on the left in the Arabic interface as well.
            .environment(\.layoutDirection, .leftToRight)
            .accessibilityElement()
            .accessibilityLabel("\(face.next.label), \(face.next.clock)")
    }

    private struct Written {
        let name: GraphicsContext.ResolvedText
        let clock: GraphicsContext.ResolvedText
        let nameSize: CGSize
        let clockSize: CGSize
        let isNext: Bool

        var size: CGSize {
            CGSize(
                width: max(nameSize.width, clockSize.width) + (isNext ? 14 : 0),
                height: nameSize.height + clockSize.height + (isNext ? 6 : 2)
            )
        }
    }

    private func draw(_ context: inout GraphicsContext, _ size: CGSize) {
        let knob: CGFloat = 10
        var center = CGPoint(x: size.width / 2, y: size.height / 2)
        var radius = min(size.width, size.height) / 2 - knob
        var written: [Written] = []
        var points: [CGPoint] = []

        if showsLabels {
            let all = face.labels.map { write($0, context) }
            // Largest circle that fits together with its labels; the marks go first when it is tight.
            for candidate in [Array(all.indices), all.indices.filter { !face.labels[$0].isMark }] {
                let sizes = candidate.map { all[$0].size }
                let turns = candidate.map { face.labels[$0].turn }
                var r = radius
                while r >= 42 {
                    let at = SunCircle.place(turns: turns, sizes: sizes, radius: r, halfWidth: size.width / 2)
                    let top = min(-r - knob, zip(at, sizes).map { $0.y - $1.height / 2 }.min() ?? 0)
                    let bottom = max(r + knob, zip(at, sizes).map { $0.y + $1.height / 2 }.max() ?? 0)
                    let clear = zip(at, sizes).allSatisfy { point, box in
                        let x = max(abs(point.x) - box.width / 2, 0)
                        let y = max(abs(point.y) - box.height / 2, 0)
                        return x * x + y * y >= r * r
                    }
                    if clear && bottom - top <= size.height {
                        radius = r
                        center.y = (size.height - (bottom - top)) / 2 - top
                        written = candidate.map { all[$0] }
                        points = at
                        break
                    }
                    r -= 2
                }
                if !written.isEmpty { break }
            }
        }

        drawCircle(context, center, radius)
        drawHeadline(context, center, radius)

        for (item, point) in zip(written, points) {
            let box = CGRect(
                x: center.x + point.x - item.size.width / 2,
                y: center.y + point.y - item.size.height / 2,
                width: item.size.width,
                height: item.size.height
            )
            if item.isNext {
                context.fill(Path(roundedRect: box, cornerRadius: 10), with: .color(SunCircle.sun))
            }
            let top = box.minY + (item.isNext ? 3 : 1)
            context.draw(item.name, at: CGPoint(x: box.midX, y: top), anchor: .top)
            context.draw(item.clock, at: CGPoint(x: box.midX, y: top + item.nameSize.height), anchor: .top)
        }
    }

    private func write(_ label: SkyFace.Label, _ context: GraphicsContext) -> Written {
        let ink = label.isNext ? SunCircle.nextInk : Color.white.opacity(label.isMark ? 0.9 : 1)
        let name = context.resolve(
            Text(label.name).font(.system(size: label.isMark ? 11 : 12, weight: .medium)).foregroundStyle(ink)
        )
        let clock = context.resolve(
            Text(label.clock).font(.system(size: label.isMark ? 12 : 14, weight: .semibold)).foregroundStyle(ink)
        )
        let any = CGSize(width: 400, height: 100)
        return Written(
            name: name,
            clock: clock,
            nameSize: name.measure(in: any),
            clockSize: clock.measure(in: any),
            isNext: label.isNext
        )
    }

    private func drawCircle(_ context: GraphicsContext, _ center: CGPoint, _ radius: CGFloat) {
        func at(_ turn: Double, _ distance: CGFloat) -> CGPoint {
            let d = SunCircle.direction(turn)
            return CGPoint(x: center.x + d.dx * distance, y: center.y + d.dy * distance)
        }
        func dot(_ point: CGPoint, _ r: CGFloat) -> Path {
            Path(ellipseIn: CGRect(x: point.x - r, y: point.y - r, width: 2 * r, height: 2 * r))
        }
        func arc(_ from: Double, _ to: Double) -> Path {
            // Sampled rather than `addArc`: its clockwise flag is inverted in this coordinate space.
            Path { path in
                let steps = max(Int((to - from) * 180), 2)
                path.move(to: at(from, radius))
                for i in 1...steps { path.addLine(to: at(from + (to - from) * Double(i) / Double(steps), radius)) }
            }
        }

        context.fill(arc(0, 0.5), with: .color(.white.opacity(0.10)))
        context.fill(arc(0.5, 1), with: .color(.black.opacity(0.22)))
        context.stroke(dot(center, radius), with: .color(.white.opacity(0.34)), lineWidth: 3)
        context.stroke(arc(0, face.sun), with: .color(SunCircle.sun), style: StrokeStyle(lineWidth: 3, lineCap: .round))
        context.stroke(
            Path { $0.move(to: at(0, radius)); $0.addLine(to: at(0.5, radius)) },
            with: .color(.white.opacity(0.6)),
            lineWidth: 1.5
        )

        for label in face.labels {
            if label.isMark {
                context.stroke(
                    Path { $0.move(to: at(label.turn, radius - 4)); $0.addLine(to: at(label.turn, radius + 4)) },
                    with: .color(.white.opacity(0.85)),
                    style: StrokeStyle(lineWidth: 2, lineCap: .round)
                )
            } else {
                context.fill(dot(at(label.turn, radius), label.isNext ? 6 : 4), with: .color(.white))
            }
        }

        let sun = at(face.sun, radius)
        let below = face.sun > 0.5
        if !below { context.fill(dot(sun, 10), with: .color(SunCircle.sun.opacity(0.3))) }
        context.fill(dot(sun, 7), with: .color(below ? SunCircle.setSun : SunCircle.sun))
    }

    private func drawHeadline(_ context: GraphicsContext, _ center: CGPoint, _ radius: CGFloat) {
        let scale = min(max(radius / 60, 0.7), 1.8)
        let clock = context.resolve(
            Text(face.next.clock).font(.system(size: 27 * scale, weight: .semibold)).foregroundStyle(.white)
        )
        let clockHeight = clock.measure(in: CGSize(width: 400, height: 200)).height
        context.draw(clock, at: CGPoint(x: center.x, y: center.y - 3), anchor: .bottom)
        context.draw(
            Text(face.next.label).font(.system(size: 12 * scale, weight: .medium)).foregroundStyle(.white),
            at: CGPoint(x: center.x, y: center.y - 3 - clockHeight),
            anchor: .bottom
        )

        let small = Font.system(size: 10 * scale, weight: .medium)
        context.draw(
            Text(face.east).font(small).foregroundStyle(.white.opacity(0.9)),
            at: CGPoint(x: center.x - radius + 10, y: center.y + 3),
            anchor: .topLeading
        )
        context.draw(
            Text(face.west).font(small).foregroundStyle(.white.opacity(0.9)),
            at: CGPoint(x: center.x + radius - 10, y: center.y + 3),
            anchor: .topTrailing
        )
    }
}
