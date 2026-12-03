package app.tazkiyah.prayer.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.R
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.ui.components.*
import app.tazkiyah.prayer.ui.theme.AppThemeMode
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.uiFont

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
    onNotificationsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val colors = LocalAppColors.current
    val font = uiFont(language)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        // 1. Top App Header (Logo + App Name + Theme Cycler + Language Toggle; Calendar is on TopMiniCard per Salah_Timer)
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
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = L10n.tr(language, "তাযকিয়াহ", "Tazkiyah"),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Column {
                    Text(
                        text = L10n.tr(language, "তাযকিয়াহ", "Tazkiyah"),
                        color = colors.text,
                        fontFamily = font,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = L10n.tr(language, "সালাত, কুরআন ও হাদিস", "Salah, Quran & Hadith"),
                        color = colors.textSecondary,
                        fontFamily = font,
                        fontSize = 11.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // Quick Theme Cycler Button (Light -> Dark -> Night-Red)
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
                        contentDescription = L10n.tr(language, "থিম পরিবর্তন", "Switch Theme"),
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Language selector (BN, EN, HI, UR, FA)
                var showLangMenu by remember { mutableStateOf(false) }
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.primaryLight)
                            .border(1.dp, colors.primary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .clickable { showLangMenu = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = L10n.tr(language, "ভাষা", "Language"),
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${language.flag} ${language.shortBadge}",
                            color = colors.primary,
                            fontFamily = font,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    DropdownMenu(
                        expanded = showLangMenu,
                        onDismissRequest = { showLangMenu = false },
                        containerColor = colors.surface
                    ) {
                        Lang.entries.forEach { langOption ->
                            val isSelected = langOption == language
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${langOption.flag}  ${langOption.nativeName}",
                                        color = if (isSelected) colors.primary else colors.text,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                },
                                trailingIcon = {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                },
                                onClick = {
                                    showLangMenu = false
                                    onLanguageChange(langOption)
                                }
                            )
                        }
                    }
                }

                // Notification Bell Button (Daily Ayah, Hadith & Prayer Adhan alerts)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.border, CircleShape)
                        .clickable { onNotificationsClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = L10n.tr(language, "নোটিফিকেশন", "Notifications"),
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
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
            // A. Top Mini Card (Calendar icon + Dates on left -> opens Monthly Calendar; District on right)
            item {
                TopMiniCard(
                    dateInfo = state.dateInfo,
                    district = state.district,
                    onDistrictClick = onDistrictClick,
                    onCalendarClick = onCalendarClick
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
                        text = L10n.tr(language, "আজকের ৫ ওয়াক্ত সালাত", "Today's 5 Daily Prayers"),
                        color = colors.text,
                        fontFamily = font,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    val distName = if (language == Lang.BN) state.district.nameBn else state.district.nameEn
                    Text(
                        text = L10n.tr(
                            language,
                            "$distName সময়ানুযায়ী নির্ভুল ওয়াক্ত",
                            "Accurate prayer times for $distName"
                        ),
                        color = colors.textSecondary,
                        fontFamily = font,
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

            // I. Ramadan Countdown Card
            item {
                RamadanCountdownCard(
                    ramadanInfo = state.ramadanCountdown,
                    schedule = state.schedule
                )
            }
        }
    }
}
