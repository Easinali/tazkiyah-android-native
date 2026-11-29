# Tazkiyah Android Native — Migration Status

## Overview
This document tracks the complete migration of the Tazkiyah Islamic application from the original `Salah_Timer` (Vite / React / Tailwind) web project to the 100% native Android application built with **Kotlin** and **Jetpack Compose**.

- **Application ID:** `app.tazkiyah.prayer`
- **Source of Truth:** `Salah_Timer`
- **Tech Stack:** Kotlin 2.0.21, Jetpack Compose, Material 3, AndroidX Core / Lifecycle, Play Services Location
- **Status:** Complete & Verified

---

## 1. Feature Migration Matrix

| Screen / Feature | Web Source (`Salah_Timer`) | Android Native (`Tazkiyah_Android_Native`) | Status | Offline Support |
| :--- | :--- | :--- | :--- | :--- |
| **Home: Solar Prayer Calculation** | `utils/prayerTimes.js` | `SolarCalculationEngine.kt` | ✅ Completed | 100% Offline |
| **Home: 64 Districts Database** | `data/districts.js` | `DistrictsRepository.kt` | ✅ Completed | 100% Offline |
| **Home: District Selector Modal** | `components/DistrictModal.jsx` | `DistrictSelectorModal.kt` | ✅ Completed | 100% Offline |
| **Home: Hero Countdown & Waqt Dial** | `components/HomeScreen.jsx` | `HeroCard.kt`, `CircularCountdownDial.kt` | ✅ Completed | 100% Offline |
| **Home: Waqt Cards & Schedules** | `components/HomeScreen.jsx` | `WaqtCard.kt`, `SunNaflSection.kt` | ✅ Completed | 100% Offline |
| **Home: Daily Inspiration Card** | `data/dailyInspirations.js` | `InspirationsRepository.kt` | ✅ Completed | 100% Offline |
| **Home: Theme Engine** | Light / Dark / Night Red | `Theme.kt`, `Color.kt`, `AppThemeMode` | ✅ Completed | 100% Offline |
| **Home: Qibla Compass** | `components/QiblaModal.jsx` | `QiblaScreen.kt` (Sensors + Manual) | ✅ Completed | 100% Offline |
| **Home: Digital Tasbih Counter** | `components/TasbihModal.jsx` | `TasbihScreen.kt` (Haptic + Targets) | ✅ Completed | 100% Offline |
| **Home: Sidebar / App Drawer** | `components/SidebarMenuDrawer.jsx` | `SidebarDrawer.kt` | ✅ Completed | 100% Offline |
| **Monthly Calendar & PDF Print** | `components/CalendarModal.jsx` | `MonthlyCalendarScreen.kt` (Native PrintManager) | ✅ Completed | 100% Offline |
| **Settings Modal** | `components/SettingsModal.jsx` | `SettingsModal.kt` | ✅ Completed | 100% Offline |
| **Quran: 114 Surahs Metadata** | `data/surahs.js` | `QuranRepository.kt` | ✅ Completed | 100% Offline |
| **Quran: Full 114 Surahs Text** | API / Cache | `quran_bundled.json` (3.6 MB bundled) | ✅ Completed | 100% Offline |
| **Quran: Offline Verse Reader** | `SurahDetailModal.jsx` | `SurahDetailScreen.kt` (Amiri Font, Font Resizing) | ✅ Completed | 100% Offline |
| **Quran: Audio Recitation Player** | Mishary Rashid Alafasy CDN | `SurahDetailScreen.kt` (MediaPlayer) | ✅ Completed | Requires Internet |
| **Hadith: 6 Canonical Books** | `data/hadiths.js` | `HadithRepository.kt` | ✅ Completed | 100% Offline |
| **Hadith: Verified Local Hadiths** | `VERIFIED_LOCAL_HADITHS` | `HadithRepository.kt` + `hadiths_bundled.json` | ✅ Completed | 100% Offline |
| **Hadith: Chapter Browser & CDN Reader** | `allHadithChapters.js` | `HadithScreen.kt` (Online CDN + Offline Fallback) | ✅ Completed | Offline Fallback Active |
| **Dua: 16 Categories** | `DUA_CATEGORIES` (`duas.js`) | `duas_bundled.json` / `DuasRepository.kt` | ✅ Completed | 100% Offline |
| **Dua: 113 Authentic Duas** | `DUAS_LIST` (`duas.js`) | `duas_bundled.json` / `DuaScreen.kt` | ✅ Completed | 100% Offline |
| **Dua: Detail, Arabic, Translation** | `components/DuaScreen.jsx` | `DuaDetailScreen.kt` | ✅ Completed | 100% Offline |
| **Dua: Copy & Share** | Web Share / Clipboard | Native Android Intent / ClipboardManager | ✅ Completed | 100% Offline |
| **Mosque: Dhaka Top Mosques** | `data/mosques.js` | `MosquesRepository.kt` | ✅ Completed | 100% Offline |
| **Mosque: Add & Edit Mosque Flow** | LocalStorage in React | `MosquesRepository.kt` (SharedPreferences) | ✅ Completed | 100% Offline |
| **Mosque: Facility Filter Chips** | `MosqueScreen.jsx` | `MosqueScreen.kt` (All, Women, Wudu, Parking, etc.) | ✅ Completed | 100% Offline |
| **Mosque: Jama'at Times & Facilities**| `MosqueDetailModal.jsx` | `MosqueDetailScreen.kt` | ✅ Completed | 100% Offline |
| **Mosque: Map & Directions** | Google Maps Web link | `geo:` URI Intent with Maps fallback | ✅ Completed | Requires Internet |

