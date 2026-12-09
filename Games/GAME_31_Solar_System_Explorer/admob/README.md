# AdMob for Solar System Explorer

## Status
Integrated (Google Mobile Ads SDK `play-services-ads` 25.5.0). **Every build uses Google's test ads** until the
real IDs file exists. Debug builds always use test ads.

## Families compliance (Google Play, verified 2026-12-08)
- Google AdMob (`play-services-ads`) is on the Families self-certified ads SDK list, "19.0.0 or later"
  (https://support.google.com/googleplay/android-developer/answer/9283445).
- Every request is child-directed (`TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE`) with `MAX_AD_CONTENT_RATING_G`,
  set before `MobileAds.initialize` (`SHARED/gamekit/.../Ads.kt`). AdMob docs: child-directed requests
  get no personalised ads and no advertising ID.
- `com.google.android.gms.permission.AD_ID` is removed in the manifest.
- In AdMob, also mark the app as **designed for children / child-directed** (App settings) and set the
  maximum ad content rating to **G** (Blocking controls → Content rating).
- The newer `setAgeRestrictedTreatment(CHILD)` API replaces the tag in recent SDK docs; switch to it
  when updating the SDK.

## Real IDs (never in git)
All the games share **one AdMob app**: put its IDs in `~/keystores/games/admob.properties` and every game uses them.
(A per-game file `~/keystores/solarsystemexplorer/admob.properties`, if created later, overrides the shared one for this game.)
Format:
```
appId=ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY
banner=ca-app-pub-XXXXXXXXXXXXXXXX/1111111111
interstitial=ca-app-pub-XXXXXXXXXXXXXXXX/2222222222
rewarded=ca-app-pub-XXXXXXXXXXXXXXXX/3333333333
```
Then `./gradlew :app:bundleRelease`. `BuildConfig.ADS_LIVE` is true only when this file was used.

## Placements
| Format | Where | Limits |
|---|---|---|
| Adaptive banner | Main menu, level select | Not on the puzzle screen, away from game buttons |
| Interstitial | After a level, when the player taps Next or Levels | Every 3rd level, ≥ 2 min apart, none in the first 2 min |
| Rewarded | Not used in this game | (kit supports it; never required to progress) |

## Testing ads
- Debug build: Google test ads ("Test Ad" label). Safe to tap.
- Never tap your own live ads; add your phone as a test device in AdMob if you test a release build.
- Offline: no ad is shown and nothing waits for one.
