# MedRemind

Medicine reminders and refill tracking for the whole family: Android, English + Hindi, **fully offline** (no internet permission, no account, no ads, no analytics).

* Family members (name, emoji) and medicines (form, dose, times, weekdays, food timing, start, course end, stock, note)
* Dose alarms: one exact (or inexact if not allowed) alarm at the next dose time; notification with Taken and Snooze 10 min; re-set after boot / time change
* Today tab: doses by time with taken / skipped / missed, all taken, person filter, any day, low-stock card
* Medicine screen: stock and days left, add stock, pause / stop, last 14 days adherence, share
* Daily summary reminder: running low, course ending, doses not marked yesterday
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `com.mayank.medremind`, minSdk 26, Kotlin + Jetpack Compose + Room + WorkManager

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
