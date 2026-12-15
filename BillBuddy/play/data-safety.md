# BillBuddy: Play Console "App content" answers

Since 1.1.0 BillBuddy shows one AdMob banner. The Google Mobile Ads SDK is the only part that sends data.
No account, no Firebase, no analytics of our own, no advertising ID. Bills, amounts and notes are never sent.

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
