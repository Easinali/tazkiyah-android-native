package app.tazkiyah.prayer.ui.screens.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.local.QuranProgressStore
import app.tazkiyah.prayer.data.model.Surah
import app.tazkiyah.prayer.data.repository.QuranRepository
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont

@Composable
fun QuranScreen(
    onSurahClick: (Surah) -> Unit,
    onPositionClick: (Surah, Int) -> Unit = { surah, _ -> onSurahClick(surah) },
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current
    // Reading the version re-reads last-read / pin / bookmarks after any change.
    val progressVersion = QuranProgressStore.version
    val lastRead = remember(progressVersion) { QuranProgressStore.getLastRead(context) }
    val pinned = remember(progressVersion) { QuranProgressStore.getPinned(context) }
    val bookmarks = remember(progressVersion) { QuranProgressStore.getBookmarks(context) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }

    val filteredSurahs = remember(searchQuery, selectedFilter) {
        QuranRepository.surahs.filter { surah ->
            val matchesSearch = searchQuery.isBlank() ||
                surah.nameBn.contains(searchQuery, ignoreCase = true) ||
                surah.nameEn.contains(searchQuery, ignoreCase = true) ||
                surah.meaning.contains(searchQuery, ignoreCase = true) ||
                surah.number.toString() == searchQuery.trim()

            val matchesFilter = when (selectedFilter) {
                "makki" -> surah.type.contains("মাক্কী")
                "madani" -> surah.type.contains("মাদানী")
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = L10n.tr(lang, "আল-কুরআনুল কারীম", "Al-Quran Al-Kareem"),
                color = colors.text,
                fontFamily = font,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = L10n.tr(lang, "১১৪টি পূর্ণাঙ্গ সূরা • আরবি ও বাংলা অনুবাদ", "114 Surahs • Arabic with Translation"),
                color = colors.textSecondary,
                fontFamily = font,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = L10n.tr(lang, "সূরা খুঁজুন (নাম বা নম্বর)...", "Search Surah by name or number..."),
                        color = colors.textSecondary,
                        fontFamily = font,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = L10n.tr(lang, "খুঁজুন", "Search"),
                        tint = colors.textSecondary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = L10n.tr(lang, "মুছুন", "Clear"), tint = colors.textSecondary)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.border,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterTabItem(
                    label = L10n.tr(lang, "সকল সূরা (১১৪)", "All Surahs (114)"),
                    isSelected = selectedFilter == "all",
                    font = font,
                    onClick = { selectedFilter = "all" }
                )
                FilterTabItem(
                    label = L10n.tr(lang, "মাক্কী (৮৬)", "Makki (86)"),
                    isSelected = selectedFilter == "makki",
                    font = font,
                    onClick = { selectedFilter = "makki" }
                )
                FilterTabItem(
                    label = L10n.tr(lang, "মাদানী (২৮)", "Madani (28)"),
                    isSelected = selectedFilter == "madani",
                    font = font,
                    onClick = { selectedFilter = "madani" }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (searchQuery.isBlank() && selectedFilter == "all") {
                item {
                    ReadingShortcuts(
                        lastRead = lastRead,
                        pinned = pinned,
                        bookmarks = bookmarks,
                        onOpen = { pos ->
                            QuranRepository.getSurah(pos.surah)?.let { onPositionClick(it, pos.ayah) }
                        }
                    )
                }
            }
            items(filteredSurahs.size) { index ->
                val surah = filteredSurahs[index]
                SurahListItem(
                    surah = surah,
                    onClick = { onSurahClick(surah) }
                )
            }
        }
    }
}

@Composable
private fun FilterTabItem(
    label: String,
    isSelected: Boolean,
    font: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) colors.primary else colors.surface)
            .border(1.dp, if (isSelected) colors.primary else colors.border, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else colors.text,
            fontFamily = font,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.sp
        )
    }
}

@Composable
fun SurahListItem(
    surah: Surah,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)

    val typeText = if (lang == Lang.BN) {
        surah.type
    } else {
        if (surah.type.contains("মাক্কী")) L10n.tr(lang, "মাক্কী", "Makki") else L10n.tr(lang, "মাদানী", "Madani")
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.primaryLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (lang == Lang.BN) surah.numberBn else "${surah.number}",
                    color = colors.primary,
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (lang == Lang.BN) surah.nameBn else surah.nameEn,
                        color = colors.text,
                        fontFamily = font,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "• $typeText",
                        color = colors.textSecondary,
                        fontFamily = font,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (lang == Lang.BN) {
                        "${surah.meaning} • ${surah.totalAyahBn} আয়াত"
                    } else {
                        "${surah.nameAr} • ${surah.totalAyah} ${L10n.tr(lang, "আয়াত", "Ayahs")}"
                    },
                    color = colors.textSecondary,
                    fontFamily = font,
                    fontSize = 12.sp
                )
            }
        }

        Text(
            text = surah.nameAr,
            fontFamily = Amiri,
            color = colors.primary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


@Composable
private fun ReadingShortcuts(
    lastRead: QuranProgressStore.Position?,
    pinned: QuranProgressStore.Position?,
    bookmarks: List<QuranProgressStore.Position>,
    onOpen: (QuranProgressStore.Position) -> Unit
) {
    val colors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)

    fun label(pos: QuranProgressStore.Position): String {
        val surah = QuranRepository.getSurah(pos.surah)
        val name = if (lang == Lang.BN) surah?.nameBn else surah?.nameEn
        val ayah = if (lang == Lang.BN) SolarCalculationEngine.toBnNumber(pos.ayah) else "${pos.ayah}"
        return "${name ?: pos.surah} • ${L10n.tr(lang, "আয়াত", "Ayah")} $ayah"
    }

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ShortcutCard(
                title = L10n.tr(lang, "শেষ পড়া", "Continue reading"),
                subtitle = lastRead?.let { label(it) } ?: L10n.tr(lang, "এখনো নেই", "Not set yet"),
                icon = Icons.Filled.PlayArrow,
                enabled = lastRead != null,
                onClick = { lastRead?.let(onOpen) },
                modifier = Modifier.weight(1f)
            )
            ShortcutCard(
                title = L10n.tr(lang, "পিন করা", "Pinned"),
                subtitle = pinned?.let { label(it) } ?: L10n.tr(lang, "এখনো নেই", "Not set yet"),
                icon = Icons.Filled.PushPin,
                enabled = pinned != null,
                onClick = { pinned?.let(onOpen) },
                modifier = Modifier.weight(1f)
            )
        }

        if (bookmarks.isNotEmpty()) {
            Text(
                text = L10n.tr(lang, "বুকমার্ক", "Bookmarks"),
                color = colors.textSecondary,
                fontFamily = font,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                bookmarks.forEach { pos ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                            .clickable { onOpen(pos) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = colors.primary, modifier = Modifier.size(14.dp))
                        Text(label(pos), color = colors.text, fontFamily = font, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) colors.primaryLight else colors.surface)
            .border(1.dp, if (enabled) colors.primary else colors.border, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) colors.primary else colors.textSecondary, modifier = Modifier.size(20.dp))
        Column {
            Text(title, color = colors.text, fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(subtitle, color = colors.textSecondary, fontFamily = font, fontSize = 11.sp, maxLines = 2)
        }
    }
}
