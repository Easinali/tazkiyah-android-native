package app.tazkiyah.prayer.data.calculation

import app.tazkiyah.prayer.data.model.*
import java.util.*
import kotlin.math.*

// Both methods use the same Fajr/Isha solar angles (18°/18°, the angle set
// published by the University of Islamic Sciences, Karachi) — that part of
// the calculation does not change. "Islamic Foundation Bangladesh" additionally
// applies the per-district correction-table minutes (District.offset) that
// Bangladesh's government Islamic Foundation publishes in its official prayer
// timetable to match local moon-sighting/committee adjustments; "Karachi"
// applies none of those corrections, giving the plain astronomical result.
enum class PrayerCalcMethod(val id: String) {
    KARACHI("karachi"),
    ISLAMIC_FOUNDATION_BD("ifb");

    companion object {
        fun fromId(id: String?): PrayerCalcMethod = entries.find { it.id == id } ?: ISLAMIC_FOUNDATION_BD
    }
}

object SolarCalculationEngine {

    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBnNumber(number: Any?): String {
        if (number == null) return ""
        val str = number.toString()
        val sb = StringBuilder()
        for (ch in str) {
            if (ch in '0'..'9') {
                sb.append(bnDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnDigits(text: String?): String {
        if (text == null) return ""
        val sb = StringBuilder(text.length)
        for (ch in text) {
            val idx = bnDigits.indexOf(ch)
            if (idx >= 0) sb.append(('0'.code + idx).toChar()) else sb.append(ch)
        }
        return sb.toString()
    }

    fun padZero(num: Int): String {
        return if (num < 10) "0$num" else num.toString()
    }

    fun minutesToTime(minutes: Double, isBangla: Boolean = true): SunTime {
        var m = (minutes.roundToInt()) % 1440
        if (m < 0) m += 1440
        val hours = m / 60
        val mins = m % 60

        val periodBn = when {
            m in 240 until 360 -> "ভোর"
            m in 360 until 705 -> "সকাল"
            m in 705 until 930 -> "দুপুর"
            m in 930 until 1065 -> "বিকাল"
            m in 1065 until 1155 -> "সন্ধ্যা"
            else -> "রাত"
        }

        val periodEn = when {
            m in 240 until 360 -> "Dawn"
            m in 360 until 705 -> "Morning"
            m in 705 until 930 -> "Noon"
            m in 930 until 1065 -> "Afternoon"
            m in 1065 until 1155 -> "Evening"
            else -> "Night"
        }

        val displayHours = if (hours % 12 == 0) 12 else hours % 12
        val timeStr = "$displayHours:${padZero(mins)}"
        val ampm = if (hours >= 12) "PM" else "AM"

        return SunTime(
            rawMinutes = m,
            time12Bn = toBnNumber(timeStr),
            time12En = timeStr,
            fullBn = "$periodBn ${toBnNumber(timeStr)}",
            fullEn = "$timeStr $ampm"
        )
    }

    private const val D2R = Math.PI / 180.0
    private const val R2D = 180.0 / Math.PI

    private fun sinD(deg: Double): Double = sin(deg * D2R)
    private fun cosD(deg: Double): Double = cos(deg * D2R)
    private fun tanD(deg: Double): Double = tan(deg * D2R)
    private fun acosD(rad: Double): Double = acos(rad) * R2D

    fun calculatePrayerTimes(
        calendar: Calendar,
        district: District,
        madhhab: String = "hanafi",
        fajrAngle: Double = 18.0,
        ishaAngle: Double = 18.0,
        method: PrayerCalcMethod = PrayerCalcMethod.ISLAMIC_FOUNDATION_BD
    ): DayPrayerSchedule {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val lat = district.lat
        val lng = district.lng
        val timezone = 6.0 // Bangladesh Standard Time (UTC+6)

        // Day of the year
        val n1 = (275 * month) / 9
        val n2 = (month + 9) / 12
        val n3 = (1 + ((year - 4 * (year / 4) + 2) / 3))
        val d = n1 - (n2 * n3) + day - 30

        val gamma = 2 * Math.PI / 365.0 * (d - 1)
        val eqtime = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma)
                - 0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma))

        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
                0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma)
        val declDeg = decl * R2D

        // Solar noon
        val timeDiff = 4.0 * (lng - (15.0 * timezone))
        val noon = 720.0 - timeDiff - eqtime

        fun hourAngleForAngle(angle: Double, isNegative: Boolean = true): Double {
            val cosHA = (sinD(if (isNegative) -angle else angle) - sinD(lat) * sinD(declDeg)) /
                    (cosD(lat) * cosD(declDeg))
            if (cosHA > 1.0 || cosHA < -1.0) return 0.0
            return acosD(cosHA) * 4.0
        }

        val sunriseHA = hourAngleForAngle(0.833, true)
        val fajrHA = hourAngleForAngle(fajrAngle, true)
        val ishaHA = hourAngleForAngle(ishaAngle, true)

        val asrFactor = if (madhhab == "shafi") 1.0 else 2.0
        val asrAngle = atan(1.0 / (asrFactor + tanD(abs(lat - declDeg)))) * R2D
        val asrHA = hourAngleForAngle(asrAngle, false)

        var fajrMin = noon - fajrHA
        var sunriseMin = noon - sunriseHA
        var dhuhrMin = noon + 4.0
        var asrMin = noon + asrHA
        var maghribMin = noon + sunriseHA + 2.0
        var ishaMin = noon + ishaHA

        if (method == PrayerCalcMethod.ISLAMIC_FOUNDATION_BD && district.isBangladesh && district.offset != 0) {
            val offset = district.offset.toDouble()
            fajrMin += offset
            sunriseMin += offset
            dhuhrMin += offset
            asrMin += offset
            maghribMin += offset
            ishaMin += offset
        }

        val fajrTime = minutesToTime(fajrMin)
        val sunriseTime = minutesToTime(sunriseMin)
        val dhuhrTime = minutesToTime(dhuhrMin)
        val asrTime = minutesToTime(asrMin)
        val maghribTime = minutesToTime(maghribMin)
        val ishaTime = minutesToTime(ishaMin)

        val prayers = listOf(
            Prayer(
                id = "fajr",
                nameBn = "ফজর",
                nameEn = "Fajr",
                rawMinutes = fajrTime.rawMinutes,
                time12Bn = fajrTime.time12Bn,
                time12En = fajrTime.time12En,
                startBn = fajrTime.time12Bn,
                endBn = sunriseTime.time12Bn,
                startEn = fajrTime.time12En,
                endEn = sunriseTime.time12En,
                meaning = "ভোরের সালাত",
                meaningEn = "Dawn Prayer"
            ),
            Prayer(
                id = "dhuhr",
                nameBn = "যোহর",
                nameEn = "Dhuhr",
                rawMinutes = dhuhrTime.rawMinutes,
                time12Bn = dhuhrTime.time12Bn,
                time12En = dhuhrTime.time12En,
                startBn = dhuhrTime.time12Bn,
                endBn = asrTime.time12Bn,
                startEn = dhuhrTime.time12En,
                endEn = asrTime.time12En,
                meaning = "দুপুরের সালাত",
                meaningEn = "Noon Prayer"
            ),
            Prayer(
                id = "asr",
                nameBn = "আসর",
                nameEn = "Asr",
                rawMinutes = asrTime.rawMinutes,
                time12Bn = asrTime.time12Bn,
                time12En = asrTime.time12En,
                startBn = asrTime.time12Bn,
                endBn = maghribTime.time12Bn,
                startEn = asrTime.time12En,
                endEn = maghribTime.time12En,
                meaning = "বিকেলের সালাত",
                meaningEn = "Afternoon Prayer"
            ),
            Prayer(
                id = "maghrib",
                nameBn = "মাগরিব",
                nameEn = "Maghrib",
                rawMinutes = maghribTime.rawMinutes,
                time12Bn = maghribTime.time12Bn,
                time12En = maghribTime.time12En,
                startBn = maghribTime.time12Bn,
                endBn = ishaTime.time12Bn,
                startEn = maghribTime.time12En,
                endEn = ishaTime.time12En,
                meaning = "সন্ধ্যার সালাত",
                meaningEn = "Sunset Prayer"
            ),
            Prayer(
                id = "isha",
                nameBn = "ইশা",
                nameEn = "Isha",
                rawMinutes = ishaTime.rawMinutes,
                time12Bn = ishaTime.time12Bn,
                time12En = ishaTime.time12En,
                startBn = ishaTime.time12Bn,
                endBn = fajrTime.time12Bn,
                startEn = ishaTime.time12En,
                endEn = fajrTime.time12En,
                meaning = "রাতের সালাত",
                meaningEn = "Night Prayer"
            )
        )

        val sahri = minutesToTime(fajrMin - 10.0)
        val ishraq = minutesToTime(sunriseMin + 15.0)
        val chasht = minutesToTime(sunriseMin + 45.0)
        val tahajjud = minutesToTime((maghribMin + 1440.0 + fajrMin) / 2.0)

        val naflPrayers = listOf(
            NaflPrayer(
                id = "tahajjud",
                nameBn = "তাহাজ্জুদ সালাত",
                nameEn = "Tahajjud Prayer",
                startBn = minutesToTime(ishaMin + 120.0).time12Bn,
                endBn = minutesToTime(fajrMin - 15.0).time12Bn,
                startEn = minutesToTime(ishaMin + 120.0).time12En,
                endEn = minutesToTime(fajrMin - 15.0).time12En,
                benefitBn = "নফল সালাতের মধ্যে সর্বোত্তম ও দোয়া কবুলের শ্রেষ্ঠ সময়",
                benefitEn = "Best of all voluntary prayers in the last 3rd of night"
            ),
            NaflPrayer(
                id = "ishraq",
                nameBn = "ইশরাক সালাত",
                nameEn = "Ishraq Prayer",
                startBn = ishraq.time12Bn,
                endBn = minutesToTime(sunriseMin + 75.0).time12Bn,
                startEn = ishraq.time12En,
                endEn = minutesToTime(sunriseMin + 75.0).time12En,
                benefitBn = "সূর্যোদয়ের ১৫-২০ মিনিট পর; পূর্ণ একটি হজ ও ওমরার সওয়াব",
                benefitEn = "15-20 min after sunrise; reward of a complete Hajj & Umrah"
            ),
            NaflPrayer(
                id = "chasht",
                nameBn = "চাশত / সালাতুদ দুহা",
                nameEn = "Chasht / Salatul Duha",
                startBn = chasht.time12Bn,
                endBn = minutesToTime(dhuhrMin - 30.0).time12Bn,
                startEn = chasht.time12En,
                endEn = minutesToTime(dhuhrMin - 30.0).time12En,
                benefitBn = "দিনের মধ্যভাগ; মানবদেহের ৩৬০টি গ্রন্থির সদকা আদায় হয়",
                benefitEn = "Mid-morning; charity on behalf of all 360 joints of body"
            ),
            NaflPrayer(
                id = "awwabin",
                nameBn = "আওয়াবীন সালাত",
                nameEn = "Awwabin Prayer",
                startBn = minutesToTime(maghribMin + 15.0).time12Bn,
                endBn = ishaTime.time12Bn,
                startEn = minutesToTime(maghribMin + 15.0).time12En,
                endEn = ishaTime.time12En,
                benefitBn = "মাগরিবের পর অধিক তওবাকারী ও আল্লাহর অভিমুখীদের সালাত",
                benefitEn = "Right after Maghrib; prayer of the deeply penitent"
            )
        )

        return DayPrayerSchedule(
            prayers = prayers,
            sunrise = sunriseTime,
            sunset = maghribTime,
            sahri = sahri,
            ishraq = ishraq,
            chasht = chasht,
            tahajjud = tahajjud,
            naflPrayers = naflPrayers
        )
    }

