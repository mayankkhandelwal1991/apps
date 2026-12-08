# ABC Tracing (GAME_13)

Letter and number tracing (A-Z, a-z, 0-9) with stroke order, a crayon, pictures and spoken words.
Kotlin + Jetpack Compose, package `com.mayank.abctracing`, minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| 62 glyphs as ordered strokes, tracer (checkpoints, slips, restart), stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/abctracing/Logic.kt` |
| Picker, tracing board, sparkles, crayons, on-device text to speech | `Game.kt` |
| 26 word pictures (apple … zebra) and number counters, drawn in code | `Pictures.kt` |
| Sounds and music (generated) | `make_sounds.py … 131 392.0` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
