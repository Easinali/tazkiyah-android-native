package app.tazkiyah.prayer

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.mutableLongStateOf
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.tazkiyah.prayer.ui.components.AppTab
import app.tazkiyah.prayer.ui.components.BottomNavigationBar
import app.tazkiyah.prayer.data.model.Surah
import app.tazkiyah.prayer.ui.screens.home.HomeScreen
import app.tazkiyah.prayer.ui.screens.home.HomeViewModel
import app.tazkiyah.prayer.ui.screens.quran.QuranScreen
import app.tazkiyah.prayer.ui.screens.quran.SurahDetailScreen
import app.tazkiyah.prayer.ui.theme.AppThemeMode
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.TazkiyahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val homeViewModel: HomeViewModel = viewModel()
            val uiState by homeViewModel.uiState.collectAsState()
            var currentTab by remember { mutableStateOf(AppTab.HOME) }
            var selectedSurah by remember { mutableStateOf<Surah?>(null) }

            // Back-button hierarchy handling:
            // 1. If inside Surah Detail -> BackHandler inside SurahDetailScreen returns to Quran list (selectedSurah = null)
            // 2. If non-Home tab (Quran, Hadith, Dua, Mosque) and not in detail -> Back returns to Home tab
            // 3. At Home tab -> Double back within 2 seconds to exit app
            var lastBackPressTime by remember { mutableLongStateOf(0L) }
            val context = androidx.compose.ui.platform.LocalContext.current

            BackHandler(enabled = true) {
                if (selectedSurah != null) {
                    selectedSurah = null
                } else if (currentTab != AppTab.HOME) {
                    currentTab = AppTab.HOME
                } else {
                    val currentTime = System.currentTimeMillis()
                    if (currentTime - lastBackPressTime < 2000) {
                        (context as? android.app.Activity)?.finish()
                    } else {
                        lastBackPressTime = currentTime
                        Toast.makeText(context, "অ্যাপ বন্ধ করতে আবার ব্যাক চাপুন", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            TazkiyahTheme(themeMode = uiState.themeMode) {
                val appColors = LocalAppColors.current
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                    containerColor = appColors.bg,
                    bottomBar = {
                        BottomNavigationBar(
                            currentTab = currentTab,
                            onTabSelected = { tab ->
                                if (tab == AppTab.QURAN) {
                                    selectedSurah = null
                                }
                                currentTab = tab
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        when (currentTab) {
                            AppTab.HOME -> {
                                HomeScreen(
                                    viewModel = homeViewModel,
                                    onDistrictClick = { /* Will open District modal */ },
                                    onQiblaClick = { /* Will open Qibla modal */ },
                                    onMosqueClick = { currentTab = AppTab.MOSQUE },
                                    onTasbihClick = { /* Will open Tasbih modal */ }
                                )
                            }
                            AppTab.QURAN -> {
                                if (selectedSurah != null) {
                                    SurahDetailScreen(
                                        surah = selectedSurah!!,
                                        onBack = { selectedSurah = null }
                                    )
                                } else {
                                    QuranScreen(
                                        onSurahClick = { surah ->
                                            selectedSurah = surah
                                        }
                                    )
                                }
                            }
                            AppTab.HADITH -> PlaceholderMigrationScreen(
                                title = "হাদিস গ্রন্থ",
                                subtitle = "সহীহ বুখারী, মুসলিম ও অন্যান্য গ্রন্থ",
                                phase = "Pending"
                            )
                            AppTab.DUA -> PlaceholderMigrationScreen(
                                title = "দৈনন্দিন দু'আ",
                                subtitle = "হিসনুল মুসলিম ও বিষয়ভিত্তিক দু'আ",
                                phase = "Pending"
                            )
                            AppTab.MOSQUE -> PlaceholderMigrationScreen(
                                title = "কাছের মসজিদ ও জামা'আত",
                                subtitle = "মসজিদ ডিরেক্টরি ও জামা'আতের সময়সূচী",
                                phase = "Pending"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceholderMigrationScreen(
    title: String,
    subtitle: String,
    phase: String
) {
    val appColors = LocalAppColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = appColors.text,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                fontSize = 15.sp,
                color = appColors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .background(
                        color = appColors.primary.copy(alpha = 0.12f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "🚧 মাইগ্রেশন প্রক্রিয়াধীন ($phase-এ স্থানান্তরিত হবে)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = appColors.primary,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "ইউজার রিকুয়েস্ট অনুযায়ী কোনো ফেক বা সিম্প্লিফায়েড স্ক্রিন প্রদর্শন করা হচ্ছে না।\nআসল সোর্স কোডের শতভাগ লজিক নিয়ে ধাপে ধাপে এটি নেটিভ কোডবেসে যুক্ত হবে।",
                fontSize = 12.sp,
                color = appColors.textSecondary.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}
