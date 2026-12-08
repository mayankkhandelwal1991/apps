# Jigsaw Puzzle Kids (GAME_11)

Real jigsaw puzzles (knobs and holes) for young kids. Kotlin + Jetpack Compose, package `com.mayank.jigsawpuzzlekids`,
minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Cuts (matching knobs / holes), levels, tray layout, snapping, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/jigsawpuzzlekids/Logic.kt` |
| 12 original animated pictures drawn in code | `Scenes.kt` |
| Board, pieces (clipped from the rendered picture), drag, snap sparkles, hints, picture comes alive | `Game.kt` |
| Shared kit (menu, levels, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` |
| Sounds and music (generated, original) | `app/src/main/res/raw/` (`make_sounds.py … 111 493.88`) |
| Icon (also the launcher icon via `SHARED/tools/game_icon.py`), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
