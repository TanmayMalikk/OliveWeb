package com.olive.app.ui

import android.content.Context
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.olive.app.ui.shared.AppearancePullChain
import com.olive.app.ui.shared.OliveTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

class AppearanceSettingsUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun themePullChainChangesTheRenderedPaletteAndIsSaved() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("olive_appearance", Context.MODE_PRIVATE)
        val previous = preferences.getString("appearance", null)
        preferences.edit().putString("appearance", "LIGHT").commit()
        try {
            var background = Color.Unspecified
            var contentColor = Color.Unspecified
            var expectedOnBackground = Color.Unspecified
            compose.setContent {
                OliveTheme {
                    val color = MaterialTheme.colorScheme.background
                    val onBackground = MaterialTheme.colorScheme.onBackground
                    val localContent = LocalContentColor.current
                    SideEffect {
                        background = color
                        expectedOnBackground = onBackground
                        contentColor = localContent
                    }
                    AppearancePullChain()
                }
            }
            compose.onNodeWithTag("appearance_pull_chain").assertIsOff()
            val light = compose.runOnIdle { background }
            compose.onNodeWithTag("appearance_pull_chain").performClick().assertIsOn()
            compose.runOnIdle {
                assertNotEquals(light, background)
                assertNotEquals(Color.Black, contentColor)
                assertEquals(expectedOnBackground, contentColor)
                assertEquals("DARK", preferences.getString("appearance", null))
            }
            compose.onNodeWithTag("appearance_pull_chain").performClick().assertIsOff()
            compose.runOnIdle {
                assertEquals("LIGHT", preferences.getString("appearance", null))
            }
        } finally {
            preferences.edit().apply {
                if (previous == null) remove("appearance") else putString("appearance", previous)
            }.commit()
        }
    }
}
