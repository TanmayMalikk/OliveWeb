package com.olive.app.ui.shared

import android.content.res.Resources
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Shapes
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.olive.app.BuildConfig
import com.olive.app.R
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance

/**
 * Rounds card corners with a smooth join between the curve and each straight edge.
 *
 * @param radius The corner radius in density-independent pixels.
 * @return A shape that uses the supplied corner radius with smooth joins.
 */
internal fun oliveCorners(radius: Dp): CornerBasedShape {
    val corner = CornerSize(radius)
    return OliveCorners(corner, corner, corner, corner)
}

internal val OlivePill: CornerBasedShape = CornerSize(50).let { OliveCorners(it, it, it, it) }

private class OliveCorners(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {
    /**
     * Creates a copy of this shape with the specified corner sizes.
     *
     * @param topStart The corner size at the logical start of the top edge.
     * @param topEnd The corner size at the logical end of the top edge.
     * @param bottomEnd The corner size at the logical end of the bottom edge.
     * @param bottomStart The corner size at the logical start of the bottom edge.
     * @return A new shape with the specified corner sizes.
     */
    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): CornerBasedShape = OliveCorners(topStart, topEnd, bottomEnd, bottomStart)

    /**
     * Creates an [Outline] of this shape for the given size and corner radii.
     *
     * @param size The size of the available drawing area in pixels.
     * @param topStart The corner size at the logical start of the top edge.
     * @param topEnd The corner size at the logical end of the top edge.
     * @param bottomEnd The corner size at the logical end of the bottom edge.
     * @param bottomStart The corner size at the logical start of the bottom edge.
     * @param layoutDirection The direction used to resolve logical start and end corners.
     * @return The outline for the resolved size and layout direction.
     */
    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        if (topStart + topEnd + bottomEnd + bottomStart == 0f) {
            return Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
        }
        val limit = minOf(size.width, size.height) / 2f
        val ltr = layoutDirection == LayoutDirection.Ltr
        val tl = (if (ltr) topStart else topEnd).coerceAtMost(limit)
        val tr = (if (ltr) topEnd else topStart).coerceAtMost(limit)
        val br = (if (ltr) bottomEnd else bottomStart).coerceAtMost(limit)
        val bl = (if (ltr) bottomStart else bottomEnd).coerceAtMost(limit)
        val w = size.width
        val h = size.height
        return Outline.Generic(Path().apply {
            moveTo(tl, 0f)
            lineTo(w - tr, 0f)
            cubicTo(w - .64f * tr, 0f, w - .32f * tr, 0f, w - .16f * tr, .16f * tr)
            cubicTo(w, .32f * tr, w, .64f * tr, w, tr)
            lineTo(w, h - br)
            cubicTo(w, h - .64f * br, w, h - .32f * br, w - .16f * br, h - .16f * br)
            cubicTo(w - .32f * br, h, w - .64f * br, h, w - br, h)
            lineTo(bl, h)
            cubicTo(.64f * bl, h, .32f * bl, h, .16f * bl, h - .16f * bl)
            cubicTo(0f, h - .32f * bl, 0f, h - .64f * bl, 0f, h - bl)
            lineTo(0f, tl)
            cubicTo(0f, .64f * tl, 0f, .32f * tl, .16f * tl, .16f * tl)
            cubicTo(.32f * tl, 0f, .64f * tl, 0f, tl, 0f)
            close()
        })
    }
}

// Olive branch splash and unlock canvas illustration palette.
internal val BranchBarkDark = Color(0xFF5D4037)
internal val BranchBarkMid = Color(0xFF6B583E)
internal val BranchBarkLight = Color(0xFF7A6B48)
internal val LeafRippleOlive = Color(0xFF6B8E23)
internal val LeafBodyDark = Color(0xFF556B2F)
internal val LeafBodyMid = Color(0xFF6E8B3D)
internal val LeafBodyLight = Color(0xFF8F9E6D)
internal val LeafShadowTint = Color(0x66334411)
internal val FruitHighlight = Color(0xFF7A933B)
internal val FruitMid = Color(0xFF4A6223)
internal val FruitShadow = Color(0xFF2C3E14)

private val materialType = Typography()

