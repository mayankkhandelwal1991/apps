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
1. First upload of a new app must be done in **Play Console** (Internal testing → Create release). Full walkthrough: `docs/PLAY_FIRST_RELEASE.md`.
2. Later uploads (deps once: `python3 -m pip install --user -r tools/play/requirements.txt`):
   `python3 tools/play/publish.py <aab> --notes play/release-notes/<ver>.txt --notes-hi play/release-notes/<ver>.hi.txt --track internal`
   (service account in `~/keystores/udhaaros/play-publisher.json`, invited with release rights for UdhaarOS only).
   One service account per app: `play-publisher@udhaaros-mk.iam.gserviceaccount.com` (no Cloud roles), Play Console
   *App permissions* for UdhaarOS only: View app information, Edit store listing, Release to testing tracks.
   Never use the `firebase-adminsdk` account for this: its key has admin access to all Firebase data.
   The script refuses the production track.
3. Promote internal → closed → production in Play Console after testing. Production only with owner approval.

## Play Console content (`play/`)
* `listing/<locale>/` title, short and full description (en-US, hi-IN), within Play's length limits.
* `release-notes/<ver>.txt` (+ `.hi.txt`), max 500 characters.
* `data-safety.md` answers for App content and Data safety. Keep it in sync with the in-app privacy policy.
* `graphics/icon-512.png`, `graphics/feature-1024x500.png` (`scripts/make_feature_graphic.py`), `screenshots/en_*.png` + `hi_*.png` (`scripts/screenshots.sh`).
* Upload listing texts + graphics for both languages (app must exist, same service account as above):
  `python3 tools/play/listing.py --dry-run` (local checks) → `--validate-only` (Play checks, nothing changed) → no flag (commit).
  `--texts-only` / `--images-only` limit what is replaced.
* Public pages (GitHub Pages from https://github.com/mayankkhandelwal1991/apps, folder `web/`), generated from
  the in-app texts by `python3 scripts/make_legal_pages.py`. Re-run it and commit whenever the legal texts change:
  * Privacy policy: https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/privacy.html
  * Account deletion: https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/delete-account.html
  * Terms: https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/terms.html
