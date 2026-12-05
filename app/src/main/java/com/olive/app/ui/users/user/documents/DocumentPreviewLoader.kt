package com.olive.app.ui.users.user.documents

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.pdf.PdfRenderer
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.LruCache
import androidx.compose.runtime.mutableStateMapOf
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withTranslation
import androidx.exifinterface.media.ExifInterface
import com.olive.app.R
import com.olive.app.data.account.AccountIdentity
import com.olive.app.data.media.MediaKind
import com.olive.app.data.media.MediaPreparationMemoryException
import com.olive.app.data.media.MediaUploadRecipient
import com.olive.app.data.media.OcrReview
import com.olive.app.data.media.pickerMediaKind
import com.olive.app.data.safety.DocumentOcrMetadata
import com.olive.app.data.safety.SafetyDocument
import com.olive.app.security.KeyManager
import com.olive.app.security.MediaCipher
import com.olive.app.security.UnlockedAccountKeyset
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.ZipFile
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

private const val PREVIEW_MAX_DIMENSION = 360
private const val PREVIEW_CACHE_CAPACITY = 48

internal data class OpenedMedia(val document: SafetyDocument, val file: File)

internal data class MediaTransferUiState(
    val state: com.olive.app.data.media.MediaTransferState = com.olive.app.data.media.MediaTransferState.Idle,
    val uploads: List<com.olive.app.data.media.MediaUploadPresentation> = emptyList(),
    val offlineCopies: Map<String, com.olive.app.data.media.OfflineMediaAvailability> = emptyMap(),
    val recentCachingEnabled: Boolean = false,
)

internal data class DocumentPreview(
    val bitmap: Bitmap?,
    val mediaKind: MediaKind,
    val ready: Boolean = true,
)

/**
 * Applies a multi-pass separable box blur directly on [source] so low-detail content previews
 * remain recognizable while obscured across all supported Android API levels (API 28+).
 *
 * @param source Compact preview bitmap to blur.
 * @param radius Half-kernel width in pixels; larger values increase blur strength.
 * @return A new blurred ARGB_8888 [Bitmap] matching the dimensions of [source].
 */
internal fun blurBitmap(source: Bitmap, radius: Int): Bitmap {
    val width = source.width
    val height = source.height
    if (width <= 1 || height <= 1 || radius <= 0) {
        return source.copy(Bitmap.Config.ARGB_8888, false)
    }
    val pixels = IntArray(width * height)
    source.getPixels(pixels, 0, width, 0, 0, width, height)
    val temp = IntArray(width * height)
    val clampedRadius = radius.coerceAtMost(max(width, height))
    repeat(3) {
        boxBlurHorizontal(pixels, temp, width, height, clampedRadius)
        boxBlurVertical(temp, pixels, width, height, clampedRadius)
    }
    return createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, width, 0, 0, width, height)
    }
}

/**
 * Runs a single horizontal sliding-window box blur pass from [src] into [dst].
 *
 * @param src Source ARGB pixel buffer.
 * @param dst Destination ARGB pixel buffer receiving horizontally blurred rows.
 * @param width Image width in pixels.
 * @param height Image height in pixels.
 * @param radius Horizontal blur radius in pixels.
 */
