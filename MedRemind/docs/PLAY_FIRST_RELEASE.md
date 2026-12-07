# MedRemind: first release on Google Play

Package: `com.mayank.medremind` · Version: `1.0.0` (versionCode 1) · Texts and answers live in `play/`.

Ready in the repo: icon (`play/graphics/icon-512.png`), feature graphic (`play/graphics/feature-1024x500.png`),
listing texts EN + HI, release notes, data-safety answers, privacy policy and terms (in the app and on the web).
Still to do before the first upload: create the upload key and build the signed bundle (`docs/RELEASE.md`),
take screenshots (`scripts/screenshots.sh`, on an emulator).
MedRemind has no login and no Firebase, so there is **no fingerprint step** and no reviewer test account.

## 1. Create the app (Play Console → Home → Create app)
| Field | Value |
|---|---|
| App name | `MedRemind: Pill Reminder` |
| Default language | English (United States), en-US |
| App or game | App |
| Free or paid | Free |

## 2. Store settings
Grow users → Store presence → Store settings: category **Medical**, contact email = your developer Gmail,
website `https://mayankkhandelwal1991.github.io/apps/`.

## 3. App content (Policy → App content)
Answer every section from `play/data-safety.md` (privacy policy URL, App access: no restrictions, no ads,
content rating questionnaire, target audience, Data safety: **no data collected or shared**, financial features).
**Health apps declaration** (App content → Health apps): select *Medication and treatment management* (reminders, refill tracking).
It is not a medical device and gives no medical advice; the disclaimer is in the app, listing and terms.
Data safety: health info (medicines, doses) is stored **only on the device** and never transmitted, so it is *not collected*.
Exact alarms: `SCHEDULE_EXACT_ALARM` is user-granted (no Play declaration needed; `USE_EXACT_ALARM` is **not** used).

## 4. First upload: Internal testing
1. Test and release → Testing → Internal testing → Testers: reuse your testers email list.
2. Create new release → accept **Play App Signing** → upload `app-release.aab`.
3. Release name `1.0.0 (1)`, notes: paste `play/release-notes/1.0.0.play-console.txt` → Save → Review → Rollout.

## 5. Store listing
By hand: copy `play/listing/en-US/`, add the Hindi translation (hi-IN) from `play/listing/hi-IN/`, upload the icon,
feature graphic and screenshots. Or with the script once the MedRemind Play service account exists (`docs/RELEASE.md`):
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
