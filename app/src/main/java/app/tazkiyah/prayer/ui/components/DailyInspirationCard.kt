package app.tazkiyah.prayer.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.local.LocalLang
import app.tazkiyah.prayer.data.model.DailyInspiration
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors

@Composable
fun DailyInspirationCard(
    inspiration: DailyInspiration,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lang = LocalLang.current
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Ayah of the day
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = L10n.tr(lang, "আজকের কুরআনের আয়াত", "Today's Quran Ayah"),
                    color = colors.primary,
                    fontFamily = HindSiliguri,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val ayahText = if (lang == Lang.EN) inspiration.ayah.en else inspiration.ayah.bn
                        val surahName = if (lang == Lang.EN) inspiration.ayah.surahEn else inspiration.ayah.surah
                        val clip = ClipData.newPlainText("Ayah", "${inspiration.ayah.ar}\n\n$ayahText\n— $surahName")
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, L10n.tr(lang, "আয়াত কপি করা হয়েছে", "Ayah copied"), Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Copy",
                        tint = colors.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = L10n.tr(lang, "কপি", "Copy"),
                        color = colors.primary,
                        fontFamily = HindSiliguri,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Arabic Verse
            Text(
                text = inspiration.ayah.ar,
                color = colors.text,
                fontSize = 19.sp,
                fontFamily = Amiri,
                textAlign = TextAlign.End,
                style = androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Rtl),
                lineHeight = 32.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Bangla Translation
            Text(
                text = "\"${if (lang == Lang.EN) inspiration.ayah.en else inspiration.ayah.bn}\"",
                color = colors.textSecondary,
                fontFamily = HindSiliguri,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "— ${if (lang == Lang.EN) inspiration.ayah.surahEn else inspiration.ayah.surah}",
                color = colors.primary,
                fontFamily = HindSiliguri,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 2. Hadith of the day
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = L10n.tr(lang, "আজকের সহিহ হাদিস", "Today's Sahih Hadith"),
                    color = colors.primary,
                    fontFamily = HindSiliguri,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val hadithText = if (lang == Lang.EN) inspiration.hadith.en else inspiration.hadith.bn
                        val hadithRef = if (lang == Lang.EN) inspiration.hadith.refEn else inspiration.hadith.ref
                        val clip = ClipData.newPlainText("Hadith", "$hadithText\n— $hadithRef")
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, L10n.tr(lang, "হাদিস কপি করা হয়েছে", "Hadith copied"), Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Copy",
                        tint = colors.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = L10n.tr(lang, "কপি", "Copy"),
                        color = colors.primary,
                        fontFamily = HindSiliguri,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "\"${if (lang == Lang.EN) inspiration.hadith.en else inspiration.hadith.bn}\"",
                color = colors.text,
                fontFamily = HindSiliguri,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "— ${if (lang == Lang.EN) inspiration.hadith.refEn else inspiration.hadith.ref}",
                color = colors.primary,
                fontFamily = HindSiliguri,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
