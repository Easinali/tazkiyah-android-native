package app.tazkiyah.prayer.ui.screens.hadith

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.HadithBook
import app.tazkiyah.prayer.data.model.HadithChapter
import app.tazkiyah.prayer.data.model.HadithItem
import app.tazkiyah.prayer.data.repository.HadithRepository
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont
import app.tazkiyah.prayer.ui.theme.uiLineHeight
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.launch

// Hadith data currently has only Bengali and English text — no Hindi, Urdu or
// Persian translation yet. When those three languages fall back to the
// English sentence, showing it in the Urdu Nastaliq / Hindi Devanagari
// display font looks stylistically mismatched, so the English fallback text
// uses a neutral font instead. This only affects hadith content itself
// (narrator, body, reference, chapter/book names); UI labels that do have
// real translations keep using uiFont(lang).
private fun hadithContentFont(lang: Lang, font: FontFamily): FontFamily =
    if (lang == Lang.HI || lang == Lang.UR || lang == Lang.FA) FontFamily.SansSerif else font

// The source API has Bengali, English and Urdu hadith text only (no Hindi or Persian).
// A hadith whose text really is Urdu must use the Urdu (Nastaliq) font; any other text
// shown under Hindi/Urdu/Persian is English and keeps the neutral font.
private fun hadithTextLang(lang: Lang, textLang: String): Lang = when {
    lang == Lang.BN -> Lang.BN
    lang == Lang.UR && textLang == "ur" -> Lang.UR
    else -> Lang.EN
}

