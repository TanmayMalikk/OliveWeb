// All account roles: restores sessions, completes account setup, and signs out.
package com.olive.app.ui.session

import android.util.Log
import com.olive.app.ui.users.shared.navigation.*
import com.olive.app.R
import com.olive.app.BuildConfig
import com.olive.app.data.account.AccountSyncRepository
import com.olive.app.security.*
import com.olive.app.location.LiveLocationController
import com.olive.app.location.AdminLocationService
import com.olive.app.notification.LocalNotificationEventHandler
import com.olive.app.data.messaging.VoipPushTokenRegistration
import com.olive.app.data.sync.PriorityReconciliationWorker
import com.olive.app.data.sync.SyncCheckpointStore
import com.olive.app.data.sync.AccountRevocationEvents
import com.olive.app.data.safety.SafetyAccessIndexStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds
import android.os.SystemClock
import android.os.Build
import android.view.accessibility.AccessibilityManager
import com.olive.app.data.account.AccountIdentity
import com.olive.app.data.account.AccountRole
import com.olive.app.data.account.CoverType
import com.olive.app.data.account.DeliveryAddress
import com.olive.app.data.account.SettingsEvent
import com.olive.app.data.account.UserProfile
import com.olive.app.data.messaging.MessageSendWorker
import com.olive.app.data.network.persistentInstallationId
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock


// Restores enrollment, signs accounts in/out and runs onboarding; stale account-choice callbacks cannot restart setup.
internal class AccountSessionController(private val runtime: SessionRuntime) {
    private var accountRefreshVersion = 0L
    private val cloudCoverSyncMutex = Mutex()
    init {
        runtime.scope.launch {
            AccountRevocationEvents.events.collect(::closeRevokedAccount)
        }
    }

    /**
     * Closes revoked account.
     *
     * @param uid Firebase UID of the target user account.
     */
    private fun closeRevokedAccount(uid: String) = with(runtime) {
        if (enrollment?.uid != uid) return@with
        accountSyncSubscription?.close()
        accountSyncSubscription = null
        prioritySync.stop()
        LocalNotificationEventHandler.cancel(application)
        navigation.quickExit()
        enrollment = null
        state.profile = null
        state.accountRole = AccountRole.USER
        secureSharing.stopSharedEntriesObservation()
        state.privateEntries = emptyList()
        state.sharedPrivateEntries = emptyList()
        state.sharedEntryRecipients = emptyMap()
        state.viewedSharedEntry = null
        state.passwordRecoveryEnrolled = null
        state.passwordRecoveryUnlockRequest?.complete(null)
        state.passwordRecoveryUnlockRequest = null
        state.screen = SessionScreen.Cover
    }

    /**
     * Restores the saved account and sends the person to the correct first screen.
     */
    fun load() {
        val state = runtime.state
        if (state.busy) return
        runtime.pinAuthorizedUid = null
        runtime.pinAuthorizedEpoch = -1L
        state.busy = true
        runtime.screenHistory.clear()
        runtime.safePageHistory.clear()
        state.screen = SessionScreen.Loading
        runtime.scope.launch {
            // Turn an unexpected load failure into a readable message.
            try {
                check(BuildConfig.DEBUG || !runtime.localMode)
                val restoredSession = restoreStoredSession()
                runtime.enrollment = restoredSession?.enrollment
                restoredSession?.let { restorePresentation(it) }
                routeRestoredAccount()
                runtime.enrollment?.let { enrollment ->
                    if (!runtime.localMode) {
                        withContext(Dispatchers.IO) {
                            MessageSendWorker.enqueuePending(runtime.application, enrollment.uid)
                        }
                        if (runtime.accounts.authenticatedUid() == enrollment.uid) {
                            val signInDeviceId = persistentInstallationId(runtime.application, "olive_device_signin", "signin_device_id")
                            runtime.scope.launch { runCatching { runtime.accounts.recordDeviceSignIn(signInDeviceId, registerOnly = true) } }
                        }
                    }
                    watchAccountChanges(
                        AccountIdentity(enrollment.uid, runtime.state.coverUsername)
                    )
                }
                if (runtime.enrollment?.role == AccountRole.ADMIN && !runtime.localMode) {
                    runtime.organization.queueAdminRefresh()
                }
            } catch (_: Exception) { // Incomplete account restoration is unsafe, so route to the storage error screen instead.
                state.screen = SessionScreen.StorageError
            } finally {
                state.busy = false
            }
        }
    }
    /**
     * Account choices are available only before a device has joined an account.
     *
     * @return `true` if can choose account, or `false` otherwise.
     */
    private fun canChooseAccount(): Boolean {
        val state = runtime.state
        return state.screen == SessionScreen.Welcome && runtime.enrollment == null && !state.busy
    }

