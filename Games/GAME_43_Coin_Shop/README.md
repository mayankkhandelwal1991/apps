# Coin Shop (GAME_43)

Count pretend coins to the price, then give change, serving animal customers in a little shop.
Kotlin + Jetpack Compose, package `com.mayank.coinshop`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline. No real money or purchases.

| What | Where |
|---|---|
| Items, customers, orders (pay / change), coins per level, counter rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/coinshop/Logic.kt` |
| Shop front, customer and speech bubble, drawn coins, counter, purse | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 431 349.23`) + coin clink and till (`scripts/shop_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
