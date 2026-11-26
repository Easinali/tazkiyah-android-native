package app.tazkiyah.prayer.data.repository

import app.tazkiyah.prayer.data.model.AyahInspiration
import app.tazkiyah.prayer.data.model.DailyInspiration
import app.tazkiyah.prayer.data.model.HadithInspiration
import java.util.Calendar

object InspirationsRepository {
    val ayahs = listOf(
        AyahInspiration(
            surah = "সূরা আশ-শারহ · ৯৪:৬",
            surahEn = "Surah Ash-Sharh · 94:6",
            ar = "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            bn = "নিশ্চয়ই কষ্টের সাথে স্বস্তি আছে।",
            en = "Indeed, with hardship comes ease."
        ),
        AyahInspiration(
            surah = "সূরা আল-বাকারা · ২:১৫২",
            surahEn = "Surah Al-Baqarah · 2:152",
            ar = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            bn = "অতএব তোমরা আমাকে স্মরণ করো, আমিও তোমাদের স্মরণ করব। আর আমার প্রতি কৃতজ্ঞ হও এবং অকৃতজ্ঞ হয়ো না।",
            en = "So remember Me; I will remember you. And be grateful to Me and do not deny Me."
        ),
        AyahInspiration(
            surah = "সূরা আল-ইমরান · ৩:১৩৯",
            surahEn = "Surah Ali Imran · 3:139",
            ar = "وَلَا تَهِنُوا وَلَا تَحْزَنُوا وَأَنتُمُ الْأَعْلَوْنَ إِن كُنتُم مُّؤْمِنِينَ",
            bn = "আর তোমরা হতাশ হয়ো না এবং দুঃখিত হয়ো না; তোমরাই বিজয়ী হবে যদি তোমরা প্রকৃত মুমিন হও।",
            en = "Do not weaken and do not grieve, and you will be superior if you are [true] believers."
        ),
        AyahInspiration(
            surah = "সূরা আদ-দুহা · ৯৩:৭",
            surahEn = "Surah Ad-Duha · 93:7",
            ar = "وَوَجَدَكَ ضَالًّا فَهَدَىٰ",
            bn = "এবং তিনি আপনাকে পথহারা পেয়েছিলেন, অতঃপর সঠিক পথ প্রদর্শন করেছেন।",
            en = "And He found you lost and guided [you]."
        ),
        AyahInspiration(
            surah = "সূরা আর-রাদ · ১৩:২৮",
            surahEn = "Surah Ar-Ra'd · 13:28",
            ar = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            bn = "জেনে রেখো, একমাত্র আল্লাহর স্মরণেই অন্তরসমূহ প্রশান্ত হয়।",
            en = "Unquestionably, by the remembrance of Allah hearts are assured."
        ),
    )

    val hadiths = listOf(
        HadithInspiration(
            ref = "সহিহ বুখারি · ১",
            refEn = "Sahih Bukhari · 1",
            bn = "নিশ্চয়ই সমস্ত কাজ নিয়তের ওপর নির্ভরশীল।",
            en = "Actions are but by intention."
        ),
        HadithInspiration(
            ref = "সহিহ মুসলিম · ২২৩",
            refEn = "Sahih Muslim · 223",
            bn = "পবিত্রতা হলো ঈমানের অর্ধেক।",
            en = "Purity is half of faith."
        ),
        HadithInspiration(
            ref = "তিরমিজি · ১৯৫৬",
            refEn = "Jami at-Tirmidhi · 1956",
            bn = "তোমাদের মধ্যে সর্বোত্তম ব্যক্তি সে, যার চরিত্র সবচেয়ে সুন্দর।",
            en = "The best among you are those with the best character."
        ),
        HadithInspiration(
            ref = "সহিহ বুখারি · ১৩",
            refEn = "Sahih Bukhari · 13",
            bn = "তোমাদের কেউ ততক্ষণ মুমিন হতে পারবে না, যতক্ষণ না সে তার ভাইয়ের জন্য তা ভালোবাসে যা সে নিজের জন্য ভালোবাসে।",
            en = "None of you truly believes until he loves for his brother what he loves for himself."
        ),
        HadithInspiration(
            ref = "সুনানে ইবনে মাজাহ · ২২৪",
            refEn = "Sunan Ibn Majah · 224",
            bn = "জ্ঞান অর্জন করা প্রত্যেক মুসলিমের ওপর ফরজ (অবশ্যকর্তব্য)।",
            en = "Seeking knowledge is obligatory upon every Muslim."
        ),
    )

    fun getTodayInspiration(calendar: Calendar = Calendar.getInstance()): DailyInspiration {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val ayahIdx = (dayOfYear - 1) % ayahs.size
        val hadithIdx = (dayOfYear - 1) % hadiths.size
        return DailyInspiration(
            dayOfYear = dayOfYear,
            ayah = ayahs[ayahIdx],
            hadith = hadiths[hadithIdx]
        )
    }
}
