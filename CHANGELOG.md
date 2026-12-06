# Changelog

**English** · [Azərbaycanca](CHANGELOG.az.md)

User-visible changes, release by release. The short "What's new" texts submitted
to the stores live under `fastlane/metadata/`; the complete feature reference is
[FEATURES.md](FEATURES.md).

---

## 2026.11.15 — 2026-11-15

Android and iOS. Version 2026.10.29 was never released; its changes are included here.

### Added

- **Listen to hadith.** Hadith are read aloud in Azerbaijani by a voice that runs
  on the phone itself, so it works offline. The voice model is downloaded once.
- **New logo and app icon.**
- **A translation step on first launch** that downloads the translation, the
  hadith library and word-by-word data with one tap.
- The qibla map shows which way the phone is facing.

### Changed

- Search finds long pasted passages and tolerates small spelling differences.
- Sharing a verse or hadith is one step: text, image or clipboard.
- New hadith and translation corrections arrive sooner, including after the app
  has spent a long time in the background (the check now runs hourly instead of
  once a day).

### Fixed

- Some reciters' audio would not load.

---

## 2026.10.17 — 2026-10-17

iOS. On Android the same changes shipped with 2026.11.15.

### Added

- **Recitation player widget** for the home screen: play, pause, and move between
  verses and suras.
- **Azerbaijani word by word.**
- Stories can be liked, by double-tapping the middle or tapping the heart.
- The Hajj guide gained a "Who performs Hajj" section.

### Changed

- Story videos are sharper, and a video you have already watched starts at once.
- The hadith "Allah has ninety-nine names" opens the Asma-ul-Husna list.
- The backend moved to the project's own server, for a faster and more reliable
  connection.
- Corrections in the Hajj and prayer guides.

---

## 2026.10.05 — 2026-10-05

### Added

- **Prayer guide** — wudu, ghusl and tayammum with illustrations; the adhan and
  the steps of the prayer; congregational, Friday and Eid prayers; voluntary and
  funeral prayers. Each step comes with its hadith.
- **Hajj and Umrah guide** — the steps day by day, ihram, the miqats, and a counter
  for tawaf and sa'y.
- A counter for multi-part duas, and new icons for the prayer widget.

### Changed

- Search on the hadith screens now covers every hadith.
- Swipe the verse or hadith sheet sideways to move to the next search result.

---

## 2026.09.19 — 2026-09-19

### Added

- **Duas and the Names of Allah** — two new sections with search, bookmarks,
  notes, sharing and export as an image.
- Notifications for the morning and evening adhkar.
- Continue reading, a ✓ read mark, a topic navigator and multi-part duas.
- A scope filter in search and a find-on-page bar in the reader. The yellow
  search highlight now works in the Qur'an too.

### Fixed

- Prayer notifications were silent in the store build.
- Home screen widgets could show each other's content after an update.
- Opening a different sura from the reader sometimes left the old one on screen.

---

## 2026.09.09 — 2026-09-09

Everything since 2026.08.13 on Android, and since 2026.09.01 on iOS.

### Added

- **Prayer times.** The day's six times — Fajr, sunrise, Dhuhr, Asr, Maghrib and
  Isha — on the home screen, on their own screen with a day-by-day view, and in
  an Android home-screen widget. Notifications can be turned on per prayer.
  Everything is computed **on the device**: no network call, no account, and the
  coordinates never leave the phone.
  - **Location** comes from GPS (approximate accuracy only), and the place is
    named by the operating system's own geocoder. Without GPS there is a bundled
    offline list of 3 500 cities, searchable without diacritics — typing `seki`
    finds *Şəki*, `moskva` finds *Moscow* — and coordinates can be typed by hand.
    On first launch the app quietly downloads an extended catalogue of 69 691
    places, which covers small towns and villages the bundled list omits; both
    lists stay fully offline once present.
  - **Calculation** uses a single method: 12° for Fajr and Isha (France / UOIF).
    The angles and a ±30-minute adjustment per prayer are in Settings.
  - **Altitude** can be switched on for places well above sea level (about four
    minutes at 460 m). It is off by default, because published calendars and the
    common prayer-time libraries all compute at sea level.
  - Above 54.5° north the sun never reaches 12° in midsummer, so Fajr and Isha
    are estimated by splitting the night; those times are marked `≈`.
  - **Places you use are remembered.** Every location you set — from GPS or the
    list — is kept, so switching back after a trip is one tap.
  - A **warning stays on the screen** until the permissions the feature needs are
    granted, naming the one that is missing instead of failing silently.
  - **Notification sounds.** Five to pick from — the "Hadi namaza" call (said
    twice), a short Arabic voice alert, a melodic ringtone, a classic phone ring
    and a low buzz — beside the device's own sound and silence. Each one can be
    heard before it is chosen, and a choice can be applied to every prayer at
    once.
  - **Jumu'ah** is kept apart from Friday's Dhuhr, both in the list and in its
    notification.
  - **Reminders before and after.** A notification a set number of minutes ahead
    of a prayer, and a follow-up a set number of minutes after it began.
  - **Home-screen widgets on iOS too** — the next prayer with a live countdown,
    and the whole day's times. The Android widget gained a variant carrying the
    app logo, and a slider for how solid it looks over the wallpaper.

- **Azerbaijani translation audio.** The Qur'an translation is now voiced in full
  (all 114 chapters) and downloadable from the app. The player gained an audio
  source control (Arabic only · translation only · both), the reciter sheet a
  "Translation voice" section, and the download screen its own section. Verse
  highlighting follows the translation too; on iOS playback runs as a
  verse-by-verse clip queue.