    fun getNextPrayer(prayers: List<Prayer>, currentTime: Calendar = Calendar.getInstance()): NextPrayerInfo {
        val currentMinutes = currentTime.get(Calendar.HOUR_OF_DAY) * 60 +
                currentTime.get(Calendar.MINUTE) +
                currentTime.get(Calendar.SECOND) / 60.0

        for (i in prayers.indices) {
            val p = prayers[i]
            if (p.rawMinutes > currentMinutes) {
                val diffMinutes = p.rawMinutes - currentMinutes
                val hours = (diffMinutes / 60).toInt()
                val mins = (diffMinutes % 60).toInt()
                val secs = ((diffMinutes * 60) % 60).toInt()

                val active = if (i > 0) prayers[i - 1] else prayers.last()
                val waqtSpan = if (p.rawMinutes > active.rawMinutes) (p.rawMinutes - active.rawMinutes) else (p.rawMinutes + 1440 - active.rawMinutes)
                val elapsed = waqtSpan - diffMinutes
                val progress = (elapsed / waqtSpan).toFloat().coerceIn(0f, 1f)

                return NextPrayerInfo(
                    nextPrayer = p,
                    currentActivePrayer = active,
                    remainingHours = hours,
                    remainingMinutes = mins,
                    remainingSeconds = secs,
                    progressFraction = progress,
                    countdownStrBn = "${toBnNumber(padZero(hours))} : ${toBnNumber(padZero(mins))} : ${toBnNumber(padZero(secs))}",
                    countdownStrEn = "${padZero(hours)} : ${padZero(mins)} : ${padZero(secs)}"
                )
            }
        }

        // After Isha: next is Fajr tomorrow
        val firstPrayer = prayers[0]
        val diffMinutes = (1440.0 - currentMinutes) + firstPrayer.rawMinutes
        val hours = (diffMinutes / 60).toInt()
        val mins = (diffMinutes % 60).toInt()
        val secs = ((diffMinutes * 60) % 60).toInt()

        val active = prayers.last()
        val waqtSpan = (firstPrayer.rawMinutes + 1440 - active.rawMinutes)
        val elapsed = waqtSpan - diffMinutes
        val progress = (elapsed / waqtSpan).toFloat().coerceIn(0f, 1f)

        return NextPrayerInfo(
            nextPrayer = firstPrayer,
            currentActivePrayer = active,
            remainingHours = hours,
            remainingMinutes = mins,
            remainingSeconds = secs,
            progressFraction = progress,
            countdownStrBn = "${toBnNumber(padZero(hours))} : ${toBnNumber(padZero(mins))} : ${toBnNumber(padZero(secs))}",
            countdownStrEn = "${padZero(hours)} : ${padZero(mins)} : ${padZero(secs)}"
        )
    }