// Keep metadata legible and allow the system font scale to apply to every style.
internal val OliveTypography = materialType.copy(
    displayLarge = materialType.displayLarge.copy(lineBreak = LineBreak.Heading, fontFeatureSettings = "tnum"),
    displayMedium = materialType.displayMedium.copy(lineBreak = LineBreak.Heading, fontFeatureSettings = "tnum"),
    displaySmall = materialType.displaySmall.copy(lineBreak = LineBreak.Heading, fontFeatureSettings = "tnum"),
    headlineLarge = materialType.headlineLarge.copy(lineBreak = LineBreak.Heading, fontFeatureSettings = "tnum"),
    headlineMedium = materialType.headlineMedium.copy(lineBreak = LineBreak.Heading, fontFeatureSettings = "tnum"),
    headlineSmall = materialType.headlineSmall.copy(lineBreak = LineBreak.Heading, fontFeatureSettings = "tnum"),
    titleLarge = materialType.titleLarge.copy(lineBreak = LineBreak.Heading),
    labelLarge = materialType.labelLarge.copy(fontFeatureSettings = "tnum"),
    bodySmall = materialType.bodySmall.copy(fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = materialType.labelMedium.copy(fontSize = 14.sp, lineHeight = 20.sp, fontFeatureSettings = "tnum"),
    labelSmall = materialType.labelSmall.copy(
        fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum",
    ),
)

private val oliveShapes = Shapes(
    small = oliveCorners(12.dp),
    medium = oliveCorners(16.dp),
    large = oliveCorners(22.dp),
    extraLarge = oliveCorners(32.dp),
)

internal object OliveLight {
// Core Olive brand and surface palette used across covers and the private Safe App.
    val OliveGreen = Color(0xFF354E2C)
    val Ink = Color(0xFF253322)
    val Cream = Color(0xFFFAF9F5)
    val Muted = Color(0xFF39492D)
    val Paper = Color.White
    val PaleOlive = Color(0xFFE3EEDB)
    val WarmWhite = Color(0xFFEEF2E8)
    val LightSage = Color(0xFFDBE8D4)
    val SageGreen = Color(0xFFCDE0C3)
    val SoftGray = Color(0xFFD6D9CD)
    val OliveOutline = Color(0xFF5D6952)
    val OliveDivider = Color(0xFF68745F)
    val OliveDarkDivider = Color(0xFF869A7D)
    val OliveError = Color(0xFF7A221E)
    val OliveErrorContainer = Color(0xFFFFE8E5)
    val DarkOlive = Color(0xFF314B28)
    val DarkSageSurface = Color(0xFF40563A)
    val MossGreen = Color(0xFF55622C)
    val OliveBrown = Color(0xFF7A5326)

// Scrollbar track and thumb colors for scrollable lists and grids.
    val ScrollTrack = Color(0x24354E2C)
    val ScrollThumb = Color(0xB3354E2C)

// Olive Fitness cover and nutrition/activity chart palette.
    val FitnessBackground = Cream
    val FitnessSurface = Paper
    val FitnessAccent = OliveGreen
    val FitnessText = Ink
    val FitnessSubtle = Muted
    val FitnessHeroEnd = Color(0xFF425A36)
    val FitnessWarmCard = Color(0xFFF1F3E9)
    val FitnessDarkCard = Color(0xFF263722)
    val FitnessStopRed = Color(0xFF8A453E)
    val DistanceGreen = Color(0xFF426230)
    val BurnedOrange = Color(0xFF8B421B)
    val EatenBrown = Color(0xFF6B5134)
    val ProteinGreen = Color(0xFF45613C)
    val ProteinLime = Color(0xFFA7CA65)
    val CarbohydrateGold = Color(0xFF745611)
    val CarbohydrateBlue = Color(0xFF53BBD8)
    val FatPlum = Color(0xFF784F69)
    val FatPlumLight = Color(0xFFDDA8C9)

// Messaging, friend list, and voice call screen palette.
    val ChatPageBackground = Color(0xFFF8F7F1)
    val ChatIncomingBubble = Color(0xFFF0F2E8)
    val ChatSentBubble = Color(0xFF354E2C)
    val ChatBorder = OliveDivider
    val ChatDangerRed = Color(0xFF92362F)
    val OnlineIndicatorGreen = Color(0xFF5FD68E)
    val SoftCardSurface = Color(0xFFF3F6F0)
    val WarmBannerYellow = Color(0xFFFFF7E1)
    val CallBackground = Color(0xFF172219)
    val CallControlBackground = Color(0xFF2B382D)
    val CallGreen = Color(0xFF4C7B40)
    val CallRed = Color(0xFFA6322E)
    val CameraControlScrim = CallBackground.copy(alpha = .88f)

// Dashboard cards, badges, and private note surfaces.
    val CardTintEnabled = Color(0xFFE7EEE0)
    val CardSoftMint = Color(0xFFF0F4EC)
    val IconBadgeEnabled = Color(0xFFDDE7D6)
    val NotePaperCream = Color(0xFFFFFDF4)
    val IncidentPaper = Color(0xFFF8E7CE)
    val IncidentAccent = Color(0xFF68451F)
    val NoteTagMint = Color(0xFFE7EDE2)
    val NoteMutedSurface = Color(0xFFF5F3EC)

}

internal val LocalOliveDark = staticCompositionLocalOf { false }

internal val OliveGreen = OliveLight.OliveGreen
internal val Ink: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFECEDEE) else OliveLight.Ink
internal val Cream: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF17181A) else OliveLight.Cream
internal val Muted: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFCDD0D4) else OliveLight.Muted
internal val Paper = OliveLight.Paper
internal val ElevatedPaper: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF202225) else OliveLight.Paper
internal val RaisedPaper: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.Paper
internal val PaleOlive: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.PaleOlive
internal val WarmWhite: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF202225) else OliveLight.WarmWhite
internal val LightSage: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF303338) else OliveLight.LightSage
internal val SageGreen: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF363A40) else OliveLight.SageGreen
internal val SoftGray: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF4A4E55) else OliveLight.SoftGray
internal val OliveOutline: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFADB1B8) else OliveLight.OliveOutline
internal val OliveDivider: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFA0A5AE) else OliveLight.OliveDivider
internal val OliveDarkDivider = OliveLight.OliveDarkDivider
internal val OliveError: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFFFB4AB) else OliveLight.OliveError
// Used as foreground on camera/call/sent-message dark surfaces. Material errorContainer has its own dark role.
internal val OliveErrorContainer = OliveLight.OliveErrorContainer
internal val DarkOlive: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFB4D5A1) else OliveLight.DarkOlive
internal val DarkSageSurface = OliveLight.DarkSageSurface
internal val MossGreen: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFB0C876) else OliveLight.MossGreen
internal val OliveBrown: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFDCB88F) else OliveLight.OliveBrown
internal val ScrollTrack: Color
    @Composable get() = if (LocalOliveDark.current) Color(0x28EDF1EB) else OliveLight.ScrollTrack
