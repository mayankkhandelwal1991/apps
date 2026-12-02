# UdhaarOS: first release on Google Play (step by step)

Package: `com.mayank.udhaaros` · Version: `1.0.0` (versionCode 1) · Texts and answers live in `play/`.

Current status: upload key exists (`~/keystores/udhaaros/`) · release bundle built
(`app/build/outputs/bundle/release/app-release.aab`) · store icon (`play/graphics/icon-512.png`) and feature graphic
(`play/graphics/feature-1024x500.png`) ready · phone screenshots EN + HI ready (`play/screenshots/`, 6 each).

---

## 1. Developer account (one time)
1. Go to https://play.google.com/console/signup and sign in with the Google account that will own the app.
2. Choose the account type:
   * **Personal**: quickest. New personal accounts must run a **closed test with at least 12 testers
     for 14 days in a row** before they can apply for production (step 9).
   * **Organization**: needs a D-U-N-S number for a registered business, but has no 12-tester rule.
3. Pay the one-time **US$25** fee and finish **identity verification** (government ID; this can take a few days).
4. Verify a contact email and phone number, and confirm access to an Android device using the Play Console app if asked.

## 2. Create the app
Play Console → **Home → Create app**:

| Field | Value |
|---|---|
| App name | `UdhaarOS: Shop Credit Ledger` (`play/listing/en-US/title.txt`) |
| Default language | English (United States), en-US |
| App or game | App |
| Free or paid | **Free** (this cannot be changed to paid later) |
| Declarations | Tick Developer Program Policies and US export laws |

Click **Create app**. The package name is fixed by the first bundle you upload (`com.mayank.udhaaros`).

## 3. Store settings
**Grow users → Store presence → Store settings**
* Category: **Business**. Don't choose Finance: the app only keeps records, and Finance would bring extra declarations.
* Tags: e.g. *Business*, *Productivity*
* Contact details: support email (required); website: `https://mayankkhandelwal1991.github.io/apps/`

## 4. Store graphics (ready)
1. **Screenshots** (ready: `play/screenshots/en_*.png` and `hi_*.png`, 1080×2160). To regenerate, start the Firebase
   emulators and an Android emulator (not your phone: the run replaces the installed app), then
   ```bash
   scripts/screenshots.sh        # writes EN + HI screenshots to play/screenshots/
   ```
2. **Feature graphic**: `play/graphics/feature-1024x500.png` (ready; regenerate with `python3 scripts/make_feature_graphic.py`).
   It is English-only. Use the same file for the Hindi listing.
3. **App icon**: `play/graphics/icon-512.png` (ready).

## 5. Main store listing
**Grow users → Store presence → Main store listing**
**Option A: script** (once the service account from `docs/RELEASE.md` is set up): uploads EN + HI texts, icon,
feature graphic and screenshots in one go.
```bash
python3 tools/play/listing.py --dry-run         # local checks only
python3 tools/play/listing.py --validate-only   # Play checks it, nothing is changed
python3 tools/play/listing.py                   # upload and commit
```
**Option B: by hand**
* App name / Short description / Full description: copy from `play/listing/en-US/`
* Upload the icon, feature graphic and screenshots from step 4
* **Add translation → Hindi (hi-IN)**: copy from `play/listing/hi-IN/`, and upload the Hindi screenshots
* Save

## 6. App content (Policy → App content)
Answer every section. The answers are in `play/data-safety.md`:

| Section | Answer |
|---|---|
| Privacy policy | https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/privacy.html |
| App access | *All or some functionality is restricted*: add instructions with a **test phone number + fixed OTP** (create it in Firebase Console → Authentication → Sign-in method → Phone → *Phone numbers for testing*) |
| Ads | No ads |
| Content rating | Fill in the IARC questionnaire: category *Utility, Productivity, Communication or Other*; answer No to everything → rated Everyone/3+ |
| Target audience | 18+ only |
| News app | No |
| Data safety | Use the table in `play/data-safety.md` exactly |
| Government app | No |
| Financial features | *My app doesn't provide any financial features* (bookkeeping only) |
| Health | No health features |
| Account deletion | In-app (Settings → Delete account) + URL https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/delete-account.html |

