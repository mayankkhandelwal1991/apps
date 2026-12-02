# Testing

| Suite | Where | Command |
|---|---|---|
| Unit (domain + ViewModels, fakes) | JVM | `./gradlew testDebugUnitTest` |
| Lint incl. Hindi/English translation completeness | JVM | `./gradlew lintDebug` |
| Firestore security rules (52 cases) | Firestore emulator | `python3 firebase/tests/test_rules.py` |
| Repository against real Firestore SDK + rules | Android emulator + Firebase emulators | `./gradlew connectedDebugAndroidTest` |
| End-to-end UI journey (OTP → onboarding → ledger → reminder → reports → Hindi → logout) | same | (included above, `AppFlowTest`) |
| Store screenshots (EN + HI) | same | `scripts/screenshots.sh` |

`scripts/test-all.sh` starts the Firebase emulators and runs everything (needs a booted emulator/device).

## Manual checks before each release
* Real SMS OTP on a physical phone with the production Firebase project (and the Play reviewer test number).
* Install from the Play internal track; open, log in, add customer, credit, payment, reverse, remind via WhatsApp.
* Airplane mode: add entries, reopen app, reconnect → entries sync, balances unchanged.
* Switch language EN ↔ HI from Settings; Android 13+ also via system "App languages".
* Dark mode, large font size (Settings → Display → Font size: largest), small screen.
* Account deletion with re-verification; confirm data is gone in Firestore console.
