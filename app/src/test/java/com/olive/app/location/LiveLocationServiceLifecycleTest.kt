package com.olive.app.location

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.*
import com.google.android.gms.tasks.Tasks
import com.google.firebase.database.*
import com.olive.app.R
import com.olive.app.data.account.AccountRole
import com.olive.app.data.account.CoverType
import com.olive.app.notification.CoverNotificationIdentity
import com.olive.app.security.EncryptionUtils
import com.olive.app.support.TestAndroidKeyStore
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.*
import org.mockito.stubbing.Answer
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LiveLocationServiceLifecycleTest {
    @Test
    fun sharingPublishesEncryptedMovementThrottlesStationaryUpdatesAndStopsOnCommand() {
        TestAndroidKeyStore.install().use {
            val app = RuntimeEnvironment.getApplication()
            shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
            val fused = mock(FusedLocationProviderClient::class.java)
            val database = mock(FirebaseDatabase::class.java)
            val refs = mutableMapOf<String, DatabaseReference>()
            val updates = mutableListOf<Map<String, Any?>>()
            val disconnect = mock(OnDisconnect::class.java)
            fun ref(path: String): DatabaseReference = refs.getOrPut(path) {
                mock(DatabaseReference::class.java, Answer { call -> when(call.method.name) {
                    "child" -> ref(path + "/" + call.getArgument<String>(0))
                    "push" -> ref(path + "/new")
                    "onDisconnect" -> disconnect
                    "updateChildren" -> { if(path == "") updates += call.getArgument<Map<String, Any?>>(0); Tasks.forResult<Void>(null) }
                    "orderByKey", "endAt" -> refs[path]
                    "removeValue" -> Tasks.forResult<Void>(null)
                    "get" -> Tasks.forResult(mock(DataSnapshot::class.java).also { `when`(it.children).thenReturn(emptyList()) })
                    else -> RETURNS_DEFAULTS.answer(call)
                } })
            }
            `when`(database.reference).thenReturn(ref(""))
            var callback: LocationCallback? = null
            var capturedRequest: LocationRequest? = null
            `when`(fused.requestLocationUpdates(any<LocationRequest>() ?: LocationRequest.Builder(1000).build(), any<LocationCallback>() ?: object:LocationCallback(){}, any<Looper>() ?: Looper.getMainLooper())).thenAnswer {
                capturedRequest = it.getArgument(0)
                callback = it.getArgument(1)
                Tasks.forResult<Void>(null)
            }
            mockStatic(LocationServices::class.java).use { locationServices ->
                locationServices.`when`<FusedLocationProviderClient> { LocationServices.getFusedLocationProviderClient(any<Context>()) }.thenReturn(fused)
                mockStatic(FirebaseDatabase::class.java).use { firebase ->
                    firebase.`when`<FirebaseDatabase> { FirebaseDatabase.getInstance(anyString()) }.thenReturn(database)
                    val original = Robolectric.buildService(LiveLocationService::class.java).get()
                    val service = original
                    val resources = spy(service.resources)
                    doReturn("Synthetic location sharing").`when`(resources).getString(anyInt())
                    val context = object : android.content.ContextWrapper(service.baseContext) { override fun getResources() = resources }
                    org.robolectric.util.ReflectionHelpers.setField(service, "mBase", context)
                    service.onCreate()
                    val key = EncryptionUtils.generateSymmetricKey()
                    LiveLocationKeyStore(service).save("owner", key)
                    service.getSharedPreferences("olive_location_sharing", 0).edit().putStringSet("live_contacts", setOf("friend")).apply()
                    val command = Intent().putExtra(LiveLocationService.OWNER_UID, "owner").putExtra(LiveLocationService.DISPLAY_NAME, "Synthetic user")
                        .putExtra(LiveLocationService.EXPIRES_AT, System.currentTimeMillis()+60000).putExtra(LiveLocationService.RESET_TRAIL, true)
                    assertEquals(Service.START_REDELIVER_INTENT, service.onStartCommand(command,0,1))
                    assertNull(service.onBind(null))
                    assertEquals(1_000L, capturedRequest?.intervalMillis)
                    assertNotNull("Database root was not resolved: " + mockingDetails(database).invocations, LiveLocationService::class.java.getDeclaredField("rootReference").apply { isAccessible=true }.get(service))
                    val baseTime = System.currentTimeMillis()
                    val first = Location("fixture").apply { latitude=53.0; longitude=-113.0; accuracy=5f; time=baseTime }
                    callback!!.onLocationResult(LocationResult.create(listOf(first)))
                    shadowOf(Looper.getMainLooper()).idle()
                    assertEquals(1, updates.size)
                    val row = updates.single()["liveLocations/owner"] as Map<*, *>
                    assertEquals(mapOf("friend" to true), row["authorized"])
                    val decoded = JSONObject(EncryptionUtils.decryptText(row["ciphertext"] as String,key))
                    assertEquals("Synthetic user", decoded.getString("name"))
                    assertEquals(53.0, decoded.getDouble("latitude"),0.0)
                    // Stationary jitter (6m drift / 60m poor-accuracy spike) must not upload or extend trail.
                    callback!!.onLocationResult(LocationResult.create(listOf(Location(first).apply { latitude=53.00005; accuracy=6f; time=baseTime + 1_000 })))
                    callback!!.onLocationResult(LocationResult.create(listOf(Location(first).apply { latitude=53.0003; accuracy=60f; time=baseTime + 2_000 })))
                    shadowOf(Looper.getMainLooper()).idle()
                    assertEquals(1, updates.size)
                    // Genuine movement uploads with trail entry.
                    callback!!.onLocationResult(LocationResult.create(listOf(Location(first).apply { latitude=53.001; accuracy=5f; speed=1.5f; time=baseTime + 3_000 })))
                    shadowOf(Looper.getMainLooper()).idle()
                    assertEquals(2, updates.size)
                    assertTrue(updates.last().keys.any { it.startsWith("liveLocationTrails/owner/") })
                    assertEquals(Service.START_REDELIVER_INTENT,service.onStartCommand(Intent().setAction(LiveLocationService.PING),0,2))
                    assertEquals(Service.START_NOT_STICKY,service.onStartCommand(Intent().setAction(LiveLocationService.STOP),0,3))
                    assertNull(LiveLocationKeyStore(service).load("owner"))
                    assertNull(LiveLocationState.current.value)
                    service.onDestroy()
                }
            }
        }
    }

    @Test
    fun missingOrExpiredSessionNeverStartsGpsTracking() {
        TestAndroidKeyStore.install().use {
            val service = Robolectric.buildService(LiveLocationService::class.java).get()
            assertEquals(Service.START_NOT_STICKY,service.onStartCommand(null,0,1))
            assertFalse(service.getSharedPreferences("olive_location_sharing",0).getBoolean("live_active",true))
            service.onDestroy()
        }
    }

    @Test
    fun locationServicesUseCoverSpecificNotificationTextForUsers() {
        val app = RuntimeEnvironment.getApplication()
        val preferences = app.getSharedPreferences("olive_notification_identity", Context.MODE_PRIVATE)
        val previous = preferences.all
        val liveService = Robolectric.buildService(LiveLocationService::class.java).get()
        val adminService = Robolectric.buildService(AdminLocationService::class.java).get()
        try {
            CoverNotificationIdentity.save(app, CoverType.FITNESS, AccountRole.USER)
            for (serviceNotification in listOf(liveService.notification(), adminService.notification())) {
                assertEquals("Olive Fitness", serviceNotification.extras.getCharSequence(Notification.EXTRA_TITLE).toString())
                assertEquals(
                    app.getString(R.string.location_notification_fitness_text),
                    serviceNotification.extras.getCharSequence(Notification.EXTRA_TEXT).toString(),
                )
            }

            CoverNotificationIdentity.save(app, CoverType.NEWS, AccountRole.USER)
            for (serviceNotification in listOf(liveService.notification(), adminService.notification())) {
                assertEquals(
                    app.getString(R.string.ui_daily_digest),
                    serviceNotification.extras.getCharSequence(Notification.EXTRA_TITLE).toString(),
                )
                assertEquals(
                    app.getString(R.string.location_notification_news_text),
                    serviceNotification.extras.getCharSequence(Notification.EXTRA_TEXT).toString(),
                )
            }

            CoverNotificationIdentity.save(app, CoverType.NEWS, AccountRole.SAFE_CONTACT)
            for (serviceNotification in listOf(liveService.notification(), adminService.notification())) {
                assertEquals(
                    app.getString(R.string.location_notification_title),
                    serviceNotification.extras.getCharSequence(Notification.EXTRA_TITLE).toString(),
                )
                assertEquals(
                    app.getString(R.string.location_notification_sharing_text),
                    serviceNotification.extras.getCharSequence(Notification.EXTRA_TEXT).toString(),
                )
            }
        } finally {
            liveService.onDestroy()
            adminService.onDestroy()
            preferences.edit().clear().apply {
                previous.forEach { (key, value) -> if (value is String) putString(key, value) }
            }.commit()
        }
    }

    @Test
    fun refreshNotificationUpdatesRunningServiceAndClearsWeakReferenceOnDestroy() {
        val app = RuntimeEnvironment.getApplication()
        val preferences = app.getSharedPreferences("olive_notification_identity", Context.MODE_PRIVATE)
        val previous = preferences.all
        val notificationManager = app.getSystemService(NotificationManager::class.java)
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val liveService = Robolectric.buildService(LiveLocationService::class.java).get()
        val adminService = Robolectric.buildService(AdminLocationService::class.java).get()
        try {
            val liveField = LiveLocationService::class.java.getDeclaredField("activeService").apply { isAccessible = true }
            val adminField = AdminLocationService::class.java.getDeclaredField("activeService").apply { isAccessible = true }
            liveField.set(null, java.lang.ref.WeakReference(liveService))
            adminField.set(null, java.lang.ref.WeakReference(adminService))

            CoverNotificationIdentity.save(app, CoverType.NEWS, AccountRole.USER)
            val postedTitles = shadowOf(notificationManager).allNotifications.map {
                it.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
            }
            assertTrue(app.getString(R.string.ui_daily_digest) in postedTitles)

            liveService.onDestroy()
            adminService.onDestroy()
            assertNull(liveField.get(null))
            assertNull(adminField.get(null))
            LiveLocationService.refreshNotificationIfRunning()
            AdminLocationService.refreshNotificationIfRunning()
        } finally {
            liveService.onDestroy()
            adminService.onDestroy()
            preferences.edit().clear().apply {
                previous.forEach { (key, value) -> if (value is String) putString(key, value) }
            }.commit()
        }
    }
}