@Composable
fun HadithScreen() {
    val context = LocalContext.current
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)

    var selectedBook by remember { mutableStateOf<HadithBook?>(null) }
    var selectedChapter by remember { mutableStateOf<HadithChapter?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val books = remember { HadithRepository.getBooks(context) }
    val featured = remember { HadithRepository.getVerifiedHadiths(context, "bukhari").take(1) }

    val viewLevel = when {
        selectedChapter != null && selectedBook != null -> 2
        selectedBook != null -> 1
        else -> 0
    }

    AnimatedContent(
        targetState = Triple(viewLevel, selectedBook?.id, selectedChapter?.chapterNo),
        transitionSpec = {
            val forward = targetState.first >= initialState.first
            (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { w ->
                if (forward) w / 10 else -w / 10
            }) togetherWith (fadeOut(tween(170)) + slideOutHorizontally(tween(200)) { w ->
                if (forward) -w / 12 else w / 12
            })
        },
        label = "hadith_nav"
    ) { (level, _, _) ->
        if (level == 2 && selectedChapter != null && selectedBook != null) {
            ChapterHadithsScreen(
                book = selectedBook!!,
                chapter = selectedChapter!!,
                onBack = { selectedChapter = null }
            )
        } else if (level == 1 && selectedBook != null) {
            HadithBookScreen(
                book = selectedBook!!,
                onBack = { selectedBook = null },
                onSelectChapter = { chapter -> selectedChapter = chapter }
            )
        } else {
            val filteredBooks = remember(searchQuery) {
                if (searchQuery.isBlank()) books
                else books.filter {
                    it.nameBn.contains(searchQuery) ||
                        it.nameEn.contains(searchQuery, ignoreCase = true) ||
                        it.authorBn.contains(searchQuery)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(appColors.bg),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        L10n.tr(lang, "হাদিস গ্রন্থ", "Hadith Collections"),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = font,
                        color = appColors.text,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp)
                    )
                    Text(
                        L10n.tr(lang, "কুতুবুস সিত্তাহ — ছয়টি বিশুদ্ধ হাদিস গ্রন্থ", "Kutub al-Sittah — The Six Canonical Hadith Books"),
                        fontSize = 13.sp,
                        fontFamily = font,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        placeholder = {
                            Text(
                                L10n.tr(lang, "গ্রন্থ বা লেখকের নাম খুঁজুন...", "Search book or author..."),
                                fontSize = 13.sp,
                                fontFamily = font
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = appColors.textSecondary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = L10n.tr(lang, "মুছুন", "Clear"), tint = appColors.textSecondary)
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = appColors.primary,
                            unfocusedBorderColor = appColors.border,
                            focusedContainerColor = appColors.surface,
                            unfocusedContainerColor = appColors.surface
                        ),
                        singleLine = true
                    )
                }

                if (featured.isNotEmpty() && searchQuery.isBlank()) {
                    item {
                        val h = featured.first()
                        val featuredNarrator = if (lang != Lang.BN && h.narratorEn.isNotBlank()) h.narratorEn else h.narratorBn
                        val featuredText = if (lang != Lang.BN && h.en.isNotBlank()) h.en else h.bn
                        val featuredRef = if (lang != Lang.BN && h.referenceEn.isNotBlank()) h.referenceEn else h.referenceBn
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = appColors.primary.copy(alpha = 0.08f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .background(appColors.primary.copy(0.15f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            L10n.tr(lang, "আজকের হাদিস", "Hadith of the Day"),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = font,
                                            color = appColors.primary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                if (h.ar.isNotBlank()) {
                                    Text(
                                        h.ar,
                                        fontSize = 19.sp,
                                        fontFamily = Amiri,
                                        color = appColors.primary,
                                        textAlign = TextAlign.Right,
                                        style = TextStyle(textDirection = TextDirection.Rtl),
                                        modifier = Modifier.fillMaxWidth(),
                                        lineHeight = 32.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                if (featuredNarrator.isNotBlank()) {
                                    Text(
                                        featuredNarrator,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = hadithContentFont(lang, font),
                                        color = appColors.textSecondary
                                    )
                                }
                                Text(featuredText, fontSize = 13.sp, fontFamily = hadithContentFont(lang, font), color = appColors.text, lineHeight = uiLineHeight(lang, 13f))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(featuredRef, fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary)
                            }
                        }
                    }
                }

                items(filteredBooks) { book ->
                    HadithBookCard(book = book, onClick = { selectedBook = book })
                }
            }
        }
    }
}

@Composable
fun HadithBookCard(book: HadithBook, onClick: () -> Unit) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)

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
                    .size(52.dp)
                    .background(appColors.primary.copy(alpha = 0.12f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    book.iconText,
                    fontSize = 20.sp,
                    fontFamily = Amiri,
                    color = appColors.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (lang == Lang.BN) book.nameBn else L10n.tr(lang, book.nameBn, book.nameEn),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.text
                )
                if (lang == Lang.BN) {
                    Text(book.authorBn, fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary, modifier = Modifier.padding(top = 2.dp))
                }
                Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BookChip(
                        if (lang == Lang.BN) "${book.totalHadithsBn} হাদিস" else "${book.totalHadiths} ${L10n.tr(lang, "হাদিস", "Hadiths")}",
                        appColors,
                        font
                    )
                    BookChip(
                        if (lang == Lang.BN) "${book.totalChaptersBn} অধ্যায়" else "${book.totalChapters} ${L10n.tr(lang, "অধ্যায়", "Chapters")}",
                        appColors,
                        font
                    )
                }
            }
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
fun HadithBookScreen(
    book: HadithBook,
    onBack: () -> Unit,
    onSelectChapter: (HadithChapter) -> Unit
) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    BackHandler { onBack() }

    val chapters = remember(book.id) { HadithRepository.getChaptersForBook(context, book.id) }

    var searchHadithNumber by remember { mutableStateOf("") }
    var searchedResult by remember { mutableStateOf<HadithItem?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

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
                Text(if (lang == Lang.BN) book.nameBn else book.nameEn, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.text)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.primary.copy(0.07f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            if (lang == Lang.BN) (book.descriptionBn.ifBlank { book.description }) else "${book.nameEn} (${book.gradeEn})",
                            fontSize = 13.sp,
                            fontFamily = hadithContentFont(lang, font),
                            color = appColors.text,
                            lineHeight = uiLineHeight(lang, 13f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BookChip(if (lang == Lang.BN) "${book.totalHadithsBn} হাদিস" else "${book.totalHadiths} ${L10n.tr(lang, "হাদিস", "Hadiths")}", appColors, font)
                            BookChip(if (lang == Lang.BN) "${book.totalChaptersBn} অধ্যায়" else "${book.totalChapters} ${L10n.tr(lang, "অধ্যায়", "Chapters")}", appColors, font)
                            BookChip(if (lang == Lang.BN) book.gradeBn else book.gradeEn, appColors, font)
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            L10n.tr(lang, "হাদিস নম্বর দিয়ে খুঁজুন", "Search Hadith by Number"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = font,
                            color = appColors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = searchHadithNumber,
                                onValueChange = { searchHadithNumber = it },
                                modifier = Modifier.weight(1f),
                                placeholder = {
                                    Text(L10n.tr(lang, "যেমন: 1, 13, 2564", "e.g., 1, 13, 2564"), fontSize = 13.sp, fontFamily = font)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    val num = searchHadithNumber.toIntOrNull()
                                    if (num != null) {
                                        isSearching = true
                                        searchError = null
                                        coroutineScope.launch {
                                            val res = HadithRepository.searchHadithByNumber(context, book, num, lang)
                                            isSearching = false
                                            res.onSuccess { searchedResult = it }
                                            res.onFailure {
                                                searchError = L10n.tr(
                                                    lang,
                                                    "হাদিস নং $num পাওয়া যায়নি বা ইন্টারনেট সংযোগ নেই।",
                                                    "Hadith #$num was not found or internet is unavailable."
                                                )
                                            }
                                        }
                                    }
                                }),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val num = searchHadithNumber.toIntOrNull()
                                    if (num != null) {
                                        isSearching = true
                                        searchError = null
                                        coroutineScope.launch {
                                            val res = HadithRepository.searchHadithByNumber(context, book, num, lang)
                                            isSearching = false
                                            res.onSuccess { searchedResult = it }
                                            res.onFailure {
                                                searchError = L10n.tr(
                                                    lang,
                                                    "হাদিস নং $num পাওয়া যায়নি বা ইন্টারনেট সংযোগ নেই।",
                                                    "Hadith #$num was not found or internet is unavailable."
                                                )
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)
                            ) {
                                if (isSearching) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(L10n.tr(lang, "খুঁজুন", "Find"), fontFamily = font)
                                }
                            }
                        }

                        if (searchError != null) {
                            Text(searchError!!, fontSize = 11.sp, fontFamily = font, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }

            if (searchedResult != null) {
                item {
                    Text(L10n.tr(lang, "অনুসন্ধানের ফলাফল:", "Search Result:"), fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.primary)
                    HadithCard(item = searchedResult!!, appColors = appColors, context = context)
                }
            }

            item {
                Text(
                    "${L10n.tr(lang, "সকল অধ্যায় ব্রাউজ করুন", "Browse Chapters")} (${chapters.size} ${L10n.tr(lang, "অধ্যায়", "Chapters")})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.text,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(chapters) { chapter ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectChapter(chapter) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(appColors.primary.copy(0.12f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${chapter.chapterNo}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = appColors.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (lang != Lang.BN && chapter.nameEn.isNotBlank()) chapter.nameEn else chapter.nameBn,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = hadithContentFont(lang, font),
                                color = appColors.text,
                                lineHeight = uiLineHeight(lang, 14f)
                            )
                            if (chapter.hadithRange.isNotBlank()) {
                                Text(
                                    "${L10n.tr(lang, "হাদিস:", "Hadiths:")} ${chapter.hadithRange}",
                                    fontSize = 11.sp,
                                    fontFamily = font,
                                    color = appColors.primary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = appColors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterHadithsScreen(
    book: HadithBook,
    chapter: HadithChapter,
    onBack: () -> Unit
) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    BackHandler { onBack() }

    var hadiths by remember { mutableStateOf<List<HadithItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var arabicFontSize by remember { mutableFloatStateOf(20f) }

    fun loadHadiths() {
        isLoading = true
        errorMessage = null
        coroutineScope.launch {
            val res = HadithRepository.fetchChapterHadiths(context, book, chapter, lang)
            isLoading = false
            res.onSuccess { hadiths = it }
            res.onFailure {
                errorMessage = L10n.tr(
                    lang,
                    "ইন্টারনেট সংযোগ পাওয়া যায়নি। অনুগ্রহ করে সংযোগ পরীক্ষা করুন।",
                    "Internet connection unavailable. Please check your connection and retry."
                )
            }
        }
    }

    LaunchedEffect(book.id, chapter.chapterNo, lang) {
        loadHadiths()
    }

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
                    if (lang != Lang.BN && chapter.nameEn.isNotBlank()) chapter.nameEn else chapter.nameBn,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.text
                )
                Text(
                    if (lang == Lang.BN) "${book.nameBn} • অধ্যায় ${chapter.chapterNo}" else "${book.nameEn} • ${L10n.tr(lang, "অধ্যায়", "Chapter")} ${chapter.chapterNo}",
                    fontSize = 11.sp,
                    fontFamily = font,
                    color = appColors.textSecondary
                )
            }
            IconButton(onClick = { if (arabicFontSize > 16f) arabicFontSize -= 2f }) {
                Text("A-", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = appColors.primary)
            }
            IconButton(onClick = { if (arabicFontSize < 32f) arabicFontSize += 2f }) {
                Text("A+", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = appColors.primary)
            }
        }

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = appColors.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(L10n.tr(lang, "হাদিস লোড হচ্ছে...", "Loading Hadiths..."), fontFamily = font, color = appColors.textSecondary, fontSize = 13.sp)
                    }
                }
            }
            errorMessage != null && hadiths.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.CloudOff, contentDescription = null, tint = appColors.textSecondary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            errorMessage!!,
                            fontSize = 14.sp,
                            fontFamily = font,
                            color = appColors.text,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { loadHadiths() },
                            colors = ButtonDefaults.buttonColors(containerColor = appColors.primary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(L10n.tr(lang, "পুনরায় চেষ্টা করুন", "Retry"), fontFamily = font)
                        }
                    }
                }
            }
            hadiths.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(L10n.tr(lang, "এই অধ্যায়ে কোনো হাদিস পাওয়া যায়নি।", "No hadiths found in this chapter."), fontFamily = font, color = appColors.textSecondary)
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(hadiths) { hadith ->
                        HadithCard(
                            item = hadith,
                            arabicSize = arabicFontSize,
                            appColors = appColors,
                            context = context
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HadithCard(
    item: HadithItem,
    arabicSize: Float = 20f,
    appColors: app.tazkiyah.prayer.ui.theme.CustomColors,
    context: Context
) {
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    var copied by remember { mutableStateOf(false) }

    val narrator = if (lang != Lang.BN && item.narratorEn.isNotBlank()) item.narratorEn else item.narratorBn
    val body = if (lang != Lang.BN && item.en.isNotBlank()) item.en else item.bn.ifBlank { item.en }
    val ref = if (lang != Lang.BN && item.referenceEn.isNotBlank()) item.referenceEn else item.referenceBn
    val bookName = if (lang == Lang.BN) item.bookNameBn else item.bookNameEn

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = appColors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(appColors.primary.copy(0.12f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        "${L10n.tr(lang, "হাদিস নং", "Hadith #")} ${item.hadithNumber}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = font,
                        color = appColors.primary
                    )
                }
                Row {
                    IconButton(
                        onClick = {
                            val text = "${item.ar}\n\n$narrator\n$body\n\n$ref"
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("hadith", text))
                            copied = true
                            Toast.makeText(context, L10n.tr(lang, "হাদিস কপি করা হয়েছে", "Hadith copied"), Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                            contentDescription = "Copy",
                            tint = if (copied) appColors.primary else appColors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val text = "[$bookName - ${L10n.tr(lang, "হাদিস নং", "Hadith #")} ${item.hadithNumber}]\n\n${item.ar}\n\n$narrator\n$body\n\n$ref\n\nTazkiyah App"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(intent, L10n.tr(lang, "শেয়ার করুন", "Share")))
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = appColors.textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (item.ar.isNotBlank()) {
                Text(
                    item.ar,
                    fontSize = arabicSize.sp,
                    fontFamily = Amiri,
                    color = appColors.primary,
                    textAlign = TextAlign.Right,
                    style = TextStyle(textDirection = TextDirection.Rtl),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    lineHeight = (arabicSize * 1.6f).sp
                )
            }

            if (narrator.isNotBlank()) {
                Text(
                    narrator,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = uiFont(hadithTextLang(lang, item.textLang)),
                    color = appColors.textSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            val bodyLang = hadithTextLang(lang, item.textLang)
            Text(body, fontSize = 14.sp, fontFamily = uiFont(bodyLang), color = appColors.text, lineHeight = uiLineHeight(bodyLang, 14f))

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(ref, fontSize = 11.sp, fontFamily = hadithContentFont(lang, font), color = appColors.textSecondary)
                Text(item.grade, fontSize = 11.sp, fontFamily = font, fontWeight = FontWeight.Bold, color = appColors.primary)
            }
        }
    }
}

@Composable
private fun BookChip(text: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors, font: androidx.compose.ui.text.font.FontFamily) {
    Box(
        modifier = Modifier
            .background(appColors.primary.copy(0.08f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, fontSize = 10.sp, fontFamily = font, color = appColors.primary, fontWeight = FontWeight.Medium)
    }
}