- **Arabic interface.** A fifth app language; selecting it turns the whole layout
  right-to-left, while Azerbaijani hadith and translation text keeps its own
  script direction.
- **Book mode for hadith.** Hadith flow as continuous book text instead of cards,
  toggled from the index.
- **Volume outline sheet.** The whole tree of books, chapters and sub-chapters,
  with expand-all, collapse-all and an introduction entry.
- **Pinch to resize text.** In the reader, two fingers scale the translation and
  three fingers the Arabic text.
- **A settings sheet of the reader's own**, plus a **default reading mode** —
  which layout the reader opens in from the index, bookmarks and history ("last
  used" included).
- **App text size.** One slider scales the interface text; the Qur'an and hadith
  text stay on their own settings.
- **Swipe between tabs** in the bottom navigation, with transition animations.
- **A setting to show or hide the verse-of-the-day card** on the home screen.
- **Suggestions board.** Send an idea or report a problem from Settings, vote on
  what other people asked for, and follow each one through "open", "planned" and
  "done". Submissions are reviewed before anyone else sees them and carry **no
  identifier of any kind**; the receipt that lets you track your own is kept on
  your device.
- **Stories on the home screen.** The day's verse or hadith and newly added
  features appear as tappable circles and play full screen, with photos and video
  where there are any.
- **Home layout.** Which sections the home screen shows, and in what order, is now
  a setting of its own.
- **Book mode for the Qur'an reader.** The verse-by-verse reader can be laid out
  as mushaf pages and turned page by page, keeping the verse you were on.
- **Page-turn animations.** Six styles — standard, fade, zoom, depth, book and
  cube — for both readers; hadith chapters now turn as real pages, and the
  page keys carry on into the next chapter at the end of one.
- **Narration picker for hadith**, for hadith that carry several narrations.
- **A rating prompt**, shown once the app has been used for a while, plus a "Rate
  the app" row in settings. It never asks for a particular number of stars.

- **A backup that carries everything.** The export file used to hold Qur'an
  bookmarks and a hand-listed set of settings, so a new phone quietly lost hadith
  bookmarks, both reading histories, the theme colour and the home layout. It now
  carries the whole of your settings and leaves out only what belongs to the old
  device. Importing the same file twice no longer doubles your bookmarks, and
  files written by the previous version still open.
- **More to the share image.** The text colour can be set by hand — a hue and a
  shade ruler, with white and black shortcuts — or left on "Auto", which reads the
  photo's brightness and picks light or dark text. The preview zooms with two
  fingers without changing what is saved, the card holds portrait while the editor
  is open, and format, darkening and translation style (sans, serif, mono) are
  choices of their own.
- **Hadith reading aids.** The current chapter's name floats at the top of the
  screen while you scroll, a thin line along the bottom edge shows how much of the
  chapter is left, and narrations can be paired so each translation sits under its
  own Arabic.
- **Share as text or as image** from the same sheet, with a row that copies the
  text.

### Changed

- The **verse/hadith of the day card** was rebuilt: translation first, Arabic
  below, and it now honours the hadith reader's font and size settings.
- The **settings screen** was regrouped into "Reading", "Both readers" and "All
  settings".
- **Hadith editor** (maintainers): the `1§ 2§ 3§ 4§` clipboard format fills
  several hadith at once, which can be added or removed by hand and saved as one
  batch.
- The **verse of the day** became a queue with several slots a day, so more than
  one verse or hadith can be published for the same date; reminders follow the
  queue (on iOS the upcoming ones are handed to the system in advance).
- The **store QR code is on by default** on shared cards; the "Content" tool
  switches it off.
- The **first-run screens** gained a notification step, and say plainly when the
  system will not ask a second time.

### Fixed

- **Arabic search**: text copied straight out of the mushaf — waqf signs and
  small letters included — returns results again (it used to come back empty).
- **Page-turn keys**: the keyboard's PAGE UP / PAGE DOWN and the S Pen button now
  turn pages reliably in the reader.
- **The verse-of-the-day card no longer disappears offline** — the last fetched
  content is shown, and stale content from a previous day is not.
- Azerbaijani text is no longer mirrored in the Arabic interface (numbers and
  punctuation swapping ends).
- **Recitation no longer stops when the screen goes off** (Android). The player
  held the process alive but not the CPU and radio, so the next read over the
  network never finished and playback ended silently.
- **The mini player and the play button survive a restart** — the last chapter
  and verse are restored instead of disappearing when the app is reopened.
- **Sharing and the store link work on iOS too**; both rows were hidden while the
  App Store listing was still unpublished.
- **A hadith chapter sometimes opened at its last hadith** instead of the first:
  while the text was still loading, the list anchored itself to the navigation
  buttons at the end.
- **A newly added hadith showed up only after the app was closed and reopened**
  (iOS).
- **A recitation download that stopped halfway now says so**, and opening the
  reciter again fetches the chapters that are missing.

---

## Earlier releases

Notes for releases predating this file live on the store listings:
[Google Play](https://play.google.com/store/apps/details?id=com.cafarovceyxun.anamuslim)
and the [App Store](https://apps.apple.com/az/app/id6799231138) (first iOS
release: 2026-08-15). The "What's new" texts submitted to Play are kept under
`fastlane/metadata/android/<language>/changelogs/`.
