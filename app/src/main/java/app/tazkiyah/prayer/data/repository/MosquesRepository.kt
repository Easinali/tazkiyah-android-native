package app.tazkiyah.prayer.data.repository

import app.tazkiyah.prayer.data.model.JamaatTimes
import app.tazkiyah.prayer.data.model.Mosque

object MosquesRepository {
    fun getMosques(): List<Mosque> = listOf(
        Mosque(1, "বায়তুল মোকাররম জাতীয় মসজিদ", "Baitul Mukarram National Mosque",
            "পল্টন, ঢাকা", "Paltan, Dhaka", "৪৫০ মিটার",
            23.7297, 90.4125, "৪০,০০০ মুসল্লি", "জাতীয় মসজিদ",
            hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = true,
            JamaatTimes("৫:৩০", "১:১৫", "৪:১৫", "৫:২০", "৭:৩০", "১:৩০")),
        Mosque(2, "গুলশান কেন্দ্রীয় জামে মসজিদ (আজাদ মসজিদ)", "Gulshan Central Jame Mosque (Azad Mosque)",
            "গুলশান-২, ঢাকা", "Gulshan-2, Dhaka", "১.২ কি.মি.",
            23.7925, 90.4178, "৫,০০০ মুসল্লি", "কেন্দ্রীয় জামে মসজিদ",
            hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = true,
            JamaatTimes("৫:৩৫", "১:৩০", "৪:২০", "৫:২০", "৭:৪৫", "১:৪৫")),
        Mosque(3, "ধানমন্ডি তাকওয়া জামে মসজিদ", "Dhanmondi Taqwa Jame Mosque",
            "ধানমন্ডি ১২/এ, ঢাকা", "Dhanmondi 12/A, Dhaka", "২.৫ কি.মি.",
            23.7510, 90.3750, "৩,৫০০ মুসল্লি", "জামে মসজিদ",
            hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = false,
            JamaatTimes("৫:২৫", "১:১৫", "৪:১৫", "৫:১৯", "৭:৩০", "১:৩০")),
        Mosque(4, "তারা মসজিদ (সিতারা মসজিদ)", "Tara Mosque (Star Mosque)",
            "আরমানিটোলা, পুরান ঢাকা", "Armanitola, Old Dhaka", "৩.৮ কি.মি.",
            23.7142, 90.4019, "১,২০০ মুসল্লি", "ঐতিহাসিক জামে মসজিদ",
            hasWomenSpace = false, hasWudu = true, hasParking = false, hasWheelchair = false,
            JamaatTimes("৫:৩০", "১:৩০", "৪:১৫", "৫:২০", "৭:৪৫", "১:৩০")),
        Mosque(5, "উত্তরা সেক্টর ৭ জামে মসজিদ", "Uttara Sector 7 Jame Mosque",
            "সেক্টর ৭, উত্তরা, ঢাকা", "Sector 7, Uttara, Dhaka", "৪.২ কি.মি.",
            23.8712, 90.3980, "৪,০০০ মুসল্লি", "জামে মসজিদ",
            hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = true,
            JamaatTimes("৫:৩৫", "১:৩০", "৪:২০", "৫:২০", "৭:৪৫", "১:৪৫"))
    )
}
