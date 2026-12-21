# Solar System Explorer: Play Console "App content" answers

Solar System Explorer has no account, no login and no in-app purchases. Game progress and settings are stored only on the phone.
The only third-party SDK is **Google AdMob** (`play-services-ads`), which is on Google Play's
Families self-certified ads SDK list (version 19.0.0 or later). Every ad request is marked child-directed
with maximum ad content rating **G**; the `AD_ID` permission is removed from the manifest.

> Check the AdMob answers below against Google's own disclosure page before submitting: https://developers.google.com/admob/android/privacy/play-data-disclosure

## Data safety
| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **Yes** (by the AdMob SDK only) |
| Is all of the user data collected by your app encrypted in transit? | **Yes** |
| Do you provide a way for users to request that their data is deleted? | No account exists; answer as Google's AdMob guidance says |

Data types (collected **and** shared, by AdMob; not linked to an identity; processed ephemerally where Google says so):
| Data type | Purposes |
|---|---|
| Location → Approximate location (derived from IP address) | Advertising or marketing; Fraud prevention, security and compliance |
| App activity → App interactions | Advertising or marketing; Analytics; Fraud prevention |
| App info and performance → Crash logs, Diagnostics | Analytics; Fraud prevention |
| Device or other IDs | Advertising or marketing; Fraud prevention (the advertising ID itself is not available: AD_ID removed, child-directed) |

The developer collects nothing: no analytics, no crash reporting. The game downloads one public file
(`Games/ads.json` on GitHub Pages) with its ad unit IDs and sends nothing about the player.

## Permissions (what the reviewer sees)
| Permission | Why |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | Loading ads (AdMob) and the public ad settings file. The game itself works fully offline. |
| `VIBRATE` | Short buzz when a level event happens; can be switched off in Settings |

`com.google.android.gms.permission.AD_ID` is **removed** (`tools:node="remove"`).

## Other App content sections
| Section | Answer |
|---|---|
| Privacy policy | https://mayankkhandelwal1991.github.io/apps/Games/GAME_31_Solar_System_Explorer/web/privacy.html |
| App access | All functionality is available without special access (no login) |
| Ads | **Yes, my app contains ads** |
| Content rating | IARC questionnaire: category **Game**; no violence, fear, sexuality, language, drugs, gambling or user interaction / chat / sharing of location → expected **Everyone / PEGI 3** |
| Target audience | **Only child ages**: 5 and under, 6-8 and/or 9-12 as fits the game. Do not tick 13+ : AdMob's automatic Families ad filter needs child-only ages. The **Families policy** applies |
| Appeal to children | Yes (bright, simple game) |
| Families: ads | AdMob only (self-certified), child-directed treatment + max rating G on every request, no personalised ads, interstitials only between levels and capped, no rewarded ad needed to progress |
| Families: external links | Rate us, Share, More games and the privacy policy link are behind a parental gate (multiplication on a keypad) |
| News app | No |
| Government app | No |
| Financial features | None |
| Health | Not a health app |
| Data safety | As above |
| In-app purchases | None |

## Store settings
| Field | Value |
|---|---|
| App or game | Game |
| Category | Educational |
| Tags | Up to 5, e.g. Puzzle, Casual, Kids, Offline, Relaxing |
| Contact email | mayankkhandelwal1991@gmail.com |
| Website | https://mayankkhandelwal1991.github.io/apps/ |
