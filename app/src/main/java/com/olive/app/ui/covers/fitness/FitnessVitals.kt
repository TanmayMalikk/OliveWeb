// Fitness cover users with a connected watch: shows today's heart-rate summary.
package com.olive.app.ui.covers.fitness

import com.olive.app.ui.shared.OliveCard as Card
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.olive.app.R
import com.olive.app.ui.shared.FitnessSurface
import com.olive.app.ui.shared.Ink
import com.olive.app.ui.shared.LightSage
import com.olive.app.ui.shared.LocalOliveDark
import com.olive.app.ui.shared.Muted
import com.olive.app.ui.shared.OliveGreen
import com.olive.app.ui.shared.PaleOlive
import com.olive.app.ui.shared.oliveScrollbar
import java.text.DateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Date
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.*
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.HealthConnectFeatures
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.work.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * Shows daily heart-rate ranges, averages, and watch status.
 *
 * @param snapshot Firestore or data snapshot containing the latest state.
 */
@Composable
internal fun FitnessVitalsPage(
    snapshot: FitnessSnapshot,
    listState: LazyListState = rememberLazyListState(),
) {
    val history = snapshot.heartRateHistory
    var selectedDate by remember { mutableStateOf(history.lastOrNull()?.date ?: LocalDate.now()) }
    var userSelectedDate by remember { mutableStateOf(false) }
    LaunchedEffect(history) {
        if (!userSelectedDate && history.isNotEmpty()) {
            selectedDate = history.last().date
        }
    }
    val selectedVitals = history.firstOrNull { it.date == selectedDate }
    LazyColumn(
        modifier = Modifier.fillMaxSize().oliveScrollbar(listState).testTag("fitness_vitals"),
        state = listState,
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = stringResource(R.string.fitness_vitals),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(R.string.fitness_vitals_today_description),
                    color = Muted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        item {
            HeartRateGraphCard(
                history = history,
                selectedDate = selectedDate,
                onDateSelected = { date ->
                    userSelectedDate = true
                    selectedDate = date
                },
            )
        }
        if (selectedVitals != null) {
            item {
                WatchStatusCard(selectedVitals, snapshot.watchConnected)
            }
            item {
                VitalsGrid(selectedVitals)
            }
            item {
                Text(
                    text = stringResource(R.string.fitness_vitals_resting_explanation),
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        } else {
            item {
                WatchMessageCard(
                    message = when {
                        history.isNotEmpty() -> stringResource(R.string.fitness_vitals_no_data)
                        snapshot.watchConnected -> stringResource(
                            R.string.fitness_vitals_waiting_for_reading
                        )
                        snapshot.watchSeenWithinFourteenDays -> stringResource(
                            R.string.fitness_vitals_no_recent_readings
                        )
                        else -> stringResource(R.string.fitness_vitals_watch_required)
                    }
                )
            }
        }
    }
}

/**
 * Draws up to 14 days of heart-rate ranges and the selected-day summary.
 *
 * @param history Collection of history values to process.
 * @param selectedDate Selected date supplied to [HeartRateGraphCard].
 * @param onDateSelected Callback invoked when date selected changes or occurs.
 */
@Composable
private fun HeartRateGraphCard(
    history: List<HeartRateVitals>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
) {
    val noData = stringResource(R.string.fitness_vitals_no_data)
    val overallLowest = history.minOfOrNull(HeartRateVitals::lowestBpm) ?: 0
    val overallPeak = history.maxOfOrNull(HeartRateVitals::peakBpm) ?: 0
    val selectedVitals = history.firstOrNull { it.date == selectedDate }
    val minimum = if (history.isEmpty()) 50f else {
        (floor(overallLowest / 25f) * 25f).coerceAtLeast(0f)
    }
    val maximum = if (history.isEmpty()) 200f else {
        (ceil(overallPeak / 25f) * 25f).coerceAtLeast(minimum + 50f)
    }
    val axisLabels = generateSequence(minimum.toInt()) { previous ->
        (previous + 25).takeIf { it <= maximum.toInt() }
    }.toList().asReversed()
    val endDate = LocalDate.now()
    val startDate = endDate.minusDays(13)
    val locale = LocalConfiguration.current.locales[0]
    val selectedDateText = selectedDate.format(
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    )
    val graphDescription = if (selectedVitals == null) {
        "$selectedDateText. $noData"
    } else {
        buildString {
            append(selectedDateText)
            append(". ")
            append(
                stringResource(
                    R.string.fitness_vitals_range,
                    selectedVitals.lowestBpm,
                    selectedVitals.peakBpm,
                )
            )
            append(". ")
            append(stringResource(R.string.fitness_vitals_average, selectedVitals.averageBpm))
        }
    }
    val previousDayLabel = stringResource(R.string.fitness_previous_day)
    val nextDayLabel = stringResource(R.string.fitness_next_day)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = FitnessSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = graphDescription
                },
            ) {
                Text(
                    text = stringResource(R.string.fitness_heart_rate_graph),
                    color = Ink,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = selectedDateText,
                    color = Muted,
                    style = MaterialTheme.typography.labelLarge,
                )
                if (selectedVitals != null) {
                    Text(
                        text = stringResource(
                            R.string.fitness_vitals_range,
                            selectedVitals.lowestBpm,
                            selectedVitals.peakBpm,
                        ),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(
                            R.string.fitness_vitals_average,
                            selectedVitals.averageBpm,
                        ),
                        color = Muted,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Box(
                Modifier.fillMaxWidth().height(170.dp).clearAndSetSemantics {
                    contentDescription = graphDescription
                    customActions = listOf(
                        CustomAccessibilityAction(previousDayLabel) {
                            if (selectedDate > startDate) {
                                onDateSelected(selectedDate.minusDays(1))
                                true
                            } else false
                        },
                        CustomAccessibilityAction(nextDayLabel) {
                            if (selectedDate < endDate) {
                                onDateSelected(selectedDate.plusDays(1))
                                true
                            } else false
                        },
                    )
                },
                contentAlignment = Alignment.Center,
            ) {
                val dark = LocalOliveDark.current
                val gridPrimary = if (dark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f) else LightSage
                val gridSecondary = if (dark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f) else LightSage.copy(alpha = 0.58f)
                val drawMuted = Muted
                val drawPrimary = androidx.compose.material3.MaterialTheme.colorScheme.primary
                Canvas(
                    Modifier.fillMaxSize().pointerInput(startDate, endDate) {
                        detectTapGestures { tap ->
                            val left = 42.dp.toPx()
                            val right = size.width - 6.dp.toPx()
                            val dayIndex = (
                                ((tap.x - left) / (right - left).coerceAtLeast(1f)) * 13f
                            ).roundToInt().coerceIn(0, 13)
                            onDateSelected(startDate.plusDays(dayIndex.toLong()))
                        }
                    }
                ) {
                    val left = 42.dp.toPx()
                    val right = size.width - 6.dp.toPx()
                    val top = 8.dp.toPx()
                    val bottom = size.height - 22.dp.toPx()
                    val width = right - left
                    val height = bottom - top
                    axisLabels.forEachIndexed { index, _ ->
                        val y = top + height * index / (axisLabels.size - 1).coerceAtLeast(1).toFloat()
                        drawLine(
                            color = gridPrimary,
                            start = Offset(left, y),
                            end = Offset(right, y),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                    val selectedDayIndex = java.time.temporal.ChronoUnit.DAYS
                        .between(startDate, selectedDate).toInt().coerceIn(0, 13)
                    val selectedX = left + width * selectedDayIndex / 13f
                    val dayWidth = width / 14f
                    drawRect(
                        color = gridSecondary,
                        topLeft = Offset(selectedX - dayWidth / 2f, top),
                        size = androidx.compose.ui.geometry.Size(dayWidth, height),
                    )
                    drawLine(
                        color = drawPrimary,
                        start = Offset(selectedX - dayWidth / 2f, bottom + 8.dp.toPx()),
                        end = Offset(selectedX + dayWidth / 2f, bottom + 8.dp.toPx()),
                        strokeWidth = 3.dp.toPx(),
                    )
                    // Draw heart-rate ranges only when the watch has sent readings.
                    if (history.isNotEmpty()) {
                        history.forEach { day ->
                            val dayIndex = java.time.temporal.ChronoUnit.DAYS
                                .between(startDate, day.date).toInt().coerceIn(0, 13)
                            val x = left + width * dayIndex / 13f
                            val lowFraction = (day.lowestBpm - minimum) / (maximum - minimum)
                            val peakFraction = (day.peakBpm - minimum) / (maximum - minimum)
                            val isSelected = day.date == selectedDate
                            drawCircle(
                                color = if (isSelected) drawPrimary else drawMuted,
                                radius = if (isSelected) 6.dp.toPx() else 4.dp.toPx(),
                                center = Offset(x, bottom - height * peakFraction),
                            )
                            drawLine(
                                color = if (isSelected) drawPrimary else drawMuted,
                                start = Offset(x, bottom - height * lowFraction),
                                end = Offset(x, bottom - height * peakFraction),
                                strokeWidth = if (isSelected) 12.dp.toPx() else 8.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.CenterStart).height(148.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    axisLabels.forEach { label ->
                        Text(label.toString(), color = Muted, style = MaterialTheme.typography.labelSmall)
                    }
                }
                // Place the no-data message over an empty heart-rate chart.
                if (history.isEmpty()) {
                    Text(
                        text = noData,
                        modifier = Modifier.clip(RoundedCornerShape(18.dp))
                            .background(FitnessSurface.copy(alpha = 0.92f)).padding(16.dp),
                        color = Muted,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 42.dp, end = 6.dp)
                    .clearAndSetSemantics { },
            ) {
                (0L..13L).forEach { offset ->
                    val date = startDate.plusDays(offset)
                    val selected = date == selectedDate
                    Box(
                        modifier = Modifier.weight(1f).height(48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = { onDateSelected(date) },
                            ).semantics {
                                contentDescription = date.format(
                                    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                                        .withLocale(locale)
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = date.dayOfMonth.toString(),
                            color = if (selected) androidx.compose.material3.MaterialTheme.colorScheme.primary else Muted,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Explains whether recent Wear OS heart-rate data is available.
 *
 * @param vitals Vitals supplied to [WatchStatusCard].
 * @param watchConnected Whether to apply watch connected.
 */
@Composable
private fun WatchStatusCard(vitals: HeartRateVitals, watchConnected: Boolean) {
    val locale = LocalConfiguration.current.locales[0]
    val dateText = if (vitals.date == LocalDate.now()) {
        stringResource(R.string.today)
    } else {
        vitals.date.format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
        )
    }
    val connectionText = stringResource(
        if (watchConnected) R.string.fitness_watch_connected else R.string.fitness_watch_not_connected
    )
    val updatedText = stringResource(
        R.string.fitness_vitals_updated,
        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(vitals.lastUpdatedAt)),
    )
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .clearAndSetSemantics {
                contentDescription = buildString {
                    append(connectionText)
                    append(". ")
                    append(dateText)
                    append(". ")
                    append(updatedText)
                }
            }
            .background(PaleOlive).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "•",
            color = if (watchConnected) androidx.compose.material3.MaterialTheme.colorScheme.primary else Muted,
            style = MaterialTheme.typography.headlineMedium,
        )
        Column {
            Text(
                text = stringResource(
                    if (watchConnected) {
                        R.string.fitness_watch_connected
                    } else {
                        R.string.fitness_watch_not_connected
                    }
                ),
                color = Ink,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.fitness_vitals_data_date, dateText),
                color = Muted,
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = stringResource(
                    R.string.fitness_vitals_updated,
                    DateFormat.getTimeInstance(DateFormat.SHORT)
                        .format(Date(vitals.lastUpdatedAt)),
                ),
                color = Muted,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

/**
 * Shows peak, lowest, resting, and average heart rate for the selected day.
 *
 * @param vitals Vitals supplied to [VitalsGrid].
 */
@Composable
private fun VitalsGrid(vitals: HeartRateVitals) {
    val bpm = stringResource(R.string.fitness_bpm)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            VitalsMetricCard(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.fitness_peak_heart_rate),
                value = vitals.peakBpm.toString(),
                unit = bpm,
            )
            VitalsMetricCard(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.fitness_lowest_heart_rate),
                value = vitals.lowestBpm.toString(),
                unit = bpm,
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            VitalsMetricCard(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.fitness_resting_heart_rate),
                value = vitals.restingBpm?.toString() ?: "—",
                unit = bpm,
            )
            VitalsMetricCard(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.fitness_average_heart_rate),
                value = vitals.averageBpm.toString(),
                unit = bpm,
            )
        }
    }
}

/**
 * Draws one heart-rate value with its label and unit.
 *
 * @param modifier Compose modifier applied to the root layout.
 * @param label Accessible label or display caption.
 * @param value Input value to store, parse, or format.
 * @param unit Unit supplied to [VitalsMetricCard].
 */
@Composable
private fun VitalsMetricCard(
    modifier: Modifier,
    label: String,
    value: String,
    unit: String,
) {
    Card(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = "$label, $value $unit"
        },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = FitnessSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(label, color = Muted, style = MaterialTheme.typography.labelLarge)
            Text(
                text = value,
                color = Ink,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
            )
            Text(unit, color = androidx.compose.material3.MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/**
 * Shows setup help when no Wear OS data has been received.
 *
 * @param message Chat message or remote payload.
 */
@Composable
private fun WatchMessageCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LightSage),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(20.dp),
            color = Ink,
        )
    }
}

internal object FitnessHealthConnect {
    private val readLock = Mutex()
    val permissions = setOf(HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class))

    /**
     * Checks whether Health Connect is available on the device.
     *
     * @param context Android context used to access system services, resources, or storage.
     * @return The resulting available.
     */
    fun available(context: Context) = HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    /**
     * Computes permissions for.
     *
     * @param client Client supplied to [permissionsFor].
     * @return List of resulting permissions for items.
     */
    fun permissionsFor(client: HealthConnectClient): Set<String> =
        if (client.features.getFeatureStatus(HealthConnectFeatures.FEATURE_READ_HEALTH_DATA_IN_BACKGROUND) ==
            HealthConnectFeatures.FEATURE_STATUS_AVAILABLE) {
            permissions + HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND
        } else permissions

    /**
     * Schedules the fitness health connect.
     *
     * @param context Android context used to access system services, resources, or storage.
     * @param owner Owner supplied to [schedule].
     */
    fun schedule(context: Context, owner: String) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("fitness-health-${fitnessAccountKey(owner)}",
            ExistingPeriodicWorkPolicy.KEEP, PeriodicWorkRequestBuilder<FitnessHealthWorker>(15, TimeUnit.MINUTES)
                .setInputData(workDataOf("uid" to owner)).build())
    }

    /**
     * Reads the fitness health connect.
     *
     * @param context Android context used to access system services, resources, or storage.
     * @param owner Owner supplied to [read].
     * @param background Whether to apply background.
     * @param authenticatedUid Function used to transform or provide authenticated user ID.
     * @param healthProvider Function used to transform or provide health provider.
     * @return The resulting read.
     */
    suspend fun read(
        context: Context,
        owner: String,
        background: Boolean = false,
        authenticatedUid: () -> String? = ::fitnessAuthenticatedUid,
        healthProvider: () -> HealthConnectClient? = {
            if (available(context)) HealthConnectClient.getOrCreate(context) else null
        },
    ) = readLock.withLock { withContext(Dispatchers.IO) {
        if (!FitnessAccountSync.ready.value || authenticatedUid() != owner) return@withContext
        val client = healthProvider() ?: return@withContext
        val granted = client.permissionController.getGrantedPermissions()
        if (background && HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND !in granted) return@withContext
        if (permissions.none { it in granted }) return@withContext
        val session = context.getSharedPreferences(FitnessWatchSync.SYNC_PREFERENCES, Context.MODE_PRIVATE)
        val startedAt = session.getLong("accountStartedAt", System.currentTimeMillis())
        val token = session.getString("sessionId", null)
        val today = LocalDate.now()
        val local = fitnessPreferences(context, owner)
        val dayStart = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val windowKey = "_hc_window_${today}_$startedAt"
        val baseKey = "_hc_base_${today}_$startedAt"
        if (!local.contains(baseKey)) local.edit(commit = true) {
            putLong(windowKey, System.currentTimeMillis())
            putInt(baseKey, FitnessStore(context, owner).snapshot().stepsToday)
        }
        val start = maxOf(dayStart, startedAt, local.getLong(windowKey, startedAt))
        if (start >= System.currentTimeMillis()) return@withContext
        val time = TimeRangeFilter.between(Instant.ofEpochMilli(start), Instant.now())
        val steps = if (HealthPermission.getReadPermission(StepsRecord::class) in granted) {
            val result = client.aggregate(AggregateRequest(metrics = setOf(StepsRecord.COUNT_TOTAL), timeRangeFilter = time))
            ((result[StepsRecord.COUNT_TOTAL] ?: 0L) + local.getInt(baseKey, 0)).coerceIn(0, 500_000).toInt()
        } else 0
        val samples = mutableListOf<HeartRateSample>()
        if (HealthPermission.getReadPermission(HeartRateRecord::class) in granted) {
            var page: String? = null
            val lastRead = local.getLong("_hc_read_$today", start)
            do {
                val result = client.readRecords(ReadRecordsRequest(HeartRateRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(Instant.ofEpochMilli(maxOf(start, lastRead)), Instant.now()),
                    pageToken = page))
                result.records.forEach { record -> record.samples.forEach { sample ->
                    if (sample.time.toEpochMilli() > lastRead && sample.beatsPerMinute in 30..240)
                        samples += HeartRateSample(sample.time.toEpochMilli(), sample.beatsPerMinute.toInt())
                } }
                page = result.pageToken?.takeIf(String::isNotBlank)
            } while (page != null)
        }
        // Reads begun in an old login session cannot be applied to a new session, including A -> B -> A.
        if (authenticatedUid() != owner || session.getString("sessionId", null) != token) return@withContext
        FitnessStore(context, owner).recordHealthConnect(steps, samples, today)
        samples.maxOfOrNull { it.recordedAt }?.let { last -> local.edit { putLong("_hc_read_$today", last) } }
    } }
}

internal class FitnessHealthWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    /**
     * Executes the scheduled WorkManager background task and returns the resulting work status.
     *
     * @return WorkManager [Result] indicating success, retry, or failure.
     */
    override suspend fun doWork(): Result {
        val owner = inputData.getString("uid") ?: return Result.failure()
        if (fitnessAuthenticatedUid() != owner) return Result.success()
        return try { FitnessHealthConnect.read(applicationContext, owner, background = true); Result.success() }
        catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
        catch (_: SecurityException) { Result.success() }
        catch (_: Exception) { Result.retry() }
    }
}

/**
 * Composes the fitness health connection UI element.
 *
 * @param accountId Account ID supplied to [FitnessHealthConnection].
 * @param enabled Whether this feature or control is currently enabled.
 */
@Composable
internal fun FitnessHealthConnection(accountId: String, enabled: Boolean) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var checked by androidx.compose.runtime.saveable.rememberSaveable(accountId) { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) {
        FitnessHealthConnect.schedule(context, accountId)
    }
    LaunchedEffect(accountId, enabled, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
            // Check once per cover visit, before launching: dismissal or permission-screen return must not loop.
            if (checked || !enabled || accountId == "guest" ||
                fitnessAuthenticatedUid() != accountId || !FitnessHealthConnect.available(context)) return@repeatOnLifecycle
            try {
                val client = HealthConnectClient.getOrCreate(context)
                val wanted = FitnessHealthConnect.permissionsFor(client)
                val missing = wanted - client.permissionController.getGrantedPermissions()
                checked = true
                if (missing.isNotEmpty()) launcher.launch(missing)
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
              catch (_: Exception) { /* An unavailable provider must not prevent the cover from opening. */ }
        }
    }
}

internal class FitnessHealthPrivacyActivity : androidx.activity.ComponentActivity() {
    /**
     * Initializes the component and sets up its state or UI when created by Android.
     *
     * @param savedInstanceState Previously saved instance state bundle, or null on a fresh creation.
     */
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(android.widget.TextView(this).apply {
            text = getString(R.string.fitness_health_privacy)
            textSize = 18f
            setPadding(32, 48, 32, 32)
        })
    }
}
