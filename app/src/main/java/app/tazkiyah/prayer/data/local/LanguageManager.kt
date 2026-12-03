package app.tazkiyah.prayer.data.local

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

enum class Lang(
    val code: String,
    val nativeName: String,
    val shortBadge: String,
    val flag: String
) {
    BN("bn", "বাংলা", "বাংলা", "🇧🇩"),
    EN("en", "English", "EN", "🇬🇧"),
    HI("hi", "हिन्दी", "हिन्दी", "🇮🇳"),
    UR("ur", "اردو", "اردو", "🇵🇰"),
    FA("fa", "فارسی", "فارسی", "🇮🇷")
}

object LanguageManager {

    private const val PREFS_NAME = "tazkiyah_prefs"
    private const val KEY_LANGUAGE = "app_language"

    fun getLang(context: Context): Lang {
        val saved = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
            ?.lowercase()
        return Lang.entries.find { it.code == saved } ?: Lang.BN
    }

    fun setLang(context: Context, lang: Lang) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, lang.code)
            .apply()
    }

    fun wrapContext(base: Context): Context {
        val lang = getLang(base)
        val locale = when (lang) {
            Lang.BN -> Locale("bn", "BD")
            Lang.EN -> Locale("en", "US")
            Lang.HI -> Locale("hi", "IN")
            Lang.UR -> Locale("ur", "PK")
            Lang.FA -> Locale("fa", "IR")
        }
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}

object L10n {
    fun tr(lang: Lang, bn: String, en: String): String = when (lang) {
        Lang.BN -> bn
        Lang.EN -> en
        Lang.HI -> AppStrings.forEn(en, lang) ?: en
        Lang.UR -> AppStrings.forEn(en, lang) ?: en
        Lang.FA -> AppStrings.forEn(en, lang) ?: en
    }

    fun tr(lang: Lang, bn: String, en: String, hi: String, ur: String, fa: String): String = when (lang) {
        Lang.BN -> bn
        Lang.EN -> en
        Lang.HI -> hi
        Lang.UR -> ur
        Lang.FA -> fa
    }
}
