package app.tazkiyah.prayer

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import app.tazkiyah.prayer.data.model.Surah
import app.tazkiyah.prayer.ui.components.AppTab
import app.tazkiyah.prayer.ui.components.BottomNavigationBar
import app.tazkiyah.prayer.ui.components.DistrictSelectorModal
import app.tazkiyah.prayer.ui.components.SidebarDrawer
import app.tazkiyah.prayer.ui.screens.dua.DuaScreen
import app.tazkiyah.prayer.ui.screens.hadith.HadithScreen
import app.tazkiyah.prayer.ui.screens.home.HomeScreen
import app.tazkiyah.prayer.ui.screens.home.HomeViewModel
import app.tazkiyah.prayer.ui.screens.mosque.MosqueScreen
import app.tazkiyah.prayer.ui.screens.qibla.QiblaScreen
import app.tazkiyah.prayer.ui.screens.quran.QuranScreen
import app.tazkiyah.prayer.ui.screens.quran.SurahDetailScreen
import app.tazkiyah.prayer.ui.screens.tasbih.TasbihScreen
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.TazkiyahTheme

// Modal/overlay destinations on top of main tab scaffold
private enum class ModalDestination { NONE, QIBLA, TASBIH, DISTRICT, SURAH_DETAIL }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val homeViewModel: HomeViewModel = viewModel()
            val uiState by homeViewModel.uiState.collectAsState()

            var currentTab by remember { mutableStateOf(AppTab.HOME) }
            var modal by remember { mutableStateOf(ModalDestination.NONE) }
            var selectedSurah by remember { mutableStateOf<Surah?>(null) }
            var showSidebar by remember { mutableStateOf(false) }
            var lastBackPressTime by remember { mutableLongStateOf(0L) }
            val context = androidx.compose.ui.platform.LocalContext.current

            // Global back-button hierarchy
            BackHandler(enabled = true) {
                when {
                    showSidebar -> showSidebar = false
                    modal == ModalDestination.SURAH_DETAIL -> {
                        selectedSurah = null
                        modal = ModalDestination.NONE
                    }
                    modal != ModalDestination.NONE -> modal = ModalDestination.NONE
                    currentTab != AppTab.HOME -> currentTab = AppTab.HOME
                    else -> {
                        val now = System.currentTimeMillis()
                        if (now - lastBackPressTime < 2000) {
                            (context as? android.app.Activity)?.finish()
                        } else {
                            lastBackPressTime = now
                            Toast.makeText(context, "অ্যাপ বন্ধ করতে আবার ব্যাক চাপুন", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

            TazkiyahTheme(themeMode = uiState.themeMode) {
                val appColors = LocalAppColors.current

                // Full-screen modal overlays
                when {
                    modal == ModalDestination.DISTRICT -> {
                        DistrictSelectorModal(
                            currentDistrict = uiState.district,
                            onSelect = { district -> homeViewModel.selectDistrict(district) },
                            onDismiss = { modal = ModalDestination.NONE }
                        )
                    }
                    modal == ModalDestination.QIBLA -> {
                        QiblaScreen(
                            district = uiState.district,
                            onBack = { modal = ModalDestination.NONE }
                        )
                    }
                    modal == ModalDestination.TASBIH -> {
                        TasbihScreen(
                            onBack = { modal = ModalDestination.NONE }
                        )
                    }
                    modal == ModalDestination.SURAH_DETAIL && selectedSurah != null -> {
                        SurahDetailScreen(
                            surah = selectedSurah!!,
                            onBack = {
                                selectedSurah = null
                                modal = ModalDestination.NONE
                            }
                        )
                    }
                    else -> {
                        // Main tab scaffold
                        Box(modifier = Modifier.fillMaxSize()) {
                            Scaffold(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .safeDrawingPadding(),
                                containerColor = appColors.bg,
                                bottomBar = {
                                    BottomNavigationBar(
                                        currentTab = currentTab,
                                        onTabSelected = { tab -> currentTab = tab }
                                    )
                                }
                            ) { innerPadding ->
                                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                    when (currentTab) {
                                        AppTab.HOME -> HomeScreen(
                                            viewModel = homeViewModel,
                                            onDistrictClick = { modal = ModalDestination.DISTRICT },
                                            onQiblaClick = { modal = ModalDestination.QIBLA },
                                            onMosqueClick = { currentTab = AppTab.MOSQUE },
                                            onTasbihClick = { modal = ModalDestination.TASBIH },
                                            onMenuClick = { showSidebar = true }
                                        )
                                        AppTab.QURAN -> QuranScreen(
                                            onSurahClick = { surah ->
                                                selectedSurah = surah
                                                modal = ModalDestination.SURAH_DETAIL
                                            }
                                        )
                                        AppTab.HADITH -> HadithScreen()
                                        AppTab.DUA -> DuaScreen()
                                        AppTab.MOSQUE -> MosqueScreen()
                                    }
                                }
                            }

                            // Sidebar overlay
                            SidebarDrawer(
                                isOpen = showSidebar,
                                onClose = { showSidebar = false }
                            )
                        }
                    }
                }
            }
        }
    }
}
