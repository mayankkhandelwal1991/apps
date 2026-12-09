# Solar System Explorer: first release on Google Play

Package `com.mayank.solarsystemexplorer` · version 1.0.0 · everything to paste is in `play/`.

1. **AdMob** (once per game): create the app in AdMob and three ad units (banner, interstitial, rewarded),
   mark the app as **designed for children** in AdMob, then write the IDs to
   `~/keystores/solarsystemexplorer/admob.properties` (see `admob/README.md`) and rebuild.
   Without that file the build uses Google's test ads.
2. **Build**: `./gradlew :app:bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`.
3. **Play Console → Create app**: name `Solar System Explorer: Kids`, default language English (US), **Game**, **Free**.
4. Add the app to the service account `play-publisher@udhaaros-mk.iam.gserviceaccount.com`
   (Users and permissions) so releases can be managed by the Play API afterwards.
5. **App content**: answer every section from `play/data-safety.md` (privacy policy, ads = yes, target
   audience incl. children → Families policy, content rating, data safety).
6. **Store listing**: title, short and full description from `play/listing/en-US/`, icon and feature graphic
   from `play/graphics/`, phone screenshots from `play/screenshots/`.
7. **Testing → Internal testing**: upload the AAB, release notes from `play/release-notes/1.0.0.txt`, then **Send for review**.
8. When it is approved: Production → create release from the same bundle (or ask Claude to promote it by the API).
