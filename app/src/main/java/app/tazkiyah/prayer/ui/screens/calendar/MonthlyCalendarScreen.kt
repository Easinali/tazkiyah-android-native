package app.tazkiyah.prayer.ui.screens.calendar

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.model.District
import app.tazkiyah.prayer.ui.theme.LocalAppColors
import app.tazkiyah.prayer.ui.theme.LocalAppLanguage
import app.tazkiyah.prayer.ui.theme.uiFont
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
    val lang = LocalAppLanguage.current
    val font = uiFont(lang)
    val context = LocalContext.current

    var calendarDate by remember {
        mutableStateOf(Calendar.getInstance())
    }

    val currentMonth = calendarDate.get(Calendar.MONTH)
    val currentYear = calendarDate.get(Calendar.YEAR)

    val monthsBn = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")
    val monthsEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    val weekdaysBn = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
    val weekdaysEn = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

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

    val monthRows = remember(currentYear, currentMonth, district.id, lang) {
        val calcMethod = app.tazkiyah.prayer.data.calculation.PrayerCalcMethod.fromId(
            context.getSharedPreferences("tazkiyah_prefs", Context.MODE_PRIVATE).getString("prayer_calc_method", null)
        )
        val list = mutableListOf<DayPrayerRow>()
        val cal = Calendar.getInstance()
        for (day in 1..daysInMonth) {
            cal.set(currentYear, currentMonth, day)
            val schedule = SolarCalculationEngine.calculatePrayerTimes(cal, district, method = calcMethod)
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
            val dayName = if (lang == Lang.BN) weekdaysBn.getOrElse(dayOfWeek) { "" } else weekdaysEn.getOrElse(dayOfWeek) { "" }
            val isToday = isCurrentRealMonth && todayCal.get(Calendar.DAY_OF_MONTH) == day

            list.add(
                DayPrayerRow(
                    day = day,
                    weekday = dayName,
                    fajr = if (lang == Lang.BN) schedule.prayers.getOrNull(0)?.time12Bn ?: "" else schedule.prayers.getOrNull(0)?.time12En ?: "",
                    sunrise = if (lang == Lang.BN) schedule.sunrise.time12Bn else schedule.sunrise.time12En,
                    dhuhr = if (lang == Lang.BN) schedule.prayers.getOrNull(1)?.time12Bn ?: "" else schedule.prayers.getOrNull(1)?.time12En ?: "",
                    asr = if (lang == Lang.BN) schedule.prayers.getOrNull(2)?.time12Bn ?: "" else schedule.prayers.getOrNull(2)?.time12En ?: "",
                    maghrib = if (lang == Lang.BN) schedule.prayers.getOrNull(3)?.time12Bn ?: "" else schedule.prayers.getOrNull(3)?.time12En ?: "",
                    isha = if (lang == Lang.BN) schedule.prayers.getOrNull(4)?.time12Bn ?: "" else schedule.prayers.getOrNull(4)?.time12En ?: "",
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
        val monthName = if (lang == Lang.BN) monthsBn.getOrElse(currentMonth) { "" } else monthsEn.getOrElse(currentMonth) { "" }
        val title = if (lang == Lang.BN) {
            "তাযকিয়াহ — ${district.nameBn} জেলা ($monthName $currentYear)"
        } else {
            "Tazkiyah — ${district.nameEn} ($monthName $currentYear)"
        }
        val html = buildPrintableHtml(title, monthRows, lang)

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
                Text(L10n.tr(lang, "মাসিক নামাজের সময়সূচী", "Monthly Prayer Schedule"), fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = font, color = appColors.text)
                Text(
                    if (lang == Lang.BN) "${district.nameBn} জেলা" else "${district.nameEn} District",
                    fontSize = 12.sp,
                    fontFamily = font,
                    color = appColors.primary
                )
            }
            IconButton(onClick = { printScheduleToPdf() }) {
                Icon(Icons.Filled.Print, contentDescription = L10n.tr(lang, "পিডিএফ প্রিন্ট", "Print PDF"), tint = appColors.primary)
            }
        }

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
            val monthTitle = if (lang == Lang.BN) {
                "${monthsBn.getOrElse(currentMonth) { "" }} ${SolarCalculationEngine.toBnNumber(currentYear)}"
            } else {
                "${monthsEn.getOrElse(currentMonth) { "" }} $currentYear"
            }
            Text(
                monthTitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = font,
                color = appColors.text
            )
            IconButton(onClick = { navigateMonth(1) }) {
                Icon(Icons.Filled.ChevronRight, "Next Month", tint = appColors.text)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(appColors.primary.copy(alpha = 0.12f))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TableHeaderCell(L10n.tr(lang, "তারিখ", "Date"), 0.14f, appColors.text, font)
            TableHeaderCell(L10n.tr(lang, "ফজর", "Fajr"), 0.14f, appColors.text, font)
            TableHeaderCell(L10n.tr(lang, "সূর্যোদয়", "Sunrise"), 0.14f, appColors.text, font)
            TableHeaderCell(L10n.tr(lang, "যোহর", "Dhuhr"), 0.14f, appColors.text, font)
            TableHeaderCell(L10n.tr(lang, "আসর", "Asr"), 0.14f, appColors.text, font)
            TableHeaderCell(L10n.tr(lang, "মাগরিব", "Maghrib"), 0.14f, appColors.text, font)
            TableHeaderCell(L10n.tr(lang, "এশা", "Isha"), 0.16f, appColors.text, font)
        }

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
                            if (lang == Lang.BN) SolarCalculationEngine.toBnNumber(row.day) else "${row.day}",
                            fontSize = 12.sp,
                            fontWeight = if (row.isToday) FontWeight.Bold else FontWeight.Normal,
                            fontFamily = font,
                            color = if (row.isToday) appColors.primary else appColors.text
                        )
                        Text(row.weekday, fontSize = 10.sp, fontFamily = font, color = appColors.textSecondary)
                    }
                    TableCell(row.fajr, 0.14f, appColors.text, font)
                    TableCell(row.sunrise, 0.14f, appColors.textSecondary, font)
                    TableCell(row.dhuhr, 0.14f, appColors.text, font)
                    TableCell(row.asr, 0.14f, appColors.text, font)
                    TableCell(row.maghrib, 0.14f, appColors.primary, font, isBold = true)
                    TableCell(row.isha, 0.16f, appColors.text, font)
                }
                HorizontalDivider(color = appColors.border, thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun RowScope.TableHeaderCell(text: String, weight: Float, color: Color, font: androidx.compose.ui.text.font.FontFamily) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = font,
        color = color,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(weight)
    )
}

