# Release process

## Signing (Play App Signing + private upload key)
* Google Play holds the **app signing key** (Play App Signing, mandatory for new apps).
* We hold only the **upload key**: `~/keystores/udhaaros/udhaaros-upload.jks`, passwords in
  `~/keystores/udhaaros/keystore.properties` (mode 600). Neither is ever committed.
* **Back up both files** (e.g. an encrypted USB drive / password manager). If the upload key is lost it can be
  reset through Play Console support, but releases are blocked until then.

`keystore.properties`:
```
storeFile=/home/<you>/keystores/udhaaros/udhaaros-upload.jks
storePassword=...
keyAlias=udhaaros-upload
keyPassword=...
```
Create once: `scripts/create-upload-key.sh` (random passwords, never printed).

## Build the release bundle
```bash
. scripts/env.sh
# bump versionCode (+1 every upload) and versionName in app/build.gradle.kts
./gradlew clean bundleRelease
scripts/verify-release.sh app/build/outputs/bundle/release/app-release.aab
```
The build refuses to run without `app/google-services.json` and the upload key, and the release
build can never point at emulators (`USE_FIREBASE_EMULATOR=false`).

## Publish
1. First upload of a new app must be done in **Play Console** (Internal testing → Create release).
2. Later uploads: `python3 tools/play/publish.py <aab> --notes play/release-notes/<ver>.txt --track internal`
   (service account in `~/keystores/udhaaros/play-publisher.json`, invited with release rights for UdhaarOS only).
3. Promote internal → closed → production in Play Console after testing. Production only with owner approval.

Store listing text, data-safety answers and policy notes: `play/`.
