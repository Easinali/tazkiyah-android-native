# Tazkiyah — Play Store Checklist

App: `app.tazkiyah.prayer`, versionCode 1, versionName 1.0.0, minSdk 24, targetSdk 36, compileSdk 36.
Built and verified locally (see build output below in the repo history / release notes).

## Code / build — DONE
- [x] Surah Al-Fatiha shows 7 ayahs (Bismillah = Ayah 1). Bug was in `SurahDetailScreen.kt`: it dropped the first verse and renumbered the rest, showing 6. Fixed + unit test `testFatihaHasSevenAyahsWithBismillahAsAyahOne`.
- [x] targetSdk / compileSdk 36 — required for new apps from 31 Aug 2026 (extension ended 1 Nov 2026).
- [x] Release `bundleRelease` builds an `.aab`. Release signing is wired to `keystore.properties` (see below); without that file the bundle builds unsigned for CI verification.
- [x] `minifyEnabled false` for v1.0.0 — deliberate, to avoid R8 breaking Room/DataStore/WorkManager in the first release. Revisit before enabling.
- [x] No native (.so) libraries — 16 KB page-size requirement (from 1 Feb 2027) is satisfied by a pure-Kotlin app.
- [x] All network calls are HTTPS. No cleartext traffic.
- [x] Permissions actually used and runtime-requested: INTERNET, ACCESS_NETWORK_STATE, ACCESS_FINE/COARSE_LOCATION (only on GPS tap), POST_NOTIFICATIONS (only when alerts enabled), VIBRATE.
- [x] Privacy policy: `PRIVACY_POLICY.md` in this repo. Host it at a public URL and paste that URL in Play Console (Privacy policy field) and in the app's About/Settings if you add the link.

## Release signing — YOU MUST DO THIS ONCE
1. Create the upload keystore (do this on your own computer, keep it backed up — losing it = you can never update the app):
   ```
   keytool -genkeypair -v -keystore tazkiyah-upload-key.keystore -alias tazkiyah-upload -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Copy `keystore.properties.template` to `keystore.properties`, fill in `storeFile`, `storePassword`, `keyAlias`, `keyPassword`.
3. Run `./gradlew bundleRelease` — the signed `.aab` is at `app/build/outputs/bundle/release/app-release.aab`.
4. In Play Console, enrol in **Play App Signing** (recommended): upload this keystore as the upload key; Google manages the final signing key.
5. NEVER commit `keystore.properties`, `*.jks`, or `*.keystore` (they are gitignored).

## Data Safety (Play Console) — fill in exactly like this
- Location (precise): **Collected, optional, not shared**. Purpose: app functionality (prayer times / nearest mosque). Ephemeral / on-device only — the app does not upload it. (If Play Console forces a "collected" answer, declare it as collected but not shared, and note it is used on-device.)
- No other personal data collected: no name, email, contacts, photos, files, device IDs, or financial data. No data shared with third parties. No ads, no analytics.
- Data deletion: nothing to delete server-side (no account / no server data). Uninstall removes all on-device data.

## Still needed from you (Play Console, cannot be done in code)
- [ ] Google Play developer account ($25 one-time) + app created in Play Console.
- [ ] **Closed testing first:** new personal accounts must run a closed test with at least 12 testers for 14 days before production access. Upload the AAB to the closed-testing track first.
- [ ] Store listing: 512x512 app icon (use `Logo.png`), feature graphic 1024x500, at least 2 phone screenshots (1080x1920 or similar), short description (max 80 chars), full description, category (Lifestyle / Books & Reference — pick one), content rating questionnaire, contact email.
- [ ] Privacy policy URL (host `PRIVACY_POLICY.md` — e.g. GitHub Pages / your site) pasted in Play Console.
- [ ] Content rating + target audience / news app declarations in Play Console.
- [ ] Upload the signed AAB, fill the release notes, submit for review.

## Build commands
```
./gradlew --no-daemon clean testDebugUnitTest assembleDebug   # tests + debug APK
./gradlew --no-daemon bundleRelease                          # Play Store .aab
```
CI: `.github/workflows/build-debug.yml` (debug APK) and `.github/workflows/build-release.yml` (tests + release AAB, unsigned unless keystore secrets are set).
