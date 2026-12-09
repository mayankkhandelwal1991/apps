# Healthy Plate (GAME_48)

Fill a plate with every food group, leave the treats, and pick the better everyday snack.
Kotlin + Jetpack Compose, package `com.mayank.healthyplate`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Food groups and 33 foods, plate and snack rounds, plate rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/healthyplate/Logic.kt` |
| Plate drawn in group sections, food placement, shelf, energy bar and munching | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 481 392.0`) + plop and munch (`scripts/plate_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
