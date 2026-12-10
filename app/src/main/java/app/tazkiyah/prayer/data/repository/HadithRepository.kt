package app.tazkiyah.prayer.data.repository

import android.content.Context
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.HadithBook
import app.tazkiyah.prayer.data.model.HadithChapter
import app.tazkiyah.prayer.data.model.HadithItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.security.MessageDigest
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
                    val num = h.getInt("hadithNumber")
                    val fallbackBook = fallbackBooks.find { it.id == bookId }
                    list.add(
                        HadithItem(
                            hadithNumber = num,
                            chapterNo = h.optInt("chapterNo", 1),
                            bookNameBn = h.optString("bookNameBn", "").ifBlank { fallbackBook?.nameBn ?: "সহীহ হাদিস" },
                            bookNameEn = h.optString("bookNameEn", "").ifBlank { fallbackBook?.nameEn ?: "Sahih Hadith" },
                            narratorBn = h.optString("narratorBn", ""),
                            narratorEn = h.optString("narratorEn", ""),
                            ar = h.optString("ar", ""),
                            bn = h.optString("bn", ""),
                            en = h.optString("en", ""),
                            grade = h.optString("grade", "সহীহ"),
                            referenceBn = h.optString("referenceBn", "").ifBlank { "${fallbackBook?.nameBn ?: "হাদিস"}: $num" },
                            referenceEn = h.optString("referenceEn", "").ifBlank { "${fallbackBook?.nameEn ?: "Hadith"}: $num" }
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
        chapter: HadithChapter,
        lang: Lang = Lang.BN
    ): Result<List<HadithItem>> = withContext(Dispatchers.IO) {
        val cacheKey = "${book.id}_ch_${chapter.chapterNo}_${lang.name}"
        onlineChapterCache[cacheKey]?.let { return@withContext Result.success(it) }

        val locals = getVerifiedHadiths(context, book.id).filter { it.chapterNo == chapter.chapterNo }

        try {
            val targetSection = chapter.sectionNo
            val edition = when {
                lang == Lang.BN -> book.apiEdition
                lang == Lang.UR -> "urd-${book.id}"
                book.engEdition.isNotBlank() -> book.engEdition
                else -> book.apiEdition
            }
            val primaryUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$edition/sections/$targetSection.min.json"
            var primaryJson = httpGetCached(context, primaryUrl)
            var textLangCode = when (lang) { Lang.BN -> "bn"; Lang.UR -> "ur"; else -> "en" }
            if (primaryJson == null && lang == Lang.UR && book.engEdition.isNotBlank()) {
                textLangCode = "en"
                primaryJson = httpGetCached(context, "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/${book.engEdition}/sections/$targetSection.min.json")
            }
            if (primaryJson == null) throw Exception("Failed to download Hadiths")
            val primaryRoot = JSONObject(primaryJson)
            val hadithsArray = primaryRoot.optJSONArray("hadiths") ?: JSONArray()

            // Optional Arabic fetch
            val arMap = mutableMapOf<Int, String>()
            if (book.araEdition.isNotBlank()) {
                try {
                    val arUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/${book.araEdition}/sections/$targetSection.min.json"
                    val arJson = httpGetCached(context, arUrl)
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

            // If primary Bengali edition has blank entries, lazily fetch English fallback
            var enFallbackMap: Map<Int, String>? = null
            fun getEnFallback(): Map<Int, String> {
                enFallbackMap?.let { return it }
                val map = mutableMapOf<Int, String>()
                if (lang == Lang.BN && book.engEdition.isNotBlank()) {
                    try {
                        val enUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/${book.engEdition}/sections/$targetSection.min.json"
                        val enJson = httpGetCached(context, enUrl)
                        if (enJson != null) {
                            val enArray = JSONObject(enJson).optJSONArray("hadiths") ?: JSONArray()
                            for (i in 0 until enArray.length()) {
                                val eItem = enArray.getJSONObject(i)
                                val num = eItem.optInt("hadithnumber", -1)
                                val txt = eItem.optString("text", "").trim()
                                if (num != -1 && txt.isNotBlank()) map[num] = txt
                            }
                        }
                    } catch (_: Exception) {}
                }
                enFallbackMap = map
                return map
            }

            val resultList = mutableListOf<HadithItem>()
            for (i in 0 until hadithsArray.length()) {
                val item = hadithsArray.getJSONObject(i)
                val hadithNum = item.getInt("hadithnumber")
                val rawText = item.optString("text", "").trim()

                var narratorBn = ""
                var narratorEn = ""
                var body = rawText
                if (lang == Lang.BN) {
                    val match = Regex("""^([^।]+(?:বর্ণিত|বলেছেন|বলেন)[।:]?)([\s\S]+)$""").find(rawText)
                    if (match != null) {
                        narratorBn = match.groupValues[1].trim()
                        body = match.groupValues[2].trim()
                    }
                } else {
                    val colonIdx = rawText.indexOf(':')
                    if (colonIdx in 10..120) {
                        narratorEn = rawText.substring(0, colonIdx + 1).trim()
                        body = rawText.substring(colonIdx + 1).trim()
                    }
                }

                val arabicText = (arMap[hadithNum] ?: "").trim()
                val primaryBody = body.ifBlank { rawText }

                // In Bengali mode, never mix untranslated English cross-reference entries into Bengali chapters.
                if (lang == Lang.BN && primaryBody.isBlank()) {
                    continue
                }
                if (arabicText.isBlank() && primaryBody.isBlank()) {
                    continue
                }

                val rawGrade = item.optJSONArray("grades")?.optJSONObject(0)?.optString("grade", "") ?: ""
                val grade = localizeGrade(rawGrade, lang)

                resultList.add(
                    HadithItem(
                        hadithNumber = hadithNum,
                        chapterNo = chapter.chapterNo,
                        bookNameBn = book.nameBn,
                        bookNameEn = book.nameEn,
                        narratorBn = narratorBn,
                        narratorEn = narratorEn,
                        ar = arabicText,
                        bn = if (lang == Lang.BN) primaryBody else "",
                        en = if (lang != Lang.BN) primaryBody else "",
                        grade = grade,
                        referenceBn = "${book.nameBn}: $hadithNum, অধ্যায়: ${chapter.chapterNo}",
                        referenceEn = "${book.nameEn}: $hadithNum, Chapter: ${chapter.chapterNo}",
                        textLang = textLangCode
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
        hadithNumber: Int,
        lang: Lang = Lang.BN
    ): Result<HadithItem> = withContext(Dispatchers.IO) {
        val local = getVerifiedHadiths(context, book.id).find { it.hadithNumber == hadithNumber }
        if (local != null && (lang == Lang.BN || local.en.isNotBlank())) return@withContext Result.success(local)

        try {
            val useEnglish = lang != Lang.BN && book.engEdition.isNotBlank()
            val edition = if (useEnglish) book.engEdition else book.apiEdition
            val primaryUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$edition/$hadithNumber.min.json"
            val primaryJson = httpGetCached(context, primaryUrl) ?: throw Exception("Failed to fetch hadith #$hadithNumber")
            val primaryRoot = JSONObject(primaryJson)
            val hObj = primaryRoot.optJSONArray("hadiths")?.optJSONObject(0) ?: primaryRoot

            var arText = ""
            if (book.araEdition.isNotBlank()) {
                try {
                    val arUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/${book.araEdition}/$hadithNumber.min.json"
                    val arJson = httpGetCached(context, arUrl)
                    if (arJson != null) {
                        val arRoot = JSONObject(arJson)
                        arText = arRoot.optJSONArray("hadiths")?.optJSONObject(0)?.optString("text", "") ?: arRoot.optString("text", "")
                    }
                } catch (_: Exception) {}
            }

            val text = hObj.optString("text", "")
            var narratorBn = ""
            var narratorEn = ""
            var body = text
            if (lang == Lang.BN) {
                val match = Regex("""^([^।]+(?:বর্ণিত|বলেছেন|বলেন)[।:]?)([\s\S]+)$""").find(text)
                if (match != null) {
                    narratorBn = match.groupValues[1].trim()
                    body = match.groupValues[2].trim()
                }
            } else {
                val colonIdx = text.indexOf(':')
                if (colonIdx in 10..120) {
                    narratorEn = text.substring(0, colonIdx + 1).trim()
                    body = text.substring(colonIdx + 1).trim()
                }
            }

            val item = HadithItem(
                hadithNumber = hadithNumber,
                bookNameBn = book.nameBn,
                bookNameEn = book.nameEn,
                narratorBn = narratorBn,
                narratorEn = narratorEn,
                ar = arText,
                bn = if (lang == Lang.BN) body.ifBlank { text } else "",
                en = if (lang != Lang.BN) body.ifBlank { text } else "",
                grade = localizeGrade(
                    hObj.optJSONArray("grades")?.optJSONObject(0)?.optString("grade", "") ?: "",
                    lang
                ),
                referenceBn = "${book.nameBn}: $hadithNumber",
                referenceEn = "${book.nameEn}: $hadithNumber",
                textLang = if (lang == Lang.BN) "bn" else "en"
            )
            Result.success(item)
        } catch (e: Exception) {
            if (local != null) Result.success(local) else Result.failure(e)
        }
    }

    private fun localizeGrade(rawGrade: String, lang: Lang): String {
        val trimmed = rawGrade.trim()
        if (lang != Lang.BN) return trimmed.ifBlank { "Sahih" }
        if (trimmed.isBlank()) return "সহীহ"
        return when (trimmed.lowercase()) {
            "sahih" -> "সহীহ"
            "sahih - bukhari and muslim" -> "সহীহ (বুখারী ও মুসলিম)"
            "isnad sahih" -> "সহীহ সনদ"
            "sahih lighairihi" -> "সহীহ লিগাইরিহি"
            "hasan" -> "হাসান"
            "hasan sahih" -> "হাসান সহীহ"
            "hasan lighairihi" -> "হাসান লিগাইরিহি"
            "daif", "da'if" -> "যঈফ"
            "daif jiddan", "da'if jiddan" -> "অত্যন্ত যঈফ"
            "mawdu", "maudu" -> "মাওযূ"
            else -> if (trimmed.contains("Sahih", ignoreCase = true)) "সহীহ"
            else if (trimmed.contains("Hasan", ignoreCase = true)) "হাসান"
            else if (trimmed.contains("Daif", ignoreCase = true) || trimmed.contains("Da'if", ignoreCase = true)) "যঈফ"
            else trimmed
        }
    }

    // ---- Offline cache -------------------------------------------------
    // Hadith texts never change, so every downloaded section file is kept on disk
    // and reused forever. This is what makes chapters readable offline and what
    // the background preload (HadithPreloadWorker) fills in.

    private fun cacheFile(context: Context, url: String): File {
        val dir = File(context.filesDir, "hadith_cache").apply { mkdirs() }
        val key = MessageDigest.getInstance("SHA-1").digest(url.toByteArray()).joinToString("") { "%02x".format(it) }
        return File(dir, key)
    }

    private fun httpGetCached(context: Context, urlStr: String): String? {
        val file = cacheFile(context, urlStr)
        val miss = File(file.path + ".miss")
        if (file.exists() && file.length() > 0) {
            try {
                return file.readText(Charsets.UTF_8)
            } catch (_: Exception) {
                file.delete()
            }
        }
        if (miss.exists()) return null

        val (code, body) = httpFetch(urlStr)
        if (body != null) {
            // Never cache a truncated download: it must parse as JSON.
            val valid = try { JSONObject(body); true } catch (_: Exception) { false }
            if (!valid) return null
            try {
                val tmp = File(file.path + ".tmp")
                tmp.writeText(body, Charsets.UTF_8)
                if (!tmp.renameTo(file)) tmp.delete()
            } catch (_: Exception) {}
            return body
        }
        // A 404 means this edition/section does not exist (e.g. no Urdu edition): remember
        // that so it is not requested again on every visit.
        if (code == 404) {
            try { miss.writeText("404") } catch (_: Exception) {}
        }
        return null
    }

    // True when the file is already on disk (checked without reading it) or downloads now.
    private fun ensureCached(context: Context, url: String): Boolean {
        val f = cacheFile(context, url)
        if (f.exists() && f.length() > 0) return true
        return httpGetCached(context, url) != null
    }

    fun cachedBytes(context: Context): Long =
        File(context.filesDir, "hadith_cache").listFiles()?.sumOf { it.length() } ?: 0L

    private fun primaryEdition(book: HadithBook, lang: Lang): String = when {
        lang == Lang.BN -> book.apiEdition
        lang == Lang.UR -> "urd-${book.id}"
        book.engEdition.isNotBlank() -> book.engEdition
        else -> book.apiEdition
    }

    private fun sectionUrl(edition: String, section: Int) =
        "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$edition/sections/$section.min.json"

    /**
     * Downloads (or confirms already cached) the section files one chapter needs for
     * [lang] plus its Arabic text. Returns false only when the primary text could not
     * be obtained because the network failed.
     */
    suspend fun prefetchChapter(
        context: Context,
        book: HadithBook,
        chapter: HadithChapter,
        lang: Lang
    ): Boolean = withContext(Dispatchers.IO) {
        val section = chapter.sectionNo
        val primaryUrl = sectionUrl(primaryEdition(book, lang), section)
        var ok = ensureCached(context, primaryUrl)
        // "Cannot be fetched" and "does not exist" must be told apart: a 404 leaves a .miss marker.
        val primaryMissing = File(cacheFile(context, primaryUrl).path + ".miss").exists()
        if (!ok && lang == Lang.UR && book.engEdition.isNotBlank()) {
            ok = ensureCached(context, sectionUrl(book.engEdition, section))
        }
        if (book.araEdition.isNotBlank()) {
            ensureCached(context, sectionUrl(book.araEdition, section))
        }
        ok || primaryMissing
    }

    private fun httpFetch(urlStr: String): Pair<Int, String?> {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlStr)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 8000
            connection.readTimeout = 15000
            connection.setRequestProperty("User-Agent", "Tazkiyah-Android")
            val code = connection.responseCode
            if (code in 200..299) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8))
                val sb = java.lang.StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    sb.append(line)
                }
                reader.close()
                code to sb.toString()
            } else {
                code to null
            }
        } catch (e: Exception) {
            0 to null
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
