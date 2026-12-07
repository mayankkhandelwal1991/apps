# DoodhHisaab

Daily milk, newspaper and household help tracker for Indian homes: Android, English + Hindi, **fully offline** (no internet permission, no account, no ads, no analytics).

* Items: milk, curd, newspaper, water, bread, maid, cook, other; per-quantity (L, kg, packet, piece, can, copy) or fixed monthly pay
* Daily tab: every day counts as usual; +/− to change a day, not delivered / absent, previous days
* Price history (new price from a date), weekly off days, start / stop dates
* Bills tab: month total per item; item screen with month calendar, bill breakdown, payments, balance
* WhatsApp (wa.me) / share bill text; reminder on days 1-5 of the month for unpaid bills
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `com.mayank.doodhhisaab`, minSdk 26, Kotlin + Jetpack Compose + Room + WorkManager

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
