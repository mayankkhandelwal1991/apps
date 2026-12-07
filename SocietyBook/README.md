# SocietyBook

Housing society maintenance and expense book: Android, English + Hindi, **fully offline** (no internet permission, no account, no ads, no analytics).

* Society setup (name, opening fund balance, starting month)
* Flats (number, maintenance with rate history, owner, tenant, phone, note); add many at once; stop / resume billing
* Collection tab: month switcher, pending hero, due / paid / all filter, older dues; payments by month with part / advance
* Special charges added to every flat's bill for a month
* Expenses tab: categories, payees, month total by category
* Accounts tab: fund balance, 12-month in/out, dues by flat, share statement
* WhatsApp reminder and receipt per flat; daily reminder 1st–15th; CSV backup
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `com.mayank.societybook`, minSdk 26, Kotlin + Jetpack Compose + Room + WorkManager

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
