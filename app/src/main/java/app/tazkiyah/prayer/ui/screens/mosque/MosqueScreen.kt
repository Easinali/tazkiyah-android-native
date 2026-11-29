package app.tazkiyah.prayer.ui.screens.mosque

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.model.Mosque
import app.tazkiyah.prayer.data.repository.MosquesRepository
import app.tazkiyah.prayer.ui.theme.LocalAppColors

@Composable
fun MosqueScreen() {
    val appColors = LocalAppColors.current
    var selectedMosque by remember { mutableStateOf<Mosque?>(null) }
    val mosques = remember { MosquesRepository.getMosques() }

    if (selectedMosque != null) {
        MosqueDetailScreen(
            mosque = selectedMosque!!,
            onBack = { selectedMosque = null }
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
                    "কাছের মসজিদ ও জামা'আত",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = appColors.text,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                )
                Text(
                    "ঢাকার প্রধান মসজিদ এবং জামা'আতের সময়সূচী",
                    fontSize = 13.sp,
                    color = appColors.textSecondary,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)
                )
            }
            items(mosques) { mosque ->
                MosqueCard(mosque = mosque, onClick = { selectedMosque = mosque })
            }
        }
    }
}

@Composable
fun MosqueCard(mosque: Mosque, onClick: () -> Unit) {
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
                    .size(48.dp)
                    .background(
                        appColors.primary.copy(alpha = 0.1f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Mosque,
                    contentDescription = null,
                    tint = appColors.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    mosque.nameBn,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = appColors.text,
                    lineHeight = 20.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = appColors.textSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        "${mosque.areaBn} • ${mosque.distance}",
                        fontSize = 12.sp,
                        color = appColors.textSecondary
                    )
                }
                Text(
                    "জুমা'আ: ${mosque.jamaatTimes.jummah} | যোহর: ${mosque.jamaatTimes.dhuhr}",
                    fontSize = 11.sp,
                    color = appColors.primary,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = appColors.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun MosqueDetailScreen(mosque: Mosque, onBack: () -> Unit) {
    val appColors = LocalAppColors.current
    val context = LocalContext.current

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
                    mosque.nameBn,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = appColors.text,
                    lineHeight = 22.sp
                )
                Text(
                    mosque.areaBn,
                    fontSize = 12.sp,
                    color = appColors.textSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Info card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoRow("মসজিদের ধরন", mosque.type, appColors.text, appColors.textSecondary)
                        InfoRow("ধারণক্ষমতা", mosque.capacity, appColors.text, appColors.textSecondary)
                        InfoRow("এলাকা", mosque.areaBn, appColors.text, appColors.textSecondary)
                        InfoRow("দূরত্ব", mosque.distance, appColors.text, appColors.textSecondary)
                    }
                }
            }

            // Jamaat times
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "জামা'আতের সময়",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = appColors.text,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        JamaatRow("ফজর", mosque.jamaatTimes.fajr, appColors.primary, appColors.textSecondary)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow("যোহর", mosque.jamaatTimes.dhuhr, appColors.primary, appColors.textSecondary)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow("আসর", mosque.jamaatTimes.asr, appColors.primary, appColors.textSecondary)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow("মাগরিব", mosque.jamaatTimes.maghrib, appColors.primary, appColors.textSecondary)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow("এশা", mosque.jamaatTimes.isha, appColors.primary, appColors.textSecondary)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow("জুমা'আ", mosque.jamaatTimes.jummah, appColors.primary, appColors.textSecondary)
                    }
                }
            }

            // Facilities
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "সুবিধাসমূহ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = appColors.text,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        FacilityRow("মহিলা নামাজের স্থান", mosque.hasWomenSpace, appColors)
                        FacilityRow("অজু করার ব্যবস্থা", mosque.hasWudu, appColors)
                        FacilityRow("পার্কিং সুবিধা", mosque.hasParking, appColors)
                        FacilityRow("হুইলচেয়ার প্রবেশযোগ্য", mosque.hasWheelchair, appColors)
                    }
                }
            }

            // Directions button
            item {
                Button(
                    onClick = {
                        val uri = Uri.parse("geo:${mosque.lat},${mosque.lng}?q=${mosque.lat},${mosque.lng}(${mosque.nameEn})")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            val webUri = Uri.parse("https://maps.google.com/?q=${mosque.lat},${mosque.lng}")
                            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("মানচিত্রে দিকনির্দেশনা", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, textColor: androidx.compose.ui.graphics.Color, secondaryColor: androidx.compose.ui.graphics.Color) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 13.sp, color = secondaryColor, modifier = Modifier.width(120.dp))
        Text(value, fontSize = 13.sp, color = textColor, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun JamaatRow(waqt: String, time: String, primaryColor: androidx.compose.ui.graphics.Color, secondaryColor: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(waqt, fontSize = 14.sp, color = secondaryColor)
        Text(time, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = primaryColor)
    }
}

@Composable
private fun FacilityRow(label: String, available: Boolean, appColors: app.tazkiyah.prayer.ui.theme.CustomColors) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = appColors.text)
        Text(
            if (available) "✓ আছে" else "✗ নেই",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (available) appColors.primary else appColors.textSecondary
        )
    }
}
