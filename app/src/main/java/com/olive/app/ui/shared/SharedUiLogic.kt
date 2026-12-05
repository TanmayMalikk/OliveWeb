// Shared non-UI helpers for WCAG contrast normalization, appearance preferences, and form/accessibility logic.
package com.olive.app.ui.shared

import android.content.Context
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CardColors
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.IconButtonColors
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeProviderCompat
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Calculates WCAG relative luminance contrast ratio between composited [foreground] and [background].
 *
 * @param foreground Foreground color rendered over [background].
 * @param background Opaque background color beneath [foreground].
 * @return WCAG contrast ratio (`1.0f` to `21.0f`).
 */
internal fun oliveContrastRatio(foreground: Color, background: Color): Float {
    val a = foreground.compositeOver(background).luminance()
    val b = background.luminance()
    return (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
}

/**
 * Preserves intentional colors when readable and repairs mismatched opaque surface/foreground pairs.
 *
 * @param background Container background color.
 * @param preferred Preferred foreground content color.
 * @return [preferred] when readable (or non-opaque), or the highest-contrast fallback content color.
 */
internal fun readableOliveContent(background: Color, preferred: Color): Color {
    if (background == Color.Unspecified || preferred == Color.Unspecified || background.alpha < 1f) return preferred
    if (oliveContrastRatio(preferred, background) >= 4.5f) return preferred
    return listOf(OliveLight.Ink, Color.White, Color.Black).maxBy { oliveContrastRatio(it, background) }
}

/**
 * Returns a copy of these [ButtonColors] with readable contrast enforced against the active [scheme].
 *
 * @receiver Material 3 button colors to normalize.
 * @param scheme Active Material 3 [ColorScheme] providing disabled surface/content fallbacks.
 * @return Normalized [ButtonColors] meeting minimum readable contrast.
 */
internal fun ButtonColors.withOliveContrast(scheme: ColorScheme) = copy(
    contentColor = readableOliveContent(containerColor, contentColor),
    disabledContainerColor = scheme.surfaceVariant,
    disabledContentColor = scheme.onSurfaceVariant,
)

/**
 * Returns a copy of these [CardColors] with dark-mode surface lifting and readable content contrast.
 *
 * @receiver Material 3 card colors to normalize.
 * @param scheme Active Material 3 [ColorScheme] used to detect dark backgrounds and fallbacks.
 * @return Normalized [CardColors] with readable foreground contrast.
 */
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

/**
 * Returns a copy of these [IconButtonColors] with readable icon contrast against the active [scheme].
 *
 * @receiver Material 3 icon button colors to normalize.
 * @param scheme Active Material 3 [ColorScheme] providing disabled surface/content fallbacks.
 * @return Normalized [IconButtonColors] meeting minimum readable contrast.
 */
internal fun IconButtonColors.withOliveContrast(scheme: ColorScheme) = copy(
    contentColor = readableOliveContent(containerColor, contentColor),
    disabledContainerColor = scheme.surfaceVariant,
    disabledContentColor = scheme.onSurfaceVariant,
)

internal enum class AppearanceMode {
    SYSTEM, LIGHT, DARK;

    /**
     * Returns whether this mode resolves to a dark theme given the current system dark setting.
     *
     * @param systemDark Whether the device OS is currently using dark mode.
     * @return `true` if dark theme should be active, or `false` otherwise.
     */
    fun isDark(systemDark: Boolean): Boolean = this == DARK || (this == SYSTEM && systemDark)

    companion object {
        /**
         * Parses a persisted appearance preference name into an [AppearanceMode], defaulting to [SYSTEM].
         *
         * @param value Stored enum name string, or `null` when unset.
         * @return Resolved [AppearanceMode] value.
         */
        fun fromStored(value: String?): AppearanceMode = entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

internal const val APPEARANCE_KEY = "appearance"
internal const val PULL_CHAIN_THRESHOLD_DP = 26f
internal const val PULL_CHAIN_MAX_DP = 52f
internal const val PULL_CHAIN_MAX_ANGLE_DEG = 78f
internal val PULL_CHAIN_LENGTH_DP = 96.dp

internal data class PullChainVector(
    val angleDeg: Float,
    val stretchPx: Float,
    val slackCompressionPx: Float,
    val triggered: Boolean,
)

/**
 * Returns the opposite manual appearance mode for a pull-chain or quick toggle interaction.
 *
 * @param currentlyDark Whether dark theme is currently active.
 * @return Next [AppearanceMode] ([AppearanceMode.LIGHT] or [AppearanceMode.DARK]).
 */
internal fun nextAppearanceModeForToggle(currentlyDark: Boolean): AppearanceMode =
    if (currentlyDark) AppearanceMode.LIGHT else AppearanceMode.DARK

/**
 * Computes damped vertical chain stretch beyond [thresholdPx], clamped to [maxPullPx].
 *
 * @param rawDeltaPx Unclamped downward pull displacement in pixels.
 * @param thresholdPx Activation threshold distance in pixels.
 * @param maxPullPx Maximum allowed extension in pixels.
 * @return Damped stretch distance in pixels.
 */
internal fun dampedPullChainOffset(rawDeltaPx: Float, thresholdPx: Float, maxPullPx: Float): Float = when {
    rawDeltaPx <= 0f -> 0f
    rawDeltaPx <= thresholdPx -> rawDeltaPx
    else -> (thresholdPx + (rawDeltaPx - thresholdPx) * 0.42f).coerceAtMost(maxPullPx)
}

/**
 * Resolves chain swing angle, stretch, slack compression, and trigger state from a drag vector.
 *
 * @param dx Horizontal drag delta in pixels from rest.
 * @param dy Vertical drag delta in pixels from rest.
 * @param restLengthPx Resting cord length in pixels.
 * @param thresholdPx Stretch distance required to trigger a toggle in pixels.
 * @param maxPullPx Maximum damped extension distance in pixels.
 * @param maxAngleDeg Maximum allowed swing angle in degrees.
 * @return Resolved [PullChainVector] describing the chain pose and trigger status.
 */
internal fun resolvePullChainVector(
    dx: Float,
    dy: Float,
    restLengthPx: Float,
    thresholdPx: Float,
    maxPullPx: Float,
    maxAngleDeg: Float = PULL_CHAIN_MAX_ANGLE_DEG,
): PullChainVector {
    val safeRest = restLengthPx.coerceAtLeast(1f)
    val vecX = dx
    val vecY = safeRest + dy
    val rawDist = hypot(vecX, vecY)
    val angleDeg = if (abs(vecX) < 0.5f && vecY <= 0f) {
        0f
    } else {
        Math.toDegrees(atan2((-vecX).toDouble(), vecY.toDouble())).toFloat()
            .coerceIn(-maxAngleDeg, maxAngleDeg)
    }
    val rawStretch = rawDist - safeRest
    val stretchPx = dampedPullChainOffset(rawStretch, thresholdPx, maxPullPx)
    val slackCompressionPx = if (rawStretch < 0f) {
        (rawStretch * 0.35f).coerceAtLeast(-safeRest * 0.32f)
    } else {
        0f
    }
    return PullChainVector(
        angleDeg = angleDeg,
        stretchPx = stretchPx,
        slackCompressionPx = slackCompressionPx,
        triggered = rawStretch >= thresholdPx,
    )
}

/**
 * Persists the selected [AppearanceMode] to private shared preferences.
 *
 * @param context Android context used to access shared preferences.
 * @param mode Appearance mode selection to store.
 */
internal fun saveAppearanceMode(context: Context, mode: AppearanceMode) {
    context.getSharedPreferences("olive_appearance", Context.MODE_PRIVATE).edit {
        putString(APPEARANCE_KEY, mode.name)
    }
}

/**
 * Checks whether system animator motion is enabled on this device.
 *
 * @param context Android context used to query system animator settings.
 * @return `true` when animations are enabled, or `true` by default if unavailable.
 */
internal fun isPullChainMotionEnabled(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
}.getOrDefault(true)

private const val FIRST_BIRTH_YEAR = 1927
private const val YEARS_PER_GROUP = 10

internal const val ERROR_SHAKE_DURATION_MS = 420

/**
 * Groups supported birth years into ranges for the date picker.
 *
 * @param today The date used to bound the supported years.
 * @return The year ranges ordered from newest to oldest.
 */
internal fun birthdayYears(today: LocalDate): List<IntRange> =
    (maxOf(FIRST_BIRTH_YEAR, today.minusYears(130).year)..today.year)
        .chunked(YEARS_PER_GROUP).asReversed().map { it.first()..it.last() }

/**
 * Builds the damped horizontal shake keyframe sequence `(offsetDp, timeMillis)` for [ERROR_SHAKE_DURATION_MS].
 *
 * @param amplitudeDp Peak horizontal displacement in dp.
 * @return Ordered keyframe pairs starting and ending at `0f` dp.
 */
internal fun errorShakeKeyframes(amplitudeDp: Float = 14f): List<Pair<Float, Int>> {
    val peak = amplitudeDp.coerceAtLeast(0f)
    return listOf(
        0f to 0,
        -peak to 50,
        peak to 100,
        -peak * 0.78f to 155,
        peak * 0.78f to 210,
        -peak * 0.5f to 265,
        peak * 0.5f to 320,
        -peak * 0.22f to 370,
        0f to ERROR_SHAKE_DURATION_MS,
    )
}

/**
 * Returns `true` when an invalid field should fire a fresh shake: either an error newly appeared or
 * changed, or an explicit submit retry incremented [currentTrigger] while [currentError] remained set.
 *
 * @param previousError Previously observed field error text, or `null`.
 * @param currentError Current field error text, or `null`.
 * @param previousTrigger Previously observed explicit submit trigger counter.
 * @param currentTrigger Current explicit submit trigger counter.
 * @return `true` if a shake should be dispatched.
 */
internal fun shouldTriggerFieldErrorShake(
    previousError: String?,
    currentError: String?,
    previousTrigger: Int,
    currentTrigger: Int,
): Boolean = currentError != null && (currentError != previousError || currentTrigger > previousTrigger)

/**
 * Checks whether Android system animator motion is enabled on this device.
 *
 * @param context Android context used to query global animator duration scale.
 * @return `true` when animator scale is positive, or `true` by default if unavailable.
 */
internal fun isMotionEnabled(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
}.getOrDefault(true)

// TalkBack reads normal screen content first, temporary overlay content next, and persistent
// floating actions last. New overlapping layouts should use these values instead of raw numbers.
internal enum class AccessibilityTraversalOrder(val index: Float) {
    ScreenContent(0f),
    OverlayContent(1f),
    PersistentActions(2f),
}

/**
 * Identifies accessibility actions that should also reset the privacy timer.
 *
 * @param eventType Event type supplied to [isAccessibilityUserInteraction].
 * @return `true` if is accessibility user interaction, or `false` otherwise.
 */
internal fun isAccessibilityUserInteraction(eventType: Int): Boolean = eventType in setOf(
    AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED,
    AccessibilityEvent.TYPE_VIEW_CLICKED,
    AccessibilityEvent.TYPE_VIEW_LONG_CLICKED,
    AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED,
    AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY,
)

/**
 * Observes the outer content view for TalkBack interactions while preserving existing delegates below it.
 *
 * @param view Root [ViewGroup] whose accessibility events should trigger [onInteraction].
 * @param onInteraction Callback invoked whenever an accepted user accessibility event occurs.
 */
internal fun observeAccessibilityInteractions(view: ViewGroup, onInteraction: () -> Unit) {
    val previous = ViewCompat.getAccessibilityDelegate(view)
    ViewCompat.setAccessibilityDelegate(view, object : AccessibilityDelegateCompat() {
        /**
         * Resets the privacy timer before Android sends a TalkBack event.
         *
         * @param host Host view delegating the accessibility event.
         * @param child Child view emitting the accessibility event.
         * @param event Accessibility event being dispatched.
         * @return `true` if the underlying delegate accepted the event, or `false` otherwise.
         */
        override fun onRequestSendAccessibilityEvent(
            host: ViewGroup,
            child: View,
            event: AccessibilityEvent,
        ): Boolean {
            val accepted = previous?.onRequestSendAccessibilityEvent(host, child, event)
                ?: super.onRequestSendAccessibilityEvent(host, child, event)
            if (accepted && isAccessibilityUserInteraction(event.eventType)) onInteraction()
            return accepted
        }

        /**
         * Adds the whole field rule to one TalkBack event instead of reading separate pieces.
         *
         * @param host Host view populating the accessibility event.
         * @param event Accessibility event being populated.
         * @return `true` if the event was populated by the delegate, or `false` otherwise.
         */
        override fun dispatchPopulateAccessibilityEvent(
            host: View,
            event: AccessibilityEvent,
        ): Boolean =
            previous?.dispatchPopulateAccessibilityEvent(host, event)
                ?: super.dispatchPopulateAccessibilityEvent(host, event)

        /**
         * Finds the Android accessibility node provider used by TalkBack.
         *
         * @param host Host view whose node provider is requested.
         * @return The resulting [AccessibilityNodeProviderCompat], or `null` if unavailable.
         */
        override fun getAccessibilityNodeProvider(host: View): AccessibilityNodeProviderCompat? =
            previous?.getAccessibilityNodeProvider(host) ?: super.getAccessibilityNodeProvider(host)

        /**
         * Adds the control description to the TalkBack event.
         *
         * @param host Host view initializing the accessibility event.
         * @param event Accessibility event being initialized.
         */
        override fun onInitializeAccessibilityEvent(host: View, event: AccessibilityEvent) {
            if (previous != null) previous.onInitializeAccessibilityEvent(host, event)
            else super.onInitializeAccessibilityEvent(host, event)
        }

        /**
         * Adds the control role and description to the TalkBack node.
         *
         * @param host Host view whose node info is being initialized.
         * @param info Node info wrapper populated for TalkBack.
         */
        override fun onInitializeAccessibilityNodeInfo(
            host: View,
            info: AccessibilityNodeInfoCompat,
        ) {
            if (previous != null) previous.onInitializeAccessibilityNodeInfo(host, info)
            else super.onInitializeAccessibilityNodeInfo(host, info)
        }

        /**
         * Adds readable text when TalkBack announces this custom control.
         *
         * @param host Host view populating the accessibility event.
         * @param event Accessibility event being populated.
         */
        override fun onPopulateAccessibilityEvent(host: View, event: AccessibilityEvent) {
            if (previous != null) previous.onPopulateAccessibilityEvent(host, event)
            else super.onPopulateAccessibilityEvent(host, event)
        }

        /**
         * Performs an accessibility action by delegating to the wrapped delegate if present.
         *
         * @param host Host view receiving the action.
         * @param action Accessibility action identifier.
         * @param args Optional action arguments bundle.
         * @return `true` if the action was handled, or `false` otherwise.
         */
        override fun performAccessibilityAction(host: View, action: Int, args: Bundle?): Boolean =
            previous?.performAccessibilityAction(host, action, args)
                ?: super.performAccessibilityAction(host, action, args)

        /**
         * Sends an accessibility event of the specified type via the wrapped delegate or superclass.
         *
         * @param host Host view sending the event.
         * @param eventType Accessibility event type constant.
         */
        override fun sendAccessibilityEvent(host: View, eventType: Int) {
            if (previous != null) previous.sendAccessibilityEvent(host, eventType)
            else super.sendAccessibilityEvent(host, eventType)
        }

        /**
         * Dispatches a pre-populated accessibility event without modification.
         *
         * @param host Host view sending the event.
         * @param event Accessibility event instance to dispatch.
         */
        override fun sendAccessibilityEventUnchecked(host: View, event: AccessibilityEvent) {
            if (previous != null) previous.sendAccessibilityEventUnchecked(host, event)
            else super.sendAccessibilityEventUnchecked(host, event)
        }
    })
}
