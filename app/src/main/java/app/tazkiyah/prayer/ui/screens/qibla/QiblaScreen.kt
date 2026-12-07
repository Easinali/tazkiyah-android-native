package app.tazkiyah.prayer.ui.screens.qibla

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.District
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont
import app.tazkiyah.prayer.ui.theme.uiLineHeight
import java.util.Locale
import kotlin.math.*

@Composable
fun QiblaScreen(district: District?, onBack: () -> Unit) {
    val appColors = LocalAppColors.current
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current
    BackHandler { onBack() }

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

    val formattedBearing = remember(qiblaAngle, lang) {
        val raw = String.format(Locale.US, "%.1f", qiblaAngle)
        if (lang == Lang.BN) SolarCalculationEngine.toBnNumber(raw) else raw
    }

    val directionSubtitle = remember(qiblaAngle, lang) {
        qiblaDirectionHint(qiblaAngle, lang)
    }

    val locationText = remember(district, lang) {
        val city = if (lang == Lang.BN) (district?.nameBn ?: "ঢাকা") else (district?.nameEn ?: "Dhaka")
        val country = L10n.tr(lang, "বাংলাদেশ", "Bangladesh")
        "$city, $country"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
        // Header matching reference screenshot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = L10n.tr(lang, "পিছনে", "Back"),
                    tint = appColors.text
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = L10n.tr(lang, "কিবলা", "Qibla"),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.text
                )
                Text(
                    text = L10n.tr(lang, "কাবার দিকে মুখ করুন", "Face towards the Kaaba"),
                    fontSize = 12.sp,
                    fontFamily = font,
                    color = appColors.textSecondary
                )
            }
            IconButton(
                onClick = {
                    manualOffset = 0f
                    Toast.makeText(
                        context,
                        L10n.tr(lang, "কম্পাস ক্যালিব্রেশন রিসেট করা হয়েছে", "Compass calibration reset"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = L10n.tr(lang, "রিসেট", "Reset"),
                    tint = appColors.textSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Centered Location Line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = appColors.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = locationText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = font,
                    color = appColors.primary
                )
            }

            // Minimalist Circular Compass Dial with Two-Tone Needle
            Box(
                modifier = Modifier.size(268.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawReferenceCompassDial(
                        drawScope = this,
                        primaryColor = appColors.primary,
                        surfaceColor = appColors.surface,
                        secondaryColor = appColors.textSecondary
                    )
                    rotate(animatedAngle) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val frontTipY = size.height * 0.14f
                        val backTipY = size.height * 0.86f
                        val halfWidth = size.width * 0.068f
                        val shoulderY = cy - size.height * 0.045f
                        val backShoulderY = cy + size.height * 0.045f

                        // Front pointer (Qibla direction)
                        val frontPath = Path().apply {
                            moveTo(cx, frontTipY)
                            lineTo(cx + halfWidth, backShoulderY)
                            lineTo(cx, cy + size.height * 0.015f)
                            lineTo(cx - halfWidth, backShoulderY)
                            close()
                        }
                        drawPath(frontPath, color = appColors.primary)

                        // Tail pointer
                        val tailPath = Path().apply {
                            moveTo(cx, backTipY)
                            lineTo(cx + halfWidth * 0.65f, shoulderY)
                            lineTo(cx, cy)
                            lineTo(cx - halfWidth * 0.65f, shoulderY)
                            close()
                        }
                        drawPath(tailPath, color = appColors.primary.copy(alpha = 0.22f))
                    }

                    // Center pivot dot
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(color = appColors.primary, radius = 14.dp.toPx(), center = center)
                    drawCircle(color = appColors.surface, radius = 9.dp.toPx(), center = center)
                }

                // Cardinal Directions inside the ring
                val nLabel = L10n.tr(lang, "উ", "N")
                val eLabel = L10n.tr(lang, "পূ", "E")
                val sLabel = L10n.tr(lang, "দ", "S")
                val wLabel = L10n.tr(lang, "প", "W")

                Text(
                    text = nLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.textSecondary,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 34.dp)
                )
                Text(
                    text = eLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.textSecondary,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 36.dp)
                )
                Text(
                    text = sLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.textSecondary,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 34.dp)
                )
                Text(
                    text = wLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.textSecondary,
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 36.dp)
                )
            }

            // Bearing Readout
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = L10n.tr(lang, "কিবলার দিক", "Qibla Direction"),
                    fontSize = 13.sp,
                    fontFamily = font,
                    color = appColors.textSecondary
                )
                Text(
                    text = "${formattedBearing}°",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = font,
                    color = appColors.primary
                )
                Text(
                    text = if (isAligned) L10n.tr(lang, "✓ কিবলার দিকেই মুখ করা হয়েছে!", "✓ Facing Qibla!") else directionSubtitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = font,
                    color = if (isAligned) appColors.primary else appColors.text,
                    textAlign = TextAlign.Center
                )
            }

            // Instruction Card (soft primary tint matching reference)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(appColors.primary.copy(alpha = 0.08f))
                    .border(1.dp, appColors.primary.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = null,
                        tint = appColors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = L10n.tr(lang, "ফোনটি সমতল করে ধরুন", "Hold your phone flat"),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = font,
                        color = appColors.text
                    )
                }
                Text(
                    text = L10n.tr(
                        lang,
                        "চুম্বক ও ধাতব বস্তু থেকে দূরে রাখুন।\nদিক ঠিক করতে ফোনটি কয়েকবার ৮-এর মতো ঘুরিয়ে নিন।",
                        "Keep away from magnets and metal objects.\nMove your phone in a figure-8 motion to calibrate."
                    ),
                    fontSize = 12.sp,
                    fontFamily = font,
                    lineHeight = uiLineHeight(lang, 12f),
                    color = appColors.textSecondary
                )
            }

            if (!hasCompass) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = L10n.tr(
                            lang,
                            "নমুনা কম্পাস • ডিভাইসে ক্যালিব্রেশন প্রয়োজন",
                            "Sample compass • Device calibration needed"
                        ),
                        fontSize = 11.sp,
                        fontFamily = font,
                        color = appColors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Slider(
                        value = manualOffset,
                        onValueChange = { manualOffset = it },
                        valueRange = 0f..359f,
                        colors = SliderDefaults.colors(thumbColor = appColors.primary, activeTrackColor = appColors.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Text(
                    text = L10n.tr(lang, "✓ ডিভাইস কম্পাস সেন্সর সক্রিয়", "✓ Device compass sensor active"),
                    fontSize = 11.sp,
                    fontFamily = font,
                    color = appColors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun qiblaDirectionHint(angle: Float, lang: Lang): String {
    return when {
        angle in 247.5f..292.5f && angle > 270f -> L10n.tr(lang, "পশ্চিম থেকে সামান্য উত্তরে", "Slightly North of West")
        angle in 247.5f..292.5f && angle < 270f -> L10n.tr(lang, "পশ্চিম থেকে সামান্য দক্ষিণে", "Slightly South of West")
        angle in 292.5f..337.5f -> L10n.tr(lang, "উত্তর-পশ্চিম দিকে", "Towards North-West")
        angle in 202.5f..247.5f -> L10n.tr(lang, "দক্ষিণ-পশ্চিম দিকে", "Towards South-West")
        angle in 22.5f..67.5f -> L10n.tr(lang, "উত্তর-পূর্ব দিকে", "Towards North-East")
        angle in 67.5f..112.5f -> L10n.tr(lang, "পূর্ব দিকে", "Towards East")
        angle in 112.5f..157.5f -> L10n.tr(lang, "দক্ষিণ-পূর্ব দিকে", "Towards South-East")
        angle in 157.5f..202.5f -> L10n.tr(lang, "দক্ষিণ দিকে", "Towards South")
        else -> L10n.tr(lang, "উত্তর দিকে", "Towards North")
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

private fun drawReferenceCompassDial(
    drawScope: DrawScope,
    primaryColor: Color,
    surfaceColor: Color,
    secondaryColor: Color
) {
    val cx = drawScope.size.width / 2f
    val cy = drawScope.size.height / 2f
    val outerRadius = drawScope.size.width / 2f - 4f
    val innerRadius = outerRadius * 0.80f

    // Soft mint-tinted outer ring
    drawScope.drawCircle(
        color = primaryColor.copy(alpha = 0.08f),
        radius = outerRadius,
        center = Offset(cx, cy)
    )
    drawScope.drawCircle(
        color = primaryColor.copy(alpha = 0.22f),
        radius = outerRadius,
        center = Offset(cx, cy),
        style = Stroke(width = 3f)
    )

    // Clean inner circle
    drawScope.drawCircle(
        color = surfaceColor,
        radius = innerRadius,
        center = Offset(cx, cy)
    )
    drawScope.drawCircle(
        color = primaryColor.copy(alpha = 0.14f),
        radius = innerRadius,
        center = Offset(cx, cy),
        style = Stroke(width = 2f)
    )

    // 24 radial tick marks around the perimeter
    for (i in 0 until 24) {
        val deg = i * 15.0 - 90.0
        val rad = Math.toRadians(deg)
        val isCardinal = i % 6 == 0
        val isMedium = i % 2 == 0
        val tickOuter = outerRadius - 6f
        val tickInner = outerRadius - when {
            isCardinal -> 24f
            isMedium -> 18f
            else -> 12f
        }
        drawScope.drawLine(
            color = secondaryColor.copy(alpha = if (isCardinal) 0.55f else 0.28f),
            start = Offset((cx + tickInner * cos(rad)).toFloat(), (cy + tickInner * sin(rad)).toFloat()),
            end = Offset((cx + tickOuter * cos(rad)).toFloat(), (cy + tickOuter * sin(rad)).toFloat()),
            strokeWidth = if (isCardinal) 3.5f else 2f
        )
    }
}
