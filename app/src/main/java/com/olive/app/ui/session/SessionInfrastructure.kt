package com.olive.app.ui.session

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.functions.FirebaseFunctionsException
import com.olive.app.BuildConfig
import com.olive.app.R
import com.olive.app.data.account.AccountIdentity
import com.olive.app.data.account.AccountKeysetRepository
import com.olive.app.data.account.AccountRecoveryDeviceVerificationException
import com.olive.app.data.account.AccountRepository
import com.olive.app.data.account.AccountRole
import com.olive.app.data.account.AdminRepository
import com.olive.app.data.account.AndroidOpaqueClient
import com.olive.app.data.account.CoverType
import com.olive.app.data.account.FirebaseAccountRepository
import com.olive.app.data.account.LocalAccountRepository
import com.olive.app.data.account.OpaqueRecoveryRepository
import com.olive.app.data.account.TriggerEvent
import com.olive.app.data.account.UserProfile
import com.olive.app.data.location.AdminLocationRepository
import com.olive.app.data.location.LocationSharingDataSource
import com.olive.app.data.location.LocationSharingRepository
import com.olive.app.data.media.MediaRepository
import com.olive.app.data.media.MediaTicketDataSource
import com.olive.app.data.media.OfflineMediaCache
import com.olive.app.data.messaging.ChatCacheStore
import com.olive.app.data.messaging.ChatConversation
import com.olive.app.data.messaging.ChatMessage
import com.olive.app.data.messaging.ChatSubscription
import com.olive.app.data.messaging.MessageOutboxStore
import com.olive.app.data.messaging.MessagingRepository
import com.olive.app.data.messaging.SecureChatRepository
import com.olive.app.data.safety.DocumentIndexDataSource
import com.olive.app.data.safety.DocumentIndexStore
import com.olive.app.data.safety.IndexedSafetyDocumentRepository
import com.olive.app.data.safety.SafetyDocumentDataSource
import com.olive.app.data.safety.SafetyDocumentRepository
import com.olive.app.data.safety.SecureDocumentRepository
import com.olive.app.data.sync.PrioritySyncCoordinator
import com.olive.app.security.*
import com.olive.app.security.AccountKeysetEnvelope
import com.olive.app.security.AccountKeysetException
import com.olive.app.security.AccountRecoveryKey
import com.olive.app.security.AccountRecoveryKeyDeviceProtector
import com.olive.app.security.AccountRecoveryKeyDeviceRecord
import com.olive.app.security.CoverStateStore
import com.olive.app.ui.users.shared.navigation.SafePage
import com.olive.app.ui.users.shared.navigation.SessionScreen
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

// Owns the device-only stores. Keeping them together makes their scopes visible at construction.
internal class SessionLocalStorage(application: Application, localMode: Boolean) {
    val vault = EncryptedVault(application, if (localMode) "demo" else "firebase")
    val activityVault = EncryptedVault(
        application,
        if (localMode) "demo-activity" else "firebase-activity",
    )
    val deviceStore = DeviceStore(vault, activityVault)
    val coverStore = CoverStateStore(EncryptedVault(application, "cover"))
    val coverSaveMutex = Mutex()
    val newsRevisions = mutableMapOf<String, Long>()
    val messageReadState: SharedPreferences = application.getSharedPreferences(
        "olive_message_read_state",
        Context.MODE_PRIVATE,
    )
    val cloudState: SharedPreferences = application.getSharedPreferences(
        "olive_cloud_state",
        Context.MODE_PRIVATE,
    )
    val messageOutbox = MessageOutboxStore(application)
    val chatCache = ChatCacheStore(application)
    val documentIndex = DocumentIndexStore(application)
    val offlineMediaCache = OfflineMediaCache(application)
    val accountKeysets = AccountKeysetLocalStore(vault)
}

