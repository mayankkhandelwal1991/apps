# SocietyBook release

## One-time setup (done)
* Upload key: `~/keystores/societybook/societybook-upload.jks` + `keystore.properties` (created by
  `scripts/create-upload-key.sh`, random passwords, never in git). **Back up `~/keystores/societybook/` safely**:
  without it you need Google's upload-key reset to publish updates.
  Upload key SHA-256 `BA:69:E9:5F:73:CF:1B:8F:03:B1:D7:43:44:5D:79:10:2D:64:C2:88:5E:EF:37:50:59:A3:42:B8:58:09:7E:41`

## Build a release
```bash
. scripts/env.sh
./gradlew clean testDebugUnitTest lintRelease bundleRelease
scripts/verify-release.sh app/build/outputs/bundle/release/app-release.aab
```
Bump `versionCode` (+1) and `versionName` in `app/build.gradle.kts` for every upload after the first.
`verify-release.sh` fails if the bundle is not signed with the upload key, is debuggable, or asks for the
INTERNET or advertising-ID permission (SocietyBook must stay offline), that POST_NOTIFICATIONS + WorkManager are present and that Hindi is in the base module.

## Publish
1. The first upload of a new app is done by hand in **Play Console** (walkthrough: `docs/PLAY_FIRST_RELEASE.md`).
2. One Play publishing service account **for this app only**: create `play-publisher` in a Google Cloud project
   that belongs to SocietyBook (no Cloud roles), enable *Google Play Android Developer API*, JSON key in
   `~/keystores/societybook/play-publisher.json`. In Play Console → Users and permissions invite it with
   *App permissions* for SocietyBook only: View app information, Edit store listing, Release to testing tracks.
3. Then (deps once: `python3 -m pip install --user -r tools/play/requirements.txt`):
   ```bash
   python3 tools/play/listing.py --dry-run        # check texts + graphics locally
   python3 tools/play/listing.py                  # upload EN + HI listing, icon, feature graphic, screenshots
   python3 tools/play/publish.py app/build/outputs/bundle/release/app-release.aab \
     --notes play/release-notes/<ver>.txt --notes-hi play/release-notes/<ver>.hi.txt --track internal
   ```
   `publish.py` refuses production; promote to production in Play Console after testing.

## Play Console content (`play/`)
* `listing/<locale>/` title, short and full description (en-US, hi-IN), within Play's limits (`listing.py --dry-run` checks).
* `release-notes/<ver>.txt` (+ `.hi.txt`), max 500 characters; `<ver>.play-console.txt` is the paste-ready form.
* `data-safety.md`: answers for App content and Data safety ("no data collected").
* `graphics/icon-512.png` (`scripts/make_icons.py`), `graphics/feature-1024x500.png` (`scripts/make_feature_graphic.py`),
  `screenshots/` (`scripts/screenshots.sh`).
* Public pages (GitHub Pages from `main`), generated from the in-app texts by `python3 scripts/make_legal_pages.py`:
  * Privacy policy: https://mayankkhandelwal1991.github.io/apps/SocietyBook/web/privacy.html
  * Terms: https://mayankkhandelwal1991.github.io/apps/SocietyBook/web/terms.html
