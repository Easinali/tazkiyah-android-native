package app.tazkiyah.prayer.ui.screens.mosque

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.location.LocationHelper
import app.tazkiyah.prayer.data.model.District
import app.tazkiyah.prayer.data.model.JamaatTimes
import app.tazkiyah.prayer.data.model.Mosque
import app.tazkiyah.prayer.data.repository.DistrictsRepository
import app.tazkiyah.prayer.data.repository.MosquesRepository
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import java.util.Locale

private fun openMosqueDirections(context: Context, mosque: Mosque, lang: Lang) {
    val hasCoords = mosque.lat != 0.0 || mosque.lng != 0.0
    val destLabel = Uri.encode("${mosque.nameEn.ifBlank { mosque.nameBn }}, ${mosque.areaEn.ifBlank { mosque.areaBn }}")
    val dirUrl = if (hasCoords) {
        "https://www.google.com/maps/dir/?api=1&destination=${mosque.lat},${mosque.lng}"
    } else {
        "https://www.google.com/maps/dir/?api=1&destination=$destLabel"
    }

    val candidates = buildList {
        add(Intent(Intent.ACTION_VIEW, Uri.parse(dirUrl)).apply {
            setPackage("com.google.android.apps.maps")
        })
        if (hasCoords) {
            add(Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=${mosque.lat},${mosque.lng}")))
            add(Intent(Intent.ACTION_VIEW, Uri.parse("geo:${mosque.lat},${mosque.lng}?q=${mosque.lat},${mosque.lng}(${Uri.encode(mosque.nameEn.ifBlank { mosque.nameBn })})")))
        } else {
            add(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$destLabel")))
        }
        add(Intent(Intent.ACTION_VIEW, Uri.parse(dirUrl)))
    }

    for (intent in candidates) {
        try {
            context.startActivity(intent)
            return
        } catch (_: Exception) {
        }
    }
    Toast.makeText(
        context,
        L10n.tr(lang, "ম্যাপস অ্যাপ পাওয়া যায়নি", "Maps app unavailable"),
        Toast.LENGTH_SHORT
    ).show()
}

enum class MosqueFilter { ALL, WOMEN, WUDU, PARKING, WHEELCHAIR }

private data class MosqueWithDist(
    val mosque: Mosque,
    val distanceKm: Double,
    val displayDistance: String
)

@Composable
fun MosqueScreen(
    district: District = DistrictsRepository.defaultDistrict,
    onOpenDistrictModal: () -> Unit = {}
) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var selectedMosque by remember { mutableStateOf<Mosque?>(null) }
    var selectedMosqueDist by remember { mutableStateOf("") }
    var showAddModal by remember { mutableStateOf(false) }
    var mosqueToEdit by remember { mutableStateOf<Mosque?>(null) }
    var activeFilter by remember { mutableStateOf(MosqueFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    var mosquesList by remember { mutableStateOf<List<Mosque>>(emptyList()) }
    var isLoadingList by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }

    var userCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var isLocating by remember { mutableStateOf(false) }
    var locationStatus by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var gpsDisabledWarning by remember { mutableStateOf(false) }
    val isOnline = remember(searchQuery, userCoords) { isNetworkConnected(context) }

    fun loadMosques() {
        isLoadingList = true
        loadError = null
        try {
            mosquesList = MosquesRepository.getMosques(context)
        } catch (e: Exception) {
            loadError = L10n.tr(lang, "মসজিদ তালিকা লোড করতে সমস্যা হয়েছে।", "Failed to load mosque directory.")
        } finally {
            isLoadingList = false
        }
    }

    @SuppressLint("MissingPermission")
    fun fallbackLocationManager() {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (lm == null) {
            isLocating = false
            locationStatus = null
            locationError = L10n.tr(lang, "লোকেশন সার্ভিস পাওয়া যায়নি — জেলার অবস্থান ব্যবহৃত হচ্ছে।", "Location service unavailable — using district coordinates.")
            return
        }

        val gpsOn = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val netOn = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        if (!gpsOn && !netOn) {
            isLocating = false
            gpsDisabledWarning = true
            locationStatus = null
            locationError = L10n.tr(
                lang,
                "ডিভাইসের লোকেশন (GPS) বন্ধ আছে — চালু করতে নিচের বাটনে চাপুন।",
                "Device GPS/Location is turned off — tap below to enable."
            )
            return
        }

        gpsDisabledWarning = false
        val bestLast = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .mapNotNull { provider -> runCatching { lm.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }

        if (bestLast != null) {
            isLocating = false
            userCoords = bestLast.latitude to bestLast.longitude
            locationStatus = L10n.tr(lang, "জিপিএস অবস্থান সনাক্ত হয়েছে", "GPS location active")
            return
        }

        val provider = if (gpsOn) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                isLocating = false
                userCoords = location.latitude to location.longitude
                locationStatus = L10n.tr(lang, "লাইভ জিপিএস অবস্থান সনাক্ত হয়েছে", "Live GPS location active")
                runCatching { lm.removeUpdates(this) }
            }
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        try {
            @Suppress("DEPRECATION")
            lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        } catch (_: Exception) {
            isLocating = false
            locationStatus = null
            locationError = L10n.tr(
                lang,
                "জিপিএস সিগন্যাল পাওয়া যায়নি — জেলার অবস্থান ব্যবহৃত হচ্ছে।",
                "GPS signal unavailable — using selected district coordinates."
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchGpsLocation() {
        isLocating = true
        locationError = null
        gpsDisabledWarning = false
        locationStatus = L10n.tr(lang, "জিপিএস অবস্থান সংগ্রহ করা হচ্ছে...", "Fetching live GPS location...")

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val anyProviderOn = lm != null && (
            runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ||
                runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
            )
        if (!anyProviderOn) {
            isLocating = false
            gpsDisabledWarning = true
            locationStatus = null
            locationError = L10n.tr(
                lang,
                "ডিভাইসের লোকেশন (GPS) বন্ধ আছে — চালু করতে নিচের বাটনে চাপুন।",
                "Device GPS/Location is turned off — tap below to enable."
            )
            return
        }

        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.lastLocation
                .addOnSuccessListener { cached ->
                    if (cached != null) {
                        userCoords = cached.latitude to cached.longitude
                        locationStatus = L10n.tr(lang, "জিপিএস অবস্থান সনাক্ত হয়েছে", "GPS location active")
                    }
                    val cts = CancellationTokenSource()
                    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                        .addOnSuccessListener { loc ->
                            isLocating = false
                            if (loc != null) {
                                userCoords = loc.latitude to loc.longitude
                                locationStatus = L10n.tr(lang, "লাইভ জিপিএস অবস্থান সনাক্ত হয়েছে", "Live GPS location active")
                            } else if (userCoords == null) {
                                fallbackLocationManager()
                            }
                        }
                        .addOnFailureListener {
                            if (userCoords == null) fallbackLocationManager() else isLocating = false
                        }
                }
                .addOnFailureListener {
                    fallbackLocationManager()
                }
        } catch (_: Exception) {
            fallbackLocationManager()
        }
    }

    LaunchedEffect(Unit) {
        loadMosques()
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            fetchGpsLocation()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchGpsLocation()
        } else {
            isLocating = false
            locationStatus = null
            locationError = L10n.tr(
                lang,
                "লোকেশন অনুমতি দেওয়া হয়নি — ম্যানুয়াল জেলা (${district.nameBn}) ব্যবহৃত হচ্ছে।",
                "Location permission denied — using manual district (${district.nameEn})."
            )
        }
    }

    fun requestGpsOrFetch() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            fetchGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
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
                loadMosques()
                if (selectedMosque?.id == saved.id) {
                    selectedMosque = saved
                }
                showAddModal = false
                mosqueToEdit = null
                Toast.makeText(
                    context,
                    L10n.tr(lang, "মসজিদ তথ্য সফলভাবে সংরক্ষিত হয়েছে", "Mosque details saved successfully"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    } else if (selectedMosque != null) {
        MosqueDetailScreen(
            mosque = selectedMosque!!,
            computedDistance = selectedMosqueDist.ifBlank { selectedMosque!!.distance },
            onBack = { selectedMosque = null },
            onEdit = { mosqueToEdit = selectedMosque }
        )
    } else {
        val activeLat = userCoords?.first ?: district.lat
        val activeLng = userCoords?.second ?: district.lng

        val filteredMosques = remember(activeFilter, searchQuery, mosquesList, activeLat, activeLng, lang, userCoords) {
            val base = mosquesList.map { m ->
                val distKm = MosquesRepository.calculateDistanceKm(activeLat, activeLng, m.lat, m.lng)
                MosqueWithDist(
                    mosque = m,
                    distanceKm = distKm,
                    displayDistance = MosquesRepository.formatDistance(distKm, lang)
                )
            }
            val sorted = if (userCoords != null) base.sortedBy { it.distanceKm } else base
            sorted.filter { item ->
                val m = item.mosque
                val matchesQuery = MosquesRepository.matchesSearch(m, searchQuery)
                val matchesFilter = when (activeFilter) {
                    MosqueFilter.ALL -> true
                    MosqueFilter.WOMEN -> m.hasWomenSpace
                    MosqueFilter.WUDU -> m.hasWudu
                    MosqueFilter.PARKING -> m.hasParking
                    MosqueFilter.WHEELCHAIR -> m.hasWheelchair
                }
                matchesQuery && matchesFilter
            }
        }

        Scaffold(
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showAddModal = true },
                    containerColor = appColors.primary,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(L10n.tr(lang, "মসজিদ যোগ করুন", "Add Mosque"), fontFamily = font, fontWeight = FontWeight.Bold) }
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
                // Header + GPS Locate button
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                L10n.tr(lang, "মসজিদ খুঁজুন", "Find Mosques"),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = font,
                                color = appColors.text
                            )
                            Text(
                                L10n.tr(
                                    lang,
                                    "যাচাইকৃত মসজিদ, জামা'আতের সময় ও লাইভ ম্যাপস সার্চ",
                                    "Verified mosques, Jama'at schedule & Google Maps"
                                ),
                                fontSize = 12.sp,
                                fontFamily = font,
                                color = appColors.textSecondary
                            )
                        }

                        IconButton(
                            onClick = { requestGpsOrFetch() },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (userCoords != null) appColors.primary else appColors.primaryLight)
                        ) {
                            if (isLocating) {
                                CircularProgressIndicator(
                                    color = if (userCoords != null) Color.White else appColors.primary,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.MyLocation,
                                    contentDescription = L10n.tr(lang, "জিপিএস লোকেশন", "Use GPS Location"),
                                    tint = if (userCoords != null) Color.White else appColors.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Mosque Search Card directly below heading (matching Salah_Timer reference)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = appColors.primary)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF86EFAC))
                                    )
                                    Text(
                                        L10n.tr(lang, "মসজিদ সার্চ ও লোকেশন", "Mosque Search & Location"),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = font,
                                        color = Color.White
                                    )
                                }

                                // Manual District Fallback Pill
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                                        .clickable { onOpenDistrictModal() }
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color(0xFFA7F3D0), modifier = Modifier.size(12.dp))
                                    val locLabel = if (lang == Lang.BN) district.nameBn else district.nameEn
                                    Text(
                                        if (userCoords != null) "$locLabel (${L10n.tr(lang, "জিপিএস", "GPS")})" else locLabel,
                                        fontSize = 11.sp,
                                        fontFamily = font,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            // Working Search Field with Search + Clear action
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        L10n.tr(
                                            lang,
                                            "মসজিদের নাম বা এলাকা লিখুন (বাংলা/English)...",
                                            "Search by mosque name or area..."
                                        ),
                                        fontSize = 13.sp,
                                        fontFamily = font,
                                        color = appColors.textSecondary
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Search, contentDescription = null, tint = appColors.primary)
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Filled.Close, contentDescription = L10n.tr(lang, "মুছুন", "Clear"), tint = appColors.textSecondary)
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedTextColor = Color(0xFF193A33),
                                    unfocusedTextColor = Color(0xFF193A33),
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.85f)
                                )
                            )

                            if (locationStatus != null) {
                                Text(locationStatus!!, fontSize = 11.sp, fontFamily = font, color = Color(0xFFA7F3D0))
                            }
                            if (locationError != null) {
                                Text(locationError!!, fontSize = 11.sp, fontFamily = font, color = Color(0xFFFDE68A))
                            }
                            if (gpsDisabledWarning) {
                                TextButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        L10n.tr(lang, "⚙ ডিভাইস লোকেশন (GPS) চালু করুন", "⚙ Turn On Device Location (GPS)"),
                                        fontSize = 11.sp,
                                        fontFamily = font,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFDE68A)
                                    )
                                }
                            }
                            if (!isOnline) {
                                Text(
                                    L10n.tr(
                                        lang,
                                        "অফলাইন মোড: সংরক্ষিত ও যাচাইকৃত মসজিদ তালিকা থেকে সার্চ করা হচ্ছে (লাইভ ম্যাপের জন্য ইন্টারনেট প্রয়োজন)।",
                                        "Offline mode: searching bundled verified & saved mosques (Google Maps requires internet)."
                                    ),
                                    fontSize = 11.sp,
                                    fontFamily = font,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }

                            // Open Live Google Maps Search Button
                            Button(
                                onClick = {
                                    if (!isNetworkConnected(context)) {
                                        Toast.makeText(
                                            context,
                                            L10n.tr(lang, "লাইভ গুগল ম্যাপস সার্চের জন্য ইন্টারনেট প্রয়োজন", "Internet is required for live Google Maps search"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@Button
                                    }
                                    val trimmed = searchQuery.trim()
                                    val mapsQuery = if (trimmed.isBlank()) "mosque near me" else trimmed
                                    val mapsUrl = "https://www.google.com/maps/search/?api=1&query=${Uri.encode(mapsQuery)}"
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl)))
                                    } catch (_: Exception) {
                                        Toast.makeText(
                                            context,
                                            L10n.tr(lang, "ম্যাপস অ্যাপ খোলা সম্ভব হয়নি", "Could not open Maps app"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF17654F)
                                )
                            ) {
                                Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    L10n.tr(lang, "গুগল ম্যাপসে নিকটস্থ মসজিদ খুঁজুন", "Find Nearby on Google Maps"),
                                    fontFamily = font,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Facility Filter Chips
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    ) {
                        item {
                            val totalLabel = if (lang == Lang.BN) SolarCalculationEngine.toBnNumber(mosquesList.size) else "${mosquesList.size}"
                            FilterChip(
                                selected = activeFilter == MosqueFilter.ALL,
                                onClick = { activeFilter = MosqueFilter.ALL },
                                label = { Text("${L10n.tr(lang, "সকল", "All")} ($totalLabel)", fontFamily = font, fontSize = 12.sp) },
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
                                label = { Text(L10n.tr(lang, "মহিলাদের স্থান", "Women Space"), fontFamily = font, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = appColors.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                        item {
                            FilterChip(
                                selected = activeFilter == MosqueFilter.WUDU,
                                onClick = { activeFilter = MosqueFilter.WUDU },
                                label = { Text(L10n.tr(lang, "অজু খানা", "Wudu"), fontFamily = font, fontSize = 12.sp) },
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
                                label = { Text(L10n.tr(lang, "পার্কিং সুবিধা", "Parking"), fontFamily = font, fontSize = 12.sp) },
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
                                label = { Text(L10n.tr(lang, "হুইলচেয়ার", "Wheelchair"), fontFamily = font, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = appColors.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // Loading / Error / Empty / Results States
                when {
                    isLoadingList -> {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = appColors.primary)
                            }
                        }
                    }
                    loadError != null -> {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = appColors.surface)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(36.dp))
                                    Text(loadError!!, fontFamily = font, color = appColors.text, fontSize = 14.sp)
                                    Button(onClick = { loadMosques() }, colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)) {
                                        Text(L10n.tr(lang, "পুনরায় চেষ্টা করুন", "Retry"), fontFamily = font)
                                    }
                                }
                            }
                        }
                    }
                    filteredMosques.isEmpty() -> {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = appColors.surface)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.SearchOff, contentDescription = null, tint = appColors.textSecondary, modifier = Modifier.size(38.dp))
                                    Text(
                                        L10n.tr(lang, "কোনো মসজিদ পাওয়া যায়নি", "No matching mosques found"),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = font,
                                        color = appColors.text
                                    )
                                    Text(
                                        L10n.tr(
                                            lang,
                                            "অফলাইন ডাটাবেসে বর্তমানে ঢাকার প্রধান মসজিদ ও আপনার যুক্ত করা মসজিদসমূহ রয়েছে। অন্য এলাকার জন্য উপরের গুগল ম্যাপস সার্চ ব্যবহার করুন বা নতুন মসজিদ যুক্ত করুন।",
                                            "The offline directory currently includes verified Dhaka mosques and your added mosques. Use Google Maps search above for other areas or add a mosque."
                                        ),
                                        fontSize = 12.sp,
                                        fontFamily = font,
                                        color = appColors.textSecondary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (searchQuery.isNotEmpty() || activeFilter != MosqueFilter.ALL) {
                                            OutlinedButton(onClick = {
                                                searchQuery = ""
                                                activeFilter = MosqueFilter.ALL
                                            }) {
                                                Text(L10n.tr(lang, "সার্চ মুছুন", "Clear Search"), fontFamily = font, fontSize = 12.sp)
                                            }
                                        }
                                        Button(
                                            onClick = { showAddModal = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)
                                        ) {
                                            Text(L10n.tr(lang, "নতুন মসজিদ যোগ করুন", "Add Mosque"), fontFamily = font, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        items(filteredMosques) { item ->
                            MosqueCard(
                                mosque = item.mosque,
                                distanceLabel = item.displayDistance,
                                onClick = {
                                    selectedMosque = item.mosque
                                    selectedMosqueDist = item.displayDistance
                                }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }
}

@Composable
fun MosqueCard(
    mosque: Mosque,
    distanceLabel: String = mosque.distance,
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current
    val name = if (lang != Lang.BN && mosque.nameEn.isNotBlank()) mosque.nameEn else mosque.nameBn
    val area = if (lang != Lang.BN && mosque.areaEn.isNotBlank()) mosque.areaEn else mosque.areaBn
    val jummah = if (lang == Lang.BN) mosque.jamaatTimes.jummah else SolarCalculationEngine.toEnDigits(mosque.jamaatTimes.jummah)
    val dhuhr = if (lang == Lang.BN) mosque.jamaatTimes.dhuhr else SolarCalculationEngine.toEnDigits(mosque.jamaatTimes.dhuhr)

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
                    name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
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
                        "$area • $distanceLabel",
                        fontSize = 12.sp,
                        fontFamily = font,
                        color = appColors.textSecondary
                    )
                }
                Text(
                    "${L10n.tr(lang, "জুমা'আ:", "Jummah:")} $jummah | ${L10n.tr(lang, "যোহর:", "Dhuhr:")} $dhuhr",
                    fontSize = 11.sp,
                    fontFamily = font,
                    color = appColors.primary,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(appColors.primary.copy(alpha = 0.12f))
                        .clickable { openMosqueDirections(context, mosque, lang) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Directions,
                        contentDescription = L10n.tr(lang, "মানচিত্রে দিকনির্দেশনা", "Directions"),
                        tint = appColors.primary,
                        modifier = Modifier.size(18.dp)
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
}

@Composable
fun MosqueDetailScreen(
    mosque: Mosque,
    computedDistance: String = mosque.distance,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current
    BackHandler { onBack() }

    val name = if (lang != Lang.BN && mosque.nameEn.isNotBlank()) mosque.nameEn else mosque.nameBn
    val area = if (lang != Lang.BN && mosque.areaEn.isNotBlank()) mosque.areaEn else mosque.areaBn
    val formatTime = { t: String -> if (lang == Lang.BN) t else SolarCalculationEngine.toEnDigits(t) }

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
                    name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.text,
                    lineHeight = 22.sp
                )
                Text(
                    area,
                    fontSize = 12.sp,
                    fontFamily = font,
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
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val displayType = if (lang == Lang.BN) mosque.type else mosque.type.replace("জামে মসজিদ", L10n.tr(lang, "জামে মসজিদ", "Jame Mosque"))
                        val displayCap = if (lang == Lang.BN) mosque.capacity else formatTime(mosque.capacity).replace("মুসল্লি", L10n.tr(lang, "মুসল্লি", "worshippers"))
                        InfoRow(L10n.tr(lang, "মসজিদের ধরন", "Type"), displayType, appColors, font)
                        InfoRow(L10n.tr(lang, "ধারণক্ষমতা", "Capacity"), displayCap, appColors, font)
                        InfoRow(L10n.tr(lang, "এলাকা", "Area"), area, appColors, font)
                        InfoRow(L10n.tr(lang, "দূরত্ব", "Distance"), computedDistance, appColors, font)
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            L10n.tr(lang, "জামা'আতের সময়সূচী", "Jama'at Schedule"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = font,
                            color = appColors.text,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        JamaatRow(L10n.tr(lang, "ফজর", "Fajr"), formatTime(mosque.jamaatTimes.fajr), appColors, font)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow(L10n.tr(lang, "যোহর", "Dhuhr"), formatTime(mosque.jamaatTimes.dhuhr), appColors, font)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow(L10n.tr(lang, "আসর", "Asr"), formatTime(mosque.jamaatTimes.asr), appColors, font)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow(L10n.tr(lang, "মাগরিব", "Maghrib"), formatTime(mosque.jamaatTimes.maghrib), appColors, font)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow(L10n.tr(lang, "এশা", "Isha"), formatTime(mosque.jamaatTimes.isha), appColors, font)
                        HorizontalDivider(color = appColors.border, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 6.dp))
                        JamaatRow(L10n.tr(lang, "জুমা'আ", "Jummah"), formatTime(mosque.jamaatTimes.jummah), appColors, font)
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            L10n.tr(lang, "সুবিধাসমূহ", "Facilities"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = font,
                            color = appColors.text,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        FacilityRow(L10n.tr(lang, "মহিলাদের নামাজের স্থান", "Women Prayer Space"), mosque.hasWomenSpace, appColors, lang, font)
                        FacilityRow(L10n.tr(lang, "অজু করার সুব্যবস্থা", "Wudu Facility"), mosque.hasWudu, appColors, lang, font)
                        FacilityRow(L10n.tr(lang, "পার্কিং সুবিধা", "Parking"), mosque.hasParking, appColors, lang, font)
                        FacilityRow(L10n.tr(lang, "হুইলচেয়ার প্রবেশযোগ্য", "Wheelchair Access"), mosque.hasWheelchair, appColors, lang, font)
                    }
                }
            }

            item {
                Button(
                    onClick = { openMosqueDirections(context, mosque, lang) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = appColors.primary)
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(L10n.tr(lang, "মানচিত্রে দিকনির্দেশনা (Google Maps)", "Directions on Google Maps"), fontFamily = font, fontWeight = FontWeight.SemiBold)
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
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    BackHandler { onDismiss() }

    var nameBn by remember { mutableStateOf(mosqueToEdit?.nameBn ?: "") }
    var areaBn by remember { mutableStateOf(mosqueToEdit?.areaBn ?: "") }
    var type by remember { mutableStateOf(mosqueToEdit?.type ?: "জামে মসজিদ") }
    var capacity by remember { mutableStateOf(mosqueToEdit?.capacity ?: "১,০০০ মুসল্লি") }
    var latText by remember { mutableStateOf(mosqueToEdit?.lat?.takeIf { it != 0.0 }?.toString() ?: "") }
    var lngText by remember { mutableStateOf(mosqueToEdit?.lng?.takeIf { it != 0.0 }?.toString() ?: "") }
    var isDetectingGps by remember { mutableStateOf(false) }

    fun fetchCurrentGps() {
        isDetectingGps = true
        LocationHelper.fetchCurrentCoordinates(
            context = context,
            onSuccess = { lat, lng ->
                isDetectingGps = false
                latText = String.format(Locale.US, "%.5f", lat)
                lngText = String.format(Locale.US, "%.5f", lng)
                Toast.makeText(
                    context,
                    L10n.tr(lang, "জিপিএস লোকেশন পাওয়া গেছে", "GPS location detected"),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onGpsDisabled = {
                isDetectingGps = false
                Toast.makeText(
                    context,
                    L10n.tr(lang, "ডিভাইসের লোকেশন (GPS) চালু করুন", "Please enable device Location (GPS)"),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onFailure = {
                isDetectingGps = false
                Toast.makeText(
                    context,
                    L10n.tr(lang, "জিপিএস লোকেশন পাওয়া যায়নি; হাতে লিখে দিন", "GPS unavailable; enter coordinates manually"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchCurrentGps()
        } else {
            Toast.makeText(
                context,
                L10n.tr(lang, "লোকেশন পারমিশন প্রয়োজন", "Location permission required"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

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
                if (mosqueToEdit != null) L10n.tr(lang, "মসজিদ সম্পাদনা", "Edit Mosque")
                else L10n.tr(lang, "নতুন মসজিদ যোগ করুন", "Add New Mosque"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = font,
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
                label = { Text(L10n.tr(lang, "মসজিদের নাম", "Mosque Name"), fontFamily = font) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = areaBn,
                onValueChange = { areaBn = it },
                label = { Text(L10n.tr(lang, "এলাকা / ঠিকানা", "Area / Address"), fontFamily = font) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Mosque Coordinates (GPS or Manual)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            L10n.tr(lang, "লোকেশন (জিপিএস / হাতে লিখুন)", "Location (GPS / Manual)"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = font,
                            color = appColors.primary
                        )
                        OutlinedButton(
                            onClick = {
                                val fineGranted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val coarseGranted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (fineGranted || coarseGranted) {
                                    fetchCurrentGps()
                                } else {
                                    gpsPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            enabled = !isDetectingGps,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            if (isDetectingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = appColors.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = appColors.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                L10n.tr(lang, "জিপিএস", "Use GPS"),
                                fontSize = 11.sp,
                                fontFamily = font,
                                fontWeight = FontWeight.SemiBold,
                                color = appColors.primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = latText,
                            onValueChange = { latText = it },
                            label = { Text(L10n.tr(lang, "অক্ষাংশ (Lat)", "Latitude"), fontSize = 11.sp, fontFamily = font) },
                            placeholder = { Text("23.7297", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = lngText,
                            onValueChange = { lngText = it },
                            label = { Text(L10n.tr(lang, "দ্রাঘিমাংশ (Lng)", "Longitude"), fontSize = 11.sp, fontFamily = font) },
                            placeholder = { Text("90.4125", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                    }
                }
            }

            OutlinedTextField(
                value = capacity,
                onValueChange = { capacity = it },
                label = { Text(L10n.tr(lang, "ধারণক্ষমতা", "Capacity"), fontFamily = font) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(L10n.tr(lang, "জামা'আতের সময়সূচী", "Jama'at Schedule"), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.primary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = fajr, onValueChange = { fajr = it }, label = { Text(L10n.tr(lang, "ফজর", "Fajr"), fontSize = 11.sp, fontFamily = font) }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = dhuhr, onValueChange = { dhuhr = it }, label = { Text(L10n.tr(lang, "যোহর", "Dhuhr"), fontSize = 11.sp, fontFamily = font) }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = asr, onValueChange = { asr = it }, label = { Text(L10n.tr(lang, "আসর", "Asr"), fontSize = 11.sp, fontFamily = font) }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = maghrib, onValueChange = { maghrib = it }, label = { Text(L10n.tr(lang, "মাগরিব", "Maghrib"), fontSize = 11.sp, fontFamily = font) }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = isha, onValueChange = { isha = it }, label = { Text(L10n.tr(lang, "এশা", "Isha"), fontSize = 11.sp, fontFamily = font) }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = jummah, onValueChange = { jummah = it }, label = { Text(L10n.tr(lang, "জুমা'আ", "Jummah"), fontSize = 11.sp, fontFamily = font) }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(L10n.tr(lang, "সুবিধাসমূহ", "Facilities"), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.primary, modifier = Modifier.padding(bottom = 6.dp))
                    FacilityCheckbox(L10n.tr(lang, "মহিলাদের নামাজের স্থান", "Women Prayer Space"), hasWomen, font) { hasWomen = it }
                    FacilityCheckbox(L10n.tr(lang, "অজু করার ব্যবস্থা", "Wudu Facility"), hasWudu, font) { hasWudu = it }
                    FacilityCheckbox(L10n.tr(lang, "পার্কিং সুবিধা", "Parking"), hasParking, font) { hasParking = it }
                    FacilityCheckbox(L10n.tr(lang, "হুইলচেয়ার প্রবেশযোগ্য", "Wheelchair Access"), hasWheelchair, font) { hasWheelchair = it }
                }
            }

            Button(
                onClick = {
                    if (nameBn.isNotBlank() && areaBn.isNotBlank()) {
                        val newId = mosqueToEdit?.id ?: (System.currentTimeMillis() % 100000).toInt()
                        val parsedLat = latText.trim().toDoubleOrNull() ?: (mosqueToEdit?.lat ?: 0.0)
                        val parsedLng = lngText.trim().toDoubleOrNull() ?: (mosqueToEdit?.lng ?: 0.0)
                        val mosque = Mosque(
                            id = newId,
                            nameBn = nameBn.trim(),
                            nameEn = mosqueToEdit?.nameEn ?: nameBn.trim(),
                            areaBn = areaBn.trim(),
                            areaEn = mosqueToEdit?.areaEn ?: areaBn.trim(),
                            distance = mosqueToEdit?.distance ?: L10n.tr(lang, "কাছেই", "Nearby"),
                            lat = parsedLat,
                            lng = parsedLng,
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
                Text(
                    if (mosqueToEdit != null) L10n.tr(lang, "হালনাগাদ করুন", "Update")
                    else L10n.tr(lang, "সংরক্ষণ করুন", "Save"),
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors, font: androidx.compose.ui.text.font.FontFamily) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 13.sp, fontFamily = font, color = appColors.textSecondary, modifier = Modifier.width(120.dp))
        Text(value, fontSize = 13.sp, fontFamily = font, color = appColors.text, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun JamaatRow(waqt: String, time: String, appColors: app.tazkiyah.prayer.ui.theme.CustomColors, font: androidx.compose.ui.text.font.FontFamily) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(waqt, fontSize = 14.sp, fontFamily = font, color = appColors.textSecondary)
        Text(time, fontSize = 14.sp, fontFamily = font, fontWeight = FontWeight.Bold, color = appColors.primary)
    }
}

@Composable
private fun FacilityRow(label: String, available: Boolean, appColors: app.tazkiyah.prayer.ui.theme.CustomColors, lang: Lang, font: androidx.compose.ui.text.font.FontFamily) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, fontFamily = font, color = appColors.text)
        Text(
            if (available) L10n.tr(lang, "✓ আছে", "✓ Available") else L10n.tr(lang, "✗ নেই", "✗ Not available"),
            fontSize = 13.sp,
            fontFamily = font,
            fontWeight = FontWeight.Medium,
            color = if (available) appColors.primary else appColors.textSecondary
        )
    }
}

@Composable
private fun FacilityCheckbox(label: String, checked: Boolean, font: androidx.compose.ui.text.font.FontFamily, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 13.sp, fontFamily = font)
    }
}

private fun isNetworkConnected(context: Context): Boolean {
    return try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) {
        false
    }
}
