# Food Chain (GAME_38)

Draw arrows from the Sun to a plant to the animals that eat it, in seven habitats.
Kotlin + Jetpack Compose, package `com.mayank.foodchain`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Living things, habitats and their chains, card layout, linking rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/foodchain/Logic.kt` |
| Painted habitats, flowing arrows, drag or tap linking, munch animation | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 381 349.23`) + munch (`scripts/chain_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
