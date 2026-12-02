package com.olive.app.data.location

import android.location.Location

/** Classification of an incoming GPS sample relative to the current stabilized anchor. */
internal sealed interface LocationFilterOutcome {
    data object Rejected : LocationFilterOutcome
    data class Initial(val coordinates: DeviceCoordinates) : LocationFilterOutcome
    data class AnchorRefined(val coordinates: DeviceCoordinates) : LocationFilterOutcome
    data class Stationary(val anchor: DeviceCoordinates) : LocationFilterOutcome
    data class Moving(val coordinates: DeviceCoordinates, val distanceMeters: Float) : LocationFilterOutcome
}

/** Converts an Android [Location] fix into [DeviceCoordinates]. */
internal fun Location.toDeviceCoordinates(
    fallbackTimestamp: Long = System.currentTimeMillis(),
): DeviceCoordinates = DeviceCoordinates(
    latitude = latitude,
    longitude = longitude,
    accuracy = accuracy.takeIf { hasAccuracy() },
    timestamp = time.takeIf { it > 0L } ?: fallbackTimestamp,
    bearing = bearing.takeIf { hasBearing() },
    speedMetersPerSecond = speed.takeIf { hasSpeed() },
)

/**
 * Filters indoor/multipath GPS jitter, poor-accuracy spikes, and teleport outliers while
 * allowing responsive 1-second tracking during genuine movement.
 */
internal class LocationStabilityFilter {
    private var anchor: DeviceCoordinates? = null
    private var lastMovingAtMillis: Long = 0L
    private var pendingCandidate: DeviceCoordinates? = null
    private var pendingDistanceFromAnchor: Float = 0f

    /** Clears all stabilized anchor and motion history. */
    fun reset() {
        anchor = null
        lastMovingAtMillis = 0L
        pendingCandidate = null
        pendingDistanceFromAnchor = 0f
    }

    /** Evaluates [fix] against the current anchor and returns the stabilized outcome. */
    fun evaluate(
        fix: DeviceCoordinates,
        nowMillis: Long = System.currentTimeMillis(),
    ): LocationFilterOutcome {
        if (!fix.latitude.isFinite() || !fix.longitude.isFinite() ||
            fix.latitude !in -90.0..90.0 || fix.longitude !in -180.0..180.0
        ) {
            return LocationFilterOutcome.Rejected
        }

        val current = anchor
        if (current == null) {
            if (fix.accuracy != null && fix.accuracy > MAX_INITIAL_ACCURACY_METERS) {
                return LocationFilterOutcome.Rejected
            }
            anchor = fix
            pendingCandidate = null
            pendingDistanceFromAnchor = 0f
            return LocationFilterOutcome.Initial(fix)
        }

        if (current.timestamp > 0L && fix.timestamp > 0L && fix.timestamp < current.timestamp) {
            return LocationFilterOutcome.Rejected
        }

        val distance = distanceMetersBetween(current, fix)
        val incomingAccuracy = fix.accuracy
        val anchorAccuracy = current.accuracy

        if (incomingAccuracy != null && incomingAccuracy > MAX_UPDATE_ACCURACY_METERS &&
            (anchorAccuracy == null || anchorAccuracy <= MAX_UPDATE_ACCURACY_METERS)
        ) {
            return LocationFilterOutcome.Rejected
        }

        if (incomingAccuracy != null && anchorAccuracy != null &&
            incomingAccuracy > maxOf(anchorAccuracy * 2.2f, 18f) &&
            distance <= incomingAccuracy
        ) {
            clearPendingCandidate()
            return LocationFilterOutcome.Rejected
        }

        if (current.timestamp > 0L && fix.timestamp > current.timestamp) {
            val dtSec = (fix.timestamp - current.timestamp) / 1_000f
            if (dtSec in 0.2f..30f && distance / dtSec > MAX_PLAUSIBLE_SPEED_MPS &&
                (incomingAccuracy == null || incomingAccuracy > 12f)
            ) {
                clearPendingCandidate()
                return LocationFilterOutcome.Rejected
            }
        }

        val effectiveAccuracy = maxOf(
            anchorAccuracy ?: DEFAULT_UNKNOWN_ACCURACY_METERS,
            incomingAccuracy ?: DEFAULT_UNKNOWN_ACCURACY_METERS,
        )
        val speedIndicatesMotion = fix.speedMetersPerSecond != null &&
            fix.speedMetersPerSecond >= MOVING_SPEED_MPS &&
            (incomingAccuracy == null || incomingAccuracy <= 20f)
        val recentlyMoving = lastMovingAtMillis > 0L && nowMillis - lastMovingAtMillis <= MOVING_STATE_WINDOW_MILLIS
        val activeMoveThreshold = maxOf(MOVING_MIN_STEP_METERS, effectiveAccuracy * 0.4f)
        val stationaryMoveThreshold = maxOf(STATIONARY_MIN_MOVE_METERS, effectiveAccuracy * 1.15f)
            .coerceAtMost(STATIONARY_MAX_MOVE_METERS)

        if (distance >= IMMEDIATE_MOVE_METERS ||
            (speedIndicatesMotion && distance >= activeMoveThreshold) ||
            (recentlyMoving && distance >= maxOf(3f, effectiveAccuracy * 0.5f))
        ) {
            anchor = fix
            lastMovingAtMillis = nowMillis
            clearPendingCandidate()
            return LocationFilterOutcome.Moving(fix, distance)
        }

        if (distance >= stationaryMoveThreshold) {
            val candidate = pendingCandidate
            if (candidate != null) {
                val stepFromPending = distanceMetersBetween(candidate, fix)
                if (distance >= pendingDistanceFromAnchor * 0.75f &&
                    stepFromPending <= maxOf(distance * 1.5f, 25f)
                ) {
                    anchor = fix
                    lastMovingAtMillis = nowMillis
                    clearPendingCandidate()
                    return LocationFilterOutcome.Moving(fix, distance)
                }
            }
            pendingCandidate = fix
            pendingDistanceFromAnchor = distance
            return LocationFilterOutcome.Stationary(current)
        }

        clearPendingCandidate()
        val improvesAccuracy = incomingAccuracy != null && (
            anchorAccuracy == null ||
                incomingAccuracy < anchorAccuracy * 0.75f ||
                (incomingAccuracy <= 10f && incomingAccuracy + 2f < anchorAccuracy)
            )
        if (improvesAccuracy) {
            anchor = fix
            return LocationFilterOutcome.AnchorRefined(fix)
        }
        return LocationFilterOutcome.Stationary(current)
    }

    private fun clearPendingCandidate() {
        pendingCandidate = null
        pendingDistanceFromAnchor = 0f
    }

    private fun distanceMetersBetween(a: DeviceCoordinates, b: DeviceCoordinates): Float {
        val result = FloatArray(1)
        Location.distanceBetween(a.latitude, a.longitude, b.latitude, b.longitude, result)
        return result[0]
    }

    companion object {
        const val MAX_INITIAL_ACCURACY_METERS = 65f
        const val MAX_UPDATE_ACCURACY_METERS = 35f
        const val DEFAULT_UNKNOWN_ACCURACY_METERS = 15f
        const val MOVING_SPEED_MPS = 0.85f
        const val IMMEDIATE_MOVE_METERS = 25f
        const val STATIONARY_MIN_MOVE_METERS = 8f
        const val STATIONARY_MAX_MOVE_METERS = 30f
        const val MOVING_MIN_STEP_METERS = 2.5f
        const val MOVING_STATE_WINDOW_MILLIS = 8_000L
        const val MAX_PLAUSIBLE_SPEED_MPS = 75f
    }
}
