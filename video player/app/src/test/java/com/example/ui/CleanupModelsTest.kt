package com.example.ui

import com.example.ui.model.CLEANUP_HOLD_MS
import com.example.ui.model.CleanupMark
import com.example.ui.model.CleanupMedia
import com.example.ui.model.MarkSort
import com.example.ui.model.resumeIndex
import com.example.ui.model.sortMarks
import com.example.ui.model.CleanupScope
import com.example.ui.model.cleanupFolderCards
import com.example.ui.model.cleanupFolders
import com.example.ui.model.cleanupQueue
import com.example.ui.model.decodeMarks
import com.example.ui.model.dueMarks
import com.example.ui.model.encodeMarks
import com.example.ui.model.formatRemaining
import com.example.ui.model.nextDueAtMs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CleanupModelsTest {
    private fun media(uri: String, folder: String, added: Long) = CleanupMedia(uri, "$uri.jpg", folder, false, added, 10)

    @Test
    fun holdIsTwelveHours() {
        assertEquals(43_200_000L, CLEANUP_HOLD_MS)
    }

    @Test
    fun markIsNotDueBeforeTwelveHoursAndIsDueAfter() {
        val m = CleanupMark("u", "n", false, markedAtMs = 1_000)
        assertFalse(m.isDue(1_000 + CLEANUP_HOLD_MS - 1))
        assertTrue(m.isDue(1_000 + CLEANUP_HOLD_MS))
        assertEquals(CLEANUP_HOLD_MS, m.remainingMs(1_000))
        assertEquals(0L, m.remainingMs(1_000 + CLEANUP_HOLD_MS + 5))
    }

    @Test
    fun onlyDueMarksAreReturnedAndCancelledOnesNeverAre() {
        val a = CleanupMark("a", "a", false, 0)
        val b = CleanupMark("b", "b", true, 10_000_000)
        assertEquals(listOf(a), dueMarks(listOf(a, b), CLEANUP_HOLD_MS))
        // a cancelled mark is simply removed from the list, so it can never come back as due
        assertEquals(emptyList<CleanupMark>(), dueMarks(listOf(a).filter { it.uri != "a" }, CLEANUP_HOLD_MS * 2))
        assertEquals(a.dueAtMs, nextDueAtMs(listOf(b, a)))
        assertNull(nextDueAtMs(emptyList()))
    }

    @Test
    fun queueFiltersByFolderSkipsMarkedAndIsOldestFirst() {
        val all = listOf(media("1", "Camera", 30), media("2", "WhatsApp", 10), media("3", "Camera", 20))
        assertEquals(listOf("2", "3", "1"), cleanupQueue(all, CleanupScope.All, emptySet()).map { it.uri })
        assertEquals(listOf("3", "1"), cleanupQueue(all, CleanupScope.Folder("Camera"), emptySet()).map { it.uri })
        assertEquals(listOf("2", "1"), cleanupQueue(all, CleanupScope.All, setOf("3")).map { it.uri })
    }

    @Test
    fun foldersAreCountedBiggestFirst() {
        val all = listOf(media("1", "A", 1), media("2", "B", 2), media("3", "B", 3))
        assertEquals(listOf("B" to 2, "A" to 1), cleanupFolders(all, emptySet()))
        assertEquals(listOf("A" to 1, "B" to 1), cleanupFolders(all, setOf("3")))
    }

    @Test
    fun remainingTimeReadsNaturally() {
        assertEquals("12h 0m", formatRemaining(CLEANUP_HOLD_MS))
        assertEquals("11h 42m", formatRemaining(CLEANUP_HOLD_MS - 18 * 60_000L))
        assertEquals("35m", formatRemaining(35 * 60_000L))
        assertEquals("less than 1m", formatRemaining(0))
    }

    @Test
    fun marksSurviveSavingAndLoading() {
        val marks = listOf(
            CleanupMark("content://media/external/images/media/5", "IMG\t1\n.jpg", false, 123),
            CleanupMark("content://media/external/video/media/9", "clip.mp4", true, 456)
        )
        val back = decodeMarks(encodeMarks(marks))
        assertEquals(2, back.size)
        assertEquals("IMG 1 .jpg", back[0].name)
        assertTrue(back[1].isVideo)
        assertEquals(456L, back[1].markedAtMs)
        assertEquals(emptyList<CleanupMark>(), decodeMarks(""))
        assertEquals(emptyList<CleanupMark>(), decodeMarks("garbage line"))
    }

    @Test
    fun folderCardsUseTheNewestFileAsCoverAndCountVideos() {
        val all = listOf(
            media("1", "A", 5),
            media("2", "A", 9),
            CleanupMedia("3", "3.mp4", "B", true, 1, 10)
        )
        val cards = cleanupFolderCards(all, emptySet())
        assertEquals(listOf("A", "B"), cards.map { it.name })
        assertEquals("2", cards[0].coverUri)
        assertEquals(1, cards[1].videos)
        assertTrue(cards[1].coverIsVideo)
        // a marked file no longer counts and can no longer be the cover
        assertEquals("1", cleanupFolderCards(all, setOf("2"))[0].coverUri)
    }

    @Test
    fun waitingListSortsNewOldBigAndSmall() {
        val a = CleanupMark("a", "a", false, markedAtMs = 100, sizeBytes = 50)
        val b = CleanupMark("b", "b", false, markedAtMs = 300, sizeBytes = 10)
        val c = CleanupMark("c", "c", true, markedAtMs = 200, sizeBytes = 900)
        val all = listOf(a, b, c)
        assertEquals(listOf("b", "c", "a"), sortMarks(all, MarkSort.Newest).map { it.uri })
        assertEquals(listOf("a", "c", "b"), sortMarks(all, MarkSort.Oldest).map { it.uri })
        assertEquals(listOf("c", "a", "b"), sortMarks(all, MarkSort.Biggest).map { it.uri })
        assertEquals(listOf("b", "a", "c"), sortMarks(all, MarkSort.Smallest).map { it.uri })
    }

    @Test
    fun marksKeepTheirSizeAndOldSavesStillLoad() {
        val back = decodeMarks(encodeMarks(listOf(CleanupMark("u", "n", false, 5, 1234))))
        assertEquals(1234L, back[0].sizeBytes)
        // saved by the first version: four fields, no size
        val old = decodeMarks("content://x/1\tIMG.jpg\t0\t777")
        assertEquals(1, old.size)
        assertEquals(0L, old[0].sizeBytes)
        assertEquals(777L, old[0].markedAtMs)
    }

    @Test
    fun reopeningResumesWhereYouStopped() {
        val q = listOf(media("1", "A", 10), media("2", "A", 20), media("3", "A", 30))
        assertEquals(0, resumeIndex(q, 0, ""))
        assertEquals(1, resumeIndex(q, 20, "2"))
        // the file you stopped on was deleted or marked: start at the next one
        assertEquals(2, resumeIndex(q, 25, "x"))
        assertEquals(2, resumeIndex(q.filter { it.uri != "2" }, 20, "2") + 1)
        // everything is older than where you stopped: show the last one, not the first
        assertEquals(2, resumeIndex(q, 99, "9"))
        assertEquals(0, resumeIndex(emptyList(), 50, "1"))
    }

    @Test
    fun resumeIsExactEvenWhenHundredsOfFilesShareOneDate() {
        // photos restored or imported together all get the same added date to the second
        val q = cleanupQueue((1..300).map { media("u%03d".format(it), "A", 500) }, CleanupScope.All, emptySet())
        assertEquals("u001", q.first().uri)
        assertEquals(149, resumeIndex(q, 500, "u150"))
        // and the order is the same every time, whatever order the phone lists them in
        val shuffled = cleanupQueue((1..300).map { media("u%03d".format(it), "A", 500) }.reversed(), CleanupScope.All, emptySet())
        assertEquals(q.map { it.uri }, shuffled.map { it.uri })
    }
}
