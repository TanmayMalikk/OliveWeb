// Safe-app users: shows live Google-Maps-style Mapbox GL map and controls.
package com.olive.app.ui.users.user.location

import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.LocationSearching
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.olive.app.R
import com.olive.app.data.location.LocationRoute
import com.olive.app.data.location.MapLocationPoint
import com.olive.app.data.location.NearbySupportService
import com.olive.app.ui.shared.Ink
import com.olive.app.ui.shared.LocalOliveDark
import com.olive.app.ui.shared.Muted
import com.olive.app.ui.shared.OliveGreen
import com.olive.app.ui.shared.OliveOutline
import com.olive.app.ui.shared.OliveOutlinedButton as OutlinedButton
import com.olive.app.ui.shared.OlivePill
import com.olive.app.ui.shared.OliveSmallFloatingActionButton as SmallFloatingActionButton
import com.olive.app.ui.shared.OliveTextButton as TextButton
import com.olive.app.ui.shared.PaleOlive
import com.olive.app.ui.shared.RaisedPaper
import com.olive.app.ui.shared.walkthroughTarget
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import org.json.JSONObject

/**
 * Interactive 60fps Mapbox GL location map with native vector rotation, pins, and route rendering.
 *
 * @param points The location points to display on the map.
 * @param modifier The Compose modifier applied to the component.
 * @param ownPointUid The UID identifying the current user's marker.
 * @param showOwnPointInBlue Whether to render the user's own marker in blue.
 * @param route The active route and its navigation directions.
 * @param navigationActive Whether route guidance is currently running.
 * @param detailsOnlyForSelectedPoint Whether marker details are limited to the selected point.
 * @param userSearchEnabled Whether the map offers account search.
 * @param initialFollowUid The account UID the map should follow initially, if any.
 * @param selectedLocation The currently selected map location, if any.
 * @param onSelectedLocationChange Receives the new location when the user moves or selects a pin.
 * @param supportServices The mapped support services to display.
 * @param onSupportSelected Receives the support service selected on the map.
 * @param onViewportCenterChanged Receives the new center coordinates as the map moves.
 * @param headingUp Whether the map rotates to keep the current heading at the top.
 * @param headingDegrees The current heading in degrees.
 * @param headingState The observable heading used to update the map.
 * @param onToggleHeadingUp Runs when the user changes the map's heading mode.
 * @param compassEnabled Whether to show compass or heading controls.
 * @param fitSupportServices Whether to fit the support markers within the viewport.
 * @param bottomControlsPadding The extra spacing reserved beneath the map controls.
 * @param onUserGesture Runs when the user manually interacts with the map.
 * @param showControls Whether to render the map controls.
 */
