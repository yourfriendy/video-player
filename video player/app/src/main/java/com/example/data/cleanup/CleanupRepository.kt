package com.example.data.cleanup

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import com.example.ui.model.CleanupMark
import com.example.ui.model.CleanupMedia
import com.example.ui.model.dueMarks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Lists every photo and video on the phone and deletes the ones whose 12 hours are up. */
class CleanupRepository(context: Context) {
    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver

    /** "All files access" is what lets the app delete in the background without asking each time. */
    fun hasAllFilesAccess(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            appContext.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }

    /** The system page where the person turns "All files access" on for this app. */
    fun allFilesAccessIntent(): Intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${appContext.packageName}"))
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${appContext.packageName}"))
        }

    suspend fun loadAll(): List<CleanupMedia> = withContext(Dispatchers.IO) {
        query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, isVideo = false) +
            query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, isVideo = true)
    }

    private fun query(base: Uri, isVideo: Boolean): List<CleanupMedia> {
        val out = ArrayList<CleanupMedia>()
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.BUCKET_DISPLAY_NAME,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.SIZE
        )
        try {
            resolver.query(base, projection, null, null, null)?.use { c ->
                val id = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                val name = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                val bucket = c.getColumnIndexOrThrow(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME)
                val added = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
                val size = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                while (c.moveToNext()) {
                    out += CleanupMedia(
                        uri = ContentUris.withAppendedId(base, c.getLong(id)).toString(),
                        name = c.getString(name) ?: "Unnamed",
                        folder = c.getString(bucket) ?: "Other",
                        isVideo = isVideo,
                        dateAddedSec = c.getLong(added),
                        sizeBytes = c.getLong(size)
                    )
                }
            }
        } catch (_: SecurityException) {
            // No read permission yet: show an empty list instead of crashing
        }
        return out
    }

    /**
     * Deletes the marks whose time is up. Returns the uris that are gone (deleted, or already missing) so the
     * caller can forget them. Nothing is deleted without All files access; the marks just stay waiting.
     */
    suspend fun deleteDue(marks: List<CleanupMark>, nowMs: Long): Set<String> = withContext(Dispatchers.IO) {
        if (!hasAllFilesAccess()) return@withContext emptySet()
        val gone = HashSet<String>()
        for (mark in dueMarks(marks, nowMs)) {
            try {
                val rows = resolver.delete(Uri.parse(mark.uri), null, null)
                // 0 rows: the file is already gone (deleted elsewhere), so the mark has nothing left to do
                if (rows >= 0) gone += mark.uri
            } catch (_: Exception) {
                // Keep the mark: the next run tries again
            }
        }
        gone
    }
}
