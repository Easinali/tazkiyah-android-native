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
import app.tazkiyah.prayer.data.local.AppStrings
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.NextPrayerInfo
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CircularCountdownDial(
    nextPrayerInfo: NextPrayerInfo?,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val progress = nextPrayerInfo?.progressFraction ?: 0.5f
    val waqtName = AppStrings.prayerName(
        id = nextPrayerInfo?.nextPrayer?.id ?: "asr",
        lang = lang,
        defaultBn = nextPrayerInfo?.nextPrayer?.nameBn ?: "আসর",
        defaultEn = nextPrayerInfo?.nextPrayer?.nameEn ?: "Asr"
    )
    val countdown = if (lang == Lang.BN) {
        nextPrayerInfo?.countdownStrBn ?: "০০ : ০০ : ০০"
    } else {
        nextPrayerInfo?.countdownStrEn ?: "00 : 00 : 00"
    }

    Box(
        modifier = modifier.size(164.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
            val arcSize = Size(diameter, diameter)

            drawArc(
                color = Color.White.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )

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

            val angleRad = Math.toRadians((sweepAngle - 90.0))
            val radius = diameter / 2
            val center = Offset(size.width / 2, size.height / 2)
            val thumbX = center.x + radius * cos(angleRad).toFloat()
            val thumbY = center.y + radius * sin(angleRad).toFloat()

            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
            drawCircle(
                color = Color(0xFF17654F),
                radius = 3.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = waqtName,
                color = Color.White,
                fontFamily = font,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = countdown,
                color = Color.White,
                fontFamily = font,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = L10n.tr(lang, "বাকি আছে", "Remaining"),
                color = Color.White.copy(alpha = 0.8f),
                fontFamily = font,
                fontSize = 11.sp
            )
        }
    }
}
