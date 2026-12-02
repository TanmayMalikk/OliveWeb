package com.olive.app.ui.shared

import org.junit.Assert.*
import org.junit.Test

class AppearanceModeTest {
    @Test fun systemDefaultAndExplicitOverridesResolveIndependently() {
        assertEquals(AppearanceMode.SYSTEM, AppearanceMode.fromStored(null))
        assertEquals(AppearanceMode.SYSTEM, AppearanceMode.fromStored("unknown"))
        assertFalse(AppearanceMode.SYSTEM.isDark(false))
        assertTrue(AppearanceMode.SYSTEM.isDark(true))
        assertTrue(AppearanceMode.DARK.isDark(false))
        assertFalse(AppearanceMode.LIGHT.isDark(true))
    }

    @Test fun pullChainToggleAlternatesBetweenLightAndDarkModes() {
        assertEquals(AppearanceMode.DARK, nextAppearanceModeForToggle(currentlyDark = false))
        assertEquals(AppearanceMode.LIGHT, nextAppearanceModeForToggle(currentlyDark = true))
    }

    @Test fun dampedPullChainOffsetAppliesRubberBandAndCap() {
        val threshold = 60f
        val maxPull = 120f
        assertEquals(0f, dampedPullChainOffset(-15f, threshold, maxPull), 0.001f)
        assertEquals(0f, dampedPullChainOffset(0f, threshold, maxPull), 0.001f)
        assertEquals(45f, dampedPullChainOffset(45f, threshold, maxPull), 0.001f)
        assertEquals(60f, dampedPullChainOffset(60f, threshold, maxPull), 0.001f)
        assertEquals(60f + 40f * 0.42f, dampedPullChainOffset(100f, threshold, maxPull), 0.001f)
        assertEquals(maxPull, dampedPullChainOffset(500f, threshold, maxPull), 0.001f)
    }

    @Test fun resolvePullChainVectorHandlesAllDirectionsAndSlack() {
        val rest = 92f
        val threshold = 26f
        val maxPull = 52f

        // Straight down below threshold: no trigger, 0 angle.
        val shortDown = resolvePullChainVector(0f, 16f, rest, threshold, maxPull)
        assertFalse(shortDown.triggered)
        assertEquals(0f, shortDown.angleDeg, 0.001f)
        assertEquals(16f, shortDown.stretchPx, 0.001f)
        assertEquals(0f, shortDown.slackCompressionPx, 0.001f)

        // Straight down past threshold: triggers.
        val longDown = resolvePullChainVector(0f, 34f, rest, threshold, maxPull)
        assertTrue(longDown.triggered)
        assertEquals(0f, longDown.angleDeg, 0.001f)

        // Diagonal down-left pull: positive clockwise angle (swings fob left) and triggers.
        val diagLeft = resolvePullChainVector(-60f, 20f, rest, threshold, maxPull)
        assertTrue(diagLeft.triggered)
        assertTrue(diagLeft.angleDeg > 20f)
        assertEquals(0f, diagLeft.slackCompressionPx, 0.001f)

        // Diagonal down-right pull: negative counter-clockwise angle (swings fob right) and triggers.
        val diagRight = resolvePullChainVector(60f, 20f, rest, threshold, maxPull)
        assertTrue(diagRight.triggered)
        assertTrue(diagRight.angleDeg < -20f)

        // Pure horizontal pull far enough sideways stretches cord past threshold.
        val horizontalPull = resolvePullChainVector(-80f, 0f, rest, threshold, maxPull)
        assertTrue(horizontalPull.triggered)
        assertTrue(horizontalPull.angleDeg > 35f)

        // Gentle sideways swing along arc does not stretch past threshold.
        val gentleSwing = resolvePullChainVector(-26f, -2f, rest, threshold, maxPull)
        assertFalse(gentleSwing.triggered)
        assertTrue(gentleSwing.angleDeg > 10f)

        // Upward push compresses slack and clamps angle within +/- maxAngle.
        val upwardPush = resolvePullChainVector(-150f, -120f, rest, threshold, maxPull)
        assertTrue(upwardPush.angleDeg <= PULL_CHAIN_MAX_ANGLE_DEG)
        assertTrue(upwardPush.angleDeg >= -PULL_CHAIN_MAX_ANGLE_DEG)
        val pureUp = resolvePullChainVector(0f, -40f, rest, threshold, maxPull)
        assertFalse(pureUp.triggered)
        assertEquals(0f, pureUp.stretchPx, 0.001f)
        assertTrue(pureUp.slackCompressionPx < 0f)
    }
}