internal val ScrollThumb: Color
    @Composable get() = if (LocalOliveDark.current) Color(0x99ADD499) else OliveLight.ScrollThumb
internal val FitnessBackground: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF17181A) else OliveLight.FitnessBackground
internal val FitnessSurface: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF202225) else OliveLight.FitnessSurface
internal val FitnessAccent: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFB4D5A1) else OliveLight.FitnessAccent
internal val FitnessText: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFECEDEE) else OliveLight.FitnessText
internal val FitnessSubtle: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFCDD0D4) else OliveLight.FitnessSubtle
internal val FitnessHeroEnd = OliveLight.FitnessHeroEnd
internal val FitnessWarmCard: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.FitnessWarmCard
internal val FitnessDarkCard = OliveLight.FitnessDarkCard
internal val FitnessStopRed = OliveLight.FitnessStopRed
internal val DistanceGreen: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFB4D5A1) else OliveLight.DistanceGreen
internal val BurnedOrange: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFFFB585) else OliveLight.BurnedOrange
internal val EatenBrown: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF93D5E8) else OliveLight.EatenBrown
internal val ProteinGreen: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFB4D5A1) else OliveLight.ProteinGreen
internal val ProteinLime = OliveLight.ProteinLime
internal val CarbohydrateGold: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFEED88F) else OliveLight.CarbohydrateGold
internal val CarbohydrateBlue = OliveLight.CarbohydrateBlue
internal val FatPlum: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFF0C0DC) else OliveLight.FatPlum
internal val FatPlumLight = OliveLight.FatPlumLight
internal val ChatPageBackground: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF17181A) else OliveLight.ChatPageBackground
internal val ChatIncomingBubble: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.ChatIncomingBubble
internal val ChatSentBubble = OliveLight.ChatSentBubble
internal val ChatBorder: Color
    @Composable get() = OliveDivider
