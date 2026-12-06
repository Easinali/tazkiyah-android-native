package app.tazkiyah.prayer

import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.local.AppStrings
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.repository.DistrictsRepository
import app.tazkiyah.prayer.data.repository.MosquesRepository
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Calendar

class FeatureAndLocalizationTest {

    @Test
    fun testDuaEnglishTranslationsCoverage() {
        val duasFile = listOf(
            File("src/main/assets/duas_bundled.json"),
            File("app/src/main/assets/duas_bundled.json")
        ).first { it.isFile }
        val enFile = listOf(
            File("src/main/assets/dua_translations_en.json"),
            File("app/src/main/assets/dua_translations_en.json")
        ).first { it.isFile }

        val duasArray = JSONObject(duasFile.readText(Charsets.UTF_8)).getJSONArray("duas")
        val enObj = JSONObject(enFile.readText(Charsets.UTF_8))

        assertTrue("English Dua JSON must have at least 125 entries", enObj.length() >= 125)
        for (i in 0 until duasArray.length()) {
            val id = duasArray.getJSONObject(i).getString("id")
            assertTrue("Missing English translation for dua $id", enObj.has(id))
            val entry = enObj.getJSONObject(id)
            assertTrue("Blank English translation for dua $id", entry.optString("translation").isNotBlank())
        }
    }

    @Test
    fun testMosqueSearchAndBilingualDistanceFormatting() {
        val mosques = MosquesRepository.getMosques(null)
        assertTrue("Verified default mosques must be loaded (12)", mosques.size >= 12)

        val baitulResults = mosques.filter { MosquesRepository.matchesSearch(it, "Baitul") }
        assertEquals(1, baitulResults.size)
        assertTrue(baitulResults.first().nameEn.contains("Baitul Mukarram"))

        val phoneticResults = mosques.filter { MosquesRepository.matchesSearch(it, "takwa") }
        assertTrue(phoneticResults.any { it.nameEn.contains("Taqwa") })

        val areaResults = mosques.filter { MosquesRepository.matchesSearch(it, "ধানমন্ডি") }
        assertTrue(areaResults.any { it.areaBn.contains("ধানমন্ডি") })

        val sylhetResults = mosques.filter { MosquesRepository.matchesSearch(it, "Sylhet Mosque") }
        assertTrue(sylhetResults.any { it.areaEn.contains("Sylhet") })

        val emptyResults = mosques.filter { MosquesRepository.matchesSearch(it, "NonExistentMosqueXYZ") }
        assertTrue(emptyResults.isEmpty())

        assertEquals("450 m", MosquesRepository.formatDistance(0.45, Lang.EN))
        assertEquals("৪৫০ মিটার", MosquesRepository.formatDistance(0.45, Lang.BN))
        assertEquals("1.2 km", MosquesRepository.formatDistance(1.2, Lang.EN))
        assertEquals("১.২ কি.মি.", MosquesRepository.formatDistance(1.2, Lang.BN))
    }

    @Test
    fun testSolarBilingualPrayerAndDateOutput() {
        val district = DistrictsRepository.defaultDistrict
        val cal = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 2, 10, 30, 0) }
        val schedule = SolarCalculationEngine.calculatePrayerTimes(cal, district)
        assertEquals(5, schedule.prayers.size)
        for (p in schedule.prayers) {
            assertTrue(p.nameBn.isNotBlank() && p.nameEn.isNotBlank())
            assertTrue(p.time12Bn.isNotBlank() && p.time12En.isNotBlank())
            assertTrue(p.startEn.isNotBlank() && p.endEn.isNotBlank())
        }

        val next = SolarCalculationEngine.getNextPrayer(schedule.prayers, cal)
        assertTrue(next.countdownStrBn.contains(":"))
        assertTrue(next.countdownStrEn.contains(":"))
        assertFalse(next.countdownStrEn.any { it in '০'..'৯' })

        val dateInfo = SolarCalculationEngine.getIslamicAndBanglaDate(cal)
        assertTrue(dateInfo.englishDateBn.isNotBlank() && dateInfo.englishDateEn.isNotBlank())
        assertTrue(dateInfo.hijri.isNotBlank() && dateInfo.hijriEn.isNotBlank())
        assertEquals("English", L10n.tr(Lang.EN, "বাংলা", "English"))
        assertEquals("বাংলা", L10n.tr(Lang.BN, "বাংলা", "English"))
        assertEquals(5, Lang.entries.size)
        assertEquals("होम", L10n.tr(Lang.HI, "হোম", "Home"))
        assertEquals("ہوم", L10n.tr(Lang.UR, "হোম", "Home"))
        assertEquals("خانه", L10n.tr(Lang.FA, "হোম", "Home"))
        assertEquals("फ़ज्र", AppStrings.prayerName("fajr", Lang.HI, "ফজর", "Fajr"))
        assertEquals("فجر", AppStrings.prayerName("fajr", Lang.UR, "ফজর", "Fajr"))
        assertEquals("فجر", AppStrings.prayerName("fajr", Lang.FA, "ফজর", "Fajr"))

        val ramadan = SolarCalculationEngine.getRamadanCountdown(cal)
        assertTrue(ramadan.targetHijriYear >= 1448)
        assertTrue(ramadan.daysRemaining >= 0)
        assertTrue(ramadan.expectedDateBn.isNotBlank() && ramadan.expectedDateEn.isNotBlank())
    }

    @Test
    fun testFiveLanguageCompleteness() {
        assertEquals(listOf("bn", "en", "hi", "ur", "fa"), Lang.entries.map { it.code })
        val keys = AppStrings.allKeys()
        assertTrue("Expected at least 120 localized keys", keys.size >= 120)
        for (key in keys) {
            for (lang in listOf(Lang.HI, Lang.UR, Lang.FA)) {
                val translated = AppStrings.forEn(key, lang)
                assertTrue("Missing $lang translation for '$key'", !translated.isNullOrBlank())
            }
        }
        val prayers = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
        for (p in prayers) {
            for (lang in Lang.entries) {
                val label = AppStrings.prayerName(p.lowercase(), lang, p, p)
                assertTrue("Blank prayer name for $p in $lang", label.isNotBlank())
            }
        }
    }

    @Test
    fun testBundledAssetsUtf8Integrity() {
        val assetNames = listOf(
            "quran_bundled.json",
            "hadiths_bundled.json",
            "duas_bundled.json",
            "dua_translations_en.json"
        )
        for (name in assetNames) {
            val file = listOf(
                File("app/src/main/assets/$name"),
                File("src/main/assets/$name")
            ).firstOrNull { it.exists() }
            assertTrue("Missing asset $name", file != null && file.exists())
            val content = file!!.readText(Charsets.UTF_8)
            assertFalse("Found U+FFFD replacement char in $name", content.contains('\uFFFD'))
            if (name == "quran_bundled.json") {
                val arr = org.json.JSONArray(content)
                assertEquals(114, arr.length())
                val surah2Ayah1 = arr.getJSONObject(1).getJSONArray("verses").getJSONObject(0).getString("ar")
                assertFalse("Surah 2 Ayah 1 should not repeat Bismillah", surah2Ayah1.startsWith("بِسْمِ"))
            }
        }
    }
}
