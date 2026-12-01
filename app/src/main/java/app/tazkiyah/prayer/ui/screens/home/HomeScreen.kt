package app.tazkiyah.prayer.ui.screens.home

import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Language
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.R
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.ui.components.*
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.AppThemeMode
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    language: Lang,
    onLanguageChange: (Lang) -> Unit,
    onDistrictClick: () -> Unit,
    onQiblaClick: () -> Unit,
    onMosqueClick: () -> Unit,
    onTasbihClick: () -> Unit,
    onMenuClick: () -> Unit = {},
    onCalendarClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val colors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        // 1. Top App Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onMenuClick() }
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column {
                    Text(
                        text = L10n.tr(language, "তাযকিয়াহ", "Tazkiyah"),
                        color = colors.text,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = L10n.tr(language, "সালাত, কুরআন ও হাদিস", "Prayer, Quran & Hadith"),
                        color = colors.textSecondary,
                        fontFamily = HindSiliguri,
                        fontSize = 11.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // Calendar button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, CircleShape)
                        .clickable { onCalendarClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarToday,
                            contentDescription = "Monthly Calendar",
                            tint = colors.primary,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = state.now.get(Calendar.DAY_OF_MONTH).toString(),
                            color = colors.primary,
                            fontFamily = HindSiliguri,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                // Quick Theme Cycler Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, CircleShape)
                        .clickable { viewModel.cycleTheme() },
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (state.themeMode) {
                        AppThemeMode.LIGHT -> Icons.Filled.LightMode
                        AppThemeMode.DARK -> Icons.Filled.DarkMode
                        AppThemeMode.NIGHT_RED -> Icons.Filled.LocalFireDepartment
                    }
                    val iconColor = when (state.themeMode) {
                        AppThemeMode.LIGHT -> Color(0xFFD97706)
                        AppThemeMode.DARK -> Color(0xFFF59E0B)
                        AppThemeMode.NIGHT_RED -> Color(0xFFDC2626)
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = "Theme",
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Language toggle (Bengali / English)
                val nextLang = if (language == Lang.BN) Lang.EN else Lang.BN
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .clickable { onLanguageChange(nextLang) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = "Language",
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (language == Lang.BN) "বাংলা" else "EN",
                        color = colors.primary,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // 2. Main Scrollable Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // A. Top Mini Card (Dates & District)
            item {
                TopMiniCard(
                    dateInfo = state.dateInfo,
                    district = state.district,
                    onDistrictClick = onDistrictClick
                )
            }

            // B. Hero Card (Circular Dial & Current/Next Waqt Shapes)
            item {
                HeroCard(nextPrayerInfo = state.nextPrayerInfo)
            }

            // C. Quick Actions Row (Qibla, Mosque, Tasbih)
            item {
                QuickActionsRow(
                    onQiblaClick = onQiblaClick,
                    onMosqueClick = onMosqueClick,
                    onTasbihClick = onTasbihClick
                )
            }

            // E. Section Title: 5 Daily Prayers
            item {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = L10n.tr(language, "আজকের ৫ ওয়াক্ত সালাত", "Today's 5 Prayer Times"),
                        color = colors.text,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = L10n.tr(language, "${state.district.nameBn} সময়ানুযায়ী নির্ভুল ওয়াক্ত", "${state.district.nameEn} accurate prayer times"),
                        color = colors.textSecondary,
                        fontFamily = HindSiliguri,
                        fontSize = 11.sp
                    )
                }
            }

            // F. 5 Waqt Prayer Cards
            items(state.schedule.prayers.size) { index ->
                val prayer = state.schedule.prayers[index]
                val isActive = prayer.id == state.nextPrayerInfo?.currentActivePrayer?.id
                WaqtCard(
                    prayer = prayer,
                    isActive = isActive
                )
            }

            // G. Sunrise & Sunset + Nafl Prayers
            item {
                SunNaflSection(schedule = state.schedule)
            }

            // H. Daily Inspiration (Ayah & Hadith)
            item {
                DailyInspirationCard(inspiration = state.inspiration)
            }
        }
    }
}
