package app.tazkiyah.prayer.data.model

data class Prayer(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val rawMinutes: Int,
    val time12Bn: String,
    val time12En: String,
    val startBn: String,
    val endBn: String,
    val startEn: String = startBn,
    val endEn: String = endBn,
    val meaning: String,
    val meaningEn: String
)

data class SunTime(
    val rawMinutes: Int,
    val time12Bn: String,
    val time12En: String,
    val fullBn: String,
    val fullEn: String
)

data class NaflPrayer(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val startBn: String,
    val endBn: String,
    val startEn: String = startBn,
    val endEn: String = endBn,
    val benefitBn: String,
    val benefitEn: String
)

data class NextPrayerInfo(
    val nextPrayer: Prayer,
    val currentActivePrayer: Prayer,
    val remainingHours: Int,
    val remainingMinutes: Int,
    val remainingSeconds: Int,
    val progressFraction: Float,
    val countdownStrBn: String,
    val countdownStrEn: String = countdownStrBn
)

data class IslamicDateInfo(
    val bangla: String,
    val banglaEn: String,
    val hijri: String,
    val hijriEn: String,
    val englishDateBn: String,
    val englishDateEn: String,
    val weekdayBn: String,
    val weekdayEn: String
)

data class DayPrayerSchedule(
    val prayers: List<Prayer>,
    val sunrise: SunTime,
    val sunset: SunTime,
    val sahri: SunTime,
    val ishraq: SunTime,
    val chasht: SunTime,
    val tahajjud: SunTime,
    val naflPrayers: List<NaflPrayer>
)

data class RamadanCountdownInfo(
    val isRamadanNow: Boolean,
    val currentRamadanDay: Int,
    val daysRemaining: Int,
    val hoursRemaining: Int,
    val minutesRemaining: Int,
    val secondsRemaining: Int = 0,
    val targetHijriYear: Int,
    val expectedDateBn: String,
    val expectedDateEn: String
)
