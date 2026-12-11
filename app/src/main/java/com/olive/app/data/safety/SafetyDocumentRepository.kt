// Safe app users and support staff, loads and saves a user’s safety documents.
package com.olive.app.data.safety

import com.olive.app.data.network.cloudStringMap

import android.content.Context
import com.google.firebase.firestore.*
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import com.olive.app.data.messaging.ChatSubscription
import com.olive.app.data.messaging.OutgoingMessage
import com.olive.app.data.media.MediaAccessError
import com.olive.app.data.media.MediaAccessException
import com.olive.app.data.media.MediaTicketDataSource
import com.olive.app.security.AccountKeysetWrappedKey
import com.olive.app.security.EncryptionUtils
import com.olive.app.security.KeyManager
import java.io.File
import java.security.spec.MGF1ParameterSpec
import javax.crypto.SecretKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class SafetyDocument(
    val id: String, val ownerUid: String, val storagePath: String, val name: String,
    val mimeType: String, val allowedUsers: List<String>, val createdAt: Long = 0,
    val ocrText: String? = null, val ocrConfidence: Float? = null, val ocrSuccessful: Boolean? = null,
    val objectKey: String = "", val encryptedMetadata: String = "",
    val wrappedKeys: Map<String, String> = emptyMap(), val ciphertextSize: Long = 0,
    val ciphertextSha256: String = "", val encryptionVersion: Int = 0,
    val deviceWrappedKeys: Map<String, String> = emptyMap(), val evidence: Boolean = false,
    val tags: List<String> = emptyList(),
    val accountRecoveryReady: Boolean = false,
    val accountWrappedKeys: Map<String, AccountKeysetWrappedKey> = emptyMap(),
    val chatOnly: Boolean = false,
)

enum class DocumentListSource { LOCAL_INDEX, FIRESTORE_CACHE, SERVER }

data class DocumentListSnapshot(
    val documents: List<SafetyDocument>,
    val source: DocumentListSource,
    val lastSyncedAt: Long? = null,
)

/**
 * Retains device-encrypted key copies only for the exact authorized account set.
 *
 * @param keys Key value mapping of keys entries.
 * @return Device key copies whose account prefix is in the allowed set.
 */
internal fun retainAuthorizedDeviceKeys(
    keys: Map<String, String>,
    allowedUsers: Set<String>,
): Map<String, String> = keys.filterKeys { key ->
    allowedUsers.any { uid -> key.startsWith("$uid--") }
}

/**
 * Selects only this account and device's document-key copies, preferring the device envelope.
 *
 * @param document Document whose key copies are candidates for decryption.
 * @param uid Account whose device key copies are candidates.
 * @param deviceId Installation ID whose device key copy is tried first.
 */
internal fun documentKeyCandidates(
    document: SafetyDocument,
    uid: String,
    deviceId: String,
): List<String> = listOfNotNull(
    document.deviceWrappedKeys["$uid--$deviceId"],
    document.wrappedKeys[uid],
).filter(String::isNotBlank).distinct()

data class DocumentOcrMetadata(val text: String, val confidence: Float, val successful: Boolean)

/**
 * Accepts OCR only after the containing metadata has been decrypted on the client.
 */
internal fun documentOcrMetadataFrom(metadata: JSONObject?): DocumentOcrMetadata? {
    metadata ?: return null
    val text = metadata.opt("ocrText") as? String ?: return null
    val confidence = (metadata.opt("ocrConfidence") as? Number)?.toFloat() ?: return null
    val successful = metadata.opt("ocrSuccessful") as? Boolean ?: return null
    if (text.length > MAX_OCR_TEXT_LENGTH || !confidence.isFinite() || confidence !in 0f..1f) return null
    return DocumentOcrMetadata(text, confidence, successful)
}

/**
 * Reads small private organization tags only after the encrypted metadata is opened on device.
 */
internal fun documentTagsFrom(metadata: JSONObject?): List<String> {
    val values = metadata?.optJSONArray("tags") ?: return emptyList()
    return buildList {
        for (index in 0 until minOf(values.length(), 20)) {
            values.optString(index).trim().take(80).takeIf(String::isNotBlank)?.let(::add)
        }
    }.distinct()
}

/**
 * Returns whether decrypted metadata identifies chat only media (such as a voice message) that
 * belongs in conversation timelines rather than document storage.
 *
 * @param chatOnly Explicit chat only flag parsed from encrypted metadata.
 * @param name Display name of the decrypted file.
 * @param mimeType MIME content type of the decrypted file.
 * @return `true` if the item should be excluded from document storage lists.
 */
internal fun isChatOnlyMediaMetadata(
    chatOnly: Boolean,
    name: String,
    mimeType: String,
): Boolean {
    if (chatOnly) return true
    val normalizedMime = mimeType.substringBefore(';').trim().lowercase()
    val normalizedName = name.trim().lowercase()
    return normalizedMime.startsWith("audio/") &&
        (normalizedName == "voice message" || normalizedName.startsWith("voice message."))
}

/**
 * Returns whether this record represents chat only media excluded from document storage.
 *
 * @receiver The document whose index metadata or sharing scope is read.
 * @return `true` if this document is a chat voice message or other chat only item.
 */
internal fun SafetyDocument.isChatOnlyMedia(): Boolean =
    isChatOnlyMediaMetadata(chatOnly, name, mimeType)

/**
 * Applies authenticated private metadata after the document key is recovered on device.
 *
 * @receiver The document whose private metadata is being applied.
 * @param metadata Decrypted JSON authenticated by the document's AES-GCM key.
 * @return A viewer-ready copy without persisting plaintext metadata.
 */
