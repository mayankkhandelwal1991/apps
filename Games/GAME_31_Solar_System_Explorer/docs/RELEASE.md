# Build and sign

1. Upload key (done once, 2026-12-08): `scripts/create-upload-key.sh` → `~/keystores/solarsystemexplorer/`
   (`solarsystemexplorer-upload.jks` + `keystore.properties`, random passwords, never in git). **Back up that folder.**
2. AdMob IDs: `~/keystores/solarsystemexplorer/admob.properties` (see `admob/README.md`).
3. `. scripts/env.sh && ./gradlew :app:testDebugUnitTest :app:bundleRelease`
   → `app/build/outputs/bundle/release/app-release.aab`. The build stops if the upload key is missing.
4. Version: `versionCode` / `versionName` in `app/build.gradle.kts`; raise `versionCode` for every upload.
5. Use Play App Signing (Google keeps the app signing key; this key only uploads).
