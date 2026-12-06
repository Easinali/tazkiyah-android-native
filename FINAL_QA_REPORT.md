# Tazkiyah Android Native — Final QA Report

- **Application ID:** `app.tazkiyah.prayer`
- **Repository:** `https://github.com/Easinali/tazkiyah-android-native`
- **Reference Design:** `Salah_Timer` (untouched)
- **CI Workflow:** `.github/workflows/build-debug.yml` (`./gradlew --no-daemon --console=plain clean testDebugUnitTest assembleDebug` -> `app-debug-apk`)
- **Report Date:** 2026-12-06

> **Honesty & Verification Note:** The local Windows workstation has no JDK/Android SDK or attached Android device/emulator. Therefore, compilation and JUnit tests run on GitHub Actions (`ubuntu-latest`), and interactive device/emulator checks are marked `UNVERIFIED` until manually tested on the downloaded `app-debug-apk`.

---

## 1. Screen & Feature Matrix

| Screen / Feature | Implementation Status | Verification Status | Notes |
| --- | --- | --- | --- |
| App Branding & Launcher Icon | Implemented (`Logo.png` from repo root) | `UNVERIFIED` (Device) | Copied to Android mipmap/drawable resources without modifying root `Logo.png`. |
| Themes (`Light`, `Dark`, `Night-Red`) | Implemented (`Theme.kt`, `SettingsModal.kt`, `HomeScreen.kt`) | `UNVERIFIED` (Device) | Status bar & navigation bar colors and icon contrast (`isAppearanceLightStatusBars`) adapt to all 3 themes. |
| System Bars & Insets | Implemented (`MainActivity.kt`) | `UNVERIFIED` (Device) | `enableEdgeToEdge()` + single `safeDrawingPadding()` on root `Surface`. |
| Android Back Hierarchy | Implemented (`MainActivity.kt`) | `UNVERIFIED` (Device) | Closes drawer -> modal -> detail -> previous tab in stack -> double-press Back on Home to exit. |
| Home Screen & Hero Card | Implemented (`HomeScreen.kt`, `HeroCard.kt`, `CircularCountdownDial.kt`) | `PASS` (Calc Unit Test) / `UNVERIFIED` (UI) | Lighter diagonal `lerp` gradient, right-aligned Current/Next Waqt boxes, circular countdown dial. |
| Top Date & Location Card | Implemented (`TopMiniCard.kt`, `DistrictSelectorModal.kt`) | `UNVERIFIED` (UI) | Calendar icon placed in `TopMiniCard`; English, Bangla, and Hijri dates stacked; GPS auto-select button in District modal. |
| Ramadan Countdown & Sun/Nafl | Implemented (`RamadanCountdownCard.kt`, `SunNaflSection.kt`) | `PASS` (Calc Unit Test) | Single-line countdown boxes; localized Suhoor/Sunrise/Iftar & Nafl times. |
| Daily Inspiration & Notifications | Implemented (`DailyInspirationCard.kt`, `NotificationModal.kt`, `NotificationHelper.kt`) | `UNVERIFIED` (Device) | Daily Ayah & Hadith, Adhan chime player (`AdhanPlayer`), Waqt notification alerts. |
| Bottom Navigation Bar | Implemented (`BottomNavigationBar.kt`) | `UNVERIFIED` (UI) | Slimmer height, animated capsule highlight, rounded top surface, Home/Quran/Hadith/Dua/Mosque tabs. |
| Quran Reader & 3 Arabic Scripts | Implemented (`QuranScreen.kt`, `SurahDetailScreen.kt`, `Type.kt`) | `PASS` (Asset UTF-8 Test) / `UNVERIFIED` (UI) | 114 Surahs offline (`quran_bundled.json`, 0 `U+FFFD` chars); Amiri, IndoPak (`indopak_regular.ttf`), Uthmani (`uthmani_regular.ttf`) scripts; online recitation audio (`cdn.islamic.network`, requires internet). |
| Hadith Reader | Implemented (`HadithScreen.kt`, `HadithRepository.kt`) | `PASS` (Asset UTF-8 Test) / `UNVERIFIED` (UI) | Bundled books/chapters/featured hadiths offline; full chapters fetched via `fawazahmed0/hadith-api` with loading/empty/error/retry states and English fallback for blank Bengali entries. |
| Dua & Dhikr | Implemented (`DuaScreen.kt`, `DuasRepository.kt`) | `PASS` (Unit Test) / `UNVERIFIED` (UI) | 125 numbered Duas across categories offline (`duas_bundled.json`, `dua_translations_en.json`). |
| Mosque Directory & Maps | Implemented (`MosqueScreen.kt`, `LocationHelper.kt`) | `UNVERIFIED` (Device) | Offline directory + GPS distance sorting, Google Maps search (`mosque near me` or typed query), Directions button on cards & detail (`openMosqueDirections`), Add/Edit Mosque with GPS or manual Lat/Lng. |
| Qibla Compass | Implemented (`QiblaScreen.kt`) | `UNVERIFIED` (Sensor/Device) | Bearing calculation + sensor listener with manual calibration slider fallback. |
| Digital Tasbih | Implemented (`TasbihScreen.kt`) | `UNVERIFIED` (Device) | Dhikr selector, target cycles, counter & reset. |
| Monthly Calendar & PDF Print | Implemented (`MonthlyCalendarScreen.kt`) | `UNVERIFIED` (Device) | Month navigation + `WebView` / `PrintManager` PDF export. |
| Sidebar Drawer | Implemented (`SidebarDrawer.kt`) | `UNVERIFIED` (UI) | Guest/Profile login, data backup export, Developer Info card, calendar & settings shortcuts. |

