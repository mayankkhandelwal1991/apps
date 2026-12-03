# BillBuddy tests

| What | Where | Run |
|---|---|---|
| Money; due-date rules (31st, repeats, EMIs, status, month occurrences, totals); who gets reminded; reminder time; CSV backup format | `app/src/test/.../domain` | `./gradlew testDebugUnitTest` |
| ViewModels (home + quick pay, add/edit/delete, detail pay/skip, calendar, paid history, settings, export → import) with fakes | `app/src/test/.../ui` | same |
| Room repository (all fields, pay transaction, payment ranges, delete keeps history, restore keeps ids) | `app/src/androidTest/DatabaseTest.kt` | `./gradlew connectedDebugAndroidTest` |
| Reminder notification content, once per day, off switch, the Worker, daily schedule on/off | `app/src/androidTest/ReminderTest.kt` | same (emulator) |
| End-to-end: onboarding → quick add → pay → EMI with validation → skip → delete → calendar → paid → settings; in-app Hindi | `app/src/androidTest/AppFlowTest.kt` | same (emulator) |
| Store screenshots EN + HI | `app/src/androidTest/ScreenshotTest.kt` | `scripts/screenshots.sh` |

Device tests install the debug app (`com.mayank.billbuddy.debug`); run them on an emulator, not a phone with real data.
Revoking the notification permission kills the app process, so "notifications blocked" is covered by unit tests only.
