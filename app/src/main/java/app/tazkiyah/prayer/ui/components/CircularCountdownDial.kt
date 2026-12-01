package app.tazkiyah.prayer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.local.LocalLang
import app.tazkiyah.prayer.data.model.NextPrayerInfo
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CircularCountdownDial(
    nextPrayerInfo: NextPrayerInfo?,
    modifier: Modifier = Modifier
) {
    val lang = LocalLang.current
    val progress = nextPrayerInfo?.progressFraction ?: 0.5f
    val waqtName = L10n.tr(lang, nextPrayerInfo?.nextPrayer?.nameBn ?: "আসর", nextPrayerInfo?.nextPrayer?.nameEn ?: "Asr")
    val countdown = if (lang == Lang.EN) nextPrayerInfo?.countdownStrEn ?: "00 : 00 : 00" else nextPrayerInfo?.countdownStrBn ?: "০০ : ০০ : ০০"

    Box(
        modifier = modifier.size(164.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
            val arcSize = Size(diameter, diameter)

            // 1. Background circular track
            drawArc(
                color = Color.White.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )

            // 2. Dynamic progress arc (starts from top 12 o'clock / -90 deg, clockwise)
            val sweepAngle = (progress * 360f).coerceIn(4f, 360f)
            drawArc(
                color = Color.White,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // 3. Thumb handle at tip of progress arc
            val angleRad = Math.toRadians((sweepAngle - 90.0))
            val radius = diameter / 2
            val center = Offset(size.width / 2, size.height / 2)
            val thumbX = center.x + radius * cos(angleRad).toFloat()
            val thumbY = center.y + radius * sin(angleRad).toFloat()

            // Outer white thumb
            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
            // Inner green dot
            drawCircle(
                color = Color(0xFF17654F),
                radius = 3.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
        }

        // Overlaid center text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = waqtName,
                color = Color.White,
                fontFamily = HindSiliguri,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = countdown,
                color = Color.White,
                fontFamily = HindSiliguri,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = L10n.tr(lang, "বাকি আছে", "Remaining"),
                color = Color.White.copy(alpha = 0.8f),
                fontFamily = HindSiliguri,
                fontSize = 11.sp
            )
        }
    }
}
