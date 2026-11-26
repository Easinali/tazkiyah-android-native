package app.tazkiyah.prayer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.model.Prayer
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors

@Composable
fun WaqtCard(
    prayer: Prayer,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    var isAlarmOn by remember { mutableStateOf(true) }

    val borderColor = if (isActive) colors.primary else colors.border
    val borderWidth = if (isActive) 2.dp else 1.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface)
            .border(borderWidth, borderColor, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Alarm Bell Toggle
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isAlarmOn) colors.primaryLight else colors.surface2)
                .clickable { isAlarmOn = !isAlarmOn },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isAlarmOn) Icons.Default.Notifications else Icons.Default.NotificationsOff,
                contentDescription = "Toggle Alarm",
                tint = if (isAlarmOn) colors.primary else colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Center: Prayer Name, Meaning, Start-End Window
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = prayer.nameBn,
                    color = colors.text,
                    fontFamily = HindSiliguri,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.primaryLight)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "চলমান ওয়াক্ত",
                            color = colors.primary,
                            fontFamily = HindSiliguri,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "শুরু: ${prayer.startBn} • শেষ: ${prayer.endBn}",
                color = colors.textSecondary,
                fontFamily = HindSiliguri,
                fontSize = 12.sp
            )
        }

        // Right: Large Start Time Display
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = prayer.time12Bn,
                color = if (isActive) colors.primary else colors.text,
                fontFamily = HindSiliguri,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = prayer.meaning,
                color = colors.textSecondary,
                fontFamily = HindSiliguri,
                fontSize = 11.sp
            )
        }
    }
}
