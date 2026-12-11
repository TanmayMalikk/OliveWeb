package com.olive.app.wear

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.health.services.client.HealthServices
import androidx.health.services.client.PassiveListenerService
import androidx.health.services.client.data.*
import androidx.work.*
import com.google.android.gms.wearable.*
import java.time.Instant
import kotlin.math.roundToInt

class WatchPhoneListener : WearableListenerService() {
    /**
     * Processes data layer events synced between the paired phone and watch.
     *
     * @param events Data layer events received from the paired phone.
     */
    override fun onDataChanged(events: DataEventBuffer) = apply(applicationContext, events)
    companion object {
        /**
         * Applies the watch phone listener.
         *
         * @param context Context used to store updates and publish the watch state.
         * @param events Data layer events to scan for session and daily updates.
         */
        fun apply(context: Context, events: DataEventBuffer) {
            var changed = false
            // Session first even when one buffer contains both account and summary updates.
            for (path in listOf(WatchFitnessData.SESSION, WatchFitnessData.DAILY)) events.forEach { event ->
                if (event.type == DataEvent.TYPE_CHANGED && event.dataItem.uri.path == path) {
                    val data = DataMapItem.fromDataItem(event.dataItem).dataMap
                    if (path == WatchFitnessData.SESSION) changed = WatchFitnessData.session(context, data) || changed
                    else WatchFitnessData.daily(context, data)
                }
            }
            if (changed) WatchFitnessData.publish(context)
        }
    }
}

class WatchPassiveFitnessService : PassiveListenerService() {
    /**
     * Handles the new data points received event.
     *
     * @param dataPoints Data points supplied to [onNewDataPointsReceived].
     */
    override fun onNewDataPointsReceived(dataPoints: DataPointContainer) {
        val boot = Instant.ofEpochMilli(System.currentTimeMillis() - SystemClock.elapsedRealtime())
        dataPoints.getData(DataType.STEPS_DAILY).forEach { point ->
            WatchFitnessData.steps(this, point.value.coerceIn(0, 500_000).toInt(), point.getEndInstant(boot).toEpochMilli(), passive = true)
        }
        dataPoints.getData(DataType.HEART_RATE_BPM).forEach { point ->
            if (point.value.isFinite()) WatchFitnessData.heart(this, point.value.roundToInt(), point.getTimeInstant(boot).toEpochMilli())
        }
        WatchFitnessData.publish(this)
    }
}

internal fun watchHeartRatePermission(): String =
    if (Build.VERSION.SDK_INT >= 36) "android.permission.health.READ_HEART_RATE"
    else Manifest.permission.BODY_SENSORS

internal fun watchBackgroundHealthPermission(): String =
    if (Build.VERSION.SDK_INT >= 36) "android.permission.health.READ_HEALTH_DATA_IN_BACKGROUND"
    else "android.permission.BODY_SENSORS_BACKGROUND"

internal object WatchPassiveRegistration {
    /**
     * Schedules the watch passive registration.
     *
     * @param context Context used to enqueue the passive registration work.
     */
    fun schedule(context: Context) {
        WorkManager.getInstance(context).enqueueUniqueWork("watch-passive-registration", ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<WatchPassiveRegistrationWorker>().build())
    }
}

class WatchPassiveRegistrationWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    /**
     * Registers the passive step and heart-rate listeners that the permissions allow.
     *
     * @return Success after registration or a permission refusal, retry on other errors.
     */
    override fun doWork(): Result = try {
        val client = HealthServices.getClient(applicationContext).passiveMonitoringClient
        val supported = client.getCapabilitiesAsync().get().supportedDataTypesPassiveMonitoring
        val types = mutableSetOf<DataType<*, *>>()
        fun allowed(value: String) = ContextCompat.checkSelfPermission(applicationContext, value) == PackageManager.PERMISSION_GRANTED
        if (allowed(Manifest.permission.ACTIVITY_RECOGNITION) && DataType.STEPS_DAILY in supported) types += DataType.STEPS_DAILY
        val heart = watchHeartRatePermission()
        val background = watchBackgroundHealthPermission()
        if (allowed(heart) && (Build.VERSION.SDK_INT < 33 || allowed(background)) && DataType.HEART_RATE_BPM in supported) types += DataType.HEART_RATE_BPM
        if (types.isNotEmpty()) client.setPassiveListenerServiceAsync(WatchPassiveFitnessService::class.java,
            PassiveListenerConfig.builder().setDataTypes(types).build()).get()
        Result.success()
    } catch (_: SecurityException) { Result.success() }
      catch (_: Exception) { Result.retry() }
}

class WatchFitnessBootReceiver : BroadcastReceiver() {
    /**
     * Reschedules passive registration after boot or app update.
     *
     * @param context Context used to enqueue the passive registration work.
     * @param intent Broadcast that started the receiver, such as boot completed or package replaced.
     */
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED)
            WatchPassiveRegistration.schedule(context)
    }
}
