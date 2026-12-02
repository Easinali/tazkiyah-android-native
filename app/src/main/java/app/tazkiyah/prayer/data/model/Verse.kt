package app.tazkiyah.prayer.data.model

data class Verse(
    val num: Int,
    val ar: String,
    val bn: String,
    val en: String = ""
)

data class SurahExtraInfo(
    val revelationOrder: Int,
    val rukus: Int,
    val namingReason: String,
    val theme: String,
    val virtue: String,
    val namingReasonEn: String = "",
    val themeEn: String = "",
    val virtueEn: String = ""
)
