package app.tazkiyah.prayer.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.location.LocationHelper
import app.tazkiyah.prayer.data.model.District
import app.tazkiyah.prayer.data.repository.DistrictsRepository
import app.tazkiyah.prayer.data.repository.MosquesRepository
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont

@Composable
fun DistrictSelectorModal(
    currentDistrict: District?,
    onSelect: (District) -> Unit,
    onDismiss: () -> Unit
) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var isLocating by remember { mutableStateOf(false) }
    val allDistricts = remember { DistrictsRepository.districts }

    BackHandler { onDismiss() }

    fun autoSelectFromGps() {
        isLocating = true
        LocationHelper.fetchCurrentCoordinates(
            context = context,
            onSuccess = { lat, lng ->
                isLocating = false
                val nearest = allDistricts.minByOrNull { d ->
                    MosquesRepository.calculateDistanceKm(lat, lng, d.lat, d.lng)
                }
                if (nearest != null) {
                    val name = if (lang == Lang.BN) nearest.nameBn else nearest.nameEn
                    Toast.makeText(
                        context,
                        L10n.tr(lang, "জিপিএস লোকেশন: $name", "GPS Location: $name"),
                        Toast.LENGTH_SHORT
                    ).show()
                    onSelect(nearest)
                    onDismiss()
                }
            },
            onGpsDisabled = {
                isLocating = false
                Toast.makeText(
                    context,
                    L10n.tr(lang, "ডিভাইসের জিপিএস চালু করুন", "Please turn on device GPS"),
                    Toast.LENGTH_SHORT
                ).show()
                runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
            },
            onFailure = {
                isLocating = false
                Toast.makeText(
                    context,
                    L10n.tr(lang, "জিপিএস লোকেশন পাওয়া যায়নি", "Could not detect GPS location"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            autoSelectFromGps()
        } else {
            Toast.makeText(
                context,
                L10n.tr(lang, "লোকেশন অনুমতি দেওয়া হয়নি", "Location permission denied"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun requestGpsSelect() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            autoSelectFromGps()
        } else {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    val filtered = remember(search) {
        if (search.isBlank()) allDistricts
        else allDistricts.filter {
            it.nameBn.contains(search) ||
                it.nameEn.contains(search, ignoreCase = true) ||
                it.division.contains(search, ignoreCase = true)
        }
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
            IconButton(onClick = onDismiss) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = appColors.text)
            }
            Text(
                L10n.tr(lang, "লোকেশন / শহর নির্বাচন", "Select District / City"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = font,
                color = appColors.text,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { requestGpsSelect() }, enabled = !isLocating) {
                if (isLocating) {
                    CircularProgressIndicator(
                        color = appColors.primary,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = L10n.tr(lang, "জিপিএস দিয়ে অটো সিলেক্ট", "Auto-select via GPS"),
                        tint = appColors.primary
                    )
                }
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            placeholder = { Text(L10n.tr(lang, "জেলা বা শহর খুঁজুন...", "Search district or city..."), fontSize = 14.sp, fontFamily = font) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = appColors.textSecondary) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = appColors.primary,
                unfocusedBorderColor = appColors.border,
                focusedContainerColor = appColors.surface,
                unfocusedContainerColor = appColors.surface
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(filtered) { district ->
                val isSelected = district.id == currentDistrict?.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSelected) appColors.primary.copy(0.1f) else appColors.surface,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelect(district); onDismiss() }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (isSelected) appColors.primary else appColors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (lang == Lang.BN) district.nameBn else district.nameEn,
                            fontSize = 15.sp,
                            fontFamily = font,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) appColors.primary else appColors.text
                        )
                        if (district.division.isNotBlank()) {
                            Text(
                                "${district.division} Division • ${if (lang == Lang.BN) district.countryBn else district.countryEn}",
                                fontSize = 11.sp,
                                fontFamily = font,
                                color = appColors.textSecondary
                            )
                        }
                    }
                    if (isSelected) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = appColors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
