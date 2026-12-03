package app.tazkiyah.prayer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.District
import app.tazkiyah.prayer.data.model.IslamicDateInfo
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont

@Composable
fun TopMiniCard(
    dateInfo: IslamicDateInfo,
    district: District,
    onDistrictClick: () -> Unit,
    onCalendarClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left date + calendar action (matches Salah_Timer Top Mini Card)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onCalendarClick)
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.primaryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarToday,
                    contentDescription = L10n.tr(lang, "মাসিক ক্যালেন্ডার", "Monthly Calendar"),
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Text(
                    text = if (lang == Lang.EN) dateInfo.englishDateEn else dateInfo.englishDateBn,
                    color = colors.text,
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = if (lang == Lang.EN) dateInfo.banglaEn else dateInfo.bangla,
                    color = colors.textSecondary,
                    fontFamily = font,
                    fontSize = 11.sp
                )
                Text(
                    text = if (lang == Lang.EN) dateInfo.hijriEn else dateInfo.hijri,
                    color = colors.primary,
                    fontFamily = font,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right District Location Pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface2)
                .clickable(onClick = onDistrictClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = L10n.tr(lang, "লোকেশন", "Location"),
                tint = colors.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (lang == Lang.EN) district.nameEn else district.nameBn,
                color = colors.text,
                fontFamily = font,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        }
    }
}
