// Fitness cover non-UI logic: coach SQLite history, food label/barcode scanning, and Health Connect sync.
package com.olive.app.ui.covers.fitness

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.graphics.BitmapFactory
import androidx.core.content.edit
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.HealthConnectFeatures
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.olive.app.ocr.PaddleOcrManager
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Determines whether a message or reply discusses workouts, exercises, or meal plans.
 *
 * @param query The user's query text.
 * @param reply The coach's response text.
 * @return True if workout or meal advice keywords are detected.
 */
internal fun isWorkoutOrMealAdvice(query: String, reply: String): Boolean {
    val keywords = listOf(
        "workout", "exercise", "routine", "gym", "training", "squat", "push-up", "lifting", "cardio",
        "meal", "diet", "recipe", "breakfast", "lunch", "dinner", "snack", "nutrition plan", "eating plan", "food plan",
    )
    val lowerQuery = query.lowercase()
    val lowerReply = reply.lowercase()
    return keywords.any { it in lowerQuery } || keywords.any { it in lowerReply }
}

/**
 * Persists and manages local SQLite chat history for [FitnessCoachPage] per fitness account.
 *
 * @property context Android context used to open the local SQLite database.
 * @property accountId Active fitness account identifier partitioned under [fitnessAccountKey].
 */
internal class FitnessCoachHistory(context: Context, accountId: String) {
    private val appContext = context.applicationContext
    private val owner = fitnessAccountKey(accountId)

    /**
     * Loads all stored conversation turns for this owner in chronological order.
     *
     * @return Ordered list of alternating user and model [CoachTurn] entries.
     */
    fun load(): List<CoachTurn> = HistoryDatabase(appContext).use { database ->
        database.readableDatabase.query(
            "exchanges",
            arrayOf("question", "reply"),
            "owner = ?",
            arrayOf(owner),
            null,
            null,
            "id ASC",
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(CoachTurn("user", cursor.getString(0)))
                    add(CoachTurn("model", cursor.getString(1)))
                }
            }
        }
    }

    /**
     * Appends a completed user question and model reply exchange to persistent history.
     *
     * @param question Question submitted by the user.
     * @param reply Response returned by the fitness coach service.
     */
    fun append(question: String, reply: String) {
        HistoryDatabase(appContext).use { database ->
            val exchange = ContentValues().apply {
                put("owner", owner)
                put("question", question)
                put("reply", reply)
            }
            database.writableDatabase.insertOrThrow("exchanges", null, exchange)
        }
    }

    /**
     * Clears all stored exchanges for this owner.
     */
    fun clear() {
        HistoryDatabase(appContext).use { database ->
            database.writableDatabase.delete("exchanges", "owner = ?", arrayOf(owner))
        }
    }

    private class HistoryDatabase(context: Context) : SQLiteOpenHelper(context, "fitness_coach.db", null, 1) {
        /**
         * Initializes the SQLite schema and owner index when the database is created.
         *
         * @param db Writable SQLite database handle being initialized.
         */
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE exchanges (
                    id INTEGER PRIMARY KEY,
                    owner TEXT NOT NULL,
                    question TEXT NOT NULL,
                    reply TEXT NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX exchanges_owner ON exchanges (owner, id)")
        }

        /**
         * Handles schema upgrades between database versions.
         *
         * @param db Writable SQLite database handle.
         * @param oldVersion Previous database schema version.
         * @param newVersion Target database schema version.
         */
        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }
}

/**
 * Extracts text from a captured nutrition label photo on-device using [PaddleOcrManager].
 *
 * @param context Android context used to access system services, resources, or storage.
 * @param bytes Raw byte array payload.
 * @return The extracted nutrition label text string.
 */
internal suspend fun readNutritionPhoto(context: Context, bytes: ByteArray): String {
    val engine = PaddleOcrManager(context.applicationContext)
    try {
        val result = engine.recognizeDocument(bytes)
        check(result.success)
        return result.extractedText
    } finally {
        withContext(NonCancellable) { engine.release() }
    }
}

/**
 * Scans a captured food package photo for EAN/UPC barcodes, falling back to label digit OCR when needed.
 *
 * @param context Android context used to access system services, resources, or storage.
 * @param bytes Raw byte array payload.
 * @return The zero-padded 13-digit barcode string, or `null` when unavailable or ambiguous.
 */
