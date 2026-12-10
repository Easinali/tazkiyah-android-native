package app.tazkiyah.prayer.ui.screens.quran

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import app.tazkiyah.prayer.data.local.QuranProgressStore
import app.tazkiyah.prayer.data.model.Surah
import app.tazkiyah.prayer.data.model.Verse
import app.tazkiyah.prayer.data.repository.QuranVerseRepository
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.QuranFont
import app.tazkiyah.prayer.ui.theme.uiFont
import app.tazkiyah.prayer.ui.theme.uiLineHeight
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

private val FATIHA_EN = listOf(
    "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
    "[All] praise is [due] to Allah, Lord of the worlds -",
    "The Entirely Merciful, the Especially Merciful,",
    "Sovereign of the Day of Recompense.",
    "It is You we worship and You we ask for help.",
    "Guide us to the straight path -",
    "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray."
)

@Composable
fun SurahDetailScreen(
    surah: Surah,
    onBack: () -> Unit,
    initialAyah: Int = 1,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current

    BackHandler { onBack() }

    val listState = rememberLazyListState()
    var didInitialScroll by remember(surah.number) { mutableStateOf(false) }
    // Reading the version makes bookmark / pin icons refresh after each toggle.
    val progressVersion = QuranProgressStore.version

    var verses by remember { mutableStateOf<List<Verse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var englishNotice by remember { mutableStateOf<String?>(null) }
    var arabicFontSize by remember { mutableFloatStateOf(24f) }

    var isPlaying by remember { mutableStateOf(false) }
    var isAudioBuffering by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    val prefs = remember { context.getSharedPreferences("tazkiyah_prefs", Context.MODE_PRIVATE) }
    var quranFont by remember { mutableStateOf(QuranFont.fromId(prefs.getString("quran_arabic_font", null))) }

    // Keyed on surah number: a released MediaPlayer must not be reused for the next surah.
    val mediaPlayer = remember(surah.number) {
        MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
        }
    }

    DisposableEffect(surah.number) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {}
        }
    }

    // Jump to the requested ayah (Continue reading / pinned / bookmark) once the verses are loaded.
    LaunchedEffect(isLoading, verses.size) {
        if (!isLoading && verses.isNotEmpty() && !didInitialScroll) {
            if (initialAyah > 1) {
                listState.scrollToItem((initialAyah - 1).coerceIn(0, verses.size - 1))
            }
            didInitialScroll = true
        }
    }

    // Remember where the reader is: the first visible ayah becomes "last read".
    val firstVisibleIndex by remember { derivedStateOf { listState.firstVisibleItemIndex } }
    LaunchedEffect(firstVisibleIndex, didInitialScroll) {
        if (didInitialScroll) {
            verses.getOrNull(firstVisibleIndex)?.let { v ->
                QuranProgressStore.setLastRead(context, QuranProgressStore.Position(surah.number, v.num))
            }
        }
    }

    // Always loads 100% offline bundled Arabic + Bengali; if English is active,
    // loads verified Fatiha EN offline or fetches/caches Sahih International (en.sahih).
    LaunchedEffect(surah.number, lang) {
        isLoading = true
        englishNotice = null
        withContext(Dispatchers.IO) {
            val bundled = QuranVerseRepository.getVersesForSurah(context, surah.number)
            val finalVerses: List<Verse>
            var notice: String? = null

            if (lang != Lang.BN) {
                val transList = loadOrFetchTranslatedSurah(context, surah.number, lang)
                if (transList != null && transList.size == bundled.size) {
                    finalVerses = bundled.mapIndexed { idx, v -> v.copy(en = transList[idx]) }
                } else if (lang == Lang.EN && surah.number == 1) {
                    finalVerses = bundled.mapIndexed { idx, v ->
                        v.copy(en = FATIHA_EN.getOrElse(idx) { v.bn })
                    }
                } else {
                    val enFallback = if (lang != Lang.EN) loadOrFetchTranslatedSurah(context, surah.number, Lang.EN) else null
                    if (enFallback != null && enFallback.size == bundled.size) {
                        finalVerses = bundled.mapIndexed { idx, v -> v.copy(en = enFallback[idx]) }
                    } else {
                        finalVerses = bundled
                        notice = L10n.tr(
                            lang,
                            "অফলাইন মোড: অনুবাদ লোড করতে ইন্টারনেট প্রয়োজন; আরবি ও অফলাইন বাংলা দেখানো হচ্ছে।",
                            "Offline mode: translation loads when online; showing Arabic & offline Bengali."
                        )
                    }
                }
            } else {
                finalVerses = bundled
            }

            // Surah Al-Fatiha: Bismillah IS Ayah 1, so it must be shown as
            // verse 1 (total 7). Do NOT drop it. In every other surah the
            // bundled verses do not contain Bismillah as a verse — it is
            // shown separately as the header below (except Surah 9).
            val displayVerses = finalVerses

            withContext(Dispatchers.Main) {
                verses = displayVerses
                englishNotice = notice
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = L10n.tr(lang, "পিছনে", "Back"),
                        tint = colors.text
                    )
                }

                val typeLabel = if (lang == Lang.BN) {
                    surah.type
                } else {
                    if (surah.type.contains("মাক্কী")) L10n.tr(lang, "মাক্কী", "Makki") else L10n.tr(lang, "মাদানী", "Madani")
                }

                Column {
                    Text(
                        text = if (lang == Lang.BN) surah.nameBn else surah.nameEn,
                        color = colors.text,
                        fontFamily = font,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = if (lang == Lang.BN) {
                            "${surah.nameEn} • $typeLabel • ${surah.totalAyahBn} আয়াত"
                        } else {
                            "${surah.nameAr} • $typeLabel • ${surah.totalAyah} ${L10n.tr(lang, "আয়াত", "Ayahs")}"
                        },
                        color = colors.textSecondary,
                        fontFamily = font,
                        fontSize = 11.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = { if (arabicFontSize > 18f) arabicFontSize -= 2f },
                    modifier = Modifier.size(32.dp)
                ) {
                    Text("A-", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                }

                IconButton(
                    onClick = { if (arabicFontSize < 38f) arabicFontSize += 2f },
                    modifier = Modifier.size(32.dp)
                ) {
                    Text("A+", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                }

                IconButton(
                    onClick = { showInfoDialog = true },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Info",
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = {
                        if (isPlaying) {
                            try {
                                mediaPlayer.pause()
                                isPlaying = false
                            } catch (_: Exception) {}
                        } else {
                            Toast.makeText(
                                context,
                                L10n.tr(lang, "অনলাইন অডিও তিলাওয়াত লোড হচ্ছে (ইন্টারনেট প্রয়োজন)", "Loading online recitation (internet required)"),
                                Toast.LENGTH_SHORT
                            ).show()
                            isAudioBuffering = true
                            val audioUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/${surah.number}.mp3"
                            try {
                                mediaPlayer.reset()
                                mediaPlayer.setDataSource(audioUrl)
                                mediaPlayer.prepareAsync()
                                mediaPlayer.setOnPreparedListener {
                                    isAudioBuffering = false
                                    mediaPlayer.start()
                                    isPlaying = true
                                }
                                mediaPlayer.setOnCompletionListener {
                                    isPlaying = false
                                }
                                mediaPlayer.setOnErrorListener { _, _, _ ->
                                    isAudioBuffering = false
                                    isPlaying = false
                                    Toast.makeText(
                                        context,
                                        L10n.tr(lang, "অডিও তিলাওয়াত প্লে করা সম্ভব হয়নি (ইন্টারনেট সংযোগ চেক করুন)", "Could not play audio (check internet connection)"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    true
                                }
                            } catch (e: Exception) {
                                isAudioBuffering = false
                            }
                        }
                    },
                    modifier = Modifier
                        .size(34.dp)
                        .background(colors.primary, CircleShape)
                ) {
                    if (isAudioBuffering) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Play Audio",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Arabic Quran Script / Font Selector (Amiri, IndoPak, Uthmani)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = L10n.tr(lang, "আরবি ফন্ট:", "Script:"),
                fontSize = 11.sp,
                fontFamily = font,
                color = colors.textSecondary,
                fontWeight = FontWeight.Medium
            )
            QuranFont.entries.forEach { option ->
                val selected = quranFont == option
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) colors.primary else colors.surface2)
                        .border(
                            width = 1.dp,
                            color = if (selected) colors.primary else colors.border,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            quranFont = option
                            prefs.edit().putString("quran_arabic_font", option.id).apply()
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = L10n.tr(lang, option.labelBn, option.labelEn),
                        fontSize = 11.sp,
                        fontFamily = font,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color.White else colors.text
                    )
                }
            }
        }

        // Bismillah header for all surahs except At-Tawbah (9, no Bismillah)
        // and Al-Fatiha (1, where Bismillah is already Ayah 1 in the list).
        if (surah.number != 9 && surah.number != 1) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                    fontSize = 22.sp,
                    fontFamily = quranFont.fontFamily,
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )
            }
        }

        if (englishNotice != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface2)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = englishNotice!!,
                    color = colors.textSecondary,
                    fontFamily = font,
                    fontSize = 11.sp
                )
            }
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = colors.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = L10n.tr(lang, "সূরা লোড হচ্ছে...", "Loading Surah..."),
                            color = colors.textSecondary,
                            fontFamily = font,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 6.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(verses) { verse ->
                        val position = QuranProgressStore.Position(surah.number, verse.num)
                        // progressVersion is read so this row recomposes after a toggle.
                        val bookmarked = progressVersion >= 0 && QuranProgressStore.isBookmarked(context, position)
                        val pinned = progressVersion >= 0 && QuranProgressStore.isPinned(context, position)
                        VerseCard(
                            verse = verse,
                            surah = surah,
                            arabicSize = arabicFontSize,
                            arabicFont = quranFont.fontFamily,
                            context = context,
                            isBookmarked = bookmarked,
                            isPinned = pinned,
                            onToggleBookmark = { QuranProgressStore.toggleBookmark(context, position) },
                            onTogglePin = { QuranProgressStore.togglePinned(context, position) }
                        )
                    }
                }
            }
        }
    }

    if (showInfoDialog) {
        val extra = QuranVerseRepository.extraInfo[surah.number]
        val typeLabel = if (lang == Lang.BN) {
            surah.type
        } else {
            if (surah.type.contains("মাক্কী")) "Makki" else "Madani"
        }
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text(L10n.tr(lang, "ঠিক আছে", "OK"), color = colors.primary, fontFamily = font)
                }
            },
            title = {
                Text(
                    text = if (lang == Lang.BN) "${surah.nameBn}-এর পরিচিতি" else "About ${surah.nameEn}",
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                    color = colors.text
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (extra != null && lang == Lang.BN) {
                        Text(
                            text = "অবতরণ ক্রম: ${SolarCalculationEngine.toBnNumber(extra.revelationOrder)} • রুকূ': ${SolarCalculationEngine.toBnNumber(extra.rukus)}",
                            color = colors.primary,
                            fontFamily = font,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text("নামকরণ: ${extra.namingReason}", color = colors.text, fontFamily = font, fontSize = 13.sp)
                        Text("মূল বিষয়বস্তু: ${extra.theme}", color = colors.textSecondary, fontFamily = font, fontSize = 12.sp)
                        Text("ফজিলত: ${extra.virtue}", color = colors.textSecondary, fontFamily = font, fontSize = 12.sp)
                    } else {
                        Text(
                            text = L10n.tr(
                                lang,
                                "সূরা ${surah.nameBn} পবিত্র কুরআনের ${surah.numberBn}তম সূরা। এতে মোট ${surah.totalAyahBn}টি আয়াত রয়েছে এবং এটি $typeLabel সূরা।",
                                "Surah ${surah.nameEn} is Surah #${surah.number} of the Holy Quran. It has ${surah.totalAyah} verses and is classified as $typeLabel."
                            ),
                            color = colors.text,
                            fontFamily = font,
                            fontSize = 13.sp
                        )
                    }
                }
            },
            containerColor = colors.surface
        )
    }
}

