package com.example.data.download

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

/** An error with a message that is safe to show to the user as-is. */
open class DownloadException(message: String) : Exception(message)

/** Instagram wants the user to confirm their identity first; falling back to another method won't help. */
class VerificationRequiredException(message: String) : DownloadException(message)

/** The account was found but really has nothing to show. */
class NoStoriesException(message: String) : DownloadException(message)

data class ResolvedReel(
    val shortcode: String,
    val videoUrl: String,
    val title: String?,
    val username: String? = null,
    /** Set for a photo post: every picture (a carousel has several). Then [videoUrl] is the first picture. */
    val photoUrls: List<String> = emptyList()
) {
    val isPhoto: Boolean get() = photoUrls.isNotEmpty()
    val kindLabel: String get() = if (isPhoto) "Instagram photo" else "Instagram reel"
}

/**
 * Downloads PUBLIC Instagram reels into the phone's Movies/OffScroll folder.
 *
 * Instagram has no official download API, so this reads the same public page a browser or a
 * link-preview bot sees. That means it can only work for public reels and may need updating
 * if Instagram changes its pages. It never asks for, stores or uses anyone's login.
 */
class InstagramDownloader(private val context: Context) {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    /** Same browser identity for the sign-in page and for API calls, so Instagram sees one consistent client. */
    val webUserAgent: String = try {
        android.webkit.WebSettings.getDefaultUserAgent(context)
            .replace("; wv", "")      // "wv" marks an embedded WebView
            .replace(" Version/4.0", "") // so does the old "Version/4.0" token; real Chrome has neither
    } catch (e: Exception) {
        DESKTOP_UA
    }

    private val webFetcher = IgWebFetcher(context, webUserAgent)
    private val pageCapture = IgPageCapture(context, webUserAgent)

    val stories = InstagramStoryService(client, webUserAgent, webFetcher, pageCapture)

    /**
     * Turns a repost preview (just a picture) into the real thing: asks Instagram for the full post, and if the
     * video address still isn't there, falls back to the reel resolver that the Reels tab already uses.
     */
    suspend fun resolveRepost(item: InstagramParser.StoryItem): InstagramParser.StoryItem {
        var merged = item
        stories.mediaInfo(item.id)?.let { merged = InstagramParser.mergeResolved(merged, it) }
        val code = merged.code
        if (merged.needsResolve && code != null) {
            try {
                val reel = resolve("https://www.instagram.com/reel/$code/")
                merged = merged.copy(mediaUrl = reel.videoUrl, isVideo = true, needsResolve = false, caption = merged.caption ?: reel.title)
            } catch (e: DownloadException) {
            com.example.data.Diagnostics.log("ignored", "InstagramDownloader.kt:73 leave it unresolved: the UI says so")
        }
        }
        return merged
    }

    /** Frees the hidden browser engine. */
    fun release() = webFetcher.release()

    /** Turns a pasted link into a direct video URL. */
    suspend fun resolve(inputUrl: String): ResolvedReel = withContext(Dispatchers.IO) {
        try {
            var url = inputUrl.trim()
            if (InstagramParser.isShareLink(url)) url = finalUrlAfterRedirects(url)

            val code = InstagramParser.findShortcode(url)
                ?: throw DownloadException("That doesn't look like an Instagram reel or post link.")

            val attempts = listOf(
                "https://www.instagram.com/reel/$code/embed/captioned/" to DESKTOP_UA,
                "https://www.instagram.com/p/$code/embed/" to DESKTOP_UA,
                "https://www.instagram.com/reel/$code/" to CRAWLER_UA
            )
            var sawLoginWall = false
            var photos: List<String> = emptyList()
            var photoPage: String? = null
            for ((pageUrl, userAgent) in attempts) {
                coroutineContext.ensureActive()
                val html = fetchText(pageUrl, userAgent) ?: continue
                InstagramParser.extractVideoUrl(html)?.let { video ->
                    return@withContext ResolvedReel(code, video, InstagramParser.extractTitle(html), InstagramParser.extractUsername(html))
                }
                if (photos.isEmpty() && !InstagramParser.looksLikeLoginWall(html)) {
                    val found = InstagramParser.extractImageUrls(html)
                    if (found.isNotEmpty()) { photos = found; photoPage = html }
                }
                if (InstagramParser.looksLikeLoginWall(html)) sawLoginWall = true
            }
            if (photos.isNotEmpty()) {
                val page = photoPage.orEmpty()
                return@withContext ResolvedReel(
                    code, photos.first(), InstagramParser.extractTitle(page), InstagramParser.extractUsername(page), photos
                )
            }
            // The public pages gave nothing (photo posts usually need a login): use the signed-in session.
            if (InstagramStoryService.isSignedIn()) {
                val media = InstagramParser.mediaIdFromShortcode(code)?.let { stories.postMedia(it) }
                if (media != null) {
                    if (media.photoUrls.isNotEmpty()) {
                        return@withContext ResolvedReel(code, media.photoUrls.first(), media.caption, media.username, media.photoUrls)
                    }
                    media.videoUrl?.let { return@withContext ResolvedReel(code, it, media.caption, media.username) }
                }
            }
            throw DownloadException(
                if (sawLoginWall && !InstagramStoryService.isSignedIn()) {
                    "Instagram asked for a login. Sign in to Instagram in the app to download posts and photos."
                } else if (sawLoginWall) {
                    "Instagram wouldn't give this post even with your account. It may be private or removed."
                } else {
                    "Couldn't find a video at this link. It may be private, removed, or Instagram blocked the request."
                }
            )
        } catch (e: IOException) {
            throw DownloadException("Couldn't reach Instagram. Check your internet connection and try again.")
        }
    }

