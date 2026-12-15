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

    private fun save(list: List<CleanupMark>) {
        prefs.edit().putString(KEY, encodeMarks(list)).apply()
    }

    private companion object {
        const val KEY = "marks"
    }
}