@Composable
fun VerseCard(
    verse: Verse,
    surah: Surah,
    arabicSize: Float = 24f,
    arabicFont: FontFamily = Amiri,
    context: Context,
    isBookmarked: Boolean = false,
    isPinned: Boolean = false,
    onToggleBookmark: () -> Unit = {},
    onTogglePin: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val transText = if (lang != Lang.BN && verse.en.isNotBlank()) verse.en else verse.bn
    val transFont = if (lang != Lang.BN && verse.en.isNotBlank()) uiFont(lang) else uiFont(Lang.BN)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.primaryLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (lang == Lang.BN) SolarCalculationEngine.toBnNumber(verse.num) else "${verse.num}",
                    color = colors.primary,
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Row {
                IconButton(onClick = onTogglePin, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Filled.PushPin,
                        contentDescription = L10n.tr(lang, "পিন করুন", "Pin"),
                        tint = if (isPinned) colors.primary else colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(onClick = onToggleBookmark, modifier = Modifier.size(28.dp)) {
                    Icon(
                        if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = L10n.tr(lang, "বুকমার্ক", "Bookmark"),
                        tint = if (isBookmarked) colors.primary else colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = {
                        val surahRef = if (lang == Lang.BN) "সূরা ${surah.nameBn}: ${verse.num}" else "${surah.nameEn}: ${verse.num}"
                        val text = "${verse.ar}\n\n$transText\n\n[$surahRef]"
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("verse", text))
                        Toast.makeText(context, L10n.tr(lang, "আয়াত কপি করা হয়েছে", "Ayah copied"), Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = colors.textSecondary, modifier = Modifier.size(15.dp))
                }

                IconButton(
                    onClick = {
                        val surahRef = if (lang == Lang.BN) "সূরা ${surah.nameBn} (${surah.nameEn}): আয়াত ${verse.num}" else "Surah ${surah.nameEn}: Ayah ${verse.num}"
                        val text = "${verse.ar}\n\n$transText\n\n[$surahRef]\n\nTazkiyah App"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(intent, L10n.tr(lang, "শেয়ার করুন", "Share")))
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Share", tint = colors.textSecondary, modifier = Modifier.size(15.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = verse.ar,
            color = colors.text,
            fontSize = arabicSize.sp,
            fontFamily = arabicFont,
            textAlign = TextAlign.Right,
            style = TextStyle(textDirection = TextDirection.Rtl),
            lineHeight = (arabicSize * 1.65f).sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = transText,
            color = colors.textSecondary,
            fontFamily = transFont,
            fontSize = 14.sp,
            lineHeight = uiLineHeight(lang, 14f)
        )
    }
}

private fun loadOrFetchTranslatedSurah(context: Context, surahNumber: Int, lang: Lang): List<String>? {
    val edition = when (lang) {
        Lang.EN -> "en.sahih"
        Lang.HI -> "hi.hindi"
        Lang.UR -> "ur.jalandhry"
        Lang.FA -> "fa.makarem"
        Lang.BN -> return null
    }
    val prefs = context.getSharedPreferences("quran_en_cache", Context.MODE_PRIVATE)
    val cacheKey = if (lang == Lang.EN) "surah_$surahNumber" else "surah_${lang.code}_$surahNumber"
    val cached = prefs.getString(cacheKey, null)
    if (cached != null) {
        return try {
            val arr = JSONArray(cached)
            List(arr.length()) { idx -> arr.getString(idx) }
        } catch (_: Exception) {
            null
        }
    }

    var conn: HttpURLConnection? = null
    return try {
        val url = URL("https://api.alquran.cloud/v1/surah/$surahNumber/$edition")
        conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        if (conn.responseCode in 200..299) {
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val ayahs = JSONObject(body).getJSONObject("data").getJSONArray("ayahs")
            val list = List(ayahs.length()) { idx -> ayahs.getJSONObject(idx).getString("text") }
            val cacheArr = JSONArray(list)
            prefs.edit().putString(cacheKey, cacheArr.toString()).apply()
            list
        } else null
    } catch (_: Exception) {
        null
    } finally {
        conn?.disconnect()
    }
}
