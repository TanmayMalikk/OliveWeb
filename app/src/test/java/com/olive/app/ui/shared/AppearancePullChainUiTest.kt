package com.olive.app.ui.shared

import android.app.Application
import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.olive.app.data.account.AccountRole
import com.olive.app.data.account.DeliveryAddress
import com.olive.app.data.account.UserProfile
import com.olive.app.support.OliveUiTestHost
import com.olive.app.support.createUiTestSession
import com.olive.app.ui.covers.CoverSettingsPage
import com.olive.app.ui.covers.news.NewsCover
import com.olive.app.ui.users.shared.navigation.SafePage
import com.olive.app.ui.users.shared.navigation.SessionScreen
import com.olive.app.ui.users.shared.organization.OrganizationSettings
import com.olive.app.ui.users.user.account.SettingsEditor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w412dp-h915dp")
class AppearancePullChainUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun clickAndDragToggleBetweenLightAndDarkModesAndPersistPreference() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("olive_appearance", Context.MODE_PRIVATE)
        val previous = preferences.getString("appearance", null)
        preferences.edit().putString("appearance", "LIGHT").commit()
        try {
            var background = Color.Unspecified
            compose.setContent {
                OliveTheme {
                    val color = MaterialTheme.colorScheme.background
                    SideEffect { background = color }
                    AppearancePullChain()
                }
            }

            compose.onNodeWithTag("appearance_pull_chain").assertIsOff()
            val lightBg = compose.runOnIdle { background }

            // Tap toggles Light -> Dark.
            compose.onNodeWithTag("appearance_pull_chain").performClick()
            compose.waitForIdle()
            compose.onNodeWithTag("appearance_pull_chain").assertIsOn()
            compose.runOnIdle {
                assertNotEquals(lightBg, background)
                assertEquals("DARK", preferences.getString("appearance", null))
            }

            // Short drag below threshold should NOT toggle.
            val shortDragPx = with(compose.density) { 16.dp.toPx() }
            compose.onNodeWithTag("appearance_pull_chain").performTouchInput {
                down(Offset(centerX, top + 8f))
                moveBy(Offset(0f, shortDragPx), delayMillis = 32L)
                up()
            }
            compose.waitForIdle()
            compose.onNodeWithTag("appearance_pull_chain").assertIsOn()
            assertEquals("DARK", preferences.getString("appearance", null))

            // Downward pull past threshold toggles Dark -> Light.
            compose.onNodeWithTag("appearance_pull_chain").performTouchInput {
                swipeDown(startY = top + 6f, endY = bottom - 2f, durationMillis = 120L)
            }
            compose.waitForIdle()
            compose.onNodeWithTag("appearance_pull_chain").assertIsOff()
            compose.runOnIdle {
                assertEquals(lightBg, background)
                assertEquals("LIGHT", preferences.getString("appearance", null))
            }

            // Gentle sideways swing along arc does NOT toggle.
            val swingDx = with(compose.density) { -26.dp.toPx() }
            val swingDy = with(compose.density) { -2.dp.toPx() }
            compose.onNodeWithTag("appearance_pull_chain").performTouchInput {
                down(center)
                moveBy(Offset(swingDx, swingDy), delayMillis = 40L)
                up()
            }
            compose.waitForIdle()
            compose.onNodeWithTag("appearance_pull_chain").assertIsOff()
            assertEquals("LIGHT", preferences.getString("appearance", null))

            // Diagonal/sideways pull past threshold toggles Light -> Dark.
            val pullDx = with(compose.density) { -72.dp.toPx() }
            val pullDy = with(compose.density) { 18.dp.toPx() }
            compose.onNodeWithTag("appearance_pull_chain").performTouchInput {
                down(center)
                moveBy(Offset(pullDx, pullDy), delayMillis = 60L)
                up()
            }
            compose.waitForIdle()
            compose.onNodeWithTag("appearance_pull_chain").assertIsOn()
            compose.runOnIdle {
                assertNotEquals(lightBg, background)
                assertEquals("DARK", preferences.getString("appearance", null))
            }
        } finally {
            preferences.edit().apply {
                if (previous == null) remove("appearance") else putString("appearance", previous)
            }.commit()
        }
    }

    @Test
    fun settingsScreensRenderPullChainInsteadOfRadioButtons() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("olive_appearance", Context.MODE_PRIVATE)
        val previous = preferences.getString("appearance", null)
        preferences.edit().putString("appearance", "LIGHT").commit()
        try {
            createUiTestSession(
                role = AccountRole.USER,
                screen = SessionScreen.Safe,
                page = SafePage.Settings,
                localMode = true,
            ).use { handle ->
                val profile = UserProfile(
                    username = "test_user",
                    fullName = "Alex",
                    dob = "1995-05-05",
                    email = "alex@example.com",
                    address = DeliveryAddress(line1 = "101 Jasper Ave", city = "Edmonton", province = "AB", postalCode = "T5J 1N8"),
                    role = AccountRole.USER,
                )
                handle.session.runtime.state.profile = profile
                var stage by mutableIntStateOf(0)

                compose.setContent {
                    OliveUiTestHost {
                        if (stage == 0) SettingsEditor(handle.session, profile)
                        else OrganizationSettings(handle.session, onBack = {})
                    }
                }

                compose.onNodeWithTag("appearance_pull_chain").assertExists().assertIsOff()
                compose.onNodeWithTag("appearance_light").assertDoesNotExist()
                compose.onNodeWithTag("appearance_dark").assertDoesNotExist()
                compose.onNodeWithTag("appearance_system").assertDoesNotExist()

                // Verify the Permissions tab beneath the hanging cord remains clickable and the fob toggles theme.
                compose.onNodeWithTag("settings_tab_permissions").performClick().assertIsSelected()
                compose.onNodeWithTag("appearance_pull_chain").performClick().assertIsOn()

                stage = 1
                compose.waitForIdle()
                compose.onNodeWithTag("appearance_pull_chain").assertExists().assertIsOn()
                compose.onNodeWithTag("settings_tab_permissions").performClick().assertIsSelected()
                compose.onNodeWithTag("appearance_pull_chain").performClick().assertIsOff()
                compose.onNodeWithTag("appearance_light").assertDoesNotExist()
                compose.onNodeWithTag("appearance_dark").assertDoesNotExist()
                compose.onNodeWithTag("appearance_system").assertDoesNotExist()
            }
        } finally {
            preferences.edit().apply {
                if (previous == null) remove("appearance") else putString("appearance", previous)
            }.commit()
        }
    }

    @Test
    fun pullChainHasIdenticalSizeAndPositionAcrossCoversAndSettings() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("olive_appearance", Context.MODE_PRIVATE)
        val previous = preferences.getString("appearance", null)
        preferences.edit().putString("appearance", "LIGHT").commit()
        try {
            createUiTestSession(
                role = AccountRole.USER,
                screen = SessionScreen.Cover,
                page = SafePage.Home,
                localMode = true,
            ).use { handle ->
                val profile = UserProfile(
                    username = "test_user",
                    fullName = "Alex",
                    dob = "1995-05-05",
                    email = "alex@example.com",
                    address = DeliveryAddress(line1 = "101 Jasper Ave", city = "Edmonton", province = "AB", postalCode = "T5J 1N8"),
                    role = AccountRole.USER,
                )
                handle.session.runtime.state.profile = profile
                var screenStage by mutableIntStateOf(0)

                compose.setContent {
                    OliveUiTestHost {
                        when (screenStage) {
                            0 -> SettingsEditor(handle.session, profile)
                            1 -> OrganizationSettings(handle.session, onBack = {})
                            2 -> CoverSettingsPage(handle.session, onBack = {})
                            else -> NewsCover(handle.session)
                        }
                    }
                }

                val expectedBounds = compose.onNodeWithTag("appearance_pull_chain").getUnclippedBoundsInRoot()

                screenStage = 1
                compose.waitForIdle()
                val orgBounds = compose.onNodeWithTag("appearance_pull_chain").getUnclippedBoundsInRoot()
                assertEquals(expectedBounds.top.value, orgBounds.top.value, 0.5f)
                assertEquals(expectedBounds.right.value, orgBounds.right.value, 0.5f)
                assertEquals((expectedBounds.bottom - expectedBounds.top).value, (orgBounds.bottom - orgBounds.top).value, 0.5f)
                assertEquals((expectedBounds.right - expectedBounds.left).value, (orgBounds.right - orgBounds.left).value, 0.5f)

                screenStage = 2
                compose.waitForIdle()
                val fitnessCoverBounds = compose.onNodeWithTag("appearance_pull_chain").getUnclippedBoundsInRoot()
                assertEquals(expectedBounds.top.value, fitnessCoverBounds.top.value, 0.5f)
                assertEquals(expectedBounds.right.value, fitnessCoverBounds.right.value, 0.5f)
                assertEquals((expectedBounds.bottom - expectedBounds.top).value, (fitnessCoverBounds.bottom - fitnessCoverBounds.top).value, 0.5f)
                assertEquals((expectedBounds.right - expectedBounds.left).value, (fitnessCoverBounds.right - fitnessCoverBounds.left).value, 0.5f)
                compose.onNodeWithTag("appearance_pull_chain").performClick().assertIsOn()

                screenStage = 3
                compose.waitForIdle()
                compose.onNodeWithText("Account").performClick()
                compose.waitForIdle()
                val newsCoverBounds = compose.onNodeWithTag("appearance_pull_chain").getUnclippedBoundsInRoot()
                assertEquals(expectedBounds.top.value, newsCoverBounds.top.value, 0.5f)
                assertEquals(expectedBounds.right.value, newsCoverBounds.right.value, 0.5f)
                assertEquals((expectedBounds.bottom - expectedBounds.top).value, (newsCoverBounds.bottom - newsCoverBounds.top).value, 0.5f)
                assertEquals((expectedBounds.right - expectedBounds.left).value, (newsCoverBounds.right - newsCoverBounds.left).value, 0.5f)
                compose.onNodeWithTag("appearance_pull_chain").performClick().assertIsOff()
            }
        } finally {
            preferences.edit().apply {
                if (previous == null) remove("appearance") else putString("appearance", previous)
            }.commit()
        }
    }
}
