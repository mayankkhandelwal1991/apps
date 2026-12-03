# KiraayaBook

Rent tracker for Indian landlords: Android, English + Hindi, **fully offline** (no internet permission, no account, no ads, no analytics).

* Tenants (unit, rent, due day 1-28, deposit, phone, start / move-out); rent rows added monthly (unique per month, waive instead of delete)
* Extra charges (electricity, water, maintenance, repair, late fee); payments by cash / UPI / bank / cheque
* Balance with payments applied to the oldest dues first; late / due soon / paid up / advance
* Daily reminder (WorkManager) when rent is due within 3 days or late; share receipt / reminder text; dial tenant
* Collections per month vs billed, by payment mode
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `com.mayank.kiraayabook`, minSdk 26, Kotlin + Jetpack Compose + Room + WorkManager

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
