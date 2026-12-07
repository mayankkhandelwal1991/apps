# ShaadiPlanner

Wedding and family event planner: Android, English + Hindi, **fully offline** (no internet permission, no account, no ads, no analytics).

* Event setup (name, date, venue, budget) with countdown home screen
* Guests: people count, side, group, phone, reply, invited; search, filters, share list, WhatsApp / SMS invitation
* Budget: vendors by category with agreed amount, payments, balance due date; budget vs booked
* To-do: ready 22-task checklist dated back from the event; add / edit / tick
* Daily reminder for due to-dos and vendor balances; CSV backup
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `com.mayank.shaadiplanner`, minSdk 26, Kotlin + Jetpack Compose + Room + WorkManager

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
