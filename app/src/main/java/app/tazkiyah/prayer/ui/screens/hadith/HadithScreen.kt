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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.model.HadithBook
import app.tazkiyah.prayer.data.repository.HadithRepository
import app.tazkiyah.prayer.ui.theme.LocalAppColors

@Composable
fun HadithScreen() {
    val appColors = LocalAppColors.current
    var selectedBook by remember { mutableStateOf<HadithBook?>(null) }

    if (selectedBook != null) {
        HadithBookScreen(
            book = selectedBook!!,
            onBack = { selectedBook = null }
        )
    } else {
        // Book list
        val books = HadithRepository.getBooks()
        val featured = HadithRepository.getFeaturedHadiths()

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
                    color = appColors.text,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                )
                Text(
                    "কুতুবুস সিত্তাহ — ছয়টি বিশুদ্ধ হাদিস গ্রন্থ",
                    fontSize = 13.sp,
                    color = appColors.textSecondary,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)
                )
            }

            // Featured hadith section
            if (featured.isNotEmpty()) {
                item {
                    val h = featured.first()
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = appColors.primary.copy(alpha = 0.08f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .background(appColors.primary.copy(0.15f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("আজকের হাদিস", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = appColors.primary)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (h.ar.isNotBlank()) {
                                Text(
                                    h.ar,
                                    fontSize = 18.sp,
                                    color = appColors.primary,
                                    textAlign = TextAlign.End,
                                    style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
                                    modifier = Modifier.fillMaxWidth(),
                                    lineHeight = 30.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            if (h.narratorBn.isNotBlank()) {
                                Text(
                                    h.narratorBn,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = appColors.textSecondary
                                )
                            }
                            Text(h.bn, fontSize = 13.sp, color = appColors.text, lineHeight = 20.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(h.referenceBn, fontSize = 11.sp, color = appColors.textSecondary)
                        }
                    }
                }
            }

            // Book list
            items(books) { book ->
                HadithBookCard(book = book, onClick = { selectedBook = book })
            }

            item {
                // Disclaimer
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface2)
                ) {
                    Text(
                        "📡 হাদিস পড়তে ইন্টারনেট সংযোগ প্রয়োজন। হাদিস সংগ্রহ করা হয় fawazahmed0/hadith-api (GitHub CDN) থেকে।",
                        fontSize = 11.sp,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(12.dp),
                        lineHeight = 16.sp
                    )
                }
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
                    .background(
                        appColors.primary.copy(alpha = 0.12f),
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    book.iconText,
                    fontSize = 20.sp,
                    color = appColors.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(book.nameBn, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = appColors.text)
                Text(book.nameEn, fontSize = 12.sp, color = appColors.primary)
                Text(book.authorBn, fontSize = 11.sp, color = appColors.textSecondary, modifier = Modifier.padding(top = 2.dp))
                Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BookChip("${book.totalHadiths} হাদিস", appColors)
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
private fun BookChip(text: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors) {
    Box(
        modifier = Modifier
            .background(appColors.primary.copy(0.08f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, fontSize = 10.sp, color = appColors.primary, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun HadithBookScreen(book: HadithBook, onBack: () -> Unit) {
    val appColors = LocalAppColors.current
    val context = LocalContext.current

    // Load chapters from repository
    val chapters = remember(book.id) { HadithRepository.getChaptersForBook(book.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
        // Top bar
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
                Text(book.nameBn, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = appColors.text)
                Text(book.nameEn, fontSize = 12.sp, color = appColors.textSecondary)
            }
        }

        // Book info
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.primary.copy(0.07f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(book.description, fontSize = 13.sp, color = appColors.text, lineHeight = 20.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BookChip("${book.totalHadiths} হাদিস", appColors)
                            BookChip("${book.totalChapters} অধ্যায়", appColors)
                            BookChip(book.gradeEn, appColors)
                        }
                    }
                }
            }

            // Local/verified hadiths first
            val localHadiths = HadithRepository.getVerifiedHadiths(book.id)
            if (localHadiths.isNotEmpty()) {
                item {
                    Text(
                        "নির্বাচিত হাদিস (অফলাইনে পড়া যাবে)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }
                items(localHadiths) { hadith ->
                    HadithCard(
                        number = hadith.hadithNumber,
                        bookName = hadith.bookNameBn,
                        narrator = hadith.narratorBn,
                        arabicText = hadith.ar,
                        bengaliText = hadith.bn,
                        reference = hadith.referenceBn,
                        appColors = appColors,
                        context = context
                    )
                }
            }

            // Chapter list
            if (chapters.isNotEmpty()) {
                item {
                    Text(
                        "অধ্যায়সমূহ",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }
                items(chapters) { chapter ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = appColors.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(appColors.primary.copy(0.12f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${chapter.chapterNo}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = appColors.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(chapter.nameBn, fontSize = 14.sp, color = appColors.text, lineHeight = 19.sp)
                                if (chapter.nameEn.isNotBlank()) {
                                    Text(chapter.nameEn, fontSize = 11.sp, color = appColors.textSecondary)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface2)
                ) {
                    Text(
                        "📡 সম্পূর্ণ হাদিস পড়তে ইন্টারনেট সংযোগ দরকার। উৎস: cdn.jsdelivr.net/gh/fawazahmed0/hadith-api",
                        fontSize = 11.sp,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(12.dp),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun HadithCard(
    number: Int,
    bookName: String,
    narrator: String,
    arabicText: String,
    bengaliText: String,
    reference: String,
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
                        "হাদিস নং $number",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = appColors.primary
                    )
                }
                Row {
                    IconButton(
                        onClick = {
                            val text = "${arabicText}\n\n${narrator}\n${bengaliText}\n\n${reference}"
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("hadith", text))
                            copied = true
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            if (copied) Icons.Filled.ContentCopy else Icons.Filled.ContentCopy,
                            contentDescription = "Copy",
                            tint = if (copied) appColors.primary else appColors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val text = "[$bookName - হাদিস নং $number]\n\n${arabicText}\n\n$narrator\n$bengaliText\n\n$reference\n\nTazkiyah App"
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

            // Arabic
            if (arabicText.isNotBlank()) {
                Text(
                    arabicText,
                    fontSize = 18.sp,
                    color = appColors.primary,
                    textAlign = TextAlign.End,
                    style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    lineHeight = 28.sp
                )
            }

            // Narrator
            if (narrator.isNotBlank()) {
                Text(
                    narrator,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = appColors.textSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // Bengali text
            Text(bengaliText, fontSize = 14.sp, color = appColors.text, lineHeight = 21.sp)

            Spacer(modifier = Modifier.height(8.dp))
            Text(reference, fontSize = 11.sp, color = appColors.textSecondary)
        }
    }
}