    /**
     * Saves the account type chosen on the welcome screen.
     *
     * @param role Account role determining workspace permissions.
     */
    fun selectRole(role: AccountRole) {
        if (!canChooseAccount()) return
        runtime.state.accountRole = role
        runtime.state.message = null
        runtime.state.credentialFieldError = null
    }
    /**
     * Starts account creation after blocking staff and admin self-registration.
     */
    fun chooseNew() {
        if (!canChooseAccount()) return
        val state = runtime.state
        if (state.accountRole == AccountRole.STAFF || state.accountRole == AccountRole.ADMIN) {
            state.message = runtime.application.getString(
                R.string.ui_staff_and_admin_accounts_are_created_by_an_administrator
            )
            return
        }
        state.creatingAccount = true
        state.message = null
        runtime.navigation.openScreen(SessionScreen.NewCredentials)
    }

    /**
     * Opens the sign-in form for a person who already has an account.
     */
    fun chooseReturning() {
        if (!canChooseAccount()) return
        runtime.state.creatingAccount = false
        runtime.state.message = null
        runtime.navigation.openScreen(SessionScreen.ReturningCredentials)
    }

    /**
     * Opens first-time setup when the cover app has not joined an account yet.
     */
    fun openAccountSetup() {
        val state = runtime.state
        if (state.busy || runtime.enrollment != null || state.screen != SessionScreen.Cover) return
        state.accountRole = AccountRole.USER
        state.coverType = CoverType.FITNESS
        state.creatingAccount = false
        state.message = null
        runtime.navigation.openScreen(SessionScreen.Welcome)
    }

    /**
     * Clears the old sign-in error before the person tries again.
     */
    fun clearCredentialError() {
        runtime.state.credentialFieldError = null
        runtime.state.message = null
    }

    /**
     * Validates and saves the profile entered during account setup.
     *
     * @param value Input value to store, parse, or format.
     */
    fun saveSetupProfile(value: UserProfile) {
        if (runtime.state.screen != SessionScreen.ProfileSetup) return
        with(runtime) {
            with(state) {
                val identity = pendingIdentity ?: return
                if (busy) return
                if (value.role != accountRole) {
                    message =
                        runtime.application.getString(R.string.ui_account_type_mismatch)
                    return
                }
                if (value.fullName.isBlank() || !InputPolicy.validDob(value.dob) || value.language.isBlank() || !value.address.locationValid) {
                    message =
                        runtime.application.getString(R.string.full_name_a_valid_date_of_birth_language_and_city_are_required)
                    return
                }
                val normalizedEmail = InputPolicy.normalizedEmail(value.email)
                if (normalizedEmail.isNotBlank() && (!InputPolicy.validEmail(normalizedEmail) || !value.emailCommunicationConsent)) {
                    message = runtime.application.getString(
                        if (!InputPolicy.validEmail(normalizedEmail)) R.string.email_invalid_message
                        else R.string.email_consent_required
                    )
                    return
                }
                val cleanValue = value.copy(
                    email = normalizedEmail,
                    emailCommunicationConsent = normalizedEmail.isNotBlank() && value.emailCommunicationConsent,
                )
                operations.runOperation(runtime.application.getString(R.string.your_account_exists_but_the_profile_was_not_saved_retry_here_or_sign_in_again_to_finish_setup)) { token ->
                    accounts.saveProfile(identity, cleanValue)
                    if (cleanValue.role == AccountRole.SAFE_CONTACT) {
                        val saved =
                            withContext(Dispatchers.IO) { store.enrollWithoutPin(identity, cleanValue) }
                        if (epoch == token) {
                            enrollment = saved
                            archivedConversationIds = withContext(Dispatchers.IO) { store.archivedConversationIds(saved.uid) }
                            restoredClosedConversationIds = withContext(Dispatchers.IO) {
                                store.restoredClosedConversationIds(saved.uid)
                            }
                            privateContactNotes = withContext(Dispatchers.IO) { store.privateContactNotes(saved.uid) }
                            profile = cleanValue
                            coverUsername =
                                cleanValue.username
                            coverDob = cleanValue.dob
                            coverFullName = cleanValue.fullName
                            accountRole = cleanValue.role
                            language = cleanValue.language
                            deliveryAddress =
                                cleanValue.address
                            screenHistory.clear()
                            safePageHistory.clear()
                            page =
                                SafePage.Home
                            screen = SessionScreen.Safe
                            history.refreshHistory(saved.uid)
                            if (!localMode) history.loadCloudHistory(saved.uid, cleanValue.username)
                            watchAccountChanges(identity)
                        }
                    } else {
                        withContext(Dispatchers.IO) { store.cacheProfile(identity.uid, cleanValue) }
                        if (epoch == token) {
                            pendingProfile = cleanValue
                            navigation.openScreen(SessionScreen.DevicePin)
                        }
                    }
                }
            }
        }
    }