@Composable
internal fun InteractiveLocationMap(
    points: List<MapLocationPoint>,
    modifier: Modifier = Modifier,
    ownPointUid: String? = points.firstOrNull()?.uid,
    showOwnPointInBlue: Boolean = false,
    route: LocationRoute? = null,
    navigationActive: Boolean = false,
    detailsOnlyForSelectedPoint: Boolean = false,
    userSearchEnabled: Boolean = false,
    initialFollowUid: String? = null,
    selectedLocation: Pair<Double, Double>? = null,
    onSelectedLocationChange: ((Double, Double) -> Unit)? = null,
    supportServices: List<NearbySupportService> = emptyList(),
    onSupportSelected: ((NearbySupportService) -> Unit)? = null,
    onViewportCenterChanged: ((Double, Double) -> Unit)? = null,
    headingUp: Boolean = false,
    headingDegrees: Float? = null,
    headingState: State<Float?>? = null,
    onToggleHeadingUp: (() -> Unit)? = null,
    compassEnabled: Boolean = true,
    fitSupportServices: Boolean = false,
    bottomControlsPadding: Dp = 28.dp,
    onUserGesture: (() -> Unit)? = null,
    showControls: Boolean = true,
    showFollowButton: Boolean = false,
) {
    val description = stringResource(R.string.location_map_accessibility)
    val lastKnownLabel = stringResource(R.string.location_last_known)
    val webView = remember { arrayOfNulls<WebView>(1) }
    var loadState by remember { mutableStateOf(MapLoadState.Loading) }
    var attempt by remember { mutableIntStateOf(0) }
    var following by remember { mutableStateOf(initialFollowUid != null) }
    var selectedFollowUid by remember { mutableStateOf(initialFollowUid) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var routeWasShown by remember { mutableStateOf(false) }
    var supportWereFitted by remember { mutableStateOf(false) }
    val mapBearingState = remember { mutableFloatStateOf(0f) }
    val hasRotatedBearing by remember { derivedStateOf { abs(mapBearingState.floatValue) >= 2f } }
    val lastCssSize = remember { intArrayOf(0, 0) }
    val darkTheme = LocalOliveDark.current

    val usesInternalCompass = onToggleHeadingUp == null && compassEnabled
    var internalHeadingUp by remember { mutableStateOf(false) }
    val headingReference = points.firstOrNull { it.uid == ownPointUid } ?: points.firstOrNull()
    val internalHeadingState = rememberDeviceHeadingState(
        enabled = usesInternalCompass && (internalHeadingUp || ownPointUid != null),
        latitude = headingReference?.latitude,
        longitude = headingReference?.longitude,
    )
    val fallbackHeadingState = rememberUpdatedState(headingDegrees)
    val activeHeadingState: State<Float?> =
        if (usesInternalCompass) internalHeadingState else (headingState ?: fallbackHeadingState)
    val effectiveHeadingUp = if (usesInternalCompass) internalHeadingUp else headingUp

    val currentSupportServices by rememberUpdatedState(supportServices)
    val currentSupportSelection by rememberUpdatedState(onSupportSelected)
    val currentViewportCallback by rememberUpdatedState(onViewportCenterChanged)
    val currentUserGestureCallback by rememberUpdatedState(onUserGesture)
    val currentHeadingUp by rememberUpdatedState(effectiveHeadingUp)
    val currentHeadingState by rememberUpdatedState(activeHeadingState)
    val currentNavigationActive by rememberUpdatedState(navigationActive)
    val currentUsesInternalCompass by rememberUpdatedState(usesInternalCompass)

    val followTargetUid = selectedFollowUid ?: if (navigationActive) ownPointUid
    else points.firstOrNull { it.live || it.lastKnown }?.uid ?: ownPointUid
    val matchingUsers = remember(points, searchQuery) {
        points.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
            .sortedBy { it.name.lowercase() }
    }

    LaunchedEffect(initialFollowUid) {
        if (initialFollowUid != null) {
            selectedFollowUid = initialFollowUid
            following = true
            if (loadState == MapLoadState.Ready) {
                webView[0]?.evaluateJavascript(
                    "window.oliveSetFollow(true,${JSONObject.quote(initialFollowUid)},true);",
                    null,
                )
            }
        }
    }

    LaunchedEffect(attempt) {
        delay(15.seconds)
        if (loadState == MapLoadState.Loading) loadState = MapLoadState.Error
    }

    /**
     * Encodes current user and contact points into JSON and pushes them to the WebView map.
     *
     * @param view The Android view associated with this callback.
     * @param moveCamera Whether to move the viewport to the selected point.
     */
    fun updatePoints(view: WebView, moveCamera: Boolean) {
        view.updateMapPoints(points, ownPointUid, showOwnPointInBlue, lastKnownLabel, moveCamera, detailsOnlyForSelectedPoint)
    }

    /**
     * Encodes directory support locations and pushes them to the WebView map.
     *
     * @param view The Android view associated with this callback.
     */
    fun updateSupportServices(view: WebView) {
        val fit = fitSupportServices && !supportWereFitted && supportServices.isNotEmpty() && !navigationActive
        view.updateMapServices(supportServices, fit)
        if (fit) supportWereFitted = true
    }

    /**
     * Serializes active turn-by-turn route coordinates and sends them to the WebView map.
     *
     * @param view The Android view associated with this callback.
     * @param fitRoute Whether to fit the route in the visible map area.
     */
    fun updateRoute(view: WebView, fitRoute: Boolean) {
        view.updateMapRoute(route, fitRoute)
    }

    /**
     * Notifies the WebView map when its CSS pixel dimensions change so the canvas resizes cleanly.
     *
     * @param view The Android view associated with this callback.
     */
    fun resizeMapIfChanged(view: WebView) {
        if (view.height <= 0 || view.width <= 0) return
        val density = view.resources.displayMetrics.density
        val cssWidth = (view.width / density).roundToInt().coerceAtLeast(1)
        val cssHeight = (view.height / density).roundToInt().coerceAtLeast(1)
        if (lastCssSize[0] == cssWidth && lastCssSize[1] == cssHeight) return
        lastCssSize[0] = cssWidth
        lastCssSize[1] = cssHeight
        view.evaluateJavascript("window.oliveResizeTo&&window.oliveResizeTo($cssHeight);", null)
    }

    /**
     * Pushes the picked incident coordinates or clears selection in the WebView map.
     *
     * @param view The Android view associated with this callback.
     */
    fun updateSelection(view: WebView) {
        val latitude = selectedLocation?.first ?: 0.0
        val longitude = selectedLocation?.second ?: 0.0
        view.evaluateJavascript(
            "window.oliveSetSelection(${onSelectedLocationChange != null},$latitude,$longitude);",
            null,
        )
    }

    // Targeted synchronization prevents 60ms compass updates from triggering WebGL resize/redraft churn.
    LaunchedEffect(points, ownPointUid, showOwnPointInBlue, detailsOnlyForSelectedPoint, loadState, attempt) {
        if (loadState == MapLoadState.Ready) webView[0]?.let { updatePoints(it, false) }
    }

    LaunchedEffect(fitSupportServices) {
        if (fitSupportServices) supportWereFitted = false
    }

    LaunchedEffect(supportServices, fitSupportServices, navigationActive, loadState, attempt) {
        if (loadState == MapLoadState.Ready) webView[0]?.let { updateSupportServices(it) }
    }

    LaunchedEffect(selectedLocation, onSelectedLocationChange != null, loadState, attempt) {
        if (loadState == MapLoadState.Ready) webView[0]?.let { updateSelection(it) }
    }

    LaunchedEffect(following, followTargetUid, loadState, attempt) {
        if (loadState == MapLoadState.Ready) webView[0]?.evaluateJavascript(
            "window.oliveSetFollow(" +
                "$following,${JSONObject.quote(followTargetUid.orEmpty())}," +
                "${selectedFollowUid != null && (userSearchEnabled || initialFollowUid != null)});",
            null,
        )
    }

    LaunchedEffect(navigationActive) {
        if (initialFollowUid == null || navigationActive) following = navigationActive
        if (!navigationActive) routeWasShown = false
    }

    LaunchedEffect(points, selectedFollowUid) {
        if (selectedFollowUid != null && selectedFollowUid != initialFollowUid && points.none { it.uid == selectedFollowUid }) {
            selectedFollowUid = null
            following = false
        }
    }

    LaunchedEffect(route, loadState, attempt) {
        if (loadState == MapLoadState.Ready) webView[0]?.let {
            updateRoute(it, route != null && !routeWasShown)
            routeWasShown = route != null
        }
    }

    LaunchedEffect(loadState, attempt, effectiveHeadingUp, navigationActive, activeHeadingState) {
        if (loadState != MapLoadState.Ready) return@LaunchedEffect
        snapshotFlow { activeHeadingState.value }
            .distinctUntilChanged()
            .collect { degrees ->
                val degArg = degrees?.takeIf { it.isFinite() }?.toString() ?: "null"
                webView[0]?.evaluateJavascript(
                    "window.oliveSetHeading($degArg,$effectiveHeadingUp,$navigationActive);",
                    null,
                )
                if (effectiveHeadingUp && degrees != null && degrees.isFinite()) {
                    mapBearingState.floatValue = degrees
                }
            }
    }

    LaunchedEffect(darkTheme, loadState, attempt) {
        webView[0]?.applyOliveMapBackground(darkTheme)
        if (loadState == MapLoadState.Ready) {
            webView[0]?.evaluateJavascript("window.oliveSetTheme&&window.oliveSetTheme($darkTheme);", null)
        }
    }

    val showCompassControl = compassEnabled || onToggleHeadingUp != null || hasRotatedBearing

    /** Renders the compass FAB to reset north or toggle heading-up rotation mode. */
    @Composable
    fun CompassFab() {
        SmallFloatingActionButton(
            onClick = {
                if (!effectiveHeadingUp && abs(mapBearingState.floatValue) >= 2f) {
                    mapBearingState.floatValue = 0f
                    webView[0]?.evaluateJavascript("window.oliveResetNorth();", null)
                } else {
                    if (!effectiveHeadingUp && !userSearchEnabled && followTargetUid != null) {
                        following = true
                    }
                    if (usesInternalCompass) {
                        if (internalHeadingUp) mapBearingState.floatValue = 0f
                        internalHeadingUp = !internalHeadingUp
                    } else {
                        if (effectiveHeadingUp) mapBearingState.floatValue = 0f
                        onToggleHeadingUp?.invoke()
                    }
                }
            },
            containerColor = if (effectiveHeadingUp) PaleOlive else RaisedPaper,
            contentColor = Ink,
            modifier = Modifier
                .border(
                    BorderStroke(1.dp, if (effectiveHeadingUp) MaterialTheme.colorScheme.primary else OliveOutline),
                    OlivePill,
                )
                .testTag("map_compass_mode"),
        ) {
            CompassNeedleIcon(
                bearingDegrees = mapBearingState.floatValue,
                contentDescription = stringResource(
                    if (effectiveHeadingUp) R.string.location_compass_toggle_heading_desc
                    else R.string.location_compass_toggle_north_desc
                ),
            )
        }
    }

    val mapSurfaceColor = if (darkTheme) ComposeColor(0xFF0F120F) else ComposeColor(0xFFF1EDE4)
    BoxWithConstraints(
        modifier
            .background(mapSurfaceColor)
            .semantics { contentDescription = description }
    ) {
        val compactHeight = maxHeight < 310.dp || (maxHeight - bottomControlsPadding) < 250.dp
        key(attempt) {
            AndroidView(
                factory = { context ->
                    createLocationMapWebView(
                        context = context,
                        onViewportCenter = if (onViewportCenterChanged == null) null else { latitude, longitude ->
                            currentViewportCallback?.invoke(latitude, longitude)
                        },
                        onSelectSupport = if (onSupportSelected == null) null else { id ->
                            currentSupportServices.firstOrNull { it.id == id }?.let { currentSupportSelection?.invoke(it) }
                        },
                        onSelectLocation = onSelectedLocationChange,
                        onGesture = {
                            following = false
                            if (currentUsesInternalCompass) internalHeadingUp = false
                            currentUserGestureCallback?.invoke()
                        },
                        onBearing = { mapBearingState.floatValue = it },
                        onResize = ::resizeMapIfChanged,
                        onError = { view -> if (webView[0] === view) loadState = MapLoadState.Error },
                        onReady = ready@{ view ->
                            if (webView[0] !== view) return@ready
                            loadState = MapLoadState.Ready
                            view.alpha = 1f
                            if (following && followTargetUid != null) {
                                view.evaluateJavascript(
                                    "window.oliveSetFollow(true,${JSONObject.quote(followTargetUid)},${selectedFollowUid != null && (userSearchEnabled || initialFollowUid != null)});",
                                    null,
                                )
                            }
                            updatePoints(view, moveCamera = !following || followTargetUid == null)
                            updateSupportServices(view)
                            updateRoute(view, route != null)
                            updateSelection(view)
                            val degArg = currentHeadingState.value?.takeIf { it.isFinite() }?.toString() ?: "null"
                            view.evaluateJavascript(
                                "window.oliveSetHeading($degArg,$currentHeadingUp,$currentNavigationActive);",
                                null,
                            )
                            if (onViewportCenterChanged != null) {
                                view.evaluateJavascript("window.oliveReportMapCenter();", null)
                            }
                        },
                        darkTheme = darkTheme,
                    ).apply {
                        webView[0] = this
                        alpha = 0f
                        loadOliveMap(darkTheme = darkTheme)
                    }
                },
                update = { view -> view.alpha = if (loadState == MapLoadState.Ready) 1f else 0f },
                onRelease = { view ->
                    view.stopLoading()
                    view.destroy()
                    if (webView[0] === view) webView[0] = null
                },
                modifier = Modifier.fillMaxSize().walkthroughTarget("location_map_view").testTag("location_map_view"),
            )
        }

        when {
            loadState == MapLoadState.Loading -> Box(Modifier.fillMaxSize().background(mapSurfaceColor))

            loadState == MapLoadState.Error -> Column(
                Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.location_map_unavailable), style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(
                    onClick = {
                        loadState = MapLoadState.Loading
                        lastCssSize[0] = 0
                        lastCssSize[1] = 0
                        attempt++
                    },
                    modifier = Modifier.testTag("map_retry"),
                ) {
                    Text(stringResource(R.string.retry))
                }
            }

            loadState == MapLoadState.Ready -> if (showControls) {
                val mapFabModifier = Modifier.border(
                    BorderStroke(1.dp, OliveOutline),
                    OlivePill,
                )
                Column(
                    Modifier.align(Alignment.TopEnd).padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val mapSurfaceColor = RaisedPaper
                    SmallFloatingActionButton(
                        onClick = { webView[0]?.evaluateJavascript("window.oliveZoomIn();", null) },
                        containerColor = mapSurfaceColor,
                        contentColor = Ink,
                        modifier = mapFabModifier.testTag("map_zoom_in"),
                    ) {
                        Icon(Icons.Outlined.Add, stringResource(R.string.location_zoom_in))
                    }
                    SmallFloatingActionButton(
                        onClick = { webView[0]?.evaluateJavascript("window.oliveZoomOut();", null) },
                        containerColor = mapSurfaceColor,
                        contentColor = Ink,
                        modifier = mapFabModifier.testTag("map_zoom_out"),
                    ) {
                        Icon(Icons.Outlined.Remove, stringResource(R.string.location_zoom_out))
                    }
                    if (userSearchEnabled) {
                        SmallFloatingActionButton(
                            onClick = { searchOpen = true },
                            containerColor = mapSurfaceColor,
                            contentColor = Ink,
                            modifier = mapFabModifier.testTag("search_user_location"),
                        ) {
                            Icon(Icons.Outlined.Search, stringResource(R.string.location_search_user))
                        }
                    }
                    if (showCompassControl && (!compactHeight || userSearchEnabled)) {
                        CompassFab()
                    }
                }

                if (!userSearchEnabled) {
                    val fabSurfaceColor = RaisedPaper
                    val needsRecenter = navigationActive && !following
                    /** Renders the map recenter button that re-engages follow mode and centers on the target. */
                    @Composable
                    fun RecenterFab() {
                        SmallFloatingActionButton(
                            onClick = {
                                if (followTargetUid != null) following = true
                                if (navigationActive) {
                                    if (usesInternalCompass) internalHeadingUp = true
                                    else if (!effectiveHeadingUp) onToggleHeadingUp?.invoke()
                                }
                                webView[0]?.evaluateJavascript("window.oliveRecenter($navigationActive);", null)
                            },
                            containerColor = if (needsRecenter) MaterialTheme.colorScheme.primary else fabSurfaceColor,
                            contentColor = if (needsRecenter) MaterialTheme.colorScheme.onPrimary else Ink,
                            modifier = Modifier
                                .border(
                                    BorderStroke(1.dp, if (needsRecenter) MaterialTheme.colorScheme.primary else OliveOutline),
                                    OlivePill,
                                )
                                .testTag("recenter_map"),
                        ) {
                            Icon(Icons.Outlined.MyLocation, stringResource(R.string.recenter_map))
                        }
                    }

                    /** Renders the toggle button controlling whether the camera follows the tracked marker. */
                    @Composable
                    fun FollowFab() {
                        SmallFloatingActionButton(
                            onClick = { if (followTargetUid != null) following = !following },
                            containerColor = if (following) MaterialTheme.colorScheme.primary else fabSurfaceColor,
                            contentColor = if (following) MaterialTheme.colorScheme.onPrimary else Ink,
                            modifier = Modifier
                                .border(
                                    BorderStroke(1.dp, if (following) MaterialTheme.colorScheme.primary else OliveOutline),
                                    OlivePill,
                                )
                                .testTag("follow_user_location"),
                        ) {
                            Icon(
                                if (following) Icons.Outlined.CenterFocusStrong else Icons.Outlined.LocationSearching,
                                stringResource(if (following) R.string.location_stop_following else R.string.location_follow_user),
                            )
                        }
                    }

                    if (compactHeight) {
                        Row(
                            Modifier.align(Alignment.BottomEnd).padding(end = 8.dp, bottom = bottomControlsPadding),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (showCompassControl) CompassFab()
                            RecenterFab()
                            if (showFollowButton) FollowFab()
                        }
                    } else {
                        Column(
                            Modifier.align(Alignment.BottomEnd).padding(end = 8.dp, bottom = bottomControlsPadding),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            RecenterFab()
                            if (showFollowButton) FollowFab()
                        }
                    }
                }
            }
        }

        if (userSearchEnabled && following) {
            points.firstOrNull { it.uid == selectedFollowUid }?.let { point ->
                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp).fillMaxWidth()
                        .testTag("followed_user_coordinates"),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = RaisedPaper,
                    contentColor = Ink,
                    border = BorderStroke(1.dp, OliveOutline),
                    shadowElevation = 6.dp,
                ) {
                    Column(
                        Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(point.name, style = MaterialTheme.typography.titleMedium)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (point.live && !point.lastKnown) ComposeColor(0xFFE53935)
                                        else ComposeColor(0xFFC52B25),
                                        CircleShape,
                                    ),
                            )
                            Text(
                                stringResource(if (point.live && !point.lastKnown) R.string.organization_map_live else R.string.location_last_known),
                                color = if (point.live && !point.lastKnown) androidx.compose.material3.MaterialTheme.colorScheme.primary else Muted,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        Text(
                            stringResource(R.string.incident_latitude) + ": " + point.latitude.toString(),
                            modifier = Modifier.testTag("followed_user_latitude"),
                        )
                        Text(
                            stringResource(R.string.incident_longitude) + ": " + point.longitude.toString(),
                            modifier = Modifier.testTag("followed_user_longitude"),
                        )
                        point.accuracy?.takeIf { it.isFinite() && it >= 0 }?.let {
                            Text(stringResource(R.string.organization_map_accuracy, it.toDouble()), style = MaterialTheme.typography.bodySmall)
                        }
                        if (point.updatedAt > 0) Text(
                            stringResource(
                                R.string.organization_map_updated,
                                DateTimeFormatter.ofPattern("MMM d, HH:mm:ss").withZone(ZoneId.systemDefault())
                                    .format(Instant.ofEpochMilli(point.updatedAt)),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                }
            }
        }
        if (searchOpen && userSearchEnabled) {
            AlertDialog(
                onDismissRequest = { searchOpen = false },
                title = { Text(stringResource(R.string.location_search_user)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it.take(80) },
                            label = { Text(stringResource(R.string.search)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("location_user_search_query"),
                        )
                        if (matchingUsers.isEmpty()) {
                            Text(stringResource(R.string.location_search_no_users))
                        } else {
                            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
                                items(matchingUsers, key = { it.uid }) { point ->
                                    TextButton(
                                        onClick = {
                                            selectedFollowUid = point.uid
                                            following = true
                                            searchOpen = false
                                            webView[0]?.evaluateJavascript(
                                                "window.oliveSetFollow(true,${JSONObject.quote(point.uid)},true);",
                                                null,
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("location_user_${point.uid}"),
                                    ) {
                                        Text(point.name, modifier = Modifier.fillMaxWidth())
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { searchOpen = false }) { Text(stringResource(R.string.cancel)) }
                },
                dismissButton = {
                    if (selectedFollowUid != null) {
                        TextButton(onClick = {
                            selectedFollowUid = null
                            following = false
                            searchOpen = false
                            webView[0]?.evaluateJavascript("window.oliveSetFollow(false,'');", null)
                        }) {
                            Text(stringResource(R.string.location_stop_following))
                        }
                    }
                },
            )
        }
    }
}

private enum class MapLoadState { Loading, Ready, Error }

/**
 * Draws a rotating compass dial with a red north-pointing needle at [bearingDegrees].
 *
 * @param bearingDegrees The direction of travel expressed in degrees.
 * @param contentDescription The accessibility label for the icon or control.
 */
@Composable
private fun CompassNeedleIcon(bearingDegrees: Float, contentDescription: String) {
    Box(
        modifier = Modifier.size(26.dp).semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        val needleShade = Muted
        val needleNorth = MaterialTheme.colorScheme.error
        val dialOutline = MaterialTheme.colorScheme.outline
        Canvas(Modifier.fillMaxSize().graphicsLayer { rotationZ = -bearingDegrees }) {
            val cx = size.width / 2f; val cy = size.height / 2f
            val dialRadius = size.minDimension * 0.44f; val needleLength = size.minDimension * 0.36f; val halfWidth = size.minDimension * 0.14f
            drawCircle(dialOutline, dialRadius, Offset(cx, cy), style = Stroke(width = 1.5.dp.toPx()))
            drawPath(Path().apply { moveTo(cx, cy - needleLength); lineTo(cx + halfWidth, cy); lineTo(cx - halfWidth, cy); close() }, needleNorth)
            drawPath(Path().apply { moveTo(cx, cy + needleLength); lineTo(cx + halfWidth, cy); lineTo(cx - halfWidth, cy); close() }, needleShade.copy(alpha = 0.72f))
            drawCircle(ComposeColor.White, 2.dp.toPx(), Offset(cx, cy))
            drawCircle(OliveGreen, 1.dp.toPx(), Offset(cx, cy))
        }
    }
}

/**
 * Filter chips below the map for saved-only directory markers, compass rotation mode, and place list.
 *
 * @param visibleCount The number of items currently visible in the list.
 * @param savedMappedCount The number of saved places with coordinates.
 * @param showSavedOnly Whether the list is filtered to saved items.
 * @param headingUp Whether the map rotates to keep the current heading at the top.
 * @param onToggleSavedOnly Runs when the user changes the saved-only filter.
 * @param onToggleHeadingUp Runs when the user changes the map's heading mode.
 * @param onOpenDirectoryList Runs when the user opens the support service list.
 */
@Composable
internal fun DirectoryMapFilterRow(
    visibleCount: Int,
    savedMappedCount: Int,
    showSavedOnly: Boolean,
    headingUp: Boolean,
    onToggleSavedOnly: () -> Unit,
    onToggleHeadingUp: () -> Unit,
    onOpenDirectoryList: () -> Unit,
) {
    val filterColors = FilterChipDefaults.filterChipColors(
        containerColor = RaisedPaper,
        labelColor = Ink,
        iconColor = MaterialTheme.colorScheme.primary,
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = showSavedOnly,
                onClick = onToggleSavedOnly,
                label = {
                    Text(
                        stringResource(R.string.support_map_filter_saved_only, savedMappedCount),
                        maxLines = 1,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (showSavedOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                colors = filterColors,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = showSavedOnly,
                    borderColor = OliveOutline,
                    selectedBorderColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.testTag("map_filter_saved_only"),
            )
            if (visibleCount > 0) {
                AssistChip(
                    onClick = onOpenDirectoryList,
                    label = {
                        Text(
                            stringResource(
                                if (showSavedOnly) R.string.support_saved_map_locations
                                else R.string.support_directory_map_locations,
                                visibleCount,
                            ),
                            maxLines = 1,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = RaisedPaper,
                        labelColor = Ink,
                        leadingIconContentColor = MaterialTheme.colorScheme.primary,
                    ),
                    border = AssistChipDefaults.assistChipBorder(
                        enabled = true,
                        borderColor = OliveOutline,
                    ),
                    modifier = Modifier.testTag("nearby_support_list"),
                )
            }
        }
        if (showSavedOnly && visibleCount == 0) {
            Text(
                stringResource(R.string.support_map_saved_empty),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.testTag("map_saved_empty_hint"),
            )
        }
    }
}
