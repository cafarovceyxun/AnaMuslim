# Contributing to AnaMuslim

Thank you for wanting to help. Corrections to the text, bug reports, ideas and
code are all useful, and you don't need to be a developer to make a difference.

## Fixing the Qur'an translation or a hadith

Please don't open a pull request for this. The Azerbaijani translation and the
hadith library live in the app's database, not in this repository, so the fastest
route is the app itself:

1. Open the verse or hadith.
2. Choose **Report** (or **Edit**, where it is offered) from its menu.
3. Describe the mistake and, if you can, the correct wording and your source.

A reviewer looks at every report. Once it is approved, the fix reaches all users
without an app update.

## Reporting a bug or asking for a feature

Open an [issue](https://github.com/cafarovceyxun/AnaMuslim/issues/new/choose) and
pick the matching template. For bugs, the app version (Settings → About Us), your
device and OS version, and the steps that lead to the problem make it much easier
to fix.

Security problems should not go into a public issue; see [SECURITY.md](SECURITY.md).

## Sending code

1. Fork the repository and create a branch from `main`.
2. Read [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md). It explains how to build, which
   checks to run, and lists the platform traps that compile fine but break at
   runtime, mostly on iOS.
3. Keep the change focused. A pull request that does one thing is far easier to
   review than one that does five.
4. Before you push, make sure these compile:

   ```bash
   ./gradlew :app:compileDebugKotlin \
             :shared:compileDebugKotlinAndroid \
             :shared:compileCommonMainKotlinMetadata \
             :shared:testDebugUnitTest
   ```

   If you are on a Mac, also run `:shared:compileKotlinIosSimulatorArm64` and
   `:shared:iosSimulatorArm64Test`. CI runs the iOS target as well.
5. If your change touches something visible, attach a screenshot, ideally from
   both platforms.

### Code style

- Kotlin only. New screens go into `shared/src/commonMain` unless they truly
  depend on a platform API.
- Follow the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html).
  [kotlin_code_style.xml](kotlin_code_style.xml) can be imported into Android Studio.
- User-facing text goes into `shared/src/commonMain/composeResources/values*/strings.xml`.
  There are five languages (`values`, `values-az`, `values-ar`, `values-ru`,
  `values-tr`). Add your string to all of them; a missing key silently falls back
  to English. If you can't translate it, copy the English text and say so in the
  pull request.
- Comments explain *why*. The code already says what.

### App interface translations

The interface is available in Azerbaijani, English, Russian, Turkish and Arabic.
Improvements to any of them are welcome as a pull request against the
`strings.xml` files above. If you'd like to add a new language, open an issue
first so we can talk about it.

## Licence

AnaMuslim is licensed under the GPLv3. By contributing you agree that your work
is released under the same licence.
