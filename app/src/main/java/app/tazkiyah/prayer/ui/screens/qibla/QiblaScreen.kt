package app.tazkiyah.prayer.ui.screens.qibla

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.District
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont
import kotlin.math.*

@Composable
fun QiblaScreen(district: District?, onBack: () -> Unit) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current

    var deviceHeading by remember { mutableFloatStateOf(0f) }
    var hasCompass by remember { mutableStateOf(false) }
    var manualOffset by remember { mutableFloatStateOf(0f) }

    val qiblaAngle = remember(district) {
        calculateQiblaAngle(
            lat = district?.lat ?: 23.8103,
            lng = district?.lng ?: 90.4125
        )
    }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> System.arraycopy(event.values, 0, gravity, 0, event.values.size)
                    Sensor.TYPE_MAGNETIC_FIELD -> System.arraycopy(event.values, 0, geomagnetic, 0, event.values.size)
                }
                val R = FloatArray(9)
                val I = FloatArray(9)
                if (SensorManager.getRotationMatrix(R, I, gravity, geomagnetic)) {
                    val orientation = FloatArray(3)
                    SensorManager.getOrientation(R, orientation)
                    val azimuthDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    deviceHeading = ((azimuthDeg + 360) % 360)
                    hasCompass = true
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accelerometer != null && magnetometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
            sensorManager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val activeHeading = (deviceHeading + manualOffset + 360) % 360
    val relativeQibla = (qiblaAngle - activeHeading + 360) % 360
    val isAligned = relativeQibla < 6f || relativeQibla > 354f

    val animatedAngle by animateFloatAsState(
        targetValue = relativeQibla,
        animationSpec = tween(durationMillis = 200),
        label = "needleAngle"
    )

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
            Text(
                L10n.tr(lang, "কিবলা কম্পাস", "Qibla Compass"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = font,
                color = appColors.text,
                modifier = Modifier.weight(1f)
            )
            if (isAligned) {
                Text(L10n.tr(lang, "✓ সংযুক্ত!", "✓ Aligned!"), fontSize = 13.sp, fontFamily = font, color = appColors.primary, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(L10n.tr(lang, "বর্তমান অবস্থান", "Current Location"), fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary)
                        Text(
                            if (lang == Lang.EN) (district?.nameEn ?: "Dhaka") else (district?.nameBn ?: "ঢাকা"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = font,
                            color = appColors.text
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(L10n.tr(lang, "কিবলার দিক", "Qibla Bearing"), fontSize = 11.sp, fontFamily = font, color = appColors.textSecondary)
                        Text("${qiblaAngle.toInt()}°", fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.primary)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(300.dp)
                    .background(appColors.surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(280.dp)) {
                    drawCompassRose(this, appColors.primary, appColors.textSecondary)
                    rotate(animatedAngle) {
                        drawLine(
                            color = Color(0xFF17654F),
                            start = Offset(size.width / 2, size.height / 2),
                            end = Offset(size.width / 2, size.height * 0.12f),
                            strokeWidth = 8f
                        )
                        drawLine(
                            color = Color.Gray,
                            start = Offset(size.width / 2, size.height / 2),
                            end = Offset(size.width / 2, size.height * 0.88f),
                            strokeWidth = 6f
                        )
                    }
                    drawCircle(Color(0xFFFFA500), radius = 14f, center = Offset(size.width / 2, size.height / 2))
                    drawCircle(Color.White, radius = 7f, center = Offset(size.width / 2, size.height / 2))
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                        .background(appColors.primary.copy(0.1f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(L10n.tr(lang, "🕋 কিবলা", "🕋 Qibla"), fontSize = 11.sp, fontFamily = font, color = appColors.primary, fontWeight = FontWeight.Bold)
                }
            }

            if (!hasCompass) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = appColors.surface)
                ) {
                    Text(
                        L10n.tr(
                            lang,
                            "⚠️ কম্পাস সেন্সর সক্রিয় হচ্ছে... ডিভাইসটি আস্তে আস্তে ঘোরান।",
                            "⚠️ Activating compass sensor... Slowly rotate your device."
                        ),
                        fontSize = 13.sp,
                        fontFamily = font,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(14.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(L10n.tr(lang, "ম্যানুয়াল ক্যালিব্রেশন", "Manual Calibration"), fontSize = 12.sp, fontFamily = font, color = appColors.textSecondary)
                        Text("${activeHeading.toInt()}°", fontSize = 12.sp, fontFamily = font, color = appColors.primary, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = manualOffset,
                        onValueChange = { manualOffset = it },
                        valueRange = 0f..359f,
                        colors = SliderDefaults.colors(thumbColor = appColors.primary, activeTrackColor = appColors.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(L10n.tr(lang, "0° (উ)", "0° (N)"), fontSize = 10.sp, fontFamily = font, color = appColors.textSecondary)
                        Text(L10n.tr(lang, "90° (পূ)", "90° (E)"), fontSize = 10.sp, fontFamily = font, color = appColors.textSecondary)
                        Text(L10n.tr(lang, "180° (দ)", "180° (S)"), fontSize = 10.sp, fontFamily = font, color = appColors.textSecondary)
                        Text(L10n.tr(lang, "270° (প)", "270° (W)"), fontSize = 10.sp, fontFamily = font, color = appColors.textSecondary)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface2)
            ) {
                Text(
                    L10n.tr(
                        lang,
                        "📡 সেন্সর ব্যবহার করে দিক নির্ণয় করা হচ্ছে। কাছে লোহা বা চুম্বক থাকলে নির্ভুলতা কমে যেতে পারে। ম্যানুয়াল স্লাইডার দিয়ে ক্যালিব্রেট করুন।",
                        "📡 Using device sensors to detect direction. Keep away from metal or magnets for accuracy, or use the manual calibration slider."
                    ),
                    fontSize = 11.sp,
                    fontFamily = font,
                    color = appColors.textSecondary,
                    modifier = Modifier.padding(12.dp),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

private fun calculateQiblaAngle(lat: Double, lng: Double): Float {
    val phi1 = Math.toRadians(lat)
    val lambda1 = Math.toRadians(lng)
    val phi2 = Math.toRadians(21.4225)
    val lambda2 = Math.toRadians(39.8262)
    val y = sin(lambda2 - lambda1)
    val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(lambda2 - lambda1)
    val qibla = Math.toDegrees(atan2(y, x))
    return ((qibla + 360) % 360).toFloat()
}

private fun drawCompassRose(drawScope: DrawScope, primaryColor: Color, secondaryColor: Color) {
    val cx = drawScope.size.width / 2
    val cy = drawScope.size.height / 2
    val radius = drawScope.size.width / 2 - 4f

    drawScope.drawCircle(
        color = secondaryColor.copy(alpha = 0.1f),
        radius = radius,
        center = Offset(cx, cy),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
    )

    for (i in 0 until 12) {
        val angle = Math.toRadians((i * 30 - 90).toDouble())
        val outerR = radius - 4f
        val innerR = radius - (if (i % 3 == 0) 20f else 12f)
        drawScope.drawLine(
            color = secondaryColor.copy(alpha = 0.4f),
            start = Offset((cx + innerR * cos(angle)).toFloat(), (cy + innerR * sin(angle)).toFloat()),
            end = Offset((cx + outerR * cos(angle)).toFloat(), (cy + outerR * sin(angle)).toFloat()),
            strokeWidth = if (i % 3 == 0) 3f else 1.5f
        )
    }
}
