package com.olive.app.ui.shared

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.olive.app.R
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

internal enum class AppearanceMode {
    SYSTEM, LIGHT, DARK;

    fun isDark(systemDark: Boolean) = this == DARK || (this == SYSTEM && systemDark)

    companion object {
        fun fromStored(value: String?) = entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

private const val APPEARANCE_KEY = "appearance"
internal const val PULL_CHAIN_THRESHOLD_DP = 26f
internal const val PULL_CHAIN_MAX_DP = 52f
internal const val PULL_CHAIN_MAX_ANGLE_DEG = 78f

internal data class PullChainVector(
    val angleDeg: Float,
    val stretchPx: Float,
    val slackCompressionPx: Float,
    val triggered: Boolean,
)

internal fun nextAppearanceModeForToggle(currentlyDark: Boolean): AppearanceMode =
    if (currentlyDark) AppearanceMode.LIGHT else AppearanceMode.DARK

internal fun dampedPullChainOffset(rawDeltaPx: Float, thresholdPx: Float, maxPullPx: Float): Float = when {
    rawDeltaPx <= 0f -> 0f
    rawDeltaPx <= thresholdPx -> rawDeltaPx
    else -> (thresholdPx + (rawDeltaPx - thresholdPx) * 0.42f).coerceAtMost(maxPullPx)
}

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

internal fun saveAppearanceMode(context: Context, mode: AppearanceMode) {
    context.getSharedPreferences("olive_appearance", Context.MODE_PRIVATE).edit()
        .putString(APPEARANCE_KEY, mode.name)
        .apply()
}

private fun isPullChainMotionEnabled(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
}.getOrDefault(true)

@Composable
internal fun rememberAppearanceMode(): AppearanceMode {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("olive_appearance", Context.MODE_PRIVATE) }
    var mode by remember(preferences) { mutableStateOf(AppearanceMode.fromStored(preferences.getString(APPEARANCE_KEY, null))) }
    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            if (key == APPEARANCE_KEY) mode = AppearanceMode.fromStored(prefs.getString(key, null))
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return mode
}

/**
 * Interactive lamp pull-chain control hanging from the top-right of Settings to toggle light/dark mode.
 * Only the dangling fob carries the interactive hitbox so touches over the upper cord pass through.
 *
 * @param modifier Compose modifier applied to the root layout.
 * @param chainLength Vertical resting distance from the ceiling mount to the top of the pull fob.
 */
@Composable
internal fun AppearancePullChain(
    modifier: Modifier = Modifier,
    chainLength: Dp = 96.dp,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val dark = LocalOliveDark.current
    val currentDark by rememberUpdatedState(dark)
    val motionEnabled = remember(context) { isPullChainMotionEnabled(context) }

    val pullPx = remember { Animatable(0f) }
    val slackPx = remember { Animatable(0f) }
    val swayDeg = remember { Animatable(0f) }
    var armed by remember { mutableStateOf(false) }

    val darkness by animateFloatAsState(
        targetValue = if (dark) 1f else 0f,
        animationSpec = if (motionEnabled) tween(260) else snap(),
        label = "pull chain darkness",
    )

    val chainLengthPx = with(density) { chainLength.toPx() }
    val pivotYPx = with(density) { 4.dp.toPx() }
    val restLengthPx = (chainLengthPx - pivotYPx).coerceAtLeast(1f)
    val beadCount = ((chainLength.value - 8f) / 6.8f).toInt().coerceIn(7, 15)
    val thresholdPx = with(density) { PULL_CHAIN_THRESHOLD_DP.dp.toPx() }
    val maxPullPx = with(density) { PULL_CHAIN_MAX_DP.dp.toPx() }
    val tapOvershootPx = with(density) { 4.dp.toPx() }
    val maxDragSlopPx = with(density) { 10.dp.toPx() }

    fun performToggle() {
        val haptic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view.performHapticFeedback(haptic)
        saveAppearanceMode(context, nextAppearanceModeForToggle(currentDark))
    }

    fun triggerTapToggle() {
        performToggle()
        scope.launch {
            if (!motionEnabled) {
                pullPx.snapTo(0f)
                slackPx.snapTo(0f)
                swayDeg.snapTo(0f)
                return@launch
            }
            slackPx.snapTo(0f)
            pullPx.animateTo(
                targetValue = thresholdPx + tapOvershootPx,
                animationSpec = tween(durationMillis = 105, easing = FastOutSlowInEasing),
            )
            launch {
                pullPx.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            launch {
                swayDeg.snapTo(6.5f)
                swayDeg.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.35f,
                        stiffness = 170f,
                    ),
                )
            }
        }
    }