// Builds cloud repositories only for a Firebase session. Tests can supply a replacement bundle.
internal class SessionDataSources(
    val accounts: AccountRepository,
    val admin: AdminRepository?,
    val messaging: MessagingRepository?,
    val secureChat: SecureChatRepository?,
    val secureDocument: SecureDocumentRepository?,
    val media: MediaTicketDataSource?,
    val safetyDocuments: SafetyDocumentDataSource?,
    val locations: LocationSharingDataSource?,
    val adminLocations: AdminLocationRepository?,
    val accountKeysets: AccountKeysetRepository?,
    val opaqueRecovery: OpaqueRecoveryRepository? = null,
) {
    companion object {
        /**
         * Creates the cloud repository bundle used by a signed-in Firebase account.
         *
         * @param application Application supplied to [create].
         * @param localMode Whether to apply local mode.
         * @param vault Vault supplied to [create].
         * @param documentIndex Document index supplied to [create].
         * @return The resulting [SessionDataSources] instance.
         */
        fun create(
            application: Application,
            localMode: Boolean,
            vault: EncryptedVault,
            documentIndex: DocumentIndexDataSource,
        ): SessionDataSources {
            val media: MediaTicketDataSource? = if (localMode) null else MediaRepository()
            return SessionDataSources(
                accounts = if (localMode) LocalAccountRepository(vault) else FirebaseAccountRepository(),
                admin = if (localMode) null else AdminRepository(),
                messaging = if (localMode) null else MessagingRepository(),
                secureChat = if (localMode) null else SecureChatRepository(),
                secureDocument = if (localMode) null else SecureDocumentRepository(),
                media = media,
                safetyDocuments = media?.let {
                    IndexedSafetyDocumentRepository(
                        SafetyDocumentRepository(media = it),
                        documentIndex
                    )
                },
                locations = if (localMode) null else LocationSharingRepository(application),
                adminLocations = if (localMode) null else AdminLocationRepository(),
                accountKeysets = if (localMode) null else AccountKeysetRepository(),
                opaqueRecovery = if (localMode) null else OpaqueRecoveryRepository(opaqueClient = AndroidOpaqueClient(application)),
            )
        }
    }
}

// Checks cover triggers and PINs; only a verified result for the current enrollment may authorize the safe area.
internal class SessionAccess(private val runtime: SessionRuntime) {
    /**
     * Detects a valid private-entry search for session access.
     *
     * @param value Input value to store, parse, or format.
     * @return `true` if intercept search, or `false` otherwise.
     */
    fun interceptSearch(value: String): Boolean {
        val device = runtime.enrollment ?: return false
        return openTrigger(device, InputPolicy.matchesTrigger(value, device.triggerHash))
    }

    /**
     * Computes intercept search async.
     *
     * @param value Input value to store, parse, or format.
     * @return `true` if intercept search async, or `false` otherwise.
     */
    suspend fun interceptSearchAsync(value: String): Boolean {
        val device = runtime.enrollment ?: return false
        val match = withContext(Dispatchers.Default) { InputPolicy.matchesTrigger(value, device.triggerHash) }
        return openTrigger(device, match)
    }

    /**
     * Opens trigger.
     *
     * @param device Device supplied to [openTrigger].
     * @param match Whether to apply match.
     * @return `true` if open trigger, or `false` otherwise.
     */
    private fun openTrigger(device: DeviceEnrollment, match: Boolean): Boolean {
        with(runtime) {
            with(state) {
                if (!match || accountRole != AccountRole.USER || enrollment != device) return false
                if (screen == SessionScreen.Cover && !busy) {
                    val event =
                        TriggerEvent(source = if (coverType == CoverType.NEWS) "Daily Digest search" else "Olive search")
                    activeTriggerId = event.id
                    triggerJob = scope.launch(Dispatchers.IO) {
                        store.recordTrigger(device.uid, event)
                        history.queueHistorySync()
                    }
                    pinChallengeVersion++
                    message = null
                    screen = SessionScreen.Pin
                }
                return true
            }
        }
    }

    /**
     * Starts the same locked PIN flow when the user double-taps the discreet olive on a cover.
     */
    fun beginDiscreetEntry() {
        with(runtime) {
            with(state) {
                if (accountRole != AccountRole.USER || screen != SessionScreen.Cover || busy || privacyBlackout) return
                val device = enrollment
                if (device == null) {
                    accountSession.openAccountSetup()
                    return
                }
                if (device.role != AccountRole.USER) return
                val event = TriggerEvent(source = "Cover olive")
                activeTriggerId = event.id
                triggerJob = scope.launch(Dispatchers.IO) {
                    store.recordTrigger(device.uid, event)
                    history.queueHistorySync()
                }
                pinChallengeVersion++
                message = null
                screen = SessionScreen.Pin
            }
        }
    }

