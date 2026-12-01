package app.tazkiyah.prayer.data.local

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

/**
 * App language with two options: Bengali (BN) and English (EN).
 * The choice is persisted and applied to the whole app context so the
 * system UI / resources follow it. The in-app chrome labels are switched
 * via [L10n.tr] driven by the [Lang] value in the Compose state.
 */
enum class Lang { BN, EN }

object LanguageManager {

    private const val PREFS_NAME = "tazkiyah_prefs"
    private const val KEY_LANGUAGE = "app_language"

    fun getLang(context: Context): Lang {
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
        return if (saved == Lang.EN.name.lowercase()) Lang.EN else Lang.BN
    }

    fun setLang(context: Context, lang: Lang) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, lang.name.lowercase())
            .apply()
    }

    /**
     * Rewrite the configuration's locale and return a context that uses it.
     * Called from Activity.attachBaseContext so the chosen language applies
     * app-wide without extra dependencies.
     */
    fun wrapContext(base: Context): Context {
        val lang = getLang(base)
        val locale = if (lang == Lang.EN) Locale("en", "US") else Locale("bn", "BD")
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        // Keep RTL behaviour intact for Arabic content while still using the locale.
        return base.createConfigurationContext(config)
    }
}

/**
 * Tiny bilingual helper. Use [tr] to pick the right label for the active
 * [Lang] without pulling in full string-resource i18n for the chrome.
 */
object L10n {
    fun tr(lang: Lang, bn: String, en: String): String = if (lang == Lang.EN) en else bn
}

/**
 * Provides the active app language to Compose composables so that chrome and
 * data-driven labels can switch without threading a `language` parameter through
 * every component signature. Set at the root in MainActivity.
 */
val LocalLang = staticCompositionLocalOf { Lang.BN }
