<p align="center">
  <img src="docs/brand/anamuslim_playstore.png" alt="AnaMuslim logo" width="120">
</p>

<h1 align="center">AnaMuslim</h1>

<p align="center">
  The Qur'an and hadith in Azerbaijani. No ads, no tracking, and it keeps working offline.
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.cafarovceyxun.anamuslim"><img alt="Get it on Google Play" src="docs/assets/google-play-badge.png" height="40"></a>
  <a href="https://apps.apple.com/az/app/id6799231138"><img alt="Download on the App Store" src="https://developer.apple.com/assets/elements/badges/download-on-the-app-store.svg" height="40"></a>
</p>

<p align="center">
  <a href="https://github.com/cafarovceyxun/AnaMuslim/actions/workflows/android.yml"><img alt="CI" src="https://github.com/cafarovceyxun/AnaMuslim/actions/workflows/android.yml/badge.svg"></a>
  <a href="LICENSE"><img alt="License: GPL v3" src="https://img.shields.io/badge/license-GPLv3-blue.svg"></a>
</p>

<p align="center">
  <a href="https://cafarovceyxun.com/anamuslim/">Website</a> · <b>English</b> · <a href="README.az.md">Azərbaycanca</a>
</p>

<p align="center">
  <img src="docs/screenshots/01-home.png" alt="Home: prayer times and guides" width="190">
  <img src="docs/screenshots/02-reader.png" alt="Reader with tajweed colouring and the Azerbaijani translation" width="190">
  <img src="docs/screenshots/03-mushaf.png" alt="Mushaf mode" width="190">
  <img src="docs/screenshots/05-hadith.png" alt="Hadith reader" width="190">
</p>

<p align="center">
  <img src="docs/screenshots/06-search.png" alt="Search across the Qur'an and hadith" width="190">
  <img src="docs/screenshots/07-salah.png" alt="Prayer guide" width="190">
  <img src="docs/screenshots/08-hajj.png" alt="Hajj and Umrah guide" width="190">
  <img src="docs/screenshots/10-asma.png" alt="The names of Allah" width="190">
</p>

---

AnaMuslim is a Qur'an and hadith app for Azerbaijani readers. You get the full
Azerbaijani translation of the Qur'an with its notes, a word-by-word breakdown,
tajweed colouring and 16 reciters, next to a hadith library in Arabic and
Azerbaijani. Once the content is downloaded, the network is optional.

There is no account to create and nothing to buy. The app does not ship any
analytics or advertising SDK.

The text is maintained by the people who read it. If you find a mistake in a
verse, a translation or a hadith, you can report it from the reader. A reviewer
checks it, and once approved the fix reaches every install without waiting for a
store update.

AnaMuslim started as a fork of [QuranApp by AlfaazPlus](https://github.com/AlfaazPlus/QuranApp)
and has since been rebuilt on Kotlin Multiplatform so that the same code runs on
Android and iOS. See [NOTICE](NOTICE) for attribution.

## What's in it

- **Qur'an reader** with four layouts (verse by verse, mushaf pages, translation,
  vertical), five Arabic scripts including the KFQPC tajweed mushaf, and
  independent text sizes for Arabic and translation. Pinch to resize.
- **Word by word** in Azerbaijani, English, Russian and Turkish, with per-word audio.
- **Hadith library** organised as volumes, books and chapters, with a book mode
  for continuous reading. Hadith can also be read aloud in Azerbaijani, on the
  device, without a connection.
- **Recitation** from 16 reciters, plus an Azerbaijani voice for the translation.
  Repeat, speed, verse tracking and offline downloads.
- **Search** over Arabic, translation, sura names and hadith. Arabic copied
  straight out of a mushaf still matches.
- **Duas and the Names of Allah**, with sources, notes, bookmarks and
  morning and evening reminders.
- **Prayer times and qibla**, computed on the device. Your location never leaves
  the phone. The qibla screen has both a map and a compass.
- **Faith, prayer, Hajj, zakat and fasting guides**: the six pillars of faith, wudu, the steps of the prayer, Friday,
  Eid and funeral prayers, Hajj and Umrah day by day, a zakat calculator, and
  today's fast with a counter for missed days, each step tied to its hadith.
- Bookmarks, history, verse of the day, home screen widgets, sharing as text or
  as an image, and five interface languages (Azerbaijani, English, Russian,
  Turkish, Arabic with a right-to-left layout).

The complete list, area by area, is in [FEATURES.md](FEATURES.md).

## Building

You need the Android SDK and JDK 17 or newer.

```bash
git clone https://github.com/cafarovceyxun/AnaMuslim.git
cd AnaMuslim
echo "sdk.dir=$HOME/Library/Android/sdk" > local.properties   # adjust to your SDK path
./gradlew :app:assembleDebug
```

The APK ends up in `app/build/outputs/apk/debug/`. Debug builds use the
application id `com.cafarovceyxun.anamuslim.test`, so they install next to the
store version instead of replacing it.

For iOS, run a Gradle sync once and then open `iosApp/iosApp.xcodeproj` in Xcode.

Release signing reads `keystore.properties`; copy
[keystore.properties.example](keystore.properties.example) to get started. Neither
that file nor `local.properties` should ever be committed.

If you plan to change code, read [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) first.
It lists the checks to run and the traps we have already fallen into, most of
which no compiler or test will warn you about.

## How the code is laid out

```
shared/    Kotlin Multiplatform module: screens, view models, database, sync
app/       Android app: activities, widgets, media service, Android Auto
iosApp/    Xcode project around the shared Compose UI, plus the WidgetKit extension
inventory/ Manifests for recitations, scripts, translations and word-by-word data
tools/     Offline scripts used to prepare content (tajweed data, audio, audits)
docs/      Developer notes, database schema, store listings, brand assets
fastlane/  Store metadata, release notes and screenshots
```

The UI is Compose Multiplatform with Material 3. Data lives in Room (bundled
SQLite) and DataStore; networking is Ktor with kotlinx.serialization. Content
such as the translation, hadith and daily verses comes from a self-hosted
Supabase instance. On Android, playback runs on Media3.

## Contributing

Bug reports, translation fixes and pull requests are all welcome.

- To fix a word in the Qur'an translation or a hadith, the quickest route is the
  report button inside the app.
- For anything else, open an [issue](https://github.com/cafarovceyxun/AnaMuslim/issues)
  or read [CONTRIBUTING.md](CONTRIBUTING.md) before sending a pull request.
- Security problems should be reported privately, see [SECURITY.md](SECURITY.md).

What changed in each release is in [CHANGELOG.md](CHANGELOG.md). What the app
stores and which servers it talks to is described in [PRIVACY.md](PRIVACY.md).

## License

AnaMuslim is free software under the [GNU General Public License v3.0](LICENSE).
Because it is derived from GPLv3 software, any version you distribute, binaries
included, has to stay under the GPLv3 and come with its source. Fonts, recitations,
translations and other bundled assets keep their own licenses, listed in
[CREDITS.md](CREDITS.md).
