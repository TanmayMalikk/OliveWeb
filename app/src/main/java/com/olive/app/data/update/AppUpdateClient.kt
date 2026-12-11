package com.olive.app.data.update

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.work.*
import com.google.firebase.messaging.FirebaseMessaging
import com.olive.app.BuildConfig
import com.olive.app.data.network.oliveJson
import com.olive.app.data.network.toHexString
import com.olive.app.ui.shared.OliveTheme
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import org.json.JSONObject

// Downloads and verifies signed release updates before Android can install them.
internal class AppUpdateClient(
    private val context: Context,
    private val openConnection: (URL) -> HttpURLConnection = { it.openConnection() as HttpURLConnection },
) {
    /**
     * Reads the current release description without accepting redirects to an unrelated host.
     */
    fun fetchLatest(): AppReleaseManifest {
        val connection = openHttps(BuildConfig.UPDATE_MANIFEST_URL)
        try {
            connection.setRequestProperty("Accept", "application/json")
            connection.connect()
            check(connection.responseCode == HttpURLConnection.HTTP_OK) {
                "Release server returned ${connection.responseCode}"
            }
            val text = connection.inputStream.bufferedReader().use { reader ->
                val chars = CharArray(MAX_MANIFEST_LENGTH + 1)
                val length = reader.readNCharsCompat(chars)
                check(length <= MAX_MANIFEST_LENGTH) { "Release response is too large" }
                chars.concatToString(0, length)
            }
            return AppReleaseManifest.fromJson(text)
        } finally {
            connection.disconnect()
        }
    }

    /**
     * Prepares the target.
     */
    fun prepare(release: AppReleaseManifest): File = synchronized(downloadLock) {
        release.requireValid()
        val cached = File(context.filesDir, "updates/${fileName(release.versionCode)}")
        if (verifyFile(cached, release)) cached else download(release)
    }

    /**
     * Saves the APK to private app storage while checking its declared size and SHA-256 checksum.
     */
    fun download(release: AppReleaseManifest): File {
        release.requireValid()
        val destination = File(context.filesDir, "updates/${fileName(release.versionCode)}")
        destination.parentFile?.mkdirs()
        val temp = File(destination.parentFile, "${destination.name}.download")
        if (temp.exists()) temp.delete()
        val connection = openHttps(release.apkUrl)
        connection.connect()
        check(connection.responseCode == HttpURLConnection.HTTP_OK) {
            "APK download returned ${connection.responseCode}"
        }
        val digest = MessageDigest.getInstance("SHA-256")
        var totalBytes = 0L
        temp.outputStream().use { output ->
            connection.inputStream.use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    totalBytes += read
                    check(totalBytes <= release.sizeBytes) { "APK download exceeded declared size" }
                    digest.update(buffer, 0, read)
                    output.write(buffer, 0, read)
                }
            }
        }
        check(totalBytes == release.sizeBytes) { "APK download size did not match release manifest" }
        check(digest.digest().toHexString().equals(release.sha256, ignoreCase = true)) {
            "APK checksum did not match release manifest"
        }
        if (destination.exists()) destination.delete()
        check(temp.renameTo(destination)) { "Could not move verified APK into place" }
        check(verifyFile(destination, release)) { "Verified APK failed validation on disk" }
        return destination
    }

    /**
     * Validates an already downloaded release APK against the manifest before Android installs it.
     *
     * @param file Downloaded update file whose size and digest are checked.
     * @return True when verify file.
     */
    fun verifyFile(file: File, release: AppReleaseManifest): Boolean {
        if (!file.isFile || file.length() != release.sizeBytes) return false
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        if (!digest.digest().toHexString().equals(release.sha256, ignoreCase = true)) return false
        val packageArchive = context.packageManager.getPackageArchiveInfo(
            file.absolutePath,
            PackageManager.GET_ACTIVITIES,
        ) ?: return false
        val versionCode = packageArchive.longVersionCodeCompat()
        return packageArchive.packageName == release.packageName && versionCode == release.versionCode
    }

    /**
     * Opens HTTPS.
     *
     * @param url HTTPS update endpoint to open.
     */
    private fun openHttps(url: String): HttpURLConnection {
        val uri = URI(url)
        check(uri.scheme == "https") { "Only HTTPS update endpoints are permitted" }
        return openConnection(uri.toURL()).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = false
        }
    }

    /**
     * Computes long version code compat for this android content pm package info.
     *
     * @receiver The Android package metadata containing the installed version.
     */
    private fun android.content.pm.PackageInfo.longVersionCodeCompat(): Long =
        longVersionCode

    companion object {
        private const val MAX_MANIFEST_LENGTH = 64 * 1024
        private val downloadLock = Any()
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 30_000

        /**
         * Builds the local APK filename from the release version code.
         */
        fun fileName(versionCode: Long): String = "olive-$versionCode.apk"
    }
}

