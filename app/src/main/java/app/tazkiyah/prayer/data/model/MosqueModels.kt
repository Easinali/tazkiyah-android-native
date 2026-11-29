package app.tazkiyah.prayer.data.model

data class Mosque(
    val id: Int,
    val nameBn: String,
    val nameEn: String,
    val areaBn: String,
    val areaEn: String,
    val distance: String,
    val lat: Double,
    val lng: Double,
    val capacity: String,
    val type: String,
    val hasWomenSpace: Boolean,
    val hasWudu: Boolean,
    val hasParking: Boolean,
    val hasWheelchair: Boolean,
    val jamaatTimes: JamaatTimes
)

data class JamaatTimes(
    val fajr: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val jummah: String
)