    /**
     * Validates and encrypts a new backup PIN before completing user enrollment.
     *
     * @param pin User-entered PIN string.
     * @param confirmation Confirmation supplied to [createDevicePin].
     */
    fun createDevicePin(pin: String, confirmation: String) {
        with(runtime) { if (state.busy || state.screen != SessionScreen.DevicePin || enrollment != null || state.accountRole != AccountRole.USER) return }
        with(runtime) {
            with(state) {
                if (busy) return
                if (!InputPolicy.validPin(pin) || pin != confirmation) {
                    message =
                        runtime.application.getString(R.string.enter_the_same_4_6_digit_pin_in_both_fields)
                    return
                }
                val identity = pendingIdentity ?: return
                val value = pendingProfile ?: return
                operations.runOperation(runtime.application.getString(R.string.unable_to_save_this_device_s_pin_please_retry)) { token ->
                    val saved = withContext(Dispatchers.IO) { store.enroll(identity, value, pin) }
                    finishEnrollment(saved, value, token)
                }
            }
        }
    }

    /**
     * Finishes enrollment only if this is still the same setup attempt.
     *
     * @param saved Saved supplied to [finishEnrollment].
     * @param value Input value to store, parse, or format.
     * @param token Authentication, push notification, or session token.
     */
    internal suspend fun finishEnrollment(
        saved: DeviceEnrollment,
        value: UserProfile,
        token: Long
    ): Unit = with(runtime) {
        with(state) {
            if (epoch != token || screen != SessionScreen.DevicePin || pendingIdentity?.uid != saved.uid) return@with
            enrollment = saved
            deliveryAddress = value.address
            language = value.language
            coverDob = value.dob
            coverFullName = value.fullName
            coverUsername = value.username
            coverType = value.coverType
            accountRole = value.role
            archivedConversationIds = withContext(Dispatchers.IO) { store.archivedConversationIds(saved.uid) }
            restoredClosedConversationIds = withContext(Dispatchers.IO) {
                store.restoredClosedConversationIds(saved.uid)
            }
            privateContactNotes = withContext(Dispatchers.IO) { store.privateContactNotes(saved.uid) }
            covers.restoreCoverData(saved.uid)
            navigation.quickExit()
            if (!localMode) history.loadCloudHistory(saved.uid, value.username)
            watchAccountChanges(AccountIdentity(saved.uid, value.username))
        }
    }

    /**
     * Saves the private trigger phrase before asking the user to create a PIN.
     *
     * @param trigger Trigger supplied to [saveProvisionedTrigger].
     */
    fun saveProvisionedTrigger(trigger: String) {
        with(runtime) {
            with(state) {
                val identity = pendingIdentity ?: return
                val existing = pendingProfile ?: return
                if (!InputPolicy.validTrigger(trigger)) {
                    message =
                        runtime.application.getString(R.string.choose_a_trigger_word_or_phrase_of_3_64_characters)
                    return
                }
                operations.runOperation(runtime.application.getString(R.string.ui_the_trigger_word_could_not_be_saved_retry_here)) { token ->
                    val updated = existing.copy(triggerHash = withContext(Dispatchers.Default) { InputPolicy.triggerHash(trigger) })
                    accounts.saveProfile(identity, updated)
                    withContext(Dispatchers.IO) { store.cacheProfile(identity.uid, updated) }
                    if (epoch == token) {
                        pendingProfile = updated
                        navigation.openScreen(SessionScreen.DevicePin)
                    }
                }
            }
        }
    }