internal fun SafetyDocument.withDecryptedMetadata(metadata: JSONObject): SafetyDocument {
    val ocr = documentOcrMetadataFrom(metadata)
    return copy(
        name = (metadata.opt("name") as? String)?.trim()?.take(160)
            ?.takeIf(String::isNotBlank) ?: name,
        mimeType = (metadata.opt("mimeType") as? String)?.trim()?.take(120)
            ?.takeIf(String::isNotBlank) ?: mimeType,
        ocrText = ocr?.text ?: ocrText,
        ocrConfidence = ocr?.confidence ?: ocrConfidence,
        ocrSuccessful = ocr?.successful ?: ocrSuccessful,
        tags = if (metadata.has("tags")) documentTagsFrom(metadata) else tags,
    )
}
interface SafetyDocumentDataSource {
    /**
     * Lists every safety document this account is allowed to open.
     *
     * @param uid Account whose listed documents are returned.
     */
    suspend fun listFor(uid: String): DocumentListSnapshot
    /**
     * Streams every document the account may open and reports storage-listener failures separately.
     *
     * @param uid Account whose documents are observed.
     * @param onUpdate Called with the latest document list whenever it changes.
     * @param onError Called with the error message when storage updates fail.
     * @return Registration handle that stops document updates when closed.
     */
    fun observeFor(
        uid: String,
        onUpdate: (DocumentListSnapshot) -> Unit,
        onError: (String) -> Unit
    ): ChatSubscription

    /**
     * Loads one allowed safety document by its ID.
     *
     * @param uid Account requesting the document.
     */
    suspend fun getFor(uid: String, id: String): SafetyDocument
    /**
     * Returns encrypted-at-rest index metadata without contacting Firebase.
     *
     * @param uid Account whose cached copy is requested.
     */
    fun cachedFor(uid: String, id: String): SafetyDocument? = null
    /**
     * Retains authenticated metadata and the current device wrapper in encrypted local storage.
     *
     * @param uid Account isolated encrypted-index partition.
     * @param document Locally authenticated record to retain.
     */
    fun rememberRecovered(uid: String, document: SafetyDocument) = Unit
    /**
     * Wraps the document key for new recipients before sharing it.
     *
     * @param document Document to share with the recipients.
     * @param ownerUid Account that owns the document being shared.
     * @param recipients Recipient UIDs mapped to usernames that receive access.
     */
    suspend fun share(document: SafetyDocument, ownerUid: String, recipients: Map<String, String>)
    /**
     * Shares the document as a chat attachment with the given recipients.
     *
     * @param document Document attached to the outgoing chat message.
     * @param recipients Recipient UIDs mapped to usernames for the chat.
     */
    suspend fun shareInChat(document: SafetyDocument, outgoing: OutgoingMessage, recipients: Map<String, String>) {
        error("Chat attachment sharing is unavailable")
    }
    /**
     * Grants access.
     *
     * @param document Document to grant access to.
     * @param ownerUid Account that owns the document.
     * @param recipientUid Account receiving access to the document.
     */
    suspend fun grantAccess(
        document: SafetyDocument,
        ownerUid: String,
        recipientUid: String,
        recipientUsername: String,
        forPlan: Boolean = false,
    ) { error("Encrypted media sharing is unavailable") }
    /**
     * Revokes access.
     *
     * @param documentId ID of the document to remove access from.
     * @param ownerUid Account that owns the document.
     * @param recipientUid Account losing access to the document.
     */
    suspend fun revokeAccess(documentId: String, ownerUid: String, recipientUid: String) {
        error("Encrypted media revocation is unavailable")
    }
    /**
     * Ensures every current participant in an active chat can open a previously shared document.
     *
     * @param documentId ID of the chat media document whose access is checked.
     * @param callerUid Firebase UID of the authorized caller wrapping keys for missing participants.
     * @param recipients Map of recipient UID to username.
     */
    suspend fun ensureChatMediaAccess(
        documentId: String,
        callerUid: String,
        recipients: Map<String, String>,
    ) = Unit
    /**
     * Deletes a safety document owned by the current user.
     *
     * @param document Document to delete from storage.
     * @param ownerUid Account that owns the document being deleted.
     */
    suspend fun delete(document: SafetyDocument, ownerUid: String)
    /**
     * Marks an owned file as evidence or returns it to a normal document.
     *
     * @param document Document to mark or unmark as evidence.
     * @param ownerUid Account that owns the document.
     */
    suspend fun setEvidence(document: SafetyDocument, ownerUid: String, evidence: Boolean) = Unit
    /**
     * Downloads and decrypts a safety document for in app viewing.
     *
     * @param context Context whose cache directory receives the decrypted copy.
     * @param document Document to download and decrypt.
     */
    suspend fun download(context: Context, document: SafetyDocument): File
    /**
     * Gives this account's registered phones and browsers encrypted copies of the document key.
     *
     * @param document Document whose key copies are issued to this account's devices.
     * @param username Username of the current account.
     */
    suspend fun approveCurrentAccountDevices(document: SafetyDocument, currentUid: String, username: String)
}

class SafetyDocumentRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance(),
    private val media: MediaTicketDataSource,
    private val authorizePeer: suspend (String) -> Unit = { com.olive.app.data.messaging.authorizeMessagingPeer(it) },
) : SafetyDocumentDataSource {
    /**
     * Reads every Firebase document this account is allowed to open.
     *
     * @param uid Account whose documents are read from the server.
     */
    override suspend fun listFor(uid: String): DocumentListSnapshot {
        val snapshot = firestore.collection("files").whereArrayContains("allowed_users", uid)
            .get(Source.SERVER).await()
        return DocumentListSnapshot(
            resolveDocuments(snapshot.documents, uid),
            DocumentListSource.SERVER,
            System.currentTimeMillis(),
        )
    }

    /**
     * Converts live Firestore file updates into the user's readable document list.
     *
     * @param uid Account whose documents are observed.
     * @param onUpdate Called with the converted document list on each update.
     * @param onError Called with the error message when the listener fails.
     * @return Registration handle that stops the live listener when closed.
     */
    override fun observeFor(
        uid: String,
        onUpdate: (DocumentListSnapshot) -> Unit,
        onError: (String) -> Unit
    ): ChatSubscription {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        var resolution: Job? = null
        val listener = firestore.collection("files").whereArrayContains("allowed_users", uid)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                resolution?.cancel()
                if (error != null) {
                    onError(error.localizedMessage.orEmpty())
                    return@addSnapshotListener
                }
                val source = if (snapshot?.metadata?.isFromCache == false &&
                    snapshot.metadata.hasPendingWrites().not()) DocumentListSource.SERVER
                else DocumentListSource.FIRESTORE_CACHE
                val rows = snapshot?.documents.orEmpty()
                resolution = scope.launch {
                    try {
                        val documents = resolveDocuments(rows, uid)
                        onUpdate(DocumentListSnapshot(
                            documents, source, System.currentTimeMillis().takeIf { source == DocumentListSource.SERVER },
                        ))
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        onError(error.localizedMessage.orEmpty())
                    }
                }
            }
        return ChatSubscription { listener.remove(); scope.cancel() }
    }

    /**
     * Loads the encrypted document records that this account may open.
     *
     * @param uid Account requesting the document.
     */
    override suspend fun getFor(uid: String, id: String): SafetyDocument {
        try {
            val row = firestore.collection("files").document(id).get(Source.SERVER).await()
            val document = resolveDocument(row, uid)
                ?: throw MediaAccessException(MediaAccessError.ACCESS_REVOKED)
            if (uid !in document.allowedUsers) {
                throw MediaAccessException(MediaAccessError.ACCESS_REVOKED)
            }
            return document
        } catch (failure: FirebaseFirestoreException) {
            val reason = when (failure.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED,
                FirebaseFirestoreException.Code.NOT_FOUND -> MediaAccessError.ACCESS_REVOKED
                FirebaseFirestoreException.Code.UNAVAILABLE -> MediaAccessError.NETWORK_REQUIRED
                else -> throw failure
            }
            throw MediaAccessException(reason, failure)
        }
    }

    /**
     * Adds encrypted document access for each selected recipient.
     *
     * @param document Document whose key is wrapped for the new recipients.
     * @param ownerUid Account that owns the document.
     * @param recipients Recipient UIDs mapped to usernames that receive encrypted access.
     */
    override suspend fun share(
        document: SafetyDocument,
        ownerUid: String,
        recipients: Map<String, String>
    ) {
        require(document.ownerUid == ownerUid && recipients.size <= 10 && ownerUid !in recipients)
        val current = getFor(ownerUid, document.id)
        if (current.objectKey.isNotBlank()) {
            val revoked = current.allowedUsers.filter { it != ownerUid && it !in recipients.keys }
            val access = encryptedAccess(current, ownerUid, recipients)
            media.updateAccess(
                current.id, access.accountKeys, access.deviceKeys, access.accountKeysetKeys,
                grantIndependentRecipients = recipients.keys.toList(),
                revokeIndependentRecipients = revoked,
            )
            return
        }
        val updated = (listOf(ownerUid) + recipients.keys).distinct()
        updateStorageAccess(current, current.allowedUsers.toSet(), updated.toSet())
        // Turn an unexpected share failure into a readable message.
        try {
            firestore.collection("files").document(document.id).update("allowed_users", updated)
                .await()
        } catch (failure: Exception) {
            runCatching {
                updateStorageAccess(
                    current,
                    updated.toSet(),
                    current.allowedUsers.toSet()
                )
            }
            throw failure
        }
    }

    /**
     * Shares the document as a chat attachment with the given recipients.
     *
     * @param document Document to send as a chat attachment.
     * @param recipients Recipient UIDs mapped to usernames for the chat.
     */
    override suspend fun shareInChat(
        document: SafetyDocument,
        outgoing: OutgoingMessage,
        recipients: Map<String, String>,
    ) {
        require(document.ownerUid == outgoing.ownerUid)
        val current = getFor(outgoing.ownerUid, document.id)
        val access = if (current.objectKey.isNotBlank()) {
            encryptedAccess(current, outgoing.ownerUid, recipients)
        } else {
            EncryptedAccess(emptyMap(), emptyMap(), emptyMap())
        }
        media.shareInChat(
            current.id,outgoing,recipients.keys.toList(),access.accountKeys,access.deviceKeys,
            access.accountKeysetKeys,
        )
    }

    /**
     * Wraps the document key for another approved account without exposing the raw key.
     *
     * @param document Document to share with the recipient.
     * @param ownerUid Account that owns the document.
     * @param recipientUid Account receiving access to the document.
     */
    override suspend fun grantAccess(
        document: SafetyDocument,
        ownerUid: String,
        recipientUid: String,
        recipientUsername: String,
        forPlan: Boolean,
    ) {
        require(recipientUid != ownerUid && (document.ownerUid == ownerUid || ownerUid in document.allowedUsers))
        val current = getFor(ownerUid, document.id)
        if (current.objectKey.isNotBlank()) {
            val documentKey = unwrapDocumentKey(current, ownerUid)
            val recipient = recipientAccess(documentKey, recipientUid, recipientUsername)
            if (forPlan) {
                if (recipientUid in current.allowedUsers &&
                    current.deviceWrappedKeys.keys.containsAll(recipient.deviceKeys.keys)) return
                val ownerAccountKey = current.accountWrappedKeys[current.ownerUid]
                    ?: accountKeysetAccess(documentKey, current.ownerUid)
                val planAccountWrapped = buildMap {
                    if (ownerAccountKey != null) put(current.ownerUid, ownerAccountKey)
                    if (recipient.accountKeysetKey != null) put(recipientUid, recipient.accountKeysetKey)
                }
                media.updatePlanAccess(current.id, mapOf(
                    current.ownerUid to checkNotNull(current.wrappedKeys[current.ownerUid] ?: current.wrappedKeys[ownerUid]),
                    recipientUid to recipient.accountKey,
                ), recipient.deviceKeys, planAccountWrapped)
                return
            }
            val wrapped = current.wrappedKeys + (recipientUid to recipient.accountKey)
            val devices = retainAuthorizedDeviceKeys(current.deviceWrappedKeys, wrapped.keys) + recipient.deviceKeys
            val ownerAccountKey = current.accountWrappedKeys[current.ownerUid]
                ?: accountKeysetAccess(documentKey, current.ownerUid)
            val accountWrapped = buildMap {
                putAll(current.accountWrappedKeys.filterKeys { it in wrapped.keys })
                if (ownerAccountKey != null) put(current.ownerUid, ownerAccountKey)
                if (recipient.accountKeysetKey != null) put(recipientUid, recipient.accountKeysetKey)
            }
            media.updateAccess(
                current.id, wrapped, devices, accountWrapped,
                grantIndependentRecipients = listOf(recipientUid),
            )
            return
        }
        check(!forPlan) { "Upload an encrypted copy before attaching this legacy document." }
        val updated = current.allowedUsers.toSet() + recipientUid
        updateStorageAccess(current, current.allowedUsers.toSet(), updated)
        // Turn an unexpected grant access failure into a readable message.
        try {
            firestore.collection("files").document(document.id)
                .update("allowed_users", FieldValue.arrayUnion(recipientUid)).await()
        } catch (failure: Exception) {
            runCatching { updateStorageAccess(current, updated, current.allowedUsers.toSet()) }
            throw failure
        }
    }

    /**
     * Removes access from the safety plan.
     *
     * @param documentId ID of the document to remove access from.
     * @param ownerUid Account that owns the document.
     * @param recipientUid Account losing access to the document.
     */
    override suspend fun revokeAccess(documentId: String, ownerUid: String, recipientUid: String) {
        val document = getFor(ownerUid, documentId)
        require(document.ownerUid == ownerUid && recipientUid != ownerUid)
        if (document.objectKey.isNotBlank()) {
            val wrapped = document.wrappedKeys - recipientUid
            require(ownerUid in wrapped) { "The owner encryption key cannot be removed" }
            val devices = retainAuthorizedDeviceKeys(document.deviceWrappedKeys, wrapped.keys)
            val documentKey = unwrapDocumentKey(document, ownerUid)
            val accountWrapped = buildMap {
                for (uid in wrapped.keys) {
                    val wrapper = document.accountWrappedKeys[uid] ?: accountKeysetAccess(documentKey, uid)
                    if (wrapper != null) put(uid, wrapper)
                }
            }
            media.updateAccess(
                document.id, wrapped, devices, accountWrapped,
                revokeIndependentRecipients = listOf(recipientUid),
            )
            return
        }
        val updated = document.allowedUsers.toSet() - recipientUid
        updateStorageAccess(document, document.allowedUsers.toSet(), updated)
        // Use the fallback when revoke access is unavailable.
        try {
            firestore.collection("files").document(documentId)
                .update("allowed_users", FieldValue.arrayRemove(recipientUid)).await()
        } catch (failure: Exception) {
            runCatching { updateStorageAccess(document, updated, document.allowedUsers.toSet()) }
            throw failure
        }
    }

    /**
     * Ensures every target chat recipient has decryption access and wrapped keys for [documentId].
     *
     * @param documentId The ID of the document.
     * @param callerUid Signed in account making the request. It must be an allowed user of the document.
     * @param recipients The accounts receiving access to the shared content.
     */
    override suspend fun ensureChatMediaAccess(
        documentId: String,
        callerUid: String,
        recipients: Map<String, String>,
    ) {
        var current = runCatching { getFor(callerUid, documentId) }.getOrNull() ?: return
        if (callerUid !in current.allowedUsers) return
        for ((uid, username) in recipients) {
            if (uid == callerUid || uid == current.ownerUid || username.isBlank()) continue
            if (uid !in current.allowedUsers || (current.objectKey.isNotBlank() && uid !in current.wrappedKeys)) {
                runCatching {
                    grantAccess(current, callerUid, uid, username, forPlan = false)
                    current = getFor(callerUid, documentId)
                }
            }
        }
    }

    /**
     * Removes an owned document from cloud storage and Firebase.
     *
     * @param document Document to delete from Firebase and cloud storage.
     * @param ownerUid Account that owns the document being deleted.
     */
    override suspend fun delete(document: SafetyDocument, ownerUid: String) {
        require(document.ownerUid == ownerUid)
        if (document.objectKey.isNotBlank()) {
            media.deleteMedia(document.id)
            return
        }
        storage.reference.child(document.storagePath).delete().await()
        firestore.collection("files").document(document.id).delete().await()
    }

    /**
     * Stores evidence as document metadata, so the same setting appears on every signed in device.
     *
     * @param document Document whose evidence flag is changed.
     * @param ownerUid Account that owns the document.
     */
    override suspend fun setEvidence(document: SafetyDocument, ownerUid: String, evidence: Boolean) {
        require(document.ownerUid == ownerUid)
        if (document.objectKey.isNotBlank()) {
            media.updateEvidence(document.id, evidence)
        } else {
            firestore.collection("files").document(document.id).update("evidence", evidence).await()
        }
    }

    /**
     * Safety. Downloads the selected file.
     *
     * @param context Context whose cache directory receives the decrypted copy.
     * @param document Document to download and decrypt for viewing.
     */
    override suspend fun download(context: Context, document: SafetyDocument): File {
        require(document.objectKey.isBlank()) { "Encrypted media downloads use MediaTransferController" }
        val folder = File(context.cacheDir, "opened-documents").apply { mkdirs() }
        folder.listFiles()
            ?.filter { System.currentTimeMillis() - it.lastModified() > CACHE_LIFETIME }
            ?.forEach(File::delete)
        val extension = document.name.substringAfterLast('.', "")
            .takeIf { it.matches(Regex("[A-Za-z0-9]{1,8}")) }
        val target = File(folder, document.id + (extension?.let { ".$it" } ?: ""))
        storage.reference.child(document.storagePath).getFile(target).await()
        return target
    }

    /**
     * Gives every registered device on this account its own wrapped document key.
     *
     * @param document Document whose key copies are issued to this account's devices.
     * @param username Username of the current account.
     */
    override suspend fun approveCurrentAccountDevices(
        document: SafetyDocument,
        currentUid: String,
        username: String,
    ) {
        if (document.objectKey.isBlank() || currentUid !in document.allowedUsers) return
        val documentKey = runCatching {
            unwrapDocumentKey(document, currentUid)
        }.getOrNull() ?: return
        val normalized = username.trim().lowercase()
        if (!normalized.matches(Regex("[a-z0-9_]{4,24}"))) return
        val directory = firestore.collection("messageDirectory").document(normalized)
        if (directory.get().await().getString("uid") != currentUid) return
        val additions = directory.collection("devices").get().await().documents.mapNotNull { device ->
            if (device.getString("uid") != currentUid) return@mapNotNull null
            val deviceId = device.getString("deviceId") ?: return@mapNotNull null
            val mapKey = "$currentUid--$deviceId"
            if (document.deviceWrappedKeys.containsKey(mapKey)) return@mapNotNull null
            val publicKey = runCatching {
                KeyManager.decodePublicKey(device.getString("publicKey").orEmpty())
            }.getOrNull() ?: return@mapNotNull null
            val digest = if (device.getString("mgf1Digest") == "SHA-256")
                MGF1ParameterSpec.SHA256 else MGF1ParameterSpec.SHA1
            mapKey to KeyManager.wrapKey(documentKey, publicKey, digest)
        }.toMap()
        if (additions.isNotEmpty()) media.updateDeviceKeys(document.id, additions)
    }

    /**
     * Grants or removes encrypted-file access for the selected document recipients.
     *
     * @param document Document whose storage access is updated.
     */
    private suspend fun updateStorageAccess(
        document: SafetyDocument,
        before: Set<String>,
        after: Set<String>
    ) {
        val metadata = StorageMetadata.Builder().apply {
            after.forEach { setCustomMetadata(accessKey(it), "true") }
            (before - after).forEach { setCustomMetadata(accessKey(it), null) }
        }.build()
        storage.reference.child(document.storagePath).updateMetadata(metadata).await()
    }

    /** Complete key replacement sent through one atomic owner only access update. */
    private data class EncryptedAccess(
        val accountKeys: Map<String, String>,
        val deviceKeys: Map<String, String>,
        val accountKeysetKeys: Map<String, AccountKeysetWrappedKey>,
    )

    private data class RecipientAccess(
        val accountKey: String,
        val deviceKeys: Map<String, String>,
        val accountKeysetKey: AccountKeysetWrappedKey?,
    )

    /**
     * Re-wraps the document key for the exact final recipient set using registered device keys.
     *
     * @param document Document whose wrapped keys are rebuilt.
     * @param ownerUid Account that owns the document.
     * @param recipients Final recipient UIDs mapped to usernames.
     */
    private suspend fun encryptedAccess(
        document: SafetyDocument,
        ownerUid: String,
        recipients: Map<String, String>,
    ): EncryptedAccess {
        val ownerWrapped = document.wrappedKeys[ownerUid]
            ?: error("The owner account encryption key is unavailable")
        recipients.keys.forEach { uid ->
            require(uid != ownerUid) { "The owner cannot be added as a recipient" }
        }
        val documentKey = unwrapDocumentKey(document, ownerUid)
        val accountKeys = mutableMapOf(ownerUid to ownerWrapped)
        val deviceKeys = retainAuthorizedDeviceKeys(document.deviceWrappedKeys, setOf(ownerUid)).toMutableMap()
        val accountKeysetKeys = mutableMapOf<String, AccountKeysetWrappedKey>()
        coroutineScope {
            val ownerAccountDeferred = if (document.accountWrappedKeys[ownerUid] == null) {
                async { accountKeysetAccess(documentKey, ownerUid) }
            } else null
            val recipientTasks = recipients.entries.map { (uid, username) ->
                uid to async {
                    if (username.isBlank() && document.wrappedKeys[uid] != null) {
                        val retainedAccount = document.accountWrappedKeys[uid] ?: accountKeysetAccess(documentKey, uid)
                        RecipientAccess(
                            checkNotNull(document.wrappedKeys[uid]),
                            retainAuthorizedDeviceKeys(document.deviceWrappedKeys, setOf(uid)),
                            retainedAccount,
                        )
                    } else {
                        recipientAccess(documentKey, uid, username)
                    }
                }
            }
            val ownerAccountKey = document.accountWrappedKeys[ownerUid] ?: ownerAccountDeferred?.await()
            if (ownerAccountKey != null) accountKeysetKeys[ownerUid] = ownerAccountKey
            recipientTasks.forEach { (uid, task) ->
                val resolved = task.await()
                accountKeys[uid] = resolved.accountKey
                if (resolved.accountKeysetKey != null) accountKeysetKeys[uid] = resolved.accountKeysetKey
                deviceKeys.putAll(resolved.deviceKeys)
            }
        }
        return EncryptedAccess(accountKeys, deviceKeys, accountKeysetKeys)
    }

    /**
     * Wraps the document key for both the directory identity and every registered recipient device.
     *
     * @param uid Account whose directory identity and registered devices receive wrapped keys.
     * @param username Username of the recipient account.
     */
    private suspend fun recipientAccess(
        documentKey: SecretKey,
        uid: String,
        username: String,
    ): RecipientAccess {
        val normalized = username.trim().lowercase()
        require(normalized.matches(Regex("[a-z0-9_]{4,24}"))) { "Recipient username is invalid" }
        authorizePeer(normalized)
        val directory = firestore.collection("messageDirectory").document(normalized)
        val (row, deviceSnapshot, accountKeysetResult) = coroutineScope {
            val directoryTask = async { directory.get().await() }
            val devicesTask = async { directory.collection("devices").get().await() }
            val accountKeysetTask = async { runCatching { accountKeysetAccess(documentKey, uid) } }
            Triple(directoryTask.await(), devicesTask.await(), accountKeysetTask.await())
        }
        require(row.getString("uid") == uid) { "Recipient encryption identity is unavailable" }
        val encodedAccountKey = row.getString("publicKey").orEmpty()
            .ifBlank { error("Recipient encryption key is unavailable") }
        val devices = deviceSnapshot.documents.mapNotNull { device ->
            if (device.getString("uid") != uid) return@mapNotNull null
            val deviceId = device.getString("deviceId")?.takeIf(String::isNotBlank)
                ?: return@mapNotNull null
            val encodedKey = device.getString("publicKey").orEmpty()
            val publicKey = runCatching { KeyManager.decodePublicKey(encodedKey) }.getOrNull()
                ?: return@mapNotNull null
            val digest = if (device.getString("mgf1Digest") == "SHA-256")
                MGF1ParameterSpec.SHA256 else MGF1ParameterSpec.SHA1
            Triple("$uid--$deviceId", KeyManager.wrapKey(documentKey, publicKey, digest),
                encodedKey to digest)
        }
        require(devices.isNotEmpty()) {
            "The recipient must open the updated app before encrypted files can be shared"
        }
        val accountDigest = devices.firstOrNull { it.third.first == encodedAccountKey }?.third?.second
            ?: MGF1ParameterSpec.SHA1
        return RecipientAccess(
            KeyManager.wrapKey(documentKey, KeyManager.decodePublicKey(encodedAccountKey), accountDigest),
            devices.associate { it.first to it.second },
            accountKeysetResult.getOrNull(),
        )
    }

    /**
     * Wraps a document key with the recipient's public account key when enrolled. Returns null otherwise.
     *
     * @param documentKey The document's symmetric encryption key.
     * @param uid Account whose public keyset wraps the document key. Null when not enrolled.
     * @return The wrapped document key, or null if the recipient has no account keyset.
     */
    private suspend fun accountKeysetAccess(documentKey: SecretKey, uid: String): AccountKeysetWrappedKey? {
        val row = try {
            firestore.collection("accountKeyDirectories").document(uid).get(Source.SERVER).await()
        } catch (error: FirebaseFirestoreException) {
            if (error.code in setOf(
                    FirebaseFirestoreException.Code.PERMISSION_DENIED,
                    FirebaseFirestoreException.Code.NOT_FOUND,
                )) return null
            throw error
        }
        if (!row.exists() || row.getString("ownerUid") != uid) return null
        val keyId = row.getString("keyId").orEmpty()
        val epoch = row.getLong("epoch") ?: 0
        val algorithm = row.getString("algorithm").orEmpty()
        val publicKey = row.getString("publicKey").orEmpty()
        if (keyId.isBlank() || epoch <= 0L || algorithm.isBlank() || publicKey.isBlank()) return null
        return runCatching {
            AccountKeysetWrappedKey(
                keyId, epoch, algorithm,
                KeyManager.wrapForAccountKeyset(documentKey, KeyManager.decodePublicKey(publicKey)),
            )
        }.getOrNull()
    }

    /**
     * Uses this installation's key copy before the account envelope shared across installations.
     *
     * @param document Document whose wrapped key is recovered.
     * @param uid Account whose key copy is used to recover the document key.
     */
    private suspend fun unwrapDocumentKey(document: SafetyDocument, uid: String): SecretKey {
        val candidates = documentKeyCandidates(document, uid, KeyManager.deviceId())
        val key = runCatching { KeyManager.unwrapFirst(candidates, document.encryptionVersion) }.getOrNull()
        return key ?: error("The document encryption key is unavailable")
    }

    /**
     * Resolves documents.
     *
     * @param uid Account whose documents are resolved from the stored rows.
     */
    private suspend fun resolveDocuments(rows: List<DocumentSnapshot>, uid: String): List<SafetyDocument> {
        if (rows.isEmpty()) return emptyList()
        val hasEncrypted = rows.any { !it.getString("encrypted_metadata").isNullOrBlank() }
        return if (rows.size == 1) {
            withContext(Dispatchers.Default) {
                val deviceId = if (hasEncrypted) KeyManager.deviceId() else null
                listOfNotNull(resolveDocument(rows[0], uid, deviceId))
            }
        } else {
            val deviceId = if (hasEncrypted) withContext(Dispatchers.Default) { KeyManager.deviceId() } else null
            coroutineScope {
                rows.map { row -> async(Dispatchers.Default) { resolveDocument(row, uid, deviceId) } }
                    .awaitAll().filterNotNull().sortedByDescending { it.createdAt }
            }
        }
    }

    /**
     * Resolves document.
     *
     * @param uid Account whose access to the document is resolved.
     * @param deviceId Optional cached device identifier to avoid repeated Keystore lookups.
     */
    private suspend fun resolveDocument(
        row: DocumentSnapshot,
        uid: String,
        deviceId: String? = null,
    ): SafetyDocument? {
        val local = documentFrom(row, uid, deviceId = deviceId) ?: return null
        return local
    }

    /**
     * Converts a stored document record into the model shown by the Safe App.
     *
     * @param viewerUid Account viewing the document, used for access checks.
     * @param deviceId Optional cached device identifier to avoid repeated Keystore lookups.
     */
    private fun documentFrom(
        row: DocumentSnapshot,
        viewerUid: String,
        recovered: SecretKey? = null,
        deviceId: String? = null,
    ): SafetyDocument? {
        val owner = row.getString("owner_id") ?: return null
        val encryptedMetadata = row.getString("encrypted_metadata").orEmpty()
        val encryptionVersion = row.getLong("encryption_version")?.toInt() ?: 0
        val wrapped = row.get("wrapped_keys").cloudStringMap().orEmpty()
        val deviceWrapped = row.get("device_wrapped_keys").cloudStringMap().orEmpty()
        val accountWrapped = (row.get("account_wrapped_keys") as? Map<*, *>)?.mapNotNull { (uid, value) ->
            val id = uid as? String ?: return@mapNotNull null
            val fields = value as? Map<*, *> ?: return@mapNotNull null
            runCatching { id to AccountKeysetWrappedKey.fromMap(fields) }.getOrNull()
        }?.toMap().orEmpty()
        val resolvedDeviceId = if (encryptedMetadata.isBlank() && recovered == null) null
            else deviceId ?: KeyManager.deviceId()
        val deviceKey = resolvedDeviceId?.let { "$viewerUid--$it" }
        val metadata = if (encryptedMetadata.isBlank()) null else runCatching {
            val key = recovered ?: KeyManager.unwrapFirst(
                listOfNotNull(deviceKey?.let { deviceWrapped[it] }, wrapped[viewerUid]),
                encryptionVersion,
            )
            JSONObject(EncryptionUtils.decryptText(encryptedMetadata, key))
        }.getOrNull()
        val ocr = documentOcrMetadataFrom(metadata)
        return SafetyDocument(
            id = row.id,
            ownerUid = owner,
            storagePath = row.getString("storage_path").orEmpty(),
            name = metadata?.optString("name")?.takeIf(String::isNotBlank)
                ?: row.getString("file_name").orEmpty().ifBlank { "Encrypted document" },
            mimeType = metadata?.optString("mimeType")?.takeIf(String::isNotBlank)
                ?: row.getString("file_type").orEmpty().ifBlank { "application/octet-stream" },
            allowedUsers = ((row.get("allowed_users") as? List<*>)?.filterIsInstance<String>().orEmpty() +
                if (!row.getString("emergency_id").isNullOrBlank()) listOf(viewerUid) else emptyList()).distinct(),
            createdAt = row.getTimestamp("created_at")?.toDate()?.time ?: 0,
            ocrText = ocr?.text,
            ocrConfidence = ocr?.confidence,
            ocrSuccessful = ocr?.successful,
            objectKey = row.getString("object_key").orEmpty(),
            encryptedMetadata = encryptedMetadata,
            wrappedKeys = wrapped,
            ciphertextSize = row.getLong("ciphertext_size") ?: 0,
            ciphertextSha256 = row.getString("ciphertext_sha256").orEmpty(),
            encryptionVersion = encryptionVersion,
            deviceWrappedKeys = if (recovered == null || deviceKey == null) deviceWrapped else deviceWrapped +
                (deviceKey to KeyManager.wrapKey(recovered, KeyManager.getOrCreatePublicKey())),
            evidence = row.getBoolean("evidence") ?: false,
            tags = documentTagsFrom(metadata),
            accountRecoveryReady = row.getBoolean("account_recovery_ready") == true,
            accountWrappedKeys = accountWrapped,
            chatOnly = metadata?.optBoolean("chatOnly", false) == true,
        )
    }

    private companion object {
        const val CACHE_LIFETIME = 60L * 60L * 1000L
        /**
         * Uses one protected-storage key for this account's document access data.
         *
         * @param uid Account UID used to build the storage key name.
         */
        fun accessKey(uid: String) = "access_$uid"
    }
}

