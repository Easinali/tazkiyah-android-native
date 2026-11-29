package app.tazkiyah.prayer.ui.screens.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.model.Surah
import app.tazkiyah.prayer.data.repository.QuranRepository
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors

@Composable
fun QuranScreen(
    onSurahClick: (Surah) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") } // all, makki, madani

    val filteredSurahs = remember(searchQuery, selectedFilter) {
        QuranRepository.surahs.filter { surah ->
            val matchesSearch = searchQuery.isBlank() ||
                    surah.nameBn.contains(searchQuery, ignoreCase = true) ||
                    surah.nameEn.contains(searchQuery, ignoreCase = true) ||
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
        // 1. Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "আল-কুরআনুল কারীম",
                color = colors.text,
                fontFamily = HindSiliguri,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = "১১৪টি পূর্ণাঙ্গ সূরা, বাংলা অর্থ ও তাফসীর",
                color = colors.textSecondary,
                fontFamily = HindSiliguri,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "সূরা খুঁজুন (নাম বা নম্বর)...",
                        color = colors.textSecondary,
                        fontFamily = HindSiliguri,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = colors.textSecondary
                    )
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

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterTabItem(
                    label = "সকল সূরা (১১৪)",
                    isSelected = selectedFilter == "all",
                    onClick = { selectedFilter = "all" }
                )
                FilterTabItem(
                    label = "মাক্কী (৮৬)",
                    isSelected = selectedFilter == "makki",
                    onClick = { selectedFilter = "makki" }
                )
                FilterTabItem(
                    label = "মাদানী (২৮)",
                    isSelected = selectedFilter == "madani",
                    onClick = { selectedFilter = "madani" }
                )
            }
        }

        // 2. Surah List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
            fontFamily = HindSiliguri,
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
            // Surah Number Diamond/Circle
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.primaryLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surah.numberBn,
                    color = colors.primary,
                    fontFamily = HindSiliguri,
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
                        text = surah.nameBn,
                        color = colors.text,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "• ${surah.type}",
                        color = colors.textSecondary,
                        fontFamily = HindSiliguri,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${surah.meaning} • ${surah.totalAyahBn} আয়াত",
                    color = colors.textSecondary,
                    fontFamily = HindSiliguri,
                    fontSize = 12.sp
                )
            }
        }

        // Arabic Calligraphic Name
        Text(
            text = surah.nameAr,
            fontFamily = Amiri,
            color = colors.primary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
