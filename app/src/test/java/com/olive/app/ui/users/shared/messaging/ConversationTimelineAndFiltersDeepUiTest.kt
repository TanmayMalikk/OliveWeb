package com.olive.app.ui.users.shared.messaging

import android.Manifest
import android.app.Application
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.olive.app.R
import com.olive.app.data.account.AccountRole
import com.olive.app.data.messaging.ChatConversation
import com.olive.app.data.messaging.ChatMembershipAction
import com.olive.app.data.messaging.ChatMembershipEvent
import com.olive.app.data.messaging.ChatMessage
import com.olive.app.data.messaging.ChatSubscription
import com.olive.app.data.messaging.MessageDeliveryStatus
import com.olive.app.data.messaging.SUPPORT_TAG_NEEDS_ADMIN
import com.olive.app.data.messaging.SUPPORT_TAG_PLAN_CONSULT
import com.olive.app.support.OliveUiTestHost
import com.olive.app.support.createUiTestSession
import com.olive.app.ui.users.shared.navigation.SafePage
import com.olive.app.ui.users.shared.navigation.SessionScreen
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.eq
import org.mockito.ArgumentMatchers.isNull
import org.mockito.Mockito.doAnswer
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35], qualifiers = "w412dp-h915dp")
class ConversationTimelineAndFiltersDeepUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun staffMessagesFilterTabsAndChatPaneDeliveryStatusesRenderCleanly() {
        createUiTestSession(role = AccountRole.STAFF, screen = SessionScreen.Portal, page = SafePage.Messages, localMode = true).use { handle ->
            val session = handle.session
            val selfUid = session.coverAccountId ?: "staff-1"
            val ticket = ChatConversation(
                id = "conv-support-1",
                friendshipId = "tk-1",
                participantIds = listOf("user-1", selfUid),
                participantUsernames = mapOf("user-1" to "user_one", selfUid to "staff_one"),
                type = "SUPPORT",
                supportTag = "support",
                ownerUid = "user-1",
                staffUid = selfUid,
                lastMessage = "Need help",
                updatedAt = 2000L,
            )
            session.runtime.state.conversations = listOf(ticket)
            session.runtime.state.chatMessages = listOf(
                ChatMessage("m1", selfUid, "staff_one", "Queued note", 1000L, deliveryStatus = MessageDeliveryStatus.QUEUED),
                ChatMessage("m2", selfUid, "staff_one", "Retryable", 1100L, deliveryStatus = MessageDeliveryStatus.FAILED_RETRYABLE),
                ChatMessage("m3", selfUid, "staff_one", "Perm fail", 1200L, deliveryStatus = MessageDeliveryStatus.FAILED_PERMANENT, deliveryFailureCode = "ATTACHMENT_ACCESS_REVOKED"),
                ChatMessage("m4", selfUid, "staff_one", "Sending", 1300L, deliveryStatus = MessageDeliveryStatus.SENDING),
                ChatMessage("m5", "user-1", "user_one", "Incoming text", 1400L),
            )

            compose.setContent {
                OliveUiTestHost {
                    MessagesScreen(session, exit = {})
                }
            }
            compose.waitForIdle()

            // Switch support filter tabs as STAFF
            compose.onNodeWithTag("support_filter_$SUPPORT_TAG_PLAN_CONSULT").performClick().assertIsSelected()
            compose.onNodeWithTag("support_filter_$SUPPORT_TAG_NEEDS_ADMIN").performClick().assertIsSelected()
            compose.waitForIdle()

            // Open ChatPane and inspect delivery statuses
            session.runtime.state.activeConversation = ticket
            compose.waitForIdle()
            compose.onNodeWithTag("message_status_m2").performClick()
            compose.onNodeWithTag("message_status_m3").performClick()
            compose.waitForIdle()
        }
    }

    @Test
    fun ticketOwnerSeesTheNamesOfFriendsTheyAddedAndRemoved() {
        assertTicketMembershipLabels(
            role = AccountRole.USER,
            uid = "ticket-owner",
            added = "Case owner added Added guest",
            removed = "Case owner removed Added guest",
        )
    }

    @Test
    fun ticketTimelineAnonymizesFriendEventsForAdmins() {
        assertTicketMembershipLabels(
            role = AccountRole.ADMIN,
            uid = "ticket-admin",
            added = "Ticket #42 added a friend",
            removed = "Ticket #42 removed a friend",
            hiddenParticipant = "Added guest",
        )
    }

    private fun assertTicketMembershipLabels(
        role: AccountRole,
        uid: String,
        added: String,
        removed: String,
        hiddenParticipant: String? = null,
    ) {
        val ticket = ChatConversation(
            id = "fixture-ticket-42",
            friendshipId = "",
            participantIds = listOf("ticket-owner", "ticket-admin", "guest"),
            participantUsernames = mapOf("ticket-owner" to "Case owner", "guest" to "Added guest"),
            type = "SUPPORT",
            ownerUid = "ticket-owner",
            adminUid = "ticket-admin",
            ticketSequence = 42L,
        )
        val events = listOf(
            ChatMembershipEvent("added", ChatMembershipAction.ADDED, "ticket-owner", "Case owner", "guest", "Added guest", 1L),
            ChatMembershipEvent("help", ChatMembershipAction.ADMIN_HELP_REQUESTED, "ticket-staff", "Synthetic staff", "", "", 2L),
            ChatMembershipEvent("removed", ChatMembershipAction.REMOVED, "ticket-owner", "Case owner", "guest", "Added guest", 3L),
        )
        createUiTestSession(role = role, page = SafePage.Messages, uid = uid).use { handle ->
            val session = handle.session
            session.runtime.state.activeConversation = ticket
            doAnswer { invocation ->
                invocation.getArgument<(List<ChatMembershipEvent>) -> Unit>(2)(events)
                ChatSubscription {}
            }.`when`(handle.messaging).observeMembershipEvents(eq(ticket.id) ?: ticket.id, isNull(), any() ?: {})

            compose.setContent {
                OliveUiTestHost { MessagesScreen(session) }
            }
            compose.onNodeWithText(added).assertExists()
            compose.onNodeWithText("Admin help requested").assertExists()
            compose.onNodeWithText(removed).assertExists()
            if (hiddenParticipant != null) {
                compose.onNodeWithText(hiddenParticipant, substring = true).assertDoesNotExist()
            }
        }
    }

    @Test
    fun cancelingMicrophoneExplanationLeavesTheConversationReadyToType() {
        val context = RuntimeEnvironment.getApplication()
        Shadows.shadowOf(context).denyPermissions(Manifest.permission.RECORD_AUDIO)
        createUiTestSession(page = SafePage.Messages, localMode = false).use { handle ->
            val session = handle.session
            session.runtime.state.activeConversation = ChatConversation(
                id = "microphone-fixture",
                friendshipId = "fixture-friendship",
                participantIds = listOf("owner", "friend"),
                participantUsernames = mapOf("owner" to "Owner", "friend" to "Trusted Friend"),
            )

            compose.setContent {
                OliveUiTestHost { MessagesScreen(session) }
            }
            val microphone = compose.onNodeWithTag("record_voice_message")
            val explanation = compose.onNodeWithText(context.getString(R.string.ui_microphone_permission_required))
            microphone.performClick()
            explanation.assertExists()
            compose.onNodeWithText(context.getString(R.string.cancel)).performClick()
            explanation.assertDoesNotExist()
            microphone.assertExists()
            compose.runOnIdle { assertFalse(session.callPermissionRequestOpen) }
        }
    }
}
