package com.olive.app.ui.users.shared.walkthrough

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

internal data class WalkthroughCoachmarkColors(
    val container: Color,
    val content: Color,
    val outline: Color,
    val action: Color,
    val onAction: Color,
    val highlight: Color,
)

/** Bind the overlay's surfaces and foregrounds as pairs, rather than mixing theme and fixed colors. */
internal fun walkthroughCoachmarkColors(scheme: ColorScheme, dark: Boolean) = WalkthroughCoachmarkColors(
    container = if (dark) scheme.surfaceContainerHigh else scheme.primary,
    content = if (dark) scheme.onSurface else scheme.onPrimary,
    outline = if (dark) scheme.outline else scheme.onPrimary,
    action = if (dark) scheme.primary else scheme.onPrimary,
    onAction = if (dark) scheme.onPrimary else scheme.primary,
    highlight = scheme.primary,
)
