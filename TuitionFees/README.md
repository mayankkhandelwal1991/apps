# TuitionFees

Fee, batch and attendance manager for tutors and coaching classes: Android, English + Hindi, **fully offline** (no internet permission, no account, no ads, no analytics).

* Batches (name, weekdays, time, usual fee) and students (parent, phone, batch, note, joined / left, monthly fee)
* Classes tab: the day's batches, P / A attendance, rest present, any past day
* Fees tab: month switcher, pending / collected, due / paid / all lists with earlier dues
* Student screen: monthly fees with status, attendance per month, payments for any month, left / back
* WhatsApp (wa.me) / SMS / share: fee reminder, attendance and receipt; daily reminder for classes and dues
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `com.mayank.tuitionfees`, minSdk 26, Kotlin + Jetpack Compose + Room + WorkManager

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
