package com.example.ui.model

/** Marked files wait this long before they are deleted. Until then the person can cancel. */
const val CLEANUP_HOLD_MS = 12L * 60 * 60 * 1000

/** One photo or video on the phone that can be reviewed in Cleanup. Plain data so the rules can be unit tested. */
data class CleanupMedia(
    val uri: String,
    val name: String,
    val folder: String,
    val isVideo: Boolean,
    val dateAddedSec: Long,
    val sizeBytes: Long
)

/** A file the person swiped away. It is deleted at [dueAtMs] unless they cancel first. */
data class CleanupMark(
    val uri: String,
    val name: String,
    val isVideo: Boolean,
    val markedAtMs: Long,
    val sizeBytes: Long = 0L
) {
    val dueAtMs: Long get() = markedAtMs + CLEANUP_HOLD_MS
    fun isDue(nowMs: Long) = nowMs >= dueAtMs
    fun remainingMs(nowMs: Long) = (dueAtMs - nowMs).coerceAtLeast(0L)
}

/** What Cleanup is reviewing: everything, or one folder. */
sealed class CleanupScope {
    object All : CleanupScope()
    data class Folder(val name: String) : CleanupScope()
}

/** Files in this scope that are not already marked, oldest first (the likeliest to be unused). */
fun cleanupQueue(all: List<CleanupMedia>, scope: CleanupScope, marked: Set<String>): List<CleanupMedia> =
    all.asSequence()
        .filter { it.uri !in marked }
        .filter { scope is CleanupScope.All || (scope is CleanupScope.Folder && it.folder == scope.name) }
        .sortedWith(compareBy<CleanupMedia>({ it.dateAddedSec }, { it.uri }))
        .toList()

/** Folder names with how many unmarked files each holds, biggest first. */
fun cleanupFolders(all: List<CleanupMedia>, marked: Set<String>): List<Pair<String, Int>> =
    all.filter { it.uri !in marked }
        .groupingBy { it.folder }.eachCount()
        .toList()
        .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first.lowercase() })

/** One folder as a card in the folder picker: its name, how many files are left, and a cover picture. */
data class CleanupFolderCard(val name: String, val count: Int, val videos: Int, val coverUri: String, val coverIsVideo: Boolean)

/** Folder cards, biggest first. The cover is the newest file in the folder. */
fun cleanupFolderCards(all: List<CleanupMedia>, marked: Set<String>): List<CleanupFolderCard> =
    all.filter { it.uri !in marked }
        .groupBy { it.folder }
        .map { (name, files) ->
            val cover = files.maxByOrNull { it.dateAddedSec }!!
            CleanupFolderCard(name, files.size, files.count { it.isVideo }, cover.uri, cover.isVideo)
        }
        .sortedWith(compareByDescending<CleanupFolderCard> { it.count }.thenBy { it.name.lowercase() })

/** How the "waiting to be deleted" list is ordered. */
enum class MarkSort(val label: String) {
    Newest("Newest"), Oldest("Oldest"), Biggest("Biggest"), Smallest("Smallest")
}

/** Newest/Oldest is by when the file was swiped away; Biggest/Smallest is by file size. */
fun sortMarks(marks: List<CleanupMark>, sort: MarkSort): List<CleanupMark> = when (sort) {
    MarkSort.Newest -> marks.sortedByDescending { it.markedAtMs }
    MarkSort.Oldest -> marks.sortedBy { it.markedAtMs }
    MarkSort.Biggest -> marks.sortedWith(compareByDescending<CleanupMark> { it.sizeBytes }.thenByDescending { it.markedAtMs })
    MarkSort.Smallest -> marks.sortedWith(compareBy<CleanupMark> { it.sizeBytes }.thenByDescending { it.markedAtMs })
}

/**
 * Where to start when Cleanup opens again. The queue is ordered by date added, then by uri, so the order is the same
 * every time. Start at the file you stopped on, or at the first one after it if that file is gone or already marked.
 * Everything before it was already looked at.
 */
fun resumeIndex(queue: List<CleanupMedia>, resumeDateSec: Long, resumeUri: String): Int {
    if (queue.isEmpty() || (resumeDateSec <= 0L && resumeUri.isEmpty())) return 0
    val i = queue.indexOfFirst { m ->
        m.dateAddedSec > resumeDateSec || (m.dateAddedSec == resumeDateSec && m.uri >= resumeUri)
    }
    return if (i >= 0) i else queue.lastIndex
}

fun dueMarks(marks: List<CleanupMark>, nowMs: Long): List<CleanupMark> = marks.filter { it.isDue(nowMs) }

/** When the next mark is due, or null if nothing is waiting. */
fun nextDueAtMs(marks: List<CleanupMark>): Long? = marks.minOfOrNull { it.dueAtMs }

/** "11h 42m", "35m", "less than 1m". */
fun formatRemaining(ms: Long): String {
    val minutes = (ms.coerceAtLeast(0L) + 59_999L) / 60_000L
    return when {
        minutes <= 0L -> "less than 1m"
        minutes < 60L -> "${minutes}m"
        else -> "${minutes / 60}h ${minutes % 60}m"
    }
}

/** Plain-text form for storage (one mark per line, tab separated), so it needs no JSON and is easy to test. */
fun encodeMarks(marks: List<CleanupMark>): String =
    marks.joinToString("\n") { m ->
        listOf(m.uri, m.name.replace('\t', ' ').replace('\n', ' '), if (m.isVideo) "1" else "0", m.markedAtMs.toString(), m.sizeBytes.toString())
            .joinToString("\t")
    }

fun decodeMarks(text: String): List<CleanupMark> =
    text.lineSequence().mapNotNull { line ->
        val p = line.split('\t')
        val at = p.getOrNull(3)?.toLongOrNull()
        // 4 fields = saved by the first version (no size), 5 fields = with size
        if (p.size >= 4 && p[0].isNotBlank() && at != null) CleanupMark(p[0], p[1], p[2] == "1", at, p.getOrNull(4)?.toLongOrNull() ?: 0L) else null
    }.toList()
