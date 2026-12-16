package com.example.data.cleanup

import android.content.Context
import com.example.ui.model.CleanupMark
import com.example.ui.model.decodeMarks
import com.example.ui.model.encodeMarks

/** The files waiting for their 12 hours to pass. Kept in SharedPreferences so they survive the app being closed. */
class CleanupStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("cleanup_marks", Context.MODE_PRIVATE)

    @Synchronized
    fun marks(): List<CleanupMark> = decodeMarks(prefs.getString(KEY, "").orEmpty())

    @Synchronized
    fun add(mark: CleanupMark) = save(marks().filter { it.uri != mark.uri } + mark)

    @Synchronized
    fun cancel(uri: String) = save(marks().filter { it.uri != uri })

    @Synchronized
    fun cancelAll() = save(emptyList())

    @Synchronized
    fun remove(uris: Set<String>) = save(marks().filter { it.uri !in uris })

    /** Where the person stopped (the date of the file on screen) for one scope: "all" or "f:<folder>". */
    @Synchronized
    fun resumeDate(scopeKey: String): Long = prefs.getLong("resume:$scopeKey", 0L)

    @Synchronized
    fun setResumeDate(scopeKey: String, dateAddedSec: Long) {
        prefs.edit().putLong("resume:$scopeKey", dateAddedSec).apply()
    }

    // commit(), not apply(): the marks are written to storage before the call returns, so closing the app
    // right after a swipe can never lose them
    private fun save(list: List<CleanupMark>) {
        prefs.edit().putString(KEY, encodeMarks(list)).commit()
    }

    private companion object {
        const val KEY = "marks"
    }
}
