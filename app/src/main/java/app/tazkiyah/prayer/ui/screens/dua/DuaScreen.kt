package app.tazkiyah.prayer.ui.screens.dua

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.model.Dua
import app.tazkiyah.prayer.data.model.DuaCategory
import app.tazkiyah.prayer.data.repository.DuasRepository
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors

@Composable
fun DuaScreen() {
    val context = LocalContext.current
    val appColors = LocalAppColors.current
    var selectedCategory by remember { mutableStateOf<DuaCategory?>(null) }
    var selectedDua by remember { mutableStateOf<Dua?>(null) }

    val categories = remember { DuasRepository.getCategories(context) }

    if (selectedDua != null) {
        DuaDetailScreen(
            dua = selectedDua!!,
            onBack = { selectedDua = null }
        )
    } else if (selectedCategory != null) {
        val duas = remember(selectedCategory!!.id) {
            DuasRepository.getDuasForCategory(context, selectedCategory!!.id)
        }
        DuaCategoryScreen(
            category = selectedCategory!!,
            duas = duas,
            onBack = { selectedCategory = null },
            onSelectDua = { selectedDua = it }
        )
    } else {
        // Category list
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(appColors.bg),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    "দৈনন্দিন দু'আ",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = appColors.text,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                )
                Text(
                    "হিসনুল মুসলিম ও কুরআন-সুন্নাহ ভিত্তিক দু'আ ও যিকির",
                    fontSize = 13.sp,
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
                items(categories) { category ->
                    DuaCategoryCard(
                        category = category,
                        onClick = { selectedCategory = category }
                    )
                }
            }
        }
    }
}

@Composable
fun DuaCategoryCard(category: DuaCategory, onClick: () -> Unit) {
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.nameBn,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = appColors.text
                )
                Text(
                    text = category.nameEn,
                    fontSize = 12.sp,
                    color = appColors.primary
                )
                if (category.descBn.isNotBlank()) {
                    Text(
                        text = category.descBn,
                        fontSize = 12.sp,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(top = 4.dp),
                        lineHeight = 17.sp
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
fun DuaCategoryScreen(
    category: DuaCategory,
    duas: List<Dua>,
    onBack: () -> Unit,
    onSelectDua: (Dua) -> Unit
) {
    val appColors = LocalAppColors.current
    BackHandler { onBack() }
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
                Text(
                    category.nameBn,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = appColors.text
                )
                Text(
                    category.nameEn,
                    fontSize = 12.sp,
                    color = appColors.textSecondary
                )
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(duas) { dua ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectDua(dua) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            dua.titleBn,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = appColors.text
                        )
                        if (dua.translation.isNotBlank()) {
                            Text(
                                dua.translation,
                                fontSize = 12.sp,
                                color = appColors.textSecondary,
                                fontFamily = HindSiliguri,
                                lineHeight = 18.sp
                            )
                        }
                        if (dua.arabic.isNotBlank()) {
                            Text(
                                dua.arabic,
                                fontSize = 20.sp,
                                fontFamily = Amiri,
                                color = appColors.primary,
                                textAlign = TextAlign.End,
                                style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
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
    val context = LocalContext.current
    BackHandler { onBack() }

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
                Text(
                    dua.titleBn,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = appColors.text,
                    lineHeight = 22.sp
                )
                Text(dua.titleEn, fontSize = 12.sp, color = appColors.textSecondary)
            }
            // Share button
            IconButton(onClick = {
                val text = "${dua.titleBn}\n\n${dua.arabic}\n\nউচ্চারণ: ${dua.transliteration}\n\nঅর্থ: ${dua.translation}\n\nসূত্র: ${dua.reference}\n\nTazkiyah App"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(intent, "শেয়ার করুন"))
            }) {
                Icon(Icons.Filled.Share, "Share", tint = appColors.primary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Arabic text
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
                            textAlign = TextAlign.End,
                            style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            lineHeight = 44.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Transliteration
            if (dua.transliteration.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = appColors.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "উচ্চারণ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = appColors.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                dua.transliteration,
                                fontSize = 15.sp,
                                color = appColors.text,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }

            // Translation
            if (dua.translation.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = appColors.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "অর্থ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = appColors.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                dua.translation,
                                fontSize = 15.sp,
                                color = appColors.text,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }

            // Reference
            if (dua.reference.isNotBlank()) {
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
                            "📖 ${dua.reference}",
                            fontSize = 12.sp,
                            color = appColors.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Copy button
            item {
                OutlinedButton(
                    onClick = {
                        val text = "${dua.titleBn}\n\n${dua.arabic}\n\nউচ্চারণ: ${dua.transliteration}\n\nঅর্থ: ${dua.translation}\n\nসূত্র: ${dua.reference}"
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("dua", text))
                        Toast.makeText(context, "কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = appColors.primary)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("কপি করুন")
                }
            }
        }
    }
}
