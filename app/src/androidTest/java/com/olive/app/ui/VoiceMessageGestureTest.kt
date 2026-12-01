package com.olive.app.ui

import android.Manifest
import android.media.MediaMetadataRetriever
import android.os.SystemClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.olive.app.R
import com.olive.app.data.media.MediaTransferStatus
import com.olive.app.data.media.MediaUploadPresentation
import com.olive.app.ui.users.shared.messaging.VoiceMessageComposer
import com.olive.app.ui.users.shared.messaging.VoiceMessageUploadStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VoiceMessageGestureTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun failedVoiceUploadCanRetryWithoutShowingAnErrorWhileSending() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val upload = mutableStateOf(MediaUploadPresentation(
            jobId = "voice-fixture", ownerUid = "owner", name = "Voice message", mimeType = "audio/mp4",
            status = MediaTransferStatus.FAILED, bytesTransferred = 0, totalBytes = 128,
            mediaId = "", error = "Offline", createdAt = 1L,
        ))
        var retries = 0
        compose.setContent {
            MaterialTheme {
                VoiceMessageUploadStatus(upload.value) {
                    retries++
                    upload.value = upload.value.copy(status = MediaTransferStatus.QUEUED)
                }
            }
        }
        val retry = compose.onNodeWithText(context.getString(R.string.retry))
        val failed = compose.onNodeWithText(context.getString(R.string.voice_send_failed))
        failed.assertExists()
        retry.performClick()
        compose.onNodeWithText(context.getString(R.string.voice_sending)).assertExists()
        retry.assertDoesNotExist()
        failed.assertDoesNotExist()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    fun tappingMicStartsAndStopsRecordingWithPreview() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        instrumentation.uiAutomation.grantRuntimePermission(context.packageName, Manifest.permission.RECORD_AUDIO)
        compose.setContent {
            MaterialTheme {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
                    VoiceMessageComposer(
                        enabled = true,
                        withMicrophonePermission = { it() },
                        onSend = { _, _ -> false },
                    ) { voiceOpen, mic ->
                        Box(Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = "",
                                onValueChange = {},
                                readOnly = voiceOpen,
                                modifier = Modifier.fillMaxWidth(),
                                trailingIcon = { Spacer(Modifier.size(48.dp)) },
                            )
                            Box(Modifier.align(Alignment.CenterEnd)) { mic?.invoke() }
                        }
                    }
                }
            }
        }
        val microphone = compose.onNodeWithTag("record_voice_message")
        val preview = compose.onNodeWithContentDescription(context.getString(R.string.voice_play))
        val stop = compose.onNodeWithContentDescription(context.getString(R.string.voice_stop))
        val discard = compose.onNodeWithContentDescription(context.getString(R.string.cancel))

        microphone.performTouchInput {
            down(center)
            up()
        }
        stop.assertExists()
        preview.assertDoesNotExist()
        SystemClock.sleep(1300)
        microphone.performTouchInput {
            down(center)
            up()
        }
        stop.assertDoesNotExist()
        try {
            preview.assertExists()
        } catch (error: AssertionError) {
            throw AssertionError(compose.onRoot().printToString(), error)
        }
        compose.onNodeWithText("0:", substring = true).assertExists()
        discard.performClick()
        preview.assertDoesNotExist()
    }

    @Test
    fun recordedVoiceCanBePlayedPausedAndSentWithABoundedDurationAndWaveform() {
        val instrumentation=InstrumentationRegistry.getInstrumentation()
        val context=instrumentation.targetContext
        instrumentation.uiAutomation.grantRuntimePermission(context.packageName,Manifest.permission.RECORD_AUDIO)
        var sent:java.io.File?=null
        var metadata=""
        compose.setContent {
            MaterialTheme {
                VoiceMessageComposer(true,{it()},{file,details -> sent=file;metadata=details;true}) { _,mic ->
                    Box(Modifier.size(64.dp)) { mic?.invoke() }
                }
            }
        }
        val microphone = compose.onNodeWithTag("record_voice_message")
        microphone.performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.voice_stop)).assertExists()
        // The recorder runs in real time. Advance Compose separately so it collects waveform samples.
        SystemClock.sleep(8_000)
        compose.mainClock.advanceTimeBy(500)
        microphone.performClick()
        val play=compose.onNodeWithContentDescription(context.getString(R.string.voice_play))
        play.assertExists().performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.voice_pause)).performClick()
        play.assertExists().performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.voice_pause)).assertExists()
        compose.onNodeWithContentDescription(context.getString(R.string.send)).performClick()
        val (recorded, details) = compose.runOnIdle { requireNotNull(sent) to metadata }
        val retriever = MediaMetadataRetriever()
        try {
            assertTrue(recorded.isFile && recorded.length() > 0)
            retriever.setDataSource(recorded.absolutePath)
            val fileDuration = requireNotNull(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)).toInt()
            val sentDuration = details.substringBefore(',').toInt()
            assertTrue("Recorded duration was $fileDuration ms", fileDuration in 1..300_000)
            assertEquals("Voice metadata must match the audio file duration", fileDuration, sentDuration)
            assertTrue(details.substringAfter(',').matches(Regex("[0-9]{1,24}")))
        } finally {
            retriever.release()
            recorded.delete()
        }
        play.assertDoesNotExist()
    }

}
