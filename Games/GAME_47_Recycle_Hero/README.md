# Recycle Hero (GAME_47)

Flick rubbish from a conveyor belt into paper, plastic, glass, metal and compost bins; learn recycling facts.
Kotlin + Jetpack Compose, package `com.mayank.recyclehero`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Bins, 18 items with facts, levels (bins, count, belt speed), sorting and streaks (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/recyclehero/Logic.kt` |
| Moving belt, flick gesture (projected to the bin row), drawn wheelie bins with lids, flight animation | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 471 349.23`) + whoosh, clang and pop (`scripts/recycle_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
