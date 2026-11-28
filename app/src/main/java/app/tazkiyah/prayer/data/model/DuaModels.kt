package app.tazkiyah.prayer.data.model

data class DuaCategory(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameAr: String,
    val descBn: String
)

data class DuaItem(
    val id: String,
    val categoryId: String,
    val titleBn: String,
    val arabic: String,
    val pronunciationBn: String,
    val translationBn: String,
    val referenceBn: String,
    val benefitBn: String = ""
)
