# UdhaarOS — Android

A professional customer **credit (udhaar) and payment ledger** for Indian kirana stores and small shops.
Record credit and payments, see every customer's balance, share polite WhatsApp reminders, and view
daily/monthly reports — in **English and Hindi**, online or offline.

> UdhaarOS is a bookkeeping app. It does **not** lend money, hold money or process payments.

| | |
|---|---|
| Application ID | `com.mayank.udhaaros` (debug builds: `com.mayank.udhaaros.debug`) |
| Min / target SDK | 24 (Android 7.0) / 36 |
| Stack | Kotlin 2.2, Jetpack Compose + Material 3, Navigation, ViewModel + Flow, Firebase Auth (phone OTP), Cloud Firestore, Crashlytics, Analytics (no ad ID) |
| Toolchain | AGP 8.10, Gradle 8.11.1, JDK 21 |

## Architecture

```
ui/          Compose screens + ViewModels (StateFlow, lifecycle-aware collection)
  navigation/  root session routing (welcome → OTP → onboarding → app) and NavHost
data/
  repo/        repository interfaces (Auth, Profile, Ledger) — ViewModels depend only on these
  firebase/    Firebase implementations (FirestoreLedgerRepository, FirebaseAuthRepository…)
  prefs/       DataStore (device-only preferences)
domain/      pure Kotlin: Money (paise), LedgerMath, Validators, ReportCalculator, ReminderComposer
di/          AppContainer (manual DI, Firebase/emulator setup)
```

**Money** is always integer paise (`Long`). **Ledger entries are immutable**: a mistake is corrected with
a *reversal* entry, never by editing or deleting history. Each entry is written in **one atomic batch**
with `FieldValue.increment` on the customer's totals — works offline (queued) and is correct under
concurrent writes. **Security rules re-verify the arithmetic server-side**, so totals cannot drift from
history. See [`docs/FIRESTORE_SCHEMA.md`](docs/FIRESTORE_SCHEMA.md).

## Build

```bash
. scripts/env.sh                 # JDK 21 from Android Studio + SDK paths
./gradlew assembleDebug          # debug APK
./gradlew testDebugUnitTest      # JVM unit tests
./gradlew lintDebug              # lint (missing Hindi translations fail the build)
scripts/test-all.sh              # everything incl. emulator + rules tests
```

Without `app/google-services.json`, debug builds run against the **Firebase Local Emulator Suite**
(`demo-udhaaros` project, no credentials). Release builds refuse to build without the real config
and the upload key. Details: [`docs/FIREBASE_SETUP.md`](docs/FIREBASE_SETUP.md),
[`docs/RELEASE.md`](docs/RELEASE.md), [`docs/TESTING.md`](docs/TESTING.md).

## Secrets policy

Nothing secret lives in this repository. The upload keystore, its passwords and the Play
service-account key are kept in `~/keystores/udhaaros/` (see `.env.example`). `google-services.json`
is Firebase *client* configuration, not a secret — protection comes from Firestore rules, API-key
restrictions and App Check (see `docs/FIREBASE_SETUP.md` for the decision).
