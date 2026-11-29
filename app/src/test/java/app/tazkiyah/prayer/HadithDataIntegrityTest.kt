package app.tazkiyah.prayer

import app.tazkiyah.prayer.data.repository.HadithRepository
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HadithDataIntegrityTest {

    @Test
    fun testAllHadithBooksAndBundledDataIntegrity() {
        // 1. Verify books list
        val books = HadithRepository.getBooks()
        assertEquals("There must be 6 Hadith books", 6, books.size)

        // 2. Read bundled hadiths JSON
        val file1 = File("src/main/assets/hadiths_bundled.json")
        val file2 = File("app/src/main/assets/hadiths_bundled.json")
        val assetFile = if (file1.exists()) file1 else file2
        assertTrue("Bundled Hadith JSON asset must exist", assetFile.exists())

        val jsonText = assetFile.readText(Charsets.UTF_8)
        val jsonRoot = JSONObject(jsonText)

        // 3. Verify all 6 books have chapter definitions
        for (book in books) {
            assertTrue("Bundled JSON must contain book key: ${book.id}", jsonRoot.has(book.id))
            val bookObj = jsonRoot.getJSONObject(book.id)
            val chapters = bookObj.getJSONArray("chapters")
            assertTrue("Book ${book.nameBn} must have chapters", chapters.length() > 0)

            val hadiths = bookObj.getJSONArray("hadiths")
            assertTrue("Book ${book.nameBn} must have verified offline hadiths", hadiths.length() > 0)

            // Verify first hadith has authentic content
            val firstHadith = hadiths.getJSONObject(0)
            assertTrue("Hadith must have hadithNumber", firstHadith.getInt("hadithNumber") > 0)
            assertTrue("Hadith Arabic or Bengali must be present",
                firstHadith.optString("hadithArabic").isNotBlank() || firstHadith.optString("hadithBengali").isNotBlank())
        }
    }
}