internal suspend fun readBarcodePhoto(context: Context, bytes: ByteArray): String? {
    // Decode the bars first; OCR of printed digits is a fallback for a damaged barcode.
    val options = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A)
        .build()
    val scanner = BarcodeScanning.getClient(options)
    val bitmap = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 2048) sample *= 2
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
    } ?: return null
    try {
        val results = withContext(NonCancellable) { scanner.process(InputImage.fromBitmap(bitmap, 0)).await() }
        val codes = results.mapNotNull { it.rawValue }.filter(::validFoodBarcode).map { it.padStart(13, '0') }.distinct()
        if (codes.size == 1) return codes.single()
        if (codes.size > 1) return null // Let the user reframe one label instead of choosing the wrong product.
    } finally {
        scanner.close()
        bitmap.recycle()
    }
    return barcodeFromLabelText(readNutritionPhoto(context, bytes))?.padStart(13, '0')
}

/**
 * Validates food barcode checksum and supported length (EAN-8, UPC-A, or EAN-13).
 *
 * @param value Input value to store, parse, or format.
 * @return `true` if [value] has a valid food barcode checksum, or `false` otherwise.
 */
internal fun validFoodBarcode(value: String): Boolean {
    if (value.length !in listOf(8, 12, 13) || value.any { !it.isDigit() }) return false
    val sum = value.dropLast(1).reversed().mapIndexed { index, digit -> digit.digitToInt() * if (index % 2 == 0) 3 else 1 }.sum()
    return (10 - sum % 10) % 10 == value.last().digitToInt()
}

/**
 * Extracts a unique valid barcode candidate from OCR text recognized on a package label.
 *
 * @param text Text string to display, parse, or send.
 * @return The single valid barcode string found in [text], or `null` when unavailable or ambiguous.
 */
internal fun barcodeFromLabelText(text: String): String? {
    val candidates = Regex("""(?<![0-9])(?:[0-9][ \t-]*){8,}(?![0-9])""")
        .findAll(text).map { it.value.filter(Char::isDigit) }.filter(::validFoodBarcode).distinct().toList()
    return candidates.singleOrNull()
}

/**
 * Parses a localized user-entered serving quantity within allowed storage bounds.
 *
 * @param value Input value to store, parse, or format.
 * @return The parsed serving amount, or `null` if invalid or out of range.
 */
internal fun parseServingAmount(value: String): Float? {
    val clean = value.trim()
    if (!Regex("""(?:[0-9]+(?:[.,][0-9]*)?|[.,][0-9]+)""").matches(clean)) return null
    return clean.replace(',', '.').toFloatOrNull()?.takeIf { it.isFinite() && it in 0.0001f..10_000f }
}

internal data class FoodPortion(val food: NutritionFood, val servings: Float)
internal data class ServingBasis(val amount: Float, val unit: String)

/**
 * Extracts normalized serving quantity and base unit (`g`, `ml`, or `oz`) from a serving description.
 *
 * @param description Description supplied to [servingBasis].
 * @return The resulting [ServingBasis], or `null` if no recognized quantity and unit are found.
 */
internal fun servingBasis(description: String): ServingBasis? {
    val match = Regex("""([0-9]+(?:[.,][0-9]+)?)\s*(kg|ml|oz|g|l)\b""", RegexOption.IGNORE_CASE).find(description) ?: return null
    val raw = match.groupValues[1].replace(',', '.').toFloatOrNull() ?: return null
    val unit = match.groupValues[2].lowercase()
    val amount = raw * if (unit == "kg" || unit == "l") 1000f else 1f
    return ServingBasis(amount, when (unit) { "kg" -> "g"; "l" -> "ml"; else -> unit }).takeIf { amount.isFinite() && amount > 0 }
}

/**
 * Collects the distinct measurement units available across a food's serving options.
 *
 * @param food Food supplied to [servingUnits].
 * @return List of distinct normalized measurement unit strings for [food].
 */
internal fun servingUnits(food: NutritionFood): List<String> = (listOf(food) + food.servingOptions)
    .mapNotNull { servingBasis(it.servingDescription)?.unit }.distinct()

