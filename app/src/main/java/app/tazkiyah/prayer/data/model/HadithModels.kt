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
    val gradeEn: String = "Sahih",
    val description: String = "",
    val descriptionBn: String,
    val iconText: String,
    val apiEdition: String = "",
    val araEdition: String = "",
    val engEdition: String = ""
) {
    val totalHadithsBn: String
        get() = app.tazkiyah.prayer.data.calculation.SolarCalculationEngine.toBnNumber(totalHadiths)
    val totalChaptersBn: String
        get() = app.tazkiyah.prayer.data.calculation.SolarCalculationEngine.toBnNumber(totalChapters)
}

data class HadithChapter(
    val id: Int,
    val bookId: String,
    val chapterNo: Int,
    val nameBn: String,
    val nameEn: String,
    val nameAr: String,
    val hadithCount: Int = 0
)

data class HadithItem(
    val hadithNumber: Int,
    val bookNameBn: String,
    val bookNameEn: String,
    val narratorBn: String,
    val narratorEn: String,
    val ar: String,
    val bn: String,
    val en: String,
    val grade: String,
    val referenceBn: String,
    val referenceEn: String
)