private fun boxBlurHorizontal(
    src: IntArray,
    dst: IntArray,
    width: Int,
    height: Int,
    radius: Int,
) {
    val window = radius * 2 + 1
    for (y in 0 until height) {
        val rowOffset = y * width
        var sumA = 0
        var sumR = 0
        var sumG = 0
        var sumB = 0
        for (i in -radius..radius) {
            val px = src[rowOffset + i.coerceIn(0, width - 1)]
            sumA += (px ushr 24) and 0xFF
            sumR += (px ushr 16) and 0xFF
            sumG += (px ushr 8) and 0xFF
            sumB += px and 0xFF
        }
        for (x in 0 until width) {
            dst[rowOffset + x] =
                ((sumA / window) shl 24) or
                    ((sumR / window) shl 16) or
                    ((sumG / window) shl 8) or
                    (sumB / window)
            val removeIdx = (x - radius).coerceIn(0, width - 1)
            val addIdx = (x + radius + 1).coerceIn(0, width - 1)
            val oldPx = src[rowOffset + removeIdx]
            val newPx = src[rowOffset + addIdx]
            sumA += ((newPx ushr 24) and 0xFF) - ((oldPx ushr 24) and 0xFF)
            sumR += ((newPx ushr 16) and 0xFF) - ((oldPx ushr 16) and 0xFF)
            sumG += ((newPx ushr 8) and 0xFF) - ((oldPx ushr 8) and 0xFF)
            sumB += (newPx and 0xFF) - (oldPx and 0xFF)
        }
    }
}

/**
 * Runs a single vertical sliding-window box blur pass from [src] into [dst].
 *
 * @param src Source ARGB pixel buffer.
 * @param dst Destination ARGB pixel buffer receiving vertically blurred columns.
 * @param width Image width in pixels.
 * @param height Image height in pixels.
 * @param radius Vertical blur radius in pixels.
 */
private fun boxBlurVertical(
    src: IntArray,
    dst: IntArray,
    width: Int,
    height: Int,
    radius: Int,
) {
    val window = radius * 2 + 1
    for (x in 0 until width) {
        var sumA = 0
        var sumR = 0
        var sumG = 0
        var sumB = 0
        for (i in -radius..radius) {
            val px = src[i.coerceIn(0, height - 1) * width + x]
            sumA += (px ushr 24) and 0xFF
            sumR += (px ushr 16) and 0xFF
            sumG += (px ushr 8) and 0xFF
            sumB += px and 0xFF
        }
        for (y in 0 until height) {
            dst[y * width + x] =
                ((sumA / window) shl 24) or
                    ((sumR / window) shl 16) or
                    ((sumG / window) shl 8) or
                    (sumB / window)
            val removeIdx = (y - radius).coerceIn(0, height - 1) * width + x
            val addIdx = (y + radius + 1).coerceIn(0, height - 1) * width + x
            val oldPx = src[removeIdx]
            val newPx = src[addIdx]
            sumA += ((newPx ushr 24) and 0xFF) - ((oldPx ushr 24) and 0xFF)
            sumR += ((newPx ushr 16) and 0xFF) - ((oldPx ushr 16) and 0xFF)
            sumG += ((newPx ushr 8) and 0xFF) - ((oldPx ushr 8) and 0xFF)
            sumB += (newPx and 0xFF) - (oldPx and 0xFF)
        }
    }
}

/**
 * Generates a compact, 50%-blurred live preview for an image, video frame, PDF page, or text/DOCX document.
 *
 * @param file Decrypted temporary source file.
 * @param mimeType Document MIME type.
 * @param name Document filename used for extension fallbacks.
 * @return A [DocumentPreview] containing a blurred bitmap when renderable, or `bitmap = null` otherwise.
 */
internal fun renderBlurredDocumentPreview(
    file: File,
    mimeType: String,
    name: String,
): DocumentPreview {
    val cleanMime = mimeType.substringBefore(';').trim().lowercase()
    val kind = pickerMediaKind(cleanMime)
    if (kind == MediaKind.AUDIO || !file.isFile || file.length() <= 0L) {
        return DocumentPreview(bitmap = null, mediaKind = kind)
    }
    val bitmap = when {
        cleanMime.startsWith("image/") -> decodeBlurredImagePreview(file)
        cleanMime.startsWith("video/") -> decodeBlurredVideoPreview(file)
        cleanMime == "application/pdf" || name.endsWith(".pdf", true) || file.extension.equals("pdf", true) ->
            renderBlurredPdfPreview(file)
        cleanMime == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" ||
            name.endsWith(".docx", true) || file.extension.equals("docx", true) ->
            renderBlurredTextPreview(extractDocxPreviewText(file))
        cleanMime.startsWith("text/") || name.endsWith(".txt", true) || file.extension.equals("txt", true) ->
            renderBlurredTextPreview(runCatching { file.readText().take(480) }.getOrDefault(""))
        else -> null
    }
    return DocumentPreview(bitmap = bitmap, mediaKind = kind)
}

