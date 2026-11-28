package app.tazkiyah.prayer.data.model

data class HadithBook(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameAr: String,
    val authorBn: String,
    val totalHadiths: Int,
    val totalChapters: Int,
    val gradeBn: String,
    val descriptionBn: String,
    val iconText: String
) {
    val totalHadithsBn: String
        get() = app.tazkiyah.prayer.data.calculation.SolarCalculationEngine.toBnNumber(totalHadiths)
    val totalChaptersBn: String
        get() = app.tazkiyah.prayer.data.calculation.SolarCalculationEngine.toBnNumber(totalChapters)
}

data class HadithChapter(
    val id: Int,
    val bookId: String,
    val nameBn: String,
    val nameAr: String,
    val hadithCount: Int
)
