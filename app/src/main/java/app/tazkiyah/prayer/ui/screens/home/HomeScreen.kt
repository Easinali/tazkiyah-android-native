package app.tazkiyah.prayer.ui.screens.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.ui.components.*
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.AppThemeMode
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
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
                    Text(
                        text = "ت",
                        color = Color.White,
                        fontFamily = Amiri,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(
                        text = "তাযকিয়াহ",
                        color = colors.text,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "সালাত, কুরআন ও হাদিস",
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
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = "Monthly Calendar",
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp)
                    )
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

            // D. Date Navigation Pager
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.navigateDate(-1) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "Prev Day",
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "আগের দিন",
                            color = colors.primary,
                            fontFamily = HindSiliguri,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = state.dateInfo.englishDateBn,
                        color = colors.text,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.navigateDate(1) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "পরের দিন",
                            color = colors.primary,
                            fontFamily = HindSiliguri,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Next Day",
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // E. Section Title: 5 Daily Prayers
            item {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = "আজকের ৫ ওয়াক্ত সালাত",
                        color = colors.text,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "${state.district.nameBn} সময়ানুযায়ী নির্ভুল ওয়াক্ত",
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
