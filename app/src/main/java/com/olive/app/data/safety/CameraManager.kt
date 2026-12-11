// Safe app users and support staff, captures photos and documents for safe app uploads.
package com.olive.app.data.safety

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Size
import androidx.camera.core.*
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.video.*
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/** CameraX adapter that writes only to app private files supplied by the caller. */
class CameraManager(private val context: Context) {
    private val cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var provider: ProcessCameraProvider? = null
    private var boundCamera: Camera? = null
    private var imageCapture: ImageCapture? = null
    private var videoCapture: VideoCapture<Recorder>? = null
    private var recording: Recording? = null

    /**
     * Connects CameraX to the selected lens and the Safe App preview.
     */
    suspend fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        frontFacing: Boolean = false
    ) {
        val cameraProvider = ProcessCameraProvider.awaitInstance(context)
        val rotation = previewView.display?.rotation
        val previewBuilder = Preview.Builder()
        val imageResolution = ResolutionSelector.Builder().setResolutionStrategy(
            ResolutionStrategy(
                Size(1920, 1080),
                ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER
            )
        ).build()
        val imageBuilder =
            ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setResolutionSelector(imageResolution)
        val recorderBuilder =
            Recorder.Builder().setQualitySelector(QualitySelector.from(Quality.HD))
        if (rotation != null) {
            previewBuilder.setTargetRotation(rotation)
            imageBuilder.setTargetRotation(rotation)
        }
        val preview =
            previewBuilder.build().also { it.surfaceProvider = previewView.surfaceProvider }
        imageCapture = imageBuilder.build()
        videoCapture = VideoCapture.withOutput(recorderBuilder.build())
        cameraProvider.unbindAll()
        val selector =
            if (frontFacing) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
        boundCamera = cameraProvider.bindToLifecycle(
            lifecycleOwner,
            selector,
            preview,
            imageCapture,
            videoCapture
        )
        provider = cameraProvider
    }

    /**
     * Changes the live preview zoom and keeps the requested value inside the camera's supported range.
     */
    fun changeZoom(multiplier: Float): Float {
        val activeCamera = checkNotNull(boundCamera) { "Camera not ready" }
        val zoomState = checkNotNull(activeCamera.cameraInfo.zoomState.value) { "Camera zoom is unavailable" }
        val requested = nextCameraZoom(
            current = zoomState.zoomRatio,
            minimum = zoomState.minZoomRatio,
            maximum = zoomState.maxZoomRatio,
            multiplier = multiplier,
        )
        activeCamera.cameraControl.setZoomRatio(requested)
        return requested
    }

    /**
     * Takes a photo and saves it to the private capture file.
     *
     * @param file Destination file that receives the captured photo.
     */
    suspend fun capturePhoto(file: File): File = suspendCancellableCoroutine { continuation ->
        val capture = imageCapture
        if (capture == null) {
            continuation.resumeWithException(IllegalStateException("Camera not ready"))
            return@suspendCancellableCoroutine
        }
        capture.takePicture(
            ImageCapture.OutputFileOptions.Builder(file).build(), cameraExecutor,
            // Runs the image saved callback when the safety plan finishes that step.
            object : ImageCapture.OnImageSavedCallback {
                /**
                 * Runs the image saved callback when the safety plan finishes that step.
                 *
                 * @param result Capture output that holds the saved file.
                 */
                override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                    if (continuation.isActive) continuation.resume(file)
                }

                /**
                 * Reports camera errors so the capture screen can explain what went wrong.
                 *
                 * @param error Capture error that caused the failure.
                 */
                override fun onError(error: ImageCaptureException) {
                    file.delete()
                    if (continuation.isActive) continuation.resumeWithException(error)
                }
            })
        continuation.invokeOnCancellation { file.delete() }
    }

    /**
     * Starts video recording and sends the saved file back to the Safe App.
     *
     * @param file Destination file that receives the recorded video.
     * @param includeAudio Whether to include audio.
     * @param onStarted Called when started is triggered.
     * @param onFinished Called when finished is triggered.
     */
    fun startVideo(
        file: File,
        includeAudio: Boolean,
        onStarted: () -> Unit,
        onFinished: (Result<File>) -> Unit
    ) {
        check(recording == null) { "A video is already recording" }
        val capture = checkNotNull(videoCapture) { "Camera not ready" }
        val pending =
            capture.output.prepareRecording(context, FileOutputOptions.Builder(file).build())
        val audioGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        check(!includeAudio || audioGranted) {
            "Microphone permission is required to record video with sound"
        }
        recording = (if (includeAudio) pending.withAudioEnabled() else pending)
            .start(ContextCompat.getMainExecutor(context)) { event ->
                if (event is VideoRecordEvent.Start) onStarted()
                else if (event is VideoRecordEvent.Finalize) {
                    recording = null
                    if (event.hasError()) {
                        file.delete()
                        onFinished(
                            Result.failure(
                                event.cause
                                    ?: IllegalStateException("Video capture failed (${event.error})")
                            )
                        )
                    } else onFinished(Result.success(file))
                }
            }
    }

    /**
     * Safety. Stops video.
     */
    fun stopVideo() {
        recording?.stop()
    }

    /**
     * Stops the current video recording without keeping an unfinished capture.
     */
    fun cancelVideo() {
        recording?.close()
        recording = null
    }

    /**
     * Stops camera recording and releases CameraX resources.
     */
    fun unbind() {
        cancelVideo()
        provider?.unbindAll()
        provider = null
        boundCamera = null
        imageCapture = null
        videoCapture =
            null
    }

    /**
     * Safety. Releases the resources used by the feature.
     */
    fun release() {
        unbind()
        cameraExecutor.shutdown()
    }
}

/**
 * Calculates one camera zoom step without allowing invalid or unsupported values.
 */
internal fun nextCameraZoom(
    current: Float,
    minimum: Float,
    maximum: Float,
    multiplier: Float,
): Float {
    if (!current.isFinite() || !minimum.isFinite() || !maximum.isFinite() || !multiplier.isFinite()) {
        return minimum.coerceAtLeast(1f)
    }
    return (current * multiplier).coerceIn(minimum, maximum)
}
