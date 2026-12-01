package app.tazkiyah.prayer.ui.components

import androidx.compose.ui.draw.clip
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.ui.theme.AppThemeMode
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors

@Composable
fun SettingsModal(
    currentTheme: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit,
    currentLanguage: Lang,
    onLanguageChange: (Lang) -> Unit,
    onDismiss: () -> Unit
) {
    val appColors = LocalAppColors.current
    val context = LocalContext.current

    var selectedTheme by remember { mutableStateOf(currentTheme) }
    var selectedMadhhab by remember { mutableStateOf("হানাফী (Hanafi)") }
    var quranFontSize by remember { mutableFloatStateOf(24f) }
    var hijriOffset by remember { mutableIntStateOf(0) }
    var selectedLang by remember { mutableStateOf(currentLanguage) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(appColors.surface)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = appColors.text)
            }
            Text(
                "সেটিংস (Settings)",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = HindSiliguri,
                color = appColors.text
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Theme Selection Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = appColors.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("অ্যাপ থিম", fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.text)
                    }

                    ThemeOptionRow(
                        title = "লাইট থিম (স্বাভাবিক)",
                        isSelected = selectedTheme == AppThemeMode.LIGHT,
                        icon = Icons.Filled.LightMode,
                        onClick = {
                            selectedTheme = AppThemeMode.LIGHT
                            onThemeChange(AppThemeMode.LIGHT)
                        },
                        appColors = appColors
                    )

                    ThemeOptionRow(
                        title = "ডার্ক থিম (রাতকালীন)",
                        isSelected = selectedTheme == AppThemeMode.DARK,
                        icon = Icons.Filled.DarkMode,
                        onClick = {
                            selectedTheme = AppThemeMode.DARK
                            onThemeChange(AppThemeMode.DARK)
                        },
                        appColors = appColors
                    )

                    ThemeOptionRow(
                        title = "নাইট-রেড থিম (চোখের আরাম)",
                        isSelected = selectedTheme == AppThemeMode.NIGHT_RED,
                        icon = Icons.Filled.LocalFireDepartment,
                        onClick = {
                            selectedTheme = AppThemeMode.NIGHT_RED
                            onThemeChange(AppThemeMode.NIGHT_RED)
                        },
                        appColors = appColors
                    )
                }
            }

            // 2. Language Selection Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = appColors.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("অ্যাপ ভাষা", fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.text)
                    }

                    ThemeOptionRow(
                        title = "বাংলা",
                        isSelected = selectedLang == Lang.BN,
                        icon = Icons.Filled.MenuBook,
                        onClick = {
                            selectedLang = Lang.BN
                            onLanguageChange(Lang.BN)
                        },
                        appColors = appColors
                    )

                    ThemeOptionRow(
                        title = "English",
                        isSelected = selectedLang == Lang.EN,
                        icon = Icons.Filled.Language,
                        onClick = {
                            selectedLang = Lang.EN
                            onLanguageChange(Lang.EN)
                        },
                        appColors = appColors
                    )
                }
            }

            // 3. Fiqh & Madhhab
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("মাযহাব ও হিসাব পদ্ধতি", fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.text)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMadhhab = if (selectedMadhhab.contains("Hanafi")) "শাফেয়ী / সাধারণ (Standard)" else "হানাফী (Hanafi)" }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("আসরের ওয়াক্তের মাযহাব:", fontSize = 13.sp, fontFamily = HindSiliguri, color = appColors.textSecondary)
                        Text(selectedMadhhab, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.primary)
                    }
                    Text("হিসাব পদ্ধতি: করাচি / ইসলামিক ফাউন্ডেশন বাংলাদেশ", fontSize = 12.sp, fontFamily = HindSiliguri, color = appColors.textSecondary)
                }
            }

            // 3. Quran Font Size Slider
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("কুরআন ও হাদিসের ফন্ট সাইজ", fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.text)
                        Text("${quranFontSize.toInt()} sp", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = appColors.primary)
                    }
                    Slider(
                        value = quranFontSize,
                        onValueChange = { quranFontSize = it },
                        valueRange = 18f..36f,
                        colors = SliderDefaults.colors(thumbColor = appColors.primary, activeTrackColor = appColors.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 4. Hijri Calendar Adjustment
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("হিজরি তারিখ সমন্বয়:", fontSize = 14.sp, fontFamily = HindSiliguri, color = appColors.text)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (hijriOffset > -2) hijriOffset-- }) {
                                Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = appColors.primary)
                            }
                            Text(
                                if (hijriOffset > 0) "+$hijriOffset দিন" else if (hijriOffset < 0) "$hijriOffset দিন" else "০ দিন",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = HindSiliguri,
                                color = appColors.primary
                            )
                            IconButton(onClick = { if (hijriOffset < 2) hijriOffset++ }) {
                                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = appColors.primary)
                            }
                        }
                    }
                }
            }

            // 5. Test Notification
            Button(
                onClick = {
                    Toast.makeText(context, "টেস্ট নোটিফিকেশন অ্যালার্ট সফল হয়েছে", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("টেস্ট নোটিফিকেশন পাঠান", fontFamily = HindSiliguri, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ThemeOptionRow(
    title: String,
    isSelected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    appColors: app.tazkiyah.prayer.ui.theme.CustomColors
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) appColors.primary.copy(alpha = 0.12f) else appColors.surface2)
            .border(1.dp, if (isSelected) appColors.primary else appColors.border, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (isSelected) appColors.primary else appColors.textSecondary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(title, fontSize = 13.sp, fontFamily = HindSiliguri, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) appColors.primary else appColors.text)
        }
        if (isSelected) {
            Icon(Icons.Filled.Check, contentDescription = "Selected", tint = appColors.primary, modifier = Modifier.size(18.dp))
        }
    }
}
