package app.tazkiyah.prayer.ui.screens.calendar

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.model.District
import app.tazkiyah.prayer.ui.theme.HindSiliguri
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import java.util.*

data class DayPrayerRow(
    val day: Int,
    val weekday: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val isToday: Boolean = false
)

@Composable
fun MonthlyCalendarScreen(
    district: District,
    onBack: () -> Unit
) {
    val appColors = LocalAppColors.current
    val context = LocalContext.current

    var calendarDate by remember {
        mutableStateOf(Calendar.getInstance())
    }

    val currentMonth = calendarDate.get(Calendar.MONTH)
    val currentYear = calendarDate.get(Calendar.YEAR)

    val monthsBn = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")
    val weekdaysBn = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")

    // Days in this month
    val daysInMonth = remember(currentYear, currentMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, currentYear)
            set(Calendar.MONTH, currentMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val todayCal = Calendar.getInstance()
    val isCurrentRealMonth = todayCal.get(Calendar.YEAR) == currentYear && todayCal.get(Calendar.MONTH) == currentMonth

    // Calculate prayer times for each day of the month
    val monthRows = remember(currentYear, currentMonth, district.id) {
        val list = mutableListOf<DayPrayerRow>()
        val cal = Calendar.getInstance()
        for (day in 1..daysInMonth) {
            cal.set(currentYear, currentMonth, day)
            val schedule = SolarCalculationEngine.calculatePrayerTimes(cal, district)
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0-based
            val dayName = weekdaysBn.getOrElse(dayOfWeek) { "" }
            val isToday = isCurrentRealMonth && todayCal.get(Calendar.DAY_OF_MONTH) == day

            list.add(
                DayPrayerRow(
                    day = day,
                    weekday = dayName,
                    fajr = schedule.prayers.getOrNull(0)?.timeFormatted ?: "",
                    sunrise = schedule.sunriseFormatted,
                    dhuhr = schedule.prayers.getOrNull(1)?.timeFormatted ?: "",
                    asr = schedule.prayers.getOrNull(2)?.timeFormatted ?: "",
                    maghrib = schedule.prayers.getOrNull(3)?.timeFormatted ?: "",
                    isha = schedule.prayers.getOrNull(4)?.timeFormatted ?: "",
                    isToday = isToday
                )
            )
        }
        list
    }

    fun navigateMonth(delta: Int) {
        val newCal = (calendarDate.clone() as Calendar).apply {
            add(Calendar.MONTH, delta)
        }
        calendarDate = newCal
    }

    fun printScheduleToPdf() {
        val monthName = monthsBn.getOrElse(currentMonth) { "" }
        val title = "তাযকিয়াহ — ${district.nameBn} জেলা ($monthName $currentYear)"
        val html = buildPrintableHtml(title, monthRows)

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val jobName = "Tazkiyah_${district.nameEn}_${currentYear}_${currentMonth + 1}"
                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.bg)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(appColors.surface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = appColors.text)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("মাসিক নামাজের সময়সূচী", fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = HindSiliguri, color = appColors.text)
                Text("${district.nameBn} জেলা", fontSize = 12.sp, fontFamily = HindSiliguri, color = appColors.primary)
            }
            // Real Print / Export to PDF button
            IconButton(onClick = { printScheduleToPdf() }) {
                Icon(Icons.Filled.Print, contentDescription = "Print PDF", tint = appColors.primary)
            }
        }

        // Month Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(appColors.surface)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navigateMonth(-1) }) {
                Icon(Icons.Filled.ChevronLeft, "Prev Month", tint = appColors.text)
            }
            Text(
                "${monthsBn.getOrElse(currentMonth) { "" }} ${SolarCalculationEngine.toBnNumber(currentYear)}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = HindSiliguri,
                color = appColors.text
            )
            IconButton(onClick = { navigateMonth(1) }) {
                Icon(Icons.Filled.ChevronRight, "Next Month", tint = appColors.text)
            }
        }

        // Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(appColors.primary.copy(alpha = 0.12f))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TableHeaderCell("তারিখ", 0.14f)
            TableHeaderCell("ফজর", 0.14f)
            TableHeaderCell("সূর্যোদয়", 0.14f)
            TableHeaderCell("যোহর", 0.14f)
            TableHeaderCell("আসর", 0.14f)
            TableHeaderCell("মাগরিব", 0.14f)
            TableHeaderCell("এশা", 0.16f)
        }

        // Table Rows List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(monthRows) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (row.isToday) appColors.primary.copy(alpha = 0.15f)
                            else if (row.day % 2 == 0) appColors.surface
                            else appColors.surface2
                        )
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(0.14f)) {
                        Text(
                            SolarCalculationEngine.toBnNumber(row.day),
                            fontSize = 12.sp,
                            fontWeight = if (row.isToday) FontWeight.Bold else FontWeight.Normal,
                            fontFamily = HindSiliguri,
                            color = if (row.isToday) appColors.primary else appColors.text
                        )
                        Text(row.weekday, fontSize = 10.sp, fontFamily = HindSiliguri, color = appColors.textSecondary)
                    }
                    TableCell(row.fajr, 0.14f, appColors.text)
                    TableCell(row.sunrise, 0.14f, appColors.textSecondary)
                    TableCell(row.dhuhr, 0.14f, appColors.text)
                    TableCell(row.asr, 0.14f, appColors.text)
                    TableCell(row.maghrib, 0.14f, appColors.primary, isBold = true)
                    TableCell(row.isha, 0.16f, appColors.text)
                }
                HorizontalDivider(color = appColors.border, thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun RowScope.TableHeaderCell(text: String, weight: Float) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = HindSiliguri,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(weight)
    )
}

