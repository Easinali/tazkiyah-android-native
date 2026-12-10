package app.tazkiyah.prayer

import app.tazkiyah.prayer.data.repository.QuranRepository
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QuranDataIntegrityTest {

    @Test
    fun testAll114SurahsMetadataAndVersesIntegrity() {
        val surahs = QuranRepository.surahs
        assertEquals("There must be exactly 114 surahs in QuranRepository", 114, surahs.size)

        // Read the bundled JSON directly from assets (handle both app/ and root execution directories)
        val file1 = File("src/main/assets/quran_bundled.json")
        val file2 = File("app/src/main/assets/quran_bundled.json")
        val assetFile = if (file1.exists()) file1 else file2
        assertTrue("Bundled Quran JSON asset must exist at ${file1.absolutePath} or ${file2.absolutePath}", assetFile.exists())

        val jsonText = assetFile.readText(Charsets.UTF_8)
        val jsonArray = JSONArray(jsonText)
        assertEquals("Bundled JSON must contain all 114 surahs", 114, jsonArray.length())

        for (i in 0 until 114) {
            val surah = surahs[i]
            val jsonSurah = jsonArray.getJSONObject(i)

            val number = jsonSurah.getInt("number")
            val totalAyahInJson = jsonSurah.getInt("totalAyah")
            val verses = jsonSurah.getJSONArray("verses")

            assertEquals("Surah number must match sequentially", i + 1, number)
            assertEquals("Surah number must match repository", surah.number, number)
            assertEquals("Total ayah must match expected count for Surah ${surah.nameBn}", surah.totalAyah, totalAyahInJson)
            assertEquals("Verses array size must equal totalAyah for Surah ${surah.nameBn}", surah.totalAyah, verses.length())

            // Check first and last verse have non-empty Arabic and Bengali text
            val firstVerse = verses.getJSONObject(0)
            val lastVerse = verses.getJSONObject(verses.length() - 1)

            assertTrue("First verse Arabic must not be blank in Surah ${surah.nameBn}", firstVerse.getString("ar").isNotBlank())
            assertTrue("First verse Bengali must not be blank in Surah ${surah.nameBn}", firstVerse.getString("bn").isNotBlank())
            assertTrue("Last verse Arabic must not be blank in Surah ${surah.nameBn}", lastVerse.getString("ar").isNotBlank())
            assertTrue("Last verse Bengali must not be blank in Surah ${surah.nameBn}", lastVerse.getString("bn").isNotBlank())
        }
    }

    @Test
    fun testFatihaHasSevenAyahsWithBismillahAsAyahOne() {
        val file1 = File("src/main/assets/quran_bundled.json")
        val file2 = File("app/src/main/assets/quran_bundled.json")
        val assetFile = if (file1.exists()) file1 else file2
        assertTrue("Bundled Quran JSON asset must exist", assetFile.exists())
        val jsonArray = JSONArray(assetFile.readText(Charsets.UTF_8))

        val fatiha = jsonArray.getJSONObject(0)
        assertEquals(1, fatiha.getInt("number"))
        assertEquals(7, fatiha.getInt("totalAyah"))
        val verses = fatiha.getJSONArray("verses")
        assertEquals(7, verses.length())
        // Ayah 1 is Bismillah, Ayah 2 starts with Alhamdu — this is what
        // SurahDetailScreen must display (it used to drop Ayah 1, showing 6).
        assertTrue(verses.getJSONObject(0).getString("ar").contains("بِسْمِ"))
        assertEquals(1, verses.getJSONObject(0).getInt("num"))
        assertTrue(verses.getJSONObject(1).getString("ar").contains("ٱلْحَمْدُ"))
        assertEquals(2, verses.getJSONObject(1).getInt("num"))
        assertEquals(7, verses.getJSONObject(6).getInt("num"))

        // No other surah stores Bismillah as a numbered verse: Surah 2
        // starts with Alif-Lam-Mim, Surah 9 has no Bismillah at all.
        assertTrue(jsonArray.getJSONObject(1).getJSONArray("verses").getJSONObject(0).getString("ar").contains("الٓمٓ"))
        assertEquals(129, jsonArray.getJSONObject(8).getJSONArray("verses").length())
        assertEquals(4, jsonArray.getJSONObject(111).getJSONArray("verses").length())
    }
}
