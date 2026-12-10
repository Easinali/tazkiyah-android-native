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
    val sectionNo: Int = chapterNo,
    val nameBn: String,
    val nameEn: String,
    val nameAr: String,
    val hadithRange: String = "",
    val hadithCount: Int = 0,
    val descBn: String = ""
)

data class HadithItem(
    val hadithNumber: Int,
    val chapterNo: Int = 0,
    val bookNameBn: String,
    val bookNameEn: String,
    val narratorBn: String = "",
    val narratorEn: String = "",
    val ar: String = "",
    val bn: String = "",
    val en: String = "",
    val grade: String = "সহীহ",
    val referenceBn: String = "",
    val referenceEn: String = "",
    // Language the hadith text itself is actually written in: "bn", "ur" or "en".
    // Used to pick a font that matches the script of the text, not just the UI language.
    val textLang: String = ""
)