internal val ChatDangerRed: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFFFB4AB) else OliveLight.ChatDangerRed
internal val OnlineIndicatorGreen = OliveLight.OnlineIndicatorGreen
internal val SoftCardSurface: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF202225) else OliveLight.SoftCardSurface
internal val WarmBannerYellow: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF2B2D30) else OliveLight.WarmBannerYellow
internal val CallBackground = OliveLight.CallBackground
internal val CallControlBackground = OliveLight.CallControlBackground
internal val CallGreen = OliveLight.CallGreen
internal val CallRed = OliveLight.CallRed
internal val CameraControlScrim = OliveLight.CameraControlScrim
internal val CardTintEnabled: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.CardTintEnabled
internal val CardSoftMint: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF202225) else OliveLight.CardSoftMint
internal val IconBadgeEnabled: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF363A40) else OliveLight.IconBadgeEnabled
internal val NotePaperCream: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF1A2219) else OliveLight.NotePaperCream
internal val IncidentPaper: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF2B2D30) else OliveLight.IncidentPaper
internal val IncidentAccent: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFF2CA93) else OliveLight.IncidentAccent
internal val NoteTagMint: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.NoteTagMint
internal val NoteMutedSurface: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.NoteMutedSurface

internal val oliveLightColors = lightColorScheme(
    primary = OliveLight.OliveGreen, onPrimary = Paper,
    primaryContainer = OliveLight.PaleOlive, onPrimaryContainer = OliveLight.Ink,
    secondary = OliveLight.OliveGreen, onSecondary = Paper,
    secondaryContainer = OliveLight.PaleOlive, onSecondaryContainer = OliveLight.Ink,
    tertiary = OliveLight.DarkOlive, onTertiary = Paper,
    tertiaryContainer = OliveLight.LightSage, onTertiaryContainer = OliveLight.Ink,
    background = OliveLight.Cream, onBackground = OliveLight.Ink,
    surface = OliveLight.Cream, onSurface = OliveLight.Ink,
    surfaceVariant = OliveLight.WarmWhite, onSurfaceVariant = OliveLight.Muted,
    surfaceContainerLowest = Paper, surfaceContainerLow = OliveLight.CardTintEnabled,
    surfaceContainer = OliveLight.WarmWhite, surfaceContainerHigh = OliveLight.LightSage,
    surfaceContainerHighest = OliveLight.PaleOlive, surfaceTint = OliveGreen,
    outline = OliveLight.OliveOutline, outlineVariant = OliveLight.OliveDivider,
    inverseSurface = OliveLight.Ink, inverseOnSurface = OliveLight.Cream, inversePrimary = OliveLight.SageGreen,
    error = OliveLight.OliveError, onError = Paper,
    errorContainer = OliveLight.OliveErrorContainer, onErrorContainer = OliveLight.OliveError,
)

internal val oliveDarkColors = androidx.compose.material3.darkColorScheme(
    primary = Color(0xFFB4D5A1), onPrimary = Color(0xFF15220E),
    primaryContainer = Color(0xFF272A2E), onPrimaryContainer = Color(0xFFECEDEE),
    secondary = Color(0xFFCDD0D4), onSecondary = Color(0xFF15220E),
    secondaryContainer = Color(0xFF303338), onSecondaryContainer = Color(0xFFECEDEE),
    tertiary = Color(0xFFB4D5A1), onTertiary = Color(0xFF15220E),
    tertiaryContainer = Color(0xFF2B2D30), onTertiaryContainer = Color(0xFFECEDEE),
    background = Color(0xFF17181A), onBackground = Color(0xFFECEDEE),
    surface = Color(0xFF17181A), onSurface = Color(0xFFECEDEE),
    surfaceVariant = Color(0xFF272A2E), onSurfaceVariant = Color(0xFFCDD0D4),
    surfaceContainerLowest = Color(0xFF121315), surfaceContainerLow = Color(0xFF1C1E21),
    surfaceContainer = Color(0xFF202225), surfaceContainerHigh = Color(0xFF272A2E),
    surfaceContainerHighest = Color(0xFF303338), surfaceTint = Color(0xFFB4D5A1),
    outline = Color(0xFFADB1B8), outlineVariant = Color(0xFFA0A5AE),
    inverseSurface = Color(0xFFECEDEE), inverseOnSurface = Color(0xFF17181A), inversePrimary = OliveLight.OliveGreen,
    error = Color(0xFFFFB4AB), onError = Color(0xFF3B0B07),
    errorContainer = Color(0xFF4C1F1C), onErrorContainer = Color(0xFFFFDAD5),
)

