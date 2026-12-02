package app.tazkiyah.prayer.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.R
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont

@Composable
fun SidebarDrawer(
    isOpen: Boolean,
    onClose: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenCalendar: () -> Unit = {}
) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current

    AnimatedVisibility(
        visible = isOpen,
        enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { onClose() }
            )

            Column(
                modifier = Modifier
                    .width(310.dp)
                    .fillMaxHeight()
                    .background(appColors.bg)
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(appColors.primary)
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = L10n.tr(lang, "তাযকিয়াহ", "Tazkiyah"),
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(onClick = onClose) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Close", tint = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            L10n.tr(lang, "তাযকিয়াহ", "Tazkiyah"),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = font,
                            color = Color.White
                        )
                        Text(
                            L10n.tr(
                                lang,
                                "Tazkiyah • আত্মশুদ্ধি ও দ্বীনি জীবন",
                                "Tazkiyah • Purification & Islamic Companion"
                            ),
                            fontSize = 12.sp,
                            fontFamily = font,
                            color = Color.White.copy(0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                DrawerSection(L10n.tr(lang, "প্রধান সুবিধাসমূহ", "Features"), appColors, font)
                DrawerItem(
                    icon = Icons.Filled.CalendarMonth,
                    label = L10n.tr(lang, "মাসিক নামাজের সময়সূচী", "Monthly Prayer Calendar"),
                    font = font,
                    onClick = {
                        onClose()
                        onOpenCalendar()
                    }
                )
                DrawerItem(
                    icon = Icons.Filled.Settings,
                    label = L10n.tr(lang, "অ্যাপ সেটিংস ও থিম", "App Settings & Theme"),
                    font = font,
                    onClick = {
                        onClose()
                        onOpenSettings()
                    }
                )

                HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))

                DrawerSection(L10n.tr(lang, "অ্যাপ সম্পর্কে", "About App"), appColors, font)
                DrawerItem(
                    icon = Icons.Filled.Star,
                    label = L10n.tr(lang, "প্লে-স্টোরে রেটিং দিন", "Rate on Play Store"),
                    font = font,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=app.tazkiyah.prayer"))
                        try { context.startActivity(intent) } catch (e: Exception) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=app.tazkiyah.prayer")))
                        }
                    }
                )
                DrawerItem(
                    icon = Icons.Filled.Share,
                    label = L10n.tr(lang, "বন্ধুদের সাথে শেয়ার করুন", "Share with Friends"),
                    font = font,
                    onClick = {
                        val shareMsg = L10n.tr(
                            lang,
                            "তাযকিয়াহ অ্যাপ ডাউনলোড করুন — নামাজের সময়, কুরআন, হাদিস, দু'আ ও আরো অনেক কিছু। https://play.google.com/store/apps/details?id=app.tazkiyah.prayer",
                            "Download Tazkiyah — Prayer times, Quran, Hadith, Dua & more. https://play.google.com/store/apps/details?id=app.tazkiyah.prayer"
                        )
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareMsg)
                        }
                        context.startActivity(Intent.createChooser(intent, L10n.tr(lang, "শেয়ার করুন", "Share")))
                    }
                )

                HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))

                DrawerSection(L10n.tr(lang, "যোগাযোগ", "Contact"), appColors, font)
                DrawerItem(
                    icon = Icons.Filled.Email,
                    label = L10n.tr(lang, "ফিডব্যাক পাঠান", "Send Feedback"),
                    font = font,
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:tazkiyah.app@gmail.com")
                            putExtra(Intent.EXTRA_SUBJECT, "Tazkiyah App Feedback")
                        }
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    }
                )
                DrawerItem(
                    icon = Icons.Filled.Language,
                    label = L10n.tr(lang, "ওপেন সোর্স কোড ও রিপোজিটরি", "Source Code Repository"),
                    font = font,
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Easinali/tazkiyah-android-native")))
                    }
                )

                HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))

                DrawerSection(L10n.tr(lang, "তথ্য ও উৎস", "Sources & Info"), appColors, font)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            L10n.tr(lang, "উপাত্তের প্রামাণিক উৎস", "Verified Data Sources"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = font,
                            color = appColors.text
                        )
                        DataSourceRow(
                            L10n.tr(lang, "কুরআন", "Quran"),
                            L10n.tr(lang, "api.alquran.cloud (বাংলা: মুহিউদ্দিন খান)", "api.alquran.cloud (Uthmani / Sahih International)"),
                            appColors,
                            font
                        )
                        DataSourceRow(
                            L10n.tr(lang, "হাদিস", "Hadith"),
                            "fawazahmed0/hadith-api (GitHub CDN)",
                            appColors,
                            font
                        )
                        DataSourceRow(
                            L10n.tr(lang, "নামাজের সময়", "Prayer Times"),
                            L10n.tr(lang, "সৌর হিসাব ইঞ্জিন (করাচি পদ্ধতি)", "Solar Calculation Engine (Karachi Method)"),
                            appColors,
                            font
                        )
                        DataSourceRow(
                            L10n.tr(lang, "দু'আ", "Dua"),
                            L10n.tr(lang, "হিসনুল মুসলিম ও কুরআন-সুন্নাহ", "Hisnul Muslim & Quran-Sunnah"),
                            appColors,
                            font
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(L10n.tr(lang, "ভার্সন", "Version"), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.text)
                        Text("Tazkiyah v1.0.0 (Native Android)", fontSize = 12.sp, fontFamily = font, color = appColors.textSecondary)
                        Text("Kotlin + Jetpack Compose", fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DrawerSection(title: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors, font: androidx.compose.ui.text.font.FontFamily) {
    Text(
        title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = font,
        color = appColors.textSecondary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@Composable
private fun DrawerItem(icon: ImageVector, label: String, font: androidx.compose.ui.text.font.FontFamily, onClick: () -> Unit) {
    val appColors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = appColors.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, fontSize = 14.sp, fontFamily = font, color = appColors.text)
    }
}

@Composable
private fun DataSourceRow(label: String, value: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors, font: androidx.compose.ui.text.font.FontFamily) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text("• $label: ", fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary)
    }
}
