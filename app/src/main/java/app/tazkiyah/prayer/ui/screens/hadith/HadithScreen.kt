package app.tazkiyah.prayer.ui.screens.hadith

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.model.HadithBook
import app.tazkiyah.prayer.data.model.HadithChapter
import app.tazkiyah.prayer.data.model.HadithItem
import app.tazkiyah.prayer.data.repository.HadithRepository
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import kotlinx.coroutines.launch

@Composable
fun HadithScreen() {
    val context = LocalContext.current
    val appColors = LocalAppColors.current

    var selectedBook by remember { mutableStateOf<HadithBook?>(null) }
    var selectedChapter by remember { mutableStateOf<HadithChapter?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val books = remember { HadithRepository.getBooks(context) }
    val featured = remember { HadithRepository.getVerifiedHadiths(context, "bukhari").take(1) }

    if (selectedChapter != null && selectedBook != null) {
        ChapterHadithsScreen(
            book = selectedBook!!,
            chapter = selectedChapter!!,
            onBack = { selectedChapter = null }
        )
    } else if (selectedBook != null) {
        HadithBookScreen(
            book = selectedBook!!,
            onBack = { selectedBook = null },
            onSelectChapter = { chapter -> selectedChapter = chapter }
        )
    } else {
        // Books Overview List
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
                    "হাদিস গ্রন্থ",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = HindSiliguri,
                    color = appColors.text,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp)
                )
                Text(
                    "কুতুবুস সিত্তাহ — ছয়টি বিশুদ্ধ হাদিস গ্রন্থ",
                    fontSize = 13.sp,
                    fontFamily = HindSiliguri,
                    color = appColors.textSecondary,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)
                )

                // Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    placeholder = { Text("গ্রন্থ বা লেখকের নাম খুঁজুন...", fontSize = 13.sp, fontFamily = HindSiliguri) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = appColors.textSecondary) },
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

            // Featured Hadith Card
            if (featured.isNotEmpty() && searchQuery.isBlank()) {
                item {
                    val h = featured.first()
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
                                    Text("আজকের হাদিস", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.primary)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (h.ar.isNotBlank()) {
                                Text(
                                    h.ar,
                                    fontSize = 19.sp,
                                    fontFamily = Amiri,
                                    color = appColors.primary,
                                    textAlign = TextAlign.End,
                                    style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
                                    modifier = Modifier.fillMaxWidth(),
                                    lineHeight = 32.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            if (h.narratorBn.isNotBlank()) {
                                Text(
                                    h.narratorBn,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = HindSiliguri,
                                    color = appColors.textSecondary
                                )
                            }
                            Text(h.bn, fontSize = 13.sp, fontFamily = HindSiliguri, color = appColors.text, lineHeight = 20.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(h.referenceBn, fontSize = 11.sp, fontFamily = HindSiliguri, color = appColors.textSecondary)
                        }
                    }
                }
            }

            // Books List
            items(filteredBooks) { book ->
                HadithBookCard(book = book, onClick = { selectedBook = book })
            }
        }
    }
}