/**
 * Applies the Olive Material theme and minimum touch target size to the supplied content.
 *
 * @param content Composable content lambda rendered inside this container.
 */
@Composable
internal fun OliveTheme(content: @Composable () -> Unit) {
    val mode = rememberAppearanceMode()
    val dark = mode.isDark(androidx.compose.foundation.isSystemInDarkTheme())
    val colors = if (dark) oliveDarkColors else oliveLightColors
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 48.dp, LocalOliveDark provides dark) {
        MaterialTheme(colorScheme = colors, typography = OliveTypography, shapes = oliveShapes) {
            CompositionLocalProvider(LocalContentColor provides colors.onBackground, content = content)
        }
    }
}

private val OliveCardElevation: CardElevation
    @Composable get() = CardDefaults.cardElevation(
        defaultElevation = 2.dp, pressedElevation = 0.dp, focusedElevation = 2.dp, hoveredElevation = 3.dp,
    )

private val OliveOutlinedElevation: CardElevation
    @Composable get() = CardDefaults.outlinedCardElevation(
        defaultElevation = 1.dp, pressedElevation = 0.dp, focusedElevation = 1.dp, hoveredElevation = 2.dp,
    )

/**
 * Renders a static elevated card.
 *
 * @param modifier The Compose modifier applied to the component.
 * @param shape The shape used to draw the component.
 * @param colors The colors for the control's visual states.
 * @param elevation The elevation used for the component's shadow or surface treatment.
 * @param border The optional stroke drawn around the component.
 * @param content The composable content to render inside the component.
 */
@Composable
internal fun OliveCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = OliveCardElevation,
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val resolvedBorder = border ?: if (LocalOliveDark.current) BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.28f)) else null
    androidx.compose.material3.Card(modifier, shape, colors.withOliveContrast(scheme), elevation, resolvedBorder, content)
}

/**
 * Renders a clickable elevated card with themed press animations.
 *
 * @param onClick Runs when the user activates the control.
 * @param modifier The Compose modifier applied to the component.
 * @param enabled Whether the control or feature is enabled.
 * @param shape The shape used to draw the component.
 * @param colors The colors for the control's visual states.
 * @param elevation The elevation used for the component's shadow or surface treatment.
 * @param border The optional stroke drawn around the component.
 * @param interactionSource The source that reports press and focus interactions.
 * @param content The composable content to render inside the component.
 */
@Composable
internal fun OliveCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.large,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = OliveCardElevation,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = rememberOliveInteraction(interactionSource)
    val scheme = MaterialTheme.colorScheme
    val resolvedBorder = border ?: if (LocalOliveDark.current) BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.28f)) else null
    androidx.compose.material3.Card(
        onClick, modifier.olivePress(source, enabled, depth = .018f), enabled, shape,
        colors.withOliveContrast(scheme), elevation, resolvedBorder, source, content,
    )
}

/**
 * Renders a static outlined card.
 *
 * @param modifier The Compose modifier applied to the component.
 * @param shape The shape used to draw the component.
 * @param colors The colors for the control's visual states.
 * @param elevation The elevation used for the component's shadow or surface treatment.
 * @param border The optional stroke drawn around the component.
 * @param content The composable content to render inside the component.
 */
