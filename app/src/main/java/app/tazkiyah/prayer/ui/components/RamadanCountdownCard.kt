package app.tazkiyah.prayer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.DayPrayerSchedule
import app.tazkiyah.prayer.data.model.RamadanCountdownInfo
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont

@Composable
fun RamadanCountdownCard(
    ramadanInfo: RamadanCountdownInfo,
    schedule: DayPrayerSchedule,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)

    val fmtNum = { n: Int ->
        val padded = if (n < 10) "0$n" else "$n"
        if (lang == Lang.BN) SolarCalculationEngine.toBnNumber(padded) else padded
    }

    val hijriYearStr = if (lang == Lang.BN) {
        "${SolarCalculationEngine.toBnNumber(ramadanInfo.targetHijriYear)} হিজরি"
    } else {
        "${ramadanInfo.targetHijriYear} AH"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.primary)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.NightsStay, contentDescription = null, tint = Color(0xFFFDE68A), modifier = Modifier.size(18.dp))
                }
                Column {
                    Text(
                        text = L10n.tr(lang, "মাহে রমযান কাউন্টডাউন", "Ramadan Countdown"),
                        color = Color.White,
                        fontFamily = font,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (ramadanInfo.isRamadanNow) {
                            L10n.tr(
                                lang,
                                "পবিত্র রমযান মাসের ${SolarCalculationEngine.toBnNumber(ramadanInfo.currentRamadanDay)} তম দিন চলছে",
                                "Day ${ramadanInfo.currentRamadanDay} of Blessed Ramadan"
                            )
                        } else {
                            L10n.tr(
                                lang,
                                "সম্ভাব্য শুরু: ${ramadanInfo.expectedDateBn} (চাঁদ দেখার সাপেক্ষে)",
                                "Expected: ${ramadanInfo.expectedDateEn} (Moon-sighting dependent)"
                            )
                        },
                        color = Color.White.copy(alpha = 0.85f),
                        fontFamily = font,
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = hijriYearStr,
                    color = Color(0xFFFDE68A),
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CountdownBox(
                value = fmtNum(ramadanInfo.daysRemaining),
                label = L10n.tr(lang, "দিন", "Days"),
                font = font,
                modifier = Modifier.weight(1f)
            )
            CountdownBox(
                value = fmtNum(ramadanInfo.hoursRemaining),
                label = L10n.tr(lang, "ঘণ্টা", "Hrs"),
                font = font,
                modifier = Modifier.weight(1f)
            )
            CountdownBox(
                value = fmtNum(ramadanInfo.minutesRemaining),
                label = L10n.tr(lang, "মিনিট", "Mins"),
                font = font,
                modifier = Modifier.weight(1f)
            )
            CountdownBox(
                value = fmtNum(ramadanInfo.secondsRemaining),
                label = L10n.tr(lang, "সেকেন্ড", "Secs"),
                font = font,
                modifier = Modifier.weight(1f)
            )
        }

        val sahri = if (lang == Lang.BN) schedule.sahri.time12Bn else schedule.sahri.time12En
        val iftar = if (lang == Lang.BN) schedule.sunset.time12Bn else schedule.sunset.time12En
        Text(
            text = "${L10n.tr(lang, "আজকের সাহরি শেষ:", "Today's Suhoor Ends:")} $sahri • ${L10n.tr(lang, "ইফতার:", "Iftar:")} $iftar",
            color = Color.White.copy(alpha = 0.9f),
            fontFamily = font,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CountdownBox(
    value: String,
    label: String,
    font: androidx.compose.ui.text.font.FontFamily,
    modifier: Modifier = Modifier
) {
    // Four boxes (days/hours/minutes/seconds) need a bit less padding and a
    // smaller type size than the old three-box row so labels like "সেকেন্ড"
    // still fit on one line on narrow screens.
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(horizontal = 2.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = Color.White,
            fontFamily = font,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            maxLines = 1
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.85f),
            fontFamily = font,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}
