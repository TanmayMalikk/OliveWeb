package com.olive.app

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.olive.app.data.account.DeliveryAddress
import com.olive.app.data.location.AddressSuggestion
import com.olive.app.ui.shared.AddressAutocomplete
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OnboardingAddressInputTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun keyboardFocusLossKeepsTheAddressSelectable() {
        val address = mutableStateOf(DeliveryAddress())
        val resolved = DeliveryAddress(line1 = "123 Main Street", city = "Edmonton")
        lateinit var focus: FocusManager
        compose.setContent {
            focus = LocalFocusManager.current
            MaterialTheme { Column {
                AddressAutocomplete(current = address.value, label = "Address", onChange = { address.value = it },
                    configured = true, autocomplete = { _, _ ->
                        listOf(AddressSuggestion("result", "123 Main Street", "Edmonton", resolved))
                    })
            } }
        }
        compose.onNodeWithTag("address_line1").performTextInput("123")
        compose.waitUntil(5000) { compose.onAllNodesWithText("123 Main Street").fetchSemanticsNodes().isNotEmpty() }
        compose.runOnIdle { focus.clearFocus(force = true) }
        compose.onNodeWithText("123 Main Street").assertExists().performClick()
        compose.runOnIdle { assertEquals(resolved, address.value) }
    }
}
