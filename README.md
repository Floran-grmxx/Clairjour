# Clairjour

[![Release](https://img.shields.io/github/v/release/Floran-grmxx/clairjour)](https://github.com/Floran-grmxx/clairjour/releases/latest) [![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Multi-addiction sobriety tracking Android app — real-time counter, journal, animated milestones, statistics, encrypted local backup, and an anti-scroll shield for Instagram.

## Screenshots

<p align="center">
  <img src="docs/screenshots/01-accueil.png" width="250">
  <img src="docs/screenshots/02-bouclier.png" width="250">
  <img src="docs/screenshots/03-stats.png" width="250">
</p>

## Download

📦 [Latest APK](https://github.com/Floran-grmxx/clairjour/releases/latest) (Android 8.0+)

## Features

- **Multi-addiction** — track several areas in parallel (tobacco, alcohol, sugar, screens, etc.).
- **Clean home screen** — day counter + hours/minutes, continuous progress bar to the next milestone with percentage, daily pledge.
- **Journal** — entries grouped by week, accent-insensitive search, mood/craving filters, mood-based colors, swipe-to-dismiss with confirmation.
- **Statistics** — streak and record, savings (total and per day), milestone timeline, monthly calendar of sober / journal / relapse days, mood and frequent triggers.
- **Animated milestones** — 1/3/7/14/30/60/90/180/365 days + overlay celebration when a milestone is reached.
- **Relapse + undo** — direct button on the Home screen, undo snackbar that restores milestones.
- **Helplines** — 3114 and Drogues Info Service (French helplines) available from Settings.
- **Encrypted backup** — local JSON export/import, AES-256/GCM encryption + PBKDF2 (210k iterations), user passphrase.
- **SQLCipher** — encrypted Room database, key stored in `EncryptedSharedPreferences`.
- **i18n** — FR/EN, in-app picker (reads `LocalConfiguration.current`, never `Locale.getDefault()`).
- **Home widget + private notifications** (`VISIBILITY_SECRET`).
- **Instagram shield** — accessibility service that blocks the Reels tab, reels opened elsewhere (a single reel shared in a message or story is allowed), the Explore grid (hidden, with a "Search for an account" shortcut), forces search onto the Accounts tab; feed and stories optional. Configurable rules, nothing is recorded or sent. A badge on the Settings tab warns when the phone has killed the shield.

## Stack

Kotlin 2.1 · Jetpack Compose (BOM) · Room + SQLCipher · DataStore (multi-process for the shield) · AccessibilityService · WorkManager · Glance widget · AGP 9.1 · Java 17. Release APK ~13 MB (ARM native libraries only).

No DI (neither Hilt nor Koin) — manual injection via `AppContainer`.

## Build

```bash
./gradlew assembleDebug
./gradlew installDebug
```

Up-to-date APK in [Releases](../../releases/latest).

Signed release build: `keystore.properties` at the root (gitignored) pointing to `clairjour-release.jks`. Watch the `storeFile` path — it is relative to `app/`, so `storeFile=../clairjour-release.jks`.

## Known gotchas

- **Shield on Xiaomi/HyperOS** — closing the app from recents kills all its processes; without "Autostart", Android never restarts the service (`dumpsys accessibility` → "Crashed services"). The app detects this and guides the user ("Keep the shield on" card).
- **Apps installed outside the Play Store (Android 13+)** — the accessibility toggle is greyed out: App info → ⋮ → "Allow restricted settings".

## License

MIT — see [LICENSE](LICENSE).