    /**
     * Stops private services, clears the session, and returns to account entry.
     */
    fun signOut() {
        with(runtime) {
            with(state) {
                if ((screen != SessionScreen.Safe && screen != SessionScreen.Portal) || busy || enrollment == null) return
                val uid = enrollment!!.uid
                accountSyncSubscription?.close()
                accountSyncSubscription = null
                prioritySync.stop()
                PriorityReconciliationWorker.cancel(application, uid)
                LocalNotificationEventHandler.cancel(application)
                if (LiveLocationController.active(application)) LiveLocationController.stop(
                    application
                )
                if (AdminLocationService.active(application)) AdminLocationService.stop(application)
                navigation.quickExit()
                historySyncJob?.cancel()
                historySyncJob = null
                MessageSendWorker.cancelOwner(application, uid)
                busy = true
                scope.launch {
                    // Turn an unexpected sign out failure into a readable message.
                    try {
                        withContext(Dispatchers.IO) {
                            store.recordSettings(
                                uid,
                                SettingsEvent(
                                    area = "Olive Branch",
                                    action = "Signed out on this device"
                                )
                            )
                            store.forgetDevice()
                            messageOutbox.purge(uid)
                            chatCache.purge(uid)
                            documentIndex.purge(uid)
                            offlineMediaCache.purge(uid)
                            accountKeysets.purge(uid)?.let(AccountRecoveryKeyDeviceProtector()::forget)
                            SafetyAccessIndexStore(application).purge(uid)
                            SyncCheckpointStore(application).purge(uid)
                        }
                        // Cloud accounts also remove their Firebase sign-in record.
                        if (!localMode) runCatching {
                            withTimeoutOrNull(2_000.milliseconds) {
                                store.pendingHistory(uid).forEach { record ->
                                    accounts.saveHistoryRecord(
                                        AccountIdentity(uid, coverUsername),
                                        record
                                    )
                                    withContext(Dispatchers.IO) {
                                        store.markHistorySynced(
                                            uid,
                                            record
                                        )
                                    }
                                }
                                locationSharingRepository?.setLiveRecipients(uid, emptyList())
                                locationSharingRepository?.setLiveSessionState(uid, emptyList(), 0L, false)
                            }
                        }
                        if (!localMode) {
                            try {
                                withTimeoutOrNull(2_000.milliseconds) {
                                    VoipPushTokenRegistration.unregisterCurrentDevice(application)
                                } ?: Log.w(
                                    "VoipPushToken",
                                    "Push-token cleanup timed out during sign-out"
                                )
                            } catch (error: CancellationException) {
                                throw error
                            } catch (error: Exception) {
                                Log.w(
                                    "VoipPushToken",
                                    "Push-token cleanup failed; signed-out devices ignore call invitations",
                                    error
                                )
                            }
                        }
                        accounts.signOut()
                        enrollment = null
                        deliveryAddress =
                            DeliveryAddress()
                        language = ""
                        coverDob = ""
                        coverFullName = ""
                        coverUsername = ""
                        coverType = CoverType.FITNESS
                        accountRole = AccountRole.USER
                        profile = null
                        savedNews = emptyList()
                        archivedConversationIds = emptySet()
                        restoredClosedConversationIds = emptySet()
                        privateContactNotes = emptyMap()
                        passwordRecoveryEnrolled = null
                        coverDataVersion++
                        screen = SessionScreen.Cover
                    } catch (_: Exception) { // A failed quick exit must fail closed and leave the private interface locked.
                    } finally {
                        busy = false
                    }
                }
            }
        }
    }

    /**
     * Reads the encrypted device session without blocking the main UI thread.
     *
     * @return The resulting [DeviceSession], or `null` if unavailable.
     */
    private suspend fun restoreStoredSession(): DeviceSession? = with(runtime) {
        withContext(Dispatchers.IO) {
            store.currentSession() ?: if (!localMode) {
                accounts.authenticatedUid()?.let { uid ->
                    store.restoreActive(uid)
                    store.currentSession()
                }
            } else null
        }
    }

