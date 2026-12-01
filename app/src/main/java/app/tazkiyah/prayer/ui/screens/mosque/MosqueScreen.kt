package app.tazkiyah.prayer.ui.screens.mosque

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.model.JamaatTimes
import app.tazkiyah.prayer.data.model.Mosque
import app.tazkiyah.prayer.data.repository.MosquesRepository
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors

enum class MosqueFilter { ALL, WOMEN, WUDU, PARKING, WHEELCHAIR }

@Composable
fun MosqueScreen() {
    val context = LocalContext.current
    val appColors = LocalAppColors.current

    var selectedMosque by remember { mutableStateOf<Mosque?>(null) }
    var showAddModal by remember { mutableStateOf(false) }
    var mosqueToEdit by remember { mutableStateOf<Mosque?>(null) }
    var activeFilter by remember { mutableStateOf(MosqueFilter.ALL) }

    var mosquesList by remember { mutableStateOf(MosquesRepository.getMosques(context)) }

    fun refreshList() {
        mosquesList = MosquesRepository.getMosques(context)
    }

    if (showAddModal || mosqueToEdit != null) {
        AddMosqueModal(
            mosqueToEdit = mosqueToEdit,
            onDismiss = {
                showAddModal = false
                mosqueToEdit = null
            },
            onSave = { saved ->
                MosquesRepository.saveMosque(context, saved)
                refreshList()
                if (selectedMosque?.id == saved.id) {
                    selectedMosque = saved
                }
                showAddModal = false
                mosqueToEdit = null
                Toast.makeText(context, "মসজিদ তথ্য সফলভাবে সংরক্ষিত হয়েছে", Toast.LENGTH_SHORT).show()
            }
        )
    } else if (selectedMosque != null) {
        MosqueDetailScreen(
            mosque = selectedMosque!!,
            onBack = { selectedMosque = null },
            onEdit = { mosqueToEdit = selectedMosque }
        )
    } else {
        val filteredMosques = remember(activeFilter, mosquesList) {
            when (activeFilter) {
                MosqueFilter.ALL -> mosquesList
                MosqueFilter.WOMEN -> mosquesList.filter { it.hasWomenSpace }
                MosqueFilter.WUDU -> mosquesList.filter { it.hasWudu }
                MosqueFilter.PARKING -> mosquesList.filter { it.hasParking }
                MosqueFilter.WHEELCHAIR -> mosquesList.filter { it.hasWheelchair }
            }
        }

        Scaffold(
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showAddModal = true },
                    containerColor = appColors.primary,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("মসজিদ যোগ করুন", fontFamily = HindSiliguri, fontWeight = FontWeight.Bold) }
                )
            },
            containerColor = appColors.bg
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "কাছের মসজিদ ও জামা'আত",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = HindSiliguri,
                        color = appColors.text,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp)
                    )
                    Text(
                        "প্রধান মসজিদসমূহ এবং জামা'আতের নিয়মিত সময়সূচী",
                        fontSize = 13.sp,
                        fontFamily = HindSiliguri,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)
                    )

                    // Find Mosque near me — opens Google Maps search
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(appColors.primary.copy(alpha = 0.10f))
                            .border(1.dp, appColors.primary.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .clickable {
                                val mapsUrl = "https://www.google.com/maps/search/?api=1&query=Mosque+near+me"
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl)))
                                } catch (e: Exception) {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = appColors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "মসজিদ খুঁজুন",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = HindSiliguri,
                                color = appColors.text
                            )
                            Text(
                                "গুগল ম্যাপে “Mosque near me” খুঁজুন",
                                fontSize = 11.sp,
                                fontFamily = HindSiliguri,
                                color = appColors.textSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = appColors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Facility Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = activeFilter == MosqueFilter.ALL,
                                onClick = { activeFilter = MosqueFilter.ALL },
                                label = { Text("সকল (${mosquesList.size})", fontFamily = HindSiliguri, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = appColors.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                        item {
                            FilterChip(
                                selected = activeFilter == MosqueFilter.WOMEN,
                                onClick = { activeFilter = MosqueFilter.WOMEN },
                                label = { Text("মহিলাদের স্থান", fontFamily = HindSiliguri, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = appColors.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                        item {
                            FilterChip(
                                selected = activeFilter == MosqueFilter.PARKING,
                                onClick = { activeFilter = MosqueFilter.PARKING },
                                label = { Text("পার্কিং সুবিধা", fontFamily = HindSiliguri, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = appColors.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                        item {
                            FilterChip(
                                selected = activeFilter == MosqueFilter.WHEELCHAIR,
                                onClick = { activeFilter = MosqueFilter.WHEELCHAIR },
                                label = { Text("হুইলচেয়ার", fontFamily = HindSiliguri, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = appColors.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                items(filteredMosques) { mosque ->
                    MosqueCard(mosque = mosque, onClick = { selectedMosque = mosque })
                }

                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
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
                    .background(appColors.primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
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
                    fontFamily = HindSiliguri,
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
                        fontFamily = HindSiliguri,
                        color = appColors.textSecondary
                    )
                }
                Text(
                    "জুমা'আ: ${mosque.jamaatTimes.jummah} | যোহর: ${mosque.jamaatTimes.dhuhr}",
                    fontSize = 11.sp,
                    fontFamily = HindSiliguri,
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
fun MosqueDetailScreen(
    mosque: Mosque,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val appColors = LocalAppColors.current
    val context = LocalContext.current
    BackHandler { onBack() }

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
                Text(
                    mosque.nameBn,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = HindSiliguri,
                    color = appColors.text,
                    lineHeight = 22.sp
                )
                Text(
                    mosque.areaBn,
                    fontSize = 12.sp,
                    fontFamily = HindSiliguri,
                    color = appColors.textSecondary
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = appColors.primary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // General Info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoRow("মসজিদের ধরন", mosque.type, appColors)
                        InfoRow("ধারণক্ষমতা", mosque.capacity, appColors)
                        InfoRow("এলাকা", mosque.areaBn, appColors)
                        InfoRow("দূরত্ব", mosque.distance, appColors)
                    }
                }
            }

            // Jamaat Times Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "জামা'আতের সময়সূচী",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = HindSiliguri,
                            color = appColors.text,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        JamaatRow("ফজর", mosque.jamaatTimes.fajr, appColors)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow("যোহর", mosque.jamaatTimes.dhuhr, appColors)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow("আসর", mosque.jamaatTimes.asr, appColors)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow("মাগরিব", mosque.jamaatTimes.maghrib, appColors)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow("এশা", mosque.jamaatTimes.isha, appColors)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow("জুমা'আ", mosque.jamaatTimes.jummah, appColors)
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
                            fontFamily = HindSiliguri,
                            color = appColors.text,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        FacilityRow("মহিলাদের নামাজের স্থান", mosque.hasWomenSpace, appColors)
                        FacilityRow("অজু করার সুব্যবস্থা", mosque.hasWudu, appColors)
                        FacilityRow("পার্কিং সুবিধা", mosque.hasParking, appColors)
                        FacilityRow("হুইলচেয়ার প্রবেশযোগ্য", mosque.hasWheelchair, appColors)
                    }
                }
            }

            // Map & Directions Button
            item {
                Button(
                    onClick = {
                        val uri = Uri.parse("geo:${mosque.lat},${mosque.lng}?q=${mosque.lat},${mosque.lng}(${mosque.nameEn.ifBlank { mosque.nameBn }})")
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
                    Text("মানচিত্রে দিকনির্দেশনা (Google Maps)", fontFamily = HindSiliguri, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun AddMosqueModal(
    mosqueToEdit: Mosque? = null,
    onDismiss: () -> Unit,
    onSave: (Mosque) -> Unit
) {
    val appColors = LocalAppColors.current
    BackHandler { onDismiss() }

    var nameBn by remember { mutableStateOf(mosqueToEdit?.nameBn ?: "") }
    var areaBn by remember { mutableStateOf(mosqueToEdit?.areaBn ?: "") }
    var type by remember { mutableStateOf(mosqueToEdit?.type ?: "জামে মসজিদ") }
    var capacity by remember { mutableStateOf(mosqueToEdit?.capacity ?: "১,০০০ মুসল্লি") }

    var fajr by remember { mutableStateOf(mosqueToEdit?.jamaatTimes?.fajr ?: "৫:৩০") }
    var dhuhr by remember { mutableStateOf(mosqueToEdit?.jamaatTimes?.dhuhr ?: "১:১৫") }
    var asr by remember { mutableStateOf(mosqueToEdit?.jamaatTimes?.asr ?: "৪:১৫") }
    var maghrib by remember { mutableStateOf(mosqueToEdit?.jamaatTimes?.maghrib ?: "৫:২০") }
    var isha by remember { mutableStateOf(mosqueToEdit?.jamaatTimes?.isha ?: "৭:৩০") }
    var jummah by remember { mutableStateOf(mosqueToEdit?.jamaatTimes?.jummah ?: "১:৩০") }

    var hasWomen by remember { mutableStateOf(mosqueToEdit?.hasWomenSpace ?: false) }
    var hasWudu by remember { mutableStateOf(mosqueToEdit?.hasWudu ?: true) }
    var hasParking by remember { mutableStateOf(mosqueToEdit?.hasParking ?: false) }
    var hasWheelchair by remember { mutableStateOf(mosqueToEdit?.hasWheelchair ?: false) }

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
            IconButton(onClick = onDismiss) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = appColors.text)
            }
            Text(
                if (mosqueToEdit != null) "মসজিদ সম্পাদনা" else "নতুন মসজিদ যোগ করুন",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = HindSiliguri,
                color = appColors.text,
                modifier = Modifier.weight(1f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = nameBn,
                onValueChange = { nameBn = it },
                label = { Text("মসজিদের নাম", fontFamily = HindSiliguri) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = areaBn,
                onValueChange = { areaBn = it },
                label = { Text("এলাকা / ঠিকানা", fontFamily = HindSiliguri) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = capacity,
                onValueChange = { capacity = it },
                label = { Text("ধারণক্ষমতা", fontFamily = HindSiliguri) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Jamaat Times Input Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("জামা'আতের সময়সূচী", fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.primary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = fajr, onValueChange = { fajr = it }, label = { Text("ফজর", fontSize = 11.sp, fontFamily = HindSiliguri) }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = dhuhr, onValueChange = { dhuhr = it }, label = { Text("যোহর", fontSize = 11.sp, fontFamily = HindSiliguri) }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = asr, onValueChange = { asr = it }, label = { Text("আসর", fontSize = 11.sp, fontFamily = HindSiliguri) }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = maghrib, onValueChange = { maghrib = it }, label = { Text("মাগরিব", fontSize = 11.sp, fontFamily = HindSiliguri) }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = isha, onValueChange = { isha = it }, label = { Text("এশা", fontSize = 11.sp, fontFamily = HindSiliguri) }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = jummah, onValueChange = { jummah = it }, label = { Text("জুমা'আ", fontSize = 11.sp, fontFamily = HindSiliguri) }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
            }

            // Facilities Toggle Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("সুবিধাসমূহ", fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.primary, modifier = Modifier.padding(bottom = 6.dp))
                    FacilityCheckbox("মহিলাদের নামাজের স্থান", hasWomen) { hasWomen = it }
                    FacilityCheckbox("অজু করার ব্যবস্থা", hasWudu) { hasWudu = it }
                    FacilityCheckbox("পার্কিং সুবিধা", hasParking) { hasParking = it }
                    FacilityCheckbox("হুইলচেয়ার প্রবেশযোগ্য", hasWheelchair) { hasWheelchair = it }
                }
            }

            Button(
                onClick = {
                    if (nameBn.isNotBlank() && areaBn.isNotBlank()) {
                        val newId = mosqueToEdit?.id ?: (System.currentTimeMillis() % 100000).toInt()
                        val mosque = Mosque(
                            id = newId,
                            nameBn = nameBn.trim(),
                            nameEn = mosqueToEdit?.nameEn ?: nameBn.trim(),
                            areaBn = areaBn.trim(),
                            areaEn = mosqueToEdit?.areaEn ?: areaBn.trim(),
                            distance = mosqueToEdit?.distance ?: "কাছেই",
                            lat = mosqueToEdit?.lat ?: 23.7297,
                            lng = mosqueToEdit?.lng ?: 90.4125,
                            capacity = capacity.trim().ifBlank { "১,০০০ মুসল্লি" },
                            type = type.trim().ifBlank { "জামে মসজিদ" },
                            hasWomenSpace = hasWomen,
                            hasWudu = hasWudu,
                            hasParking = hasParking,
                            hasWheelchair = hasWheelchair,
                            jamaatTimes = JamaatTimes(fajr.trim(), dhuhr.trim(), asr.trim(), maghrib.trim(), isha.trim(), jummah.trim())
                        )
                        onSave(mosque)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)
            ) {
                Text(if (mosqueToEdit != null) "হালনাগাদ করুন" else "সংরক্ষণ করুন", fontFamily = HindSiliguri, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 13.sp, fontFamily = HindSiliguri, color = appColors.textSecondary, modifier = Modifier.width(120.dp))
        Text(value, fontSize = 13.sp, fontFamily = HindSiliguri, color = appColors.text, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun JamaatRow(waqt: String, time: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(waqt, fontSize = 14.sp, fontFamily = HindSiliguri, color = appColors.textSecondary)
        Text(time, fontSize = 14.sp, fontFamily = HindSiliguri, fontWeight = FontWeight.Bold, color = appColors.primary)
    }
}

@Composable
private fun FacilityRow(label: String, available: Boolean, appColors: app.tazkiyah.prayer.ui.theme.CustomColors) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, fontFamily = HindSiliguri, color = appColors.text)
        Text(
            if (available) "✓ আছে" else "✗ নেই",
            fontSize = 13.sp,
            fontFamily = HindSiliguri,
            fontWeight = FontWeight.Medium,
            color = if (available) appColors.primary else appColors.textSecondary
        )
    }
}

@Composable
private fun FacilityCheckbox(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 13.sp, fontFamily = HindSiliguri)
    }
}