/**
 * Reads n chars compat on java io reader.
 *
 * @receiver The character stream to read.
 */
private fun java.io.Reader.readNCharsCompat(buffer: CharArray): Int {
    var length = 0
    while (length < buffer.size) {
        val count = read(buffer, length, buffer.size - length)
        if (count < 0) break
        length += count
    }
    return length
}

// Describes one signed Olive APK published by the release server.
@Serializable
internal data class AppReleaseManifest(
    val packageName: String,
    val versionCode: Long,
    val versionName: String,
    val minimumSupportedVersionCode: Long = 1L,
    val apkUrl: String,
    val sha256: String,
    val sizeBytes: Long,
    val publishedAt: String = "",
    val mandatory: Boolean = false,
    val releaseNotes: List<String> = emptyList(),
) {
    /**
     * Checks whether a newer release is mandatory for the installed app version.
     */
    fun requiresUpdate(installedVersion: Long) =
        versionCode > installedVersion && (mandatory || installedVersion < minimumSupportedVersionCode)

    /**
     * Serializes this app release manifest into a JSON object.
     *
     * @return JSON text of this release manifest.
     */
    fun toJson(): String = oliveJson.encodeToString(this)

    companion object {
        /**
         * Converts the small public REST response into values the updater can validate safely.
         *
         * @param text JSON text of a release manifest.
         * @return Release manifest rebuilt from the JSON text.
         */
        fun fromJson(text: String): AppReleaseManifest {
            val decoded = oliveJson.decodeFromString<AppReleaseManifest>(text)
            return decoded.copy(
                packageName = decoded.packageName.trim(),
                versionName = decoded.versionName.trim(),
                apkUrl = decoded.apkUrl.trim(),
                sha256 = decoded.sha256.lowercase().trim(),
                publishedAt = decoded.publishedAt.trim(),
                releaseNotes = decoded.releaseNotes.map(String::trim).filter(String::isNotEmpty),
            ).also(AppReleaseManifest::requireValid)
        }
    }

    /**
     * Rejects incomplete or unexpectedly large releases before any APK bytes are downloaded.
     */
    fun requireValid() {
        require(packageName == "com.olive.app") { "Unexpected Android package" }
        require(versionCode > 0L) { "Invalid version code" }
        require(versionName.length in 1..40) { "Invalid version name" }
        require(minimumSupportedVersionCode > 0L) { "Invalid minimum version" }
        require(minimumSupportedVersionCode <= versionCode) { "Minimum version is newer than the release" }
        require(sha256.matches(Regex("[a-f0-9]{64}"))) { "Invalid APK checksum" }
        require(sizeBytes in 1L..700L * 1024L * 1024L) { "Invalid APK size" }
        val url = URI(apkUrl)
        require(url.scheme == "https") { "APK must use HTTPS" }
        require(url.host in setOf("yourolivebranch.ca", "www.yourolivebranch.ca", "firebasestorage.googleapis.com")) {
            "APK host is not trusted"
        }
    }
}

internal data class AppUpdateOffer(
    val release: AppReleaseManifest,
    val required: Boolean,
)