@Composable
internal fun OliveOutlinedCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    colors: CardColors = CardDefaults.outlinedCardColors(),
    elevation: CardElevation = OliveOutlinedElevation,
    border: BorderStroke = CardDefaults.outlinedCardBorder(),
    content: @Composable ColumnScope.() -> Unit,
) {
    androidx.compose.material3.OutlinedCard(modifier, shape, colors.withOliveContrast(MaterialTheme.colorScheme), elevation, border, content)
}

/**
 * Renders a clickable outlined card with themed press animations.
 *
 * @param onClick Runs when the user activates the control.
 * @param modifier The Compose modifier applied to the component.
 * @param enabled Whether the control or feature is enabled.
 * @param shape The shape used to draw the component.
 * @param colors The colors for the control's visual states.
 * @param elevation The elevation used for the component's shadow or surface treatment.
 * @param border The optional stroke drawn around the component.
 * @param interactionSource The source that reports press and focus interactions.
 * @param content The composable content to render inside the component.
 */
@Composable
internal fun OliveOutlinedCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.large,
    colors: CardColors = CardDefaults.outlinedCardColors(),
    elevation: CardElevation = OliveOutlinedElevation,
    border: BorderStroke = CardDefaults.outlinedCardBorder(enabled),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = rememberOliveInteraction(interactionSource)
    androidx.compose.material3.OutlinedCard(
        onClick, modifier.olivePress(source, enabled, depth = .018f), enabled, shape,
        colors.withOliveContrast(MaterialTheme.colorScheme), elevation, border, source, content,
    )
}

/**
 * Adds the same press feedback to custom dashboard tiles.
 *
 * @param onClick Runs when the user activates the control.
 * @param modifier The Compose modifier applied to the component.
 * @param enabled Whether the control or feature is enabled.
 * @param shape The shape used to draw the component.
 * @param color The base color to draw.
 * @param contentColor The color inherited by text and icons in the content.
 * @param border The optional stroke drawn around the component.
 * @param tonalElevation The tonal elevation applied to the Material surface.
 * @param content The composable content to render inside the component.
 */
@Composable
internal fun OliveActionSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    border: BorderStroke? = null,
    tonalElevation: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val source = rememberOliveInteraction()
    val pressed by source.collectIsPressedAsState()
    val shadow by animateDpAsState(
        if (enabled && !pressed) 3.dp else 0.dp,
        label = "Olive tile elevation",
    )
    Surface(
        onClick = onClick,
        modifier = modifier.olivePress(source, enabled, depth = .018f),
        enabled = enabled,
        shape = shape,
        color = color,
        contentColor = readableOliveContent(color, contentColor),
        tonalElevation = tonalElevation,
        shadowElevation = shadow,
        border = border,
        interactionSource = source,
        content = content,
    )
}

/**
 * Moves the artwork on press while leaving the layout and touch bounds in place.
 *
 * @receiver The modifier chain to extend.
 * @param source The interaction source whose press events are observed.
 * @param enabled Whether to show press feedback.
 * @param depth The distance the component moves while pressed.
 * @return The modifier chain with press feedback added when enabled.
 */
@Composable
internal fun Modifier.olivePress(
    source: MutableInteractionSource,
    enabled: Boolean = true,
    depth: Float = .035f,
): Modifier {
    if (!enabled) return this

    val touchSource = remember { MutableInteractionSource() }
    val touchPressed = rememberOlivePressFeedback(touchSource)
    val controlPressed = rememberOlivePressFeedback(source)
    val pressed = touchPressed.value || controlPressed.value
    val movement = animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = if (pressed) snap() else tween(120),
        label = "Olive press",
    )

    // Listen on the initial pass so scrolling containers can still delay or cancel the actual click.
    return pointerInput(touchSource) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val press = PressInteraction.Press(down.position)
            touchSource.tryEmit(press)
            var released = false
            try {
                released = waitForUpOrCancellation(PointerEventPass.Initial) != null
            } finally {
                touchSource.tryEmit(if (released) PressInteraction.Release(press) else PressInteraction.Cancel(press))
            }
        }
    }.drawWithContent {
        val amount = if (touchPressed.value || controlPressed.value) 1f else movement.value
        if (amount == 0f) {
            drawContent()
        } else {
            translate(top = 1.dp.toPx() * amount) {
                val factor = 1f - depth * amount
                scale(factor, factor) { this@drawWithContent.drawContent() }
            }
        }
    }
}

