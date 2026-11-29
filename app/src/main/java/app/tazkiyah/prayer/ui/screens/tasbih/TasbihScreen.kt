package app.tazkiyah.prayer.ui.screens.tasbih

import android.os.VibrationEffect
import android.os.Vibrator
import android.os.Build
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.ui.theme.Amiri
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors

data class DhikrOption(val id: String, val ar: String, val bn: String, val en: String, val target: Int)

@Composable
fun TasbihScreen(onBack: () -> Unit) {
    val appColors = LocalAppColors.current
    val context = LocalContext.current

    val dhikrOptions = remember {
        listOf(
            DhikrOption("subhanallah", "سُبْحَانَ اللَّهُ", "সুবহানাল্লাহ", "SubhanAllah", 33),
            DhikrOption("alhamdulillah", "الْحَمْدُ لِلَّهُ", "আলহামদুলিল্লাহ", "Alhamdulillah", 33),
            DhikrOption("allahuakbar", "اللَّهُ أَكْبَرُ", "আল্লাহু আকবার", "Allahu Akbar", 34),
            DhikrOption("lailahaillallah", "لَا إِلَٰهَ إِلَّا اللَّهُ", "লা ইলাহা ইল্লাল্লাহ", "La ilaha illallah", 100),
            DhikrOption("astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "আস্তাগফিরুল্লাহ", "Astaghfirullah", 100),
        )
    }

    var selectedDhikr by remember { mutableStateOf(dhikrOptions[0]) }
    var count by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var pressed by remember { mutableStateOf(false) }

    fun vibrate(isComplete: Boolean) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (isComplete) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 100, 50, 100), -1))
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(if (isComplete) 150L else 25L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
        // Top bar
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
                "ডিজিটাল তাসবিহ",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = appColors.text,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { count = 0 }) {
                Icon(Icons.Filled.Refresh, "Reset", tint = appColors.textSecondary)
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
            // Dhikr selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                dhikrOptions.forEach { option ->
                    FilterChip(
                        selected = selectedDhikr.id == option.id,
                        onClick = { selectedDhikr = option; count = 0 },
                        label = {
                            Text(
                                "${option.bn} (${option.target})",
                                fontSize = 11.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = appColors.primary,
                            selectedLabelColor = Color.White,
                            containerColor = appColors.surface,
                            labelColor = appColors.textSecondary
                        )
                    )
                }
            }

            // Current dhikr display
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        selectedDhikr.ar,
                        fontSize = 34.sp,
                        fontFamily = Amiri,
                        fontWeight = FontWeight.Bold,
                        color = appColors.primary,
                        style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
                        textAlign = TextAlign.Center,
                        lineHeight = 50.sp
                    )
                    Text(
                        selectedDhikr.bn,
                        fontSize = 18.sp,
                        fontFamily = HindSiliguri,
                        fontWeight = FontWeight.SemiBold,
                        color = appColors.text
                    )
                    Text(
                        "টার্গেট: ${selectedDhikr.target} বার • মোট গণনা: $totalCount",
                        fontSize = 12.sp,
                        color = appColors.textSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Big tap button
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .scale(if (pressed) 0.95f else 1f)
                    .background(
                        if (count % selectedDhikr.target == 0 && count > 0)
                            Color(0xFF17654F)
                        else appColors.primary,
                        CircleShape
                    )
                    .clickable(interactionSource = interactionSource, indication = null) {
                        count++
                        totalCount++
                        val isComplete = count % selectedDhikr.target == 0
                        vibrate(isComplete)
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "$count",
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 80.sp
                    )
                    Text(
                        "স্পর্শ করে গণনা করুন",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        "${count % selectedDhikr.target} / ${selectedDhikr.target}",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Completed cycles
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = appColors.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("সম্পূর্ণ চক্র:", fontSize = 14.sp, color = appColors.textSecondary)
                    Text(
                        "${count / selectedDhikr.target} বার",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = appColors.primary
                    )
                }
            }

            // Progress bar
            LinearProgressIndicator(
                progress = { (count % selectedDhikr.target).toFloat() / selectedDhikr.target },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = appColors.primary,
                trackColor = appColors.surface2
            )
        }
    }
}
