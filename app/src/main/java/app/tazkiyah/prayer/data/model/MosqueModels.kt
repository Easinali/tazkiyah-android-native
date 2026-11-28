package app.tazkiyah.prayer.data.model

data class Mosque(
    val id: Int,
    val nameBn: String,
    val nameEn: String,
    val areaBn: String,
    val distanceBn: String,
    val lat: Double,
    val lng: Double,
    val capacityBn: String,
    val typeBn: String,
    val hasWomenSpace: Boolean,
    val hasWudu: Boolean,
    val hasParking: Boolean,
    val hasWheelchair: Boolean,
    val jamaatTimes: Map<String, String>
)