    fun getIslamicAndBanglaDate(date: Calendar = Calendar.getInstance(), hijriOffset: Int = 0): IslamicDateInfo {
        val hijriMonthsBn = arrayOf(
            "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি", "জমাদিউল আউয়াল",
            "জমাদিউস সানি", "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ্জ"
        )
        val hijriMonthsEn = arrayOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Awwal",
            "Jumada al-Thani", "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )

        val banglaMonths = arrayOf(
            "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
            "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
        )
        val banglaMonthsEn = arrayOf(
            "Boishakh", "Jaishtha", "Asharh", "Shrabon", "Bhadro", "Ashwin",
            "Kartik", "Agrahayan", "Poush", "Magh", "Falgun", "Chaitra"
        )

        val weekdaysBn = arrayOf("রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার")
        val weekdaysEn = arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

        val englishMonthsBn = arrayOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val englishMonthsEn = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        // Hijri Approximation
        val timeMs = date.timeInMillis
        val julian = (timeMs / 86400000.0) + 2440587.5 + hijriOffset
        val islamicEpoch = 1948439.5
        val daysSinceEpoch = julian - islamicEpoch
        val hijriYear = ((30 * daysSinceEpoch + 10646) / 10631).toInt()
        val monthApprox = min(12, ceil((daysSinceEpoch - (29 + floor((hijriYear - 1) * 354.366))) / 29.5).toInt())
        val hijriMonthIdx = max(0, min(11, monthApprox - 1))
        val hijriDay = max(1, min(30, (daysSinceEpoch - (29 + floor((hijriYear - 1) * 354.366)) - (hijriMonthIdx * 29.5)).toInt() + 1))

        val hijriStr = "${toBnNumber(hijriDay)} ${hijriMonthsBn[hijriMonthIdx]} ${toBnNumber(hijriYear)} হিজরি"
        val hijriStrEn = "$hijriDay ${hijriMonthsEn[hijriMonthIdx]} $hijriYear AH"

        // Bangla Solar Calendar
        val y = date.get(Calendar.YEAR)
        val m = date.get(Calendar.MONTH)
        val d = date.get(Calendar.DAY_OF_MONTH)

        val isLeapYear = (y % 4 == 0 && y % 100 != 0) || (y % 400 == 0)
        var banglaYear = y - 593
        if (m < 3 || (m == 3 && d < 14)) {
            banglaYear -= 1
        }

        val startOfYear = Calendar.getInstance().apply { set(y, 3, 14, 0, 0, 0) }
        var diffDays = ((date.timeInMillis - startOfYear.timeInMillis) / 86400000L).toInt()
        if (diffDays < 0) {
            val prevStart = Calendar.getInstance().apply { set(y - 1, 3, 14, 0, 0, 0) }
            diffDays = ((date.timeInMillis - prevStart.timeInMillis) / 86400000L).toInt()
        }

        val monthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, if (isLeapYear) 30 else 29, 30)
        var banglaMonthIndex = 0
        var banglaDay = 1
        var accumulated = 0
        for (i in 0 until 12) {
            if (diffDays < accumulated + monthLengths[i]) {
                banglaMonthIndex = i
                banglaDay = diffDays - accumulated + 1
                break
            }
            accumulated += monthLengths[i]
        }