/**
 * Decodes, EXIF-orients, downscales, and blurs a plaintext temporary image [file] for thumbnail preview.
 *
 * @param file Temporary decrypted image file.
 * @return Blurred preview [Bitmap], or `null` if decoding fails.
 */
private fun decodeBlurredImagePreview(file: File): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (max(bounds.outWidth / sample, bounds.outHeight / sample) > PREVIEW_MAX_DIMENSION * 2) {
        sample *= 2
    }
    val decoded = BitmapFactory.decodeFile(
        file.absolutePath,
        BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        },
    ) ?: return null
    val oriented = applyExifOrientation(file, decoded)
    val scaled = scaleBitmapDown(oriented, PREVIEW_MAX_DIMENSION)
    if (scaled !== oriented) oriented.recycle()
    return blurBitmap(scaled, radius = 6).also { blurred ->
        if (blurred !== scaled) scaled.recycle()
    }
}

/**
 * Extracts a keyframe from a plaintext temporary video [file], downscales it, and applies box blur.
 *
 * @param file Temporary decrypted video file.
 * @return Blurred video frame [Bitmap], or `null` if extraction fails.
 */
private fun decodeBlurredVideoPreview(file: File): Bitmap? {
    val retriever = MediaMetadataRetriever()
    val frame = try {
        retriever.setDataSource(file.absolutePath)
        runCatching {
            retriever.getScaledFrameAtTime(
                0L,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                PREVIEW_MAX_DIMENSION,
                PREVIEW_MAX_DIMENSION,
            )
        }.getOrNull() ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: retriever.getFrameAtTime(0L)
    } catch (_: Exception) {
        null
    } finally {
        runCatching { retriever.release() }
    } ?: return null
    val scaled = scaleBitmapDown(frame, PREVIEW_MAX_DIMENSION)
    if (scaled !== frame) frame.recycle()
    return blurBitmap(scaled, radius = 6).also { blurred ->
        if (blurred !== scaled) scaled.recycle()
    }
}

/**
 * Renders page 0 of a plaintext temporary PDF [file] and returns a blurred preview bitmap.
 *
 * @param file Temporary decrypted PDF file.
 * @return Blurred first-page [Bitmap], or `null` when empty or unreadable.
 */
private fun renderBlurredPdfPreview(file: File): Bitmap? = runCatching {
    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
        PdfRenderer(descriptor).use { renderer ->
            if (renderer.pageCount <= 0) return@runCatching null
            renderer.openPage(0).use { page ->
                val targetWidth = 300f
                val ratio = (targetWidth / page.width.coerceAtLeast(1)).coerceAtMost(2f)
                val w = (page.width * ratio).roundToInt().coerceIn(80, PREVIEW_MAX_DIMENSION)
                val h = (page.height * ratio).roundToInt().coerceIn(80, 440)
                val raw = createBitmap(w, h, Bitmap.Config.ARGB_8888)
                raw.eraseColor(Color.WHITE)
                page.render(raw, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                blurBitmap(raw, radius = 4).also { if (it !== raw) raw.recycle() }
            }
        }
    }
}.getOrNull()

/**
 * Rasterizes [text] onto an offscreen canvas and applies a subtle blur for document thumbnail previews.
 *
 * @param text Leading excerpt text extracted from a document.
 * @return Blurred text preview [Bitmap], or `null` if [text] is blank.
 */
