package app.tazkiyah.prayer.ui.screens.dua

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.Dua
import app.tazkiyah.prayer.data.model.DuaCategory
import app.tazkiyah.prayer.data.repository.DuasRepository
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont

@Composable
fun DuaScreen() {
    val context = LocalContext.current
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    var selectedCategory by remember { mutableStateOf<DuaCategory?>(null) }
    var selectedDua by remember { mutableStateOf<Dua?>(null) }

    val categories = remember { DuasRepository.getCategories(context) }
    val allDuas = remember { DuasRepository.getAllDuas(context) }

    val viewLevel = when {
        selectedDua != null -> 2
        selectedCategory != null -> 1
        else -> 0
    }

    AnimatedContent(
        targetState = Triple(viewLevel, selectedCategory?.id, selectedDua?.id),
        transitionSpec = {
            val forward = targetState.first >= initialState.first
            (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { w ->
                if (forward) w / 10 else -w / 10
            }) togetherWith (fadeOut(tween(170)) + slideOutHorizontally(tween(200)) { w ->
                if (forward) -w / 12 else w / 12
            })
        },
        label = "dua_nav"
    ) { (level, _, _) ->
        if (level == 2 && selectedDua != null) {
            DuaDetailScreen(
                dua = selectedDua!!,
                onBack = { selectedDua = null }
            )
        } else if (level == 1 && selectedCategory != null) {
            val duas = remember(selectedCategory!!.id, allDuas) {
                allDuas.filter { it.category == selectedCategory!!.id }
            }
            DuaCategoryScreen(
                category = selectedCategory!!,
                duas = duas,
                onBack = { selectedCategory = null },
                onSelectDua = { selectedDua = it }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(appColors.bg),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        L10n.tr(lang, "দৈনন্দিন দু'আ", "Daily Duas & Dhikr"),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = font,
                        color = appColors.text,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                    )
                    val totalStr = if (lang == Lang.BN) SolarCalculationEngine.toBnNumber(allDuas.size) else "${allDuas.size}"
                    Text(
                        L10n.tr(
                            lang,
                            "হিসনুল মুসলিম ও কুরআন-সুন্নাহ ভিত্তিক ${totalStr}টি দু'আ ও যিকির",
                            "$totalStr authentic supplications from Hisnul Muslim, Quran & Sunnah"
                        ),
                        fontSize = 13.sp,
                        fontFamily = font,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)
                    )
                }
                if (categories.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = appColors.primary)
                        }
                    }
                } else {
                    itemsIndexed(categories) { index, category ->
                        val countInCat = allDuas.count { it.category == category.id }
                        DuaCategoryCard(
                            number = index + 1,
                            category = category,
                            duaCount = countInCat,
                            onClick = { selectedCategory = category }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DuaCategoryCard(
    number: Int,
    category: DuaCategory,
    duaCount: Int,
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)

    val numStr = if (lang == Lang.BN) SolarCalculationEngine.toBnNumber(number) else "$number"
    val countStr = if (lang == Lang.BN) "${SolarCalculationEngine.toBnNumber(duaCount)}টি দু'আ" else "$duaCount ${L10n.tr(lang, "টি দু'আ", "Duas")}"
    val title = if (lang == Lang.BN) category.nameBn else category.nameEn
    val desc = if (lang == Lang.BN) category.descBn else category.descEn

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = appColors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(appColors.primaryLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = numStr,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = font,
                        color = appColors.text,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(appColors.primaryLight)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = countStr,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = font,
                            color = appColors.primary
                        )
                    }
                }
                if (desc.isNotBlank()) {
                    Text(
                        text = desc,
                        fontSize = 12.sp,
                        fontFamily = font,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(top = 4.dp),
                        lineHeight = 17.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = appColors.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun DuaCategoryScreen(
    category: DuaCategory,
    duas: List<Dua>,
    onBack: () -> Unit,
    onSelectDua: (Dua) -> Unit
) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(appColors.surface)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = appColors.text)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (lang == Lang.BN) category.nameBn else category.nameEn,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.text
                )
                Text(
                    if (lang == Lang.BN) category.descBn else category.nameAr,
                    fontSize = 12.sp,
                    fontFamily = if (lang == Lang.BN) font else Amiri,
                    color = appColors.textSecondary,
                    maxLines = 1
                )
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(duas) { index, dua ->
                val numLabel = if (lang == Lang.BN) SolarCalculationEngine.toBnNumber(index + 1) else "${index + 1}"
                val title = if (lang != Lang.BN && dua.titleEn.isNotBlank()) dua.titleEn else dua.titleBn
                val translation = if (lang != Lang.BN && dua.translationEn.isNotBlank()) dua.translationEn else dua.translation
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectDua(dua) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(appColors.primaryLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = numLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = font,
                                    color = appColors.primary
                                )
                            }
                            Text(
                                title,
                                fontSize = 15.sp,
                                fontFamily = font,
                                fontWeight = FontWeight.SemiBold,
                                color = appColors.text,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (translation.isNotBlank()) {
                            Text(
                                translation,
                                fontSize = 12.sp,
                                color = appColors.textSecondary,
                                fontFamily = font,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        if (dua.arabic.isNotBlank()) {
                            Text(
                                dua.arabic,
                                fontSize = 20.sp,
                                fontFamily = Amiri,
                                color = appColors.primary,
                                textAlign = TextAlign.Right,
                                style = TextStyle(textDirection = TextDirection.Rtl),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                lineHeight = 32.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DuaDetailScreen(dua: Dua, onBack: () -> Unit) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current
    BackHandler { onBack() }

    val title = if (lang != Lang.BN && dua.titleEn.isNotBlank()) dua.titleEn else dua.titleBn
    val subTitle = if (lang == Lang.BN) dua.titleEn else dua.titleBn
    val transliteration = if (lang != Lang.BN && dua.transliterationEn.isNotBlank()) dua.transliterationEn else dua.transliteration
    val translation = if (lang != Lang.BN && dua.translationEn.isNotBlank()) dua.translationEn else dua.translation
    val reference = if (lang != Lang.BN && dua.referenceEn.isNotBlank()) dua.referenceEn else dua.reference

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(appColors.surface)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = appColors.text)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.text,
                    lineHeight = 22.sp
                )
                Text(subTitle, fontSize = 12.sp, fontFamily = uiFont(if (lang == Lang.BN) Lang.EN else Lang.BN), color = appColors.textSecondary)
            }
            IconButton(onClick = {
                val text = "$title\n\n${dua.arabic}\n\n${L10n.tr(lang, "উচ্চারণ", "Transliteration")}: $transliteration\n\n${L10n.tr(lang, "অর্থ", "Translation")}: $translation\n\n${L10n.tr(lang, "সূত্র", "Reference")}: $reference\n\nTazkiyah App"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(intent, L10n.tr(lang, "শেয়ার করুন", "Share")))
            }) {
                Icon(Icons.Filled.Share, "Share", tint = appColors.primary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (dua.arabic.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = appColors.primary.copy(alpha = 0.08f)
                        )
                    ) {
                        Text(
                            dua.arabic,
                            fontSize = 26.sp,
                            fontFamily = Amiri,
                            color = appColors.primary,
                            textAlign = TextAlign.Right,
                            style = TextStyle(textDirection = TextDirection.Rtl),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            lineHeight = 44.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (transliteration.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = appColors.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                L10n.tr(lang, "উচ্চারণ", "Transliteration"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = font,
                                color = appColors.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                transliteration,
                                fontSize = 15.sp,
                                fontFamily = font,
                                color = appColors.text,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }

            if (translation.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = appColors.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                L10n.tr(lang, "অর্থ", "Translation"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = font,
                                color = appColors.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                translation,
                                fontSize = 15.sp,
                                fontFamily = font,
                                color = appColors.text,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }

            if (reference.isNotBlank()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                appColors.surface2,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "📖 $reference",
                            fontSize = 12.sp,
                            fontFamily = font,
                            color = appColors.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        val text = "$title\n\n${dua.arabic}\n\n${L10n.tr(lang, "উচ্চারণ", "Transliteration")}: $transliteration\n\n${L10n.tr(lang, "অর্থ", "Translation")}: $translation\n\n${L10n.tr(lang, "সূত্র", "Reference")}: $reference"
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("dua", text))
                        Toast.makeText(context, L10n.tr(lang, "কপি করা হয়েছে", "Copied"), Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = appColors.primary)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(L10n.tr(lang, "কপি করুন", "Copy"), fontFamily = font)
                }
            }
        }
    }
}