/** Persists the latest available release across sessions. */
internal class AppUpdateStore(
    context: Context,
    private val installedVersion: Long = BuildConfig.VERSION_CODE.toLong(),
) {
    private val preferences = context.getSharedPreferences("olive_app_update", Context.MODE_PRIVATE)

    /**
     * Refreshes the app update store.
     */
    fun refresh(client: AppUpdateClient): AppReleaseManifest = synchronized(refreshLock) {
        client.fetchLatest().also(::publish)
    }

    /**
     * Returns the offer.
     */
    fun offer(): AppUpdateOffer? {
        val raw = preferences.getString(RELEASE, null) ?: return null
        val release = runCatching { AppReleaseManifest.fromJson(raw) }.getOrNull()
            ?.takeIf { it.versionCode > installedVersion } ?: return null
        return AppUpdateOffer(release, required = release.requiresUpdate(installedVersion))
    }

    /**
     * Publishes the app update store.
     */
    fun publish(release: AppReleaseManifest) {
        preferences.edit {
            if (release.versionCode > installedVersion) putString(RELEASE, release.toJson())
            else remove(RELEASE)
        }
    }

    /**
     * Starts observing the app update store.
     *
     * @param onOffer Called when offer is triggered.
     * @return Handle that stops offer observation when closed.
     */
    fun observe(onOffer: (AppUpdateOffer?) -> Unit): AutoCloseable {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> onOffer(offer()) }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onOffer(offer())
        return AutoCloseable { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    private companion object {
        val refreshLock = Any()
        const val RELEASE = "release"
    }
}

// Topic membership belongs to the installation and applies to every signed in role.
class AppUpdateRegistrationWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    /**
     * Runs the scheduled update check and reports the result to WorkManager.
     *
     * @return Work result that tells WorkManager whether to finish, retry or fail.
     */
    override suspend fun doWork(): Result = try {
        val messaging = FirebaseMessaging.getInstance()
        messaging.register().await()
        messaging.subscribeToTopic(AppUpdateScheduler.TOPIC_APP_UPDATES).await()
        Result.success()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        Result.retry()
    }
}

// Checks for a release update in the background and prepares it without interrupting the current screen.
internal class AppUpdateWorker(context: Context, parameters: WorkerParameters) :
    CoroutineWorker(context, parameters) {
    /**
     * A failed network check is retried later. A malformed or untrusted release is never installed.
     *
     * @return Work result for this update check: success, retry, or failure.
     */
    override suspend fun doWork(): Result = runCatching {
        val client = AppUpdateClient(applicationContext)
        val release = AppUpdateStore(applicationContext).refresh(client)
        if (release.versionCode <= BuildConfig.VERSION_CODE) return Result.success()
        if (inputData.getBoolean(CHECK_ONLY, false)) return Result.success()
        client.prepare(release)
        Result.success()
    }.getOrElse { error ->
        if (error is CancellationException) throw error
        if (runAttemptCount < 3 && error is java.io.IOException) Result.retry() else Result.failure()
    }

    companion object {
        const val CHECK_ONLY = "check_only"
    }
}

// Schedules periodic background update checks over unmetered Wi-Fi and handles FCM release broadcasts.
internal object AppUpdateScheduler {
    const val TOPIC_APP_UPDATES = "app_updates"
    private const val LEGACY_UPDATE_NOTIFICATION = 7401

