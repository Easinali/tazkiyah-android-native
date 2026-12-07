package app.tazkiyah.prayer.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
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
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class UserAccount(
    val name: String,
    val identifier: String,
    val joinedDate: String
)

private object AccountStore {
    private const val PREFS = "tazkiyah_user_profile"
    private const val KEY_JSON = "profile_json"

    fun load(context: Context): UserAccount? {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_JSON, null) ?: return null
        return try {
            val obj = JSONObject(raw)
            UserAccount(
                name = obj.optString("name", ""),
                identifier = obj.optString("identifier", ""),
                joinedDate = obj.optString("joinedDate", "")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun save(context: Context, account: UserAccount) {
        val obj = JSONObject().apply {
            put("name", account.name)
            put("identifier", account.identifier)
            put("joinedDate", account.joinedDate)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_JSON, obj.toString()).apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_JSON).apply()
    }
}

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

    var userAccount by remember { mutableStateOf(AccountStore.load(context)) }
    var showLoginDialog by remember { mutableStateOf(false) }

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

                Spacer(modifier = Modifier.height(10.dp))

                // Login / Profile Sync Card (from Salah_Timer Drawer)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(appColors.primaryLight)
                        .border(1.dp, appColors.primary.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .clickable { showLoginDialog = true }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(appColors.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        if ((userAccount?.name ?: "").isNotBlank()) {
                            Text(
                                (userAccount?.name ?: "").first().uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                fontFamily = font
                            )
                        } else {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            userAccount?.name ?: L10n.tr(lang, "লগইন / অ্যাকাউন্ট", "Login / Account"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = font,
                            color = appColors.text
                        )
                        Text(
                            userAccount?.identifier ?: L10n.tr(lang, "অ্যাপের ডেটা ও পছন্দ সংরক্ষণ করুন", "Save app data & preferences"),
                            fontSize = 11.sp,
                            fontFamily = font,
                            color = appColors.textSecondary,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(appColors.primary)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            if (userAccount != null) L10n.tr(lang, "প্রোফাইল", "Profile") else L10n.tr(lang, "লগইন", "Login"),
                            fontSize = 11.sp,
                            fontFamily = font,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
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
                            data = Uri.parse("mailto:easinali.dev@gmail.com")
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
                        DataSourceRow(L10n.tr(lang, "হাদিস", "Hadith"), "fawazahmed0/hadith-api (GitHub CDN)", appColors, font)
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

                // Developer Information Card at the Bottom (matches Salah_Timer)
                DrawerSection(L10n.tr(lang, "ডেভেলপার পরিচিতি", "Developer Info"), appColors, font)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "Developer Logo",
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column {
                                Text(
                                    L10n.tr(lang, "তাযকিয়াহ ডেভেলপার'স টিম", "Tazkiyah Developer's Team"),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = font,
                                    color = appColors.text
                                )
                                Text(
                                    "Tazkiyah v1.0.0 • Native Android",
                                    fontSize = 11.sp,
                                    fontFamily = font,
                                    color = appColors.textSecondary
                                )
                            }
                        }

                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 2.dp))

                        DevInfoLine(L10n.tr(lang, "ডেভেলপার:", "Developer:"), "Easin Ali", appColors, font)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:easinali.dev@gmail.com")))
                                    } catch (_: Exception) {}
                                },
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(L10n.tr(lang, "ইমেইল:", "Email:"), fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary)
                            Text("easinali.dev@gmail.com", fontSize = 11.sp, fontFamily = font, fontWeight = FontWeight.Bold, color = appColors.primary)
                        }
                        DevInfoLine(L10n.tr(lang, "প্রযুক্তি:", "Tech Stack:"), "Kotlin • Jetpack Compose", appColors, font)
                        DevInfoLine(
                            L10n.tr(lang, "উদ্দেশ্য:", "Purpose:"),
                            L10n.tr(lang, "সাদাকায়ে জারিয়াহ (বিজ্ঞাপনমুক্ত)", "Sadaqah Jariyah (Ad-Free)"),
                            appColors,
                            font,
                            highlight = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showLoginDialog) {
        var nameInput by remember { mutableStateOf(userAccount?.name ?: "") }
        var identifierInput by remember { mutableStateOf(userAccount?.identifier ?: "") }

        AlertDialog(
            onDismissRequest = { showLoginDialog = false },
            title = {
                Text(
                    if (userAccount != null) L10n.tr(lang, "ইউজার প্রোফাইল ও ডেটা ব্যাকআপ", "Profile & Data Sync")
                    else L10n.tr(lang, "লগইন / অ্যাকাউন্ট", "Login / Account"),
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = appColors.text
                )
            },
            text = {
                if (userAccount != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${L10n.tr(lang, "নাম:", "Name:")} ${userAccount?.name}", fontFamily = font, fontSize = 13.sp, color = appColors.text)
                        Text("${L10n.tr(lang, "পরিচিতি:", "ID:")} ${userAccount?.identifier}", fontFamily = font, fontSize = 13.sp, color = appColors.textSecondary)
                        Text("${L10n.tr(lang, "যোগদান:", "Joined:")} ${userAccount?.joinedDate}", fontFamily = font, fontSize = 12.sp, color = appColors.textSecondary)
                        Text(
                            L10n.tr(
                                lang,
                                "আপনার জেলা, ভাষা, থিম ও যুক্ত করা মসজিদগুলো শুধু এই ডিভাইসেই সংরক্ষিত আছে।",
                                "Your district, language, theme, and saved mosques are stored locally on your device."
                            ),
                            fontFamily = font,
                            fontSize = 12.sp,
                            color = appColors.primary
                        )
                        OutlinedButton(
                            onClick = {
                                val prefsSummary = buildBackupSummary(context, userAccount ?: return@OutlinedButton)
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, prefsSummary)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, L10n.tr(lang, "ডেটা ব্যাকআপ সংরক্ষণ করুন", "Export Backup")))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(L10n.tr(lang, "ডেটা ব্যাকআপ এক্সপোর্ট করুন", "Export App Data Backup"), fontFamily = font, fontSize = 12.sp)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            L10n.tr(
                                lang,
                                "লগইন করে আপনার জেলা, পছন্দ ও কাস্টম মসজিদের তথ্য সংরক্ষিত রাখুন।",
                                "Sign in to save your district, preferences, and custom mosque data."
                            ),
                            fontFamily = font,
                            fontSize = 12.sp,
                            color = appColors.textSecondary
                        )
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text(L10n.tr(lang, "আপনার নাম", "Your Name"), fontFamily = font, fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = identifierInput,
                            onValueChange = { identifierInput = it },
                            label = { Text(L10n.tr(lang, "ইমেইল বা মোবাইল নম্বর", "Email or Mobile"), fontFamily = font, fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextButton(
                            onClick = {
                                val todayStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
                                val guest = UserAccount(
                                    name = L10n.tr(lang, "মুহতারাম ইউজার", "Guest Member"),
                                    identifier = "guest@tazkiyah.app",
                                    joinedDate = todayStr
                                )
                                AccountStore.save(context, guest)
                                userAccount = guest
                                showLoginDialog = false
                                Toast.makeText(context, L10n.tr(lang, "গেস্ট লগইন সফল হয়েছে!", "Guest sign-in successful!"), Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text(L10n.tr(lang, "⚡ ১-ক্লিকে গেস্ট লগইন করুন", "⚡ 1-Click Guest Login"), fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                if (userAccount != null) {
                    TextButton(
                        onClick = {
                            AccountStore.clear(context)
                            userAccount = null
                            showLoginDialog = false
                            Toast.makeText(context, L10n.tr(lang, "লগআউট সম্পন্ন হয়েছে", "Logged out"), Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text(L10n.tr(lang, "লগআউট", "Logout"), color = MaterialTheme.colorScheme.error, fontFamily = font)
                    }
                } else {
                    Button(
                        onClick = {
                            val todayStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
                            val acct = UserAccount(
                                name = nameInput.trim().ifBlank { L10n.tr(lang, "তাযকিয়াহ সদস্য", "Tazkiyah Member") },
                                identifier = identifierInput.trim().ifBlank { "user@tazkiyah.app" },
                                joinedDate = todayStr
                            )
                            AccountStore.save(context, acct)
                            userAccount = acct
                            showLoginDialog = false
                            Toast.makeText(context, L10n.tr(lang, "লগইন সফল হয়েছে!", "Login successful!"), Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)
                    ) {
                        Text(L10n.tr(lang, "লগইন করুন", "Sign In"), fontFamily = font)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginDialog = false }) {
                    Text(L10n.tr(lang, "বন্ধ করুন", "Close"), fontFamily = font)
                }
            },
            containerColor = appColors.surface
        )
    }
}

private fun buildBackupSummary(context: Context, account: UserAccount): String {
    val prefs = context.getSharedPreferences("tazkiyah_prefs", Context.MODE_PRIVATE)
    val districtId = prefs.getString("selected_district_id", "dhaka") ?: "dhaka"
    val lang = prefs.getString("app_language", "bn") ?: "bn"
    val mosques = context.getSharedPreferences("tazkiyah_mosques", Context.MODE_PRIVATE)
        .getString("user_added_mosques", "[]") ?: "[]"
    return JSONObject().apply {
        put("app", "Tazkiyah Android (app.tazkiyah.prayer)")
        put("accountName", account.name)
        put("accountId", account.identifier)
        put("districtId", districtId)
        put("language", lang)
        put("savedMosques", mosques)
    }.toString(2)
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

@Composable
private fun DevInfoLine(
    label: String,
    value: String,
    appColors: app.tazkiyah.prayer.ui.theme.CustomColors,
    font: androidx.compose.ui.text.font.FontFamily,
    highlight: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary)
        Text(
            value,
            fontSize = 11.sp,
            fontFamily = font,
            fontWeight = FontWeight.Bold,
            color = if (highlight) appColors.primary else appColors.text
        )
    }
}
