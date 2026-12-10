package app.tazkiyah.prayer.ui.components

import android.content.Context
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.calculation.PrayerCalcMethod
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.ui.theme.AppThemeMode
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.QuranFont
import app.tazkiyah.prayer.ui.theme.uiFont

@Composable
fun SettingsModal(
    currentTheme: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit,
    currentLanguage: Lang,
    onLanguageChange: (Lang) -> Unit,
    currentMadhhab: String,
    onMadhhabChange: (String) -> Unit,
    currentCalcMethod: PrayerCalcMethod,
    onCalcMethodChange: (PrayerCalcMethod) -> Unit,
    onDismiss: () -> Unit
) {
    val appColors = LocalAppColors.current
    val font = uiFont(currentLanguage)
    val context = LocalContext.current

    var selectedTheme by remember(currentTheme) { mutableStateOf(currentTheme) }
    var quranFontSize by remember { mutableFloatStateOf(24f) }
    var hijriOffset by remember { mutableIntStateOf(0) }
    val prefs = remember { context.getSharedPreferences("tazkiyah_prefs", Context.MODE_PRIVATE) }
    var selectedQuranFont by remember { mutableStateOf(QuranFont.fromId(prefs.getString("quran_arabic_font", null))) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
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
                L10n.tr(currentLanguage, "সেটিংস", "Settings"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = font,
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
            // 1. Theme Selection
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = appColors.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(L10n.tr(currentLanguage, "অ্যাপ থিম", "App Theme"), fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.text)
                    }

                    ThemeOptionRow(
                        title = L10n.tr(currentLanguage, "লাইট থিম (স্বাভাবিক)", "Light Theme"),
                        isSelected = selectedTheme == AppThemeMode.LIGHT,
                        icon = Icons.Filled.LightMode,
                        onClick = {
                            selectedTheme = AppThemeMode.LIGHT
                            onThemeChange(AppThemeMode.LIGHT)
                        },
                        appColors = appColors,
                        font = font
                    )

                    ThemeOptionRow(
                        title = L10n.tr(currentLanguage, "ডার্ক থিম (রাতকালীন)", "Dark Theme"),
                        isSelected = selectedTheme == AppThemeMode.DARK,
                        icon = Icons.Filled.DarkMode,
                        onClick = {
                            selectedTheme = AppThemeMode.DARK
                            onThemeChange(AppThemeMode.DARK)
                        },
                        appColors = appColors,
                        font = font
                    )

                    ThemeOptionRow(
                        title = L10n.tr(currentLanguage, "নাইট-রেড থিম (চোখের আরাম)", "Night-Red Theme (Eye Comfort)"),
                        isSelected = selectedTheme == AppThemeMode.NIGHT_RED,
                        icon = Icons.Filled.LocalFireDepartment,
                        onClick = {
                            selectedTheme = AppThemeMode.NIGHT_RED
                            onThemeChange(AppThemeMode.NIGHT_RED)
                        },
                        appColors = appColors,
                        font = font
                    )
                }
            }

            // 2. Language Selection
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = appColors.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(L10n.tr(currentLanguage, "অ্যাপ ভাষা", "App Language"), fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.text)
                    }

                    Lang.entries.forEach { langOption ->
                        ThemeOptionRow(
                            title = "${langOption.flag}  ${langOption.nativeName}",
                            isSelected = currentLanguage == langOption,
                            icon = if (langOption == Lang.BN) Icons.AutoMirrored.Filled.MenuBook else Icons.Filled.Language,
                            onClick = { onLanguageChange(langOption) },
                            appColors = appColors,
                            font = font
                        )
                    }
                }
            }

            // 3. Fiqh & Madhhab
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(L10n.tr(currentLanguage, "মাযহাব ও হিসাব পদ্ধতি", "Madhhab & Calculation Method"), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.text)

                    Text(L10n.tr(currentLanguage, "আসরের ওয়াক্তের মাযহাব:", "Asr Madhhab:"), fontSize = 12.sp, fontFamily = font, color = appColors.textSecondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeOptionRow(
                            title = L10n.tr(currentLanguage, "হানাফী", "Hanafi"),
                            isSelected = currentMadhhab == "hanafi",
                            icon = Icons.Filled.Mosque,
                            onClick = { onMadhhabChange("hanafi") },
                            appColors = appColors,
                            font = font,
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOptionRow(
                            title = L10n.tr(currentLanguage, "শাফেয়ী / সাধারণ", "Shafi'i / Standard"),
                            isSelected = currentMadhhab != "hanafi",
                            icon = Icons.Filled.Mosque,
                            onClick = { onMadhhabChange("shafi") },
                            appColors = appColors,
                            font = font,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(L10n.tr(currentLanguage, "হিসাব পদ্ধতি:", "Calculation Method:"), fontSize = 12.sp, fontFamily = font, color = appColors.textSecondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeOptionRow(
                            title = L10n.tr(currentLanguage, "করাচি পদ্ধতি", "Karachi"),
                            isSelected = currentCalcMethod == PrayerCalcMethod.KARACHI,
                            icon = Icons.Filled.CalendarToday,
                            onClick = { onCalcMethodChange(PrayerCalcMethod.KARACHI) },
                            appColors = appColors,
                            font = font,
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOptionRow(
                            title = L10n.tr(currentLanguage, "ইসলামি ফাউন্ডেশন বাংলাদেশ", "Islamic Foundation BD"),
                            isSelected = currentCalcMethod == PrayerCalcMethod.ISLAMIC_FOUNDATION_BD,
                            icon = Icons.Filled.CalendarToday,
                            onClick = { onCalcMethodChange(PrayerCalcMethod.ISLAMIC_FOUNDATION_BD) },
                            appColors = appColors,
                            font = font,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        L10n.tr(
                            currentLanguage,
                            "দুটি পদ্ধতিই একই সৌর কোণ ব্যবহার করে; পার্থক্য শুধু ইসলামি ফাউন্ডেশন বাংলাদেশের জেলাভিত্তিক সংশোধনী প্রয়োগে।",
                            "Both use the same solar angles; the difference is whether the Islamic Foundation Bangladesh per-district correction minutes are applied."
                        ),
                        fontSize = 11.sp,
                        fontFamily = font,
                        color = appColors.textSecondary
                    )
                }
            }

            // Hadith offline download: which networks may be used
            var hadithAnyNetwork by remember {
                mutableStateOf(app.tazkiyah.prayer.data.work.HadithPreloadWorker.isAnyNetworkAllowed(context))
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        L10n.tr(currentLanguage, "হাদিস অফলাইন ডাউনলোড", "Hadith offline download"),
                        fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.text
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeOptionRow(
                            title = L10n.tr(currentLanguage, "শুধু ওয়াই-ফাই", "Wi-Fi only"),
                            isSelected = !hadithAnyNetwork,
                            icon = Icons.Filled.CalendarToday,
                            onClick = {
                                hadithAnyNetwork = false
                                app.tazkiyah.prayer.data.work.HadithPreloadWorker.setAnyNetworkAllowed(context, false)
                            },
                            appColors = appColors,
                            font = font,
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOptionRow(
                            title = L10n.tr(currentLanguage, "মোবাইল ডেটাসহ", "Including mobile data"),
                            isSelected = hadithAnyNetwork,
                            icon = Icons.Filled.CalendarToday,
                            onClick = {
                                hadithAnyNetwork = true
                                app.tazkiyah.prayer.data.work.HadithPreloadWorker.setAnyNetworkAllowed(context, true)
                            },
                            appColors = appColors,
                            font = font,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        L10n.tr(
                            currentLanguage,
                            "ইন্টারনেট থাকলে ব্যাকগ্রাউন্ডে সব হাদিস ডাউনলোড হয়ে ফোনে থাকে, তাই পরে অফলাইনেও পড়া যায়। ডেটা বেশি লাগতে পারে, তাই ডিফল্ট শুধু ওয়াই-ফাই।",
                            "With internet, all hadith are downloaded in the background and kept on the phone for offline reading. This can use a lot of data, so the default is Wi-Fi only."
                        ),
                        fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary
                    )
                }
            }

            // 4. Quran Font Size Slider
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
                        Text(L10n.tr(currentLanguage, "কুরআন ও হাদিসের ফন্ট সাইজ", "Quran & Hadith Font Size"), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.text)
                        Text("${quranFontSize.toInt()} sp", fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.primary)
                    }
                    Slider(
                        value = quranFontSize,
                        onValueChange = { quranFontSize = it },
                        valueRange = 18f..36f,
                        colors = SliderDefaults.colors(thumbColor = appColors.primary, activeTrackColor = appColors.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        L10n.tr(currentLanguage, "কুরআন আরবি ফন্ট", "Quran Arabic Font"),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = font,
                        color = appColors.text
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuranFont.entries.forEach { option ->
                            val isSelected = selectedQuranFont == option
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) appColors.primary else appColors.surface2)
                                    .border(
                                        1.dp,
                                        if (isSelected) appColors.primary else appColors.border,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        selectedQuranFont = option
                                        prefs.edit().putString("quran_arabic_font", option.id).apply()
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = L10n.tr(currentLanguage, option.labelBn, option.labelEn),
                                    fontSize = 12.sp,
                                    fontFamily = font,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) androidx.compose.ui.graphics.Color.White else appColors.text
                                )
                            }
                        }
                    }
                }
            }

            // 5. Hijri Calendar Adjustment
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
                        Text(L10n.tr(currentLanguage, "হিজরি তারিখ সমন্বয়:", "Hijri Date Offset:"), fontSize = 14.sp, fontFamily = font, color = appColors.text)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (hijriOffset > -2) hijriOffset-- }) {
                                Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = appColors.primary)
                            }
                            Text(
                                when {
                                    hijriOffset > 0 -> "+$hijriOffset ${L10n.tr(currentLanguage, "দিন", "day(s)")}"
                                    hijriOffset < 0 -> "$hijriOffset ${L10n.tr(currentLanguage, "দিন", "day(s)")}"
                                    else -> L10n.tr(currentLanguage, "০ দিন", "0 days")
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = font,
                                color = appColors.primary
                            )
                            IconButton(onClick = { if (hijriOffset < 2) hijriOffset++ }) {
                                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = appColors.primary)
                            }
                        }
                    }
                }
            }

            // 6. Test Notification
            Button(
                onClick = {
                    Toast.makeText(
                        context,
                        L10n.tr(currentLanguage, "টেস্ট নোটিফিকেশন অ্যালার্ট সফল হয়েছে", "Test notification alert triggered"),
                        Toast.LENGTH_SHORT
                    ).show()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(L10n.tr(currentLanguage, "টেস্ট নোটিফিকেশন পাঠান", "Send Test Notification"), fontFamily = font, fontWeight = FontWeight.Bold)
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
    appColors: app.tazkiyah.prayer.ui.theme.CustomColors,
    font: androidx.compose.ui.text.font.FontFamily,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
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
            Text(title, fontSize = 13.sp, fontFamily = font, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) appColors.primary else appColors.text)
        }
        if (isSelected) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = appColors.primary, modifier = Modifier.size(18.dp))
        }
    }
}
