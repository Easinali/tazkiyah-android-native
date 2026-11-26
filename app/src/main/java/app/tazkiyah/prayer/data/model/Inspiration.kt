package app.tazkiyah.prayer.data.model

data class AyahInspiration(
    val surah: String,
    val surahEn: String,
    val ar: String,
    val bn: String,
    val en: String
)

data class HadithInspiration(
    val ref: String,
    val refEn: String,
    val bn: String,
    val en: String
)

data class DailyInspiration(
    val dayOfYear: Int,
    val ayah: AyahInspiration,
    val hadith: HadithInspiration
)
