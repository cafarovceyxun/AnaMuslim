//
//  PrayerSnapshot.swift
//  PrayerWidget
//
//  The widget renders content the app already prepared. Nothing here computes prayer times or
//  translates anything: the shared Kotlin layer writes a finished snapshot into the App Group
//  (`PrayerWidgetSnapshot.kt`), so labels arrive in the app's language rather than the device's,
//  and the extension stays free of the shared framework.
//

import Foundation

struct PrayerSnapshot: Codable {
    struct Item: Codable, Identifiable {
        let label: String
        let clock: String
        let atMillis: Int64
        let icon: String
        /// Sunrise is not a prayer, and the user can switch individual times off — only these
        /// take part in "which one is next".
        let countsAsNext: Bool

        var id: Int64 { atMillis }
        var date: Date { Date(timeIntervalSince1970: Double(atMillis) / 1000.0) }
    }

    struct Day: Codable {
        let dateIso: String
        let dateLine: String
        let items: [Item]
        /// Set only when the user wants the hijri day to change at sunset.
        var eveningDateLine: String? = nil
        var sunsetMillis: Int64? = nil
        /// Duha, the middle of the night and its last third, for the sky widget.
        var marks: [Mark]? = nil
    }

    struct Mark: Codable {
        let label: String
        let clock: String
        let atMillis: Int64
    }

    let generatedAtMillis: Int64
    let placeName: String
    let title: String
    let noLocationLabel: String
    let remainingLabel: String
    /// Optional: a snapshot written by an older app version does not carry them.
    var eastLabel: String? = nil
    var westLabel: String? = nil
    let days: [Day]
    /// The night still running before the first day's Fajr; its own day is not in the snapshot.
    var openingMarks: [Mark]? = nil

    var hasTimes: Bool { days.contains { !$0.items.isEmpty } }

    /// Every time across every day, ordered — the timeline and the "next" lookup both walk this.
    var allItems: [Item] { days.flatMap(\.items).sorted { $0.atMillis < $1.atMillis } }

    /// The day whose times are shown at `date`; falls back to the first day the snapshot carries.
    func day(containing date: Date) -> Day? {
        days.last { day in
            guard let first = day.items.first else { return false }
            return first.date <= date
        } ?? days.first
    }

    /// The date changes at 00:00 (or at sunset), while the times above stay on the old day until
    /// Fajr, so the line is looked up by the calendar day.
    func dateLine(at date: Date) -> String {
        let parts = Calendar(identifier: .gregorian).dateComponents([.year, .month, .day], from: date)
        let iso = String(format: "%04d-%02d-%02d", parts.year ?? 0, parts.month ?? 0, parts.day ?? 0)
        guard let day = days.first(where: { $0.dateIso == iso }) ?? day(containing: date) else { return "" }

        if let evening = day.eveningDateLine, let sunset = day.sunsetMillis,
           date.timeIntervalSince1970 * 1000 >= Double(sunset) {
            return evening
        }
        return day.dateLine
    }

    /// Marks for the day returned by `day(containing:)`.
    func marks(at date: Date) -> [Mark] {
        if let fajr = days.first?.items.first?.date, date < fajr, let openingMarks, !openingMarks.isEmpty {
            return openingMarks
        }
        return day(containing: date)?.marks ?? []
    }

    func next(after date: Date) -> Item? {
        allItems.first { $0.countsAsNext && $0.date > date }
    }
}

enum PrayerSnapshotStore {
    /// Must match `IosPrayerWidgetBridge.APP_GROUP_ID` and both entitlements files.
    static let appGroupId = "group.com.cafarovceyxun.anamuslim"
    static let snapshotKey = "prayer_widget_snapshot"

    static func load() -> PrayerSnapshot? {
        guard
            let defaults = UserDefaults(suiteName: appGroupId),
            let raw = defaults.string(forKey: snapshotKey),
            let data = raw.data(using: .utf8)
        else { return nil }

        return try? JSONDecoder().decode(PrayerSnapshot.self, from: data)
    }

    /// Shown in the widget gallery before the app has ever run. The times sit at their real place in
    /// the day (and there is a second day), so "next" and the sun circle agree with the clocks.
    static var placeholder: PrayerSnapshot {
        let midnight = Int64(Calendar.current.startOfDay(for: Date()).timeIntervalSince1970 * 1000)
        func at(_ day: Int, _ hour: Int, _ minute: Int) -> Int64 {
            midnight + Int64((day * 24 + hour) * 60 + minute) * 60_000
        }
        func clock(_ hour: Int, _ minute: Int) -> String {
            String(format: "%02d:%02d", hour % 24, minute)
        }

        let times: [(String, String, Int, Int)] = [
            ("Fəcr", "fajr", 5, 29), ("Günəş", "sunrise", 6, 30), ("Zöhr", "dhuhr", 12, 55),
            ("Əsr", "asr", 16, 31), ("Axşam", "maghrib", 19, 20), ("İşa", "isha", 20, 20),
        ]
        let marks: [(String, Int, Int)] = [
            ("Duha", 6, 45), ("Gecə yarısı", 24, 25), ("Son üçdə bir", 26, 6),
        ]

        let days = (0..<2).map { day in
            PrayerSnapshot.Day(
                dateIso: "",
                dateLine: "",
                items: times.map { label, icon, hour, minute in
                    PrayerSnapshot.Item(
                        label: label,
                        clock: clock(hour, minute),
                        atMillis: at(day, hour, minute),
                        icon: icon,
                        countsAsNext: icon != "sunrise"
                    )
                },
                marks: marks.map { label, hour, minute in
                    PrayerSnapshot.Mark(label: label, clock: clock(hour, minute), atMillis: at(day, hour, minute))
                }
            )
        }

        return PrayerSnapshot(
            generatedAtMillis: midnight,
            placeName: "",
            title: "Namaz vaxtları",
            noLocationLabel: "Yer seçin",
            remainingLabel: "qaldı",
            eastLabel: "Məşriq",
            westLabel: "Məğrib",
            days: days
        )
    }
}
