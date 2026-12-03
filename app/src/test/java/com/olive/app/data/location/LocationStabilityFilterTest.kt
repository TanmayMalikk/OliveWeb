package com.olive.app.data.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LocationStabilityFilterTest {
    @Test
    fun stationaryIndoorJitterAndPoorAccuracySpikesOverElevenMinutesStayPinned() {
        val filter = LocationStabilityFilter()
        val baseLat = 53.5461
        val baseLon = -113.4938
        val start = 1_700_000_000_000L

        // Initial rough fix (>65m) is rejected until a usable initial fix arrives.
        assertEquals(
            LocationFilterOutcome.Rejected,
            filter.evaluate(DeviceCoordinates(baseLat, baseLon, 90f, start), start),
        )
        val initial = DeviceCoordinates(baseLat, baseLon, 12f, start + 1_000L, speedMetersPerSecond = 0.1f)
        assertEquals(LocationFilterOutcome.Initial(initial), filter.evaluate(initial, start + 1_000L))

        // Simulate 11 minutes (660 seconds) of indoor GPS jitter (5-20m drift and 40-90m accuracy spikes).
        var movingCount = 0
        for (sec in 2..660) {
            val now = start + sec * 1_000L
            val fix = when {
                sec % 17 == 0 -> DeviceCoordinates(baseLat + 0.0005, baseLon - 0.0005, 55f, now, speedMetersPerSecond = 0.2f)
                sec % 11 == 0 -> DeviceCoordinates(baseLat + 0.00018, baseLon, 15f, now, speedMetersPerSecond = 0.2f) // ~20m single spike
                sec % 2 == 0 -> DeviceCoordinates(baseLat + 0.00005, baseLon + 0.00004, 14f, now, speedMetersPerSecond = 0.2f) // ~6.2m drift
                else -> DeviceCoordinates(baseLat - 0.00005, baseLon - 0.00004, 13f, now, speedMetersPerSecond = 0.1f)
            }
            val outcome = filter.evaluate(fix, now)
            if (outcome is LocationFilterOutcome.Moving) movingCount++
            assertTrue(
                "Expected no movement during stationary jitter at sec=$sec, got $outcome",
                outcome is LocationFilterOutcome.Stationary || outcome is LocationFilterOutcome.Rejected,
            )
        }
        assertEquals(0, movingCount)
    }

    @Test
    fun improvesAnchorAccuracyWhenStationaryFixTightens() {
        val filter = LocationStabilityFilter()
        val start = 1_700_000_000_000L
        val coarseInitial = DeviceCoordinates(53.5461, -113.4938, 30f, start)
        assertEquals(LocationFilterOutcome.Initial(coarseInitial), filter.evaluate(coarseInitial, start))

        val sharper = DeviceCoordinates(53.54614, -113.49376, 5f, start + 1_000L)
        assertEquals(LocationFilterOutcome.AnchorRefined(sharper), filter.evaluate(sharper, start + 1_000L))
    }

    @Test
    fun isolatedSpikeIsSuppressedWhileTwoConsistentFixesConfirmMovement() {
        val filter = LocationStabilityFilter()
        val start = 1_700_000_000_000L
        val anchor = DeviceCoordinates(53.5461, -113.4938, 8f, start, speedMetersPerSecond = 0.1f)
        assertTrue(filter.evaluate(anchor, start) is LocationFilterOutcome.Initial)

        // Single 16m spike returns Stationary; bouncing back clears the pending candidate.
        val spike = DeviceCoordinates(53.546245, -113.4938, 8f, start + 1_000L, speedMetersPerSecond = 0.2f)
        assertTrue(filter.evaluate(spike, start + 1_000L) is LocationFilterOutcome.Stationary)
        val backHome = DeviceCoordinates(53.54611, -113.4938, 8f, start + 2_000L, speedMetersPerSecond = 0.1f)
        assertTrue(filter.evaluate(backHome, start + 2_000L) is LocationFilterOutcome.Stationary)

        // Two consecutive low-speed fixes consistently away (~16m then ~18m) confirm Moving.
        val step1 = DeviceCoordinates(53.546245, -113.4938, 8f, start + 3_000L, speedMetersPerSecond = 0.5f)
        val step2 = DeviceCoordinates(53.546265, -113.4938, 8f, start + 4_000L, speedMetersPerSecond = 0.5f)
        assertTrue(filter.evaluate(step1, start + 3_000L) is LocationFilterOutcome.Stationary)
        val confirmed = filter.evaluate(step2, start + 4_000L)
        assertTrue(confirmed is LocationFilterOutcome.Moving)
        assertEquals(step2, (confirmed as LocationFilterOutcome.Moving).coordinates)
    }

    @Test
    fun activeMotionTracksAtOneSecondCadenceWhileRejectingStaleAndTeleportOutliers() {
        val filter = LocationStabilityFilter()
        val start = 1_700_000_000_000L
        val origin = DeviceCoordinates(53.5461, -113.4938, 5f, start, speedMetersPerSecond = 3.0f)
        assertTrue(filter.evaluate(origin, start) is LocationFilterOutcome.Initial)

        // Out-of-order older timestamp is rejected.
        assertEquals(
            LocationFilterOutcome.Rejected,
            filter.evaluate(DeviceCoordinates(53.5462, -113.4938, 5f, start - 500L, speedMetersPerSecond = 3.0f), start + 500L),
        )

        // Noisy teleport (>75 m/s over 1s with poor accuracy) is rejected.
        assertEquals(
            LocationFilterOutcome.Rejected,
            filter.evaluate(DeviceCoordinates(53.5480, -113.4938, 22f, start + 1_000L, speedMetersPerSecond = 3.0f), start + 1_000L),
        )

        // Real movement (~3.3m/s with 5m accuracy) registers every 1s.
        val oneSec = DeviceCoordinates(53.54613, -113.4938, 5f, start + 1_000L, speedMetersPerSecond = 3.2f)
        val twoSec = DeviceCoordinates(53.54616, -113.4938, 5f, start + 2_000L, speedMetersPerSecond = 3.2f)
        assertTrue(filter.evaluate(oneSec, start + 1_000L) is LocationFilterOutcome.Moving)
        assertTrue(filter.evaluate(twoSec, start + 2_000L) is LocationFilterOutcome.Moving)
    }
}