    val actionLabel = stringResource(
        if (dark) R.string.appearance_pull_chain_to_light else R.string.appearance_pull_chain_to_dark,
    )
    val stateLabel = stringResource(if (dark) R.string.appearance_dark else R.string.appearance_light)

    Box(
        modifier = modifier.size(width = 52.dp, height = chainLength + 44.dp),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawPullChain(
                chainLengthPx = chainLengthPx,
                beadCount = beadCount,
                pullOffsetPx = pullPx.value,
                slackOffsetPx = slackPx.value,
                swayDegrees = swayDeg.value,
                darkness = darkness,
                armed = armed,
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (chainLength - 4.dp).coerceAtLeast(0.dp))
                .size(48.dp)
                .testTag("appearance_pull_chain")
                .focusable()
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyUp &&
                        (event.key == Key.Enter || event.key == Key.Spacebar || event.key == Key.NumPadEnter)
                    ) {
                        triggerTapToggle()
                        true
                    } else {
                        false
                    }
                }
                .semantics(mergeDescendants = true) {
                    role = Role.Switch
                    toggleableState = ToggleableState(dark)
                    contentDescription = actionLabel
                    stateDescription = stateLabel
                    onClick(label = actionLabel) {
                        triggerTapToggle()
                        true
                    }
                }
                .pointerInput(restLengthPx, thresholdPx, maxPullPx, maxDragSlopPx, motionEnabled) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val dragSlopPx = minOf(viewConfiguration.touchSlop, maxDragSlopPx)
                        var dragging = false
                        var toggledInGesture = false
                        var releasedCleanly = false
                        var prevAngle = swayDeg.value
                        var prevTimeMs = down.uptimeMillis
                        var smoothedAngVel = 0f
                        try {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                                if (change == null) break
                                if (!change.pressed) {
                                    releasedCleanly = true
                                    break
                                }
                                if (change.isConsumed && !dragging) {
                                    break
                                }
                                val totalDx = change.position.x - down.position.x
                                val totalDy = change.position.y - down.position.y
                                if (!dragging && hypot(totalDx, totalDy) > dragSlopPx) {
                                    dragging = true
                                }
                                if (dragging) {
                                    change.consume()
                                    val vec = resolvePullChainVector(
                                        dx = totalDx,
                                        dy = totalDy,
                                        restLengthPx = restLengthPx,
                                        thresholdPx = thresholdPx,
                                        maxPullPx = maxPullPx,
                                    )
                                    val dtSec = ((change.uptimeMillis - prevTimeMs).coerceAtLeast(1L)) / 1000f
                                    if (change.uptimeMillis > prevTimeMs) {
                                        val instantVel = ((vec.angleDeg - prevAngle) / dtSec).coerceIn(-900f, 900f)
                                        smoothedAngVel = smoothedAngVel * 0.55f + instantVel * 0.45f
                                        prevTimeMs = change.uptimeMillis
                                    }
                                    prevAngle = vec.angleDeg
                                    scope.launch {
                                        pullPx.snapTo(vec.stretchPx)
                                        slackPx.snapTo(vec.slackCompressionPx)
                                        swayDeg.snapTo(vec.angleDeg)
                                    }
                                    if (!toggledInGesture && vec.triggered) {
                                        toggledInGesture = true
                                        armed = true
                                        performToggle()
                                    }
                                }
                            }
                        } finally {
                            armed = false
                            if (!dragging && releasedCleanly) {
                                triggerTapToggle()
                            } else {
                                val releaseVel = smoothedAngVel.coerceIn(-900f, 900f)
                                val shouldKickSway = toggledInGesture && abs(swayDeg.value) < 3f && abs(releaseVel) < 40f
                                scope.launch {
                                    if (!motionEnabled) {
                                        pullPx.snapTo(0f)
                                        slackPx.snapTo(0f)
                                        swayDeg.snapTo(0f)
                                    } else {
                                        launch {
                                            pullPx.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMediumLow,
                                                ),
                                            )
                                        }
                                        launch {
                                            slackPx.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMediumLow,
                                                ),
                                            )
                                        }
                                        launch {
                                            if (shouldKickSway) swayDeg.snapTo(6f)
                                            swayDeg.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = 0.28f,
                                                    stiffness = 130f,
                                                ),
                                                initialVelocity = releaseVel,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
        )
    }
}

