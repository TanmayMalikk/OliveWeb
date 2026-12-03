package com.olive.app.ui.shared

import androidx.compose.material3.CardColors
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OliveContrastTest {
    @Test
    fun darkBackgroundAndSurfacesAreNeutralCharcoalWithGreenAccents() {
        for (color in listOf(oliveDarkColors.background, oliveDarkColors.surface, oliveDarkColors.surfaceContainer)) {
            val channels = listOf(color.red, color.green, color.blue)
            assertTrue("Dark surfaces must be neutral", channels.max() - channels.min() < .04f)
            assertTrue("Dark surfaces must stay dark", channels.max() < .2f)
        }
        assertTrue(oliveDarkColors.primary.green > oliveDarkColors.primary.red)
    }

    @Test
    fun themesKeepTextAndControlContrastAcrossColorVisionSimulations() {
        for (scheme in listOf(oliveLightColors, oliveDarkColors)) {
            val coachmark = com.olive.app.ui.users.shared.walkthrough.walkthroughCoachmarkColors(scheme, scheme == oliveDarkColors)
            val textPairs = listOf(
                coachmark.content to coachmark.container, coachmark.onAction to coachmark.action,
                scheme.onBackground to scheme.background, scheme.onSurface to scheme.surface,
                scheme.onSurfaceVariant to scheme.surfaceVariant, scheme.onPrimary to scheme.primary,
                scheme.onSecondary to scheme.secondary, scheme.onTertiary to scheme.tertiary,
                scheme.onPrimaryContainer to scheme.primaryContainer,
                scheme.onErrorContainer to scheme.errorContainer, scheme.error to scheme.surface,
                scheme.inverseOnSurface to scheme.inverseSurface, scheme.inversePrimary to scheme.inverseSurface,
            ) + listOf(scheme.surfaceContainerLowest, scheme.surfaceContainerLow, scheme.surfaceContainer,
                scheme.surfaceContainerHigh, scheme.surfaceContainerHighest).flatMap { surface ->
                listOf(scheme.onSurface to surface, scheme.onSurfaceVariant to surface, scheme.primary to surface)
            }
            for ((foreground, background) in textPairs) {
                assertSimContrast(foreground, background, 4.5, "Theme text")
            }
            for (surface in listOf(scheme.surface, scheme.primaryContainer,
                scheme.surfaceContainerHigh, scheme.surfaceContainerHighest)) for (outline in listOf(scheme.outline, scheme.outlineVariant)) {
                assertSimContrast(outline, surface, 3.0, "Theme outline")
            }
            assertEquals(scheme.primary, coachmark.highlight)
            assertSimContrast(coachmark.highlight, scheme.surface, 3.0, "Walkthrough highlight on surface")
            assertSimContrast(coachmark.highlight, scheme.surfaceContainerHighest, 3.0, "Walkthrough highlight on raised surface")
        }
    }

    @Test
    fun raisedSurfacesChartLegendsAndCallStatesPassColorVisionSimulations() {
        val lightSurfaces = listOf(
            OliveLight.Cream, OliveLight.Paper, OliveLight.WarmWhite, OliveLight.CardTintEnabled,
            OliveLight.PaleOlive, OliveLight.LightSage, OliveLight.SageGreen, OliveLight.FitnessWarmCard,
            OliveLight.SoftCardSurface, OliveLight.WarmBannerYellow, OliveLight.NotePaperCream,
            OliveLight.IncidentPaper, OliveLight.NoteTagMint, OliveLight.NoteMutedSurface,
            OliveLight.ChatIncomingBubble, OliveLight.IconBadgeEnabled,
        )
        val lightForegrounds = listOf(
            OliveLight.Ink, OliveLight.Muted, OliveLight.OliveGreen, OliveLight.DarkOlive,
            OliveLight.OliveError, OliveLight.ChatDangerRed, OliveLight.IncidentAccent,
            OliveLight.DistanceGreen, OliveLight.BurnedOrange, OliveLight.EatenBrown,
            OliveLight.ProteinGreen, OliveLight.CarbohydrateGold, OliveLight.FatPlum,
            OliveLight.MossGreen, OliveLight.OliveBrown,
        )
        for (surface in lightSurfaces) for (foreground in lightForegrounds) {
            assertSimContrast(foreground, surface, 4.5, "Light raised-surface text/legend")
        }

        val darkSurfaces = listOf(
            oliveDarkColors.surfaceContainerLowest, oliveDarkColors.surfaceContainerLow,
            oliveDarkColors.surfaceContainer, oliveDarkColors.surfaceContainerHigh,
            oliveDarkColors.surfaceContainerHighest, oliveDarkColors.primaryContainer,
            oliveDarkColors.secondaryContainer, oliveDarkColors.tertiaryContainer,
            OliveLight.FitnessDarkCard, Color(0xFF1A2219), Color(0xFF2B2219), Color(0xFF344032),
        )
        val darkForegrounds = listOf(
            Color(0xFFEDF1EB), Color(0xFFC7D1C3), Color(0xFFADD499), Color(0xFFFFB4AB),
            Color(0xFFFFB585), Color(0xFF93D5E8), Color(0xFFEED88F), Color(0xFFF0C0DC),
            Color(0xFFF2CA93), Color(0xFFB0C876), Color(0xFFDCB88F),
        )
        for (surface in darkSurfaces) for (foreground in darkForegrounds) {
            assertSimContrast(foreground, surface, 4.5, "Dark raised-surface text/legend")
        }

        assertSimContrast(Color(0xFFADD499), oliveDarkColors.surfaceContainerHighest, 4.5, "Active Fitness dark tab")
        assertSimContrast(oliveDarkColors.onSurfaceVariant, oliveDarkColors.surfaceContainerLow, 4.5, "Inactive Fitness dark tab")
        val liftedDarkCard = CardColors(
            containerColor = oliveDarkColors.surface,
            contentColor = oliveDarkColors.onSurface,
            disabledContainerColor = oliveDarkColors.surfaceVariant,
            disabledContentColor = oliveDarkColors.onSurfaceVariant,
        ).withOliveContrast(oliveDarkColors)
        assertEquals(oliveDarkColors.surfaceContainer, liftedDarkCard.containerColor)

        assertSimContrast(OliveLight.Paper, Color(0xFF2B4224), 4.5, "Dark FAB label/icon")
        assertSimContrast(Color(0xFFEDF1EB), Color(0xFF242D23), 4.5, "Support menu dark button text")
        assertSimContrast(Color(0xFFA9D095), Color(0xFF313E2E), 4.5, "Support menu dark icon badge")
        assertSimContrast(oliveDarkColors.outline, Color(0xFF242D23), 3.0, "Support menu dark button border")
        assertSimContrast(oliveDarkColors.onErrorContainer, Color(0xFF642925), 4.5, "Support emergency dark icon badge")
        assertSimContrast(OliveLight.OliveError, Color(0xFFFAD3CE), 4.5, "Support emergency light icon badge")
        assertSimContrast(Color(0xFFB7DC9F), Color(0xFF2F3E2C), 4.5, "Safe feature dark icon badge")
        assertSimContrast(OliveLight.Paper, OliveLight.CallGreen, 4.5, "Call accept button text")
        assertSimContrast(OliveLight.CallGreen, OliveLight.CallBackground, 3.0, "Call waveform/badge")
        assertSimContrast(OliveLight.OnlineIndicatorGreen, OliveLight.OliveGreen, 3.0, "Online status dot")
    }

    @Test
    fun smallTextPairsKeepExtraContrast() {
        assertContrast(OliveLight.Muted, OliveLight.Cream, 7f)
        assertContrast(OliveLight.Muted, OliveLight.NotePaperCream, 7f)
        assertContrast(OliveLight.Muted, OliveLight.PaleOlive, 7f)
        assertContrast(OliveLight.Muted, OliveLight.IncidentPaper, 7f)
        assertContrast(OliveLight.IncidentAccent, OliveLight.IncidentPaper, 7f)
        assertContrast(OliveLight.Muted, OliveLight.ChatIncomingBubble, 7f)
        assertContrast(OliveLight.OliveGreen, OliveLight.PaleOlive, 7f)
        assertContrast(OliveLight.Paper, OliveLight.ChatSentBubble, 7f)
        assertContrast(OliveLight.Paper, OliveLight.FitnessHeroEnd, 7f)
    }

    @Test
    fun controlOutlinesAndErrorsRemainDistinct() {
        assertContrast(OliveLight.OliveOutline, OliveLight.Cream, 3f)
        assertContrast(OliveLight.OliveOutline, OliveLight.PaleOlive, 3f)
        assertContrast(OliveLight.OliveDivider, OliveLight.PaleOlive, 3f)
        assertContrast(OliveLight.OliveDarkDivider, OliveLight.CallBackground, 3f)
        assertContrast(OliveLight.OliveError, OliveLight.OliveErrorContainer, 4.5f)
        assertContrast(OliveLight.OliveErrorContainer, OliveLight.ChatSentBubble, 7f)
    }

    @Test
    fun featureTilesAndControlsOnMediaRemainLegible() {
        assertContrast(OliveLight.Ink, OliveLight.PaleOlive, 7f)
        assertContrast(OliveLight.Ink, OliveLight.SageGreen, 7f)
        assertContrast(OliveLight.Cream, OliveLight.DarkSageSurface, 7f)
        assertContrast(OliveLight.DarkOlive, OliveLight.SageGreen, 6f)
        assertContrast(OliveLight.Paper, OliveLight.CameraControlScrim.compositeOver(OliveLight.Paper), 7f)
        assertContrast(OliveLight.Paper, OliveLight.CallRed, 4.5f)
        assertContrast(OliveLight.Paper, OliveLight.CallGreen, 3f)
        assertContrast(OliveLight.CallGreen, OliveLight.CallBackground, 3f)
        assertContrast(OliveLight.FatPlumLight, OliveLight.FitnessDarkCard, 3f)
    }

    @Test
    fun smallTextMeetsApcaReadabilityThreshold() {
        assertApca(OliveLight.Muted, OliveLight.Cream, 75.0)
        assertApca(OliveLight.Muted, OliveLight.NotePaperCream, 75.0)
        assertApca(OliveLight.Muted, OliveLight.PaleOlive, 75.0)
        assertApca(OliveLight.Muted, OliveLight.IncidentPaper, 75.0)
        assertApca(OliveLight.Muted, OliveLight.ChatIncomingBubble, 75.0)
        assertApca(OliveLight.Muted, OliveLight.WarmWhite, 75.0)
        assertApca(OliveLight.IncidentAccent, OliveLight.IncidentPaper, 75.0)
        assertApca(OliveLight.OliveGreen, OliveLight.PaleOlive, 75.0)
        assertApca(OliveLight.OliveGreen, OliveLight.Paper, 75.0)
        assertApca(OliveLight.Paper, OliveLight.ChatSentBubble, 75.0)
        assertApca(OliveLight.OliveErrorContainer, OliveLight.ChatSentBubble, 75.0)
        assertApca(OliveLight.OliveError, OliveLight.OliveErrorContainer, 75.0)
        assertApca(OliveLight.OliveError, OliveLight.Paper, 75.0)
        assertApca(OliveLight.OliveError, OliveLight.Cream, 75.0)
        assertApca(OliveLight.Ink, OliveLight.SageGreen, 75.0)
        assertApca(OliveLight.Ink, OliveLight.PaleOlive, 75.0)
        assertApca(OliveLight.Ink, OliveLight.WarmWhite, 75.0)
        assertApca(OliveLight.Paper, OliveLight.FitnessHeroEnd, 75.0)
        assertApca(OliveLight.Paper, OliveLight.CallRed, 75.0)
    }

    private fun assertSimContrast(foreground: Color, background: Color, minimum: Double, label: String) {
        val simulations = listOf(
            arrayOf(doubleArrayOf(1.0,0.0,0.0), doubleArrayOf(0.0,1.0,0.0), doubleArrayOf(0.0,0.0,1.0)),
            arrayOf(doubleArrayOf(.152286,1.052583,-.204868), doubleArrayOf(.114503,.786281,.099216), doubleArrayOf(-.003882,-.048116,1.051998)),
            arrayOf(doubleArrayOf(.367322,.860646,-.227968), doubleArrayOf(.280085,.672501,.047413), doubleArrayOf(-.011820,.042940,.968881)),
            arrayOf(doubleArrayOf(1.255528,-.076749,-.178779), doubleArrayOf(-.078411,.930809,.147602), doubleArrayOf(.004733,.691367,.303900)),
            Array(3) { doubleArrayOf(.2126,.7152,.0722) },
        )
        fun luminance(color: Color, matrix: Array<DoubleArray>): Double {
            val rgb = doubleArrayOf(color.red.toDouble(), color.green.toDouble(), color.blue.toDouble())
                .map { if (it <= .04045) it / 12.92 else ((it + .055) / 1.055).pow(2.4) }
            val transformed = matrix.map { row -> row.indices.sumOf { row[it] * rgb[it] }.coerceIn(0.0, 1.0) }
            return transformed[0] * .2126 + transformed[1] * .7152 + transformed[2] * .0722
        }
        for (matrix in simulations) {
            val first = luminance(foreground, matrix); val second = luminance(background, matrix)
            val ratio = (maxOf(first, second) + .05) / (minOf(first, second) + .05)
            assertTrue("$label contrast was $ratio for $foreground on $background", ratio >= minimum)
        }
    }

    private fun assertContrast(foreground: Color, background: Color, minimum: Float) {
        val foregroundLuminance = foreground.luminance()
        val backgroundLuminance = background.luminance()
        val ratio = (maxOf(foregroundLuminance, backgroundLuminance) + .05f) /
            (minOf(foregroundLuminance, backgroundLuminance) + .05f)
        assertTrue("Contrast for $foreground on $background was $ratio, expected at least $minimum", ratio >= minimum)
    }

    private fun assertApca(foreground: Color, background: Color, minimumAbsoluteLc: Double) {
        val lc = abs(apcaLc(foreground, background))
        assertTrue(
            "APCA |Lc| for $foreground on $background was $lc, expected at least $minimumAbsoluteLc",
            lc >= minimumAbsoluteLc,
        )
    }

    /** APCA W3 0.0.98G-4g contrast computation for sRGB colors. */
    private fun apcaLc(foreground: Color, background: Color): Double {
        fun srgbToY(color: Color): Double {
            val r = color.red.toDouble().pow(2.4)
            val g = color.green.toDouble().pow(2.4)
            val b = color.blue.toDouble().pow(2.4)
            return 0.2126729 * r + 0.7151522 * g + 0.0721750 * b
        }
        val blkThrs = 0.022
        val blkClmp = 1.414
        val resolvedFg = if (foreground.alpha < 1f) foreground.compositeOver(background) else foreground
        var txtY = srgbToY(resolvedFg)
        var bgY = srgbToY(background)
        if (txtY <= blkThrs) txtY += (blkThrs - txtY).pow(blkClmp)
        if (bgY <= blkThrs) bgY += (blkThrs - bgY).pow(blkClmp)
        if (abs(bgY - txtY) < 0.0005) return 0.0
        return if (bgY > txtY) {
            val sapc = (bgY.pow(0.56) - txtY.pow(0.57)) * 1.14
            if (sapc < 0.1) 0.0 else (sapc - 0.027) * 100.0
        } else {
            val sapc = (bgY.pow(0.65) - txtY.pow(0.62)) * 1.14
            if (sapc > -0.1) 0.0 else (sapc + 0.027) * 100.0
        }
    }
}
