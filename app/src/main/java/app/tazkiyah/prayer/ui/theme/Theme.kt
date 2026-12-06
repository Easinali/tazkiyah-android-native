package app.tazkiyah.prayer.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import app.tazkiyah.prayer.data.local.Lang

enum class AppThemeMode {
    LIGHT, DARK, NIGHT_RED
}

data class CustomColors(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val primary: Color,
    val primaryDark: Color,
    val primaryLight: Color,
    val text: Color,
    val textSecondary: Color,
    val border: Color,
    val accent: Color
)

val LocalAppColors = androidx.compose.runtime.staticCompositionLocalOf {
    CustomColors(
        bg = LightBg,
        surface = LightSurface,
        surface2 = LightSurface2,
        primary = LightPrimary,
        primaryDark = LightPrimaryDark,
        primaryLight = LightPrimaryLight,
        text = LightText,
        textSecondary = LightTextSecondary,
        border = LightBorder,
        accent = LightAccent
    )
}

val LocalAppLanguage = androidx.compose.runtime.staticCompositionLocalOf { Lang.BN }

@Composable
fun TazkiyahTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    language: Lang = Lang.BN,
    content: @Composable () -> Unit
) {
    val customColors = when (themeMode) {
        AppThemeMode.DARK -> CustomColors(
            bg = DarkBg,
            surface = DarkSurface,
            surface2 = DarkSurface2,
            primary = DarkPrimary,
            primaryDark = DarkPrimaryDark,
            primaryLight = DarkPrimaryLight,
            text = DarkText,
            textSecondary = DarkTextSecondary,
            border = DarkBorder,
            accent = DarkAccent
        )
        AppThemeMode.NIGHT_RED -> CustomColors(
            bg = NightRedBg,
            surface = NightRedSurface,
            surface2 = NightRedSurface2,
            primary = NightRedPrimary,
            primaryDark = NightRedPrimary,
            primaryLight = NightRedPrimaryLight,
            text = NightRedText,
            textSecondary = NightRedTextSecondary,
            border = NightRedBorder,
            accent = LightAccent
        )
        AppThemeMode.LIGHT -> CustomColors(
            bg = LightBg,
            surface = LightSurface,
            surface2 = LightSurface2,
            primary = LightPrimary,
            primaryDark = LightPrimaryDark,
            primaryLight = LightPrimaryLight,
            text = LightText,
            textSecondary = LightTextSecondary,
            border = LightBorder,
            accent = LightAccent
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = customColors.bg.toArgb()
            window.navigationBarColor = customColors.surface.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = themeMode == AppThemeMode.LIGHT
            insetsController.isAppearanceLightNavigationBars = themeMode == AppThemeMode.LIGHT
        }
    }

    val layoutDirection = if (language == Lang.UR || language == Lang.FA) {
        androidx.compose.ui.unit.LayoutDirection.Rtl
    } else {
        androidx.compose.ui.unit.LayoutDirection.Ltr
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalAppColors provides customColors,
        LocalAppLanguage provides language,
        androidx.compose.ui.platform.LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            typography = TazkiyahTypography,
            content = content
        )
    }
}