private const val MAX_OCR_TEXT_LENGTH = 50_000


/** Emits the encrypted local index immediately and mutates it only from server confirmed results. */
class IndexedSafetyDocumentRepository(
    private val remote: SafetyDocumentDataSource,
    private val index: DocumentIndexDataSource,
    private val deviceId: () -> String = { KeyManager.deviceId() },
    private val clock: () -> Long = System::currentTimeMillis,
) : SafetyDocumentDataSource {
    /**
     * Sets evidence.
     *
     * @param document Document whose evidence flag is changed.
     * @param ownerUid Account that owns the document.
     */
    override suspend fun setEvidence(document: SafetyDocument, ownerUid: String, evidence: Boolean) {
        remote.setEvidence(document, ownerUid, evidence)
        // The acknowledged write must also survive an offline fallback before the listener catches up.
        val cached = index.read(ownerUid)
        if (cached.documents.any { it.id == document.id }) index.replace(
            ownerUid,
            cached.documents.map { if (it.id == document.id) it.copy(evidence = evidence) else it },
            cached.lastSyncedAt ?: clock(),
        )
    }

    /**
     * Computes list for.
     *
     * @param uid Account whose documents are loaded.
     */
    override suspend fun listFor(uid: String): DocumentListSnapshot = try {
        persist(uid, remote.listFor(uid))
    } catch (failure: Exception) {
        val local = index.read(uid)
        if (local.documents.isEmpty()) throw failure
        local.snapshot()
    }

    /**
     * Starts observing for.
     *
     * @param uid Account whose documents are observed.
     * @param onUpdate Called with the latest document list whenever it changes.
     * @param onError Called with the error message when observation fails.
     * @return Registration handle that stops observation when closed.
     */
    override fun observeFor(
        uid: String,
        onUpdate: (DocumentListSnapshot) -> Unit,
        onError: (String) -> Unit,
    ): ChatSubscription {
        onUpdate(index.read(uid).snapshot())
        return remote.observeFor(uid, { incoming ->
            when (incoming.source) {
                DocumentListSource.SERVER -> onUpdate(persist(uid, incoming))
                DocumentListSource.FIRESTORE_CACHE -> {
                    val durable = index.read(uid)
                    val merged = (durable.documents + incoming.documents)
                        .associateBy(SafetyDocument::id).values.sortedByDescending(SafetyDocument::createdAt)
                    onUpdate(DocumentListSnapshot(merged, DocumentListSource.FIRESTORE_CACHE, durable.lastSyncedAt))
                }
                DocumentListSource.LOCAL_INDEX -> onUpdate(incoming)
            }
        }, { message ->
            val local = index.read(uid)
            if (local.documents.isEmpty()) onError(message) else onUpdate(local.snapshot())
        })
    }

    /**
     * Server reads never silently fall back after an authorization failure.
     *
     * @param uid Account requesting the document.
     */
    override suspend fun getFor(uid: String, id: String): SafetyDocument = remote.getFor(uid, id)

    /**
     * Finds a document in the local index if the account is still listed as a recipient.
     *
     * @param uid Account whose cached copy is requested.
     */
    override fun cachedFor(uid: String, id: String): SafetyDocument? =
        index.read(uid).documents.firstOrNull { it.id == id && uid in it.allowedUsers }

    /**
     * Retains authenticated metadata and the current device wrapper in encrypted local storage.
     *
     * @param uid Account isolated encrypted-index partition.
     * @param document Locally authenticated record to retain.
     */
    override fun rememberRecovered(uid: String, document: SafetyDocument) {
        require(uid in document.allowedUsers)
        val current = index.read(uid)
        index.replace(
            uid,
            current.documents.filterNot { it.id == document.id } + document,
            current.lastSyncedAt ?: clock(),
            preferredDeviceKey = "$uid--${deviceId()}",
        )
    }

    /**
     * Shares the indexed safety document repository.
     *
     * @param document Document to share with the recipients.
     * @param ownerUid Account that owns the document.
     * @param recipients Recipient UIDs mapped to usernames that receive access.
     */
    override suspend fun share(document: SafetyDocument, ownerUid: String, recipients: Map<String, String>) =
        remote.share(document, ownerUid, recipients)

    /**
     * Shares the document as a chat attachment with the given recipients.
     *
     * @param document Document attached to the outgoing chat message.
     * @param recipients Recipient UIDs mapped to usernames for the chat.
     */
    override suspend fun shareInChat(document: SafetyDocument, outgoing: OutgoingMessage, recipients: Map<String, String>) =
        remote.shareInChat(document, outgoing, recipients)

    /**
     * Grants access.
     *
     * @param document Document to share with the recipient.
     * @param ownerUid Account that owns the document.
     * @param recipientUid Account receiving access to the document.
     */
    override suspend fun grantAccess(
        document: SafetyDocument,
        ownerUid: String,
        recipientUid: String,
        recipientUsername: String,
        forPlan: Boolean,
    ) = remote.grantAccess(document, ownerUid, recipientUid, recipientUsername, forPlan)

    /**
     * Revokes access.
     *
     * @param documentId ID of the document to remove access from.
     * @param ownerUid Account that owns the document.
     * @param recipientUid Account losing access to the document.
     */
    override suspend fun revokeAccess(documentId: String, ownerUid: String, recipientUid: String) =
        remote.revokeAccess(documentId, ownerUid, recipientUid)

    /**
     * Ensures every target chat recipient has decryption access to [documentId].
     *
     * @param documentId The ID of the document.
     * @param callerUid Signed in account making the request. It must be an allowed user of the document.
     * @param recipients The accounts receiving access to the shared content.
     */
    override suspend fun ensureChatMediaAccess(
        documentId: String,
        callerUid: String,
        recipients: Map<String, String>,
    ) = remote.ensureChatMediaAccess(documentId, callerUid, recipients)

    /**
     * Deletes the indexed safety document repository.
     *
     * @param document Document to delete from the indexed repository.
     * @param ownerUid Account that owns the document being deleted.
     */
    override suspend fun delete(document: SafetyDocument, ownerUid: String) {
        remote.delete(document, ownerUid)
        index.remove(ownerUid, document.id)
    }

    /**
     * Downloads the indexed safety document repository.
     *
     * @param context Context whose cache directory receives the decrypted copy.
     * @param document Document to download and decrypt for viewing.
     */
    override suspend fun download(context: Context, document: SafetyDocument): File = remote.download(context, document)

    /**
     * Approves current account devices.
     *
     * @param document Document whose key copies are issued to this account's devices.
     * @param username Username of the current account.
     */
    override suspend fun approveCurrentAccountDevices(document: SafetyDocument, currentUid: String, username: String) =
        remote.approveCurrentAccountDevices(document, currentUid, username)

    /**
     * Persists the indexed safety document repository.
     *
     * @param uid Account whose snapshot is saved to the encrypted index.
     * @param snapshot Document list snapshot to save for this account.
     */
    private fun persist(uid: String, snapshot: DocumentListSnapshot): DocumentListSnapshot {
        if (snapshot.source != DocumentListSource.SERVER) return snapshot
        val local = index.read(uid).documents.associateBy(SafetyDocument::id)
        val deviceKey = "$uid--${deviceId()}"
        val merged = snapshot.documents.map { incoming ->
            val previous = local[incoming.id]
            val localWrapper = previous?.deviceWrappedKeys?.get(deviceKey)
            if (localWrapper.isNullOrBlank() || incoming.deviceWrappedKeys[deviceKey] != null) incoming
            else incoming.copy(
                name = previous.name,
                mimeType = previous.mimeType,
                ocrText = previous.ocrText,
                ocrConfidence = previous.ocrConfidence,
                ocrSuccessful = previous.ocrSuccessful,
                tags = previous.tags,
                deviceWrappedKeys = incoming.deviceWrappedKeys + (deviceKey to localWrapper),
            )
        }
        val saved = index.replace(
            uid,
            merged,
            snapshot.lastSyncedAt ?: clock(),
            preferredDeviceKey = deviceKey,
        )
        return DocumentListSnapshot(saved.documents, DocumentListSource.SERVER, saved.lastSyncedAt)
    }
}

/**
 * Computes snapshot for this indexed documents.
 *
 * @receiver The local document index to snapshot.
 */
private fun IndexedDocuments.snapshot() =
    DocumentListSnapshot(documents, DocumentListSource.LOCAL_INDEX, lastSyncedAt)
