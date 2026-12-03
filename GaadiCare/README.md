# GaadiCare

Vehicle reminders and running costs for Indian families: Android, English + Hindi, **fully offline** (no internet permission, no account, no ads, no analytics).

* Vehicles (car, bike, scooter, auto, truck, EV) with registration number and odometer
* Reminders for insurance, PUC, service, road tax, fitness, permit, battery, tyres, licence; by date and, for service, by km
* "Renewed" sets the next due date from the usual interval and can log the amount paid
* Daily reminder notification (WorkManager) for items inside their window (1/7/15/30 days) or near their service km
* Expense and fuel log; mileage from full-tank fills; month totals by type and vehicle
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `com.mayank.gaadicare`, minSdk 26, Kotlin + Jetpack Compose + Room + WorkManager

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
