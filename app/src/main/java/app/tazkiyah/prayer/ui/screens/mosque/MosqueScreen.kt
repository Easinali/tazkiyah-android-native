package app.tazkiyah.prayer.ui.screens.mosque

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.model.Mosque
import app.tazkiyah.prayer.data.repository.MosquesRepository
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors

@Composable
fun MosqueScreen(
    onMosqueClick: (Mosque) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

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
                text = "কাছের মসজিদ ও জামা'আত",
                color = colors.text,
                fontFamily = HindSiliguri,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = "প্রতিদিনের জামা'আতের সঠিক সময়সূচী ও সুযোগ-সুবিধা",
                color = colors.textSecondary,
                fontFamily = HindSiliguri,
                fontSize = 12.sp
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(MosquesRepository.mosques.size) { index ->
                val mosque = MosquesRepository.mosques[index]
                MosqueItemCard(
                    mosque = mosque,
                    onClick = { onMosqueClick(mosque) }
                )
            }
        }
    }
}

@Composable
fun MosqueItemCard(
    mosque: Mosque,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primaryLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mosque,
                        contentDescription = "Mosque",
                        tint = colors.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Text(
                        text = mosque.nameBn,
                        color = colors.text,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Location",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${mosque.areaBn} • ${mosque.distanceBn}",
                            color = colors.textSecondary,
                            fontFamily = HindSiliguri,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Jamaat Times Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surface2)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            val times = listOf(
                "ফজর" to (mosque.jamaatTimes["fajr"] ?: "-"),
                "যোহর" to (mosque.jamaatTimes["dhuhr"] ?: "-"),
                "আসর" to (mosque.jamaatTimes["asr"] ?: "-"),
                "মাগরিব" to (mosque.jamaatTimes["maghrib"] ?: "-"),
                "ইশা" to (mosque.jamaatTimes["isha"] ?: "-")
            )

            times.forEach { (name, time) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = name,
                        color = colors.textSecondary,
                        fontFamily = HindSiliguri,
                        fontSize = 10.sp
                    )
                    Text(
                        text = time,
                        color = colors.primary,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
