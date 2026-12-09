# Dino Dig (GAME_35)

Brush away dirt to uncover five fossil bones, build the skeleton, and watch the dinosaur come alive.
Kotlin + Jetpack Compose, package `com.mayank.dinodig`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Dinosaurs (facts), bones, buried layout, dirt / rock, build rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/dinodig/Logic.kt` |
| Six dinosaurs drawn as fossil bones or alive (breathing, blinking, roaring), soil | `Draw.kt` |
| Brushing with dust, finds, tray, skeleton slots, come-alive sequence | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 351 220.0`) + brush, bone chime and roar (`scripts/dino_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
