package app.tazkiyah.prayer.data.repository

import android.content.Context
import app.tazkiyah.prayer.data.model.SurahExtraInfo
import app.tazkiyah.prayer.data.model.Verse
import org.json.JSONArray
import java.io.InputStreamReader

object QuranVerseRepository {

    private var cachedBundledVerses: Map<Int, List<Verse>>? = null

    fun loadAllBundledSurahs(context: Context): Map<Int, List<Verse>> {
        cachedBundledVerses?.let { return it }

        val map = mutableMapOf<Int, List<Verse>>()
        try {
            context.assets.open("quran_bundled.json").use { inputStream ->
                InputStreamReader(inputStream, Charsets.UTF_8).use { reader ->
                    val text = reader.readText()
                    val jsonArray = JSONArray(text)
                    for (i in 0 until jsonArray.length()) {
                        val surahObj = jsonArray.getJSONObject(i)
                        val surahNumber = surahObj.getInt("number")
                        val versesArray = surahObj.getJSONArray("verses")

                        val list = ArrayList<Verse>(versesArray.length())
                        for (j in 0 until versesArray.length()) {
                            val vObj = versesArray.getJSONObject(j)
                            list.add(
                                Verse(
                                    num = vObj.getInt("num"),
                                    ar = vObj.getString("ar"),
                                    bn = vObj.getString("bn")
                                )
                            )
                        }
                        map[surahNumber] = list
                    }
                }
            }
            cachedBundledVerses = map
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return map
    }

    fun getVersesForSurah(context: Context, surahNumber: Int): List<Verse> {
        return loadAllBundledSurahs(context)[surahNumber] ?: emptyList()
    }

    // Historical & background information from Salah_Timer/src/data/surahInfo.js
    val extraInfo: Map<Int, SurahExtraInfo> = mapOf(
        1 to SurahExtraInfo(
            revelationOrder = 5,
            rukus = 1,
            namingReason = "কুরআনুল কারীম এই সূরা দিয়ে শুরু বা উন্মুক্ত হয়েছে বিধায় একে \"আল-ফাতিহা\" (সূচনাকারী) বলা হয়।",
            theme = "আল্লাহর গুণগান, তাওহীদ, পরকাল ও সিরাতুল মুস্তাকিমের জন্য আন্তরিক প্রার্থনা।",
            virtue = "হাদিস শরিফে একে কুরআনের সর্বশ্রেষ্ঠ সূরা ঘোষণা করা হয়েছে। সূরা ফাতিহা ছাড়া কোনো সালাত আদায় হয় না।"
        ),
        2 to SurahExtraInfo(
            revelationOrder = 87,
            rukus = 40,
            namingReason = "এই সূরার ৬৭-৭৩ নম্বর আয়াতে একটি গাভীর (বাকারা) ঘটনার উল্লেখ থাকায় এই নামকরণ।",
            theme = "ঈমান, শরীয়তের বিধিবিধান, সালাত, রোজা, হজ, যাকাত এবং সুবিচার প্রতিষ্ঠা।",
            virtue = "যে ঘরে সূরা আল-বাকারা তিলাওয়াত করা হয়, সেখান থেকে শয়তান বিতাড়িত হয়।"
        ),
        3 to SurahExtraInfo(
            revelationOrder = 89,
            rukus = 20,
            namingReason = "হযরত মারইয়াম (আ.)-এর পিতা হযরত ইমরান এবং তাঁর পরিবারের পুণ্যময় জীবনী ও কুরবানির উল্লেখ থাকায় এর নামকরণ করা হয়েছে \"আলে ইমরান\"।",
            theme = "তাওহীদ প্রতিষ্ঠা, খ্রিষ্টানদের ত্রিত্ববাদের অসারতা খণ্ডন, উহুদ যুদ্ধের শিক্ষণীয় ঘটনাবলী ও মোমেনদের ধৈর্য ও অবিচলতার নির্দেশ।",
            virtue = "সূরা বাকারা ও আলে ইমরানকে কিয়ামতের দিন দুটি ঘন মেঘ বা পাখির ঝাঁকের মতো এসে তিলাওয়াতকারীর পক্ষে সুপারিশ করবে বলে হাদিসে এসেছে।"
        ),
        4 to SurahExtraInfo(
            revelationOrder = 92,
            rukus = 24,
            namingReason = "নারীদের পারিবারিক, সামাজিক, বৈবাহিক ও উত্তরাধিকারের অধিকার সম্পর্কে বিস্তারিত বিধান থাকায় একে \"আন-নিসা\" (নারীসমাজ) বলা হয়।",
            theme = "ইয়াতিম ও নারীদের অধিকার রক্ষা, মিরাস বণ্টন, পারিবারিক শান্তিশৃঙ্খলা ও মুসলিম সমাজের সামাজিক নৈতিকতার ভিত্তি স্থাপন।",
            virtue = "পারিবারিক ন্যায়বিচার ও ইনসাফ কায়েমের ক্ষেত্রে এটি কুরআনের অন্যতম দিকনির্দেশক সূরা।"
        ),
        18 to SurahExtraInfo(
            revelationOrder = 69,
            rukus = 12,
            namingReason = "ঈমান রক্ষার জন্য আসহাবে কাহাফ (গুহাবাসী তরুণদল)-এর অলৌকিক ঘটনার কারণে এর নাম আল-কাহফ।",
            theme = "দাজ্জালের ফিতনা, বস্তুবাদের মোহ থেকে ঈমান সংরক্ষণ, মূসা ও খিজির (আ.)-এর সফর।",
            virtue = "যে ব্যক্তি জুমার দিন সূরা আল-কাহফ তিলাওয়াত করবে, তার জন্য এক জুমা থেকে পরবর্তী জুমা পর্যন্ত বিশেষ নূর থাকবে।"
        ),
        36 to SurahExtraInfo(
            revelationOrder = 41,
            rukus = 5,
            namingReason = "পবিত্র হুরুফে মুকাত্তাআত \"ইয়া-সীন\" দিয়ে শুরু হওয়ার কারণে এই নামকরণ।",
            theme = "কুরআনের সত্যতা, নবীগণের দাওয়াত, পুনরুত্থান ও পরকালের হিসাব-নিকাশ।",
            virtue = "হাদিসে সূরা ইয়াসীনকে কুরআনের হৃদয় (কালবুল কুরআন) বলা হয়েছে।"
        ),
        67 to SurahExtraInfo(
            revelationOrder = 77,
            rukus = 2,
            namingReason = "সমগ্র মহাবিশ্বের সার্বভৌম ক্ষমতার একচ্ছত্র মালিকানার বর্ণনা থাকায় একে \"আল-মুলক\" বলা হয়।",
            theme = "সৃষ্টির শ্রেষ্ঠত্ব, আল্লাহর কুদরত, জীবনের পরীক্ষা এবং জাহান্নামের ভয়াবহ পরিণতি।",
            virtue = "রাসূলুল্লাহ (সা.) বলেছেন: কুরআনে ৩০ আয়াতের এমন একটি সূরা রয়েছে যা পাঠকারীর জন্য শাফায়াত করে ক্ষমা না করানো পর্যন্ত নিবৃত্ত হয় না।"
        ),
        112 to SurahExtraInfo(
            revelationOrder = 22,
            rukus = 1,
            namingReason = "তাওহীদের বিশুদ্ধতম বর্ণনার কারণে একে সূরা আল-ইখলাস বলা হয়।",
            theme = "আল্লাহর একত্ববাদ ও তাঁর গুণাবলীর অদ্বিতীয়ত্ব।",
            virtue = "রাসূলুল্লাহ (সা.) বলেছেন: সূরা ইখলাস পাঠ করা কুরআনের এক-তৃতীয়াংশ পাঠ করার সমতুল্য।"
        ),
        113 to SurahExtraInfo(
            revelationOrder = 20,
            rukus = 1,
            namingReason = "ভোর বা প্রভাতের রবের কাছে আশ্রয় চাওয়ার নির্দেশ থাকায় এর নাম \"আল-ফালাক\"।",
            theme = "সমস্ত সৃষ্টির অনিষ্ট, কালো জাদু এবং হিংসুকের হিংসা থেকে সুরক্ষা।",
            virtue = "সূরা ফালাক ও নাস অনিষ্ট ও ক্ষতি থেকে বাঁচার জন্য আল্লাহর দেওয়া শ্রেষ্ঠ আশ্রয়।"
        ),
        114 to SurahExtraInfo(
            revelationOrder = 21,
            rukus = 1,
            namingReason = "মানুষের প্রতিপালক ও অধিপতির কাছে আশ্রয় প্রার্থনার কারণে এর নাম \"আন-নাস\"।",
            theme = "মানুষ ও জিনের মনের গোপন কুমন্ত্রণাদাতা (ওয়াসওয়াসা) থেকে আল্লাহর আশ্রয় নেওয়া।",
            virtue = "প্রতিদিন সকাল-সন্ধ্যা ও ঘুমানোর আগে পাঠ করা সুন্নাত।"
        )
    )
}
