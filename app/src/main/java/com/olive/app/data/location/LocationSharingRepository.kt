package com.olive.app.data.location

import android.content.Context
import android.location.Location
import androidx.core.content.edit
import com.google.firebase.FirebaseApp
import com.google.firebase.database.*
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.olive.app.BuildConfig
import com.olive.app.data.account.AccountIdentity
import com.olive.app.data.account.DeliveryAddress
import com.olive.app.data.account.UserProfile
import com.olive.app.data.messaging.ChatSubscription
import com.olive.app.data.messaging.Friend
import com.olive.app.security.EncryptionUtils
import com.olive.app.security.KeyManager
import java.io.IOException
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.crypto.SecretKey
import javax.net.ssl.HttpsURLConnection
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject

data class LocationTrailPoint(val latitude: Double, val longitude: Double, val updatedAt: Long)

data class MapLocationPoint(
    val uid: String, val name: String, val latitude: Double, val longitude: Double,
    val updatedAt: Long, val live: Boolean, val accuracy: Float? = null,
    val lastKnown: Boolean = false, val trail: List<LocationTrailPoint> = emptyList()
)

internal object LocationDatabase {
    /**
     * Returns the instance used by location sharing.
     */
    fun instance(): FirebaseDatabase {
        val configured = BuildConfig.REALTIME_DATABASE_URL
        if (configured.isNotBlank()) return FirebaseDatabase.getInstance(configured)
        val project = runCatching { FirebaseApp.getInstance().options.projectId }.getOrNull()
            ?.takeIf { it.isNotBlank() } ?: "olive-21239"
        return FirebaseDatabase.getInstance("https://$project-default-rtdb.firebaseio.com")
    }
}

internal class SavedLocationUnavailableException :
    IllegalStateException("Saved location is unavailable")

internal interface LocationSharingPreferences {
    /**
     * Returns whether saved address sharing is enabled for this account.
     *
     * @param uid UID of the account whose saved address sharing flag is read.
     * @return True when static sharing enabled.
     */
    fun staticSharingEnabled(uid: String): Boolean
    /**
     * Turns saved address sharing on or off for one trusted contact.
     *
     * @param uid UID of the account whose saved address sharing flag is set.
     * @param enabled Whether saved address sharing is turned on for this account.
     */
    fun setStaticSharingEnabled(uid: String, enabled: Boolean)
}

private class AndroidLocationSharingPreferences(context: Context) : LocationSharingPreferences {
    private val values =
        context.getSharedPreferences("olive_location_sharing", Context.MODE_PRIVATE)

    /**
     * Location sharing. Reports whether static sharing enabled. It reads the value saved on this device.
     *
     * @param uid UID of the account whose stored flag is read from this device.
     */
    override fun staticSharingEnabled(uid: String) = values.getBoolean("static_$uid", false)
    /**
     * Saves whether trusted contacts may see this account's saved address.
     *
     * @param uid UID of the account whose stored flag is written on this device.
     * @param enabled New value for the saved address sharing flag.
     */
    override fun setStaticSharingEnabled(uid: String, enabled: Boolean) {
        values.edit { putBoolean("static_$uid", enabled) }
    }
}

// Location sharing. Defines address lookup for saved locations. Implementations return map coordinates for a delivery address.
internal fun interface AddressCoordinateResolver {
    /**
     * Reads valid latitude and longitude values from this location record.
     */
    suspend fun coordinates(address: DeliveryAddress): Pair<Double, Double>?
}

internal class AndroidAddressCoordinateResolver(private val context: Context) :
    AddressCoordinateResolver {
    /**
     * Reads valid latitude and longitude values from a route point.
     */
    override suspend fun coordinates(address: DeliveryAddress) = GeoapifyClient.coordinates(address)
        ?: DeviceLocation.coordinatesForAddress(context, address)
}

