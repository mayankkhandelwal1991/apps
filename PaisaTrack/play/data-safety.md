# PaisaTrack: Play Console "App content" answers

PaisaTrack has **no INTERNET permission**, no account, no SDKs that send data (no Firebase, no analytics,
no ads, no crash reporting). `scripts/verify-release.sh` fails the build if INTERNET or AD_ID ever appears.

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
| Does your app collect or share any of the required user data types? | **No** |
| (Because "No") Is all user data encrypted in transit? | Not asked |
| Account deletion | Not applicable: the app has no accounts |

Notes for the reviewer (if asked): data is stored only on the device. Android Auto Backup is enabled
(`dataExtractionRules`), which is a user-controlled Google/Android backup and does not count as collection
by the developer. The CSV backup is written only to a location the user picks through the system file picker.

## Other App content sections
| Section | Answer |
|---|---|
| Privacy policy | https://mayankkhandelwal1991.github.io/apps/PaisaTrack/web/privacy.html |
| App access | **All functionality is available without special access** (no login) |
| Ads | No ads |
| Content rating | IARC questionnaire: category *Utility, Productivity, Communication or Other*; answer No to everything → Everyone / 3+ |
| Target audience | 18+ |
| News app | No |
| Government app | No |
| Financial features | *My app doesn't provide any financial features* (personal record keeping only, no payments, loans or banking) |
| Health | No |
| Store settings category | **Finance** is the natural Play category for expense trackers; if you want to avoid extra Finance declarations, choose **Productivity** |
