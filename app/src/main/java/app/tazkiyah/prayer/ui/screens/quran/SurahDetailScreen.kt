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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.model.Surah
import app.tazkiyah.prayer.data.model.Verse
import app.tazkiyah.prayer.data.repository.QuranVerseRepository
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SurahDetailScreen(
    surah: Surah,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val context = LocalContext.current

    BackHandler {
        onBack()
    }

    var verses by remember { mutableStateOf<List<Verse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var arabicFontSize by remember { mutableFloatStateOf(24f) }

    // Audio Player States
    var isPlaying by remember { mutableStateOf(false) }
    var isAudioBuffering by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    val mediaPlayer = remember {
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

    // Fully offline loading from bundled JSON database (100% offline)
    LaunchedEffect(surah.number) {
        isLoading = true
        withContext(Dispatchers.IO) {
            val list = QuranVerseRepository.getVersesForSurah(context, surah.number)
            withContext(Dispatchers.Main) {
                verses = list
                isLoading = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        // Top App Bar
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
                        contentDescription = "Back",
                        tint = colors.text
                    )
                }

                Column {
                    Text(
                        text = surah.nameBn,
                        color = colors.text,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "${surah.nameEn} • ${surah.type} • ${surah.totalAyahBn} আয়াত",
                        color = colors.textSecondary,
                        fontFamily = HindSiliguri,
                        fontSize = 11.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Font Size Decrement
                IconButton(
                    onClick = { if (arabicFontSize > 18f) arabicFontSize -= 2f },
                    modifier = Modifier.size(32.dp)
                ) {
                    Text("A-", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                }

                // Font Size Increment
                IconButton(
                    onClick = { if (arabicFontSize < 38f) arabicFontSize += 2f },
                    modifier = Modifier.size(32.dp)
                ) {
                    Text("A+", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                }

                // Info Button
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

                // Audio Play/Pause Button (Online Mishari Rashid Alafasy)
                IconButton(
                    onClick = {
                        if (isPlaying) {
                            try {
                                mediaPlayer.pause()
                                isPlaying = false
                            } catch (_: Exception) {}
                        } else {
                            Toast.makeText(context, "অনলাইন অডিও তিলাওয়াত লোড হচ্ছে (ইন্টারনেট প্রয়োজন)", Toast.LENGTH_SHORT).show()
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
                                    Toast.makeText(context, "অডিও তিলাওয়াত প্লে করা সম্ভব হয়নি (ইন্টারনেট সংযোগ চেক করুন)", Toast.LENGTH_SHORT).show()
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

        // Bismillah Banner (for all except Surah 9 At-Tawbah)
        if (surah.number != 9) {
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
                    fontFamily = Amiri,
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Main List of Verses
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
                            text = "সূরা লোড হচ্ছে...",
                            color = colors.textSecondary,
                            fontFamily = HindSiliguri,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            errorMessage != null && verses.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = colors.textSecondary,
                        fontFamily = HindSiliguri,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 6.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(verses) { verse ->
                        VerseCard(
                            verse = verse,
                            surah = surah,
                            arabicSize = arabicFontSize,
                            context = context
                        )
                    }
                }
            }
        }
    }

    // Surah Info Dialog
    if (showInfoDialog) {
        val extra = QuranVerseRepository.extraInfo[surah.number]
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("ঠিক আছে", color = colors.primary, fontFamily = HindSiliguri)
                }
            },
            title = {
                Text(
                    text = "${surah.nameBn}-এর পরিচিতি",
                    fontFamily = HindSiliguri,
                    fontWeight = FontWeight.Bold,
                    color = colors.text
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (extra != null) {
                        Text(
                            text = "অবতরণ ক্রম: ${SolarCalculationEngine.toBnNumber(extra.revelationOrder)} • রুকূ': ${SolarCalculationEngine.toBnNumber(extra.rukus)}",
                            color = colors.primary,
                            fontFamily = HindSiliguri,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "নামকরণ: ${extra.namingReason}",
                            color = colors.text,
                            fontFamily = HindSiliguri,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "মূল বিষয়বস্তু: ${extra.theme}",
                            color = colors.textSecondary,
                            fontFamily = HindSiliguri,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "ফজিলত: ${extra.virtue}",
                            color = colors.textSecondary,
                            fontFamily = HindSiliguri,
                            fontSize = 12.sp
                        )
                    } else {
                        Text(
                            text = "সূরা ${surah.nameBn} পবিত্র কুরআনের ${surah.numberBn}তম সূরা। এতে মোট ${surah.totalAyahBn}টি আয়াত রয়েছে এবং এটি ${surah.type} সূরা।",
                            color = colors.text,
                            fontFamily = HindSiliguri,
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
    context: Context,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        // Verse Header (Number + Actions)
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
                    text = SolarCalculationEngine.toBnNumber(verse.num),
                    color = colors.primary,
                    fontFamily = HindSiliguri,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Row {
                // Copy Verse
                IconButton(
                    onClick = {
                        val text = "${verse.ar}\n\n${verse.bn}\n\n[সূরা ${surah.nameBn}: ${verse.num}]"
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("verse", text))
                        Toast.makeText(context, "আয়াত কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = "Copy",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Share Verse
                IconButton(
                    onClick = {
                        val text = "${verse.ar}\n\n${verse.bn}\n\n[সূরা ${surah.nameBn} (${surah.nameEn}): আয়াত ${verse.num}]\n\nTazkiyah App"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(intent, "শেয়ার করুন"))
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = "Share",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Arabic Verse Text with Amiri Font & Dynamic Size
        Text(
            text = verse.ar,
            color = colors.text,
            fontSize = arabicSize.sp,
            fontFamily = Amiri,
            textAlign = TextAlign.End,
            style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
            lineHeight = (arabicSize * 1.65f).sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Bengali Translation with HindSiliguri
        Text(
            text = verse.bn,
            color = colors.textSecondary,
            fontFamily = HindSiliguri,
            fontSize = 14.sp,
            lineHeight = 22.sp
        )
    }
}
