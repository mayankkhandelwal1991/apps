# PaisaTrack tests

| What | Where | Run |
|---|---|---|
| Money parsing/format, categories, reports, budgets, months, CSV backup format | `app/src/test/.../domain` | `./gradlew testDebugUnitTest` |
| ViewModels (add/edit/delete, home, history, budget, members, export → import) with fakes | `app/src/test/.../ui` | same |
| Room queries (month boundaries, upsert, budgets, replace-all, rename member) | `app/src/androidTest/DatabaseTest.kt` | `./gradlew connectedDebugAndroidTest` |
| End-to-end: onboarding → expense → income → budget → search → delete → family member | `app/src/androidTest/AppFlowTest.kt` | same (emulator) |
| Store screenshots EN + HI | `app/src/androidTest/ScreenshotTest.kt` | `scripts/screenshots.sh` |

Device tests install the debug app (`com.mayank.paisatrack.debug`); run them on an emulator, not a phone with real data.
