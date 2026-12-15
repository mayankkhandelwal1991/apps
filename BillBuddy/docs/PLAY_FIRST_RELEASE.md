# BillBuddy: first release on Google Play

Package: `com.mayank.billbuddy` · Version: `1.0.0` (versionCode 1) · Texts and answers live in `play/`.

Ready: signed bundle (`app/build/outputs/bundle/release/app-release.aab`, rebuild with `docs/RELEASE.md`), icon,
feature graphic, 6 EN + 6 HI screenshots, listing texts, release notes, data-safety answers, public privacy page.
BillBuddy has no login and no Firebase, so there is **no fingerprint step** and no reviewer test account.

## 1. Create the app (Play Console → Home → Create app)
| Field | Value |
|---|---|
| App name | `BillBuddy: Bill & EMI Reminder` |
| Default language | English (United States), en-US |
| App or game | App |
| Free or paid | Free |

## 2. Store settings
Grow users → Store presence → Store settings: category **Productivity** (a reminder app; Finance also fits), contact email = your
developer Gmail, website `https://mayankkhandelwal1991.github.io/apps/`.

## 3. App content (Policy → App content)
Answer every section from `play/data-safety.md` (privacy policy URL, App access: no restrictions, contains ads,
content rating questionnaire, target audience 18+, Data safety: **only what the AdMob SDK collects**, financial
features: none). Permissions are explained in `play/data-safety.md`; no sensitive-permission declaration is
needed (notifications only, no exact alarms or SMS).

## 4. First upload: Internal testing
1. Test and release → Testing → Internal testing → Testers: reuse your testers email list.
2. Create new release → accept **Play App Signing** → upload `app-release.aab`.
3. Release name `1.0.0 (1)`, notes: paste `play/release-notes/1.0.0.play-console.txt` → Save → Review → Rollout.

## 5. Store listing
Either by hand (copy `play/listing/en-US/`, add Hindi translation from `play/listing/hi-IN/`, upload graphics and
screenshots) or with the script once the BillBuddy service account exists (`docs/RELEASE.md`):
`python3 tools/play/listing.py`.

## 6. Closed test → production (personal developer account)
Closed testing with **at least 12 testers for 14 days in a row** (the same Google Group as your other apps works),
then Dashboard → Apply for production → Production → create release from the tested bundle → Send for review.

### Checklist
- [ ] App created (Free)
- [ ] Store settings (category, contact email)
- [ ] App content complete (Data safety as in `play/data-safety.md`)
- [ ] Internal release uploaded, Play App Signing accepted
- [ ] Store listing EN + HI with graphics
- [ ] Closed test: 12+ testers × 14 days
- [ ] Production release sent for review
