package app.tazkiyah.prayer.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import app.tazkiyah.prayer.MainActivity
import app.tazkiyah.prayer.R
import app.tazkiyah.prayer.data.calculation.SolarCalculationEngine
import app.tazkiyah.prayer.data.local.L10n
import app.tazkiyah.prayer.data.local.Lang
import app.tazkiyah.prayer.data.local.LanguageManager
import app.tazkiyah.prayer.data.repository.DistrictsRepository
import app.tazkiyah.prayer.data.repository.InspirationsRepository
import java.util.Calendar
import java.util.concurrent.TimeUnit

object NotificationHelper {

    private const val CHANNEL_PRAYER = "tazkiyah_prayer_alerts"
    private const val CHANNEL_DAILY = "tazkiyah_daily_inspiration"
    private const val PREFS_NAME = "tazkiyah_notification_prefs"
    private const val KEY_ALERTS_ENABLED = "alerts_enabled"
    private const val KEY_ADHAN_AUDIO = "adhan_audio_enabled"
    private const val WORK_NAME = "tazkiyah_periodic_alert_worker"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isAlertsEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_ALERTS_ENABLED, false)

    fun setAlertsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ALERTS_ENABLED, enabled).apply()
        if (enabled) schedulePeriodicChecks(context) else WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    fun isAdhanAudioEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_ADHAN_AUDIO, true)

    fun setAdhanAudioEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ADHAN_AUDIO, enabled).apply()
    }

    // The real app logo (colour artwork) is shown as the large icon inside the
    // notification; the status bar itself gets the monochrome ic_notification.
    private fun appLogoBitmap(context: Context): android.graphics.Bitmap? = try {
        val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }
        android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.app_logo, opts)
    } catch (_: Exception) {
        null
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val prayerChan = NotificationChannel(
                CHANNEL_PRAYER,
                "Prayer & Adhan Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications when prayer waqt begins"
            }
            val dailyChan = NotificationChannel(
                CHANNEL_DAILY,
                "Daily Ayah & Hadith",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily Quran Ayah and Sahih Hadith inspiration"
            }
            nm.createNotificationChannel(prayerChan)
            nm.createNotificationChannel(dailyChan)
        }
    }

    fun showDailyInspirationNotification(context: Context, lang: Lang) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val inspiration = InspirationsRepository.getTodayInspiration(Calendar.getInstance())
        val title = L10n.tr(lang, "আজকের কুরআনের আয়াত ও হাদিস", "Today's Ayah & Hadith")
        val ayahStr = if (lang == Lang.EN) "${inspiration.ayah.en} (${inspiration.ayah.surahEn})" else "${inspiration.ayah.bn} (${inspiration.ayah.surah})"
        val hadithStr = if (lang == Lang.EN) "${inspiration.hadith.en} (${inspiration.hadith.refEn})" else "${inspiration.hadith.bn} (${inspiration.hadith.ref})"
        val fullBody = "${L10n.tr(lang, "আয়াত", "Ayah")}: \"$ayahStr\"\n\n${L10n.tr(lang, "হাদিস", "Hadith")}: \"$hadithStr\""

        val tapIntent = PendingIntent.getActivity(
            context,
            100,
            Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setLargeIcon(appLogoBitmap(context))
            .setContentTitle(title)
            .setContentText(ayahStr)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullBody))
            .setContentIntent(tapIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(101, notif)
        } catch (_: SecurityException) {
        }
    }

    fun showPrayerWaqtNotification(context: Context, prayerName: String, timeStr: String, districtName: String, lang: Lang) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val title = "$prayerName ${L10n.tr(lang, "সালাতের ওয়াক্ত শুরু হয়েছে!", "Prayer Time Started!")}"
        val body = "$districtName • $prayerName ($timeStr)"

        val tapIntent = PendingIntent.getActivity(
            context,
            102,
            Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_PRAYER)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setLargeIcon(appLogoBitmap(context))
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(tapIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(102, notif)
            if (isAdhanAudioEnabled(context)) {
                AdhanPlayer.playAdhanChime()
            }
        } catch (_: SecurityException) {
        }
    }

    fun schedulePeriodicChecks(context: Context) {
        val req = PeriodicWorkRequestBuilder<DailyAndWaqtAlertWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            req
        )
    }
}

class DailyAndWaqtAlertWorker(
    appContext: Context,
    params: WorkerParameters
) : Worker(appContext, params) {

    override fun doWork(): Result {
        if (!NotificationHelper.isAlertsEnabled(applicationContext)) return Result.success()
        val lang = LanguageManager.getLang(applicationContext)
        val prefs = applicationContext.getSharedPreferences("tazkiyah_worker_state", Context.MODE_PRIVATE)
        val now = Calendar.getInstance()
        val dayKey = "${now.get(Calendar.YEAR)}-${now.get(Calendar.DAY_OF_YEAR)}"

        // Send daily inspiration once per day
        if (prefs.getString("last_inspiration_day", "") != dayKey) {
            NotificationHelper.showDailyInspirationNotification(applicationContext, lang)
            prefs.edit().putString("last_inspiration_day", dayKey).apply()
        }

        // Check if current time is within 15 minutes of a prayer start window
        val savedDistrictId = applicationContext
            .getSharedPreferences("tazkiyah_prefs", Context.MODE_PRIVATE)
            .getString("selected_district_id", null)
        val district = DistrictsRepository.districts.find { it.id == savedDistrictId }
            ?: DistrictsRepository.defaultDistrict
        val calcMethod = app.tazkiyah.prayer.data.calculation.PrayerCalcMethod.fromId(
            applicationContext.getSharedPreferences("tazkiyah_prefs", Context.MODE_PRIVATE).getString("prayer_calc_method", null)
        )
        val schedule = SolarCalculationEngine.calculatePrayerTimes(now, district, method = calcMethod)
        val curMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        for (p in schedule.prayers) {
            if (curMin in p.rawMinutes..(p.rawMinutes + 14)) {
                val waqtKey = "$dayKey-${p.id}"
                if (prefs.getString("last_waqt_alert", "") != waqtKey) {
                    val pName = if (lang == Lang.EN) p.nameEn else p.nameBn
                    val pTime = if (lang == Lang.EN) p.time12En else p.time12Bn
                    val dName = if (lang == Lang.EN) district.nameEn else district.nameBn
                    NotificationHelper.showPrayerWaqtNotification(applicationContext, pName, pTime, dName, lang)
                    prefs.edit().putString("last_waqt_alert", waqtKey).apply()
                }
            }
        }
        return Result.success()
    }
}
