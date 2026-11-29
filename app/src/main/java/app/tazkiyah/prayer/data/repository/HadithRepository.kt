package app.tazkiyah.prayer.data.repository

import app.tazkiyah.prayer.data.model.HadithBook
import app.tazkiyah.prayer.data.model.HadithChapter
import app.tazkiyah.prayer.data.model.HadithItem

object HadithRepository {

    fun getBooks(): List<HadithBook> = listOf(
        HadithBook(
            id = "bukhari", nameBn = "সহীহুল বুখারী", nameEn = "Sahih al-Bukhari",
            nameAr = "صحيح البخاري", authorBn = "ইমাম মুহাম্মদ ইবনে ইসমাইল আল-বুখারী (রহ.)",
            totalHadiths = 7563, totalChapters = 97,
            gradeBn = "সহীহ (সর্বসম্মত বিশুদ্ধতম গ্রন্থ)", gradeEn = "Sahih (Highest Authenticity)",
            description = "Most authentic hadith collection after the Holy Quran",
            descriptionBn = "পবিত্র কুরআনুল কারীমের পর মুসলিম উম্মাহর নিকট সর্বাধিক বিশুদ্ধতম ও নির্ভরযোগ্য ধর্মীয় গ্রন্থ।",
            iconText = "بخاري", apiEdition = "ben-bukhari", araEdition = "ara-bukhari", engEdition = "eng-bukhari"
        ),
        HadithBook(
            id = "muslim", nameBn = "সহীহ মুসলিম", nameEn = "Sahih Muslim",
            nameAr = "صحيح مسلم", authorBn = "ইমাম আবুল হুসাইন মুসলিম ইবনুল হাজ্জাজ (রহ.)",
            totalHadiths = 7500, totalChapters = 57,
            gradeBn = "সহীহ (দ্বিতীয় বিশুদ্ধতম গ্রন্থ)", gradeEn = "Sahih (Second Highest Authenticity)",
            description = "Second most authentic hadith collection", 
            descriptionBn = "হাদিসের সনদের ধারাবাহিকতা ও সংকলন পদ্ধতির দিক থেকে অনন্য ও অতুলনীয় সহীহ হাদিস গ্রন্থ।",
            iconText = "مسلم", apiEdition = "ben-muslim", araEdition = "ara-muslim", engEdition = "eng-muslim"
        ),
        HadithBook(
            id = "nasai", nameBn = "সুনান আন-নাসায়ী", nameEn = "Sunan an-Nasa'i",
            nameAr = "سنن النسائي", authorBn = "ইমাম আহমাদ ইবনে শু'আইব আন-নাসায়ী (রহ.)",
            totalHadiths = 5758, totalChapters = 51,
            gradeBn = "সহীহ ও হাসান (সুনান গ্রন্থের শীর্ষে)", gradeEn = "Sahih & Hasan",
            description = "Known for strict narrator evaluation standards",
            descriptionBn = "বর্ণনাকারীদের যাছাই-বাছাইয়ে ইমাম নাসাঈর কঠোর মানদণ্ডের কারণে এটি অত্যন্ত নির্ভরযোগ্য গ্রন্থ।",
            iconText = "نسائي", apiEdition = "ben-nasai", araEdition = "ara-nasai", engEdition = "eng-nasai"
        ),
        HadithBook(
            id = "abudawud", nameBn = "সুনান আবু দাউদ", nameEn = "Sunan Abi Dawud",
            nameAr = "سنن أبي داود", authorBn = "ইমাম আবু দাউদ সুলাইমান ইবনুল আশ'আছ (রহ.)",
            totalHadiths = 5274, totalChapters = 43,
            gradeBn = "সহীহ, হাসান ও সুনান", gradeEn = "Sahih & Hasan",
            description = "Primary source for Islamic jurisprudence",
            descriptionBn = "ইসলামী শরীয়তের বিধিবিধান, ফিকহ ও ব্যবহারিক জীবনের আহকামের প্রধান প্রামাণ্য হাদিস সংকলন।",
            iconText = "أبوداود", apiEdition = "ben-abudawud", araEdition = "ara-abudawud", engEdition = "eng-abudawud"
        ),
        HadithBook(
            id = "tirmidhi", nameBn = "জামে আত-তিরমিযী", nameEn = "Jami' at-Tirmidhi",
            nameAr = "جامع الترمذي", authorBn = "ইমাম আবু ঈসা মুহাম্মদ আত-তিরমিযী (রহ.)",
            totalHadiths = 3956, totalChapters = 49,
            gradeBn = "সহীহ, হাসান ও ফিকহ সমন্বয়", gradeEn = "Sahih & Hasan",
            description = "Known for grading hadiths and scholarly commentary",
            descriptionBn = "হাদিসের মান (সহীহ/হাসান) নিরূপণ এবং সাহাবা ও ফকীহগণের আমল বিস্তারিত ব্যাখ্যার অনন্য গ্রন্থ।",
            iconText = "ترمذي", apiEdition = "ben-tirmidhi", araEdition = "ara-tirmidhi", engEdition = "eng-tirmidhi"
        ),
        HadithBook(
            id = "ibnmajah", nameBn = "সুনান ইবনে মাজাহ", nameEn = "Sunan Ibn Majah",
            nameAr = "سنن ابن ماجه", authorBn = "ইমাম আবু আব্দুল্লাহ মুহাম্মদ ইবনে ইয়াযিদ (রহ.)",
            totalHadiths = 4341, totalChapters = 38,
            gradeBn = "সিহাহ সিত্তার ষষ্ঠ গ্রন্থ", gradeEn = "Sahih & Hasan",
            description = "Sixth of the six canonical hadith collections",
            descriptionBn = "সুন্দর বিন্যাস, কম পুনরাবৃত্তি এবং জীবনঘনিষ্ঠ ফিকহী অধ্যায়ের জন্য সুপরিচিত প্রামাণ্য গ্রন্থ।",
            iconText = "ابنماجه", apiEdition = "ben-ibnmajah", araEdition = "ara-ibnmajah", engEdition = "eng-ibnmajah"
        )
    )

