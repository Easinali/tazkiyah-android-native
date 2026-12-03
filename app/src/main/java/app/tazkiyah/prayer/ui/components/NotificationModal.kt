package app.tazkiyah.prayer.ui.components

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.DailyInspiration
import app.tazkiyah.prayer.data.model.District
import app.tazkiyah.prayer.data.model.NextPrayerInfo
import app.tazkiyah.prayer.notifications.AdhanPlayer
import app.tazkiyah.prayer.notifications.NotificationHelper
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont

@Composable
fun NotificationModal(
    inspiration: DailyInspiration,
    nextPrayerInfo: NextPrayerInfo?,
    district: District,
    onDismiss: () -> Unit
) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current

    BackHandler { onDismiss() }

    var hasPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
    var alertsEnabled by remember { mutableStateOf(NotificationHelper.isAlertsEnabled(context)) }
    var adhanAudioEnabled by remember { mutableStateOf(NotificationHelper.isAdhanAudioEnabled(context)) }
    var isPlayingChime by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted || NotificationHelper.hasNotificationPermission(context)
        if (granted) {
            alertsEnabled = true
            NotificationHelper.setAlertsEnabled(context, true)
            NotificationHelper.showDailyInspirationNotification(context, lang)
            Toast.makeText(
                context,
                L10n.tr(lang, "দৈনিক আয়াত, হাদিস ও ওয়াক্তের নোটিফিকেশন চালু হয়েছে", "Daily Ayah, Hadith & Prayer alerts enabled"),
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                context,
                L10n.tr(lang, "অনুগ্রহ করে সেটিংস থেকে নোটিফিকেশন অনুমতি দিন", "Please allow notification permission in settings"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose { AdhanPlayer.stop() }
    }

    val ayahText = if (lang == Lang.BN) inspiration.ayah.bn else inspiration.ayah.en
    val ayahSurah = if (lang == Lang.BN) inspiration.ayah.surah else inspiration.ayah.surahEn
    val hadithText = if (lang == Lang.BN) inspiration.hadith.bn else inspiration.hadith.en
    val hadithRef = if (lang == Lang.BN) inspiration.hadith.ref else inspiration.hadith.refEn

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
        // Header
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    L10n.tr(lang, "দৈনিক নোটিফিকেশন ও আযান", "Daily Notifications & Adhan"),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.text
                )
                Text(
                    L10n.tr(lang, "প্রতিদিনের আয়াত, হাদিস ও সালাতের ওয়াক্ত অ্যালার্ট", "Daily Quran Ayah, Hadith & Prayer Alerts"),
                    fontSize = 11.sp,
                    fontFamily = font,
                    color = appColors.textSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Today's Quran Ayah
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                L10n.tr(lang, "আজকের কুরআনের আয়াত", "Today's Quran Ayah"),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = font,
                                color = appColors.primary
                            )
                            Text(ayahSurah, fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(appColors.primaryLight)
                                .clickable {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Ayah", "${inspiration.ayah.ar}\n\n$ayahText\n— $ayahSurah"))
                                    Toast.makeText(context, L10n.tr(lang, "আয়াত কপি করা হয়েছে", "Ayah copied"), Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = appColors.primary, modifier = Modifier.size(13.dp))
                            Text(L10n.tr(lang, "কপি", "Copy"), fontSize = 11.sp, fontFamily = font, fontWeight = FontWeight.Bold, color = appColors.primary)
                        }
                    }

                    Text(
                        text = inspiration.ayah.ar,
                        fontFamily = Amiri,
                        fontSize = 20.sp,
                        color = appColors.text,
                        textAlign = TextAlign.Right,
                        style = TextStyle(textDirection = TextDirection.Rtl),
                        lineHeight = 34.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(appColors.bg)
                            .padding(12.dp)
                    )

                    Text("\"$ayahText\"", fontSize = 13.sp, fontFamily = font, color = appColors.text, lineHeight = 20.sp)
                }
            }

            // 2. Today's Sahih Hadith
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                L10n.tr(lang, "আজকের সহীহ হাদিস", "Today's Sahih Hadith"),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = font,
                                color = Color(0xFFB45309)
                            )
                            Text(hadithRef, fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFFEF3C7))
                                .clickable {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Hadith", "$hadithText\n— $hadithRef"))
                                    Toast.makeText(context, L10n.tr(lang, "হাদিস কপি করা হয়েছে", "Hadith copied"), Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = Color(0xFF92400E), modifier = Modifier.size(13.dp))
                            Text(L10n.tr(lang, "কপি", "Copy"), fontSize = 11.sp, fontFamily = font, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                        }
                    }

                    Text("\"$hadithText\"", fontSize = 13.sp, fontFamily = font, color = appColors.text, lineHeight = 20.sp)
                    Text(
                        L10n.tr(lang, "✓ বিশুদ্ধ সনদযুক্ত হাদিস • অফলাইনেও সংরক্ষিত", "✓ Authentic Hadith • Available Offline"),
                        fontSize = 11.sp,
                        fontFamily = font,
                        color = appColors.primary
                    )
                }
            }

            // 3. Prayer Waqt Alerts & Adhan Sound
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(appColors.primaryLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = appColors.primary, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text(
                                    L10n.tr(lang, "ওয়াক্তের আযান ও অ্যালার্ট", "Prayer Alerts & Adhan"),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = font,
                                    color = appColors.text
                                )
                                val nextPrayer = nextPrayerInfo?.nextPrayer
                                val sub = if (nextPrayer != null) {
                                    val pName = app.tazkiyah.prayer.data.local.AppStrings.prayerName(nextPrayer.id, lang, nextPrayer.nameBn, nextPrayer.nameEn)
                                    val pTime = if (lang == Lang.BN) nextPrayer.time12Bn else nextPrayer.time12En
                                    L10n.tr(lang, "পরবর্তী ওয়াক্ত: $pName ($pTime)", "Next Waqt: $pName ($pTime)")
                                } else {
                                    L10n.tr(lang, "প্রতি ওয়াক্তে স্বয়ংক্রিয় বিজ্ঞপ্তি", "Automatic waqt alerts")
                                }
                                Text(sub, fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (hasPermission && alertsEnabled) appColors.primaryLight else Color(0xFFFEF3C7))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                if (hasPermission && alertsEnabled) L10n.tr(lang, "চালু আছে", "Active")
                                else L10n.tr(lang, "বন্ধ", "Paused"),
                                fontSize = 11.sp,
                                fontFamily = font,
                                fontWeight = FontWeight.Bold,
                                color = if (hasPermission && alertsEnabled) appColors.primary else Color(0xFF92400E)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                L10n.tr(lang, "ওয়াক্ত হলে আযানের ধ্বনি শোনান", "Play Adhan chime at Waqt start"),
                                fontSize = 13.sp,
                                fontFamily = font,
                                fontWeight = FontWeight.SemiBold,
                                color = appColors.text
                            )
                            Text(
                                L10n.tr(lang, "অফলাইনেও মধুর আযান চিম বাজবে", "Plays calm Adhan chime offline"),
                                fontSize = 11.sp,
                                fontFamily = font,
                                color = appColors.textSecondary
                            )
                        }
                        Switch(
                            checked = adhanAudioEnabled,
                            onCheckedChange = {
                                adhanAudioEnabled = it
                                NotificationHelper.setAdhanAudioEnabled(context, it)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = appColors.primary)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    alertsEnabled = true
                                    NotificationHelper.setAlertsEnabled(context, true)
                                    NotificationHelper.showDailyInspirationNotification(context, lang)
                                    Toast.makeText(
                                        context,
                                        L10n.tr(lang, "দৈনিক নোটিফিকেশন পাঠানো হয়েছে!", "Daily notification sent!"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (!hasPermission || !alertsEnabled) L10n.tr(lang, "চালু করুন", "Enable Alerts")
                                else L10n.tr(lang, "টেস্ট নোটিফিকেশন", "Test Alert"),
                                fontFamily = font,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                isPlayingChime = true
                                AdhanPlayer.playAdhanChime()
                                val p = nextPrayerInfo?.nextPrayer
                                if (p != null && hasPermission) {
                                    val pName = app.tazkiyah.prayer.data.local.AppStrings.prayerName(p.id, lang, p.nameBn, p.nameEn)
                                    val pTime = if (lang == Lang.BN) p.time12Bn else p.time12En
                                    val dName = if (lang == Lang.BN) district.nameBn else district.nameEn
                                    NotificationHelper.showPrayerWaqtNotification(context, pName, pTime, dName, lang)
                                }
                                Toast.makeText(
                                    context,
                                    L10n.tr(lang, "আযানের ধ্বনি বাজছে...", "Playing Adhan chime..."),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = appColors.primary)
                        ) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(L10n.tr(lang, "আযান শুনুন", "Play Adhan"), fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
