package app.tazkiyah.prayer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.DayPrayerSchedule
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont

@Composable
fun SunNaflSection(
    schedule: DayPrayerSchedule,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Text(
                text = L10n.tr(lang, "সূর্যোদয়, সূর্যাস্ত ও রোজা ওয়াক্ত", "Sunrise, Sunset & Fasting Times"),
                color = colors.text,
                fontFamily = font,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SunItem(
                    label = L10n.tr(lang, "সাহরির শেষ", "Suhoor Ends"),
                    time = if (lang == Lang.BN) schedule.sahri.time12Bn else schedule.sahri.time12En,
                    icon = Icons.Filled.NightsStay,
                    iconColor = colors.primary
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(colors.border)
                )
                SunItem(
                    label = L10n.tr(lang, "সূর্যোদয়", "Sunrise"),
                    time = if (lang == Lang.BN) schedule.sunrise.time12Bn else schedule.sunrise.time12En,
                    icon = Icons.Filled.Brightness5,
                    iconColor = Color(0xFFD97706)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(colors.border)
                )
                SunItem(
                    label = L10n.tr(lang, "সূর্যাস্ত / ইফতার", "Sunset / Iftar"),
                    time = if (lang == Lang.BN) schedule.sunset.time12Bn else schedule.sunset.time12En,
                    icon = Icons.Filled.Brightness6,
                    iconColor = Color(0xFFE11D48)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Text(
                text = L10n.tr(lang, "নফল সালাতের সময়সূচী", "Nafl Prayer Schedule"),
                color = colors.text,
                fontFamily = font,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            schedule.naflPrayers.forEachIndexed { index, nafl ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == Lang.BN) nafl.nameBn else nafl.nameEn,
                            color = colors.text,
                            fontFamily = font,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        val startStr = if (lang == Lang.BN) nafl.startBn else nafl.startEn
                        val endStr = if (lang == Lang.BN) nafl.endBn else nafl.endEn
                        Text(
                            text = "$startStr - $endStr",
                            color = colors.primary,
                            fontFamily = font,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (lang == Lang.BN) nafl.benefitBn else nafl.benefitEn,
                        color = colors.textSecondary,
                        fontFamily = font,
                        fontSize = 11.sp
                    )
                }
                if (index < schedule.naflPrayers.size - 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.border.copy(alpha = 0.6f))
                    )
                }
            }
        }
    }
}

@Composable
private fun SunItem(
    label: String,
    time: String,
    icon: ImageVector,
    iconColor: Color
) {
    val colors = LocalAppColors.current
    val font = uiFont(LocalAppLanguage.current)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = colors.textSecondary,
            fontFamily = font,
            fontSize = 11.sp
        )
        Text(
            text = time,
            color = colors.text,
            fontFamily = font,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}
