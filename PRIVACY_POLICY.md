# Tazkiyah — Privacy Policy

**Last updated:** 2026-12-10
**App:** Tazkiyah (app.tazkiyah.prayer) — Prayer times, Quran, Hadith, Dua, Mosque directory, Qibla, Tasbih
**Developer:** Easin Ali (Easin's Dev)

## Summary (Bengali)
তাযকিয়াহ অ্যাপে কোনো অ্যাকাউন্ট খুলতে হয় না। আমরা আপনার নাম, ইমেইল, ফোন নম্বর বা অন্য কোনো ব্যক্তিগত তথ্য সংগ্রহ করি না, কারো সাথে শেয়ার করি না, এবং কোনো বিজ্ঞাপন বা অ্যানালিটিক্স ট্র্যাকিং নেই। আপনার লোকেশন শুধু আপনার ফোনের ভেতরেই ব্যবহার হয় — নামাজের সময় ও কাছের মসজিদ দেখাতে — কোথাও পাঠানো হয় না।

## Data we collect
**We collect no personal data.** The app has no account, no sign-in, no analytics SDK, and no ads SDK.

## Location
- Location (precise GPS, optional) is used **only on your device** to auto-detect your district for prayer times and to sort nearby mosques by distance, and only when you tap the GPS button and grant the permission.
- Location is **never uploaded, stored on a server, or shared** with anyone. You can use the whole app without location by choosing a district manually.
- You can revoke location permission any time in Android Settings; the app keeps working.

## Data stored on your device only
Settings (district, theme, language, calculation method), bookmarks/pins, your own added mosques, and cached Quran translations / Hadith chapters are stored locally on your phone (SharedPreferences / DataStore / app cache). They never leave your phone. Uninstalling the app deletes them.

## Network use
The app works mostly offline (prayer calculation, bundled Quran, Duas, Hadith books, Tasbih, Qibla math, calendar). It contacts these services only when you use the related feature, over HTTPS:
- `api.alquran.cloud` — Quran translations (EN/HI/UR/FA)
- `cdn.jsdelivr.net` — Hadith chapter data
- `cdn.islamic.network` — Quran recitation audio
- Google Maps (via your browser/Maps app) — only when you tap Directions / Maps search

No personal identifiers are sent to these services by the app.

## Children
The app is a general Islamic reference app with no age-gated content and no data collection from anyone, including children.

## Changes & contact
If this policy changes, the updated version will be published here. Questions: via the GitHub repository https://github.com/Easinali/tazkiyah-android-native
