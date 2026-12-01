package app.tazkiyah.prayer.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.local.LanguageManager
import app.tazkiyah.prayer.data.model.*
import app.tazkiyah.prayer.data.repository.DistrictsRepository
import app.tazkiyah.prayer.data.repository.InspirationsRepository
import app.tazkiyah.prayer.ui.theme.AppThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.*

data class HomeUiState(
    val district: District = DistrictsRepository.defaultDistrict,
    val selectedDate: Calendar = Calendar.getInstance(),
    val now: Calendar = Calendar.getInstance(),
    val schedule: DayPrayerSchedule = SolarCalculationEngine.calculatePrayerTimes(
        Calendar.getInstance(),
        DistrictsRepository.defaultDistrict
    ),
    val nextPrayerInfo: NextPrayerInfo? = SolarCalculationEngine.getNextPrayer(
        SolarCalculationEngine.calculatePrayerTimes(
            Calendar.getInstance(),
            DistrictsRepository.defaultDistrict
        ).prayers,
        Calendar.getInstance()
    ),
    val dateInfo: IslamicDateInfo = SolarCalculationEngine.getIslamicAndBanglaDate(Calendar.getInstance()),
    val inspiration: DailyInspiration = InspirationsRepository.getTodayInspiration(Calendar.getInstance()),
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val language: Lang = Lang.BN
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(
        HomeUiState(language = LanguageManager.getLang(getApplication()))
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Live 1-second ticker loop
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val currentNow = Calendar.getInstance()
                _uiState.update { state ->
                    val nextInfo = SolarCalculationEngine.getNextPrayer(state.schedule.prayers, currentNow)
                    state.copy(
                        now = currentNow,
                        nextPrayerInfo = nextInfo
                    )
                }
            }
        }
    }

    fun selectDistrict(district: District) {
        _uiState.update { state ->
            val newSchedule = SolarCalculationEngine.calculatePrayerTimes(state.selectedDate, district)
            val newNext = SolarCalculationEngine.getNextPrayer(newSchedule.prayers, state.now)
            state.copy(
                district = district,
                schedule = newSchedule,
                nextPrayerInfo = newNext
            )
        }
    }

    fun navigateDate(daysOffset: Int) {
        _uiState.update { state ->
            val nextCal = (state.selectedDate.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, daysOffset)
            }
            val newSchedule = SolarCalculationEngine.calculatePrayerTimes(nextCal, state.district)
            val newDateInfo = SolarCalculationEngine.getIslamicAndBanglaDate(nextCal)
            val newInspiration = InspirationsRepository.getTodayInspiration(nextCal)
            state.copy(
                selectedDate = nextCal,
                schedule = newSchedule,
                dateInfo = newDateInfo,
                inspiration = newInspiration
            )
        }
    }

    fun cycleTheme() {
        _uiState.update { state ->
            val nextMode = when (state.themeMode) {
                AppThemeMode.LIGHT -> AppThemeMode.DARK
                AppThemeMode.DARK -> AppThemeMode.NIGHT_RED
                AppThemeMode.NIGHT_RED -> AppThemeMode.LIGHT
            }
            state.copy(themeMode = nextMode)
        }
    }

    // Apply an exact theme chosen from the Settings modal (unlike cycleTheme,
    // which only steps through the three modes).
    fun setTheme(themeMode: AppThemeMode) {
        _uiState.update { state ->
            if (state.themeMode != themeMode) state.copy(themeMode = themeMode) else state
        }
    }

    // Switch the app language (Bengali / English), persist it and update state.
    // The Activity is recreated by the caller so the new locale applies app-wide.
    fun setLanguage(lang: Lang) {
        LanguageManager.setLang(getApplication(), lang)
        _uiState.update { state ->
            if (state.language != lang) state.copy(language = lang) else state
        }
    }
}
