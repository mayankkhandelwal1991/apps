# Kids Fun Games: first release on Google Play

Package: `com.mayank.kidsfungames`. The app opens the Kids Quiz website (https://mayankkhandelwal1991.github.io/kidsQuiz/) in a WebView and shows only its games part.

## 1. Create the app (you, in Play Console)
Play Console → **Create app**
- App name: `Kids Fun Games: Learn & Play`
- Default language: English (United States)
- App or game: **Game** · Free
- Tick the declarations → **Create app**

## 2. Upload the first version (you)
Play Console → the new app → **Test and release → Production** (or Internal testing) → **Create new release**
- Play App Signing: keep **Use Google-generated key** (the default)
- Upload: `Games/KidsFunGames/release/kidsfungames-1.0.0-1.aab`
- Release name: `1 (1.0.0)` · Release notes: `First release.`
- **Save** (do not send yet). From now on the package exists, and Claude fills the store listing (step 3) through the API.

## 3. Store listing (Claude does this through the API once step 2 is saved)
Files in `play/`:
| Field | File |
|---|---|
| App name (≤30) | `listing/en-US/title.txt` |
| Short description (≤80) | `listing/en-US/short_description.txt` |
| Full description | `listing/en-US/full_description.txt` |
| App icon 512×512 | `graphics/icon-512.png` |
| Feature graphic 1024×500 | `graphics/feature-1024x500.png` |
| Phone screenshots 1080×1920 | `screenshots/en_*.png` |
Category: **Education** · Contact email: the Play account's Gmail · Website: https://mayankkhandelwal1991.github.io/apps/

## 4. App content (you, in Play Console → Policy → App content)
| Section | Answer |
|---|---|
| Privacy policy | https://mayankkhandelwal1991.github.io/kidsQuiz/privacy_policy.html (the same website and data as Kids Quiz) |
| App access | All functionality is available without special access (no login; everyone plays as a guest) |
| Ads | **Yes, contains ads** (AdMob only, child-directed, G rated, no personalised ads) |
| Content rating | Questionnaire: category *Reference, News or Educational*; no violence, no user chat, no purchases → **Everyone / PEGI 3** |
| Target audience | Same as Kids Quiz: ages **5 and under, 6–8, 9–12** (children) → Families policy applies; appeal to children: Yes |
| Teacher Approved / Designed for Families | Join *Families*: yes |
| News app | No |
| Data safety | below |
| Government app / Financial features / Health | No |

### Data safety
- Collects data: **Yes**. Encrypted in transit: **Yes**. Deletion request: via the support email.
| Data type | Why | Collected / shared |
|---|---|---|
| Personal info → **Name** (first name or nickname the child types, for the leaderboard) | App functionality | Collected, not shared |
| App activity → **App interactions** (scores, games/quizzes finished, anonymous daily totals) | App functionality, Analytics | Collected, not shared |
| Device or other IDs (a random ID made by the app; no advertising ID) | Analytics | Collected, not shared |
| AdMob (Google): approximate location from IP, app interactions, diagnostics, device IDs | Advertising, Fraud prevention, Analytics | Collected and shared (by the ads SDK) |
No Google sign-in, no push notifications, no purchases, no chat. The advertising ID permission is removed.

## 5. Send for review (you)
Publishing overview → **Send changes for review**.

## Ad IDs
Built in: the Kids Quiz AdMob app `ca-app-pub-6850862418034067~3871390457` and its units. The unit IDs are read online from `Games/ads.json` → `"com.mayank.kidsfungames"` (change them there, no release needed). A different AdMob *app* ID needs a new release.
