# Firebase setup (UdhaarOS project — independent of kidsQuiz)

## Current state (2 Dec 2026)
| | |
|---|---|
| Project | `udhaaros-mk` (owner mayankkhandelwal1991@gmail.com), alias `prod` in `.firebaserc` |
| Apps | `com.mayank.udhaaros` (1:1075244418803:android:c8bc62f3d370707269d986), `com.mayank.udhaaros.debug` (…:8452312f5c646f4369d986) |
| Fingerprints added | upload key SHA-1/256 (release app), debug key SHA-1/256 (debug app) |
| Firestore | `(default)` in `asia-south1`, rules + indexes deployed |
| `app/google-services.json` | both apps, committed |
| **TODO (owner)** | Blaze plan · Authentication → Get started → Phone · test number `+91 99999 00001`/`123456` · Play App Signing SHA-1/256 · API-key restriction (after the Play SHA) |

Deploy rule changes: `firebase deploy --only firestore:rules,firestore:indexes --project prod`

## One-time, by the account owner
```bash
firebase login                       # opens the browser; use your Google account
```

## Create the project and Android app (CLI)
```bash
PROJECT=udhaaros-<suffix>            # globally unique id
firebase projects:create $PROJECT --display-name "UdhaarOS"
firebase apps:create android "UdhaarOS" --package-name com.mayank.udhaaros --project $PROJECT
firebase apps:create android "UdhaarOS debug" --package-name com.mayank.udhaaros.debug --project $PROJECT
firebase apps:sdkconfig android <APP_ID> --project $PROJECT > app/google-services.json   # include both apps' clients
firebase firestore:databases:create "(default)" --location asia-south1 --project $PROJECT
firebase deploy --only firestore:rules,firestore:indexes --project $PROJECT
```

## Console steps (cannot be done by CLI)
1. **Authentication → Sign-in method → Phone: enable.**
   Phone/SMS authentication requires the **Blaze (pay-as-you-go)** plan for new projects; SMS to India is billed per message.
2. Add **SHA-256 and SHA-1** fingerprints for: the upload key, the **Play App Signing** key (Play Console →
   Setup → App signing), and the debug key. Phone auth uses Play Integrity / reCAPTCHA for app verification.
3. **Authentication → Settings → Phone numbers for testing**: add a fictional test number + fixed code
   (e.g. `+91 99999 00001` / `123456`) for Google Play reviewers and internal testers. These never send SMS
   and are not a production bypass — real users always receive real OTPs.
4. **Google Cloud console → APIs & Services → Credentials**: restrict the Android API key to package
   `com.mayank.udhaaros` + the signing SHA-1s.
5. Crashlytics: open the Crashlytics page once; Analytics is linked at project creation (ad ID disabled in the app).
6. Recommended: **App Check** with Play Integrity, then enforce for Firestore after monitoring.

## Decision: is `google-services.json` committed?
Yes, even though the repository (github.com/mayankkhandelwal1991/apps) is **public**. It contains only client identifiers (project id, app id, API key) that
ship inside every APK anyway; security is enforced by Firestore rules, API-key restrictions and App Check.
Committing it makes builds reproducible. It must never be confused with a **service-account key** — those
are gitignored and kept in `~/keystores/udhaaros/`.

## Local development without credentials
```bash
. scripts/env.sh
firebase emulators:start --only firestore,auth --project demo-udhaaros
./gradlew installDebug -PuseFirebaseEmulator=true     # app talks to 10.0.2.2
```
The Auth emulator shows OTP codes at `http://localhost:9099/emulator/v1/projects/demo-udhaaros/verificationCodes`.