/**
 * Computes a scaled [FoodPortion] matching a custom user quantity and unit against available serving options.
 *
 * @param food Food supplied to [customFoodPortion].
 * @param amount Amount supplied to [customFoodPortion].
 * @param unit Unit supplied to [customFoodPortion].
 * @return The scaled [FoodPortion], or `null` if the amount is invalid or incompatible with [unit].
 */
internal fun customFoodPortion(food: NutritionFood, amount: String, unit: String): FoodPortion? {
    val quantity = parseServingAmount(amount) ?: return null
    if (unit == "serving") return FoodPortion(food, quantity)
    val base = (listOf(food) + food.servingOptions).mapNotNull { option ->
        servingBasis(option.servingDescription)?.takeIf { it.unit == unit }?.let { option to it.amount }
    }.maxByOrNull { it.second } ?: return null
    val factor = quantity / base.second
    return FoodPortion(base.first, factor).takeIf { factor.isFinite() && factor in 0.0001f..10_000f }
}

internal object FitnessHealthConnect {
    private val readLock = Mutex()
    val permissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class),
    )

    /**
     * Checks whether Health Connect is available on the device.
     *
     * @param context Android context used to access system services, resources, or storage.
     * @return `true` when Health Connect is installed and available, or `false` otherwise.
     */
    fun available(context: Context): Boolean =
        HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    /**
     * Resolves the set of Health Connect permissions to request based on feature availability.
     *
     * @param client Health Connect client instance used to query supported features.
     * @return Set of Health Connect permission strings to request.
     */
    fun permissionsFor(client: HealthConnectClient): Set<String> =
        if (client.features.getFeatureStatus(HealthConnectFeatures.FEATURE_READ_HEALTH_DATA_IN_BACKGROUND) ==
            HealthConnectFeatures.FEATURE_STATUS_AVAILABLE
        ) {
            permissions + HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND
        } else {
            permissions
        }

    /**
     * Schedules periodic Health Connect synchronization via WorkManager.
     *
     * @param context Android context used to access system services, resources, or storage.
     * @param owner Firebase UID or account key owning the synchronized metrics.
     */
    fun schedule(context: Context, owner: String) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "fitness-health-${fitnessAccountKey(owner)}",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<FitnessHealthWorker>(15, TimeUnit.MINUTES)
                .setInputData(workDataOf("uid" to owner))
                .build(),
        )
    }

    /**
     * Reads aggregated steps and heart-rate samples from Health Connect since session start.
     *
     * @param context Android context used to access system services, resources, or storage.
     * @param owner Owner UID for which Health Connect metrics are being read.
     * @param background Whether this read is executing from a background worker.
     * @param authenticatedUid Provider returning the currently authenticated user UID.
     * @param healthProvider Provider returning a [HealthConnectClient] instance or `null`.
     */
    suspend fun read(
        context: Context,
        owner: String,
        background: Boolean = false,
        authenticatedUid: () -> String? = ::fitnessAuthenticatedUid,
        healthProvider: () -> HealthConnectClient? = {
            if (available(context)) HealthConnectClient.getOrCreate(context) else null
        },
    ): Unit = readLock.withLock {
        withContext(Dispatchers.IO) {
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
                    val result = client.readRecords(
                        ReadRecordsRequest(
                            HeartRateRecord::class,
                            timeRangeFilter = TimeRangeFilter.between(Instant.ofEpochMilli(maxOf(start, lastRead)), Instant.now()),
                            pageToken = page,
                        ),
                    )
                    result.records.forEach { record ->
                        record.samples.forEach { sample ->
                            if (sample.time.toEpochMilli() > lastRead && sample.beatsPerMinute in 30..240) {
                                samples += HeartRateSample(sample.time.toEpochMilli(), sample.beatsPerMinute.toInt())
                            }
                        }
                    }
                    page = result.pageToken?.takeIf(String::isNotBlank)
                } while (page != null)
            }
            // Reads begun in an old login session cannot be applied to a new session, including A -> B -> A.
            if (authenticatedUid() != owner || session.getString("sessionId", null) != token) return@withContext
            FitnessStore(context, owner).recordHealthConnect(steps, samples, today)
            samples.maxOfOrNull { it.recordedAt }?.let { last -> local.edit { putLong("_hc_read_$today", last) } }
        }
    }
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
        return try {
            FitnessHealthConnect.read(applicationContext, owner, background = true)
            Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SecurityException) {
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
