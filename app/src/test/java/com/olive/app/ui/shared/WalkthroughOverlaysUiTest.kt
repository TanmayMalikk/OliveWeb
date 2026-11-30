package com.olive.app.ui.shared

import android.app.Application
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.olive.app.support.OliveUiTestHost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w412dp-h915dp")
class WalkthroughOverlaysUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun popupTargetsFollowTheActiveOverlayAndScrimDismissesWithoutTakingButtonClicks() {
        val targets = WalkthroughTargetRegistry()
        var target by mutableStateOf<String?>("help-sheet")
        var confirmed = 0
        var cancelled = 0

        compose.setContent {
            OliveUiTestHost(
                walkthroughTargets = targets,
                walkthroughDirective = target?.let { WalkthroughDirective(stepId = it, targetId = it) }
            ) {
                when (val visible = target) {
                    "help-sheet" -> WalkthroughInWindowBottomSheet(visible, onDismiss = { target = null }) {
                        Button(onClick = { target = "help-dialog" }) { Text("Review permissions") }
                    }
                    "help-dialog" -> WalkthroughInWindowDialog(
                        dialogTargetId = visible,
                        title = { Text("Permission details") },
                        onDismiss = { target = null },
                        confirmButton = { Button(onClick = { confirmed++; target = null }) { Text("Confirm selection") } },
                        dismissButton = { Button(onClick = { cancelled++; target = null }) { Text("Cancel selection") } },
                        text = { Text("Location is needed to show your place on the map.") },
                    )
                    else -> Unit
                }
            }
        }

        compose.onNodeWithText("Review permissions").assertIsDisplayed()
        compose.runOnIdle { assertNotNull(targets.bounds["help-sheet"]) }
        compose.onNodeWithText("Review permissions").performClick()
        compose.onNodeWithText("Permission details").assertIsDisplayed()
        compose.runOnIdle {
            assertNull(targets.bounds["help-sheet"])
            assertNotNull(targets.bounds["help-dialog"])
        }

        compose.onNodeWithText("Confirm selection").performClick()
        compose.runOnIdle {
            assertEquals(1, confirmed)
            assertNull(targets.bounds["help-dialog"])
            target = "help-dialog"
        }
        compose.onNodeWithText("Cancel selection").performClick()
        compose.runOnIdle {
            assertEquals(1, cancelled)
            target = "help-sheet"
        }

        compose.onRoot().performTouchInput { click(Offset(4f, 4f)) }
        compose.onNodeWithText("Review permissions").assertDoesNotExist()
        compose.runOnIdle {
            assertNull(targets.bounds["help-sheet"])
            assertEquals(1, confirmed)
            assertEquals(1, cancelled)
        }
    }
}
