package app.tazkiyah.prayer.data.model

data class Surah(
    val number: Int,
    val nameBn: String,
    val nameEn: String,
    val nameAr: String,
    val meaning: String,
    val totalAyah: Int,
    val type: String
) {
    val numberBn: String
        get() = app.tazkiyah.prayer.data.calculation.SolarCalculationEngine.toBnNumber(number)
    val totalAyahBn: String
        get() = app.tazkiyah.prayer.data.calculation.SolarCalculationEngine.toBnNumber(totalAyah)
}

data class Ayah(
    val numberInSurah: Int,
    val arabicText: String,
    val banglaText: String,
    val audioUrl: String? = null
)