private fun DrawScope.drawPullChain(
    chainLengthPx: Float,
    beadCount: Int,
    pullOffsetPx: Float,
    slackOffsetPx: Float,
    swayDegrees: Float,
    darkness: Float,
    armed: Boolean,
) {
    val centerX = size.width / 2f
    val pivotY = 4.dp.toPx()

    // Fixed ceiling fixture glow (warm sun aura in light mode, subtle cool sage aura in dark mode).
    val glowRadius = 22.dp.toPx()
    val glowColor = lerp(Color(0x55F5C85B), Color(0x2EB4D5A1), darkness)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowColor, glowColor.copy(alpha = 0f)),
            center = Offset(centerX, 6.dp.toPx()),
            radius = glowRadius,
        ),
        radius = glowRadius,
        center = Offset(centerX, 6.dp.toPx()),
    )

    // Ceiling mount collar.
    val mountColor = lerp(Color(0xFF7B6334), Color(0xFF8C968E), darkness)
    val mountHighlight = lerp(Color(0xFFD8B96A), Color(0xFFB4D5A1), darkness)
    drawRoundRect(
        color = mountColor,
        topLeft = Offset(centerX - 10.dp.toPx(), 0f),
        size = Size(20.dp.toPx(), 5.dp.toPx()),
        cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
    )
    drawRoundRect(
        color = mountHighlight.copy(alpha = 0.7f),
        topLeft = Offset(centerX - 6.dp.toPx(), 3.dp.toPx()),
        size = Size(12.dp.toPx(), 3.dp.toPx()),
        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
    )

    val chainTopY = 8.dp.toPx()
    val fobTopY = chainLengthPx + pullOffsetPx + slackOffsetPx
    val chainColor = lerp(Color(0xFFB28F46), Color(0xFF8E9B90), darkness)
    val beadBase = lerp(Color(0xFFD4AC55), Color(0xFFA2B1A4), darkness)
    val beadSpec = lerp(Color(0xFFFFF3C4), Color(0xFFD7EBD0), darkness)

    withTransform({
        rotate(degrees = swayDegrees, pivot = Offset(centerX, pivotY))
    }) {
        val slackBow = slackOffsetPx < -0.5f
        val bowX = if (slackBow) -slackOffsetPx * 0.55f * (if (swayDegrees >= 0f) 1f else -1f) else 0f
        val ctrlX = centerX + bowX
        val ctrlY = (chainTopY + fobTopY) / 2f

        // Fine chain cord connecting mount to fob clasp (bows gently when pushed upward).
        if (slackBow) {
            val cordPath = Path().apply {
                moveTo(centerX, chainTopY)
                quadraticTo(ctrlX, ctrlY, centerX, fobTopY)
            }
            drawPath(
                path = cordPath,
                color = chainColor,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
            )
        } else {
            drawLine(
                color = chainColor,
                start = Offset(centerX, chainTopY),
                end = Offset(centerX, fobTopY),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        // Evenly spaced metallic chain beads along the cord (following Bezier bow when slack).
        val beadStartY = chainTopY + 3.dp.toPx()
        val beadEndY = (fobTopY - 4.dp.toPx()).coerceAtLeast(beadStartY + 1f)
        val beadRadius = 2.05.dp.toPx()
        for (i in 0 until beadCount) {
            val t = if (beadCount > 1) i.toFloat() / (beadCount - 1) else 0f
            val omt = 1f - t
            val cx = if (slackBow) omt * omt * centerX + 2f * omt * t * ctrlX + t * t * centerX else centerX
            val cy = if (slackBow) {
                omt * omt * beadStartY + 2f * omt * t * ((beadStartY + beadEndY) / 2f) + t * t * beadEndY
            } else {
                beadStartY + (beadEndY - beadStartY) * t
            }
            drawCircle(
                color = beadBase,
                radius = beadRadius,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = beadSpec,
                radius = beadRadius * 0.42f,
                center = Offset(cx - beadRadius * 0.28f, cy - beadRadius * 0.28f),
            )
        }

        // Clasp ring above the lantern fob.
        drawCircle(
            color = chainColor,
            radius = 2.6.dp.toPx(),
            center = Offset(centerX, fobTopY),
            style = Stroke(width = 1.4.dp.toPx()),
        )

        // Teardrop / olive-lantern pull fob.
        val fobHeight = 22.dp.toPx()
        val fobWidth = 17.dp.toPx()
        val fobCenterY = fobTopY + fobHeight * 0.56f
        val fobScale = if (armed) 1.07f else 1f

        scale(scale = fobScale, pivot = Offset(centerX, fobTopY)) {
            val fobPath = Path().apply {
                val top = fobTopY + 1.5.dp.toPx()
                val bottom = fobTopY + fobHeight
                val halfW = fobWidth / 2f
                moveTo(centerX, top)
                cubicTo(
                    centerX + halfW * 0.72f, top + fobHeight * 0.16f,
                    centerX + halfW, top + fobHeight * 0.46f,
                    centerX + halfW * 0.88f, top + fobHeight * 0.74f,
                )
                cubicTo(
                    centerX + halfW * 0.76f, bottom - 1.dp.toPx(),
                    centerX + halfW * 0.34f, bottom,
                    centerX, bottom,
                )
                cubicTo(
                    centerX - halfW * 0.34f, bottom,
                    centerX - halfW * 0.76f, bottom - 1.dp.toPx(),
                    centerX - halfW * 0.88f, top + fobHeight * 0.74f,
                )
                cubicTo(
                    centerX - halfW, top + fobHeight * 0.46f,
                    centerX - halfW * 0.72f, top + fobHeight * 0.16f,
                    centerX, top,
                )
                close()
            }

            // Soft drop shadow beneath the fob.
            val shadowOffsetPx = 1.8.dp.toPx()
            withTransform({ translate(left = 0f, top = shadowOffsetPx) }) {
                drawPath(path = fobPath, color = Color.Black.copy(alpha = 0.18f))
            }

            val fobTopColor = lerp(Color(0xFFFFE58F), Color(0xFF2B352D), darkness)
            val fobBottomColor = lerp(Color(0xFFC88E2B), Color(0xFF1A221C), darkness)
            val rimColor = lerp(Color(0xFF8C631C), Color(0xFFB4D5A1), darkness)

            drawPath(
                path = fobPath,
                brush = Brush.verticalGradient(
                    colors = listOf(fobTopColor, fobBottomColor),
                    startY = fobTopY,
                    endY = fobTopY + fobHeight,
                ),
            )
            drawPath(
                path = fobPath,
                color = rimColor,
                style = Stroke(width = 1.35.dp.toPx()),
            )

            // Sun core (light mode) blending to crescent moon (dark mode).
            val sunAlpha = (1f - darkness).coerceIn(0f, 1f)
            if (sunAlpha > 0.02f) {
                drawCircle(
                    color = Color(0xFFFFFADC).copy(alpha = 0.9f * sunAlpha),
                    radius = 3.2.dp.toPx(),
                    center = Offset(centerX, fobCenterY),
                )
            }
            if (darkness > 0.02f) {
                val moonCenter = Offset(centerX + 0.4.dp.toPx(), fobCenterY + 0.5.dp.toPx())
                val moonRadius = 3.8.dp.toPx()
                val moonPath = Path().apply {
                    addOval(Rect(moonCenter - Offset(moonRadius, moonRadius), Size(moonRadius * 2f, moonRadius * 2f)))
                }
                val cutout = Path().apply {
                    val offset = Offset(moonRadius * 0.45f, -moonRadius * 0.25f)
                    addOval(Rect(moonCenter + offset - Offset(moonRadius * 0.85f, moonRadius * 0.85f), Size(moonRadius * 1.7f, moonRadius * 1.7f)))
                }
                val crescent = Path().apply {
                    op(moonPath, cutout, androidx.compose.ui.graphics.PathOperation.Difference)
                }
                drawPath(
                    path = crescent,
                    color = Color(0xFFB4D5A1).copy(alpha = darkness),
                )
            }
        }
    }
}