    /**
     * Rebuilds the correct cover, PIN, safe-app, or staff/admin screen from a saved session.
     *
     * @param restored Restored supplied to [restorePresentation].
     */
    private suspend fun restorePresentation(restored: DeviceSession) {
        with(runtime) {
            with(state) {
                val device = restored.enrollment
                val saved = restored.profile
                deliveryAddress = saved.address
                language = saved.language
                coverDob = saved.dob
                coverFullName = saved.fullName
                coverUsername = saved.username
                coverType = saved.coverType
                accountRole = saved.role
                covers.restoreCoverData(device.uid)
                if (!localMode) history.loadCloudHistory(device.uid, saved.username)
                if (saved.role != AccountRole.USER) profile = saved
                archivedConversationIds = withContext(Dispatchers.IO) { store.archivedConversationIds(device.uid) }
                restoredClosedConversationIds = withContext(Dispatchers.IO) {
                    store.restoredClosedConversationIds(device.uid)
                }
                privateContactNotes = withContext(Dispatchers.IO) { store.privateContactNotes(device.uid) }
                if (saved.role == AccountRole.SAFE_CONTACT) withContext(Dispatchers.IO) {
                    store.removePin(
                        device.uid
                    )
                }
            }
        }
    }

    /**
     * Reloads Storage data when the same account changes on another phone or browser.
     *
     * @param identity Authenticated account identity containing UID and username.
     */
    internal fun watchAccountChanges(identity: AccountIdentity) = with(runtime) {
        accountSyncSubscription?.close()
        accountSyncSubscription = null
        if (localMode) return@with
        prioritySync.start(identity.uid)
        accountSyncSubscription = AccountSyncRepository().observe(
            identity.uid,
            onChange = {
                scope.launch {
                    if (enrollment?.uid != identity.uid) return@launch
                    val refreshVersion = ++accountRefreshVersion
                    val coverChangeVersion = settings.coverChangeVersion
                    val coverWasSaving = settings.coverChangeInProgress
                    // A failed refresh leaves the last readable profile and notes on screen.
                    try {
                        val updatedProfile = accounts.profile(identity) ?: return@launch
                        val records = accounts.historyRecords(identity)
                        withContext(Dispatchers.IO) { store.mergeHistory(identity.uid, records) }
                        if (enrollment?.uid != identity.uid || refreshVersion != accountRefreshVersion) return@launch
                        if (!coverWasSaving) cloudCoverSyncMutex.withLock {
                            if (enrollment?.uid != identity.uid || refreshVersion != accountRefreshVersion) return@launch
                            if (coverChangeVersion == settings.coverChangeVersion) {
                                val saved = withContext(Dispatchers.IO) {
                                    store.cacheSyncedCover(identity.uid, updatedProfile.coverType)
                                }
                                if (enrollment?.uid != identity.uid || refreshVersion != accountRefreshVersion) return@launch
                                if (saved && coverChangeVersion == settings.coverChangeVersion) state.coverType = updatedProfile.coverType
                            }
                        }
                        state.profile = updatedProfile.copy(coverType = state.coverType)
                        state.deliveryAddress = updatedProfile.address
                        state.language = updatedProfile.language
                        state.coverDob = updatedProfile.dob
                        state.coverFullName = updatedProfile.fullName
                        enrollment = enrollment?.copy(
                            triggerHash = updatedProfile.triggerHash,
                            role = updatedProfile.role,
                        )
                        history.refreshHistory(identity.uid)
                    } catch (failure: CancellationException) {
                        throw failure
                    } catch (failure: Exception) {
                        state.message = failure.localizedMessage
                    }
                }
            },
            onError = { failure -> state.message = failure.localizedMessage },
        )
    }

    /**
     * Account session controller: Routes restored account.
     */
    private fun routeRestoredAccount() {
        with(runtime) {
            with(state) {
                screen = when (enrollment?.role) {
                    null -> SessionScreen.Cover
                    AccountRole.USER -> SessionScreen.Cover
                    AccountRole.SAFE_CONTACT -> SessionScreen.Safe
                    AccountRole.STAFF, AccountRole.ADMIN -> SessionScreen.Portal
                }
            }
        }
    }
}

// Signed-in users: clears private state when the safe app closes.

// Keeps private-note actions separate from the rest of the signed-in session.
internal class SessionPrivacy(private val runtime: SessionRuntime) {
    /**
     * Returns the idle timeout seconds.
     *
     * @return The computed idle timeout seconds numeric value.
     */
    fun idleTimeoutSeconds(): Int {
        val uid = runtime.coverAccountId ?: return IdlePolicy.DEFAULT_TIMEOUT_SECONDS
        val preferences = runtime.cloudState
        val previousMinutes = preferences.getInt("idle_timeout_minutes_$uid", 1).coerceIn(1, 5)
        return IdlePolicy.normalizeTimeout(preferences.getInt("idle_timeout_seconds_$uid", previousMinutes * 60))
    }

