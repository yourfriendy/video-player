package com.example.data.cleanup

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.ui.model.nextDueAtMs
import java.util.concurrent.TimeUnit

/** Wakes up when the oldest mark's 12 hours are over, deletes what is due, then sets itself for the next one. */
class CleanupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        try {
            runNow(applicationContext)
        } finally {
            CleanupScheduler.scheduleNext(applicationContext)
        }
        return Result.success()
    }

    companion object {
        /** Deletes everything that is due right now. Also called when the Cleanup screen opens. */
        suspend fun runNow(context: Context, nowMs: Long = System.currentTimeMillis()): Int {
            val store = CleanupStore(context)
            val gone = CleanupRepository(context).deleteDue(store.marks(), nowMs)
            if (gone.isNotEmpty()) store.remove(gone)
            return gone.size
        }
    }
}

object CleanupScheduler {
    private const val WORK_NAME = "cleanup_due"

    /** Sets one wake-up for the earliest waiting mark. Call after every mark and after every cancel. */
    fun scheduleNext(context: Context, nowMs: Long = System.currentTimeMillis()) {
        val wm = WorkManager.getInstance(context.applicationContext)
        val next = nextDueAtMs(CleanupStore(context).marks())
        if (next == null) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        val delay = (next - nowMs).coerceAtLeast(0L)
        wm.enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<CleanupWorker>().setInitialDelay(delay, TimeUnit.MILLISECONDS).build()
        )
    }
}
