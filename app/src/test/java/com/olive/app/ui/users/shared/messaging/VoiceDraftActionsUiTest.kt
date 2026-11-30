package com.olive.app.ui.users.shared.messaging

import android.app.Application
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.olive.app.R
import com.olive.app.support.OliveUiTestHost
import java.io.File
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w412dp-h915dp")
class VoiceDraftActionsUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun failedSendKeepsTheSameDraftAndSuccessfulSendTransfersItsFile() {
        val context = RuntimeEnvironment.getApplication()
        val previousFiles = context.cacheDir.listFiles().orEmpty().toSet()
        var attempts = 0
        var firstMetadata: String? = null
        var acceptedFile: File? = null

        compose.setContent {
            OliveUiTestHost {
                VoiceMessageComposer(
                    enabled = true,
                    withMicrophonePermission = { start -> start() },
                    onSend = { file, metadata ->
                        attempts++
                        if (attempts == 1) {
                            firstMetadata = metadata
                            false
                        } else {
                            assertEquals(firstMetadata, metadata)
                            acceptedFile = file
                            true
                        }
                    },
                ) { _, mic -> mic?.invoke() }
            }
        }
        compose.mainClock.autoAdvance = false
        val mic = compose.onNodeWithTag("record_voice_message")
        mic.performClick()
        compose.mainClock.advanceTimeBy(160)
        val draft = context.cacheDir.listFiles().orEmpty().single {
            it !in previousFiles && it.name.startsWith(VOICE_DRAFT_PREFIX)
        }
        try {
            // The shadow recorder skips writing audio. Supply synthetic bytes to exercise file handoff.
            draft.writeBytes(byteArrayOf(1, 2, 3, 4))
            ShadowSystemClock.advanceBy(Duration.ofSeconds(2))
            mic.performClick()
            compose.mainClock.advanceTimeBy(200)
            mic.assertIsNotEnabled()
            val send = compose.onNodeWithContentDescription(context.getString(R.string.send))

            send.performClick()
            compose.mainClock.advanceTimeBy(160)
            assertEquals(1, attempts)
            assertTrue(draft.isFile)

            send.performClick()
            compose.mainClock.advanceTimeBy(160)
            assertEquals(2, attempts)
            assertEquals(draft, acceptedFile)
            assertTrue(draft.isFile)
            assertTrue(requireNotNull(firstMetadata).substringBefore(',').toInt() >= 2_000)
            send.assertDoesNotExist()

            mic.performClick()
            compose.mainClock.advanceTimeBy(160)
            val unsent = context.cacheDir.listFiles().orEmpty().single {
                it !in previousFiles && it != draft && it.name.startsWith(VOICE_DRAFT_PREFIX)
            }
            compose.onNodeWithContentDescription(context.getString(R.string.cancel)).performClick()
            compose.mainClock.advanceTimeBy(160)
            assertFalse(unsent.exists())
            assertTrue(draft.isFile)
        } finally {
            draft.delete()
        }
    }
}
