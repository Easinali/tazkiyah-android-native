package app.tazkiyah.prayer.ui.components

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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.District
import app.tazkiyah.prayer.data.repository.DistrictsRepository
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
    var search by remember { mutableStateOf("") }
    val allDistricts = remember { DistrictsRepository.districts }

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
                color = appColors.text
            )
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
                            if (lang == Lang.EN) district.nameEn else district.nameBn,
                            fontSize = 15.sp,
                            fontFamily = font,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) appColors.primary else appColors.text
                        )
                        if (district.division.isNotBlank()) {
                            Text(
                                "${district.division} Division • ${if (lang == Lang.EN) district.countryEn else district.countryBn}",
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
