// Safe-app voice calls: invitation polling, live audio call controls, and background service management.
package com.olive.app.ui.users.shared.navigation

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.olive.app.R
import com.olive.app.data.account.AccountRole
import com.olive.app.data.messaging.ChatConversation
import com.olive.app.data.messaging.VoipApiException
import com.olive.app.data.messaging.VoipCall
import com.olive.app.data.messaging.VoipCallForegroundService
import com.olive.app.data.messaging.VoipCallStatus
import com.olive.app.data.messaging.VoipInvitation
import com.olive.app.data.messaging.VoipManager
import com.olive.app.data.messaging.VoipParticipantStatus
import com.olive.app.data.messaging.VoipPushTokenRegistration
import com.olive.app.data.messaging.VoipSessionController
import com.olive.app.data.messaging.VoipSessionState
import com.olive.app.data.messaging.canBeJoinedBy
import com.olive.app.data.messaging.isVoipApiConfigured
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Determines whether the app should leave group call.
 *
 * @param call Call supplied to [shouldLeaveGroupCall].
 * @param currentUid Current user ID supplied to [shouldLeaveGroupCall].
 * @param remoteParticipantCount Remote participant count supplied to [shouldLeaveGroupCall].
 * @return `true` if should leave group call, or `false` otherwise.
 */
internal fun shouldLeaveGroupCall(
    call: VoipCall,
    currentUid: String,
    remoteParticipantCount: Int,
): Boolean = call.participants.size > 2 && currentUid.isNotBlank() &&
    (call.callerId != currentUid || remoteParticipantCount > 0)

internal data class SessionCallsUiState(
    val invitations: List<VoipInvitation> = emptyList(),
    val callHistory: List<VoipCall> = emptyList(),
    val message: String? = null,
    val pollingError: String? = null,
)

