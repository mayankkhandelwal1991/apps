# MedRemind: Play Console "App content" answers

MedRemind has **no INTERNET permission**, no account, no SDKs that send data (no Firebase, no analytics,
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
| `POST_NOTIFICATIONS` | Daily reminder (asked at runtime on Android 13+; the app works without it) |
| `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `ACCESS_NETWORK_STATE` | Added by AndroidX WorkManager to run the daily reminder check and re-plan it after a reboot. No network access is possible without INTERNET. |
| `SCHEDULE_EXACT_ALARM` | Dose alerts at the exact medicine time. Not granted by default on Android 14+; the app asks the user and falls back to inexact alarms. |
| `RECEIVE_BOOT_COMPLETED` | Set the next dose alarm again after the phone restarts. |

No exact-alarm, SMS, contacts, location, camera or storage permissions.

## Other App content sections
| Section | Answer |
|---|---|
| Privacy policy | https://mayankkhandelwal1991.github.io/apps/MedRemind/web/privacy.html |
| App access | **All functionality is available without special access** (no login) |
| Ads | No ads |
| Content rating | IARC questionnaire: category *Utility, Productivity, Communication or Other*; answer No to everything → Everyone / 3+ |
| Target audience | 18+ only |
| News app | No |
| Government app | No |
| Financial features | *My app doesn't provide any financial features* (personal record keeping only; no payments, loans or banking) |
| Health | No |
| Store settings category | **Medical** (medicine reminders and refill tracking (complete the Health apps declaration in Play Console)) |
