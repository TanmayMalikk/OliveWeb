package com.olive.app.ui.shared

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CardColors
import androidx.compose.material3.IconButtonColors
import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class OliveComponentContrastTest {
    @Test fun mismatchedForegroundsAreRepairedAndReadableBrandColorsArePreserved() {
        assertEquals(Color.White, readableOliveContent(OliveLight.OliveGreen, Color.White))
        for (red in listOf(0f, .25f, .5f, .75f, 1f)) {
            for (green in listOf(0f, .25f, .5f, .75f, 1f)) {
                for (blue in listOf(0f, .25f, .5f, .75f, 1f)) {
                    val background = Color(red, green, blue)
                    for (preferred in listOf(Color.White, Color.Black, OliveLight.OliveGreen)) {
                        val foreground = readableOliveContent(background, preferred)
                        assertTrue("Unreadable component colors", oliveContrastRatio(foreground, background) >= 4.5f)
                    }
                }
            }
        }
        // Transparent controls inherit their actual parent; do not assume an unrelated surface.
        assertEquals(Color.White, readableOliveContent(Color.Transparent, Color.White))
    }

    @Test fun disabledButtonsCardsAndIconsRemainReadableInBothThemes() {
        for (scheme in listOf(oliveLightColors, oliveDarkColors)) {
            val button = ButtonColors(scheme.primary, Color.White, Color.Transparent, Color.Gray).withOliveContrast(scheme)
            val card = CardColors(scheme.primary, Color.White, Color.Transparent, Color.Gray).withOliveContrast(scheme)
            val icon = IconButtonColors(scheme.primary, Color.White, Color.Transparent, Color.Gray).withOliveContrast(scheme)
            for ((foreground, background) in listOf(
                button.contentColor to button.containerColor, card.contentColor to card.containerColor,
                icon.contentColor to icon.containerColor,
                button.disabledContentColor to button.disabledContainerColor,
                card.disabledContentColor to card.disabledContainerColor,
                icon.disabledContentColor to icon.disabledContainerColor,
            )) assertTrue(oliveContrastRatio(foreground, background) >= 4.5f)
        }
    }
}
