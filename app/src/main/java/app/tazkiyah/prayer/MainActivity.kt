package app.tazkiyah.prayer

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.local.LanguageManager
import app.tazkiyah.prayer.data.model.Surah
import app.tazkiyah.prayer.ui.components.*
import app.tazkiyah.prayer.ui.screens.calendar.MonthlyCalendarScreen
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

// Modal/overlay destinations
private enum class ModalDestination {
    NONE, QIBLA, TASBIH, DISTRICT, SURAH_DETAIL, MONTHLY_CALENDAR, SETTINGS, NOTIFICATIONS
}

class MainActivity : ComponentActivity() {

    // Apply the persisted app language (Bengali / English) to the whole app
    // context before the UI is created.
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LanguageManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep the whole Hadith library available offline: downloads run in the background
        // (Wi-Fi only unless the user allows mobile data in Settings) and resume if interrupted.
        app.tazkiyah.prayer.data.work.HadithPreloadWorker.schedule(applicationContext)
        enableEdgeToEdge()
        setContent {
            val homeViewModel: HomeViewModel = viewModel()
            val uiState by homeViewModel.uiState.collectAsState()

            var currentTab by remember { mutableStateOf(AppTab.HOME) }
            // Stack of previously visited tabs so the back button returns to the
            // screen the user came from instead of always jumping to Home.
            val tabBackStack = remember { mutableStateListOf<AppTab>() }
            var modal by remember { mutableStateOf(ModalDestination.NONE) }
            var selectedSurah by remember { mutableStateOf<Surah?>(null) }
            var selectedAyah by remember { mutableIntStateOf(1) }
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
                    tabBackStack.isNotEmpty() -> {
                        // Return to the previously visited tab instead of jumping to Home.
                        currentTab = tabBackStack.removeAt(tabBackStack.lastIndex)
                    }
                    else -> {
                        val now = System.currentTimeMillis()
                        if (now - lastBackPressTime < 2000) {
                            (context as? android.app.Activity)?.finish()
                        } else {
                            lastBackPressTime = now
                            val exitMsg = app.tazkiyah.prayer.data.local.L10n.tr(
                                uiState.language,
                                "অ্যাপ বন্ধ করতে আবার ব্যাক চাপুন",
                                "Press back again to exit"
                            )
                            Toast.makeText(context, exitMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

            TazkiyahTheme(themeMode = uiState.themeMode, language = uiState.language) {
                val appColors = LocalAppColors.current

                // Root surface handles safe drawing insets once and for all:
                // Prevents status bar overlap and eliminates double padding.
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                    color = appColors.bg
                ) {
                    AnimatedContent(
                        targetState = modal,
                        transitionSpec = {
                            if (targetState != ModalDestination.NONE) {
                                (fadeIn(tween(240)) + slideInVertically(tween(260)) { it / 14 }) togetherWith
                                    fadeOut(tween(180))
                            } else {
                                fadeIn(tween(220)) togetherWith
                                    (fadeOut(tween(200)) + slideOutVertically(tween(220)) { it / 14 })
                            }
                        },
                        label = "modal_transition"
                    ) { activeModal ->
                        when {
                            activeModal == ModalDestination.DISTRICT -> {
                                DistrictSelectorModal(
                                    currentDistrict = uiState.district,
                                    onSelect = { district -> homeViewModel.selectDistrict(district) },
                                    onDismiss = { modal = ModalDestination.NONE }
                                )
                            }
                            activeModal == ModalDestination.QIBLA -> {
                                QiblaScreen(
                                    district = uiState.district,
                                    onBack = { modal = ModalDestination.NONE }
                                )
                            }
                            activeModal == ModalDestination.TASBIH -> {
                                TasbihScreen(
                                    onBack = { modal = ModalDestination.NONE }
                                )
                            }
                            activeModal == ModalDestination.SURAH_DETAIL && selectedSurah != null -> {
                                SurahDetailScreen(
                                    surah = selectedSurah!!,
                                    initialAyah = selectedAyah,
                                    onBack = {
                                        selectedSurah = null
                                        modal = ModalDestination.NONE
                                    }
                                )
                            }
                            activeModal == ModalDestination.MONTHLY_CALENDAR -> {
                                MonthlyCalendarScreen(
                                    district = uiState.district,
                                    onBack = { modal = ModalDestination.NONE }
                                )
                            }
                            activeModal == ModalDestination.SETTINGS -> {
                                SettingsModal(
                                    currentTheme = uiState.themeMode,
                                    onThemeChange = { newTheme ->
                                        homeViewModel.setTheme(newTheme)
                                    },
                                    currentLanguage = uiState.language,
                                    onLanguageChange = { lang ->
                                        homeViewModel.setLanguage(lang)
                                    },
                                    currentMadhhab = uiState.madhhab,
                                    onMadhhabChange = { madhhab ->
                                        homeViewModel.setMadhhab(madhhab)
                                    },
                                    currentCalcMethod = uiState.calcMethod,
                                    onCalcMethodChange = { method ->
                                        homeViewModel.setCalcMethod(method)
                                    },
                                    onDismiss = { modal = ModalDestination.NONE }
                                )
                            }
                            activeModal == ModalDestination.NOTIFICATIONS -> {
                                NotificationModal(
                                    inspiration = uiState.inspiration,
                                    nextPrayerInfo = uiState.nextPrayerInfo,
                                    district = uiState.district,
                                    onDismiss = { modal = ModalDestination.NONE }
                                )
                            }
                            else -> {
                                // Main tab scaffold
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Scaffold(
                                        modifier = Modifier.fillMaxSize(),
                                        containerColor = appColors.bg,
                                        bottomBar = {
                                            BottomNavigationBar(
                                                currentTab = currentTab,
                                                language = uiState.language,
                                                onTabSelected = { tab ->
                                                    // Push the current tab onto the back stack so back returns here.
                                                    if (tab != currentTab) {
                                                        tabBackStack.add(currentTab)
                                                    }
                                                    currentTab = tab
                                                }
                                            )
                                        }
                                    ) { innerPadding ->
                                        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                            AnimatedContent(
                                                targetState = currentTab,
                                                transitionSpec = {
                                                    val forward = targetState.ordinal >= initialState.ordinal
                                                    (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { w ->
                                                        if (forward) w / 10 else -w / 10
                                                    }) togetherWith (fadeOut(tween(170)) + slideOutHorizontally(tween(200)) { w ->
                                                        if (forward) -w / 12 else w / 12
                                                    })
                                                },
                                                label = "tab_transition"
                                            ) { tab ->
                                                when (tab) {
                                                    AppTab.HOME -> HomeScreen(
                                                        viewModel = homeViewModel,
                                                        language = uiState.language,
                                                        onDistrictClick = { modal = ModalDestination.DISTRICT },
                                                        onCalendarClick = { modal = ModalDestination.MONTHLY_CALENDAR },
                                                        onNotificationsClick = { modal = ModalDestination.NOTIFICATIONS },
                                                        onQiblaClick = { modal = ModalDestination.QIBLA },
                                                        onMosqueClick = { currentTab = AppTab.MOSQUE },
                                                        onTasbihClick = { modal = ModalDestination.TASBIH },
                                                        onMenuClick = { showSidebar = true },
                                                        onLanguageChange = { lang ->
                                                            homeViewModel.setLanguage(lang)
                                                        }
                                                    )
                                                    AppTab.QURAN -> QuranScreen(
                                                        onSurahClick = { surah ->
                                                            selectedSurah = surah
                                                            selectedAyah = 1
                                                            modal = ModalDestination.SURAH_DETAIL
                                                        },
                                                        onPositionClick = { surah, ayah ->
                                                            selectedSurah = surah
                                                            selectedAyah = ayah
                                                            modal = ModalDestination.SURAH_DETAIL
                                                        }
                                                    )
                                                    AppTab.HADITH -> HadithScreen()
                                                    AppTab.DUA -> DuaScreen()
                                                    AppTab.MOSQUE -> MosqueScreen(
                                                        district = uiState.district,
                                                        onOpenDistrictModal = { modal = ModalDestination.DISTRICT }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Sidebar Drawer Overlay
                                    SidebarDrawer(
                                        isOpen = showSidebar,
                                        onClose = { showSidebar = false },
                                        onOpenSettings = { modal = ModalDestination.SETTINGS },
                                        onOpenCalendar = { modal = ModalDestination.MONTHLY_CALENDAR }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
