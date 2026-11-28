package app.tazkiyah.prayer.data.repository

import app.tazkiyah.prayer.data.model.Mosque

object MosquesRepository {
    val mosques: List<Mosque> = listOf(
        Mosque(id = 1, nameBn = "বায়তুল মোকাররম জাতীয় মসজিদ", nameEn = "Baitul Mukarram National Mosque", areaBn = "পল্টন, ঢাকা", distanceBn = "৪৫০ মিটার", lat = 23.7297, lng = 90.4125, capacityBn = "৪০,০০০ মুসল্লি", typeBn = "জাতীয় মসজিদ", hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = true, jamaatTimes = mapOf("fajr" to "৫:৩০", "dhuhr" to "১:১৫", "asr" to "৪:১৫", "maghrib" to "৫:২০", "isha" to "৭:৩০", "jummah" to "১:৩০")),
        Mosque(id = 2, nameBn = "গুলশান কেন্দ্রীয় জামে মসজিদ (আজাদ মসজিদ)", nameEn = "Gulshan Central Jame Mosque (Azad Mosque)", areaBn = "গুলশান-২, ঢাকা", distanceBn = "১.২ কি.মি.", lat = 23.7925, lng = 90.4178, capacityBn = "৫,০০০ মুসল্লি", typeBn = "কেন্দ্রীয় জামে মসজিদ", hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = true, jamaatTimes = mapOf("fajr" to "৫:৩৫", "dhuhr" to "১:৩০", "asr" to "৪:২০", "maghrib" to "৫:২০", "isha" to "৭:৪৫", "jummah" to "১:৪৫")),
        Mosque(id = 3, nameBn = "ধানমন্ডি তাকওয়া জামে মসজিদ", nameEn = "Dhanmondi Taqwa Jame Mosque", areaBn = "ধানমন্ডি ১২/এ, ঢাকা", distanceBn = "২.৫ কি.মি.", lat = 23.751, lng = 90.375, capacityBn = "৩,৫০০ মুসল্লি", typeBn = "জামে মসজিদ", hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = false, jamaatTimes = mapOf("fajr" to "৫:২৫", "dhuhr" to "১:১৫", "asr" to "৪:১৫", "maghrib" to "৫:১৯", "isha" to "৭:৩০", "jummah" to "১:৩০")),
        Mosque(id = 4, nameBn = "তারা মসজিদ (সিতারা মসজিদ)", nameEn = "Tara Mosque (Star Mosque / Sitara Masjid)", areaBn = "আরমানিটোলা, পুরান ঢাকা", distanceBn = "৩.৮ কি.মি.", lat = 23.7142, lng = 90.4019, capacityBn = "১,২০০ মুসল্লি", typeBn = "ঐতিহাসিক জামে মসজিদ", hasWomenSpace = false, hasWudu = true, hasParking = false, hasWheelchair = false, jamaatTimes = mapOf("fajr" to "৫:৩০", "dhuhr" to "১:৩০", "asr" to "৪:১৫", "maghrib" to "৫:২০", "isha" to "৭:৪৫", "jummah" to "১:৩০")),
        Mosque(id = 5, nameBn = "উত্তরা সেক্টর ৭ জামে মসজিদ", nameEn = "Uttara Sector 7 Jame Mosque", areaBn = "সেক্টর ৭, উত্তরা, ঢাকা", distanceBn = "৪.২ কি.মি.", lat = 23.8712, lng = 90.398, capacityBn = "৪,০০০ মুসল্লি", typeBn = "জামে মসজিদ", hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = true, jamaatTimes = mapOf("fajr" to "৫:৩৫", "dhuhr" to "১:৩০", "asr" to "৪:২০", "maghrib" to "৫:২০", "isha" to "৭:৪৫", "jummah" to "১:৪৫")),
    )
}
