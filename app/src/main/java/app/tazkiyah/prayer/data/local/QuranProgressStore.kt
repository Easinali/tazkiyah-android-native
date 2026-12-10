package app.tazkiyah.prayer.data.local

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * Local-only reading progress for the Quran section:
 *  - last read position (updated automatically while scrolling a surah)
 *  - one pinned position (the reader's own "keep this" marker)
 *  - a list of bookmarked ayahs (newest first)
 */
object QuranProgressStore {

    data class Position(val surah: Int, val ayah: Int)

    private const val PREFS = "tazkiyah_prefs"
    private const val KEY_LAST = "quran_last_read"
    private const val KEY_PIN = "quran_pinned"
    private const val KEY_BOOKMARKS = "quran_bookmarks"

    // Bumped on every write so Compose screens that read the store refresh.
    var version by mutableIntStateOf(0)
        private set

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun encode(p: Position) = "${p.surah}:${p.ayah}"

    private fun decode(s: String?): Position? {
        if (s.isNullOrBlank()) return null
        val parts = s.split(":")
        if (parts.size != 2) return null
        val surah = parts[0].toIntOrNull() ?: return null
        val ayah = parts[1].toIntOrNull() ?: return null
        if (surah !in 1..114 || ayah < 1) return null
        return Position(surah, ayah)
    }

    fun getLastRead(context: Context): Position? = decode(prefs(context).getString(KEY_LAST, null))

    fun setLastRead(context: Context, position: Position) {
        if (getLastRead(context) == position) return
        prefs(context).edit().putString(KEY_LAST, encode(position)).apply()
        version++
    }

    fun getPinned(context: Context): Position? = decode(prefs(context).getString(KEY_PIN, null))

    fun isPinned(context: Context, position: Position): Boolean = getPinned(context) == position

    /** Pins the position; tapping the already-pinned ayah unpins it. */
    fun togglePinned(context: Context, position: Position) {
        val editor = prefs(context).edit()
        if (getPinned(context) == position) editor.remove(KEY_PIN) else editor.putString(KEY_PIN, encode(position))
        editor.apply()
        version++
    }

    fun getBookmarks(context: Context): List<Position> =
        (prefs(context).getString(KEY_BOOKMARKS, "") ?: "")
            .split(",")
            .mapNotNull { decode(it) }

    fun isBookmarked(context: Context, position: Position): Boolean = position in getBookmarks(context)

    fun toggleBookmark(context: Context, position: Position) {
        val current = getBookmarks(context).toMutableList()
        if (!current.remove(position)) current.add(0, position)
        prefs(context).edit().putString(KEY_BOOKMARKS, current.joinToString(",") { encode(it) }).apply()
        version++
    }
}
