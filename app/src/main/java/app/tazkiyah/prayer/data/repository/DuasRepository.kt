package app.tazkiyah.prayer.data.repository

import android.content.Context
import app.tazkiyah.prayer.data.model.Dua
import app.tazkiyah.prayer.data.model.DuaCategory
import org.json.JSONObject

object DuasRepository {

    private var categoriesCache: List<DuaCategory>? = null
    private var duasCache: List<Dua>? = null

    fun getCategories(context: Context): List<DuaCategory> {
        categoriesCache?.let { return it }
        return try {
            val json = context.assets.open("duas_bundled.json").bufferedReader().readText()
            val root = JSONObject(json)
            val cats = root.getJSONArray("categories")
            val result = mutableListOf<DuaCategory>()
            for (i in 0 until cats.length()) {
                val c = cats.getJSONObject(i)
                result.add(
                    DuaCategory(
                        id = c.getString("id"),
                        nameBn = c.getString("nameBn"),
                        nameEn = c.getString("nameEn"),
                        nameAr = c.optString("nameAr", ""),
                        icon = c.optString("icon", ""),
                        descBn = c.optString("descBn", ""),
                        descEn = c.optString("descEn", "")
                    )
                )
            }
            categoriesCache = result
            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getDuasForCategory(context: Context, categoryId: String): List<Dua> {
        return getAllDuas(context).filter { it.category == categoryId }
    }

    fun getAllDuas(context: Context): List<Dua> {
        duasCache?.let { return it }
        return try {
            val enRoot = try {
                val enJson = context.assets.open("dua_translations_en.json").bufferedReader().readText()
                JSONObject(enJson)
            } catch (_: Exception) {
                null
            }

            val json = context.assets.open("duas_bundled.json").bufferedReader().readText()
            val root = JSONObject(json)
            val list = root.getJSONArray("duas")
            val result = mutableListOf<Dua>()
            for (i in 0 until list.length()) {
                val d = list.getJSONObject(i)
                val id = d.getString("id")
                val enObj = enRoot?.optJSONObject(id)
                result.add(
                    Dua(
                        id = id,
                        category = d.getString("category"),
                        titleBn = d.optString("titleBn", ""),
                        titleEn = d.optString("titleEn", ""),
                        arabic = d.optString("arabic", ""),
                        transliteration = d.optString("transliteration", ""),
                        translation = d.optString("translation", ""),
                        reference = d.optString("reference", ""),
                        transliterationEn = enObj?.optString("transliteration", "") ?: "",
                        translationEn = enObj?.optString("translation", "") ?: "",
                        referenceEn = enObj?.optString("reference", "") ?: ""
                    )
                )
            }
            duasCache = result
            result
        } catch (e: Exception) {
            emptyList()
        }
    }
}