internal fun renderBlurredTextPreview(text: String): Bitmap? {
    val cleaned = text.trim()
    if (cleaned.isEmpty()) return null
    val width = 300
    val height = 320
    val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.rgb(250, 250, 245))
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(34, 48, 38)
        textSize = 16f
    }
    val contentWidth = width - 32
    val layout = StaticLayout.Builder.obtain(cleaned, 0, cleaned.length, paint, contentWidth)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setLineSpacing(4f, 1.15f)
        .setMaxLines(14)
        .build()
    canvas.withTranslation(16f, 18f) {
        layout.draw(this)
    }
    return blurBitmap(bitmap, radius = 2).also { if (it !== bitmap) bitmap.recycle() }
}

/**
 * Extracts leading paragraph text from `word/document.xml` inside a `.docx` archive [file].
 *
 * @param file Temporary decrypted DOCX file.
 * @return Extracted plain text excerpt (up to 480 characters), or empty string on failure.
 */
private fun extractDocxPreviewText(file: File): String = runCatching {
    ZipFile(file).use { zip ->
        val entry = zip.getEntry("word/document.xml") ?: return@runCatching ""
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(zip.getInputStream(entry), "UTF-8")
        val text = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && text.length < 480) {
            if (event == XmlPullParser.START_TAG && parser.name.substringAfterLast(':') == "t") {
                text.append(parser.nextText())
            } else if (event == XmlPullParser.END_TAG && parser.name.substringAfterLast(':') == "p") {
                text.append('\n')
            }
            event = parser.next()
        }
        text.toString().trim()
    }
}.getOrDefault("")

/**
 * Rotates or mirrors [bitmap] in memory to honor EXIF orientation tags on [file].
 *
 * @param file Source image file carrying EXIF orientation metadata.
 * @param bitmap Decoded bitmap to transform.
 * @return Correctly oriented [Bitmap] (original returned unchanged when normal).
 */
private fun applyExifOrientation(file: File, bitmap: Bitmap): Bitmap {
    val orientation = runCatching {
        ExifInterface(file.absolutePath).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL,
        )
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    val matrix = Matrix().apply {
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                setRotate(90f)
                postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                setRotate(-90f)
                postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(-90f)
        }
    }
    if (orientation == ExifInterface.ORIENTATION_NORMAL || matrix.isIdentity) return bitmap
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true).also {
        if (it !== bitmap) bitmap.recycle()
    }
}

/**
 * Downscales [bitmap] proportionally so its longest edge does not exceed [maxDimension].
 *
 * @param bitmap Source bitmap to check and potentially downscale.
 * @param maxDimension Maximum allowed width or height in pixels.
 * @return Scaled [Bitmap], or [bitmap] unchanged if already within bounds.
 */
private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
    val longest = max(bitmap.width, bitmap.height)
    if (longest <= maxDimension) return bitmap
    val ratio = maxDimension.toFloat() / longest.toFloat()
    val targetWidth = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
    val targetHeight = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
}

/**
 * In-memory, account-scoped cache for compact blurred document previews.
 * Never persists plaintext thumbnails to disk and evicts all bitmaps when the session clears.
 */
internal class DocumentPreviewCache(private val scope: CoroutineScope) {
    private val gate = Semaphore(3)
    private val lru = LruCache<String, DocumentPreview>(PREVIEW_CACHE_CAPACITY)
    private val observable = mutableStateMapOf<String, DocumentPreview>()
    private val loading = mutableStateMapOf<String, Boolean>()
    private val completedOrFailed = ConcurrentHashMap.newKeySet<String>()
    private val jobs = ConcurrentHashMap<String, Job>()
    private var generation = 0

    /**
     * Builds the account-scoped in-memory cache key for [documentId].
     *
     * @param ownerUid Firebase UID of the viewer or account owner.
     * @param documentId Unique safety document identifier.
     * @return Composite cache key string.
     */
    private fun cacheKey(ownerUid: String, documentId: String) = "$ownerUid::$documentId"

