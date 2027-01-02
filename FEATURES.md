# AnaMuslim — Features

**English** · [Azərbaycanca](FEATURES.az.md)

The complete feature list of the app, area by area. The
[README](README.md#whats-in-it) carries a short summary; this document
is the full reference.

**Platform legend** — both platforms ship: Android on Google Play and iOS on the
App Store (released 2026-08-15). Unless a line is marked
otherwise, the feature is shared code and runs on both.

| Mark | Meaning |
| ---- | ------- |
| 🤖   | Android only (platform integration, no iOS counterpart yet) |
| 🌐   | Needs a network connection the first time (content download) |

---

## 1. Qur'an reader

### Reading modes

Four layouts, switchable from the reader's app bar without losing your place:

- **Verse by verse** — one verse per card: Arabic, translation, footnotes and a
  per-verse action row
- **Reading (mushaf)** — page-by-page continuous Arabic, laid out like a printed
  mushaf, with the page's chapter headers and Bismillah
- **Translation** — translation-focused paging
- **Translation (vertical)** — a single continuous scroll through the
  translation, for long uninterrupted reading

A **default reading mode** setting decides which layout the reader opens in from
the index, bookmarks and read history — "last used" included.

### Navigation

- Open the reader by **chapter (surah), juz, hizb or page**
- Reader index screen listing all 114 chapters, 30 juz, hizb quarters and 604
  mushaf pages, each with a text filter field
- In-reader navigator sheet: jump to any chapter → verse without leaving the page
- Footer navigator for the previous / next unit, and a pull-down gesture that
  reveals navigation from the top of the page
- Deep-link straight to a verse from other screens (search results, bookmarks,
  history, verse of the day, widgets)
- **Auto-scroll** with an adjustable speed slider and a gesture overlay for
  pausing and resuming
- Page turning with the **volume keys**, and support for external page-turner /
  S Pen keys 🤖
- Landscape and tablet layouts; on expanded windows the reader uses a wider
  two-pane-friendly arrangement
- **Pinch to resize** — two fingers scale the translation, three fingers the
  Arabic text; the result is written back to the reader's settings
- **A settings sheet of the reader's own** — script, text sizes and reading
  options without a trip to the settings screen

### Verse actions

Long-press or tap a verse marker for:

- Copy, share (text or image)
- Add or edit a **bookmark note**
- **Similar verses** — find other verses with matching or near-matching text
- **Hadiths about this verse** — also opens from the "Hadiths" button under the verse: hadiths
  on its revelation, hadiths that mention it, and those in the book chapter on this verse,
  each readable right there
- **Verse information** — the verse's page, juz, hizb and revelation data
- Set the verse as the **Verse of the Day**
- **Report a mistake** in the Arabic text or the translation

### Chapter info

Press and hold a surah in the list to see its verse count, pages and juz; the same line stands
at the top of the surah in the reader.

A dedicated page for each surah — its themes, place and circumstances of revelation,
order, names, verse count and a short overview 🌐; tapping a verse number in the overview
opens that verse. Available in all five app languages. The bar at the bottom lists the
**hadiths about the surah**, grouped by verse.

---

## 2. Arabic text and scripts

Five Qur'an scripts, selectable in **Settings → Scripts** with a live preview
tile for each:

| Script | Notes |
| ------ | ----- |
| **Uthmani (Hafs)** | Bundled — works offline from first launch |
| **King Fahd Complex V1** | Page-accurate KFQPC font, downloaded on demand 🌐 |
| **King Fahd Complex V2** | Page-accurate KFQPC font, downloaded on demand 🌐 |
| **King Fahd Complex V4 (Tajweed)** | Tajweed-coloured KFQPC pages 🌐 |
| **IndoPak** | 15-line and 16-line variants |

Additional text controls:

- **Tajweed colouring on the Uthmani script** — pronunciation rules coloured from
  a bundled colour atlas, toggleable, with palettes that adapt to light and dark
  themes
- **Arabic text can be switched off** entirely for translation-only reading
- **Independent text sizes** for Arabic and translation, each with its own
  multiplier
- KFQPC page fonts are cached per page and installed from a compressed archive,
  so only the pages you read are kept warm

---

## 3. Translation and word-by-word

- **Azerbaijani Qur'an translation (Mürşüd Yusifoğlu)** with per-verse notes,
  served from the project's own backend and stored for offline reading 🌐
- Additional translation sets in English, Russian and Turkish from the shared
  inventory 🌐
- **Translator parentheses** — hide them, or highlight them in a distinct colour,
  so added words are visually separable from the translated text
- **Word-by-word** mode: per-word meaning shown under the Arabic, with a
  tap-through detail sheet for each word. Word packs in **Azerbaijani**, **English**
  (translation + transliteration), **Russian** and **Turkish** 🌐
- **Per-word audio** — the Arabic recitation of each individual word,
  downloadable chapter by chapter or in one bulk download 🌐
- Footnotes rendered inline with a tap-to-expand presenter
- Translation downloads are managed per translation, with size and update state
  shown before you commit to the download

---

## 4. Hadith

- Hadith library organised as **volumes → books → chapters (bab) →
  sub-chapters**, browsable down to the individual hadith
- Every entry carries **Arabic text, Azerbaijani translation, source reference
  and notes**
- Download the whole library for offline reading 🌐, with its own storage entry
  and cleanup
- **Display settings sheet** dedicated to the hadith reader:
  - Arabic font: **Noto Naskh**, **Uthman Taha Naskh** or **Ayat** (default:
    Uthman Taha)
  - Independent Arabic and translation text sizes
  - Toggles for Arabic text, translation and source reference
- **Book mode** — hadith flow as continuous book text instead of cards, toggled
  from the index
- **Volume outline sheet** — the whole tree of books, chapters and sub-chapters,
  with expand-all / collapse-all and an introduction entry
- **Source notice** — the Sabil ar-Rashad volume states that its translation was
  made by AI, which edition was translated, and links to the book's PDF and the
  evidence 🌐
- **Navigator sheet** for moving between books and chapters without going back
  to the index
- **Listen to hadith** — read aloud in Azerbaijani by a voice that runs on the
  device, so it works offline; the voice model is downloaded once 🌐
- **Bookmarks** and a **separate read history** for hadith
- **Search** across the hadith collection, both from the global search screen and
  in-collection
- **Qur'an reference picker** — attach or open the Qur'an verse a hadith cites
- **Linked verses** — the verses a hadith belongs to are listed under it; tap one to open it
- **Share** a hadith as text or as a rendered image through the image editor
- **In-app editor** for correcting a hadith's Arabic, translation, source or
  notes — submissions go to moderation (see §10)

---

## 5. Audio and recitation

- **Verse-by-verse recitation** from **16 reciters** — among them Yasser
  ad-Dussary, Mishari Rashid al-Afasy, Saad Al-Ghamdi, Al-Husary, Al-Minshawi,
  Saud Al-Shuraim, Abu Bakr al-Shatri and Al-Ajmi 🌐
- **Azerbaijani translation audio** — the complete translation voiced for all
  114 chapters 🌐; play it alternating with the Arabic recitation or on its own,
  with verse highlighting following the translation as well
- **Verse tracking** — the reader highlights and follows the verse being recited
- **Mini player and expanded player**: reciter artwork, seek bar, chapter and
  verse position, and a spotlight animation on the active verse
- **Playback speed** control
- **Repeat options** — repeat a single verse or a verse range, with a repeat
  count
- **End-of-audio behaviour** — stop, continue to the next chapter, or repeat the
  chapter
- **Audio source options** — Arabic only, translation only, or both
- **Background playback** with a media notification, lock-screen controls and
  headset / Bluetooth buttons 🤖
- **Android Auto** media browsing 🤖
- **Download recitations** per reciter (whole Qur'an or selected chapters) for
  offline listening 🌐, with per-reciter deletion

---

## 6. Search

- **Full-text search** across Arabic verse text, translations, surah names and
  the hadith collection
- **Global search** entry point in the bottom navigation, plus in-context search
  inside the hadith reader
- **Filters** — restrict a search to the Qur'an or hadith, and select which
  translations to search within
- **Quick links** — one-tap common searches and jumps
- **Search history**, with individual and bulk clearing
- **Voice search** through the system speech recognizer 🤖
- Arabic search tips shown inline (diacritic-insensitive matching guidance)
- Arabic copied straight out of the mushaf — waqf signs and small letters
  included — is normalised in the query and still matches

---

## 7. Library and personal data

- **Bookmarks** for both verses and hadith, each with an optional free-text
  **note**; a bookmark viewer sheet opens straight from the reader
- **Read history**, tracked separately for the Qur'an and for hadith, with the
  exact verse / hadith you left off at
- **Verse of the Day** on the home screen, refreshed daily from the backend, with
  its own "read now" action
- **Daily reminder notification** at a time you pick 🤖
- **Home screen widgets** 🤖:
  - *Verse of the Day* widget
  - *Recitation player* widget with transport controls
- **Home screen sections**: continue reading, featured reading entries,
  bookmarks, Qur'an read history and hadith read history
- **Greeting splash** on launch

---

## 8. Sharing

- **Share a verse or hadith as text**, with formatting tuned for messengers
  (WhatsApp-friendly line breaks and reference block)
- **Share as an image** through the built-in image editor:
  - Toggle Arabic and Azerbaijani text independently
  - Adjust text sizes and horizontal / vertical edge padding
  - Live preview before sharing
- Separate image pipelines for Qur'an verses and hadith entries, each rendering
  the card at export resolution 🤖

---

## 9. Appearance and localisation

- **Theme mode**: light, dark or follow-system
- **Seven accent palettes**: Default, Blue, Purple, Violet, Red, Yellow and
  Mono
- **Material You dynamic colour** on Android 12+ 🤖
- **App languages**: Azerbaijani, English, Russian, Turkish, Arabic, plus system
  default — applied without restarting the app; the Arabic interface turns the
  whole layout **right-to-left**, while Azerbaijani content keeps its own script
  direction
- **App text size** — one slider scales the interface text, leaving the Qur'an
  and hadith text on their own settings
- **Numeral system**: Latin (1, 2, 3) or Arabic-Indic (١, ٢, ٣) digits
- Every screen honours landscape and tablet widths; app bars collapse to 48dp in
  landscape but stay visible

---

## 10. Content quality — reports and community edits

This is what AnaMuslim adds on top of a normal Qur'an reader: the text can be
fixed by its readers, in place, without shipping an app update.

- **Report a mistake** in a verse's Arabic or its translation from the reader,
  with a free-text message; the verse reference is attached automatically
- **In-app editors** for hadith text and for Qur'an translations
- **Moderation pipeline** — an edit from a non-maintainer is routed to a pending
  queue instead of the live table; nothing goes public unreviewed
- **Edits management** panel (maintainers): pending / approved / rejected filters,
  side-by-side original vs. proposed text, approve or reject per entry
- **Reports management** panel (maintainers): triage incoming verse reports
- Approved corrections reach every user on their next content sync — no store
  release needed

---

## 11. Downloads and storage

- **Per-item downloads** for translations, recitations, word-by-word packs, the
  hadith library and KFQPC page fonts — nothing large is fetched without you
  asking
- **Resource download source** setting — choose which mirror content is fetched
  from
- **Storage cleanup** screen with per-category panes:
  - Downloaded translations
  - Downloaded recitations (per reciter)
  - Downloaded scripts / page fonts
  - Hadith library cache
  Each shows its on-disk size and can be deleted individually
- **Export and import**: settings only, bookmarks only, or everything — a single
  portable file covering language, theme, download source, reader mode,
  auto-scroll speed, Arabic-text toggle, text sizes, script and variant, current
  translation, reciter, playback speed, audio option and end-of-audio behaviour

---

## 12. Privacy and offline behaviour

- **No ads and no analytics SDKs**
- **No account required** for any reading feature — sign-in exists only for
  maintainers moderating content
- **Everything works offline** once the content is downloaded: reading,
  translation, hadith, bookmarks, history, search and downloaded audio
- Network access is limited to content downloads, the daily verse, report /
  edit submission and the update check — **prayer times need none of it**
- **Approximate location** is requested only for prayer times, read only while
  the app is open, stored on the device and never uploaded
- Details: [PRIVACY.md](PRIVACY.md)

---

## 13. Prayer times and qibla

- **Six times a day** — Fajr, sunrise, Dhuhr, Asr, Maghrib, Isha — on the home
  screen, on a screen of their own with day-by-day navigation, and in home-screen
  widgets on Android and iOS
- **Computed on the device.** No network call, no account, no prayer-time server;
  the coordinates never leave the phone
- **Location** from GPS (approximate accuracy only); the place is named by the
  operating system's geocoder. Without GPS, a bundled offline list of 3 500 cities —
  search ignores diacritics, so `seki` finds *Şəki* and `moskva` finds *Moscow* —
  or coordinates typed by hand
- **Extended catalogue** of 69 691 places, downloaded once on first launch and used
  in place of the bundled list; it covers small towns and villages. Both work offline
- **One calculation method**: 12° for Fajr and Isha (France / UOIF). The angles and
  a ±30-minute adjustment per prayer are in Settings
- **Altitude** is an opt-in setting (about four minutes at 460 m); off by default,
  matching published calendars and the common prayer-time libraries
- **Per-prayer notifications** with a choice of sound — the "Hadi namaza" call, a
  short Arabic voice alert, a ringtone, a phone ring, a low buzz, the device's own
  sound or silence. Reminders can also fire a set number of minutes before and
  after a prayer, and Jumu'ah is kept apart from Friday's Dhuhr
- **High latitudes** — above 54.5° north the sun never reaches 12° in midsummer, so
  Fajr and Isha are estimated by splitting the night and marked `≈`

### Qibla

- **Two modes: map and compass.** The map puts your own point, a compass rose and
  the line to the Kaaba on satellite (or street) imagery, so you can read the
  direction against the walls of your own building. It also shows which way the
  phone is facing
- **The map needs no sensor.** The map itself is oriented to true north, so it
  stays correct on a device with no magnetometer or an uncalibrated one
- **The compass corrects to true north.** The sensor reads magnetic north; the
  difference is about 6° in Baku and 11° in Moscow. The correction comes from the
  platform, and when that is unavailable from the **WMM2025** model bundled in the
  app — so it also works offline
- **"Metal nearby" warning** — when the measured magnetic field departs sharply
  from what the model expects, the app says the compass should not be trusted
- **No new permission.** The map opens at the approximate location you already
  set; building-level accuracy comes from dragging the pin by hand
- **Tiles are proxied through the project's own server**, so the imagery provider
  never sees your IP address. Tiles you have seen are cached on the device, so the
  screen reopens offline


---

## 14. Duas and the Names of Allah

- **Duas** from the Qur'an and from the hadith collection in the app, grouped by
  topic and situation, each with its Arabic text, translation and source
- Search, bookmarks, personal notes, sharing as text, and export as an image
- **Continue reading**, a ✓ read mark and a topic navigator
- **Multi-part duas** (adhkar said a set number of times) with a tap counter
- Optional **morning and evening adhkar** notifications
- Optional notifications for **Duha, the middle of the night and its last third**, all three
  marked on the home screen sky and sun circle
- Optional **Tahajjud** and **"Fajr is near"** notifications, each a chosen number of
  minutes before Fajr
- A **sky and sun circle widget** (Android, iOS)
- A small **lunar calendar** on the home and prayer screens: the month grid, Gregorian dates and day adjustment
- The hijri day can change **at sunset** or at 00:00
- **Asma-ul-Husna** — the ninety-nine names with their Qur'an evidence where it
  exists; the hadith "Allah has ninety-nine names" opens the list directly

---

## 15. Faith, prayer, Hajj, zakat and fasting guides

- **Faith guide** — the six pillars of faith, tawhid and shirk, oaths, magic,
  fortune-tellers and omens in daily life, what makes faith grow and what harms it.
  Based on the Quran and the hadith books on faith and tawhid, each point with its
  verse or hadith
- **Prayer guide** — wudu, ghusl and tayammum with illustrations; the adhan and
  the steps of the prayer; congregational, Friday and Eid prayers; voluntary and
  funeral prayers. Every step cites the hadith it rests on
- **Hajj and Umrah guide** — the steps day by day, ihram and the miqats, who has to
  perform Hajj, and a counter for tawaf and sa'y
- **Zakat guide and calculator** — money, silver, gold and goods for sale; crops;
  sheep and camels; found treasure; zakat al-Fitr. The threshold is worked out from
  the Central Bank of Azerbaijan's daily silver price, or from a price you enter.
  Each rule shows its verse or hadith, and a separate page lists what the
  collections say nothing about
- **Fasting guide** — time left until Fajr or iftar from your own prayer times, what
  the day is for fasting (Ramadan, the two Eids, tashriq, Friday, Ashura), and a
  counter for the days you owe, kept on the phone. Pages on the start and end of
  the month and the day, what breaks the fast, who may not fast, the last ten
  nights and voluntary days, each with its verse or hadith
- The guides' text comes from the hadith collection itself, not from general
  summaries

---

## 16. Platform integrations 🤖

- **App shortcuts and deep links** — `OPEN_READER`, `OPEN_REFERENCE`,
  `OPEN_CHAPTER_INFO` intents plus `https` deep links into the reader
- **Popup Qur'an window** — a floating verse reference triggered by
  `SHOW_POPUP`, so other apps can surface a verse without leaving their context
- **System search integration** (searchable configuration) and voice search
- **Media session** with notification, lock screen and Android Auto
- **Home screen widgets** (Verse of the Day, recitation player)
- **Volume-key and page-key navigation** in the reader
- **Crash receiver + in-app log viewer** for diagnosing issues without a
  desktop toolchain

---

## 17. Onboarding and updates

- **App tour** — 30 topics in six chapters (31 in the Turkish interface), each showing a feature in motion: a finger taps the button while
  the step below says what happens. Tap a step to replay it, pause the demo, or jump to any topic; watched ones
  are ticked. Opens from the top of Settings, and from the home screen on a fresh install
- **What's new after an update** — the first launch after an update plays the demos of the features it added.
  Skip closes it at any point, and the topics stay in the tour
- **First-run onboarding**: app language → theme → translation and resource
  selection, so a fresh install is usable before it leaves the wizard
- **In-app update banner** on the home screen with the version number, a
  "what's new" list and a store link
- **Required-update mode** — maintainers can mark a minimum version, below which
  the banner becomes blocking
- **Release announcement panel** (maintainers): publish version code, version
  name, minimum version, store link and per-language release notes (Azerbaijani,
  English, Turkish, Russian) for Android and iOS separately

---

## 18. Maintainer tools

Visible only to a signed-in maintainer account:

- Edits management (Qur'an and hadith queues)
- **Clipboard fill** in the hadith editor — the `1§ 2§ 3§ 4§` format enters
  several hadith at once, saved in one batch
- Reports management
- App release announcement
- **App logs** — the local log viewer
- **Remote logs** — server-side log inspection
- Resource administration (content and version manifests)

---

## Platform support at a glance

| Area | Android | iOS |
| ---- | ------- | --- |
| Qur'an reader, all four modes | ✅ | ✅ |
| Scripts, tajweed, word-by-word | ✅ | ✅ |
| Hadith library, listening to hadith | ✅ | ✅ |
| Duas, Names of Allah, faith, prayer, Hajj, zakat and fasting guides | ✅ | ✅ |
| Recitation player | ✅ | ✅ |
| Search | ✅ | ✅ |
| Bookmarks, history, export/import | ✅ | ✅ |
| Image share editor | ✅ | ✅ |
| Reports and moderation | ✅ | ✅ |
| Prayer times (screen + notifications) | ✅ | ✅ |
| Qibla (map + compass) | ✅ | ✅ |
| Home screen widgets | ✅ | ✅ prayer times, recitation player |
| Lock-screen and headset controls | ✅ | ✅ |
| Android Auto | ✅ | — |
| Voice search | ✅ | ⛔ not yet |

Almost everything above is one shared Compose Multiplatform codebase; the
Android-only lines are platform integrations with no iOS counterpart.

---

## Not in the app

Stated so nobody has to go looking:

- No ads, no in-app purchases, no tracking
- No social feed, comments or user profiles

---

## License

AnaMuslim is free software under the **GNU General Public License v3.0** — see
[LICENSE](LICENSE). It is a fork of
[QuranApp by AlfaazPlus](https://github.com/AlfaazPlus/QuranApp); attribution and
a summary of changes are in [NOTICE](NOTICE), and asset sources with their own
licenses are listed in [CREDITS.md](CREDITS.md).
