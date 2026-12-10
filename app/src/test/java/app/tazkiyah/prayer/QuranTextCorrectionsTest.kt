package app.tazkiyah.prayer

import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards the corrections made after comparing the bundled Arabic text with a
 * Tanzil-based reference: a stray letter in Yusuf 12:39 and 12:41, and a malformed
 * Bismillah glued onto the first ayah of At-Tin (95) and Al-Qadr (97).
 */
class QuranTextCorrectionsTest {

    private fun loadSurahs(): JSONArray {
        val file1 = File("src/main/assets/quran_bundled.json")
        val file2 = File("app/src/main/assets/quran_bundled.json")
        val f = if (file1.exists()) file1 else file2
        assertTrue("Bundled Quran JSON must exist", f.exists())
        return JSONArray(f.readText(Charsets.UTF_8))
    }

    private fun ayah(surah: Int, ayah: Int): String =
        loadSurahs().getJSONObject(surah - 1).getJSONArray("verses").getJSONObject(ayah - 1).getString("ar")

    // Letters only, so the check ignores which diacritic convention the file uses.
    private fun letters(text: String) = text
        .filter { it in '\u0621'..'\u064A' || it == '\u0671' }
        .replace('\u0622', '\u0627')

    @Test
    fun ayahOneOfSurahsOtherThanFatihaDoesNotStartWithBismillah() {
        val bismillahLetters = letters("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ")
        val surahs = loadSurahs()
        for (i in 1 until surahs.length()) {
            val first = surahs.getJSONObject(i).getJSONArray("verses").getJSONObject(0).getString("ar")
            assertFalse(
                "Surah ${i + 1} ayah 1 must not begin with a Bismillah",
                letters(first).startsWith(bismillahLetters)
            )
        }
    }

    @Test
    fun atTinAndAlQadrFirstAyahAreCorrect() {
        assertEquals(letters("وَٱلتِّينِ وَٱلزَّيْتُونِ"), letters(ayah(95, 1)))
        assertEquals(letters("إِنَّآ أَنزَلْنَٰهُ فِى لَيْلَةِ ٱلْقَدْرِ"), letters(ayah(97, 1)))
    }

    @Test
    fun yusufAyahs39And41HaveNoStrayAlefMaqsuraInSahibayi() {
        // The bad text had U+0649 between the sad and the dagger alef of "صَٰحِبَيِ".
        val stray = "\u0635\u064E\u0649\u0670"
        assertFalse("12:39 must not contain the stray letter", ayah(12, 39).contains(stray))
        assertFalse("12:41 must not contain the stray letter", ayah(12, 41).contains(stray))
    }
}
