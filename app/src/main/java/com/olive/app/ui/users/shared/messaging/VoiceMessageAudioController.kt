// Non-UI audio recording, duration probing, and waveform sampling helpers for voice messages.
package com.olive.app.ui.users.shared.messaging

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.util.Locale
import kotlin.math.sqrt

internal const val VOICE_MESSAGE_LIMIT_MS = 5 * 60_000L
internal const val VOICE_DRAFT_PREFIX = "voice-draft-"
internal const val WAVEFORM_BARS = 24

/**
 * Buffers amplitude peaks during recording and downsamples dynamically so waveforms stay bounded in memory.
 */
internal class VoiceSamples {
    private val peaks = mutableListOf<Int>()
    private var samplesPerPeak = 1
    private var seen = 0
    private var peak = 0

    /**
     * Records a newly sampled microphone amplitude level.
     *
     * @param sample Normalized amplitude bar level (`0..9`).
     */
    fun add(sample: Int) {
        peak = maxOf(peak, sample)
        if (++seen < samplesPerPeak) return
        peaks.add(peak)
        seen = 0
        peak = 0
        if (peaks.size == WAVEFORM_BARS * 4) {
            val compacted = peaks.chunked(2).map { it.max() }
            peaks.clear()
            peaks.addAll(compacted)
            samplesPerPeak *= 2
        }
    }

    /**
     * Resets all accumulated waveform samples and downsampling state.
     */
    fun clear() {
        peaks.clear()
        samplesPerPeak = 1
        seen = 0
        peak = 0
    }

    /**
     * Downsamples recorded peaks into a fixed-length bar list for display.
     *
     * @return List of peak heights bounded by [WAVEFORM_BARS].
     */
    fun waveform(): List<Int> {
        val samples = if (seen > 0) peaks + peak else peaks
        val count = minOf(samples.size, WAVEFORM_BARS)
        return List(count) { index ->
            val from = index * samples.size / count
            val until = (index + 1) * samples.size / count
            samples.subList(from, until).max()
        }
    }
}

/**
 * Extracts the duration in milliseconds from a recorded voice message file.
 *
 * @param file Local audio file to inspect.
 * @return Duration in milliseconds if positive and readable, or `null` otherwise.
 */
internal fun readVoiceDuration(file: File): Int? = runCatching {
    val metadata = MediaMetadataRetriever()
    try {
        metadata.setDataSource(file.absolutePath)
        metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toIntOrNull()
            ?.takeIf { it > 0 }
    } finally {
        metadata.release()
    }
}.getOrNull()

/**
 * Formats a millisecond duration into `m:ss` clock notation.
 *
 * @param millis Elapsed or total audio duration in milliseconds.
 * @return Locale-formatted `m:ss` duration string.
 */
internal fun voiceTime(millis: Int): String =
    String.format(Locale.getDefault(), "%d:%02d", millis / 60_000, millis / 1000 % 60)

/**
 * Manages [MediaRecorder] lifecycle and temporary file cleanup for a voice draft recording.
 *
 * @property context Android context providing `cacheDir` and audio recorder services.
 */
internal class VoiceRecording(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var file: File? = null

    /**
     * Allocates a temporary draft file and starts AAC audio capture from the microphone.
     *
     * @return `true` if recording started successfully, or `false` if initialization failed.
     */
    @Suppress("DEPRECATION")
    fun start(): Boolean = runCatching {
        val output = File.createTempFile(VOICE_DRAFT_PREFIX, ".m4a", context.cacheDir)
        file = output
        val capture = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
        recorder = capture
        capture.setAudioSource(MediaRecorder.AudioSource.MIC)
        capture.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        capture.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        capture.setAudioChannels(1)
        capture.setAudioEncodingBitRate(32_000)
        capture.setAudioSamplingRate(24_000)
        capture.setOutputFile(output.absolutePath)
        capture.prepare()
        capture.start()
    }.onFailure { discard() }.isSuccess

    /**
     * Stops active recording and returns the completed draft file if non-empty.
     *
     * @return Recorded draft [File] when capture succeeded, or `null` otherwise.
     */
    fun stop(): File? {
        val capture = recorder ?: return null
        recorder = null
        val stopped = runCatching { capture.stop() }.isSuccess
        capture.release()
        return file?.takeIf { stopped && it.length() > 0 }
    }

    /**
     * Reads the current microphone peak amplitude scaled to a `0..9` waveform bar level.
     *
     * @return Normalized amplitude level in `0..9`, defaulting to `0` on failure.
     */
    fun amplitude(): Int = runCatching {
        val peak = recorder?.maxAmplitude ?: 0
        (sqrt(peak / 32767f) * 9).toInt().coerceIn(0, 9)
    }.getOrDefault(0)

    /**
     * Detaches ownership of the recorded draft file after handoff to the upload queue.
     */
    fun detach() {
        file = null
    }

    /**
     * Stops and releases any active recorder and deletes the unsubmitted draft file.
     */
    fun discard() {
        recorder?.release()
        recorder = null
        file?.delete()
        file = null
    }
}