    /**
     * Checks once after startup and then once per day on an unmetered connection because the APK is large.
     *
     * @param context Context used to schedule periodic update checks.
     */
    fun schedule(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancel(LEGACY_UPDATE_NOTIFICATION)
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.UNMETERED).build()
        val manager = WorkManager.getInstance(context)
        manager.enqueueUniqueWork(
            "olive-update-startup",
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<AppUpdateWorker>().setConstraints(constraints).build(),
        )
        manager.enqueueUniquePeriodicWork(
            "olive-update-daily",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<AppUpdateWorker>(24, TimeUnit.HOURS).setConstraints(constraints).build(),
        )
        if (BuildConfig.FIREBASE_CONFIGURED) {
            registerForUpdates(context)
        }
    }

    /**
     * Registers for updates.
     *
     * @param context Context used to enqueue the one-time update registration.
     */
    fun registerForUpdates(context: Context) {
        WorkManager.getInstance(context).enqueueUniqueWork(
            "olive-update-registration", ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<AppUpdateRegistrationWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build(),
        )
    }

    /**
     * Immediately enqueues an update check and download when an FCM release signal is received.
     *
     * @param context Context used to enqueue an immediate update check.
     */
    fun triggerNow(context: Context) {
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.UNMETERED).build()
        val manager = WorkManager.getInstance(context)
        manager.enqueueUniqueWork(
            "olive-update-manifest",
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<AppUpdateWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setInputData(workDataOf(AppUpdateWorker.CHECK_ONLY to true)).build(),
        )
        manager.enqueueUniqueWork(
            "olive-update-fcm",
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<AppUpdateWorker>().setConstraints(constraints).build(),
        )
    }
}

/**
 * Builds the Android settings intent for allowing Olive to install updates.
 *
 * @param context Context whose package name is used in the settings intent.
 */
internal fun installUpdatesPermissionIntent(context: Context) =
    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:${context.packageName}".toUri())

internal enum class AppUpdateStage { Preparing, Permission, Installing, Failed }

/** Prepares the signed APK off the UI thread, then hands it to Android for approval. */
class AppUpdateInstallerActivity : ComponentActivity() {
    private var stage by mutableStateOf(AppUpdateStage.Preparing)
    private lateinit var release: AppReleaseManifest
    private var preparedFile: File? = null
    private val permission = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (packageManager.canRequestPackageInstalls()) continueInstall()
    }
    private val packageInstaller = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        finish()
    }

    /**
     * Restores the release from the intent and sets up the update screen.
     *
     * @param savedInstanceState Saved state bundle, or null on a fresh launch.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        release = intent.getStringExtra(EXTRA_RELEASE_JSON)?.let { raw ->
            runCatching { AppReleaseManifest.fromJson(raw) }.getOrNull()
        }?.takeIf { it.versionCode > BuildConfig.VERSION_CODE } ?: run { finish(); return }
        setContent {
            OliveTheme {
                AppUpdateInstallerContent(release.versionName, stage, ::openPermission, ::prepare, ::finish)
            }
        }
        // Android reconnects any system activity result following a configuration change.
        if (savedInstanceState?.getBoolean(INSTALLING) == true) stage = AppUpdateStage.Installing else prepare()
    }

    /**
     * Records whether package installation has started so the activity can restore its state.
     */
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(INSTALLING, stage == AppUpdateStage.Installing)
        super.onSaveInstanceState(outState)
    }

    /**
     * Prepares the app update installer activity.
     */
    private fun prepare() {
        stage = AppUpdateStage.Preparing
        lifecycleScope.launch {
            try {
                preparedFile = withContext(Dispatchers.IO) { AppUpdateClient(applicationContext).prepare(release) }
                continueInstall()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                stage = AppUpdateStage.Failed
            }
        }
    }

    /**
     * Opens permission.
     */
    private fun openPermission() {
        try {
            permission.launch(installUpdatesPermissionIntent(this))
        } catch (_: android.content.ActivityNotFoundException) {
            stage = AppUpdateStage.Failed
        }
    }

    /**
     * Continues with the prepared APK or opens Android settings to request install permission.
     */
    private fun continueInstall() {
        val file = preparedFile ?: return
        if (!packageManager.canRequestPackageInstalls()) {
            stage = AppUpdateStage.Permission
            return
        }
        val uri = FileProvider.getUriForFile(this, "$packageName.documents", file)
        stage = AppUpdateStage.Installing
        try {
            packageInstaller.launch(Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            })
        } catch (_: android.content.ActivityNotFoundException) {
            stage = AppUpdateStage.Failed
        }
    }

    companion object {
        const val EXTRA_RELEASE_JSON = "release-json"
        private const val INSTALLING = "installing"
    }
}