    fun getChaptersForBook(bookId: String): List<HadithChapter> {
        // Subset of real chapter data from allHadithChapters.js (Bukhari only shown here as example)
        return when (bookId) {
            "bukhari" -> listOf(
                HadithChapter(1, "bukhari", 1, "ওহীর সূচনা", "Bad' al-Wahy", "بدء الوحي"),
                HadithChapter(2, "bukhari", 2, "ঈমান", "Al-Iman", "الإيمان"),
                HadithChapter(3, "bukhari", 3, "ইলম (জ্ঞান)", "Al-'Ilm", "العلم"),
                HadithChapter(4, "bukhari", 4, "উযু (পবিত্রতা)", "Al-Wudu", "الوضوء"),
                HadithChapter(5, "bukhari", 5, "গোসল", "Al-Ghusl", "الغسل"),
                HadithChapter(6, "bukhari", 6, "হায়েয (মাসিক)", "Al-Hayd", "الحيض"),
                HadithChapter(7, "bukhari", 7, "তায়াম্মুম", "At-Tayammum", "التيمم"),
                HadithChapter(8, "bukhari", 8, "সালাত (নামাজ)", "As-Salat", "الصلاة"),
                HadithChapter(9, "bukhari", 9, "সালাতের ওয়াক্ত", "Mawaqit As-Salat", "مواقيت الصلاة"),
                HadithChapter(10, "bukhari", 10, "আযান", "Al-Adhan", "الأذان")
            )
            "muslim" -> listOf(
                HadithChapter(1, "muslim", 1, "ঈমান", "Al-Iman", "الإيمان"),
                HadithChapter(2, "muslim", 2, "পবিত্রতা", "At-Taharah", "الطهارة"),
                HadithChapter(3, "muslim", 3, "হায়েয", "Al-Hayd", "الحيض"),
                HadithChapter(4, "muslim", 4, "সালাত", "As-Salat", "الصلاة"),
                HadithChapter(5, "muslim", 5, "মসজিদ", "Al-Masajid", "المساجد")
            )
            else -> emptyList()
        }
    }

