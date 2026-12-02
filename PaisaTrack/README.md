# PaisaTrack

Personal expense tracker and family budget for Indian households: Android, English + Hindi, **fully offline**
(no internet permission, no account, no ads, no analytics).

* Expenses and income with category, payment mode (Cash / UPI / Card / Bank), date, note and family member
* Monthly budget with "you can spend ₹X a day", optional per-category limits with 80% / over warnings
* History by day with search and filters; reports: 6-month trend, by category, payment mode and member
* CSV backup / restore through the system file picker (opens in Excel / Google Sheets); Android Auto Backup enabled
* Package `com.mayank.paisatrack`, minSdk 26, Kotlin + Jetpack Compose + Room

## Build and test
```bash
. scripts/env.sh                      # JDK 21 from Android Studio
./gradlew testDebugUnitTest lintDebug # unit tests (domain, CSV, ViewModels) + lint
./gradlew connectedDebugAndroidTest   # Room + end-to-end UI test; run on an EMULATOR, not your phone
scripts/screenshots.sh                # EN + HI store screenshots into play/screenshots/
```

## Release
See [`docs/RELEASE.md`](docs/RELEASE.md) and the first-release walkthrough [`docs/PLAY_FIRST_RELEASE.md`](docs/PLAY_FIRST_RELEASE.md).

## Layout
| Path | What |
|---|---|
| `app/src/main/java/.../domain` | Money, categories, reports, CSV backup format (pure Kotlin, unit-tested) |
| `app/src/main/java/.../data` | Room database, repository, DataStore preferences |
| `app/src/main/java/.../ui` | ViewModels and Compose screens |
| `app/src/main/assets/legal` | Privacy policy and terms shown in the app (source for `web/`) |
| `play/` | Store listing texts, graphics, screenshots, release notes, data-safety answers |
| `web/` | Public privacy / terms pages (GitHub Pages), built by `scripts/make_legal_pages.py` |
| `tools/play/` | Upload listing and releases through the Play Developer API |