@Composable
private fun RowScope.TableCell(text: String, weight: Float, color: Color, font: androidx.compose.ui.text.font.FontFamily, isBold: Boolean = false) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
        fontFamily = font,
        color = color,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(weight)
    )
}

private fun String.htmlEscape(): String =
    replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

private fun buildPrintableHtml(title: String, rows: List<DayPrayerRow>, lang: Lang): String {
    val sb = StringBuilder()
    val subtitle = L10n.tr(lang, "প্রস্তুতকারক: তাযকিয়াহ (Tazkiyah) ইসলামিক অ্যাপ", "Prepared by: Tazkiyah Islamic Companion App")
    val footer = L10n.tr(lang, "নির্ভুল সৌর গণনার ভিত্তিতে প্রস্তুতকৃত • Tazkiyah App", "Generated using accurate solar calculation • Tazkiyah App")
    sb.append("""
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8"/>
            <title>${title.htmlEscape()}</title>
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
            <h2>${title.htmlEscape()}</h2>
            <p>$subtitle</p>
            <table>
                <thead>
                    <tr>
                        <th>${L10n.tr(lang, "তারিখ", "Date")}</th>
                        <th>${L10n.tr(lang, "বার", "Day")}</th>
                        <th>${L10n.tr(lang, "ফজর", "Fajr")}</th>
                        <th>${L10n.tr(lang, "সূর্যোদয়", "Sunrise")}</th>
                        <th>${L10n.tr(lang, "যোহর", "Dhuhr")}</th>
                        <th>${L10n.tr(lang, "আসর", "Asr")}</th>
                        <th>${L10n.tr(lang, "মাগরিব", "Maghrib")}</th>
                        <th>${L10n.tr(lang, "এশা", "Isha")}</th>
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
            <div class="footer">$footer</div>
        </body>
        </html>
    """.trimIndent())

    return sb.toString()
}
