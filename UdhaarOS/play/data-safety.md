# Play Console answers (UdhaarOS 1.0.0)

Keep in sync with `app/src/main/assets/legal/privacy_*.txt` and the manifest.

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