---

## 2. Typography & Fonts

- **Arabic Typography:** Restored Google Fonts `Amiri` (`Amiri-Regular.ttf` and `Amiri-Bold.ttf`) located in `app/src/main/res/font/`. Used for all Quranic verses, Hadith Arabic texts, Dua Arabic texts, and Tasbih Arabic dhikr texts.
- **Bengali Typography:** Restored `HindSiliguri` (`HindSiliguri-Regular.ttf`, `Medium`, `SemiBold`, `Bold`) located in `app/src/main/res/font/`. Used across all Bengali translations, UI labels, buttons, and navigation tabs.

---

## 3. Offline Capabilities Breakdown

| Category | Offline Availability | Notes |
| :--- | :--- | :--- |
| **Prayer Times & Solar Schedule** | 🟢 100% Offline | Uses astronomical solar calculations for all 64 districts. |
| **Quran Reading** | 🟢 100% Offline | All 114 Surahs (6,236 verses in Arabic Uthmani and Bengali Muhiuddin Khan translation) are pre-bundled in `quran_bundled.json`. |
| **Quran Audio** | 🟡 Online Only | Streams Mishary Rashid Alafasy recitation from Islamic Network CDN. |
| **Duas & Adhkar** | 🟢 100% Offline | 16 categories, 113 complete authentic duas pre-bundled in `duas_bundled.json`. |
| **Hadith Reader** | 🟢 100% Offline Fallback | Book metadata, chapter lists, and verified core hadiths are bundled in `hadiths_bundled.json`. Online CDN expands full collections when connected. |
| **Qibla Compass** | 🟢 100% Offline | Uses hardware accelerometer & magnetometer + mathematical spherical trigonometry, plus manual degree slider fallback. |
| **Digital Tasbih** | 🟢 100% Offline | Haptic feedback and cycle tracking run entirely on-device. |
| **Mosque Directory & Jama'at** | 🟢 100% Offline | Mosque facilities, capacities, Jama'at times, and custom user mosques are saved locally. |
| **Monthly Prayer Calendar** | 🟢 100% Offline | Solar calculation for all 365 days + native Android `PrintManager` PDF document generation works fully offline. |

---

## 4. Data Integrity & Verification

1. **`QuranDataIntegrityTest.kt`**:
   - Asserts all 114 Surahs exist in the repository.
   - Asserts bundled JSON asset contains 114 Surahs with non-empty verses.
   - Asserts verse counts match exact Islamic tradition (e.g., Al-Baqarah: 286, Al-Ikhlas: 4).
   - Validates first and last verse text for Arabic and Bengali.

2. **`HadithDataIntegrityTest.kt`**:
   - Asserts all 6 canonical Hadith books exist in repository.
   - Asserts bundled JSON asset contains books, chapter definitions, and verified hadiths.
   - Validates that every verified hadith has authentic Arabic and Bengali text with numbers.

3. **`DuaDataIntegrityTest.kt`**:
   - Asserts all 16 categories exist and have valid titles.
   - Asserts 113+ authentic duas are bundled in JSON.
   - Validates that every single dua has Arabic text, pronunciation, translation, and reference.

---

## 5. System Bar Insets & Back-Button Hierarchy

- **Status Bar & Gesture Bar:** Handled cleanly with `enableEdgeToEdge()` and Compose `.safeDrawingPadding()` at the root Surface in `MainActivity.kt`. No overlapping and no double padding. Status bar icon colors automatically adjust based on theme mode (`LIGHT` uses dark icons, `DARK` and `NIGHT_RED` use light icons).
- **Back-Button Hierarchy:**
  1. If Sidebar is open → closes Sidebar.
  2. If a Full-screen Modal (District, Qibla, Tasbih, Calendar, Settings) is open → closes modal back to Home.
  3. If Surah Detail, Hadith Detail, or Dua Detail is open → returns to list screen.
  4. If in a secondary tab (Quran, Hadith, Dua, Mosque) → returns to Home tab.
  5. If on Home tab → double back press within 2 seconds exits the app safely with a Bengali Toast confirmation.
