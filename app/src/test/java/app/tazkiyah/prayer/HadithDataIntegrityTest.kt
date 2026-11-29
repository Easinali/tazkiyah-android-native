package app.tazkiyah.prayer

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HadithDataIntegrityTest {

    @Test
    fun testAllHadithBooksAndBundledDataIntegrity() {
        val assetFile = listOf(
            File("src/main/assets/hadiths_bundled.json"),
            File("app/src/main/assets/hadiths_bundled.json")
        ).firstOrNull { it.isFile }
            ?: throw AssertionError("Bundled Hadith JSON asset was not found")

        val root = JSONObject(assetFile.readText(Charsets.UTF_8))

        val books = root.optJSONArray("books")
            ?: throw AssertionError("JSON must contain a 'books' array")

        val chaptersByBook = root.optJSONObject("chapters")
            ?: throw AssertionError("JSON must contain a 'chapters' object")

        val hadithsByBook = root.optJSONObject("verifiedHadiths")
            ?: throw AssertionError("JSON must contain a 'verifiedHadiths' object")

        assertEquals("There must be 6 Hadith books", 6, books.length())

        for (i in 0 until books.length()) {
            val book = books.getJSONObject(i)
            val bookId = book.optString("id")
            val bookName = book.optString("nameBn", bookId)

            assertTrue("Book at index $i must have an ID", bookId.isNotBlank())

            val chapters = chaptersByBook.optJSONArray(bookId)
                ?: throw AssertionError("No chapters found for $bookName ($bookId)")

            assertTrue("$bookName must have chapters", chapters.length() > 0)

            val hadiths = hadithsByBook.optJSONArray(bookId)
                ?: throw AssertionError("No bundled verified Hadiths found for $bookName ($bookId)")

            assertTrue("$bookName must have bundled Hadiths", hadiths.length() > 0)

            val firstHadith = hadiths.getJSONObject(0)

            assertTrue(
                "$bookName's Hadith must have a valid hadithNumber",
                firstHadith.optInt("hadithNumber", 0) > 0
            )

            assertTrue(
                "$bookName's Hadith must contain Arabic, Bengali, or English text",
                firstHadith.optString("ar").isNotBlank() ||
                    firstHadith.optString("bn").isNotBlank() ||
                    firstHadith.optString("en").isNotBlank()
            )
        }
    }
}
