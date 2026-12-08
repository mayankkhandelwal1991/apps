# Happy Pet World (GAME_02)

Virtual pet care for young kids. Kotlin + Jetpack Compose, package `com.mayank.happypetworld`, minSdk 26, targetSdk 36.
Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Pet needs, time passing, coins, love levels, shop, daily gift (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/happypetworld/Logic.kt` |
| Adopt screen, room, feed / bath / play / sleep, shop, pets and hats drawn in code | `Game.kt` |
| Shared kit (menu, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` |
| Sounds and music (generated, original) | `app/src/main/res/raw/` (`make_sounds.py … 62 466.16`) |
| Icon, feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