/**
 * Keeps a quick tap visible for a few frames, even when down and up arrive together.
 *
 * @param source The interaction source whose press events are observed.
 * @return Observable state indicating whether the pressed visual should be shown.
 */
@Composable
private fun rememberOlivePressFeedback(source: MutableInteractionSource): State<Boolean> {
    val pressed = remember(source) { mutableStateOf(false) }
    LaunchedEffect(source) {
        source.interactions.filterIsInstance<PressInteraction>().collectLatest { event ->
            when (event) {
                is PressInteraction.Press -> pressed.value = true
                is PressInteraction.Release -> {
                    delay(55)
                    pressed.value = false
                }
                is PressInteraction.Cancel -> pressed.value = false
            }
        }
    }
    return pressed
}

/**
 * Remembers a mutable interaction source or falls back to an existing instance.
 *
 * @param source Optional supplied interaction source.
 * @return The resolved mutable interaction source.
 */
@Composable
internal fun rememberOliveInteraction(source: MutableInteractionSource? = null): MutableInteractionSource =
    source ?: remember { MutableInteractionSource() }

/**
 * Tracks the current destination only. Canceling the gesture leaves its navigation state intact.
 *
 * @param enabled Whether this destination handles the system back gesture.
 * @param preview Whether to update the visual preview during the back gesture.
 * @param onBack Runs after the back gesture completes.
 * @return Observable progress of the predictive-back gesture.
 */
@Composable
internal fun rememberOliveBack(
    enabled: Boolean = true,
    preview: Boolean = true,
    onBack: () -> Unit,
): State<Float> {
    val progress = remember { mutableFloatStateOf(0f) }
    PredictiveBackHandler(enabled) { events ->
        try {
            events.collect { if (preview) progress.floatValue = it.progress }
            onBack()
        } finally {
            progress.floatValue = 0f
        }
    }
    return progress
}

/**
 * Provides movement without exposing the content behind this destination.
 *
 * @receiver The modifier chain to extend.
 * @param progress The current progress of the back gesture.
 * @return The modifier chain with the back-gesture visual effect applied.
 */
internal fun Modifier.oliveBackPreview(progress: State<Float>): Modifier = graphicsLayer {
    val scale = 1f - progress.value * 0.045f
    scaleX = scale
    scaleY = scale
}

/**
 * Animates the arriving destination without retaining a second copy of outgoing content.
 *
 * @param route The route identity used to restart the entrance animation.
 * @param back The predictive-back progress used to draw the route preview.
 * @param content The composable content to render inside the component.
 */
@Composable
internal fun OliveRouteEntrance(route: Any, back: State<Float>, content: @Composable () -> Unit) {
    val opacity = remember(route) { Animatable(0f) }
    LaunchedEffect(opacity) { opacity.animateTo(1f, tween(160)) }
    Box(Modifier.fillMaxSize().oliveBackPreview(back).graphicsLayer { alpha = opacity.value }) {
        content()
    }
}

internal val LocalOliveUndo = staticCompositionLocalOf<(String, () -> Unit) -> Unit> { { _, _ -> } }

/**
 * Offers one undo action for the current account and destination.
 *
 * @param scopeKey The value used to reset state when the scope changes.
 * @param enabled Whether the undo affordance can be shown.
 * @param bottomClearance The space reserved below the content for inset or overlay controls.
 * @param content The composable content to render inside the component.
 */
@Composable
internal fun OliveUndoOverlay(
    scopeKey: Any?,
    enabled: Boolean,
    bottomClearance: Dp = 12.dp,
    content: @Composable () -> Unit,
) {
    val host = remember(scopeKey) { SnackbarHostState() }
    val actionLabel = stringResource(R.string.undo_action)
    var pending by remember(scopeKey) { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    LaunchedEffect(scopeKey, pending, enabled) {
        val action = pending ?: return@LaunchedEffect
        if (enabled && host.showSnackbar(
                action.first, actionLabel, withDismissAction = true, duration = SnackbarDuration.Long,
            ) == SnackbarResult.ActionPerformed
        ) action.second()
        pending = null
    }
    CompositionLocalProvider(LocalOliveUndo provides { message, action ->
        if (enabled) pending = message to action
    }) {
        Box(Modifier.fillMaxSize()) {
            content()
            if (enabled) SnackbarHost(
                host,
                Modifier.align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 12.dp, end = 12.dp, bottom = bottomClearance),
            )
        }
    }
}

