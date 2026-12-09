# Fraction Pizza (GAME_45)

Cut pizzas into equal slices, top the right fraction, and compare fractions for animal customers.
Kotlin + Jetpack Compose, package `com.mayank.fractionpizza`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Fractions and words, orders (cut and top / top / compare), kitchen rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/fractionpizza/Logic.kt` |
| Pizza drawing with slices and five toppings, slice tapping, cut buttons, serve | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 451 293.66`) + chop, plop and bell (`scripts/pizza_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