internal class SessionCalls(
    private val application: Application,
    private val scope: CoroutineScope,
    private val manager: VoipManager = VoipManager(),
    private val controller: VoipSessionController = VoipSessionController.create(application, manager),
    val available: Boolean = isVoipApiConfigured(),
) {
    private val invitationPreferences = application.getSharedPreferences(
        "dismissed-voip-invitations",
        Context.MODE_PRIVATE,
    )
    private var invitationJob: Job? = null
    private var callJoinJob: Job? = null
    private var observedUid: String? = null
    private var configuredRole: AccountRole? = null
    private val suppressedInvitationIds = invitationPreferences
        .getStringSet(DISMISSED_INVITATIONS_KEY, emptySet())
        .orEmpty()
        .toMutableSet()
    private val invitationFirstSeenAt = mutableMapOf<String, Long>()

    val state: StateFlow<VoipSessionState> = controller.state
    private val uiStateFlow = MutableStateFlow(SessionCallsUiState())
    val uiState: StateFlow<SessionCallsUiState> = uiStateFlow.asStateFlow()
    private var uiStateSnapshot by mutableStateOf(uiStateFlow.value)

    /**
     * Atomically updates the UI state flow and updates the local state snapshot.
     *
     * @param transform State reducer transforming current state.
     */
    private inline fun updateUiState(transform: (SessionCallsUiState) -> SessionCallsUiState) {
        uiStateSnapshot = uiStateFlow.updateAndGet(transform)
    }

    var invitations: List<VoipInvitation>
        get() = uiStateSnapshot.invitations
        private set(value) = updateUiState { it.copy(invitations = value) }
    var callHistory: List<VoipCall>
        get() = uiStateSnapshot.callHistory
        private set(value) = updateUiState { it.copy(callHistory = value) }
    var message: String?
        get() = uiStateSnapshot.message
        private set(value) = updateUiState { it.copy(message = value) }

    val pollingError: String? get() = uiStateSnapshot.pollingError

    init {
        // Keeps the microphone session running while the phone is on Home or another app is open.
        scope.launch {
            state.map { callState ->
                when (callState) {
                    is VoipSessionState.Connecting -> callState.call.callId
                    is VoipSessionState.Active -> callState.call.callId
                    is VoipSessionState.Leaving -> callState.call.callId
                    else -> null
                }
            }.distinctUntilChanged().collect { callId ->
                if (callId == null) VoipCallForegroundService.stop(application)
                else VoipCallForegroundService.start(application, callId, configuredRole == AccountRole.USER)
            }
        }
    }

    /**
     * Starts one invitation listener while this signed-in person has the messaging screen open.
     *
     * @param uid Firebase UID of the target user account.
     * @param role Account role determining workspace permissions.
     */
    fun observeInvitations(uid: String, role: AccountRole) {
        if (!available || uid.isBlank()) {
            stopObserving()
            return
        }
        if (configuredRole != role) {
            configuredRole = role
            scope.launch {
                runCatching { VoipPushTokenRegistration.configureForRole(application, role) }
            }
        }
        if (!canUseVoip(role)) {
            stopObserving()
            return
        }
        if (observedUid == uid && invitationJob?.isActive == true) return
        stopObserving()
        observedUid = uid
        invitationJob = scope.launch {
            while (isActive) {
                try {
                    val calls = manager.listCalls()
                    if (!isActive || observedUid != uid) return@launch
                    updateUiState { it.copy(pollingError = null) }
                    callHistory = calls
                    val now = System.currentTimeMillis()
                    val received = calls.filter { call ->
                        call.status == VoipCallStatus.ACTIVE && call.callerId != uid &&
                            call.participants.any {
                                it.userId == uid && it.status == VoipParticipantStatus.PENDING
                            }
                    }.map { call ->
                        VoipInvitation(
                            callId = call.callId,
                            callerId = call.callerId,
                            name = call.callerName.ifBlank { call.name },
                            status = VoipParticipantStatus.PENDING,
                            expiresAt = call.expiresAt,
                        )
                    }
                    received.forEach { invitationFirstSeenAt.putIfAbsent(it.callId, now) }
                    val locallyExpired = received.filter { invitation ->
                        val deadline = invitation.expiresAt.takeIf { it > 0 }
                            ?: (invitationFirstSeenAt.getValue(invitation.callId) + LOCAL_RING_TIMEOUT_MS)
                        deadline <= now
                    }.mapTo(mutableSetOf(), VoipInvitation::callId)
                    if (locallyExpired.isNotEmpty()) rememberSuppressed(locallyExpired)
                    invitations = received.filter {
                        it.callId !in suppressedInvitationIds
                    }
                    val sessionCall = when (val current = state.value) {
                        is VoipSessionState.Connecting -> current.call
                        is VoipSessionState.Active -> current.call
                        else -> null
                    }
                    if (sessionCall != null && calls.firstOrNull {
                            it.callId == sessionCall.callId
                        }?.status?.let { it != VoipCallStatus.ACTIVE } == true
                    ) controller.dismiss()
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    // Metadata polling is independent of the live audio room. Retain history,
                    // retry in the background, and do not queue an unrelated call-error popup.
                    if (isActive && observedUid == uid) {
                        updateUiState {
                            it.copy(
                                pollingError = error.message
                                    ?: application.getString(R.string.voip_check_calls_failed),
                            )
                        }
                    }
                }
                val callIsOpen = state.value is VoipSessionState.Connecting ||
                    state.value is VoipSessionState.Active || invitations.isNotEmpty()
                delay((if (callIsOpen) ACTIVE_CALL_POLL_MS else IDLE_CALL_POLL_MS).milliseconds)
            }
        }
    }

    /**
     * Starts a call with every other person in a direct or personal group chat.
     *
     * @param conversation Conversation metadata including participants and ticket status.
     * @param callerUid Caller user ID supplied to [start].
     * @param role Account role determining workspace permissions.
     */
    fun start(conversation: ChatConversation, callerUid: String, role: AccountRole) {
        if (!canCallFromConversation(role, conversation, callerUid, available)) {
            message = application.getString(R.string.voip_personal_chats_only)
            return
        }
        val recipients = conversation.participantIds.filterNot { it == callerUid }.distinct()
        val privateCallLabel = application.getString(R.string.voip_private_call)
        val recipientName = conversation.participantIds
            .filterNot { it == callerUid }
            .mapNotNull(conversation.participantUsernames::get)
            .filter(String::isNotBlank)
            .joinToString(", ")
            .ifBlank { privateCallLabel }
        val callerName = conversation.participantUsernames[callerUid]
            .orEmpty()
            .ifBlank { privateCallLabel }
        launchCallJoin {
            controller.startAndJoin(
                recipientName,
                callerUid,
                recipients,
                callerName,
                conversation.id,
            )
        }
    }

    /**
     * Accepts the selected invitation and joins its LiveKit audio room.
     *
     * @param invitation Invitation supplied to [accept].
     * @param currentUid Current user ID supplied to [accept].
     * @param role Account role determining workspace permissions.
     */
    fun accept(invitation: VoipInvitation, currentUid: String, role: AccountRole) {
        if (!canUseVoip(role) || currentUid.isBlank()) return
        suppressInvitation(invitation.callId)
        launchCallJoin { controller.acceptAndJoin(invitation.callId, currentUid) }
    }

    /**
     * Hides the invitation before Android opens its microphone permission window. This prevents the polling loop from restoring the full-screen prompt while permission is being answered.
     *
     * @param invitation Invitation supplied to [hide].
     */
    fun hide(invitation: VoipInvitation) {
        suppressInvitation(invitation.callId)
    }

    /**
     * Declines the invitation without opening the microphone or joining its room.
     *
     * @param invitation Invitation supplied to [decline].
     * @param currentUid Current user ID supplied to [decline].
     * @param role Account role determining workspace permissions.
     */
    fun decline(invitation: VoipInvitation, currentUid: String, role: AccountRole) {
        if (!canUseVoip(role) || currentUid.isBlank()) return
        suppressInvitation(invitation.callId)
        scope.launch {
            runCallAction {
                manager.declineCall(invitation.callId, currentUid)
            }
        }
    }

    /**
     * Joins an active call from the event shown in chat, using the member's current call status.
     *
     * @param call Call supplied to [joinActive].
     * @param currentUid Current user ID supplied to [joinActive].
     * @param role Account role determining workspace permissions.
     */
    fun joinActive(call: VoipCall, currentUid: String, role: AccountRole) {
        if (!canUseVoip(role) || !call.canBeJoinedBy(currentUid)) return
        launchCallJoin {
            when (call.participants.firstOrNull { it.userId == currentUid }?.status) {
                VoipParticipantStatus.PENDING -> controller.acceptAndJoin(call.callId, currentUid)
                VoipParticipantStatus.DECLINED -> controller.rejoinCall(call.callId)
                VoipParticipantStatus.ACCEPTED -> controller.joinCall(call)
                null -> Unit
            }
        }
    }

    /**
     * Updates whether other people in the active call can hear this device's microphone.
     *
     * @param muted Whether to apply muted.
     */
    fun setMuted(muted: Boolean) {
        scope.launch { runCallAction { controller.setMicrophoneMuted(muted) } }
    }

    /**
     * Sets speaker enabled.
     *
     * @param enabled Whether this feature or control is currently enabled.
     */
    fun setSpeakerEnabled(enabled: Boolean) {
        scope.launch { runCallAction { controller.setSpeakerEnabled(enabled) } }
    }

    /**
     * Launches call join.
     *
     * @param action Action or callback executed for action.
     */
    private fun launchCallJoin(action: suspend () -> Unit) {
        if (callJoinJob?.isActive == true || state.value is VoipSessionState.Active ||
            state.value is VoipSessionState.Connecting || state.value is VoipSessionState.Leaving) return
        callJoinJob = scope.launch { runCallAction(action) }
    }

    /**
     * Checks whether the caller can handle notification.
     *
     * @param callId Unique identifier of the VoIP call session.
     * @return `true` if can handle notification, or `false` otherwise.
     */
    fun canHandleNotification(callId: String): Boolean = when (val current = state.value) {
        is VoipSessionState.Connecting -> current.call.callId == callId
        is VoipSessionState.Active -> current.call.callId == callId
        else -> false
    }

    /**
     * A caller ends the room. A member leaving a group only disconnects their own phone.
     *
     * @param currentUid Current user ID supplied to [finish].
     * @param expectedCallId Optional expected call ID supplied to [finish].
     * @return The resulting [Job] instance.
     */
    fun finish(currentUid: String, expectedCallId: String? = null): Job {
        val joining = callJoinJob
        return scope.launch {
            if (state.value == VoipSessionState.Idle) joining?.join()
            runCallAction {
                val active = state.value
                val call = when (active) {
                    is VoipSessionState.Connecting -> active.call
                    is VoipSessionState.Active -> active.call
                    is VoipSessionState.Error -> active.call
                    else -> null
                } ?: return@runCallAction
                if (expectedCallId != null && call.callId != expectedCallId) return@runCallAction
                val remoteParticipantCount = (active as? VoipSessionState.Active)
                    ?.remoteParticipantCount
                    ?: 0
                when {
                    active is VoipSessionState.Error -> controller.dismiss()
                    shouldLeaveGroupCall(call, currentUid, remoteParticipantCount) ->
                        controller.leaveCall()
                    else -> controller.endCall()
                }
            }
        }
    }

    /**
     * Clears message.
     */
    fun clearMessage() {
        message = null
    }

    /**
     * Reports the session calls.
     *
     * @param message Chat message or remote payload.
     */
    fun report(message: String) {
        this.message = message
    }

    /**
     * Stops network polling when the session is cleared or the account no longer supports calls.
     */
    fun close() {
        stopObserving()
        VoipCallForegroundService.stop(application)
        val current = state.value
        if (current is VoipSessionState.Connecting || current is VoipSessionState.Active ||
            current is VoipSessionState.Error) finish("")
    }

    /**
     * Stops observing.
     */
    private fun stopObserving() {
        invitationJob?.cancel()
        invitationJob = null
        observedUid = null
        invitations = emptyList()
        invitationFirstSeenAt.clear()
        updateUiState { it.copy(pollingError = null) }
    }

    /**
     * Computes history for.
     *
     * @param conversationId Unique identifier of the conversation or support ticket.
     * @param role Account role determining workspace permissions.
     * @return List of resulting history for items.
     */
    fun historyFor(conversationId: String, role: AccountRole): List<VoipCall> =
        if (canUseVoip(role)) callHistory.filter { it.conversationId == conversationId }
        else emptyList()

    /**
     * Cancels notification.
     *
     * @param callId Unique identifier of the VoIP call session.
     */
    private fun cancelNotification(callId: String) {
        androidx.core.app.NotificationManagerCompat.from(application).cancel(callId.hashCode())
    }

    /**
     * Computes suppress invitation.
     *
     * @param callId Unique identifier of the VoIP call session.
     */
    private fun suppressInvitation(callId: String) {
        rememberSuppressed(setOf(callId))
        invitations = invitations.filterNot { it.callId == callId }
        cancelNotification(callId)
    }

    /**
     * Computes remember suppressed.
     *
     * @param callIds Collection of call IDs values to process.
     */
    private fun rememberSuppressed(callIds: Set<String>) {
        suppressedInvitationIds += callIds
        invitationPreferences.edit {
            putStringSet(DISMISSED_INVITATIONS_KEY, suppressedInvitationIds.toSet())
        }
    }

    /**
     * Executes call action.
     *
     * @param action Action or callback executed for action.
     */
    private suspend fun runCallAction(action: suspend () -> Unit) {
        message = null
        try {
            action()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            message = if (error is VoipApiException && error.statusCode == 401) {
                application.getString(R.string.voip_sign_in_again)
            } else if (error is java.net.SocketTimeoutException) application.getString(R.string.voip_timeout)
            else error.message ?: application.getString(R.string.voip_call_failed)
            // A failed API or room request returns to chat so its error cannot cover unrelated support screens.
            if (state.value is VoipSessionState.Error) controller.dismiss()
        }
    }

    companion object {
        private const val DISMISSED_INVITATIONS_KEY = "call_ids"
        private const val LOCAL_RING_TIMEOUT_MS = 20_000L
        private const val ACTIVE_CALL_POLL_MS = 1_000L
        private const val IDLE_CALL_POLL_MS = 5_000L
    }
}