@Composable
private fun RowScope.TableCell(text: String, weight: Float, color: Color, isBold: Boolean = false) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
        fontFamily = HindSiliguri,
        color = color,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(weight)
    )
}

private fun buildPrintableHtml(title: String, rows: List<DayPrayerRow>): String {
    val sb = StringBuilder()
    sb.append("""
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8"/>
            <title>$title</title>
            <style>
                body { font-family: sans-serif; margin: 20px; color: #193a33; }
                h2 { text-align: center; color: #17654f; margin-bottom: 4px; }
                p { text-align: center; font-size: 12px; color: #66756b; margin-top: 0; }
                table { width: 100%; border-collapse: collapse; margin-top: 15px; font-size: 11px; }
                th { background-color: #e8f0e8; color: #17654f; padding: 6px; border: 1px solid #ccc; text-align: center; }
                td { padding: 5px; border: 1px solid #ddd; text-align: center; }
                tr:nth-child(even) { background-color: #f7f8f3; }
                .footer { text-align: center; font-size: 10px; color: #888; margin-top: 20px; }
            </style>
        </head>
        <body>
            <h2>$title</h2>
            <p>প্রস্তুতকারক: তাযকিয়াহ (Tazkiyah) ইসলামিক অ্যাপ</p>
            <table>
                <thead>
                    <tr>
                        <th>তারিখ</th>
                        <th>বার</th>
                        <th>ফজর</th>
                        <th>সূর্যোদয়</th>
                        <th>যোহর</th>
                        <th>আসর</th>
                        <th>মাগরিব</th>
                        <th>এশা</th>
                    </tr>
                </thead>
                <tbody>
    """.trimIndent())

    for (r in rows) {
        sb.append("""
            <tr>
                <td><b>${r.day}</b></td>
                <td>${r.weekday}</td>
                <td>${r.fajr}</td>
                <td>${r.sunrise}</td>
                <td>${r.dhuhr}</td>
                <td>${r.asr}</td>
                <td style="color:#17654f; font-weight:bold;">${r.maghrib}</td>
                <td>${r.isha}</td>
            </tr>
        """.trimIndent())
    }

    sb.append("""
                </tbody>
            </table>
            <div class="footer">নির্ভুল সৌর গণনার ভিত্তিতে প্রস্তুতকৃত • Tazkiyah App</div>
        </body>
        </html>
    """.trimIndent())

    return sb.toString()
}