@Composable
fun HadithBookCard(book: HadithBook, onClick: () -> Unit) {
    val appColors = LocalAppColors.current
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
                    style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(book.nameBn, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.text)
                Text(book.nameEn, fontSize = 12.sp, color = appColors.primary)
                Text(book.authorBn, fontSize = 11.sp, fontFamily = HindSiliguri, color = appColors.textSecondary, modifier = Modifier.padding(top = 2.dp))
                Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BookChip("${book.totalHadithsBn} হাদিস", appColors)
                    BookChip("${book.totalChaptersBn} অধ্যায়", appColors)
                    BookChip(book.gradeEn, appColors)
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
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val chapters = remember(book.id) { HadithRepository.getChaptersForBook(context, book.id) }
    val localHadiths = remember(book.id) { HadithRepository.getVerifiedHadiths(context, book.id) }

    var searchHadithNumber by remember { mutableStateOf("") }
    var searchedResult by remember { mutableStateOf<HadithItem?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
        // Top App Bar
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
                Text(book.nameBn, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.text)
                Text(book.nameEn, fontSize = 12.sp, color = appColors.textSecondary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Book Info Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.primary.copy(0.07f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(book.descriptionBn.ifBlank { book.description }, fontSize = 13.sp, fontFamily = HindSiliguri, color = appColors.text, lineHeight = 20.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BookChip("${book.totalHadithsBn} হাদিস", appColors)
                            BookChip("${book.totalChaptersBn} অধ্যায়", appColors)
                            BookChip(book.gradeEn, appColors)
                        }
                    }
                }
            }

            // Search Hadith by Number Box
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("হাদিস নম্বর দিয়ে খুঁজুন", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.textSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = searchHadithNumber,
                                onValueChange = { searchHadithNumber = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("যেমন: 1, 13, 2564", fontSize = 13.sp, fontFamily = HindSiliguri) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    val num = searchHadithNumber.toIntOrNull()
                                    if (num != null) {
                                        isSearching = true
                                        searchError = null
                                        coroutineScope.launch {
                                            val res = HadithRepository.searchHadithByNumber(context, book, num)
                                            isSearching = false
                                            res.onSuccess { searchedResult = it }
                                            res.onFailure { searchError = "হাদিস নং $num পাওয়া যায়নি বা ইন্টারনেট সংযোগ নেই।" }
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
                                            val res = HadithRepository.searchHadithByNumber(context, book, num)
                                            isSearching = false
                                            res.onSuccess { searchedResult = it }
                                            res.onFailure { searchError = "হাদিস নং $num পাওয়া যায়নি বা ইন্টারনেট সংযোগ নেই।" }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)
                            ) {
                                if (isSearching) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Text("খুঁজুন", fontFamily = HindSiliguri)
                                }
                            }
                        }

                        if (searchError != null) {
                            Text(searchError!!, fontSize = 11.sp, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }

            // Searched Single Hadith Result
            if (searchedResult != null) {
                item {
                    Text("অনুসন্ধানের ফলাফল:", fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.primary)
                    HadithCard(item = searchedResult!!, appColors = appColors, context = context)
                }
            }

            // Local Verified Hadiths (Offline Guaranteed)
            if (localHadiths.isNotEmpty()) {
                item {
                    Text(
                        "নির্বাচিত হাদিস (১০০% অফলাইনে সংরক্ষিত)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = HindSiliguri,
                        color = appColors.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(localHadiths) { hadith ->
                    HadithCard(item = hadith, appColors = appColors, context = context)
                }
            }

            // Chapter Navigation List
            item {
                Text(
                    "সকল অধ্যায় ব্রাউজ করুন (${chapters.size}টি অধ্যায়)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = HindSiliguri,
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
                            Text(chapter.nameBn, fontSize = 14.sp, fontWeight = FontWeight.Medium, fontFamily = HindSiliguri, color = appColors.text, lineHeight = 19.sp)
                            if (chapter.nameEn.isNotBlank()) {
                                Text(chapter.nameEn, fontSize = 11.sp, color = appColors.textSecondary)
                            }
                            if (chapter.hadithRange.isNotBlank()) {
                                Text("হাদিস: ${chapter.hadithRange}", fontSize = 11.sp, fontFamily = HindSiliguri, color = appColors.primary)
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
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var hadiths by remember { mutableStateOf<List<HadithItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var arabicFontSize by remember { mutableFloatStateOf(20f) }

    fun loadHadiths() {
        isLoading = true
        errorMessage = null
        coroutineScope.launch {
            val res = HadithRepository.fetchChapterHadiths(context, book, chapter)
            isLoading = false
            res.onSuccess { hadiths = it }
            res.onFailure { err ->
                errorMessage = err.message ?: "ইন্টারনেট সংযোগ পাওয়া যায়নি। অনুগ্রহ করে সংযোগ পরীক্ষা করুন।"
            }
        }
    }

    LaunchedEffect(book.id, chapter.chapterNo) {
        loadHadiths()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
        // Top App Bar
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
                Text(chapter.nameBn, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.text)
                Text("${book.nameBn} • অধ্যায় ${chapter.chapterNo}", fontSize = 11.sp, fontFamily = HindSiliguri, color = appColors.textSecondary)
            }
            // Font size adjust buttons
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
                        Text("হাদিস লোড হচ্ছে...", fontFamily = HindSiliguri, color = appColors.textSecondary, fontSize = 13.sp)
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
                            fontFamily = HindSiliguri,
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
                            Text("পুনরায় চেষ্টা করুন", fontFamily = HindSiliguri)
                        }
                    }
                }
            }
            hadiths.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("এই অধ্যায়ে কোনো হাদিস পাওয়া যায়নি।", fontFamily = HindSiliguri, color = appColors.textSecondary)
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
    var copied by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = appColors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header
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
                        "হাদিস নং ${item.hadithNumber}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = HindSiliguri,
                        color = appColors.primary
                    )
                }
                Row {
                    IconButton(
                        onClick = {
                            val text = "${item.ar}\n\n${item.narratorBn}\n${item.bn}\n\n${item.referenceBn}"
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("hadith", text))
                            copied = true
                            Toast.makeText(context, "হাদিস কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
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
                            val text = "[${item.bookNameBn} - হাদিস নং ${item.hadithNumber}]\n\n${item.ar}\n\n${item.narratorBn}\n${item.bn}\n\n${item.referenceBn}\n\nTazkiyah App"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(intent, "শেয়ার করুন"))
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = appColors.textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Arabic text (Amiri Font!)
            if (item.ar.isNotBlank()) {
                Text(
                    item.ar,
                    fontSize = arabicSize.sp,
                    fontFamily = Amiri,
                    color = appColors.primary,
                    textAlign = TextAlign.End,
                    style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    lineHeight = (arabicSize * 1.6f).sp
                )
            }

            // Narrator
            if (item.narratorBn.isNotBlank()) {
                Text(
                    item.narratorBn,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = HindSiliguri,
                    color = appColors.textSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // Bengali text
            Text(item.bn, fontSize = 14.sp, fontFamily = HindSiliguri, color = appColors.text, lineHeight = 21.sp)

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(item.referenceBn, fontSize = 11.sp, fontFamily = HindSiliguri, color = appColors.textSecondary)
                Text(item.grade, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = appColors.primary)
            }
        }
    }
}

@Composable
private fun BookChip(text: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors) {
    Box(
        modifier = Modifier
            .background(appColors.primary.copy(0.08f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, fontSize = 10.sp, fontFamily = HindSiliguri, color = appColors.primary, fontWeight = FontWeight.Medium)
    }
}
