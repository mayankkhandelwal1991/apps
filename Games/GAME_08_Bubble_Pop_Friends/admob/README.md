# AdMob for Bubble Pop Friends

## Status
Integrated (Google Mobile Ads SDK `play-services-ads` 25.5.0). A release build uses the IDs in
`Games/ads.json`. Debug builds always use test ads.

## Families compliance (Google Play, verified 2026-12-08)
- Google AdMob (`play-services-ads`) is on the Families self-certified ads SDK list, "19.0.0 or later"
  (https://support.google.com/googleplay/android-developer/answer/9283445).
- Every request is child-directed (`setAgeRestrictedTreatment(CHILD)`) with `MAX_AD_CONTENT_RATING_G`,
  set before `MobileAds.initialize` (`SHARED/gamekit/.../Ads.kt`). AdMob docs: child-directed requests
  get no personalised ads and no advertising ID.
- `com.google.android.gms.permission.AD_ID` is removed in the manifest.
- In AdMob, also mark the app as **designed for children / child-directed** (App settings) and set the
  maximum ad content rating to **G** (Blocking controls → Content rating).
- AdMob limits ads to Families-approved ones by itself only if the AdMob app is linked to this game's Play listing and
  Play Console > Target audience has **only child age groups** (https://support.google.com/admob/answer/6223431).

## Real IDs: `Games/ads.json`
One file holds the IDs of every game, one line per package name. The game downloads it from GitHub Pages at each start,
so a pushed change reaches players without a new release (GitHub Pages caches it for about 10 minutes).
- `banner`, `interstitial`, `rewarded`: ad unit IDs. Changeable at any time. Only units of our own AdMob account are accepted.
- `ads`: `false` switches this game's ads off.
- `appId`: AdMob reads it from the manifest, so a changed app ID needs a **new release**.

For now, games without their own AdMob app share the IDs of Animal Rescue Puzzle. Give each game its own AdMob app, linked to its Play listing.
Offline or if the download fails, the last downloaded IDs are used, else the ones built into the app.

## Placements
| Format | Where | Limits |
|---|---|---|
| Banner | One strip at the bottom of the home, level and game screens (`Ads.BannerStrip`) | Marked "Advert", own strip, height reserved; `"banner": "off"` in `ads.json` hides it |
| Interstitial | After a level, only on the "Next" button | Every 3rd level, ≥ 2 min apart, none in the first 2 min |
| Rewarded | Optional offer (`AdOffer`), labelled "AD" | Only if the player chooses it; never required to progress |

Every ad offer and every link to our other games carries an "AD" label (`AdTag`, `AdOffer` in the shared kit).

## Testing ads
- Debug build: Google test ads ("Test Ad" label). Safe to tap.
- Never tap your own live ads; add your phone as a test device in AdMob if you test a release build.
- Offline: no ad is shown and nothing waits for one.