private class StaticLocationSharingDataSource(
    private val preferences: LocationSharingPreferences,
    private val resolver: AddressCoordinateResolver,
    private val firestore: FirebaseFirestore,
) {
    /**
     * Returns true when live sharing is switched on and has not expired.
     *
     * @param uid UID of the account whose sharing flag is checked.
     */
    fun enabled(uid: String) = preferences.staticSharingEnabled(uid)

    /**
     * Saves one live location point to the protected Firebase record.
     *
     * @param identity Identity whose saved address is shared with its contacts.
     * @param profile Profile whose name and address are published to contacts.
     * @param friends Trusted contacts that receive the saved address.
     * @param enabled Whether to publish the saved address or clear the shared records.
     */
    suspend fun update(
        identity: AccountIdentity,
        profile: UserProfile,
        friends: List<Friend>,
        enabled: Boolean
    ) {
        val collection =
            firestore.collection("sharedLocations").document(identity.uid).collection("recipients")
        val old = collection.get().await()
        val batch = firestore.batch()
        // Add each changed location field to the Firebase update.
        old.documents.forEach { batch.delete(it.reference) }
        // Only do this when enabled.
        if (enabled) {
            val coordinates =
                resolver.coordinates(profile.address) ?: throw SavedLocationUnavailableException()
            friends.forEach { friend ->
                val key = EncryptionUtils.generateSymmetricKey()
                val publicKey = friendPublicKey(firestore, friend)
                val payload =
                    JSONObject().put("name", profile.fullName).put("latitude", coordinates.first)
                        .put("longitude", coordinates.second)
                        .put("label", profile.address.generalLocation).toString()
                batch.set(
                    collection.document(friend.uid), mapOf(
                        "ownerUid" to identity.uid,
                        "recipientUid" to friend.uid,
                        "friendshipId" to friend.friendshipId,
                        "ciphertext" to EncryptionUtils.encryptText(payload, key),
                        "wrappedKey" to KeyManager.wrapKey(key, publicKey),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }
        batch.commit().await()
        preferences.setStaticSharingEnabled(identity.uid, enabled)
    }

    /**
     * Listens for live location changes and removes the listener when closed.
     *
     * @param friends Friends whose shared location rows are watched.
     * @param onUpdate Called with the sorted map points each time a friend's row changes.
     * @return Subscription that removes the Firestore listeners for each friend.
     */
    fun observe(
        currentUid: String,
        friends: List<Friend>,
        onUpdate: (List<MapLocationPoint>) -> Unit
    ): ChatSubscription {
        val points = mutableMapOf<String, MapLocationPoint>()
        /**
         * Sends the latest sorted locations to the map whenever one friend changes.
         */
        fun publish() = onUpdate(points.values.sortedBy { it.name })
        val listeners = friends.map { friend ->
            firestore.collection("sharedLocations").document(friend.uid).collection("recipients")
                .document(currentUid)
                .addSnapshotListener { row, _ ->
                    // Update the map only after Firebase has returned a location row.
                    if (row?.exists() == true) {
                        val decoded = runCatching {
                            val key =
                                KeyManager.unwrapKey(checkNotNull(row.getString("wrappedKey")))
                            JSONObject(
                                EncryptionUtils.decryptText(
                                    checkNotNull(row.getString("ciphertext")),
                                    key
                                )
                            )
                        }.getOrNull()
                        if (decoded != null) points[friend.uid] = MapLocationPoint(
                            friend.uid,
                            decoded.optString("name", friend.username),
                            decoded.getDouble("latitude"),
                            decoded.getDouble("longitude"),
                            row.getTimestamp("updatedAt")?.toDate()?.time ?: 0L,
                            false
                        )
                        else points.remove(friend.uid)
                    } else points.remove(friend.uid)
                    publish()
                }
        }
        return ChatSubscription { listeners.forEach { it.remove() } }
    }
}

private class LiveLocationSharingDataSource(
    private val firestore: FirebaseFirestore,
    private val databaseProvider: () -> FirebaseDatabase,
) {
    /**
     * Replaces the trusted contacts allowed to receive live location.
     *
     * @param ownerUid UID of the account sharing its live location.
     * @param friends Friends who should receive the live location key.
     */
    suspend fun setRecipients(ownerUid: String, friends: List<Friend>): SecretKey? {
        require(friends.none { it.uid == ownerUid })
        val recipients = friends.distinctBy { it.uid }
        val collection = firestore.collection("liveLocationShares").document(ownerUid).collection("recipients")
        val old = collection.get().await()
        val key = if (recipients.isEmpty()) null else EncryptionUtils.generateSymmetricKey()
        // Resolve every selected friend's key before making any changes.
        val wrapped = if (key == null) emptyList() else recipients.chunked(10).flatMap { group ->
            coroutineScope {
                group.map { friend ->
                    async { friend to KeyManager.wrapKey(key, friendPublicKey(firestore, friend)) }
                }.awaitAll()
            }
        }
        val selectedIds = recipients.mapTo(mutableSetOf()) { it.uid }
        old.documents.filterNot { it.id in selectedIds }.chunked(500).forEach { group ->
            val batch = firestore.batch()
            group.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
        // Rules can check the friendship three times per write. Six writes stay below
        // Firestore's 20 access-call limit even when rule reads are not cached.
        wrapped.chunked(6).forEach { group ->
            val batch = firestore.batch()
            group.forEach { (friend, envelope) ->
                batch.set(
                    collection.document(friend.uid), mapOf(
                        "ownerUid" to ownerUid,
                        "recipientUid" to friend.uid,
                        "friendshipId" to friend.friendshipId,
                        "wrappedKey" to envelope,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        }
        return key
    }

    /**
     * Records active live location metadata so backend notification triggers know session timing and recipients.
     *
     * @param ownerUid UID of the account whose live session is recorded.
     * @param recipientUids UIDs of the contacts allowed to receive the live session, capped at 25.
     * @param expiresAt Session expiry time in epoch milliseconds. It must be after the start time to activate.
     * @param active Whether to record an active session. Inactive sessions delete the record.
     * @param startedAt Session start time in epoch milliseconds.
     */
    suspend fun setSessionState(ownerUid: String, recipientUids: List<String>, expiresAt: Long, active: Boolean, startedAt: Long = System.currentTimeMillis()) {
        val doc = firestore.collection("liveLocationSessions").document(ownerUid)
        val cleanRecipients = recipientUids.filter { it.isNotBlank() && it != ownerUid }.distinct().take(25)
        if (active && cleanRecipients.isNotEmpty() && startedAt > 0L && expiresAt > startedAt) {
            doc.set(
                mapOf(
                    "ownerUid" to ownerUid,
                    "sessionId" to UUID.randomUUID().toString(),
                    "recipientUids" to cleanRecipients,
                    "active" to true,
                    "startedAt" to startedAt,
                    "expiresAt" to expiresAt,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        } else {
            runCatching { doc.delete().await() }
        }
    }

    /**
     * Listens for live location changes and removes the listener when closed.
     *
     * @param friends Friends whose live location rows are watched.
     * @param onUpdate Called with the visible map points each time live data changes.
     * @return Subscription that removes the share and live location listeners.
     */
    fun observe(
        currentUid: String,
        friends: List<Friend>,
        onUpdate: (List<MapLocationPoint>) -> Unit
    ): ChatSubscription {
        val points = mutableMapOf<String, MapLocationPoint>()
        val database = runCatching(databaseProvider).getOrNull()
            ?: return ChatSubscription { }
        val trails = mutableMapOf<String, MutableMap<String, LocationTrailPoint>>()
        /**
         * Sends recent or last known locations to the map after an update.
         */
        fun publish() =
            onUpdate(points.values.filter { it.lastKnown || System.currentTimeMillis() - it.updatedAt < 5 * 60_000 }
                .sortedBy { it.name })

        /**
         * Adds the recent route trail to a live location update when it is available.
         *
         * @param uid UID of the friend whose trail is attached to the live point.
         */
        fun attachTrail(uid: String) {
            val trail = trails[uid].orEmpty().values.sortedBy { it.updatedAt }
            points[uid]?.let {
                points[uid] = it.copy(trail = trail)
                publish()
            }
        }

        val liveListeners = mutableMapOf<String, LiveSubscription>()
        val shareListeners = friends.map { friend ->
            firestore.collection("liveLocationShares").document(friend.uid).collection("recipients")
                .document(currentUid)
                .addSnapshotListener { share, _ ->
                    liveListeners.remove(friend.uid)?.close()
                    points.remove(friend.uid)
                    trails.remove(friend.uid)
                    publish()
                    if (share?.exists() != true) return@addSnapshotListener
                    val key =
                        runCatching { KeyManager.unwrapKey(checkNotNull(share.getString("wrappedKey"))) }.getOrNull()
                            ?: return@addSnapshotListener
                    val reference = database.reference.child("liveLocations").child(friend.uid)
                    val trailQuery =
                        database.reference.child("liveLocationTrails").child(friend.uid)
                            .orderByChild("updatedAt")
                            .startAt((System.currentTimeMillis() - TRAIL_WINDOW_MILLIS).toDouble())
                    val listener = object : ValueEventListener {
                        /**
                         * Updates the map when Firebase reports a new live location.
                         *
                         * @param snapshot Snapshot of the friend's live location node, with updatedAt, ciphertext, and active fields.
                         */
                        override fun onDataChange(snapshot: DataSnapshot) {
                            val updated =
                                snapshot.child("updatedAt").getValue(Long::class.java) ?: 0L
                            val active =
                                snapshot.child("active").getValue(Boolean::class.java) == true
                            val decoded = runCatching {
                                JSONObject(
                                    EncryptionUtils.decryptText(
                                        checkNotNull(
                                            snapshot.child("ciphertext")
                                                .getValue(String::class.java)
                                        ), key
                                    )
                                )
                            }.getOrNull()
                            if (decoded != null && snapshot.child("authorized").child(currentUid)
                                    .getValue(Boolean::class.java) == true
                            )
                                points[friend.uid] = MapLocationPoint(
                                    friend.uid,
                                    decoded.optString("name", friend.username),
                                    decoded.getDouble("latitude"),
                                    decoded.getDouble("longitude"),
                                    updated,
                                    active,
                                    decoded.optDouble("accuracy").takeIf { !it.isNaN() }?.toFloat(),
                                    !active,
                                    trails[friend.uid].orEmpty().values.sortedBy { it.updatedAt })
                            else points.remove(friend.uid)
                            publish()
                        }

                        /**
                         * Reports a Firebase listener error and stops waiting for location updates.
                         *
                         * @param error Database error reported when the live location listener is cancelled.
                         */
                        override fun onCancelled(error: DatabaseError) {
                            points.remove(friend.uid)
                            publish()
                        }
                    }
                    val trailListener = object : ChildEventListener {
                        /**
                         * Adds a new route point from Firebase to the map trail.
                         *
                         * @param snapshot Trail point node added in Firebase.
                         */
                        override fun onChildAdded(
                            snapshot: DataSnapshot,
                            previousChildName: String?
                        ) = update(snapshot)

                        /**
                         * Replaces a route point after Firebase reports an edit.
                         *
                         * @param snapshot Trail point node whose values changed in Firebase.
                         */
                        override fun onChildChanged(
                            snapshot: DataSnapshot,
                            previousChildName: String?
                        ) = update(snapshot)

                        /**
                         * Removes a route point that was deleted from Firebase.
                         *
                         * @param snapshot Trail point node removed in Firebase.
                         */
                        override fun onChildRemoved(snapshot: DataSnapshot) {
                            trails[friend.uid]?.remove(snapshot.key)
                            attachTrail(friend.uid)
                        }

                        /**
                         * Reorders a route point when Firebase changes its position.
                         *
                         * @param snapshot Trail point node whose position in the list changed.
                         */
                        override fun onChildMoved(
                            snapshot: DataSnapshot,
                            previousChildName: String?
                        ) = Unit

                        /**
                         * Reports a Firebase listener error and stops waiting for location updates.
                         *
                         * @param error Database error reported when the trail listener is cancelled.
                         */
                        override fun onCancelled(error: DatabaseError) = Unit
                        /**
                         * Rebuilds the visible route trail whenever Firebase changes a point.
                         *
                         * @param snapshot Trail point node carrying an encrypted position and its updatedAt time.
                         */
                        private fun update(snapshot: DataSnapshot) {
                            val updated =
                                snapshot.child("updatedAt").getValue(Long::class.java) ?: return
                            if (updated < System.currentTimeMillis() - TRAIL_WINDOW_MILLIS) return
                            val decoded = runCatching {
                                JSONObject(
                                    EncryptionUtils.decryptText(
                                        checkNotNull(
                                            snapshot.child("ciphertext")
                                                .getValue(String::class.java)
                                        ), key
                                    )
                                )
                            }.getOrNull() ?: return
                            trails.getOrPut(friend.uid) { mutableMapOf() }[snapshot.key.orEmpty()] =
                                LocationTrailPoint(
                                    decoded.getDouble("latitude"),
                                    decoded.getDouble("longitude"),
                                    updated
                                )
                            attachTrail(friend.uid)
                        }
                    }
                    liveListeners[friend.uid] =
                        LiveSubscription(reference, listener, trailQuery, trailListener)
                    reference.addValueEventListener(listener)
                    trailQuery.addChildEventListener(
                        trailListener
                    )
                }
        }
        return ChatSubscription {
            shareListeners.forEach { it.remove() }
            liveListeners.values.forEach(LiveSubscription::close)
        }
    }

    private data class LiveSubscription(
        val location: DatabaseReference, val locationListener: ValueEventListener,
        val trail: Query, val trailListener: ChildEventListener
    ) {
        /**
         * Location sharing. Closes the active feature. It listens for new data and stops listening when the screen closes.
         */
        fun close() {
            location.removeEventListener(locationListener)
            trail.removeEventListener(trailListener)
        }
    }

    private companion object {
        const val TRAIL_WINDOW_MILLIS = 30 * 60_000L
    }
}

internal interface LocationSharingDataSource {
    /**
     * Location sharing. Reports whether static sharing enabled.
     *
     * @param uid UID of the account whose sharing flag is read.
     * @return True when static sharing enabled.
     */
    fun staticSharingEnabled(uid: String): Boolean
    /**
     * Publishes whether this account shares its saved address.
     *
     * @param identity Identity whose saved address is published to contacts.
     * @param profile Profile whose name and address are published to contacts.
     * @param friends Trusted contacts that receive the saved address.
     * @param enabled Whether saved address sharing is turned on.
     */
    suspend fun setStaticSharing(
        identity: AccountIdentity,
        profile: UserProfile,
        friends: List<Friend>,
        enabled: Boolean
    )

    /**
     * Updates which trusted contacts may read the current live location.
     *
     * @param ownerUid UID of the account sharing its live location.
     * @param friends Friends who should receive the live location key.
     */
    suspend fun setLiveRecipients(ownerUid: String, friends: List<Friend>): SecretKey?
    /**
     * Records or clears active live location session metadata for notification scheduling.
     *
     * @param ownerUid UID of the account whose live session is recorded or cleared.
     * @param recipientUids UIDs of the contacts allowed to receive the live session.
     * @param expiresAt Session expiry time in epoch milliseconds.
     * @param active Whether to record an active session.
     * @param startedAt Session start time in epoch milliseconds.
     */
    suspend fun setLiveSessionState(ownerUid: String, recipientUids: List<String>, expiresAt: Long, active: Boolean, startedAt: Long = System.currentTimeMillis()) = Unit
    /**
     * Watches static contacts for changes.
     *
     * @param friends Friends whose shared address rows are watched.
     * @param onUpdate Called with the sorted map points each time a shared address changes.
     * @return Subscription that stops the static contact listeners.
     */
    fun observeStaticContacts(
        currentUid: String,
        friends: List<Friend>,
        onUpdate: (List<MapLocationPoint>) -> Unit
    ): ChatSubscription

    /**
     * Watches live friends for changes.
     *
     * @param friends Friends whose live location rows are watched.
     * @param onUpdate Called with the visible map points each time live data changes.
     * @return Subscription that stops the live friend listeners.
     */
    fun observeLiveFriends(
        currentUid: String,
        friends: List<Friend>,
        onUpdate: (List<MapLocationPoint>) -> Unit
    ): ChatSubscription
}

/** Small facade over independent static-pin and live location stores. */
internal class LocationSharingRepository private constructor(
    private val staticLocations: StaticLocationSharingDataSource,
    private val liveLocations: LiveLocationSharingDataSource,
) : LocationSharingDataSource {
    constructor(
        context: Context,
        firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    ) : this(
        StaticLocationSharingDataSource(
            AndroidLocationSharingPreferences(context.applicationContext),
            AndroidAddressCoordinateResolver(context.applicationContext), firestore
        ),
        LiveLocationSharingDataSource(firestore, LocationDatabase::instance),
    )

    /**
     * Location sharing. Reports whether static sharing enabled.
     *
     * @param uid UID of the account whose sharing flag is read.
     */
    override fun staticSharingEnabled(uid: String) = staticLocations.enabled(uid)
    /**
     * Publishes whether this account shares its saved address.
     *
     * @param identity Identity whose saved address is published to contacts.
     * @param profile Profile whose name and address are published to contacts.
     * @param friends Trusted contacts that receive the saved address.
     * @param enabled Whether saved address sharing is turned on.
     */
    override suspend fun setStaticSharing(
        identity: AccountIdentity,
        profile: UserProfile,
        friends: List<Friend>,
        enabled: Boolean
    ): Unit =
        staticLocations.update(identity, profile, friends, enabled)

    /**
     * Updates which trusted contacts may read the current live location.
     *
     * @param ownerUid UID of the account sharing its live location.
     * @param friends Friends who should receive the live location key.
     * @return The encryption key for the updated recipients, or null when no key is available.
     */
    override suspend fun setLiveRecipients(ownerUid: String, friends: List<Friend>) =
        liveLocations.setRecipients(ownerUid, friends)

    /**
     * Records or clears live location session timing and recipient metadata.
     *
     * @param ownerUid UID of the account whose live session is recorded or cleared.
     * @param recipientUids UIDs of the contacts allowed to receive the live session.
     * @param expiresAt Session expiry time in epoch milliseconds.
     * @param active Whether to record an active session.
     * @param startedAt Session start time in epoch milliseconds.
     */
    override suspend fun setLiveSessionState(ownerUid: String, recipientUids: List<String>, expiresAt: Long, active: Boolean, startedAt: Long) =
        liveLocations.setSessionState(ownerUid, recipientUids, expiresAt, active, startedAt)

    /**
     * Watches static contacts for changes.
     *
     * @param friends Friends whose shared address rows are watched.
     * @param onUpdate Called with the sorted map points each time a shared address changes.
     */
    override fun observeStaticContacts(
        currentUid: String,
        friends: List<Friend>,
        onUpdate: (List<MapLocationPoint>) -> Unit
    ) =
        staticLocations.observe(currentUid, friends, onUpdate)

    /**
     * Watches live friends for changes.
     *
     * @param friends Friends whose live location rows are watched.
     * @param onUpdate Called with the visible map points each time live data changes.
     */
    override fun observeLiveFriends(
        currentUid: String,
        friends: List<Friend>,
        onUpdate: (List<MapLocationPoint>) -> Unit
    ) =
        liveLocations.observe(currentUid, friends, onUpdate)
}

/**
 * Keeps the saved friend public key name in one place for location sharing.
 *
 * @param friend Friend whose public key is looked up by username and verified against the stored UID.
 */
private suspend fun friendPublicKey(firestore: FirebaseFirestore, friend: Friend) =
    firestore.collection("messageDirectory").document(friend.username.lowercase()).get().await()
        .let { row ->
            require(row.getString("uid") == friend.uid) { "Contact encryption identity is unavailable" }
            KeyManager.decodePublicKey(row.getString("publicKey").orEmpty().ifBlank {
                error("Contact encryption key is unavailable")
            })
        }

// Users and approved supporters, looks up addresses and place suggestions.

data class AddressSuggestion(
    val id: String,
    val primary: String,
    val secondary: String,
    val address: DeliveryAddress
)

// Builds an address-suggestion request for Geoapify.
internal object GeoapifyClient {
    private const val MAX_CACHE_ENTRIES = 64
    private val cache = object : LinkedHashMap<String, List<AddressSuggestion>>(MAX_CACHE_ENTRIES, 0.75f, true) {
        /**
         * Evicts the least-recently-used Geoapify cache entry past [MAX_CACHE_ENTRIES].
         *
         * @param eldest The least recently used cache entry being considered for eviction.
         * @return True when the cache entry should be evicted to enforce the size limit.
         */
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<AddressSuggestion>>): Boolean =
            size > MAX_CACHE_ENTRIES
    }
    private val cacheLock = Any()
    private val sharedHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .callTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    val configured get() = BuildConfig.GEOAPIFY_API_KEY.isNotBlank()

    /**
     * Sends the typed address to Geoapify and converts its suggestions.
     *
     * @param query Address text typed by the user.
     * @param minLength The minimum required number of characters.
     * @param apiKey The credential used to make the API request.
     * @param openConnection Factory that opens the HTTPS connection for the request.
     */
    suspend fun autocomplete(
        query: String,
        cityOnly: Boolean,
        minLength: Int = 2,
        apiKey: String = BuildConfig.GEOAPIFY_API_KEY,
        openConnection: ((URL) -> HttpsURLConnection)? = null,
    ): List<AddressSuggestion> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (apiKey.isBlank() || trimmed.length < minLength) return@withContext emptyList()
        val key = "${trimmed.lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")}|$cityOnly"
        synchronized(cacheLock) { cache[key] }?.let { return@withContext it }

        val parameters = buildList {
            add("text=${encode(trimmed)}")
            add("format=json")
            add("filter=countrycode:ca")
            add("limit=5")
            if (cityOnly) add("type=city")
            add("apiKey=${encode(apiKey)}")
        }.joinToString("&")
        val url = "https://api.geoapify.com/v1/geocode/autocomplete?$parameters"
        val (succeeded, results) = if (openConnection == null) {
            fetchWithOkHttp(url)
        } else {
            fetchWithConnection(url, openConnection)
        }
        if (succeeded) {
            synchronized(cacheLock) { cache[key] = results }
        }
        results
    }

    /**
     * Executes a Geoapify autocomplete HTTP request asynchronously via the shared OkHttp client.
     *
     * @param url Geoapify autocomplete URL to request.
     * @return The request success flag and list of Geoapify suggestions.
     */
    private suspend fun fetchWithOkHttp(url: String): Pair<Boolean, List<AddressSuggestion>> {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .build()
        val call = sharedHttpClient.newCall(request)
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                /**
                 * Propagates the HTTP failure exception to the suspended caller.
                 *
                 * @param call Call that failed. Only the exception is passed to the caller.
                 * @param e The network exception reported by OkHttp.
                 */
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) continuation.resumeWithException(e)
                }

                /**
                 * Parses the HTTP response body into address suggestions and resumes the caller.
                 *
                 * @param call Call that produced the response.
                 * @param response The upstream response to read and validate.
                 */
                override fun onResponse(call: Call, response: Response) {
                    try {
                        val outcome = response.use { res ->
                            if (!res.isSuccessful) false to emptyList()
                            else true to parseGeoapifySuggestions(res.body.string())
                        }
                        if (continuation.isActive) continuation.resume(outcome)
                    } catch (failure: Exception) {
                        if (continuation.isActive) continuation.resumeWithException(failure)
                    }
                }
            })
        }
    }

    /**
     * Executes a Geoapify autocomplete request using an injected [HttpsURLConnection] factory.
     *
     * @param url Geoapify autocomplete URL to open over HTTPS.
     * @param openConnection Factory that opens the HTTPS connection for the request.
     * @return The request success flag and list of Geoapify suggestions.
     */
    private suspend fun fetchWithConnection(
        url: String,
        openConnection: (URL) -> HttpsURLConnection,
    ): Pair<Boolean, List<AddressSuggestion>> {
        currentCoroutineContext().ensureActive()
        val connection = openConnection(URL(url)).apply {
            connectTimeout = 5_000
            readTimeout = 5_000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
        }
        return try {
            if (connection.responseCode !in 200..299) false to emptyList()
            else true to parseGeoapifySuggestions(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }

    /** Clears all cached Geoapify address suggestions. */
    internal fun clearCache() {
        synchronized(cacheLock) { cache.clear() }
    }

    /**
     * Converts Geoapify result fields into map coordinates.
     */
    suspend fun coordinates(address: DeliveryAddress): Pair<Double, Double>? {
        address.latitude?.let { lat -> address.longitude?.let { return lat to it } }
        val query = listOf(address.line1, address.city, address.province, address.postalCode, address.country)
            .filter(String::isNotBlank).joinToString(", ")
        return autocomplete(query, false).firstOrNull()?.address?.let { value ->
            value.latitude?.let { lat -> value.longitude?.let { lat to it } }
        }
    }

    /**
     * Converts Geoapify results into the address suggestions shown by the app.
     */
    internal fun parseGeoapifySuggestions(raw: String): List<AddressSuggestion> = runCatching {
        val rows = JSONObject(raw).optJSONArray("results") ?: return@runCatching emptyList()
        (0 until rows.length()).mapNotNull { index ->
            suggestion(rows.optJSONObject(index) ?: return@mapNotNull null)
        }
    }.getOrDefault(emptyList())

    /**
     * Gives location sharing the suggestion it needs.
     */
    private fun suggestion(row: JSONObject): AddressSuggestion? {
        val lat = row.optDouble("lat", Double.NaN)
        val lon = row.optDouble("lon", Double.NaN)
        if (!lat.isFinite() || !lon.isFinite() || lat !in -90.0..90.0 || lon !in -180.0..180.0) return null
        val city = listOf(
            "city",
            "town",
            "village",
            "municipality",
            "county"
        ).firstNotNullOfOrNull { key -> row.optString(key).takeIf(String::isNotBlank) }.orEmpty()
        val line1 = row.optString("address_line1").ifBlank { row.optString("street") }
        val address = DeliveryAddress(
            line1 = line1.take(160),
            city = city.take(160),
            province = row.optString("state_code").ifBlank { row.optString("state") }.take(160),
            postalCode = row.optString("postcode").take(160),
            country = row.optString("country").ifBlank { "Canada" }.take(160),
            latitude = lat,
            longitude = lon
        )
        val formatted = row.optString("formatted").ifBlank {
            listOf(line1, city, address.province).filter(String::isNotBlank).joinToString(", ")
        }
        val primary = line1.ifBlank { city.ifBlank { formatted.substringBefore(',') } }
        return AddressSuggestion(
            row.optString("place_id", formatted),
            primary,
            formatted.removePrefix(primary).trimStart(',', ' '),
            address
        )
    }

    /**
     * Formats a Geoapify result as a readable address.
     */
    private fun encode(value: String) = URLEncoder.encode(value, Charsets.UTF_8.name())
}

/** Classification of an incoming GPS sample relative to the current stabilized anchor. */
internal sealed interface LocationFilterOutcome {
    data object Rejected : LocationFilterOutcome
    data class Initial(val coordinates: DeviceCoordinates) : LocationFilterOutcome
    data class AnchorRefined(val coordinates: DeviceCoordinates) : LocationFilterOutcome
    data class Stationary(val anchor: DeviceCoordinates) : LocationFilterOutcome
    data class Moving(val coordinates: DeviceCoordinates, val distanceMeters: Float) : LocationFilterOutcome
}

/**
 * Converts an Android [Location] fix into [DeviceCoordinates].
 *
 * @receiver Android platform location fix.
 * @param fallbackTimestamp Epoch milliseconds used when the fix omits a positive timestamp.
 * @return Normalized [DeviceCoordinates] preserving available accuracy, bearing, and speed.
 */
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

    /**
     * Evaluates [fix] against the current anchor and returns the stabilized outcome.
     *
     * @param fix Incoming device coordinate fix to classify.
     * @param nowMillis Current wall clock timestamp in epoch milliseconds.
     * @return [LocationFilterOutcome] indicating whether to reject, keep stationary, or emit movement.
     */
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

    /**
     * Clears any unconfirmed candidate coordinate fix while keeping the current anchor intact.
     */
    private fun clearPendingCandidate() {
        pendingCandidate = null
        pendingDistanceFromAnchor = 0f
    }

    /**
     * Calculates the geodesic distance in meters between two device coordinate fixes.
     *
     * @param a First device coordinate point.
     * @param b Second device coordinate point.
     * @return Distance between [a] and [b] in meters.
     */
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
