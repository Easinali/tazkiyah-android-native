package app.tazkiyah.prayer.data.model

data class District(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val offset: Int,
    val lat: Double,
    val lng: Double,
    val division: String,
    val countryBn: String = "বাংলাদেশ",
    val countryEn: String = "Bangladesh",
    val isBangladesh: Boolean = true
)
