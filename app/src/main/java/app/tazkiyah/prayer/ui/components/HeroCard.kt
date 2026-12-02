package app.tazkiyah.prayer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Brightness5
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
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.NextPrayerInfo
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont

@Composable
fun HeroCard(
    nextPrayerInfo: NextPrayerInfo?,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val current = nextPrayerInfo?.currentActivePrayer
    val next = nextPrayerInfo?.nextPrayer

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.primary)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularCountdownDial(
                nextPrayerInfo = nextPrayerInfo,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Brightness5,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = L10n.tr(lang, "চলমান ওয়াক্ত", "Current Waqt"),
                            color = Color.White.copy(alpha = 0.8f),
                            fontFamily = font,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    val curName = if (lang == Lang.EN) current?.nameEn ?: "Dhuhr" else current?.nameBn ?: "যোহর"
                    val curTime = if (lang == Lang.EN) current?.time12En ?: "" else current?.time12Bn ?: ""
                    Text(
                        text = "$curName $curTime",
                        color = Color.White,
                        fontFamily = font,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = L10n.tr(lang, "পরবর্তী ওয়াক্ত", "Next Waqt"),
                            color = Color(0xFFFDE68A),
                            fontFamily = font,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    val nxtName = if (lang == Lang.EN) next?.nameEn ?: "Asr" else next?.nameBn ?: "আসর"
                    val nxtTime = if (lang == Lang.EN) next?.startEn ?: "" else next?.startBn ?: ""
                    Text(
                        text = "$nxtName $nxtTime",
                        color = Color.White,
                        fontFamily = font,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