    /**
     * Sets idle timeout seconds.
     *
     * @param seconds Seconds supplied to [setIdleTimeoutSeconds].
     */
    fun setIdleTimeoutSeconds(seconds: Int) {
        val uid = runtime.coverAccountId ?: return
        runtime.cloudState.edit()
            .putInt("idle_timeout_seconds_$uid", IdlePolicy.normalizeTimeout(seconds))
            .apply()
        noteInteraction()
    }
    /**
     * Opens or closes the private note editor for the selected person.
     */
    fun noteInteraction() {
        with(runtime) {
            with(state) {
                if (screen != SessionScreen.Safe || accountRole != AccountRole.USER) return
                lastTouchAt = SystemClock.elapsedRealtime()
                if (idleCountdownSeconds != null) idleCountdownSeconds = null
            }
        }
    }

    /**
     * Records a screenshot or screen-recording alert in private activity history.
     *
     * @param kind Kind supplied to [captureDetected].
     */
    fun captureDetected(kind: String) {
        with(runtime) {
            with(state) {
                val isScreenshot = kind.equals("Screenshot", ignoreCase = true)
                if (accountRole == AccountRole.USER && screen == SessionScreen.Cover && isScreenshot) return
                if (privacyBlackout) return
                val uid = enrollment?.uid
                val switchedToCover = accountRole == AccountRole.USER && screen != SessionScreen.Cover
                if (accountRole == AccountRole.USER) navigation.quickExit()
                if (!(isScreenshot && switchedToCover)) {
                    privacyBlackout = true
                    if (isScreenshot) scope.launch {
                        delay(1_500.milliseconds)
                        privacyBlackout = false
                    }
                }
                if (uid == null) return
                scope.launch(Dispatchers.IO) {
                    runCatching {
                        store.recordSettings(
                            uid,
                            SettingsEvent(area = "Privacy", action = "$kind detected")
                        )
                        history.queueHistorySync()
                    }
                }
            }
        }
    }

    /**
     * Records when Android says screen recording has stopped.
     */
    fun recordingStopped() {
        with(runtime) {
            with(state) {
                privacyBlackout = false
            }
        }
    }

    /**
     * This warning applies only while the User safe area is open; background locking remains immediate.
     */
    fun startIdleTimer() {
        with(runtime) {
            with(state) {
                idleJob?.cancel()
                if (accountRole != AccountRole.USER) {
                    idleCountdownSeconds = null
                    return
                }
                noteInteraction()
                idleJob = scope.launch {
                    // Keep the idle timer running only while the private Safe App is open.
                    while (screen == SessionScreen.Safe) {
                        delay(250.milliseconds)
                        val accessibility =
                            application.getSystemService(AccessibilityManager::class.java)
                        val warningDuration =
                            if (Build.VERSION.SDK_INT >= 29) accessibility?.getRecommendedTimeoutMillis(
                                15_000,
                                AccessibilityManager.FLAG_CONTENT_TEXT or AccessibilityManager.FLAG_CONTENT_CONTROLS
                            )?.toLong() ?: 15_000L else 15_000L
                        val countdown = IdlePolicy.countdown(
                            SystemClock.elapsedRealtime() - lastTouchAt,
                            warningDuration,
                            idleTimeoutSeconds() * 1_000L,
                        )
                        if (countdown == 0) {
                            navigation.quickExit()
                            break
                        }
                        idleCountdownSeconds = countdown
                    }
                }
            }
        }
    }

    /**
     * A full-screen call is active interaction. Preserve the underlying Safe page and restart its full inactivity window only after the call overlay has gone away.
     */
    fun pauseIdleTimerForCall() {
        with(runtime) {
            with(state) {
                if (screen != SessionScreen.Safe || accountRole != AccountRole.USER) return
                idlePausedForCall = true
                idleJob?.cancel()
                idleJob = null
                idleCountdownSeconds = null
            }
        }
    }

    /**
     * Resumes idle timer after call.
     */
    fun resumeIdleTimerAfterCall() {
        with(runtime) {
            if (!idlePausedForCall) return
            idlePausedForCall = false
            if (state.screen == SessionScreen.Safe && state.accountRole == AccountRole.USER) {
                startIdleTimer()
            }
        }
    }
}