## 7. Build and check the bundle
```bash
. scripts/env.sh
./gradlew clean bundleRelease
scripts/verify-release.sh app/build/outputs/bundle/release/app-release.aab
```
(versionCode stays `1` for the very first upload. Add 1 for every upload after that.)

## 8. First upload: Internal testing (by hand)
1. **Test and release → Testing → Internal testing → Testers**: create an email list (yourself + a few people) and save.
2. **Create new release** → accept **Play App Signing** (Google keeps the signing key; we keep only the upload key).
3. Upload `app-release.aab`.
4. Release name: `1.0.0 (1)`. Release notes: paste all of `play/release-notes/1.0.0.play-console.txt`.
5. **Next → Save → Send for review / Start rollout to Internal testing**.
6. Open the opt-in link on the Testers tab from a tester's phone and install the app from Play.

### ⚠ Required right after the first upload: Firebase phone login
Play re-signs the app with **Google's app signing key**, so OTP login will fail until Firebase knows that key:
(Play Console now shows these under **Protected with Play**; easier: read them with the API. Play-built APKs
from `generatedapks` carry the app signing certificate, `apksigner verify --print-certs` prints SHA-1/SHA-256.)
1. Play Console → **Test and release → Setup → App signing** → copy the **SHA-1** and **SHA-256** of the *App signing key certificate* (also copy the *Upload key certificate* fingerprints).
2. Firebase Console → project `udhaaros-mk` → Project settings → Android app `com.mayank.udhaaros` → **Add fingerprint**: add all of them.
3. Download the new `google-services.json` into `app/`, rebuild, and test OTP login on the Play-installed build.

Later uploads can use the script (service-account setup is in `docs/RELEASE.md`):
```bash
python3 tools/play/publish.py app/build/outputs/bundle/release/app-release.aab \
  --notes play/release-notes/1.0.0.txt --notes-hi play/release-notes/1.0.0.hi.txt --track internal
```

## 9. Closed testing (required for new personal accounts)
1. **Testing → Closed testing → Create track** (or use *Alpha*) → add **at least 12 testers** (email list or Google Group).
2. Promote the internal release to this track (or upload it with `--track alpha`).
3. Testers must **opt in and keep the app installed for 14 consecutive days**. Ask them to use it and send feedback.
4. Fix issues; every new upload needs versionCode +1 and new release notes.

## 10. Apply for production and release
1. After 14 days: **Dashboard → Apply for production**, then answer the questions about your test (how testers were found, the feedback they gave, what changed).
2. Once approved: **Production → Create new release** → *Add from library* → pick the tested bundle → paste `1.0.0.play-console.txt` notes.
3. **Countries/regions**: India (add others if wanted).
4. Optional: start with a **staged rollout** (e.g. 20%) and raise it to 100% after a few days without crashes (watch Crashlytics + Play Console → Android vitals).
5. **Send for review**. The first review usually takes a few days, sometimes up to about 7. You get an email when it's live.

## 11. After launch
* Check **Android vitals** and Firebase Crashlytics daily for the first week.
* Reply to reviews (Quality → Ratings and reviews).
* Keep `play/data-safety.md`, the privacy policy and the Play answers in sync whenever data collection changes.

### Checklist
- [ ] Developer account verified
- [ ] App created (Free, Business)
- [x] Feature graphic
- [x] Screenshots
- [x] Store listing EN + HI (uploaded with `tools/play/listing.py`)
- [ ] All App content sections green (incl. reviewer test number + OTP)
- [ ] Internal release uploaded, Play App Signing accepted
- [x] App-signing SHA-1/SHA-256 added to Firebase (Play key SHA-1 `7c8e04ca…`)
- [ ] OTP + Google sign-in tested on the Play-installed build
- [ ] Closed test: 12+ testers × 14 days (personal account)
- [ ] Production access approved
- [ ] Production release sent for review