    /**
     * Returns the cached blurred [DocumentPreview] for [documentId] under [ownerUid], if available.
     *
     * @param ownerUid Firebase UID scoping the preview cache entry.
     * @param documentId Unique safety document identifier.
     * @return Cached [DocumentPreview], or `null` if not yet generated.
     */
    fun preview(ownerUid: String, documentId: String): DocumentPreview? {
        val key = cacheKey(ownerUid, documentId)
        return observable[key] ?: lru.get(key)
    }

    /**
     * Checks whether a blurred preview is currently being generated for [documentId].
     *
     * @param ownerUid Firebase UID scoping the preview cache entry.
     * @param documentId Unique safety document identifier.
     * @return `true` while background preview rendering is active.
     */
    fun isLoading(ownerUid: String, documentId: String): Boolean =
        loading[cacheKey(ownerUid, documentId)] == true

    /**
     * Queues asynchronous blurred-preview generation for [document] if not already cached or running.
     *
     * @param ownerUid Firebase UID scoping the preview cache entry.
     * @param document Document metadata describing MIME type and object ID.
     * @param loader Suspend loader returning a temporary decrypted plaintext file to render, or `null`.
     */
    fun request(
        ownerUid: String,
        document: SafetyDocument,
        loader: suspend () -> File?,
    ) {
        if (pickerMediaKind(document.mimeType) == MediaKind.AUDIO) return
        val key = cacheKey(ownerUid, document.id)
        if (preview(ownerUid, document.id) != null || key in completedOrFailed || jobs[key]?.isActive == true) {
            return
        }
        val token = generation
        loading[key] = true
        jobs[key] = scope.launch {
            var tempFile: File? = null
            try {
                val rendered = gate.withPermit {
                    tempFile = withContext(Dispatchers.IO) { loader() }
                    val file = tempFile ?: return@withPermit null
                    withContext(Dispatchers.Default) {
                        renderBlurredDocumentPreview(file, document.mimeType, document.name)
                    }
                }
                if (token != generation) return@launch
                if (rendered != null) {
                    lru.put(key, rendered)
                    observable[key] = rendered
                }
                completedOrFailed.add(key)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (token == generation) completedOrFailed.add(key)
            } finally {
                tempFile?.let { file -> runCatching { file.delete() } }
                if (token == generation) loading.remove(key)
                jobs.remove(key)
            }
        }
    }

    /**
     * Cancels active preview jobs and clears all in-memory blurred thumbnails for account switch or exit.
     */
    fun clear() {
        generation++
        jobs.values.forEach { it.cancel() }
        jobs.clear()
        loading.clear()
        observable.clear()
        completedOrFailed.clear()
        lru.evictAll()
    }
}

/**
 * Decrypts [source] ciphertext into a short-lived temporary file under [cacheDir] for preview rendering.
 *
 * @param source Encrypted ciphertext [File] downloaded from storage or offline cache.
 * @param document Metadata supplying wrapped AES keys and encryption version.
 * @param viewerUid Firebase UID of the authorized viewer unwrapping the key.
 * @param cacheDir Application cache directory used for ephemeral opened-document scratch files.
 * @return Decrypted temporary plaintext [File], or `null` if key unwrapping or decryption fails.
 */
internal fun decryptCiphertextForPreview(
    source: File,
    document: SafetyDocument,
    viewerUid: String,
    cacheDir: File,
): File? {
    val deviceKey = "$viewerUid--${KeyManager.deviceId()}"
    val wrapped = listOfNotNull(document.deviceWrappedKeys[deviceKey], document.wrappedKeys[viewerUid])
    val key = runCatching { KeyManager.unwrapFirst(wrapped, document.encryptionVersion) }.getOrNull() ?: return null
    val opened = File(cacheDir, "opened-documents").apply { mkdirs() }
    val partial = File.createTempFile("thumb-", ".part", opened)
    return try {
        source.inputStream().buffered().use { input ->
            partial.outputStream().buffered().use { out -> MediaCipher.decrypt(input, out, key) }
        }
        partial
    } catch (_: Exception) {
        partial.delete()
        null
    }
}

