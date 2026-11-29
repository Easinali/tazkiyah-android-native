package app.tazkiyah.prayer.data.repository

import android.content.Context
import app.tazkiyah.prayer.data.model.HadithBook
import app.tazkiyah.prayer.data.model.HadithChapter
import app.tazkiyah.prayer.data.model.HadithItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object HadithRepository {

    private var booksCache: List<HadithBook>? = null
    private var chaptersCache: MutableMap<String, List<HadithChapter>> = mutableMapOf()
    private var verifiedHadithsCache: MutableMap<String, List<HadithItem>> = mutableMapOf()
    private val onlineChapterCache: MutableMap<String, List<HadithItem>> = mutableMapOf()

    private fun loadBundledData(context: Context): JSONObject? {
        return try {
            val jsonText = context.assets.open("hadiths_bundled.json").bufferedReader().use { it.readText() }
            JSONObject(jsonText)
        } catch (e: Exception) {
            null
        }
    }

    fun getBooks(context: Context? = null): List<HadithBook> {
        booksCache?.let { return it }
        if (context != null) {
            val root = loadBundledData(context)
            if (root != null && root.has("books")) {
                val array = root.getJSONArray("books")
                val list = mutableListOf<HadithBook>()
                for (i in 0 until array.length()) {
                    val b = array.getJSONObject(i)
                    list.add(
                        HadithBook(
                            id = b.getString("id"),
                            nameBn = b.getString("nameBn"),
                            nameEn = b.getString("nameEn"),
                            nameAr = b.optString("nameAr", ""),
                            authorBn = b.getString("authorBn"),
                            totalHadiths = b.getInt("totalHadiths"),
                            totalChapters = b.getInt("totalChapters"),
                            gradeBn = b.optString("gradeBn", b.optString("grade", "সহীহ")),
                            gradeEn = b.optString("gradeEn", "Sahih"),
                            description = b.optString("description", ""),
                            descriptionBn = b.optString("descriptionBn", b.optString("description", "")),
                            iconText = b.optString("iconText", ""),
                            apiEdition = b.optString("apiEdition", ""),
                            araEdition = b.optString("araEdition", ""),
                            engEdition = b.optString("engEdition", "")
                        )
                    )
                }
                booksCache = list
                return list
            }
        }
        return fallbackBooks
    }

    fun getChaptersForBook(context: Context, bookId: String): List<HadithChapter> {
        chaptersCache[bookId]?.let { return it }
        val root = loadBundledData(context)
        if (root != null && root.has("chapters")) {
            val chaptersObj = root.getJSONObject("chapters")
            if (chaptersObj.has(bookId)) {
                val array = chaptersObj.getJSONArray(bookId)
                val list = mutableListOf<HadithChapter>()
                for (i in 0 until array.length()) {
                    val c = array.getJSONObject(i)
                    val no = c.getInt("no")
                    list.add(
                        HadithChapter(
                            id = no,
                            bookId = bookId,
                            chapterNo = no,
                            sectionNo = c.optInt("sectionNo", no),
                            nameBn = c.getString("nameBn"),
                            nameEn = c.optString("nameEn", ""),
                            nameAr = c.optString("nameAr", ""),
                            hadithRange = c.optString("hadithRange", ""),
                            hadithCount = c.optInt("hadithCount", 0),
                            descBn = c.optString("descBn", "")
                        )
                    )
                }
                chaptersCache[bookId] = list
                return list
            }
        }
        return emptyList()
    }

    fun getVerifiedHadiths(context: Context, bookId: String): List<HadithItem> {
        verifiedHadithsCache[bookId]?.let { return it }
        val root = loadBundledData(context)
        if (root != null && root.has("verifiedHadiths")) {
            val vObj = root.getJSONObject("verifiedHadiths")
            if (vObj.has(bookId)) {
                val array = vObj.getJSONArray(bookId)
                val list = mutableListOf<HadithItem>()
                for (i in 0 until array.length()) {
                    val h = array.getJSONObject(i)
                    list.add(
                        HadithItem(
                            hadithNumber = h.getInt("hadithNumber"),
                            chapterNo = h.optInt("chapterNo", 1),
                            bookNameBn = h.optString("bookNameBn", "সহীহ হাদিস"),
                            bookNameEn = h.optString("bookNameEn", "Sahih Hadith"),
                            narratorBn = h.optString("narratorBn", ""),
                            narratorEn = h.optString("narratorEn", ""),
                            ar = h.optString("ar", ""),
                            bn = h.optString("bn", ""),
                            en = h.optString("en", ""),
                            grade = h.optString("grade", "সহীহ"),
                            referenceBn = h.optString("referenceBn", ""),
                            referenceEn = h.optString("referenceEn", "")
                        )
                    )
                }
                verifiedHadithsCache[bookId] = list
                return list
            }
        }
        return emptyList()
    }

    suspend fun fetchChapterHadiths(
        context: Context,
        book: HadithBook,
        chapter: HadithChapter
    ): Result<List<HadithItem>> = withContext(Dispatchers.IO) {
        val cacheKey = "${book.id}_ch_${chapter.chapterNo}"
        onlineChapterCache[cacheKey]?.let { return@withContext Result.success(it) }

        // Local verified hadiths for this chapter
        val locals = getVerifiedHadiths(context, book.id).filter { it.chapterNo == chapter.chapterNo }

        try {
            val targetSection = chapter.sectionNo
            val bnUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/${book.apiEdition}/sections/${targetSection}.min.json"
            val bnJson = httpGet(bnUrl) ?: throw Exception("Failed to download Bengali Hadiths")
            val bnRoot = JSONObject(bnJson)
            val hadithsArray = bnRoot.optJSONArray("hadiths") ?: JSONArray()

            // Optional Arabic fetch
            val arMap = mutableMapOf<Int, String>()
            if (book.araEdition.isNotBlank()) {
                try {
                    val arUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/${book.araEdition}/sections/${targetSection}.min.json"
                    val arJson = httpGet(arUrl)
                    if (arJson != null) {
                        val arArray = JSONObject(arJson).optJSONArray("hadiths") ?: JSONArray()
                        for (i in 0 until arArray.length()) {
                            val item = arArray.getJSONObject(i)
                            val num = item.optInt("hadithnumber", -1)
                            if (num != -1) arMap[num] = item.optString("text", "")
                        }
                    }
                } catch (_: Exception) {}
            }

            val resultList = mutableListOf<HadithItem>()
            for (i in 0 until hadithsArray.length()) {
                val item = hadithsArray.getJSONObject(i)
                val hadithNum = item.getInt("hadithnumber")
                val rawText = item.optString("text", "")

                // Extract narrator if present (e.g. "... বর্ণিত: ...")
                var narrator = ""
                var body = rawText
                val match = Regex("""^([^।]+(?:বর্ণিত|বলেছেন|বলেন)[।:]?)([\s\S]+)$""").find(rawText)
                if (match != null) {
                    narrator = match.groupValues[1].trim()
                    body = match.groupValues[2].trim()
                }

                val arabicText = arMap[hadithNum] ?: ""
                val grade = item.optJSONArray("grades")?.optJSONObject(0)?.optString("grade", "সহীহ") ?: "সহীহ"

                resultList.add(
                    HadithItem(
                        hadithNumber = hadithNum,
                        chapterNo = chapter.chapterNo,
                        bookNameBn = book.nameBn,
                        bookNameEn = book.nameEn,
                        narratorBn = narrator,
                        narratorEn = "",
                        ar = arabicText,
                        bn = body.ifBlank { rawText },
                        en = "",
                        grade = grade,
                        referenceBn = "${book.nameBn}: $hadithNum, অধ্যায়: ${chapter.chapterNo}",
                        referenceEn = "${book.nameEn}: $hadithNum, Chapter: ${chapter.chapterNo}"
                    )
                )
            }

            if (resultList.isNotEmpty()) {
                onlineChapterCache[cacheKey] = resultList
                Result.success(resultList)
            } else if (locals.isNotEmpty()) {
                Result.success(locals)
            } else {
                Result.failure(Exception("No hadiths found in this chapter."))
            }
        } catch (e: Exception) {
            if (locals.isNotEmpty()) {
                Result.success(locals)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun searchHadithByNumber(
        context: Context,
        book: HadithBook,
        hadithNumber: Int
    ): Result<HadithItem> = withContext(Dispatchers.IO) {
        // Check local verified
        val local = getVerifiedHadiths(context, book.id).find { it.hadithNumber == hadithNumber }
        if (local != null) return@withContext Result.success(local)

        try {
            val bnUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/${book.apiEdition}/$hadithNumber.min.json"
            val bnJson = httpGet(bnUrl) ?: throw Exception("Failed to fetch hadith #$hadithNumber")
            val bnRoot = JSONObject(bnJson)
            val hObj = bnRoot.optJSONArray("hadiths")?.optJSONObject(0) ?: bnRoot

            var arText = ""
            if (book.araEdition.isNotBlank()) {
                try {
                    val arUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/${book.araEdition}/$hadithNumber.min.json"
                    val arJson = httpGet(arUrl)
                    if (arJson != null) {
                        val arRoot = JSONObject(arJson)
                        arText = arRoot.optJSONArray("hadiths")?.optJSONObject(0)?.optString("text", "") ?: arRoot.optString("text", "")
                    }
                } catch (_: Exception) {}
            }

            val text = hObj.optString("text", "")
            var narrator = ""
            var body = text
            val match = Regex("""^([^।]+(?:বর্ণিত|বলেছেন|বলেন)[।:]?)([\s\S]+)$""").find(text)
            if (match != null) {
                narrator = match.groupValues[1].trim()
                body = match.groupValues[2].trim()
            }

            val item = HadithItem(
                hadithNumber = hadithNumber,
                bookNameBn = book.nameBn,
                bookNameEn = book.nameEn,
                narratorBn = narrator,
                narratorEn = "",
                ar = arText,
                bn = body.ifBlank { text },
                en = "",
                grade = hObj.optJSONArray("grades")?.optJSONObject(0)?.optString("grade", "সহীহ") ?: "সহীহ",
                referenceBn = "${book.nameBn}: $hadithNumber",
                referenceEn = "${book.nameEn}: $hadithNumber"
            )
            Result.success(item)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun httpGet(urlStr: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlStr)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.setRequestProperty("User-Agent", "Tazkiyah-Android")
            if (connection.responseCode in 200..299) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val sb = java.lang.StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    sb.append(line)
                }
                reader.close()
                sb.toString()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private val fallbackBooks = listOf(
        HadithBook(id = "bukhari", nameBn = "সহীহুল বুখারী", nameEn = "Sahih al-Bukhari", nameAr = "صحيح البخاري", authorBn = "ইমাম মুহাম্মদ ইবনে ইসমাইল আল-বুখারী (রহ.)", totalHadiths = 7563, totalChapters = 97, gradeBn = "সহীহ (সর্বসম্মত বিশুদ্ধতম গ্রন্থ)", descriptionBn = "পবিত্র কুরআনুল কারীমের পর মুসলিম উম্মাহর নিকট সর্বাধিক বিশুদ্ধতম ও নির্ভরযোগ্য ধর্মীয় গ্রন্থ।", iconText = "بخاري", apiEdition = "ben-bukhari", araEdition = "ara-bukhari", engEdition = "eng-bukhari"),
        HadithBook(id = "muslim", nameBn = "সহীহ মুসলিম", nameEn = "Sahih Muslim", nameAr = "صحيح مسلم", authorBn = "ইমাম আবুল হুসাইন মুসলিম ইবনুল হাজ্জাজ (রহ.)", totalHadiths = 7500, totalChapters = 57, gradeBn = "সহীহ (দ্বিতীয় বিশুদ্ধতম গ্রন্থ)", descriptionBn = "হাদিসের সনদের ধারাবাহিকতা ও সংকলন পদ্ধতির দিক থেকে অনন্য ও অতুলনীয় সহীহ হাদিস গ্রন্থ।", iconText = "مسلم", apiEdition = "ben-muslim", araEdition = "ara-muslim", engEdition = "eng-muslim"),
        HadithBook(id = "nasai", nameBn = "সুনান আন-নাসায়ী", nameEn = "Sunan an-Nasa'i", nameAr = "سنن النسائي", authorBn = "ইমাম আহমাদ ইবনে শু'আইব আন-নাসায়ী (রহ.)", totalHadiths = 5758, totalChapters = 51, gradeBn = "সহীহ ও হাসান (সুনান গ্রন্থের শীর্ষে)", descriptionBn = "বর্ণনাকারীদের যাছাই-বাছাইয়ে ইমাম নাসাঈর কঠোর মানদণ্ডের কারণে এটি অত্যন্ত নির্ভরযোগ্য গ্রন্থ।", iconText = "نسائي", apiEdition = "ben-nasai", araEdition = "ara-nasai", engEdition = "eng-nasai"),
        HadithBook(id = "abudawud", nameBn = "সুনান আবু দাউদ", nameEn = "Sunan Abi Dawud", nameAr = "سنن أبي داود", authorBn = "ইমাম আবু দাউদ সুলাইমান ইবনুল আশ'আছ (রহ.)", totalHadiths = 5274, totalChapters = 43, gradeBn = "সহীহ, হাসান ও সুনান", descriptionBn = "ইসলামী শরীয়তের বিধিবিধান, ফিকহ ও ব্যবহারিক জীবনের আহকামের প্রধান প্রামাণ্য হাদিস সংকলন।", iconText = "أبوداود", apiEdition = "ben-abudawud", araEdition = "ara-abudawud", engEdition = "eng-abudawud"),
        HadithBook(id = "tirmidhi", nameBn = "জামে আত-তিরমিযী", nameEn = "Jami' at-Tirmidhi", nameAr = "جامع الترمذي", authorBn = "ইমাম আবু ঈসা মুহাম্মদ আত-তিরমিযী (রহ.)", totalHadiths = 3956, totalChapters = 49, gradeBn = "সহীহ, হাসান ও ফিকহ সমন্বয়", descriptionBn = "হাদিসের মান (সহীহ/হাসান) নিরূপণ এবং সাহাবা ও ফকীহগণের আমল বিস্তারিত ব্যাখ্যার অনন্য গ্রন্থ।", iconText = "ترمذي", apiEdition = "ben-tirmidhi", araEdition = "ara-tirmidhi", engEdition = "eng-tirmidhi"),
        HadithBook(id = "ibnmajah", nameBn = "সুনান ইবনে মাজাহ", nameEn = "Sunan Ibn Majah", nameAr = "سنن ابن ماجه", authorBn = "ইমাম আবু আব্দুল্লাহ মুহাম্মদ ইবনে ইয়াযিদ (রহ.)", totalHadiths = 4341, totalChapters = 38, gradeBn = "সিহাহ সিত্তার ষষ্ঠ গ্রন্থ", descriptionBn = "সুন্দর বিন্যাস, কম পুনরাবৃত্তি এবং জীবনঘনিষ্ঠ ফিকহী অধ্যায়ের জন্য সুপরিচিত প্রামাণ্য গ্রন্থ।", iconText = "ابنماجه", apiEdition = "ben-ibnmajah", araEdition = "ara-ibnmajah", engEdition = "eng-ibnmajah")
    )
}
