// Safe-app users: provides free-use GPS destination entry with 50ms/as-you-type autofill suggestions.
package com.olive.app.ui.users.user.location

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.SystemClock
import android.view.Surface as AndroidSurface
import android.view.WindowManager
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.olive.app.R
import com.olive.app.data.location.DestinationAutocompleteClient
import com.olive.app.data.location.DestinationSuggestion
import com.olive.app.data.location.DestinationSuggestionKind
import com.olive.app.data.location.RouteProfile
import com.olive.app.data.location.applyMagneticDeclination
import com.olive.app.data.location.computeTiltInvariantAzimuthDegrees
import com.olive.app.data.location.localDestinationSuggestions
import com.olive.app.data.location.parseCoordinates
import com.olive.app.data.location.selectPreferredHeading
import com.olive.app.data.location.shortestAngleDelta
import com.olive.app.data.location.smoothHeading
import com.olive.app.data.safety.HotlineResource
import com.olive.app.data.safety.HotlineResourceKind
import com.olive.app.ui.shared.AccessibleMessage
import com.olive.app.ui.shared.Muted
import com.olive.app.ui.shared.OliveButton as Button
import com.olive.app.ui.shared.OliveFilledIconButton as FilledIconButton
import com.olive.app.ui.shared.OliveIconButton as IconButton
import com.olive.app.ui.shared.OliveOutlinedButton as OutlinedButton
import com.olive.app.ui.shared.OliveTextButton as TextButton
import com.olive.app.ui.shared.RaisedPaper
import com.olive.app.ui.shared.WalkthroughInWindowDialog
import com.olive.app.ui.shared.requestFocusSafely
import com.olive.app.ui.shared.walkthroughTarget
import com.olive.app.ui.users.user.dashboard.hotlineKindLabel
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Searches for nearby places, addresses and coordinates and routes to the selected result.
 *
 * @param controller The controller that owns the screen's state and actions.
 * @param state The current state used to render the component.
 * @param directoryPlaces The mapped support resources available for local search.
 * @param routeNotConfigured The message shown when routing credentials are missing.
 * @param routeUnavailable The message shown when no route is available.
 * @param routeFailed The message shown when the route request fails.
 */