/**
 * Computes preparation failure resource.
 *
 * @param failure Exception or failure reason encountered during execution.
 * @param kind Kind supplied to [preparationFailureResource].
 * @return The computed preparation failure resource number, or `null` if unavailable.
 */
internal fun preparationFailureResource(failure: Throwable, kind: MediaKind): Int? =
    if (failure is OutOfMemoryError || failure is MediaPreparationMemoryException) {
        if (kind == MediaKind.VIDEO) R.string.documents_video_memory_failed
        else R.string.documents_media_memory_failed
    } else null

/**
 * Computes preparation failure message.
 *
 * @param context Android context used to access system services, resources, or storage.
 * @param failure Exception or failure reason encountered during execution.
 * @param kind Kind supplied to [preparationFailureMessage].
 * @return The resulting preparation failure message string.
 */
internal fun preparationFailureMessage(
    context: Context,
    failure: Throwable,
    kind: MediaKind,
): String {
    val resource = preparationFailureResource(failure, kind)
    return resource?.let(context::getString)
        ?: failure.localizedMessage
        ?: context.getString(R.string.documents_upload_failed)
}

internal interface MediaTransferOperations {
    /**
     * Watches pending uploads for this account and reports progress to the screen.
     *
     * @param ownerUid Firebase UID of the resource owner.
     */
    fun observeUploads(ownerUid: String)

    /**
     * Marks an uploaded encrypted file as published after the server accepts it.
     *
     * @param mediaIds Collection of media IDs values to process.
     */
    fun acknowledgePublished(mediaIds: Set<String>)

    /**
     * Adds document metadata to the user's encrypted document list.
     *
     * @param uri Content or file URI identifying the selected local item.
     * @param owner Owner supplied to [queueDocument].
     * @param ocrReview OCR review supplied to [queueDocument].
     * @param tags Collection of tags values to process.
     * @param onQueued Callback invoked when queued changes or occurs.
     * @param onFailure Callback invoked when failure changes or occurs.
     */
    fun queueDocument(
        uri: Uri,
        owner: AccountIdentity,
        ocrReview: OcrReview,
        tags: Set<String> = emptySet(),
        onQueued: (String) -> Unit,
        onFailure: (String) -> Unit,
    )

    /**
     * Encrypts the selected file and queues its upload.
     *
     * @param file Local file to read, hash, process, or write.
     * @param name Field, key, or display name.
     * @param mimeType MIME content type of the payload.
     * @param owner Owner supplied to [queueFile].
     * @param kind Kind supplied to [queueFile].
     * @param ocrReview OCR review supplied to [queueFile].
     * @param ocr Optional OCR supplied to [queueFile].
     * @param tags Collection of tags values to process.
     * @param onQueued Callback invoked when queued changes or occurs.
     * @param onFailure Callback invoked when failure changes or occurs.
     * @param extraRecipients Optional additional recipients whose public keys also receive wrapped AES keys.
     */
    fun queueFile(
        file: File,
        name: String,
        mimeType: String,
        owner: AccountIdentity,
        kind: MediaKind,
        ocrReview: OcrReview,
        ocr: DocumentOcrMetadata?,
        tags: Set<String> = emptySet(),
        onQueued: (String) -> Unit,
        onFailure: (String) -> Unit,
        extraRecipients: List<MediaUploadRecipient> = emptyList(),
    )

    /**
     * Downloads, checks, and decrypts one allowed media file.
     *
     * @param document Safety document metadata record.
     * @param viewerUid Firebase UID of the viewing account.
     * @return The opened [OpenedMedia] containing resolved document metadata and plaintext preview file.
     */
    suspend fun downloadFile(document: SafetyDocument, viewerUid: String): OpenedMedia

