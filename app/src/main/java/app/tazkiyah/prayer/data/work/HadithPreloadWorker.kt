package app.tazkiyah.prayer.data.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.tazkiyah.prayer.data.local.LanguageManager
import app.tazkiyah.prayer.data.repository.HadithRepository
import java.util.concurrent.TimeUnit

/**
 * Downloads every chapter of every hadith book in the background so the whole
 * Hadith section works offline. Files are cached on disk by HadithRepository;
 * a run that is interrupted (network lost, system stop) simply resumes where it
 * left off because finished files are skipped.
 */
class HadithPreloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val lang = LanguageManager.getLang(context)
        val books = HadithRepository.getBooks(context)

        var consecutiveFailures = 0
        for (book in books) {
            val chapters = HadithRepository.getChaptersForBook(context, book.id)
            for (chapter in chapters) {
                if (isStopped) return Result.retry()
                val ok = HadithRepository.prefetchChapter(context, book, chapter, lang)
                if (ok) {
                    consecutiveFailures = 0
                } else {
                    consecutiveFailures++
                    // Several failures in a row means the connection dropped: try again later.
                    if (consecutiveFailures >= 5) return Result.retry()
                }
            }
        }

        prefs(context).edit().putBoolean(doneKey(lang.name), true).apply()
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "tazkiyah_hadith_preload"
        private const val PREFS = "tazkiyah_prefs"
        const val KEY_ANY_NETWORK = "hadith_preload_any_network"

        private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        private fun doneKey(langName: String) = "hadith_preload_done_$langName"

        /** True when downloads may also use mobile data; false = Wi-Fi / unmetered only. */
        fun isAnyNetworkAllowed(context: Context): Boolean =
            prefs(context).getBoolean(KEY_ANY_NETWORK, false)

        fun setAnyNetworkAllowed(context: Context, allowed: Boolean) {
            prefs(context).edit().putBoolean(KEY_ANY_NETWORK, allowed).apply()
            // Re-queue with the new network rule; finished files are never downloaded twice.
            schedule(context, replace = true, force = true)
        }

        /**
         * Queues the preload. By default it does nothing if everything for the current
         * language was already downloaded; pass force = true to run again anyway.
         */
        fun schedule(context: Context, replace: Boolean = false, force: Boolean = false) {
            val appContext = context.applicationContext
            val lang = LanguageManager.getLang(appContext)
            if (!force && prefs(appContext).getBoolean(doneKey(lang.name), false)) return

            val network = if (isAnyNetworkAllowed(appContext)) NetworkType.CONNECTED else NetworkType.UNMETERED
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(network)
                .setRequiresStorageNotLow(true)
                .setRequiresBatteryNotLow(true)
                .build()
            val request = OneTimeWorkRequestBuilder<HadithPreloadWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.LINEAR, 5, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(appContext).enqueueUniqueWork(
                WORK_NAME,
                if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
                request
            )
        }
    }
}