@Composable
internal fun FreeUseGpsDestinationCard(
    controller: LocationMapController,
    state: LocationMapState,
    directoryPlaces: List<HotlineResource>,
    routeNotConfigured: String,
    routeUnavailable: String,
    routeFailed: String,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by rememberSaveable(state.ownerUid) { mutableStateOf("") }
    var selectedQuery by remember { mutableStateOf<String?>(null) }
    var submittedQuery by remember { mutableStateOf<String?>(null) }
    var routeLookup by remember { mutableStateOf<Job?>(null) }
    var searchingRemote by remember { mutableStateOf(false) }
    var suggestions by remember { mutableStateOf<List<DestinationSuggestion>>(emptyList()) }
    var resolveError by remember { mutableStateOf<String?>(null) }
    val latestOwnPoint by rememberUpdatedState(state.ownPoint)

    val coordFormat = stringResource(R.string.location_gps_coordinates_label, "%1\$s")
    val coordSubtitle = stringResource(R.string.location_gps_coordinates_hint)
    val noMatchMessage = stringResource(R.string.location_gps_no_match)

    /**
     * Clears transient autocomplete suggestions and begins or queues navigation to ([lat], [lon]).
     *
     * @param title The heading displayed for the section or item.
     * @param lat The latitude in decimal degrees.
     * @param lon The longitude in decimal degrees.
     */
    fun startRouteTo(title: String, lat: Double, lon: Double) {
        selectedQuery = query
        suggestions = emptyList()
        resolveError = null
        controller.stopNavigation()
        if (latestOwnPoint != null) {
            controller.selectPrivateDestination(title, lat, lon)
            controller.startNavigation(routeNotConfigured, routeUnavailable, routeFailed)
        } else {
            controller.queuePrivateDestination(title, lat, lon, autoStart = true)
            controller.selectPrivateDestination(title, lat, lon)
        }
    }

    LaunchedEffect(query, directoryPlaces, selectedQuery, submittedQuery, state.ownPoint != null) {
        if (query == selectedQuery || query == submittedQuery) {
            searchingRemote = false
            suggestions = emptyList()
            return@LaunchedEffect
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            searchingRemote = false
            suggestions = emptyList()
            return@LaunchedEffect
        }
        val local = localDestinationSuggestions(
            query = trimmed,
            directoryPlaces = directoryPlaces,
            coordinateTitle = { formatted -> String.format(Locale.getDefault(), coordFormat, formatted) },
            coordinateSubtitle = coordSubtitle,
        )
        suggestions = local
        if (trimmed.length < 2 || parseCoordinates(trimmed) != null) {
            searchingRemote = false
            return@LaunchedEffect
        }
        delay(450.milliseconds)
        searchingRemote = true
        try {
            val proximity = latestOwnPoint
            val remote = DestinationAutocompleteClient.suggest(
                query = trimmed,
                proximityLatitude = proximity?.latitude,
                proximityLongitude = proximity?.longitude,
                includePlaces = true,
            )
            val seen = local.map { "${it.latitude},${it.longitude}" }.toMutableSet()
            val merged = local + remote.filter { seen.add("${it.latitude},${it.longitude}") }
            if (query.trim() == trimmed && selectedQuery != query && submittedQuery != query) suggestions = merged.take(6)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Keep instant local matches if remote lookup fails.
        } finally {
            searchingRemote = false
        }
    }

    /**
     * Updates the search text and clears results from the previous request.
     *
     * @param value The destination text currently entered by the user.
     */
    fun editQuery(value: String) {
        routeLookup?.cancel()
        routeLookup = null
        selectedQuery = null
        submittedQuery = null
        suggestions = emptyList()
        resolveError = null
        query = value.take(180)
    }

    /** Resolves and starts routing to the top suggestion or geocoded match for the current query. */
    fun submitFreeText() {
        val currentQuery = query.trim()
        if (currentQuery.isEmpty() || state.navigating || state.routeWorking || routeLookup?.isActive == true) return
        state.privateDestination?.takeIf { query == selectedQuery }?.let {
            startRouteTo(it.name, it.latitude, it.longitude)
            return
        }
        val origin = latestOwnPoint
        resolveError = null
        suggestions.firstOrNull()?.let { first ->
            val targetTitle = if (first.kind == DestinationSuggestionKind.Coordinates) currentQuery else first.title
            startRouteTo(targetTitle, first.latitude, first.longitude)
            return
        }
        submittedQuery = query
        routeLookup = scope.launch {
            try {
                val resolved = DestinationAutocompleteClient.resolveFreeText(
                    context = context,
                    query = currentQuery,
                    directoryPlaces = directoryPlaces,
                    proximityLatitude = origin?.latitude,
                    proximityLongitude = origin?.longitude,
                )
                if (query.trim() != currentQuery) return@launch
                if (resolved != null) {
                    query = resolved.title
                    startRouteTo(resolved.title, resolved.latitude, resolved.longitude)
                } else {
                    resolveError = noMatchMessage
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (query.trim() == currentQuery) resolveError = noMatchMessage
            } finally {
                if (routeLookup == coroutineContext[Job]) routeLookup = null
            }
        }
    }

    Column(
        Modifier.fillMaxWidth().walkthroughTarget("map_gps_destination_card").testTag("map_gps_destination_card"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = RaisedPaper,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
        ) {
            TextField(
                value = query,
                onValueChange = ::editQuery,
                placeholder = {
                    Text(
                        text = stringResource(R.string.location_gps_destination_hint),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Muted) },
                trailingIcon = {
                    Row(
                        modifier = Modifier.padding(end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { editQuery("") },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.Clear,
                                    stringResource(R.string.location_gps_clear_destination),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (query.isNotBlank() && !state.navigating) {
                            FilledIconButton(
                                onClick = { submitFreeText() },
                                enabled = !state.routeWorking && routeLookup?.isActive != true,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier.size(36.dp).testTag("map_gps_start_route"),
                            ) {
                                Icon(
                                    Icons.Outlined.Navigation,
                                    stringResource(R.string.location_gps_start_route),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { submitFreeText() }),
                modifier = Modifier.fillMaxWidth().testTag("map_gps_destination_input"),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = state.routeProfile == RouteProfile.DRIVING,
                onClick = { controller.setRouteProfile(RouteProfile.DRIVING) },
                enabled = !state.navigating,
                label = { Text(stringResource(R.string.location_route_driving), maxLines = 1) },
                leadingIcon = { Icon(Icons.Outlined.DirectionsCar, null, Modifier.size(16.dp)) },
                modifier = Modifier.testTag("map_route_profile_driving"),
            )
            FilterChip(
                selected = state.routeProfile == RouteProfile.WALKING,
                onClick = { controller.setRouteProfile(RouteProfile.WALKING) },
                enabled = !state.navigating,
                label = { Text(stringResource(R.string.location_route_walking), maxLines = 1) },
                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.DirectionsWalk, null, Modifier.size(16.dp)) },
                modifier = Modifier.testTag("map_route_profile_walking"),
            )
            Spacer(Modifier.weight(1f))
            if (state.privateDestination != null && !state.navigating) {
                TextButton(
                    onClick = {
                        editQuery("")
                        controller.clearPrivateDestination()
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(stringResource(R.string.location_gps_clear_destination), maxLines = 1)
                }
            }
        }

        if ((searchingRemote || routeLookup?.isActive == true) && suggestions.isEmpty()) {
            Text(
                stringResource(R.string.location_gps_searching),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }

        if (suggestions.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = RaisedPaper,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 4.dp,
            ) {
                Column {
                    suggestions.forEachIndexed { index, item ->
                        if (index > 0) HorizontalDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    query = item.title
                                    startRouteTo(item.title, item.latitude, item.longitude)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("map_gps_suggestion_$index"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = when (item.kind) {
                                    DestinationSuggestionKind.Coordinates -> Icons.Outlined.MyLocation
                                    DestinationSuggestionKind.DirectoryPlace -> Icons.Outlined.LocationOn
                                    DestinationSuggestionKind.BusinessOrLandmark -> Icons.Outlined.Storefront
                                    DestinationSuggestionKind.Address -> Icons.Outlined.Navigation
                                },
                                contentDescription = null,
                                tint = if (item.kind == DestinationSuggestionKind.DirectoryPlace) androidx.compose.material3.MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (item.subtitle.isNotBlank()) {
                                    Text(
                                        item.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Muted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        resolveError?.let { AccessibleMessage(it) }
    }
}

/**
 * Observes tilt-invariant true-north compass orientation and GPS movement bearing while [enabled] is true,
 * returning a [State] holding a circularly smoothed heading in `[0f, 360f)` without forcing caller recomposition.
 *
 * @param enabled Whether to subscribe to heading updates.
 * @param latitude The latitude in decimal degrees.
 * @param longitude The longitude in decimal degrees.
 * @param gpsBearing The GPS movement bearing in degrees, if a recent fix provides it.
 * @param gpsSpeedMetersPerSecond The latest GPS speed in meters per second, if available.
 * @return Observable heading in degrees clockwise from true north, or null before a reading is available.
 */
@Composable
internal fun rememberDeviceHeadingState(
    enabled: Boolean,
    latitude: Double? = null,
    longitude: Double? = null,
    gpsBearing: Float? = null,
    gpsSpeedMetersPerSecond: Float? = null,
): State<Float?> {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val headingState = remember { mutableStateOf<Float?>(null) }
    val compassAzimuth = remember { arrayOfNulls<Float>(1) }
    val latestGpsBearing by rememberUpdatedState(gpsBearing)
    val latestGpsSpeed by rememberUpdatedState(gpsSpeedMetersPerSecond)

    // Cache display rotation per configuration change so sensor events do not query system display services at 20 Hz.
    val cachedDisplayRotation = remember(context, configuration) {
        runCatching {
            if (Build.VERSION.SDK_INT >= 30) {
                context.display.rotation
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(WindowManager::class.java)?.defaultDisplay?.rotation
            }
        }.getOrNull() ?: AndroidSurface.ROTATION_0
    }
    val latestDisplayRotation by rememberUpdatedState(cachedDisplayRotation)

    // Cache magnetic declination per ~55 km grid cell so GeomagneticField runs only when location shifts significantly.
    val declinationDegrees = remember(
        latitude?.let { (it * 2.0).roundToInt() },
        longitude?.let { (it * 2.0).roundToInt() },
    ) {
        if (latitude != null && longitude != null &&
            latitude.isFinite() && longitude.isFinite() &&
            latitude in -90.0..90.0 && longitude in -180.0..180.0
        ) {
            runCatching {
                GeomagneticField(latitude.toFloat(), longitude.toFloat(), 0f, System.currentTimeMillis()).declination
            }.getOrDefault(0f)
        } else 0f
    }
    val latestDeclination by rememberUpdatedState(declinationDegrees)

    /**
     * Smooths incoming GPS or compass azimuth readings and updates heading state above 1.5 degrees.
     *
     * @param rawCompass The latest compass heading before smoothing or fallback.
     */
    fun publishIfChanged(rawCompass: Float?) {
        val candidate = selectPreferredHeading(latestGpsBearing, latestGpsSpeed, rawCompass) ?: return
        val current = headingState.value
        val next = smoothHeading(current, candidate, alpha = 0.28f)
        if (current == null || abs(shortestAngleDelta(current, next)) >= 1.5f) {
            headingState.value = next
        }
    }

    LaunchedEffect(enabled, gpsBearing, gpsSpeedMetersPerSecond, declinationDegrees) {
        if (!enabled) {
            headingState.value = null
            compassAzimuth[0] = null
        } else {
            publishIfChanged(compassAzimuth[0])
        }
    }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            onDispose {}
        } else {
            val sensorManager = context.getSystemService(SensorManager::class.java)
            if (sensorManager == null) {
                onDispose {}
            } else {
                val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
                    ?: sensorManager.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR)
                val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
                val gravity = FloatArray(3)
                val geomagnetic = FloatArray(3)
                var hasGravity = false
                var hasMagnetic = false
                val rawRotationMatrix = FloatArray(9)
                val remappedMatrix = FloatArray(9)
                var lastEmitElapsedMs = 0L

                /**
                 * Remaps sensor rotation matrices to match the current screen orientation.
                 *
                 * @param input The raw input to parse or validate.
                 * @return A rotation matrix aligned to the current display orientation.
                 */
                fun remapForDisplay(input: FloatArray): FloatArray = when (latestDisplayRotation) {
                    AndroidSurface.ROTATION_90 -> {
                        SensorManager.remapCoordinateSystem(input, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remappedMatrix)
                        remappedMatrix
                    }
                    AndroidSurface.ROTATION_180 -> {
                        SensorManager.remapCoordinateSystem(input, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remappedMatrix)
                        remappedMatrix
                    }
                    AndroidSurface.ROTATION_270 -> {
                        SensorManager.remapCoordinateSystem(input, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remappedMatrix)
                        remappedMatrix
                    }
                    else -> input
                }

                val listener = object : SensorEventListener {
                    /**
                     * Throttles orientation sensor updates and computes tilt-invariant true-north heading.
                     *
                     * @param event The latest sensor sample reported by Android.
                     */
                    override fun onSensorChanged(event: SensorEvent) {
                        val now = SystemClock.elapsedRealtime()
                        when (event.sensor.type) {
                            Sensor.TYPE_ROTATION_VECTOR,
                            Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                                SensorManager.getRotationMatrixFromVector(rawRotationMatrix, event.values)
                            }
                            Sensor.TYPE_ACCELEROMETER -> {
                                System.arraycopy(event.values, 0, gravity, 0, minOf(event.values.size, 3))
                                hasGravity = true
                                if (!hasMagnetic || !SensorManager.getRotationMatrix(rawRotationMatrix, null, gravity, geomagnetic)) {
                                    return
                                }
                            }
                            Sensor.TYPE_MAGNETIC_FIELD -> {
                                System.arraycopy(event.values, 0, geomagnetic, 0, minOf(event.values.size, 3))
                                hasMagnetic = true
                                if (!hasGravity || !SensorManager.getRotationMatrix(rawRotationMatrix, null, gravity, geomagnetic)) {
                                    return
                                }
                            }
                            else -> return
                        }
                        if (now - lastEmitElapsedMs < 50L) return
                        lastEmitElapsedMs = now
                        val matrix = remapForDisplay(rawRotationMatrix)
                        val magneticAzimuth = computeTiltInvariantAzimuthDegrees(matrix) ?: return
                        val trueAzimuth = applyMagneticDeclination(magneticAzimuth, latestDeclination)
                        compassAzimuth[0] = trueAzimuth
                        publishIfChanged(trueAzimuth)
                    }

                    /**
                     * Ignores sensor accuracy changes for the compass azimuth listener.
                     *
                     * @param sensor The source sensor supplied by Android.
                     * @param accuracy The sensor accuracy level reported by Android.
                     */
                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                }

                if (rotationSensor != null) {
                    sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
                } else {
                    accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                    magnetometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                }

                onDispose {
                    sensorManager.unregisterListener(listener)
                }
            }
        }
    }

    return remember(enabled, headingState) {
        androidx.compose.runtime.derivedStateOf { if (enabled) headingState.value else null }
    }
}

/**
 * Scrollable list of mapped hotline directory places with save toggles and quick inspection.
 *
 * @param places The directory places available to show or search.
 * @param savedIds The IDs of bookmarked directory resources.
 * @param onToggleSave Runs when the user changes whether the item is saved.
 * @param onSelect Runs when the user chooses an option.
 * @param onDismiss Runs when the user dismisses the dialog.
 * @param inWindow Whether the dialog is hosted in the current window.
 */
@Composable
internal fun DirectoryPlacesListDialog(
    places: List<HotlineResource>,
    savedIds: Set<String>,
    onToggleSave: (HotlineResource) -> Unit,
    onSelect: (HotlineResource) -> Unit,
    onDismiss: () -> Unit,
    inWindow: Boolean = false,
) {
    var selectedKind by remember { mutableStateOf<HotlineResourceKind?>(null) }
    val filteredPlaces = remember(places, selectedKind) {
        places.filter { selectedKind == null || it.kind == selectedKind }
    }
    val bodyContent: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedKind == null,
                    onClick = { selectedKind = null },
                    label = { Text(stringResource(R.string.support_tab_all)) },
                    modifier = Modifier.testTag("map_directory_filter_all"),
                )
                HotlineResourceKind.entries.forEach { kind ->
                    FilterChip(
                        selected = selectedKind == kind,
                        onClick = { selectedKind = kind },
                        label = { Text(hotlineKindLabel(kind)) },
                        modifier = Modifier.testTag("map_directory_filter_${kind.name.lowercase()}"),
                    )
                }
            }
            Text(
                stringResource(R.string.support_directory_map_locations, filteredPlaces.size),
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
            )
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = if (inWindow) 190.dp else 320.dp)) {
                items(filteredPlaces, key = { it.id }) { place ->
                    val saved = place.id in savedIds
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            TextButton(
                                onClick = { onSelect(place) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(place.name, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${hotlineKindLabel(place.kind)} · ${place.city}, ${place.region}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Muted,
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onToggleSave(place) }) {
                            Icon(
                                imageVector = if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(
                                    if (saved) R.string.support_unsave_resource else R.string.support_save_resource,
                                    place.name,
                                ),
                                tint = if (saved) MaterialTheme.colorScheme.error else Muted,
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
    if (inWindow) {
        WalkthroughInWindowDialog(
            dialogTargetId = "location_directory_dialog",
            title = { Text(stringResource(R.string.support_map_directory_title)) },
            onDismiss = onDismiss,
            confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
            text = bodyContent,
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.support_map_directory_title)) },
            text = bodyContent,
            confirmButton = {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
            },
        )
    }
}

/**
 * Renders the background location button composable.
 *
 * @param requestPermission Function used to transform or provide request permission.
 * @param autoExplain Whether to apply auto explain.
 * @param onExplained Callback invoked when explained changes or occurs.
 */
@Composable
internal fun BackgroundLocationButton(
    requestPermission: suspend () -> Boolean,
    autoExplain: Boolean = false,
    onExplained: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    var explain by remember { mutableStateOf(false) }
    var requesting by remember { mutableStateOf(false) }
    val pulse = rememberInfiniteTransition(label = "background_location_hint")
    val border by pulse.animateColor(
        initialValue = MaterialTheme.colorScheme.primary,
        targetValue = MaterialTheme.colorScheme.primaryContainer,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "location_button_border",
    )
    LaunchedEffect(autoExplain) {
        if (autoExplain) { explain = true; onExplained() }
    }
    val title = stringResource(R.string.location_background_access)
    OutlinedButton(onClick = { explain = true }, enabled = !requesting,
        border = BorderStroke(3.dp, border),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth().testTag("background_location")) { Text(title) }
    if (explain) BackgroundLocationPermissionDialog(
        onDismiss = { explain = false },
        onContinue = {
            explain = false
            requesting = true
            scope.launch { try { requestPermission() } finally { requesting = false } }
        },
    )
}

/**
 * Displays the background location permission dialog overlay.
 *
 * @param onDismiss Callback invoked when the dialog or sheet is dismissed.
 * @param onContinue Callback invoked when continue changes or occurs.
 */
@Composable
internal fun BackgroundLocationPermissionDialog(onDismiss: () -> Unit, onContinue: () -> Unit) {
    val context = LocalContext.current
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { withFrameNanos { }; focus.requestFocusSafely() }
    val help = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        stringResource(R.string.location_background_settings, context.packageManager.backgroundPermissionOptionLabel)
    } else stringResource(R.string.location_background_dialog)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.location_background_access)) },
        text = { Text(help) },
        confirmButton = {
            Button(onClick = onContinue,
                modifier = Modifier.focusRequester(focus).testTag("background_location_continue")) {
                Text(stringResource(R.string.next))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
