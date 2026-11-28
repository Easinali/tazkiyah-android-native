package app.tazkiyah.prayer.data.repository

import app.tazkiyah.prayer.data.model.HadithBook

object HadithRepository {
    val books: List<HadithBook> = listOf(
        HadithBook(id = "bukhari", nameBn = "সহীহুল বুখারী", nameEn = "Sahih al-Bukhari", nameAr = "صحيح البخاري", authorBn = "ইমাম মুহাম্মদ ইবনে ইসমাইল আল-বুখারী (রহ.)", totalHadiths = 7563, totalChapters = 97, gradeBn = "সহীহ (সর্বসম্মত বিশুদ্ধতম গ্রন্থ)", descriptionBn = "পবিত্র কুরআনুল কারীমের পর মুসলিম উম্মাহর নিকট সর্বাধিক বিশুদ্ধতম ও নির্ভরযোগ্য ধর্মীয় গ্রন্থ।", iconText = "بخاري"),
        HadithBook(id = "muslim", nameBn = "সহীহ মুসলিম", nameEn = "Sahih Muslim", nameAr = "صحيح مسلم", authorBn = "ইমাম আবুল হুসাইন মুসলিম ইবনুল হাজ্জাজ (রহ.)", totalHadiths = 7500, totalChapters = 57, gradeBn = "সহীহ (দ্বিতীয় বিশুদ্ধতম গ্রন্থ)", descriptionBn = "হাদিসের সনদের ধারাবাহিকতা ও সংকলন পদ্ধতির দিক থেকে অনন্য ও অতুলনীয় সহীহ হাদিস গ্রন্থ।", iconText = "مسلم"),
        HadithBook(id = "nasai", nameBn = "সুনান আন-নাসায়ী", nameEn = "Sunan an-Nasa'i", nameAr = "سنن النسائي", authorBn = "ইমাম আহমাদ ইবনে শুয়াইব আন-নাসায়ী (রহ.)", totalHadiths = 5758, totalChapters = 51, gradeBn = "সহীহ ও হাসান (সুনান গ্রন্থের শীর্ষে)", descriptionBn = "বর্ণনাকারীদের যাছাই-বাছাইয়ে ইমাম নাসাঈর কঠোর মানদণ্ডের কারণে এটি অত্যন্ত নির্ভরযোগ্য গ্রন্থ।", iconText = "نسائي"),
        HadithBook(id = "abudawud", nameBn = "সুনান আবু দাউদ", nameEn = "Sunan Abi Dawud", nameAr = "سنن أبي داود", authorBn = "ইমাম আবু দাউদ সুলাইমান ইবনুল আশ'আছ (রহ.)", totalHadiths = 5274, totalChapters = 43, gradeBn = "সহীহ, হাসান ও সুনান", descriptionBn = "ইসলামী শরীয়তের বিধিবিধান, ফিকহ ও ব্যবহারিক জীবনের আহকামের প্রধান প্রামাণ্য হাদিস সংকলন।", iconText = "أبوداود"),
        HadithBook(id = "tirmidhi", nameBn = "জামে আত-তিরমিযী", nameEn = "Jami' at-Tirmidhi", nameAr = "جامع الترمذي", authorBn = "ইমাম আবু ঈসা মুহাম্মদ আত-তিরমিযী (রহ.)", totalHadiths = 3956, totalChapters = 49, gradeBn = "সহীহ, হাসান ও ফিকহ সমন্বয়", descriptionBn = "হাদিসের মান (সহীহ/হাসান) নিরূপণ এবং সাহাবা ও ফকীহগণের আমল বিস্তারিত ব্যাখ্যার অনন্য গ্রন্থ।", iconText = "ترمذي"),
        HadithBook(id = "ibnmajah", nameBn = "সুনান ইবনে মাজাহ", nameEn = "Sunan Ibn Majah", nameAr = "سنن ابن ماجه", authorBn = "ইমাম আবু আব্দুল্লাহ মুহাম্মদ ইবনে ইয়াজিদ (রহ.)", totalHadiths = 4341, totalChapters = 38, gradeBn = "সিহাহ সিত্তার ষষ্ঠ গ্রন্থ", descriptionBn = "সুন্দর বিন্যাস, কম পুনরাবৃত্তি এবং জীবনঘনিষ্ঠ ফিকহী অধ্যায়ের জন্য সুপরিচিত প্রামাণ্য গ্রন্থ।", iconText = "ابنماجه"),
    )
}