    fun getVerifiedHadiths(bookId: String): List<HadithItem> {
        return when (bookId) {
            "bukhari" -> listOf(
                HadithItem(
                    hadithNumber = 1,
                    bookNameBn = "সহীহুল বুখারী", bookNameEn = "Sahih al-Bukhari",
                    narratorBn = "উমর ইবনুল খাত্তাব (রাযি.) বর্ণিত:",
                    narratorEn = "Narrated by 'Umar ibn al-Khattab (RA):",
                    ar = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
                    bn = "প্রতিটি আমল নিয়তের উপর নির্ভরশীল এবং প্রত্যেক ব্যক্তি তাই পাবে যা সে নিয়ত করেছে।",
                    en = "Actions are according to intentions, and everyone will get what they intended.",
                    grade = "সহীহ",
                    referenceBn = "সহীহুল বুখারী: ১, অধ্যায়: ওহীর সূচনা",
                    referenceEn = "Sahih al-Bukhari: 1"
                ),
                HadithItem(
                    hadithNumber = 2,
                    bookNameBn = "সহীহুল বুখারী", bookNameEn = "Sahih al-Bukhari",
                    narratorBn = "আনাস ইবনু মালিক (রাযি.) বর্ণিত:",
                    narratorEn = "Narrated by Anas ibn Malik (RA):",
                    ar = "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
                    bn = "তোমাদের কেউ প্রকৃত মুমিন হতে পারবে না যতক্ষণ না সে তার ভাইয়ের জন্য সেটাই পছন্দ করে যা সে নিজের জন্য পছন্দ করে।",
                    en = "None of you will have faith until he likes for his brother what he likes for himself.",
                    grade = "সহীহ",
                    referenceBn = "সহীহুল বুখারী: ১৩, অধ্যায়: ঈমান",
                    referenceEn = "Sahih al-Bukhari: 13"
                ),
                HadithItem(
                    hadithNumber = 6018,
                    bookNameBn = "সহীহুল বুখারী", bookNameEn = "Sahih al-Bukhari",
                    narratorBn = "আবু হুরাইরা (রাযি.) বর্ণিত:",
                    narratorEn = "Narrated by Abu Hurairah (RA):",
                    ar = "الْمُسْلِمُ مَنْ سَلِمَ الْمُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ",
                    bn = "মুসলমান সেই ব্যক্তি যার জিহ্বা ও হাত থেকে অন্য মুসলমানরা নিরাপদ থাকে।",
                    en = "A Muslim is one from whose tongue and hands the Muslims are safe.",
                    grade = "সহীহ",
                    referenceBn = "সহীহুল বুখারী: ৬০১৮, অধ্যায়: আদব",
                    referenceEn = "Sahih al-Bukhari: 6018"
                )
            )
            "muslim" -> listOf(
                HadithItem(
                    hadithNumber = 2564,
                    bookNameBn = "সহীহ মুসলিম", bookNameEn = "Sahih Muslim",
                    narratorBn = "আবু হুরাইরা (রাযি.) বর্ণিত:",
                    narratorEn = "Narrated by Abu Hurairah (RA):",
                    ar = "لاَ تَحَاسَدُوا وَلاَ تَنَاجَشُوا وَلاَ تَبَاغَضُوا وَلاَ تَدَابَرُوا وَكُونُوا عِبَادَ اللَّهِ إِخْوَانًا",
                    bn = "তোমরা একে অপরকে হিংসা করো না, দাম বাড়ানোর জন্য মিথ্যা বিড করো না, একে অপরকে ঘৃণা করো না, একে অপর থেকে মুখ ফিরিয়ে নিও না। বরং তোমরা আল্লাহর বান্দা হিসেবে ভাই ভাই হয়ে থাকো।",
                    en = "Do not hate one another, do not envy one another, do not turn away from one another. Be servants of Allah, brothers.",
                    grade = "সহীহ",
                    referenceBn = "সহীহ মুসলিম: ২৫৬৪, অধ্যায়: সততা ও ভ্রাতৃত্ব",
                    referenceEn = "Sahih Muslim: 2564"
                )
            )
            else -> emptyList()
        }
    }

    fun getFeaturedHadiths(): List<HadithItem> {
        return getVerifiedHadiths("bukhari").take(1)
    }
}
