#!/usr/bin/env python3
"""Writes the Play Store kit of an offline app from one spec:

    play/listing/{en-US,hi-IN}/{title,short_description,full_description}.txt
    play/release-notes/1.0.0.txt, 1.0.0.hi.txt, 1.0.0.play-console.txt
    play/data-safety.md, docs/PLAY_FIRST_RELEASE.md, README.md

Spec keys: name, pkg, reminders (bool), title_en/title_hi (<=30), short_en/short_hi (<=80),
full_en/full_hi (<=4000), notes_en/notes_hi (bullets), category, category_why, features (README bullets),
financial (Play "financial features" answer, default none), target ("18+"), extra_permissions (rows).
Checks Play's length limits and stops with an error when a text is too long.
"""
import pathlib

PAGES = "https://mayankkhandelwal1991.github.io/apps"


def _check(label, text, limit):
    if len(text) > limit:
        raise SystemExit(f"{label} is {len(text)} chars, Play allows {limit}")


def write(app_dir, s):
    root = pathlib.Path(app_dir)
    n, r = s["name"], s.get("reminders", True)
    for lang, t, sh, full in (("en-US", s["title_en"], s["short_en"], s["full_en"]), ("hi-IN", s["title_hi"], s["short_hi"], s["full_hi"])):
        _check(f"{lang} title", t, 30); _check(f"{lang} short", sh, 80); _check(f"{lang} full", full.strip(), 4000)
        d = root / "play/listing" / lang; d.mkdir(parents=True, exist_ok=True)
        (d / "title.txt").write_text(t, encoding="utf-8")
        (d / "short_description.txt").write_text(sh, encoding="utf-8")
        (d / "full_description.txt").write_text(full.strip() + "\n", encoding="utf-8")

    en = f"First release of {n}:\n" + "\n".join("• " + b for b in s["notes_en"])
    hi = f"{n} का पहला संस्करण:\n" + "\n".join("• " + b for b in s["notes_hi"])
    _check("release notes en", en, 500); _check("release notes hi", hi, 500)
    rn = root / "play/release-notes"; rn.mkdir(parents=True, exist_ok=True)
    (rn / "1.0.0.txt").write_text(en + "\n", encoding="utf-8")
    (rn / "1.0.0.hi.txt").write_text(hi + "\n", encoding="utf-8")
    (rn / "1.0.0.play-console.txt").write_text(f"<en-US>\n{en}\n</en-US>\n<hi-IN>\n{hi}\n</hi-IN>\n", encoding="utf-8")

    perms = []
    if r:
        perms += [f"| `POST_NOTIFICATIONS` | Daily reminder (asked at runtime on Android 13+; the app works without it) |",
                  "| `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `ACCESS_NETWORK_STATE` | Added by AndroidX WorkManager to run the daily reminder check and re-plan it after a reboot. No network access is possible without INTERNET. |"]
    perms += s.get("extra_permissions", [])
    perm_text = ("| Permission | Why |\n|---|---|\n" + "\n".join(perms)) if perms else "None. The manifest declares no permissions."
    fin = s.get("financial", "*My app doesn't provide any financial features* (personal record keeping only; no payments, loans or banking)")
    (root / "play").mkdir(exist_ok=True)
    (root / "play/data-safety.md").write_text(f"""# {n}: Play Console "App content" answers

{n} has **no INTERNET permission**, no account, no SDKs that send data (no Firebase, no analytics,
no ads, no crash reporting). `scripts/verify-release.sh` fails the build if INTERNET or AD_ID ever appears.

## Data safety
| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| (Because "No") Is all user data encrypted in transit? | Not asked |
| Account deletion | Not applicable: the app has no accounts |

Notes for the reviewer (if asked): data is stored only on the device. Android Auto Backup is enabled
(`dataExtractionRules`), which is a user-controlled Google/Android backup and does not count as collection
by the developer. The CSV backup is written only to a location the user picks through the system file picker.
{"Reminders are local notifications built on the phone (WorkManager); nothing is sent anywhere." if r else ""}

## Permissions (what the reviewer sees)
{perm_text}

No exact-alarm, SMS, contacts, location, camera or storage permissions.

## Other App content sections
| Section | Answer |
|---|---|
| Privacy policy | {PAGES}/{n}/web/privacy.html |
| App access | **All functionality is available without special access** (no login) |
| Ads | No ads |
| Content rating | IARC questionnaire: category *Utility, Productivity, Communication or Other*; answer No to everything → Everyone / 3+ |
| Target audience | {s.get("target", "18+")} |
| News app | No |
| Government app | No |
| Financial features | {fin} |
| Health | No |
| Store settings category | **{s["category"]}** ({s["category_why"]}) |
""", encoding="utf-8")

    (root / "docs").mkdir(exist_ok=True)
    (root / "docs/PLAY_FIRST_RELEASE.md").write_text(f"""# {n}: first release on Google Play

Package: `{s["pkg"]}` · Version: `1.0.0` (versionCode 1) · Texts and answers live in `play/`.

Ready in the repo: icon (`play/graphics/icon-512.png`), feature graphic (`play/graphics/feature-1024x500.png`),
listing texts EN + HI, release notes, data-safety answers, privacy policy and terms (in the app and on the web).
Still to do before the first upload: create the upload key and build the signed bundle (`docs/RELEASE.md`),
take screenshots (`scripts/screenshots.sh`, on an emulator).
{n} has no login and no Firebase, so there is **no fingerprint step** and no reviewer test account.

## 1. Create the app (Play Console → Home → Create app)
| Field | Value |
|---|---|
| App name | `{s["title_en"]}` |
| Default language | English (United States), en-US |
| App or game | App |
| Free or paid | Free |

## 2. Store settings
Grow users → Store presence → Store settings: category **{s["category"]}**, contact email = your developer Gmail,
website `{PAGES}/`.

## 3. App content (Policy → App content)
Answer every section from `play/data-safety.md` (privacy policy URL, App access: no restrictions, no ads,
content rating questionnaire, target audience, Data safety: **no data collected or shared**, financial features).
{s.get("policy_notes", "No sensitive-permission declaration is needed.")}

## 4. First upload: Internal testing
1. Test and release → Testing → Internal testing → Testers: reuse your testers email list.
2. Create new release → accept **Play App Signing** → upload `app-release.aab`.
3. Release name `1.0.0 (1)`, notes: paste `play/release-notes/1.0.0.play-console.txt` → Save → Review → Rollout.

## 5. Store listing
By hand: copy `play/listing/en-US/`, add the Hindi translation (hi-IN) from `play/listing/hi-IN/`, upload the icon,
feature graphic and screenshots. Or with the script once the {n} Play service account exists (`docs/RELEASE.md`):
`python3 tools/play/listing.py`.

## 6. Closed test → production (personal developer account)
Closed testing with **at least 12 testers for 14 days in a row** (the same Google Group as your other apps works),
then Dashboard → Apply for production → Production → create release from the tested bundle → Send for review.

### Checklist
- [ ] Upload key created, signed bundle built and checked (`scripts/verify-release.sh`)
- [ ] Screenshots EN + HI
- [ ] App created (Free)
- [ ] Store settings (category, contact email)
- [ ] App content complete (Data safety: no data collected)
- [ ] Internal release uploaded, Play App Signing accepted
- [ ] Store listing EN + HI with graphics
- [ ] Closed test: 12+ testers × 14 days
- [ ] Production release sent for review
""", encoding="utf-8")

    feats = "\n".join("* " + f for f in s["features"])
    (root / "README.md").write_text(f"""# {n}

{s["tagline"]}: Android, English + Hindi, **fully offline** (no internet permission, no account, no ads, no analytics).

{feats}
* CSV backup / restore through the system file picker; Android Auto Backup enabled
* Package `{s["pkg"]}`, minSdk 26, Kotlin + Jetpack Compose + Room{" + WorkManager" if r else ""}

## Build
```bash
. scripts/env.sh                  # JDK 21 from Android Studio
./gradlew :app:assembleDebug      # debug APK
python3 app/strings.py            # regenerate strings.xml (EN + HI) after editing texts
python3 scripts/art.py            # regenerate launcher icon, Play icon and feature graphic
python3 scripts/legal.py && python3 scripts/make_legal_pages.py   # legal texts → app assets → web/
```

## Release
[`docs/PLAY_FIRST_RELEASE.md`](docs/PLAY_FIRST_RELEASE.md) (Play Console walkthrough) and [`docs/RELEASE.md`](docs/RELEASE.md) (key, bundle, upload).

## Layout
| Path | What |
|---|---|
| `app/src/main/java/.../domain` | Models, rules and the CSV backup format (pure Kotlin) |
| `app/src/main/java/.../data` | Room database, repository, backup / reminder wiring, DataStore preferences |
| `app/src/main/java/.../ui` | ViewModels and Compose screens (shared components, settings, welcome) |
| `app/src/main/assets/legal` | Privacy policy and terms shown in the app (source for `web/`) |
| `play/` | Store listing texts, graphics, release notes, data-safety answers |
| `web/` | Public privacy / terms pages (GitHub Pages) |
| `tools/play/` | Upload listing and releases through the Play Developer API |
""", encoding="utf-8")
    print("play kit written for", n)
