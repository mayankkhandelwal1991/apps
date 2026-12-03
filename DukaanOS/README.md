# DukaanOS

Billing, stock and profit for Indian small shops: Android, English + Hindi, **fully offline** (no internet permission, no account, no ads, no analytics).

* Products: unit (10 kinds, quantities in thousandths), selling / buying price, optional stock tracking, low-stock level, hide
* Billing: popular-first picks, search, custom items, qty / price edit, discount, cash / UPI / card / credit; bill text shared via wa.me or share sheet
* Stock: decremented by bills (restored on delete), purchases update buying price, count corrections, stock value at cost
* Profit: month sales, COGS (cost snapshot per bill line), gross, expenses (7 kinds), net; by payment mode; top 5 products; credit bills
* Daily reminder (WorkManager) listing products at or below their low-stock level
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `com.mayank.dukaanos`, minSdk 26, Kotlin + Jetpack Compose + Room + WorkManager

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
