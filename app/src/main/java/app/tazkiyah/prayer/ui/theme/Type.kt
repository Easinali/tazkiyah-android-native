package app.tazkiyah.prayer.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.R
import app.tazkiyah.prayer.data.local.Lang

val HindSiliguri = FontFamily(
    Font(R.font.hind_siliguri_regular, FontWeight.Normal),
    Font(R.font.hind_siliguri_medium, FontWeight.Medium),
    Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold)
)

val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

val IndoPak = FontFamily(
    Font(R.font.indopak_regular, FontWeight.Normal),
    Font(R.font.indopak_regular, FontWeight.Bold)
)

val Uthmani = FontFamily(
    Font(R.font.uthmani_regular, FontWeight.Normal),
    Font(R.font.uthmani_regular, FontWeight.Bold)
)

enum class QuranFont(
    val id: String,
    val labelBn: String,
    val labelEn: String,
    val fontFamily: FontFamily
) {
    AMIRI("amiri", "আমিরি", "Amiri", Amiri),
    INDOPAK("indopak", "ইন্দোপাক", "IndoPak", IndoPak),
    UTHMANI("uthmani", "উসমানি", "Uthmani", Uthmani);

    companion object {
        fun fromId(id: String?): QuranFont = entries.find { it.id == id } ?: AMIRI
    }
}

val NotoSansDevanagari = FontFamily(
    Font(R.font.noto_sans_devanagari_regular, FontWeight.Normal),
    Font(R.font.noto_sans_devanagari_medium, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari_semibold, FontWeight.SemiBold),
    Font(R.font.noto_sans_devanagari_bold, FontWeight.Bold)
)

val NotoNastaliqUrdu = FontFamily(
    Font(R.font.noto_nastaliq_urdu_regular, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu_medium, FontWeight.Medium),
    Font(R.font.noto_nastaliq_urdu_semibold, FontWeight.SemiBold),
    Font(R.font.noto_nastaliq_urdu_bold, FontWeight.Bold)
)

// Each language gets a font that actually contains its script.
fun uiFont(lang: Lang): FontFamily = when (lang) {
    Lang.BN -> HindSiliguri
    Lang.HI -> NotoSansDevanagari
    Lang.UR -> NotoNastaliqUrdu
    Lang.FA -> Amiri
    Lang.EN -> FontFamily.SansSerif
}

// A fixed lineHeight that looks right for Bengali/English clips Urdu Nastaliq
// script, whose letterforms stack and slope well above and below the baseline
// (its own font metrics call for roughly 2.5x the type size, vs ~1.5x for
// Hind Siliguri). Any paragraph that switches font with uiFont(lang) should
// size its lineHeight with this helper instead of a plain ".sp" constant.
fun uiLineHeight(lang: Lang, fontSizeSp: Float): androidx.compose.ui.unit.TextUnit {
    val ratio = when (lang) {
        Lang.UR -> 2.2f
        Lang.FA -> 1.9f
        else -> 1.5f
    }
    return (fontSizeSp * ratio).sp
}

val TazkiyahTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = HindSiliguri,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = HindSiliguri,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = HindSiliguri,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = HindSiliguri,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = HindSiliguri,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = HindSiliguri,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = HindSiliguri,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = HindSiliguri,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)
