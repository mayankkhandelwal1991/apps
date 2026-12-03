# BillBuddy: Play Console "App content" answers

BillBuddy has **no INTERNET permission**, no account, no SDKs that send data (no Firebase, no analytics,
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
Reminders are local notifications built on the phone (WorkManager); nothing is sent anywhere.

## Permissions (what the reviewer sees)
| Permission | Why |
|---|---|
| `POST_NOTIFICATIONS` | Daily bill reminder (asked at runtime on Android 13+; the app works without it) |
| `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `ACCESS_NETWORK_STATE` | Added by AndroidX WorkManager to run the daily reminder check and re-plan it after a reboot. No network access is possible without INTERNET. |

No exact-alarm, SMS, contacts or storage permissions.

## Other App content sections
| Section | Answer |
|---|---|
| Privacy policy | https://mayankkhandelwal1991.github.io/apps/BillBuddy/web/privacy.html |
| App access | **All functionality is available without special access** (no login) |
| Ads | No ads |
| Content rating | IARC questionnaire: category *Utility, Productivity, Communication or Other*; answer No to everything → Everyone / 3+ |
| Target audience | 18+ |
| News app | No |
| Government app | No |
| Financial features | *My app doesn't provide any financial features* (reminders and personal record keeping only; no payments, loans, bill-pay or banking) |
| Health | No |
| Store settings category | **Productivity** (it is a reminder app and makes no payments); Finance also fits but invites extra financial-features review |