    /**
     * Rejects queued clicks from an old PIN screen or while verification/blackout is active.
     *
     * @param pin User-entered PIN string.
     * @param challenge Challenge supplied to [submitPin].
     */
    fun submitPin(pin: String, challenge: Int) {
        with(runtime) {
            with(state) {
                if (busy || privacyBlackout || screen != SessionScreen.Pin || accountRole != AccountRole.USER || challenge != pinChallengeVersion) return
                val device = enrollment ?: return
                if (device.role != AccountRole.USER || activeTriggerId == null || !device.allowsAppPin()) return
                if (!InputPolicy.validPin(pin)) {
                    failInput(runtime.application.getString(R.string.enter_your_4_6_digit_pin))
                    return
                }
                operations.runOperation(runtime.application.getString(R.string.unable_to_check_the_pin_or_record_this_attempt_access_remains_locked)) { token ->
                    val result = withContext(Dispatchers.IO) {
                        triggerJob?.join()
                        store.verify(device.uid, pin).also { outcome ->
                            activeTriggerId?.let { store.recordTriggerAttempt(device.uid, it, outcome is PinResult.Accepted) }
                            history.queueHistorySync()
                        }
                    }
                    if (epoch != token || screen != SessionScreen.Pin || challenge != pinChallengeVersion) return@runOperation
                    when (result) {
                        PinResult.Accepted -> unlockVerifiedDevice(device, token, SessionScreen.Pin, challenge, verifiedPinLength = pin.length)
                        is PinResult.Rejected -> if (result.failures >= 5) navigation.quickExit() else {
                            failInput(
                                runtime.application.resources.getQuantityString(
                                    R.plurals.ui_incorrect_pin_value_attempts_remaining,
                                    5 - result.failures,
                                    5 - result.failures
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Rechecks identity, screen, and cancellation epoch after loading private data.
     *
     * @param device Device supplied to [unlockVerifiedDevice].
     * @param token Authentication, push notification, or session token.
     * @param expectedScreen Expected screen supplied to [unlockVerifiedDevice].
     * @param challenge Optional challenge supplied to [unlockVerifiedDevice].
     * @param verifiedPinLength Length recorded after successful app PIN verification, if used.
     */
    internal suspend fun unlockVerifiedDevice(
        device: DeviceEnrollment,
        token: Long,
        expectedScreen: SessionScreen,
        challenge: Int? = null,
        verifiedPinLength: Int? = null,
    ) {
        with(runtime) {
            with(state) {
                if (verifiedPinLength != null && !device.allowsAppPin()) return
                val saved = withContext(Dispatchers.IO) { store.unlockSnapshot(device.uid) }
                if (epoch != token || screen != expectedScreen || enrollment != device || privacyBlackout ||
                    (challenge != null && challenge != pinChallengeVersion)
                ) return
                if (verifiedPinLength != null) enrollment = device.copy(pinLength = verifiedPinLength)
                pinAuthorizedUid = device.uid
                pinAuthorizedEpoch = token
                busy = false
                profile = saved.first
                attempts = saved.second
                pendingSync = saved.third
                history.refreshHistory(device.uid)
                screenHistory.clear()
                safePageHistory.clear()
                enterSafeWithAnimation()
                privacy.startIdleTimer()
            }
        }
    }
}

// Holds an active biometric/device-credential unlock request.
internal class DeviceLockRequest internal constructor(
    val challenge: DeviceAuthenticationChallenge,
    val settingsChange: Boolean = false,
    @androidx.annotation.StringRes val subtitleRes: Int? = null,
) {
    internal val result = CompletableDeferred<Cipher?>()
    /**
     * Completes the device lock request.
     *
     * @param cipher Optional cipher supplied to [complete].
     */
    fun complete(cipher: Cipher?) {
        result.complete(cipher)
    }
}

/** Holds an active in-app prompt asking the user for their backup recovery password. */
internal class PasswordRecoveryUnlockRequest internal constructor() {
    internal val result = CompletableDeferred<String?>()

    /**
     * Delivers the entered recovery password or null if the prompt was dismissed.
     *
     * @param password Recovery password entered by the user, or `null` when cancelled.
     */
    fun complete(password: String?) {
        result.complete(password)
    }
}

// Authenticates the signed-in user via Android Keystore device lock.
internal class SessionDeviceAccess(private val runtime: SessionRuntime) {
    private val keys = DeviceLockKey(if (runtime.localMode) "demo" else "firebase")

    /**
     * Authenticates the account for session device access.
     *
     * @param enroll Whether to apply enroll.
     * @param trigger Optional trigger supplied to [authenticate].
     */
    fun authenticate(enroll: Boolean, trigger: String? = null): Unit = with(runtime) {
        with(state) {
            if (busy || privacyBlackout || accountRole != AccountRole.USER) return
            val identity = pendingIdentity
            val value = pendingProfile
            val device = enrollment
            val expectedScreen = if (enroll) SessionScreen.DevicePin else if (trigger != null) SessionScreen.Safe else SessionScreen.Pin
            if (screen != expectedScreen) return
            if (enroll && (identity == null || value == null || device != null || value.role != AccountRole.USER)) return
            if (!enroll && (device?.entryMethod != SafeEntryMethod.DEVICE_LOCK || device.role != AccountRole.USER)) return
            if (!enroll && trigger == null && activeTriggerId == null) return
            if (trigger != null && !InputPolicy.validTrigger(trigger)) {
                message = application.getString(R.string.entry_invalid_trigger)
                return
            }
            val uid = if (enroll) identity!!.uid else device!!.uid
            val version = pinChallengeVersion
            operations.runOperation(application.getString(R.string.entry_auth_failed), timeoutMillis = 120_000) { token ->
                val challenge = withContext(Dispatchers.IO) {
                    keys.prepare(uid, if (enroll) null else store.deviceLockGrant(uid))
                }
                if (!current(token, expectedScreen, uid, enroll)) {
                    challenge.close()
                    return@runOperation
                }
                val request = DeviceLockRequest(challenge, settingsChange = trigger != null)
                deviceLockRequest = request
                try {
                    val cipher = request.result.await()
                    if (!current(token, expectedScreen, uid, enroll)) return@runOperation
                    if (cipher == null) {
                        message = application.getString(R.string.entry_auth_cancelled)
                        return@runOperation
                    }
                    val grant = withContext(Dispatchers.IO) { challenge.finish(cipher) }
                    if (!current(token, expectedScreen, uid, enroll)) return@runOperation
                    if (enroll) {
                        val saved = withContext(Dispatchers.IO) {
                            store.enrollDeviceLock(identity!!, value!!, checkNotNull(grant)).also { challenge.markEnrolled() }
                        }
                        if (current(token, expectedScreen, uid, true)) accountSession.finishEnrollment(saved, value!!, token)
                    } else if (trigger != null) {
                        settings.saveVerifiedTrigger(device!!, trigger, token)
                    } else {
                        withContext(Dispatchers.IO) {
                            triggerJob?.join()
                            activeTriggerId?.let { store.recordTriggerAttempt(uid, it, true) }
                        }
                        if (current(token, expectedScreen, uid, false) && version == pinChallengeVersion) {
                            access.unlockVerifiedDevice(device!!, token, expectedScreen, version)
                        }
                    }
                } finally {
                    if (deviceLockRequest === request) deviceLockRequest = null
                    challenge.close()
                }
            }
        }
    }

    /**
     * Checks that a private-entry request still belongs to the same account and screen.
     *
     * @param token The session epoch captured when the request started.
     * @param expected The screen that must still be active.
     * @param uid The UID that must match the pending or enrolled account.
     * @param enroll Whether to check the pending enrollment instead of the enrolled device.
     * @return True when the original user session and screen are still active and visible.
     */
    private fun current(token: Long, expected: SessionScreen, uid: String, enroll: Boolean) = with(runtime) {
        epoch == token && state.screen == expected && !state.privacyBlackout && state.accountRole == AccountRole.USER &&
            (if (enroll) pendingIdentity?.uid == uid else enrollment?.uid == uid)
    }
}

// Signed-in users: holds the active account and screen state.

// Shares dependencies, account identity, jobs and cancellation epoch across feature controllers.
internal class SessionRuntime(
    val application: Application,
    val scope: CoroutineScope,
    dataSourcesOverride: SessionDataSources? = null,
    val localMode: Boolean = !BuildConfig.FIREBASE_CONFIGURED,
    prioritySyncOverride: PrioritySyncCoordinator? = null,
) {
    val state: SessionState = SessionState { canEnterSafe() }
    private val localStorage = SessionLocalStorage(application, localMode)
    val vault get() = localStorage.vault

    /**
     * Checks whether Android has a PIN, pattern, password, or biometric lock.
     *
     * @return The resulting phone secure.
     */
    fun phoneSecure() =
        application.getSystemService(android.app.KeyguardManager::class.java).isDeviceSecure

    var deviceSecure by mutableStateOf(phoneSecure())
    val store get() = localStorage.deviceStore
    val coverStore get() = localStorage.coverStore
    val coverSaveMutex get() = localStorage.coverSaveMutex
    val newsRevisions get() = localStorage.newsRevisions
    val messageReadState get() = localStorage.messageReadState
    val cloudState get() = localStorage.cloudState
    val messageOutbox get() = localStorage.messageOutbox
    val chatCache get() = localStorage.chatCache
    val documentIndex get() = localStorage.documentIndex
    val offlineMediaCache get() = localStorage.offlineMediaCache
    val accountKeysets get() = localStorage.accountKeysets
    val prioritySync = prioritySyncOverride ?: PrioritySyncCoordinator(application)
    val dataSources = dataSourcesOverride ?: SessionDataSources.create(
        application,
        localMode,
        vault,
        documentIndex,
    )
    val accounts get() = dataSources.accounts
    val adminRepository get() = dataSources.admin
    val messagingRepository get() = dataSources.messaging
    val secureChatRepository get() = dataSources.secureChat
    val secureDocumentRepository get() = dataSources.secureDocument
    val mediaRepository get() = dataSources.media
    val safetyDocumentRepository get() = dataSources.safetyDocuments
    val locationSharingRepository get() = dataSources.locations
    val accountKeysetRepository get() = dataSources.accountKeysets
    val opaqueRecoveryRepository get() = dataSources.opaqueRecovery
    private var activeEnrollment by mutableStateOf<DeviceEnrollment?>(null)
    var enrollment: DeviceEnrollment?
        get() = activeEnrollment
        set(value) {
            if (activeEnrollment?.uid != value?.uid) { messaging.stopMessaging(); adminPreloader.clear() }
            activeEnrollment = value
        }
    var pendingIdentity: AccountIdentity? = null
    var pendingProfile: UserProfile? = null
    var operationJob: Job? = null
    var triggerJob: Job? = null
    var historySyncJob: Job? = null
    var idleJob: Job? = null
    var idlePausedForCall = false
    var socialSubscription: ChatSubscription? = null
    var accountSyncSubscription: ChatSubscription? = null
    var conversationSubscription: ChatSubscription? = null
    var messageSubscription: ChatSubscription? = null
    var messageOutboxObservation: Job? = null
    var remoteChatMessages = emptyList<ChatMessage>()
    var activeRoomKey: javax.crypto.SecretKey? = null
    var chatQuickExitHintShown = false
    var verifiedMessagingIdentityMarker: String? = null
    var lastTouchAt = 0L
    val historySyncMutex = Mutex()
    var activeTriggerId: String? = null
    var epoch = 0L
    var pinAuthorizedUid: String? = null
    var pinAuthorizedEpoch = -1L
    val screenHistory = mutableListOf<SessionScreen>()
    val safePageHistory = mutableListOf<SafePage>()

    val accountSignIn = SessionAccountSignIn(this)
    val accountSession = AccountSessionController(this)
    val access = SessionAccess(this)
    val entrySettings = SessionEntrySettings(this)
    val deviceAccess = SessionDeviceAccess(this)
    val navigation = SessionNavigation(this)
    val adminPreloader = AdminDataPreloader(this)
    val organization = OrganizationAccounts(this)
    val messaging = SessionMessaging(this)
    val friendActions = FriendActions(this)
    val conversationActions = SessionConversations(this)
    val secureSharing = SessionSecureSharing(this)
    val privacy = SessionPrivacy(this)
    val covers = SessionCoverState(this)
    val history = SessionHistory(this)
    val notes = SessionNotes(this)
    val safety = SessionSafetyPlans(this)
    val staffSupport = StaffSupportController(this)
    val settings = SessionSettings(this)
    val passwordRecovery = SessionPasswordRecovery(this)
    val operations = SessionOperations(this)

    val configured get() = enrollment != null
    val coverAccountId get() = enrollment?.uid
    val sensitive get() = state.screen != SessionScreen.Cover
    val setupUsername get() = pendingIdentity?.username.orEmpty()
    val setupProfile get() = pendingProfile
    val usesCover get() = state.accountRole == AccountRole.USER
    /**
     * Checks whether conversation unread.
     *
     * @param conversation Conversation metadata including participants and ticket status.
     * @return `true` if is conversation unread, or `false` otherwise.
     */
    fun isConversationUnread(conversation: ChatConversation): Boolean {
        state.readMessageVersion
        val uid = enrollment?.uid ?: return false
        return uid in conversation.participantIds && conversation.lastMessageId.isNotBlank() &&
                conversation.lastSenderUid.isNotBlank() &&
                conversation.lastSenderUid != uid &&
                messageReadState.getString(
                    conversationActions.readMessageKey(uid, conversation.id),
                    null,
                ) != conversation.lastMessageId
    }
    /**
     * Checks whether active unread conversation.
     *
     * @param conversation Conversation metadata including participants and ticket status.
     * @return `true` if is active unread conversation, or `false` otherwise.
     */
    fun isActiveUnreadConversation(conversation: ChatConversation) =
        conversation.closedAt == 0L && conversation.id !in state.archivedConversationIds &&
            isConversationUnread(conversation)

    val incomingFriendRequestCount: Int
        get() {
            val account = enrollment ?: return 0
            if (account.role == AccountRole.STAFF || account.role == AccountRole.ADMIN) return 0
            return state.incomingFriendRequests.count { it.recipientUid == account.uid }
        }

    val pendingMessageActionCount
        get() = incomingFriendRequestCount + state.conversations.count(::isActiveUnreadConversation)

    /**
     * User access requires a verified app PIN or Android authentication for this enrollment and epoch.
     *
     * @return `true` if can enter safe, or `false` otherwise.
     */
    private fun canEnterSafe(): Boolean {
        val device = enrollment
        val requiresPin = device?.role == AccountRole.USER || state.accountRole == AccountRole.USER
        return !requiresPin || (device != null && pinAuthorizedUid == device.uid && pinAuthorizedEpoch == epoch)
    }

}

// Uses a 25-second timeout by default; Android authentication gets longer. Epoch/job checks reject canceled work.
internal class SessionOperations(private val runtime: SessionRuntime) {
    /**
     * Runs one session task with a timeout and a readable error message.
     *
     * @param failure Exception or failure reason encountered during execution.
     * @param timeoutMillis Duration or timestamp for timeout, in milliseconds.
     * @param timeoutMessage Message shown if the task exceeds [timeoutMillis].
     * @param failureFor Maps an exception to a localized failure message.
     * @param block Callback or suspending lambda executed within this scope.
     */
    fun runOperation(
        failure: String,
        timeoutMillis: Long = 25_000,
        timeoutMessage: String = runtime.application.getString(R.string.the_operation_timed_out_check_your_connection_and_retry),
        failureFor: (Exception) -> String = { failure },
        block: suspend (Long) -> Unit,
    ) {
        with(runtime) {
            with(state) {
                val token = epoch
                busy = true
                message = null
                // Assign ownership before executing: preflight validation may fail without suspending.
                val launched = scope.launch(start = CoroutineStart.LAZY) {
                    val runningJob = coroutineContext.job
                    var finalFailure: String? = null
                    // Turn an unexpected task failure into the message prepared by its feature.
                    try {
                        withTimeout(timeoutMillis.milliseconds) { block(token) }
                    } catch (_: TimeoutCancellationException) {
                        if (epoch == token) finalFailure = timeoutMessage
                    } catch (e: CancellationException) {
                        throw e
                    } catch (error: Exception) {
                        if (epoch == token) finalFailure = failureFor(error)
                    } finally {
                        if (operationJob === runningJob) {
                            operationJob = null
                            busy = false
                            finalFailure?.let { failInput(it) }
                        }
                    }
                }
                operationJob = launched
                launched.start()
            }
        }
    }
}

/**
 * Controller managing OPAQUE password recovery workflows.
 */
internal class SessionPasswordRecovery(private val runtime: SessionRuntime) {

    /**
     * Queries the backend to update whether OPAQUE password recovery is enrolled for this session.
     */
    fun refreshPasswordRecovery() = with(runtime) {
        val uid = enrollment?.uid ?: return@with
        scope.launch {
            val enrolled = runCatching {
                dataSources.accountKeysets?.isPasswordRecoveryEnrolled(uid) ?: false
            }.getOrNull() ?: return@launch
            if (enrollment?.uid == uid) {
                state.passwordRecoveryEnrolled = enrolled
            }
        }
    }

    /**
     * Enrolls OPAQUE after authentication, preserving any existing recovery enrollment.
     *
     * @param uid The account authenticated by the credentials flow.
     * @param password The account password already entered for sign-in or creation.
     * @param token The session epoch captured by that credentials request.
     * @param setupRequired Whether recovery must be configured before entering onboarding.
     */
    internal suspend fun enrollAfterAuthentication(uid: String, password: String, token: Long, setupRequired: Boolean) = with(runtime) {
        check(settings.currentRecoverySession(uid, token)) { "Recovery session changed" }
        val keysets = checkNotNull(accountKeysetRepository)
        val recovery = checkNotNull(opaqueRecoveryRepository)
        val enrolled = keysets.isPasswordRecoveryEnrolled(uid)
        check(settings.currentRecoverySession(uid, token)) { "Recovery session changed" }
        state.passwordRecoveryEnrolled = enrolled
        if (enrolled) return@with

        val local = withContext(Dispatchers.IO) { accountKeysets.read(uid) }
        val remote = keysets.fetch(uid)
        check(settings.currentRecoverySession(uid, token)) { "Recovery session changed" }
        val matchingLocal = local?.takeIf {
            remote == null || (remote.keyId == it.envelope.keyId && remote.epoch == it.envelope.epoch)
        }
        val appManagedArk = matchingLocal
            ?.takeIf { it.deviceRecord.version == AccountRecoveryKeyDeviceRecord.VERSION_APP_MANAGED }
            ?.let { saved ->
                runCatching { settings.unlockDeviceRecoveryKey(saved.deviceRecord) }
                    .onFailure { if (it is CancellationException) throw it }
                    .getOrNull()
                    ?.also { if (remote == null) settings.publishKeyset(saved.envelope) }
            }
        val ark = when {
            appManagedArk != null -> appManagedArk
            remote == null -> {
                if (local != null) {
                    withContext(Dispatchers.IO) {
                        accountKeysets.purge(uid)?.let(AccountRecoveryKeyDeviceProtector()::forget)
                    }
                }
                settings.createAccountRecoveryKey(uid, token)
            }
            setupRequired -> error("Account recovery key unavailable on this device")
            else -> return@with
        }
        check(settings.currentRecoverySession(uid, token)) { "Recovery session changed" }
        recovery.enroll(uid, password, ark)
        if (settings.currentRecoverySession(uid, token)) state.passwordRecoveryEnrolled = true
    }

    /**
     * Rotates the account's OPAQUE password recovery secret from [oldPassword] to [newPassword].
     *
     * @param oldPassword Current recovery password used to authorize the rotation.
     * @param newPassword Replacement recovery password to enroll.
     */
    fun rotatePasswordRecovery(oldPassword: String, newPassword: String) = with(runtime) {
        with(state) {
            val uid = enrollment?.uid ?: return@with
            val recovery = opaqueRecoveryRepository ?: return@with
            if (screen !in setOf(SessionScreen.Safe, SessionScreen.Portal) || busy) return@with
            operations.runOperation(
                application.getString(R.string.password_recovery_error_unsupported),
                failureFor = ::passwordRecoveryFailure,
            ) { token ->
                val ark = settings.accountRecoveryKey(uid, token)
                recovery.rotate(uid, oldPassword, newPassword, ark)
                if (currentRecoverySession(uid, token)) {
                    passwordRecoveryEnrolled = true
                    message = application.getString(R.string.password_recovery_changed)
                }
            }
        }
    }

    /**
     * Prompts the signed-in user for their recovery password, unlocks the encrypted account keyset
     * via OPAQUE, validates it against the server-stored keyset, and seals a local device copy.
     *
     * @param uid Authenticated account whose encrypted keyset is being recovered.
     * @param keyset Server-fetched encrypted account keyset used to validate the recovered key.
     * @param token Session generation used to reject stale authentication results.
     * @return The validated account recovery key held only in client memory.
     */
    internal suspend fun recoverAccountRecoveryKey(
        uid: String,
        keyset: AccountKeysetEnvelope,
        token: Long,
    ): AccountRecoveryKey = with(runtime) {
        val recovery = checkNotNull(opaqueRecoveryRepository) { "Password recovery service is unavailable" }
        val password = requestPasswordRecoveryUnlock(uid, token)
        val recoveryKey = recovery.unlock(uid, password)
        withContext(Dispatchers.IO) { keyset.unlock(uid, recoveryKey) }
        settings.protectDeviceRecoveryKey(uid, recoveryKey, keyset, token)
        return recoveryKey
    }

    /**
     * Prompts the UI for the user's recovery password and suspends until entered or cancelled.
     *
     * @param uid Expected Firebase UID for the active session.
     * @param token Session generation epoch captured when the operation began.
     * @return Non-empty recovery password entered by the user.
     */
    private suspend fun requestPasswordRecoveryUnlock(uid: String, token: Long): String = with(runtime) {
        check(currentRecoverySession(uid, token)) { "Recovery session changed" }
        val request = PasswordRecoveryUnlockRequest()
        state.passwordRecoveryUnlockRequest = request
        return try {
            request.result.await()?.takeIf { it.isNotEmpty() }
                ?: throw IllegalStateException("Password recovery was cancelled")
        } finally {
            if (state.passwordRecoveryUnlockRequest === request) {
                state.passwordRecoveryUnlockRequest = null
            }
        }
    }

    /**
     * Unlocks and seals the account's recovery key locally using [password].
     *
     * @param password Recovery password entered to complete OPAQUE unlock.
     */
    fun unlockWithPasswordRecovery(password: String) = with(runtime) {
        with(state) {
            val uid = enrollment?.uid ?: return@with
            val recovery = opaqueRecoveryRepository ?: return@with
            operations.runOperation(
                application.getString(R.string.password_recovery_error_unsupported),
                failureFor = ::passwordRecoveryFailure,
            ) { token ->
                recovery.verifyAccountPassword(uid, password)
                val keyset = dataSources.accountKeysets?.fetch(uid)
                    ?: error("Missing account keyset")
                val ark = recovery.unlock(uid, password)
                withContext(Dispatchers.IO) { keyset.unlock(uid, ark) }
                settings.protectDeviceRecoveryKey(uid, ark, keyset, token)
                if (currentRecoverySession(uid, token)) {
                    message = application.getString(R.string.password_recovery_sync_complete)
                }
            }
        }
    }

    /**
     * Resolves a user-friendly error message for password recovery failures based on root causes.
     *
     * @param failure Throwable thrown during a password recovery operation.
     * @return Human-readable string suitable for display in the UI.
     */
    internal fun passwordRecoveryFailure(failure: Throwable): String =
        runtime.application.getString(
            passwordRecoveryFailureRes(failure, R.string.password_recovery_error_unsupported),
        )

    /**
     * Resolves a user-friendly error message when restoring encrypted media or chat access fails.
     *
     * @param failure Throwable thrown during encrypted access recovery.
     * @return Human-readable string suitable for display in the encrypted access dialog.
     */
    internal fun encryptedAccessRestoreFailure(failure: Throwable): String =
        runtime.application.getString(
            passwordRecoveryFailureRes(failure, R.string.encrypted_access_restore_failed),
        )

    /**
     * Maps password-recovery and Firebase authentication exceptions to a localized string resource ID.
     *
     * @param failure Throwable raised during enrollment, rotation, or recovery unlock.
     * @param fallbackRes Default string resource ID when no specific error mapping matches.
     * @return Localized error string resource identifier.
     */
    private fun passwordRecoveryFailureRes(failure: Throwable, fallbackRes: Int): Int {
        android.util.Log.w("SessionPasswordRecovery", "Password recovery failure: ${failure.javaClass.simpleName}: ${failure.message}", failure)
        val causes = generateSequence<Throwable>(failure) { it.cause }.take(8).toList()
        val functions = causes.filterIsInstance<FirebaseFunctionsException>().firstOrNull()
        val firestore = causes.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        val badCredentials = causes.filterIsInstance<FirebaseAuthInvalidCredentialsException>().firstOrNull()
        val invalidUser = causes.filterIsInstance<FirebaseAuthInvalidUserException>().firstOrNull()
        val networkEx = causes.filterIsInstance<FirebaseNetworkException>().firstOrNull()

        return when {
            badCredentials != null ->
                R.string.password_recovery_error_incorrect
            invalidUser != null ->
                R.string.password_recovery_error_session_expired
            networkEx != null ->
                R.string.password_recovery_error_connection
            causes.any { it is AccountRecoveryDeviceVerificationException } ->
                R.string.password_recovery_error_device_verification
            causes.any { it is IllegalArgumentException && it.message?.contains("Incorrect recovery password", ignoreCase = true) == true } ->
                R.string.password_recovery_error_incorrect
            causes.any { it is AEADBadTagException || it is AccountKeysetException } ->
                R.string.password_recovery_error_corrupted
            causes.any { it.message?.contains("belongs to another", ignoreCase = true) == true || it.message?.contains("mismatch", ignoreCase = true) == true } ->
                R.string.password_recovery_error_account_mismatch
            causes.any { it is IllegalStateException && it.message?.contains("cancelled", ignoreCase = true) == true } ->
                R.string.password_recovery_unlock_cancelled
            causes.any { it.message?.contains("Secure lock screen", ignoreCase = true) == true || it.message?.contains("device lock", ignoreCase = true) == true } ->
                R.string.password_recovery_error_device_lock_required
            causes.any {
                it is IllegalStateException && (
                    it.message?.contains("OPAQUE WebAssembly", ignoreCase = true) == true ||
                        it.message?.contains("OPAQUE client operation", ignoreCase = true) == true
                    )
            } ->
                R.string.password_recovery_error_runtime_unavailable
            causes.any { it.message?.contains("Account recovery key", ignoreCase = true) == true } ->
                R.string.password_recovery_error_runtime_unavailable
            functions != null -> when (functions.code) {
                FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED ->
                    R.string.password_recovery_error_throttled
                FirebaseFunctionsException.Code.PERMISSION_DENIED ->
                    if (functions.message?.contains("revoked", ignoreCase = true) == true) R.string.password_recovery_error_revoked
                    else R.string.password_recovery_error_incorrect
                FirebaseFunctionsException.Code.FAILED_PRECONDITION -> when {
                    functions.message?.contains("OPAQUE", ignoreCase = true) == true ->
                        R.string.password_recovery_error_runtime_unavailable
                    functions.message?.contains("Sign in again", ignoreCase = true) == true ->
                        R.string.password_recovery_error_session_expired
                    else -> R.string.password_recovery_error_unsupported
                }
                FirebaseFunctionsException.Code.UNAVAILABLE,
                FirebaseFunctionsException.Code.DEADLINE_EXCEEDED ->
                    R.string.password_recovery_error_connection
                FirebaseFunctionsException.Code.NOT_FOUND -> when {
                    functions.message?.contains("No password recovery enrolled", ignoreCase = true) == true ->
                        R.string.password_recovery_error_not_enrolled
                    functions.message?.contains("session expired", ignoreCase = true) == true ->
                        R.string.password_recovery_error_session_expired
                    else -> R.string.password_recovery_error_corrupted
                }
                FirebaseFunctionsException.Code.UNAUTHENTICATED ->
                    R.string.password_recovery_error_session_expired
                else -> fallbackRes
            }
            firestore != null -> when (firestore.code) {
                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                    R.string.password_recovery_error_connection
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    R.string.password_recovery_error_revoked
                else -> fallbackRes
            }
            else -> fallbackRes
        }
    }

    /**
     * Returns true while [uid] and [token] still match the active signed-in session.
     *
     * @param uid Expected Firebase UID captured before async work.
     * @param token Session epoch captured before async work.
     * @return True when neither the signed-in account nor session epoch changed.
     */
    private fun currentRecoverySession(uid: String, token: Long): Boolean = with(runtime) {
        enrollment?.uid == uid && epoch == token
    }
}
