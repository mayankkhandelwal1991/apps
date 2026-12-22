# Play Console answers (UdhaarOS 1.0.0)

Keep in sync with `app/src/main/assets/legal/privacy_*.txt` and the manifest.

## Update 22 Dec 2026: ads (AppKit), read this first
From this release the app shows Google AdMob ads (banner, interstitial, rewarded, rewarded
interstitial, app open and native, set in `AppKit/ads.json`). Ads are non-personalised, rated PG,
and the AD_ID permission is removed. This overrides any "no ads / no INTERNET" answer below.

| Play Console section | New answer |
|---|---|
| Ads | **Yes, my app contains ads** |
| Data safety: collects or shares data? | **Yes** |
| Data types (collected and shared, by the Google Mobile Ads SDK) | Location: *Approximate location* (from IP); App activity: *App interactions*; App info and performance: *Diagnostics*, *Crash logs*; Device or other IDs: *Device or other IDs* (app set ID) |
| Purposes | Advertising or marketing; Analytics; Fraud prevention, security and compliance |
| Processed ephemerally? | No |
| Required or optional? | Required (the free app shows ads) |
| Encrypted in transit? | Yes |
| Can users request deletion? | The app's own data: yes, it is on the phone. Ad data: handled by Google |
| App data (entries, names) | Still stays on the phone. The Google Drive backup is a file the user sends to their own Drive through Android's share sheet; the developer never receives it |

## App content
| Question | Answer |
|---|---|
| Privacy policy URL | https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/privacy.html |
| Ads | **No** ads |
| App access | Login required (Google sign-in). Choose *All or some functionality is restricted* and add the instruction: "Tap Continue with Google and sign in with any Google account. No invitation, code or payment is needed." |
| Target audience | 18+ only. Not designed for children |
| Content rating | Utility / productivity. No violence, gambling, user-to-user communication or UGC shared with others |
| Financial features declaration | **None of**: lending, loans, payments, crypto, banking. Bookkeeping/ledger only (app does not move or hold money) |
| Government app / news / health | No |
| Account deletion | In-app: Settings → Delete account. Web URL: https://mayankkhandelwal1991.github.io/apps/UdhaarOS/web/delete-account.html |

## Data safety
Encrypted in transit: **Yes**. Users can request deletion: **Yes**. Data shared with third parties: **No**
(Firebase is a service provider processing on our behalf, which Play does not count as sharing).

| Data type | Collected | Purpose | Optional? |
|---|---|---|---|
| Personal info → Email address | Yes | Account management (Google sign-in) | Required |
| Personal info → Phone number | Yes | Account management (OTP login, when enabled) and shop profile | Optional |
| Personal info → Name (owner name, shop name, customer names; Google account name) | Yes | App functionality, Account management | Required |
| Personal info → Address (customer address) | Yes | App functionality | Optional |
| Personal info → Other info (customer mobile numbers) | Yes | App functionality | Optional |
| Financial info → Other financial info (credit/payment entries, balances) | Yes | App functionality | Required |
| App activity → App interactions | Yes | Analytics (Firebase Analytics, no ad ID) | Required |
| App info and performance → Crash logs, Diagnostics | Yes | Analytics / app stability (Crashlytics) | Required |
| Device or other IDs | Yes: Firebase installation ID only (no advertising ID) | Analytics | Required |
| Location, contacts, messages, photos, files, audio, health, web history | **No** | | |

Collection is **not** processed ephemerally. Nothing is used for advertising or marketing.