    /**
     * Silently decrypts a temporary file for compact blurred previews using only local device keys.
     *
     * @param document Safety document metadata record.
     * @param viewerUid Firebase UID of the viewing account.
     * @return Temporary plaintext file owned by the caller, or `null` if unavailable offline/without prompt.
     */
    suspend fun downloadPreviewFile(document: SafetyDocument, viewerUid: String): File? = null

    /**
     * Restores recoverable media metadata and device wrappers with one unlocked account keyset.
     *
     * @param documents Authorized encrypted media records visible to the account.
     * @param viewerUid Active Firebase account identifier.
     * @param keyset Account private key unlocked for this foreground recovery operation.
     * @return Locally restored records, rejected IDs, and wrappers awaiting server synchronization.
     */
    suspend fun restoreDeviceAccess(
        documents: List<SafetyDocument>,
        viewerUid: String,
        keyset: UnlockedAccountKeyset,
    ): MediaAccessRecoveryResult

    /**
     * Builds available offline.
     *
     * @param document Safety document metadata record.
     * @param viewerUid Firebase UID of the viewing account.
     */
    suspend fun makeAvailableOffline(document: SafetyDocument, viewerUid: String)

    /**
     * Removes offline copy.
     *
     * @param document Safety document metadata record.
     * @param viewerUid Firebase UID of the viewing account.
     */
    suspend fun removeOfflineCopy(document: SafetyDocument, viewerUid: String)

    /**
     * Opens a local preview of a pending upload before the server confirms it.
     *
     * @param jobId Unique identifier of the durable background job.
     * @param viewerUid Firebase UID of the viewing account.
     * @return The resulting pair of document and decrypted preview file, or `null`.
     */
    fun openPendingUpload(jobId: String, viewerUid: String): Pair<SafetyDocument, File>? = null

    /**
     * Speculatively prefetches remote ciphertext into the offline cache so opening is instant.
     *
     * @param documents Collection of documents values to process.
     * @param viewerUid Firebase UID of the viewing account.
     */
    suspend fun prefetchRecentCiphertext(documents: List<SafetyDocument>, viewerUid: String) {}

    /**
     * Handles the document snapshot event.
     *
     * @param viewerUid Firebase UID of the viewing account.
     * @param documents Collection of documents values to process.
     * @param serverConfirmed Whether to apply server confirmed.
     */
    fun onDocumentSnapshot(viewerUid: String, documents: List<SafetyDocument>, serverConfirmed: Boolean)

    /**
     * Clears upload progress and errors when the document screen closes.
     */
    fun clearState()
}

/**
 * Resolves the normalized MIME type from a content resolver type or falls back to the file extension
 * when file managers report null, blank, a wildcard MIME type, or `application/octet-stream`.
 *
 * @param reportedMime Raw MIME type returned by [android.content.ContentResolver.getType].
 * @param displayName Display file name used for extension fallback inference.
 * @return Normalized MIME type string.
 */
internal fun resolvePickerMimeType(reportedMime: String?, displayName: String): String {
    val normalized = reportedMime
        ?.substringBefore(';')
        ?.trim()
        ?.lowercase()
        ?.take(120)
        ?.takeIf { it.isNotBlank() && it != "application/octet-stream" && it != "*/*" }
    if (normalized != null) return normalized
    return when (displayName.substringAfterLast('.', "").lowercase()) {
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "webp" -> "image/webp"
        "heic" -> "image/heic"
        "heif" -> "image/heif"
        "mp4" -> "video/mp4"
        "mov" -> "video/quicktime"
        "webm" -> "video/webm"
        "3gp" -> "video/3gpp"
        "mkv" -> "video/x-matroska"
        "pdf" -> "application/pdf"
        "txt" -> "text/plain"
        "doc" -> "application/msword"
        "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        else -> "application/octet-stream"
    }
}
