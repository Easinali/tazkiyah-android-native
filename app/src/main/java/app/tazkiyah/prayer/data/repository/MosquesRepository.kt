package app.tazkiyah.prayer.data.repository

import android.content.Context
import android.content.SharedPreferences
import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.JamaatTimes
import app.tazkiyah.prayer.data.model.Mosque
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.*

object MosquesRepository {

    private const val PREFS_NAME = "tazkiyah_mosques"
    private const val KEY_USER_MOSQUES = "user_added_mosques"

    private val defaultMosques = listOf(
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
            JamaatTimes("৫:৩৫", "১:৩০", "৪:২০", "৫:২০", "৭:৪৫", "১:৪৫")),
        Mosque(6, "কাকরাইল মারকাজ মসজিদ", "Kakrail Markaz Mosque",
            "কাকরাইল, রমনা, ঢাকা", "Kakrail, Ramna, Dhaka", "১.৫ কি.মি.",
            23.7383, 90.4090, "১০,০০০ মুসল্লি", "মারকাজ মসজিদ",
            hasWomenSpace = false, hasWudu = true, hasParking = true, hasWheelchair = true,
            JamaatTimes("৫:৩০", "১:৩০", "৪:১৫", "৫:২০", "৭:৪৫", "১:৩০")),
        Mosque(7, "সোবহানবাগ জামে মসজিদ", "Sobhanbagh Jame Mosque",
            "সোবহানবাগ, ধানমন্ডি, ঢাকা", "Sobhanbagh, Dhanmondi, Dhaka", "২.৮ কি.মি.",
            23.7536, 90.3765, "৪,০০০ মুসল্লি", "জামে মসজিদ",
            hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = true,
            JamaatTimes("৫:৩০", "১:৩০", "৪:১৫", "৫:২০", "৭:৪৫", "১:৩০")),
        Mosque(8, "বনানী কেন্দ্রীয় জামে মসজিদ", "Banani Central Jame Mosque",
            "বনানী, ঢাকা", "Banani, Dhaka", "৫.০ কি.মি.",
            23.7937, 90.4066, "৩,০০০ মুসল্লি", "কেন্দ্রীয় জামে মসজিদ",
            hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = false,
            JamaatTimes("৫:৩৫", "১:৩০", "৪:২০", "৫:২০", "৭:৪৫", "১:৪৫")),
        Mosque(9, "মিরপুর-১০ কেন্দ্রীয় জামে মসজিদ", "Mirpur-10 Central Jame Mosque",
            "মিরপুর-১০, ঢাকা", "Mirpur-10, Dhaka", "৮.৫ কি.মি.",
            23.8069, 90.3687, "৫,০০০ মুসল্লি", "কেন্দ্রীয় জামে মসজিদ",
            hasWomenSpace = true, hasWudu = true, hasParking = false, hasWheelchair = true,
            JamaatTimes("৫:৩০", "১:১৫", "৪:১৫", "৫:২০", "৭:৩০", "১:৩০")),
        Mosque(10, "বসুন্ধরা কেন্দ্রীয় জামে মসজিদ", "Bashundhara Central Jame Mosque",
            "বসুন্ধরা আবাসিক এলাকা, ঢাকা", "Bashundhara R/A, Dhaka", "৯.২ কি.মি.",
            23.8165, 90.4278, "৬,০০০ মুসল্লি", "কেন্দ্রীয় জামে মসজিদ",
            hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = true,
            JamaatTimes("৫:৩৫", "১:৩০", "৪:২০", "৫:২০", "৭:৪৫", "১:৪৫")),
        Mosque(11, "আন্দরকিল্লা শাহী জামে মসজিদ", "Andarkilla Shahi Jame Mosque",
            "আন্দরকিল্লা, চট্টগ্রাম", "Andarkilla, Chattogram", "২১০ কি.মি.",
            22.3408, 91.8355, "৫,০০০ মুসল্লি", "ঐতিহাসিক শাহী মসজিদ",
            hasWomenSpace = false, hasWudu = true, hasParking = false, hasWheelchair = false,
            JamaatTimes("৫:২৫", "১:৩০", "৪:১৫", "৫:১৫", "৭:৩০", "১:৩০")),
        Mosque(12, "হযরত শাহজালাল (রহ.) দরগাহ মসজিদ", "Shahjalal Dargah Jame Mosque",
            "দরগাহ গেট, সিলেট", "Dargah Gate, Sylhet", "২০০ কি.মি.",
            24.9005, 91.8692, "৪,৫০০ মুসল্লি", "ঐতিহাসিক জামে মসজিদ",
            hasWomenSpace = true, hasWudu = true, hasParking = true, hasWheelchair = false,
            JamaatTimes("৫:২০", "১:৩০", "৪:১৫", "৫:১২", "৭:৩০", "১:৩০"))
    )

    fun getMosques(context: Context? = null): List<Mosque> {
        val list = defaultMosques.toMutableList()
        if (context != null) {
            val userMosques = loadUserMosques(context)
            // Replace or append
            for (um in userMosques) {
                val idx = list.indexOfFirst { it.id == um.id }
                if (idx != -1) {
                    list[idx] = um
                } else {
                    list.add(0, um)
                }
            }
        }
        return list
    }

    fun saveMosque(context: Context, mosque: Mosque) {
        val current = loadUserMosques(context).toMutableList()
        val idx = current.indexOfFirst { it.id == mosque.id }
        if (idx != -1) {
            current[idx] = mosque
        } else {
            current.add(0, mosque)
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val array = JSONArray()
        for (m in current) {
            val obj = JSONObject().apply {
                put("id", m.id)
                put("nameBn", m.nameBn)
                put("nameEn", m.nameEn)
                put("areaBn", m.areaBn)
                put("areaEn", m.areaEn)
                put("distance", m.distance)
                put("lat", m.lat)
                put("lng", m.lng)
                put("capacity", m.capacity)
                put("type", m.type)
                put("hasWomenSpace", m.hasWomenSpace)
                put("hasWudu", m.hasWudu)
                put("hasParking", m.hasParking)
                put("hasWheelchair", m.hasWheelchair)
                put("fajr", m.jamaatTimes.fajr)
                put("dhuhr", m.jamaatTimes.dhuhr)
                put("asr", m.jamaatTimes.asr)
                put("maghrib", m.jamaatTimes.maghrib)
                put("isha", m.jamaatTimes.isha)
                put("jummah", m.jamaatTimes.jummah)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_USER_MOSQUES, array.toString()).apply()
    }

    private fun loadUserMosques(context: Context): List<Mosque> {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val jsonStr = prefs.getString(KEY_USER_MOSQUES, null) ?: return emptyList()
            val array = JSONArray(jsonStr)
            val list = mutableListOf<Mosque>()
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                list.add(
                    Mosque(
                        id = o.getInt("id"),
                        nameBn = o.getString("nameBn"),
                        nameEn = o.optString("nameEn", ""),
                        areaBn = o.getString("areaBn"),
                        areaEn = o.optString("areaEn", ""),
                        distance = o.optString("distance", "কাছেই"),
                        lat = o.optDouble("lat", 23.7297),
                        lng = o.optDouble("lng", 90.4125),
                        capacity = o.optString("capacity", "১,০০০ মুসল্লি"),
                        type = o.optString("type", "জামে মসজিদ"),
                        hasWomenSpace = o.optBoolean("hasWomenSpace", false),
                        hasWudu = o.optBoolean("hasWudu", true),
                        hasParking = o.optBoolean("hasParking", false),
                        hasWheelchair = o.optBoolean("hasWheelchair", false),
                        jamaatTimes = JamaatTimes(
                            fajr = o.optString("fajr", "৫:৩০"),
                            dhuhr = o.optString("dhuhr", "১:১৫"),
                            asr = o.optString("asr", "৪:১৫"),
                            maghrib = o.optString("maghrib", "৫:২০"),
                            isha = o.optString("isha", "৭:৩০"),
                            jummah = o.optString("jummah", "১:৩০")
                        )
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private val phoneticMap = mapOf(
        "baitul" to "বায়তুল",
        "baytul" to "বায়তুল",
        "mukarram" to "মোকাররম",
        "mokarram" to "মোকাররম",
        "gulshan" to "গুলশান",
        "azad" to "আজাদ",
        "dhanmondi" to "ধানমন্ডি",
        "taqwa" to "তাকওয়া",
        "takwa" to "তাকওয়া",
        "tara" to "তারা",
        "sitara" to "সিতারা",
        "star" to "তারা",
        "armanitola" to "আরমানিটোলা",
        "uttara" to "উত্তরা",
        "sector" to "সেক্টর",
        "paltan" to "পল্টন",
        "dhaka" to "ঢাকা",
        "kakrail" to "কাকরাইল",
        "sobhanbagh" to "সোবহানবাগ",
        "banani" to "বনানী",
        "mirpur" to "মিরপুর",
        "bashundhara" to "বসুন্ধরা",
        "andarkilla" to "আন্দরকিল্লা",
        "chattogram" to "চট্টগ্রাম",
        "chittagong" to "চট্টগ্রাম",
        "shahjalal" to "শাহজালাল",
        "sylhet" to "সিলেট",
        "jame" to "জামে",
        "jami" to "জামে",
        "mosque" to "মসজিদ",
        "masjid" to "মসজিদ"
    )

    fun matchesSearch(mosque: Mosque, rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        val searchable = listOf(
            mosque.nameBn.lowercase(),
            mosque.nameEn.lowercase(),
            mosque.areaBn.lowercase(),
            mosque.areaEn.lowercase(),
            mosque.type.lowercase()
        )
        if (searchable.any { it.contains(q) }) return true

        val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        return tokens.all { token ->
            searchable.any { it.contains(token) } ||
                phoneticMap.any { (enKey, bnVal) ->
                    (token == enKey || (token.length >= 3 && enKey.startsWith(token))) &&
                        searchable.any { it.contains(bnVal) }
                }
        }
    }

    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun formatDistance(distKm: Double, lang: Lang = Lang.BN): String {
        return if (distKm < 1.0) {
            val meters = (distKm * 1000).roundToInt()
            if (lang == Lang.EN) "$meters m" else "${SolarCalculationEngine.toBnNumber(meters)} মিটার"
        } else {
            val formatted = String.format(java.util.Locale.US, "%.1f", distKm)
            if (lang == Lang.EN) "$formatted km" else "${SolarCalculationEngine.toBnNumber(formatted)} কি.মি."
        }
    }

    // Great-Circle Haversine distance calculation in kilometers
    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): String {
        return formatDistance(calculateDistanceKm(lat1, lon1, lat2, lon2), Lang.BN)
    }
}
