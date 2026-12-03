# DocSafe

Document expiry reminders for Indian families and small businesses: Android, English + Hindi, **fully offline** (no internet permission, no account, no ads, no analytics).

* Documents: type (11), owner, number (masked, copy), expiry date, remind-before window (7–180 days), note
* Home: needs-renewal list, search, owner filter; renew sets a new expiry in one step
* Photos (max 4 per document) via camera intent (no CAMERA permission) or photo picker, stored in filesDir/photos, shared through FileProvider; not in CSV or Auto Backup
* Optional app lock with BiometricPrompt (BIOMETRIC_WEAK or device credential), re-locks after 60 s in background
* Daily reminder (WorkManager): expiring within the window or expired in the last 30 days
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `com.mayank.docsafe`, minSdk 26, Kotlin + Jetpack Compose + Room + WorkManager

## Build
```bash
. scripts/env.sh                  # JDK 21 from Android Studio
./gradlew :app:assembleDebug      # debug APK
python3 app/strings.py            # regenerate strings.xml (EN + HI) after editing texts
python3 scripts/art.py            # regenerate launcher icon, Play icon and feature graphic
python3 scripts/legal.py && python3 scripts/make_legal_pages.py   # legal texts → app assets → web/
```

## Release
[`docs/PLAY_FIRST_RELEASE.md`](docs/PLAY_FIRST_RELEASE.md) (Play Console walkthrough) and [`docs/RELEASE.md`](docs/RELEASE.md) (key, bundle, upload).

## Layout
| Path | What |
|---|---|
| `app/src/main/java/.../domain` | Models, rules and the CSV backup format (pure Kotlin) |
| `app/src/main/java/.../data` | Room database, repository, backup / reminder wiring, DataStore preferences |
| `app/src/main/java/.../ui` | ViewModels and Compose screens (shared components, settings, welcome) |
| `app/src/main/assets/legal` | Privacy policy and terms shown in the app (source for `web/`) |
| `play/` | Store listing texts, graphics, release notes, data-safety answers |
| `web/` | Public privacy / terms pages (GitHub Pages) |
| `tools/play/` | Upload listing and releases through the Play Developer API |