    /**
     * Streams the video into Movies/OffScroll. [onProgress] gets 0..1, or -1 when the size is unknown.
     * Returns the Uri of the saved file.
     */
    suspend fun download(reel: ResolvedReel, onProgress: (Float) -> Unit): Uri {
        if (!reel.isPhoto) return downloadMedia(reel.videoUrl, reel.username ?: "instagram", isVideo = true, onProgress = onProgress)
        // Photo post: save every picture; the Uri of the first one is what the screen opens.
        val total = reel.photoUrls.size
        var first: Uri? = null
        reel.photoUrls.forEachIndexed { index, url ->
            val saved = downloadMedia(url, reel.username ?: "instagram", isVideo = false) { p ->
                onProgress(if (p < 0f) -1f else (index + p) / total)
            }
            if (first == null) first = saved
        }
        return first!!
    }

    /** Saves any video or photo URL into Movies/OffScroll or Pictures/OffScroll. Used by reels and stories. */
    suspend fun downloadMedia(
        url: String,
        baseName: String,
        isVideo: Boolean,
        onProgress: (Float) -> Unit
    ): Uri = withContext(Dispatchers.IO) {
        // Captured here because the writer lambda below is not a suspend lambda
        val ctx = coroutineContext
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", DESKTOP_UA)
            .header("Referer", "https://www.instagram.com/")
            .build()
        val call = client.newCall(request)
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    throw DownloadException("Instagram didn't allow that save (code ${response.code}). Try again in a moment.")
                }
                val body = response.body ?: throw DownloadException("Instagram didn't send anything back. Try again in a moment.")
                val type = body.contentType()?.toString().orEmpty()
                if (type.startsWith("text/") || type.contains("json")) {
                    throw DownloadException("Instagram didn't return a file. The link may have expired.")
                }
                val total = body.contentLength()
                val stamp = java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", java.util.Locale.US).format(java.util.Date())
                val owner = baseName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "instagram" }
                val name = "${owner}_${stamp}.${if (isVideo) "mp4" else "jpg"}"
                saveStream(name, isVideo) { out ->
                    val buffer = ByteArray(64 * 1024)
                    var copied = 0L
                    var lastReported = -1
                    body.byteStream().use { input ->
                        while (true) {
                            ctx.ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            out.write(buffer, 0, read)
                            copied += read
                            if (total > 0) {
                                val percent = (copied * 100 / total).toInt()
                                if (percent != lastReported) {
                                    lastReported = percent
                                    onProgress(percent / 100f)
                                }
                            } else if (lastReported != -1) {
                                lastReported = -1
                                onProgress(-1f)
                            }
                        }
                    }
                    if (copied == 0L) throw DownloadException("Instagram sent an empty file. Try again in a moment.")
                }
            }
        } catch (e: IOException) {
            throw DownloadException("The save was interrupted. Check your connection and try again.")
        } finally {
            call.cancel()
        }
    }

    // --------------------------------------------------------------------------------------

    private fun finalUrlAfterRedirects(url: String): String {
        val request = Request.Builder().url(url).header("User-Agent", DESKTOP_UA).build()
        client.newCall(request).execute().use { return it.request.url.toString() }
    }

    private fun fetchText(url: String, userAgent: String): String? {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("Accept", "text/html,application/xhtml+xml")
            .build()
        return client.newCall(request).execute().use { response ->
            if (response.isSuccessful) response.body?.string() else null
        }
    }

    /** Writes via MediaStore on Android 10+, so no storage permission is needed. */
    private fun saveStream(fileName: String, isVideo: Boolean, writer: (java.io.OutputStream) -> Unit): Uri {
        val mime = if (isVideo) "video/mp4" else "image/jpeg"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val collection = if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            val folder = (if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES) + "/OffScroll"
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, folder)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = resolver.insert(collection, values)
                ?: throw DownloadException("Couldn't create the file on your phone. Check free space, then try again.")
            try {
                resolver.openOutputStream(uri)?.use { writer(it) }
                    ?: throw DownloadException("Couldn't save to your phone's storage. Check free space, then try again.")
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                return uri
            } catch (e: Throwable) {
                resolver.delete(uri, null, null) // never leave a half-written file behind
                throw e
            }
        } else {
            val type = if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
            val dir = File(context.getExternalFilesDir(type), "OffScroll").apply { mkdirs() }
            var file = File(dir, fileName)
            var copy = 1
            while (file.exists()) {
                file = File(dir, fileName.substringBeforeLast('.') + "_${copy++}." + fileName.substringAfterLast('.'))
            }
            try {
                file.outputStream().use { writer(it) }
            } catch (e: Throwable) {
                file.delete()
                throw e
            }
            MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf(mime), null)
            return Uri.fromFile(file)
        }
    }

    private companion object {
        const val DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/124.0.0.0 Safari/537.36"
        const val CRAWLER_UA = "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)"
    }
}
