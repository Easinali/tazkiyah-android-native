package app.tazkiyah.prayer.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors

@Composable
fun SidebarDrawer(
    isOpen: Boolean,
    onClose: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenCalendar: () -> Unit = {}
) {
    val appColors = LocalAppColors.current
    val context = LocalContext.current

    AnimatedVisibility(
        visible = isOpen,
        enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { onClose() }
            )

            // Drawer content
            Column(
                modifier = Modifier
                    .width(310.dp)
                    .fillMaxHeight()
                    .background(appColors.bg)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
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
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(Color.White.copy(0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("ت", fontSize = 28.sp, fontFamily = Amiri, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = onClose) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Close", tint = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "তাযকিয়াহ",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = HindSiliguri,
                            color = Color.White
                        )
                        Text(
                            "Tazkiyah • আত্মশুদ্ধি ও দ্বীনি জীবন",
                            fontSize = 12.sp,
                            fontFamily = HindSiliguri,
                            color = Color.White.copy(0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Feature Shortcuts
                DrawerSection("প্রধান সুবিধাসমূহ", appColors)
                DrawerItem(
                    icon = Icons.Filled.CalendarMonth,
                    label = "মাসিক নামাজের সময়সূচী",
                    onClick = {
                        onClose()
                        onOpenCalendar()
                    }
                )
                DrawerItem(
                    icon = Icons.Filled.Settings,
                    label = "অ্যাপ সেটিংস ও থিম",
                    onClick = {
                        onClose()
                        onOpenSettings()
                    }
                )

                HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))

                // App info
                DrawerSection("অ্যাপ সম্পর্কে", appColors)
                DrawerItem(
                    icon = Icons.Filled.Star,
                    label = "প্লে-স্টোরে রেটিং দিন",
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=app.tazkiyah.prayer"))
                        try { context.startActivity(intent) } catch (e: Exception) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=app.tazkiyah.prayer")))
                        }
                    }
                )
                DrawerItem(
                    icon = Icons.Filled.Share,
                    label = "বন্ধুদের সাথে শেয়ার করুন",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "তাযকিয়াহ অ্যাপ ডাউনলোড করুন — নামাজের সময়, কুরআন, হাদিস, দু'আ ও আরো অনেক কিছু। https://play.google.com/store/apps/details?id=app.tazkiyah.prayer")
                        }
                        context.startActivity(Intent.createChooser(intent, "শেয়ার করুন"))
                    }
                )

                HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))

                DrawerSection("যোগাযোগ", appColors)
                DrawerItem(
                    icon = Icons.Filled.Email,
                    label = "ফিডব্যাক পাঠান",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:tazkiyah.app@gmail.com")
                            putExtra(Intent.EXTRA_SUBJECT, "Tazkiyah App Feedback")
                        }
                        try { context.startActivity(intent) } catch (e: Exception) {}
                    }
                )
                DrawerItem(
                    icon = Icons.Filled.Language,
                    label = "ওপেন সোর্স কোড ও রিপোজিটরি",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Easinali/tazkiyah-android-native")))
                    }
                )

                HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))

                DrawerSection("তথ্য ও উৎস", appColors)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("উপাত্তের প্রামাণিক উৎস", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.text)
                        DataSourceRow("কুরআন", "api.alquran.cloud (বাংলা: মুহিউদ্দিন খান)", appColors)
                        DataSourceRow("হাদিস", "fawazahmed0/hadith-api (GitHub CDN)", appColors)
                        DataSourceRow("নামাজের সময়", "সৌর হিসাব ইঞ্জিন (করাচি পদ্ধতি)", appColors)
                        DataSourceRow("দু'আ", "হিসনুল মুসলিম ও কুরআন-সুন্নাহ", appColors)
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
                        Text("ভার্সন", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.text)
                        Text("Tazkiyah v1.0.0 (Native Android)", fontSize = 12.sp, color = appColors.textSecondary)
                        Text("Kotlin + Jetpack Compose", fontSize = 11.sp, color = appColors.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DrawerSection(title: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors) {
    Text(
        title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = HindSiliguri,
        color = appColors.textSecondary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@Composable
private fun DrawerItem(icon: ImageVector, label: String, onClick: () -> Unit) {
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
        Text(label, fontSize = 14.sp, fontFamily = HindSiliguri, color = appColors.text)
    }
}

@Composable
private fun DataSourceRow(label: String, value: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text("• $label: ", fontSize = 11.sp, fontFamily = HindSiliguri, color = appColors.textSecondary, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 11.sp, fontFamily = HindSiliguri, color = appColors.textSecondary)
    }
}
