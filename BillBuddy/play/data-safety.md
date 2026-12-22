# BillBuddy: Play Console "App content" answers

Since 1.1.0 BillBuddy shows one AdMob banner. The Google Mobile Ads SDK is the only part that sends data.
No account, no Firebase, no analytics of our own, no advertising ID. Bills, amounts and notes are never sent.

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

## Data safety
| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **Yes** |
| Is all of the user data collected by your app encrypted in transit? | **Yes** |
| Account creation | My app does not allow users to create an account |
| Do you provide a way for users to request that their data is deleted? | **No** (we hold none; the bills are deleted in the app) |

Tick these data types. For each: **Collected** and **Shared**, *not* processed ephemerally, **required**, purposes
**Advertising or marketing**, **Analytics**, **Fraud prevention, security and compliance** (for both collected and shared):

| Category | Data type |
|---|---|
| Location | Approximate location |
| App activity | App interactions |
| App info and performance | Crash logs; Diagnostics |
| Device or other IDs | Device or other IDs |

Do not tick Financial info: the bills stay on the phone.

Notes for the reviewer (if asked): data is stored only on the device. Android Auto Backup is enabled
(`dataExtractionRules`), which is a user-controlled Google/Android backup and does not count as collection
by the developer. The CSV backup is written only to a location the user picks through the system file picker.
Reminders are local notifications built on the phone (WorkManager); nothing about the bills is sent anywhere.

## Permissions (what the reviewer sees)
| Permission | Why |
|---|---|
| `POST_NOTIFICATIONS` | Daily bill reminder (asked at runtime on Android 13+; the app works without it) |
| `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `ACCESS_NETWORK_STATE` | Added by AndroidX WorkManager to run the daily reminder check and re-plan it after a reboot. |
| `INTERNET` | Loads the AdMob banner; nothing else uses it |

No exact-alarm, SMS, contacts or storage permissions.

## Other App content sections
| Section | Answer |
|---|---|
| Privacy policy | https://mayankkhandelwal1991.github.io/apps/BillBuddy/web/privacy.html |
| App access | **All functionality is available without special access** (no login) |
| Ads | **Yes, my app contains ads** |
| Advertising ID | **No**, the app does not use the advertising ID |
| Content rating | IARC questionnaire: category *Utility, Productivity, Communication or Other*; answer No to everything → Everyone / 3+ |
| Target audience | 18+ |
| News app | No |
| Government app | No |
| Financial features | *My app doesn't provide any financial features* (reminders and personal record keeping only; no payments, loans, bill-pay or banking) |
| Health | No |
| Store settings category | **Productivity** (it is a reminder app and makes no payments); Finance also fits but invites extra financial-features review |