---

## 2. Five-Language Localization Coverage

Configured languages in `LanguageManager.kt` (`Lang` enum):
1. **Bengali (`bn`) — `বাংলা` (`🇧🇩`)** — `PASS` (UI & Offline Data) / `UNVERIFIED` (Device UI)
   - Full UI strings via `L10n.tr`, Bangla digits/dates, bundled `HindSiliguri` + `Amiri`/`IndoPak`/`Uthmani`, offline Quran, offline Duas, online/offline Hadith.
2. **English (`en`) — `English` (`🇬🇧`)** — `PASS` (UI & Unit Tests) / `UNVERIFIED` (Device UI)
   - Full UI strings, English dates/digits, `en.sahih` Quran (online, cached; Fatiha offline), `eng-*` Hadith (online), bundled English Duas.
3. **Hindi (`hi`) — `हिन्दी` (`🇮🇳`)** — `PASS` (UI Key Completeness Test) / `UNVERIFIED` (Device UI)
   - Full UI chrome via `AppStrings` (`>120` keys verified in `testFiveLanguageCompleteness`), `hi.hindi` Quran (online, cached).
   - **Disclosed Limitation:** Verified Hindi Hadith and Hindi Dua datasets are not bundled/configured in the upstream sources; Hadith and Dua bodies display verified English translations with Hindi UI chrome.
4. **Urdu (`ur`) — `اردو` (`🇵🇰`)** — `PASS` (UI Key Completeness Test, RTL `LayoutDirection.Rtl`) / `UNVERIFIED` (Device UI)
   - Full UI chrome via `AppStrings`, RTL layout direction (`Theme.kt`), `ur.jalandhry` Quran (online, cached), `urd-*` Hadith (online, with `eng-*` fallback).
   - **Disclosed Limitation:** Verified Urdu Dua dataset is not bundled; Dua bodies display Arabic + English with Urdu UI chrome.
5. **Persian (`fa`) — `فارسی` (`🇮🇷`)** — `PASS` (UI Key Completeness Test, RTL `LayoutDirection.Rtl`) / `UNVERIFIED` (Device UI)
   - Full UI chrome via `AppStrings`, RTL layout direction (`Theme.kt`), `fa.makarem` Quran (online, cached).
   - **Disclosed Limitation:** Verified Persian Hadith and Persian Dua datasets are not bundled/configured; Hadith and Dua bodies display verified English translations with Persian UI chrome.

---

## 3. Offline vs. Online Feature Breakdown

- **100% Offline (Bundled):** Prayer & Ramadan solar calculations, 64 Bangladesh districts, Quran Arabic + Bengali (`quran_bundled.json`), 125 Duas (`duas_bundled.json`, `dua_translations_en.json`), Hadith books/chapters/featured items (`hadiths_bundled.json`), bundled Dhaka mosques, Qibla math, Tasbih, Monthly Calendar & PDF print, Adhan chime audio.
- **Online (Cached after first load):** Quran translations for EN/HI/UR/FA (`api.alquran.cloud`), full Hadith chapter lists (`cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1`).
- **Online Only:** Quran Surah recitation audio (`cdn.islamic.network`), Google Maps search & turn-by-turn directions.

---

## 4. Release Signing Status

- Release keystore and signing secrets are **not** stored in the repository and were not modified.
- A signed Play Store `.aab` cannot be produced without the release keystore; GitHub Actions builds and uploads the verified debug APK (`app-debug-apk`).
