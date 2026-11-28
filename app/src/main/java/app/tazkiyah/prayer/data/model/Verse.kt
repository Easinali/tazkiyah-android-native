package app.tazkiyah.prayer.data.model

data class Verse(
    val num: Int,
    val ar: String,
    val bn: String
)

data class SurahExtraInfo(
    val revelationOrder: Int,
    val rukus: Int,
    val namingReason: String,
    val theme: String,
    val virtue: String
)