internal object OlivePrivateLayout {
    val ScreenPadding = 20.dp
    val SectionSpacing = 24.dp
    val GroupShape = oliveCorners(32.dp)
    val HeaderActionSize = 50.dp
    val FloatingActionClearance = 88.dp
}

private val defaultTypography = OliveTypography
private val privateTypography = defaultTypography.copy(
    displaySmall = defaultTypography.displaySmall.copy(
        fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold
    ),
    headlineSmall = defaultTypography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = defaultTypography.titleLarge.copy(
        fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold
    ),
    titleMedium = defaultTypography.titleMedium.copy(fontSize = 18.sp, lineHeight = 24.sp),
)

/**
 * Opt in from private screens so covers and role portals retain their own appearance.
 *
 * @param content Composable content lambda rendered inside this container.
 */
@Composable
internal fun OlivePrivateDesign(content: @Composable () -> Unit) {
    val dark = LocalOliveDark.current
    val inheritedColors = MaterialTheme.colorScheme
    val colors = inheritedColors.copy(
        tertiary = inheritedColors.secondary,
        onTertiary = inheritedColors.onSecondary,
        tertiaryContainer = inheritedColors.secondaryContainer,
        onTertiaryContainer = inheritedColors.onSecondaryContainer,
        surfaceContainer = if (dark) inheritedColors.surfaceContainer else inheritedColors.surfaceContainerLowest,
        surfaceContainerHigh = if (dark) inheritedColors.surfaceContainerHigh else CardTintEnabled,
        surfaceContainerHighest = if (dark) inheritedColors.surfaceContainerHighest else PaleOlive,
        outlineVariant = OliveDivider,
    )
    MaterialTheme(
        colorScheme = colors,
        typography = privateTypography,
        shapes = MaterialTheme.shapes.copy(extraLarge = OlivePrivateLayout.GroupShape),
        content = content,
    )
}

/**
 * Displays the floating control that lets the user leave the private area.
 *
 * @param onClick Callback invoked when the control is activated.
 * @param modifier Compose modifier applied to the root layout.
 * @param compact Whether the layout should render in compact phone sizing.
 */
@Composable
internal fun FloatingQuickExit(onClick: () -> Unit, modifier: Modifier = Modifier, compact: Boolean = false) {
    val label = stringResource(R.string.a11y_quick_exit)
    val shape = OlivePill
    val source = rememberOliveInteraction()
    val dark = LocalOliveDark.current
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier.olivePress(source).border(1.dp, if (dark) MaterialTheme.colorScheme.outline else SageGreen, shape)
            .walkthroughTarget("quick_exit")
            .testTag("quick_exit").semantics { contentDescription = label },
        expanded = !compact,
        shape = shape,
        interactionSource = source,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp, pressedElevation = 1.dp),
        containerColor = if (dark) Color(0xFF2B4224) else OliveGreen,
        contentColor = Paper,
        icon = { Icon(Icons.Outlined.Close, contentDescription = null) },
        text = { Text(stringResource(R.string.quick_exit), Modifier.clearAndSetSemantics {}) },
    )
}

/**
 * Renders the app version footer composable.
 */
@Composable
internal fun AppVersionFooter() {
    Text(
        stringResource(R.string.app_update_version, BuildConfig.VERSION_NAME),
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

/**
 * Reads the first Android system language, even when Olive has no matching strings.
 *
 * @return The first Android system locale, or the default locale if the list is empty.
 */
@Composable
internal fun systemLocale(): Locale = remember(LocalConfiguration.current) {
    Resources.getSystem().configuration.locales[0] ?: Locale.getDefault()
}

/** Disabled fields remain readable. The disabled state is conveyed by their surface and semantics. */
@Composable
internal fun oliveTextFieldColors() = OutlinedTextFieldDefaults.colors(
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    disabledBorderColor = MaterialTheme.colorScheme.outline,
    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    disabledSupportingTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
)
