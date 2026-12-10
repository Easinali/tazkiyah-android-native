package app.tazkiyah.prayer.ui.screens.home

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.tazkiyah.prayer.data.calculation.PrayerCalcMethod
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
    val ramadanCountdown: RamadanCountdownInfo = SolarCalculationEngine.getRamadanCountdown(Calendar.getInstance()),
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val language: Lang = Lang.BN,
    val calcMethod: PrayerCalcMethod = PrayerCalcMethod.ISLAMIC_FOUNDATION_BD,
    val madhhab: String = "hanafi"
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("tazkiyah_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(run {
        val savedDistrictId = prefs.getString("selected_district_id", null)
        val initialDistrict = DistrictsRepository.districts.find { it.id == savedDistrictId }
            ?: DistrictsRepository.defaultDistrict
        val now = Calendar.getInstance()
        val initialMethod = PrayerCalcMethod.fromId(prefs.getString("prayer_calc_method", null))
        val initialMadhhab = prefs.getString("prayer_madhhab", "hanafi") ?: "hanafi"
        val initialSchedule = SolarCalculationEngine.calculatePrayerTimes(now, initialDistrict, madhhab = initialMadhhab, method = initialMethod)
        val initialTheme = when (prefs.getString("app_theme", AppThemeMode.LIGHT.name)) {
            AppThemeMode.DARK.name -> AppThemeMode.DARK
            AppThemeMode.NIGHT_RED.name -> AppThemeMode.NIGHT_RED
            else -> AppThemeMode.LIGHT
        }
        HomeUiState(
            district = initialDistrict,
            now = now,
            schedule = initialSchedule,
            nextPrayerInfo = SolarCalculationEngine.getNextPrayer(initialSchedule.prayers, now),
            dateInfo = SolarCalculationEngine.getIslamicAndBanglaDate(now),
            inspiration = InspirationsRepository.getTodayInspiration(now),
            ramadanCountdown = SolarCalculationEngine.getRamadanCountdown(now),
            themeMode = initialTheme,
            language = LanguageManager.getLang(application),
            calcMethod = initialMethod,
            madhhab = initialMadhhab
        )
    })
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val currentNow = Calendar.getInstance()
                _uiState.update { state ->
                    val nextInfo = SolarCalculationEngine.getNextPrayer(state.schedule.prayers, currentNow)
                    val ramadan = SolarCalculationEngine.getRamadanCountdown(currentNow)
                    state.copy(
                        now = currentNow,
                        nextPrayerInfo = nextInfo,
                        ramadanCountdown = ramadan
                    )
                }
            }
        }
    }

    fun selectDistrict(district: District) {
        prefs.edit().putString("selected_district_id", district.id).apply()
        _uiState.update { state ->
            val newSchedule = SolarCalculationEngine.calculatePrayerTimes(state.selectedDate, district, madhhab = state.madhhab, method = state.calcMethod)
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
            val newSchedule = SolarCalculationEngine.calculatePrayerTimes(nextCal, state.district, madhhab = state.madhhab, method = state.calcMethod)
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

    fun setCalcMethod(method: PrayerCalcMethod) {
        prefs.edit().putString("prayer_calc_method", method.id).apply()
        _uiState.update { state ->
            val newSchedule = SolarCalculationEngine.calculatePrayerTimes(state.selectedDate, state.district, madhhab = state.madhhab, method = method)
            val newNext = SolarCalculationEngine.getNextPrayer(newSchedule.prayers, state.now)
            state.copy(
                calcMethod = method,
                schedule = newSchedule,
                nextPrayerInfo = newNext
            )
        }
    }

    fun setMadhhab(madhhab: String) {
        prefs.edit().putString("prayer_madhhab", madhhab).apply()
        _uiState.update { state ->
            val newSchedule = SolarCalculationEngine.calculatePrayerTimes(state.selectedDate, state.district, madhhab = madhhab, method = state.calcMethod)
            val newNext = SolarCalculationEngine.getNextPrayer(newSchedule.prayers, state.now)
            state.copy(
                madhhab = madhhab,
                schedule = newSchedule,
                nextPrayerInfo = newNext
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
            prefs.edit().putString("app_theme", nextMode.name).apply()
            state.copy(themeMode = nextMode)
        }
    }

    fun setTheme(themeMode: AppThemeMode) {
        prefs.edit().putString("app_theme", themeMode.name).apply()
        _uiState.update { state ->
            if (state.themeMode != themeMode) state.copy(themeMode = themeMode) else state
        }
    }

    fun setLanguage(lang: Lang) {
        LanguageManager.setLang(getApplication(), lang)
        _uiState.update { state ->
            if (state.language != lang) state.copy(language = lang) else state
        }
    }
}
