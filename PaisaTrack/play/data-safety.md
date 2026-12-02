# PaisaTrack: Play Console "App content" answers

PaisaTrack has **no INTERNET permission**, no account, no SDKs that send data (no Firebase, no analytics,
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