        val banglaStr = "${toBnNumber(banglaDay)} ${banglaMonths[banglaMonthIndex]} ${toBnNumber(banglaYear)} বঙ্গাব্দ"
        val banglaStrEn = "$banglaDay ${banglaMonthsEn[banglaMonthIndex]} $banglaYear BS"

        val weekdayIdx = date.get(Calendar.DAY_OF_WEEK) - 1
        val englishDateStrBn = "${weekdaysBn[weekdayIdx]}, ${toBnNumber(d)} ${englishMonthsBn[m]} ${toBnNumber(y)}"
        val englishDateStrEn = "${weekdaysEn[weekdayIdx]}, $d ${englishMonthsEn[m]} $y"

        return IslamicDateInfo(
            bangla = banglaStr,
            banglaEn = banglaStrEn,
            hijri = hijriStr,
            hijriEn = hijriStrEn,
            englishDateBn = englishDateStrBn,
            englishDateEn = englishDateStrEn,
            weekdayBn = weekdaysBn[weekdayIdx],
            weekdayEn = weekdaysEn[weekdayIdx]
        )
    }

    // Tabular Islamic calendar <-> Julian Day conversion (Kuwaiti algorithm)
    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day.toLong() + (153 * m + 2) / 5 + 365L * y + y / 4 - y / 100 + y / 400 - 32045
    }

    private fun julianDayToHijri(jd: Long): Triple<Int, Int, Int> {
        var l = jd - 1948440L + 10632L
        val n = (l - 1L) / 10631L
        l = l - 10631L * n + 354L
        val j = ((10985L - l) / 5316L) * ((50L * l) / 17719L) + (l / 5670L) * ((43L * l) / 15238L)
        l = l - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        val month = ((24L * l) / 709L).toInt()
        val day = (l - (709L * month) / 24L).toInt()
        val year = (30L * n + j - 30L).toInt()
        return Triple(year, month, day)
    }

    private fun hijriToJulianDay(year: Int, month: Int, day: Int): Long {
        return ((11L * year + 3L) / 30L) +
            354L * year +
            30L * month -
            ((month - 1L) / 2L) +
            day + 1948440L - 385L
    }

    private fun julianDayToGregorian(jd: Long): Triple<Int, Int, Int> {
        val l = jd + 68569L
        val n = (4L * l) / 146097L
        val l2 = l - (146097L * n + 3L) / 4L
        val i = (4000L * (l2 + 1L)) / 1461001L
        val l3 = l2 - (1461L * i) / 4L + 31L
        val j = (80L * l3) / 2447L
        val day = (l3 - (2447L * j) / 80L).toInt()
        val l4 = j / 11L
        val month = (j + 2L - 12L * l4).toInt()
        val year = (100L * (n - 49L) + i + l4).toInt()
        return Triple(year, month, day)
    }

    fun getRamadanCountdown(
        now: Calendar = Calendar.getInstance(),
        hijriOffset: Int = 0
    ): RamadanCountdownInfo {
        val todayJd = gregorianToJulianDay(
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH) + 1,
            now.get(Calendar.DAY_OF_MONTH)
        ) + hijriOffset

        val (hYear, hMonth, hDay) = julianDayToHijri(todayJd)

        val englishMonthsBn = arrayOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val englishMonthsEn = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )

        // Real elapsed-time countdown (not just "hours left in today"): find the
        // Gregorian midnight of the target Hijri date, then split the exact
        // millisecond gap to "now" into days/hours/minutes/seconds so the UI
        // can tick a true D:H:M:S clock instead of resetting hours/minutes
        // every midnight regardless of how many days remain.
        fun millisUntil(targetJd: Long): Long {
            val (gY, gM, gD) = julianDayToGregorian(targetJd)
            val target = (now.clone() as Calendar).apply {
                set(Calendar.YEAR, gY)
                set(Calendar.MONTH, gM - 1)
                set(Calendar.DAY_OF_MONTH, gD)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return (target.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
        }

        fun splitMillis(totalMs: Long): Triple<Int, Int, Int> {
            val totalSec = totalMs / 1000L
            val h = ((totalSec % 86400L) / 3600L).toInt()
            val m = ((totalSec % 3600L) / 60L).toInt()
            val s = (totalSec % 60L).toInt()
            return Triple(h, m, s)
        }

        if (hMonth == 9) {
            val (gY, gM, gD) = julianDayToGregorian(hijriToJulianDay(hYear, 9, 1))
            val dateBn = "${toBnNumber(gD)} ${englishMonthsBn[(gM - 1).coerceIn(0, 11)]} ${toBnNumber(gY)}"
            val dateEn = "$gD ${englishMonthsEn[(gM - 1).coerceIn(0, 11)]} $gY"

            // Currently in Ramadan: count down to Shawwal 1 (Eid-ul-Fitr).
            val shawwalJd = hijriToJulianDay(hYear, 10, 1)
            val msLeft = millisUntil(shawwalJd)
            val daysLeft = (msLeft / 86400000L).toInt()
            val (hoursLeft, minsLeft, secsLeft) = splitMillis(msLeft)

            return RamadanCountdownInfo(
                isRamadanNow = true,
                currentRamadanDay = hDay,
                daysRemaining = daysLeft,
                hoursRemaining = hoursLeft,
                minutesRemaining = minsLeft,
                secondsRemaining = secsLeft,
                targetHijriYear = hYear,
                expectedDateBn = dateBn,
                expectedDateEn = dateEn
            )
        }

        val targetYear = if (hMonth < 9) hYear else hYear + 1
        val ramadanStartJd = hijriToJulianDay(targetYear, 9, 1)
        val (gY, gM, gD) = julianDayToGregorian(ramadanStartJd)
        val dateBn = "${toBnNumber(gD)} ${englishMonthsBn[(gM - 1).coerceIn(0, 11)]} ${toBnNumber(gY)}"
        val dateEn = "$gD ${englishMonthsEn[(gM - 1).coerceIn(0, 11)]} $gY"

        val msLeft = millisUntil(ramadanStartJd)
        val daysLeft = (msLeft / 86400000L).toInt()
        val (hoursLeft, minsLeft, secsLeft) = splitMillis(msLeft)

        return RamadanCountdownInfo(
            isRamadanNow = false,
            currentRamadanDay = 0,
            daysRemaining = daysLeft,
            hoursRemaining = hoursLeft,
            minutesRemaining = minsLeft,
            secondsRemaining = secsLeft,
            targetHijriYear = targetYear,
            expectedDateBn = dateBn,
            expectedDateEn = dateEn
        )
    }
}
