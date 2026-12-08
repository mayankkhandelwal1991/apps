# Magic Drawing Kids (GAME_06)

Colouring book (tap to fill) and magic doodle pad. Kotlin + Jetpack Compose, package `com.mayank.magicdrawingkids`,
minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline, no storage / camera permissions.

| What | Where |
|---|---|
| 16 colouring pages built from shapes, hit testing, fill codes (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/magicdrawingkids/Pages.kt` |
| Studio, book, colouring with spreading fills, magic fills, doodle brushes | `Game.kt` |
| Shared kit (menu, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` |
| Sounds and music (generated, original) | `app/src/main/res/raw/` (`make_sounds.py … 51 587.33`) |
| Icon, feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| Store screenshots (real use) | `scripts/screenshots.sh` → `play/screenshots/` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |

To add a page: append a `page("Name") { … }` to `Pages.all` (100 × 100 space; later shapes sit on top; `dot`/`mouth` are fixed ink details).
`PagesTest` checks every part can be tapped.
