package app.tazkiyah.prayer

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DuaDataIntegrityTest {

    @Test
    fun testAllDuasAndCategoriesIntegrity() {
        val file1 = File("src/main/assets/duas_bundled.json")
        val file2 = File("app/src/main/assets/duas_bundled.json")
        val assetFile = if (file1.exists()) file1 else file2
        assertTrue("Bundled Duas JSON asset must exist at ${file1.absolutePath} or ${file2.absolutePath}", assetFile.exists())

        val jsonText = assetFile.readText(Charsets.UTF_8)
        val root = JSONObject(jsonText)

        val categories = root.getJSONArray("categories")
        val duas = root.getJSONArray("duas")

        assertEquals("There must be 16 dua categories", 16, categories.length())
        assertTrue("There must be more than 100 authentic duas bundled", duas.length() >= 110)

        // Verify each category has an id and name
        val categoryIds = mutableSetOf<String>()
        for (i in 0 until categories.length()) {
            val cat = categories.getJSONObject(i)
            val id = cat.getString("id")
            assertTrue("Category ID must not be blank", id.isNotBlank())
            assertTrue("Category Bengali name must not be blank", cat.getString("nameBn").isNotBlank())
            assertTrue("Category English name must not be blank", cat.getString("nameEn").isNotBlank())
            categoryIds.add(id)
        }

        // Verify all duas belong to valid categories and have non-empty required fields
        for (i in 0 until duas.length()) {
            val dua = duas.getJSONObject(i)
            val id = dua.getString("id")
            val catId = dua.getString("category")
            assertTrue("Dua $id must belong to a known category", categoryIds.contains(catId))
            assertTrue("Dua $id Bengali title must not be blank", dua.getString("titleBn").isNotBlank())
            assertTrue("Dua $id Arabic text must not be blank", dua.getString("arabic").isNotBlank())
            assertTrue("Dua $id Bengali translation must not be blank", dua.getString("translation").isNotBlank())
        }
    }
}
