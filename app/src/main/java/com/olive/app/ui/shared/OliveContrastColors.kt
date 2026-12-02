package com.olive.app.ui.shared

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CardColors
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.IconButtonColors
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance

internal fun oliveContrastRatio(foreground: Color, background: Color): Float {
    val a = foreground.compositeOver(background).luminance()
    val b = background.luminance()
    return (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
}

/** Preserve intentional colors when readable; repair mismatched opaque surface/foreground pairs. */
internal fun readableOliveContent(background: Color, preferred: Color): Color {
    if (background == Color.Unspecified || preferred == Color.Unspecified || background.alpha < 1f) return preferred
    if (oliveContrastRatio(preferred, background) >= 4.5f) return preferred
    return listOf(OliveLight.Ink, Color.White, Color.Black).maxBy { oliveContrastRatio(it, background) }
}

internal fun ButtonColors.withOliveContrast(scheme: ColorScheme) = copy(
    contentColor = readableOliveContent(containerColor, contentColor),
    disabledContainerColor = scheme.surfaceVariant,
    disabledContentColor = scheme.onSurfaceVariant,
)

internal fun CardColors.withOliveContrast(scheme: ColorScheme): CardColors {
    val resolvedContainer =
        if (containerColor == scheme.surface && scheme.background.luminance() < 0.2f) scheme.surfaceContainer
        else containerColor
    return copy(
        containerColor = resolvedContainer,
        contentColor = readableOliveContent(resolvedContainer, contentColor),
        disabledContainerColor = scheme.surfaceVariant,
        disabledContentColor = scheme.onSurfaceVariant,
    )
}

internal fun IconButtonColors.withOliveContrast(scheme: ColorScheme) = copy(
    contentColor = readableOliveContent(containerColor, contentColor),
    disabledContainerColor = scheme.surfaceVariant,
    disabledContentColor = scheme.onSurfaceVariant,
)
