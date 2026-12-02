package app.tazkiyah.prayer.data.model

data class DuaCategory(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameAr: String,
    val icon: String,
    val descBn: String,
    val descEn: String
)

data class Dua(
    val id: String,
    val category: String,
    val titleBn: String,
    val titleEn: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val reference: String,
    val transliterationEn: String = "",
    val translationEn: String = "",
    val referenceEn: String = ""
)
