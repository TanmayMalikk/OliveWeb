// All safe-app roles: shows friends, direct messages, and staff support chats.
package com.olive.app.ui.users.shared.messaging

import com.olive.app.ui.shared.OliveButton as Button
import com.olive.app.ui.shared.OliveIconButton as IconButton
import com.olive.app.ui.shared.OliveOutlinedButton as OutlinedButton
import com.olive.app.ui.shared.OliveOutlinedCard as OutlinedCard
import com.olive.app.ui.shared.OliveTextButton as TextButton
import com.olive.app.ui.shared.*
import com.olive.app.ui.users.shared.navigation.*
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.olive.app.ui.shared.LocalizedIcon as Icon
import androidx.compose.ui.res.stringResource
import com.olive.app.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.verticalScroll
import com.olive.app.data.account.AccountRole
import com.olive.app.data.messaging.ChatConversation
import com.olive.app.data.messaging.DirectoryUser
import com.olive.app.data.messaging.SUPPORT_TAG_NEEDS_ADMIN
import com.olive.app.data.messaging.SUPPORT_TAG_PLAN_CONSULT
import com.olive.app.data.messaging.SUPPORT_TAG_SUPPORT
import com.olive.app.ui.shared.Muted
import com.olive.app.ui.users.shared.navigation.SessionViewModel

/**
 * Completed tickets stay archived unless this account manually restores them to the regular list.
 *
 * @param conversation Conversation metadata including participants and ticket status.
 * @param archivedIds Collection of archived IDs values to process.
 * @param restoredClosedIds Collection of restored closed IDs values to process.
 * @return `true` if is conversation archived, or `false` otherwise.
 */
internal fun isConversationArchived(
    conversation: ChatConversation,
    archivedIds: Set<String>,
    restoredClosedIds: Set<String>,
): Boolean = conversation.id in archivedIds ||
    (conversation.closedAt > 0L && conversation.id !in restoredClosedIds)

/**
 * Staff sort every assigned ticket type, while admins work only with escalated tickets.
 *
 * @param role Account role determining workspace permissions.
 * @return List of resulting visible support tags items.
 */
internal fun visibleSupportTags(role: AccountRole): List<String> = when (role) {
    AccountRole.ADMIN -> listOf(SUPPORT_TAG_NEEDS_ADMIN)
    AccountRole.STAFF -> listOf(
        SUPPORT_TAG_PLAN_CONSULT,
        SUPPORT_TAG_SUPPORT,
        SUPPORT_TAG_NEEDS_ADMIN,
    )
    else -> emptyList()
}

/**
 * Friends and DMs share this adaptive screen: one pane on phones and a sidebar plus chat on wider devices. UI sizing: messaging switches to two panes at 720dp; the sidebar is 340dp wide and the list scrolls past the floating controls.
 *
 * @param session Shared session view model owning application state and actions.
 * @param exit Action or callback executed for exit.
 * @param initialSupportFilter Optional initial support filter supplied to [MessagesScreen].
 */
@Composable
internal fun MessagesScreen(
    session: SessionViewModel,
    exit: (() -> Unit)? = null,
    initialSupportFilter: String? = null,
) {
    val currentUid = session.coverAccountId.orEmpty()
    val active = session.messages.activeConversation?.takeIf { currentUid in it.participantIds }
    // Keep the chosen list visible while a phone opens a chat and returns from it.
    var showingArchived by rememberSaveable(currentUid) { mutableStateOf(false) }
    val allowedSupportTags = visibleSupportTags(session.accountRole)
    var supportFilter by rememberSaveable(initialSupportFilter, session.accountRole) {
        mutableStateOf(initialSupportFilter?.takeIf { it in allowedSupportTags }
            ?: allowedSupportTags.firstOrNull() ?: SUPPORT_TAG_SUPPORT)
    }
    var ticketChats by rememberSaveable(currentUid, session.accountRole) { mutableStateOf(false) }
    LaunchedEffect(active?.id) {
        if (allowedSupportTags.isEmpty() && active != null && ticketChats != (active.type == "SUPPORT")) {
            ticketChats = active.type == "SUPPORT"
            showingArchived = isConversationArchived(
                active, session.messages.archivedConversationIds, session.messages.restoredClosedConversationIds,
            )
        }
    }
    val changeChatTab: (Boolean) -> Unit = { tickets ->
        if (ticketChats != tickets) {
            if (active != null) session.messages.closeConversation()
            ticketChats = tickets
            showingArchived = false
        }
    }
    val chatExit = exit.takeIf { session.accountRole == AccountRole.USER }
    val listState = rememberLazyListState()
    val wtDirective = LocalWalkthroughDirective.current
    var wtInviteOpen by remember(currentUid) { mutableStateOf(false) }
    LaunchedEffect(wtDirective?.stepId, wtDirective?.action) {
        when (wtDirective?.action) {
            "messages_tab_dms" -> {
                changeChatTab(false)
                wtInviteOpen = false
            }
            "messages_open_invite" -> {
                changeChatTab(false)
                wtInviteOpen = true
            }
            "messages_tab_tickets" -> {
                changeChatTab(true)
                wtInviteOpen = false
            }
            else -> wtInviteOpen = false
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 720.dp
        // Wide screens place the conversation list and open chat beside each other.
        if (wide) Row(Modifier.fillMaxSize()) {
            MessagingSidebar(
                session, currentUid, portalExit(session, exit), showingArchived,
                ticketChats = ticketChats, onChatTabChange = changeChatTab,
                supportFilter = supportFilter,
                onSupportFilterChange = { supportFilter = it },
                onShowingArchivedChange = { showingArchived = it },
                modifier = Modifier.width(340.dp).fillMaxHeight(),
                listState = listState,
            )
            VerticalDivider()
            if (active == null) Box(
                Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.select_a_friend_or_conversation_to_start_messaging),
                    color = Muted
                )
            } else ChatPane(session, currentUid, false, chatExit, Modifier.weight(1f).fillMaxHeight())
        } else if (active == null) MessagingSidebar(
            session, currentUid, portalExit(session, exit), showingArchived,
            ticketChats = ticketChats, onChatTabChange = changeChatTab,
            supportFilter = supportFilter,
            onSupportFilterChange = { supportFilter = it },
            onShowingArchivedChange = { showingArchived = it },
            modifier = Modifier.fillMaxSize(),
            listState = listState,
        )
        else {
            val back = rememberOliveBack(onBack = session.messages::closeConversation)
            OliveRouteEntrance(active.id, back) {
                ChatPane(session, currentUid, true, chatExit, Modifier.fillMaxSize())
            }
        }
        if (wtInviteOpen) {
            FriendInviteDialog(
                uid = currentUid,
                createInvite = { refresh -> session.messages.createFriendInvite(currentUid, refresh) },
                observeUnavailable = { code, onUnavailable ->
                    session.messages.observeFriendInviteUnavailable(currentUid, code, onUnavailable)
                },
                inWindow = true,
                onDismiss = { wtInviteOpen = false },
            )
        }
    }
}

/**
 * Composes the chat tab label UI element.
 *
 * @param label Accessible label or display caption.
 * @param count Count supplied to [ChatTabLabel].
 */
@Composable
private fun ChatTabLabel(label: String, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label)
        if (count > 0) Badge { Text(if (count > 99) "99+" else count.toString()) }
    }
}

/**
 * Chooses whether Back returns to the dashboard or closes the organization portal.
 *
 * @param session Shared session view model owning application state and actions.
 * @param exit Action or callback executed for exit.
 * @return The resulting portal exit.
 */
private fun portalExit(session: SessionViewModel, exit: (() -> Unit)?) =
    if (session.screen == SessionScreen.Portal) exit else null

/**
 * UI sizing/color: the sidebar uses 20dp side padding, 10dp list gaps, soft status-card colors, and Material title styles.
 *
 * @param session Shared session view model owning application state and actions.
 * @param currentUid Current user ID supplied to [MessagingSidebar].
 * @param exit Action or callback executed for exit.
 * @param showingArchived Whether to apply showing archived.
 * @param onShowingArchivedChange Callback invoked when showing archived change changes or occurs.
 * @param supportFilter Support filter supplied to [MessagingSidebar].
 * @param ticketChats Whether to apply ticket chats.
 * @param onChatTabChange Callback invoked when chat tab change changes or occurs.
 * @param onSupportFilterChange Callback invoked when support filter change changes or occurs.
 * @param modifier Compose modifier applied to the root layout.
 * @param listState The scroll state of the displayed list.
 */
@Composable
private fun MessagingSidebar(
    session: SessionViewModel,
    currentUid: String,
    exit: (() -> Unit)?,
    showingArchived: Boolean,
    onShowingArchivedChange: (Boolean) -> Unit,
    supportFilter: String,
    ticketChats: Boolean,
    onChatTabChange: (Boolean) -> Unit,
    onSupportFilterChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val uiText = rememberResourceText()
    val offerUndo = LocalOliveUndo.current
    val messaging by session.messages.state.collectAsState()
    val organizationAccount = session.accountRole in setOf(AccountRole.STAFF, AccountRole.ADMIN)
    var unreadOnly by rememberSaveable { mutableStateOf(false) }
    val allowedSupportTags = visibleSupportTags(session.accountRole)
    val memberConversations = messaging.conversations.filter { currentUid in it.participantIds }
    val roleConversations = if (organizationAccount) memberConversations.filter {
        it.type == "SUPPORT" && it.supportTag == supportFilter
    } else memberConversations.filter { (it.type == "SUPPORT") == ticketChats }
    val shownConversations = roleConversations.filter {
        isConversationArchived(
            it,
            messaging.archivedConversationIds,
            messaging.restoredClosedConversationIds,
        ) == showingArchived && (!unreadOnly || session.messages.isUnread(it))
    }
    val archivedCount = roleConversations.count {
        isConversationArchived(
            it,
            messaging.archivedConversationIds,
            messaging.restoredClosedConversationIds,
        )
    }
    var conversationActions by remember { mutableStateOf<ChatConversation?>(null) }
    var noteTargets by remember { mutableStateOf<List<DirectoryUser>?>(null) }

    var reconnectPassword by rememberSaveable { mutableStateOf("") }
    var friendsExpanded by rememberSaveable { mutableStateOf(false) }
    var pendingExpanded by rememberSaveable { mutableStateOf(false) }
    var outgoingExpanded by rememberSaveable { mutableStateOf(false) }
    var lastListFilter by remember { mutableStateOf(Triple(ticketChats, showingArchived, supportFilter)) }
    LaunchedEffect(ticketChats, showingArchived, supportFilter) {
        val current = Triple(ticketChats, showingArchived, supportFilter)
        if (current != lastListFilter) {
            lastListFilter = current
            listState.scrollToItem(0)
        }
    }
    LazyColumn(
        modifier,
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = exit ?: session.navigation::back, modifier = Modifier.testTag("safe_home")) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        uiText(R.string.ui_previous_safe_page)
                    )
                }
                Text(
                    stringResource(if (organizationAccount) R.string.support_conversations else R.string.friends_messages),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() })
            }
            if (session.localMode) Text(
                stringResource(R.string.messaging_needs_a_firebase_connected_build),
                color = Muted
            )
        }
        if (!organizationAccount) item("chat_tabs") {
            PrimaryTabRow(
                selectedTabIndex = if (ticketChats) 1 else 0,
                modifier = Modifier.walkthroughTarget("messages_chat_tabs"),
            ) {
                Tab(
                    selected = !ticketChats,
                    onClick = { onChatTabChange(false) },
                    text = { ChatTabLabel(uiText(R.string.chat_dms_tab), session.messages.unreadCountForChatTab(false)) },
                    modifier = Modifier.walkthroughTarget("messages_dms_tab").testTag("messages_dms_tab"),
                )
                Tab(
                    selected = ticketChats,
                    onClick = { onChatTabChange(true) },
                    text = { ChatTabLabel(uiText(R.string.chat_tickets_tab), session.messages.unreadCountForChatTab(true)) },
                    modifier = Modifier.walkthroughTarget("messages_tickets_tab").testTag("messages_tickets_tab"),
                )
            }
        }
        if (session.messages.needsReconnect) item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = WarmBannerYellow,
                modifier = Modifier.fillMaxWidth()
            ) {
                var reconnectShake by remember { mutableIntStateOf(0) }
                var reconnectError by remember { mutableStateOf(false) }
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        uiText(R.string.ui_reconnect_your_account),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        uiText(R.string.ui_your_local_olive_branch_account_is_locked_safely_but_firebase_nee),
                        color = Muted
                    )
                    Field(
                        uiText(R.string.ui_account_password),
                        reconnectPassword,
                        "messaging_reconnect_password",
                        secret = true,
                        showSecretToggle = true,
                        enabled = !session.messages.busy,
                        error = if (reconnectError && reconnectPassword.isBlank()) uiText(R.string.enter_your_current_password) else null,
                        shakeTrigger = reconnectShake,
                    ) {
                        reconnectPassword = it.take(128)
                        reconnectError = false
                    }
                    Button(
                        onClick = {
                            if (reconnectPassword.isBlank()) {
                                reconnectError = true
                                reconnectShake += 1
                            } else {
                                session.messages.reconnectMessaging(reconnectPassword) {
                                    reconnectPassword = ""
                                }
                            }
                        },
                        enabled = !session.messages.busy,
                        modifier = Modifier.fillMaxWidth().testTag("messaging_reconnect")
                    ) { Text(stringResource(R.string.reconnect)) }
                }
            }
        }
        if (!organizationAccount && !ticketChats && !showingArchived) item("friend_invite_controls") {
            FriendInviteControls(
                session = session,
                unreadOnly = unreadOnly,
                onUnreadOnlyChange = { unreadOnly = !unreadOnly },
            )
        } else item("unread_filter") {
            FilterChip(
                selected = unreadOnly,
                onClick = { unreadOnly = !unreadOnly },
                label = { Text(uiText(R.string.chat_unread_only)) },
            )
        }
        if (organizationAccount) item {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                allowedSupportTags.forEach { tag ->
                    val label = stringResource(
                        when (tag) {
                            SUPPORT_TAG_PLAN_CONSULT -> R.string.support_filter_plan_consults
                            SUPPORT_TAG_NEEDS_ADMIN -> if (session.accountRole == AccountRole.ADMIN) {
                                R.string.support_ticket_escalation
                            } else {
                                R.string.support_filter_needs_admin
                            }
                            else -> R.string.support_filter_support
                        }
                    )
                    val unreadCount = session.messages.unreadCountForSupportTag(tag)
                    FilterChip(
                        selected = supportFilter == tag,
                        onClick = { onSupportFilterChange(tag) },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(label)
                                if (unreadCount > 0) Badge {
                                    Text(if (unreadCount > 99) "99+" else unreadCount.toString())
                                }
                            }
                        },
                        modifier = Modifier.testTag("support_filter_$tag"),
                    )
                }
            }
        }
        val showSkeleton = session.messages.conversations.isEmpty() && session.messages.loadingIndex
        if (showSkeleton) item {
            val layout = if (organizationAccount || ticketChats) SkeletonLayout.TicketList else SkeletonLayout.ChatList
            LoadingSkeleton(layout, rows = 3)
        }
        item { Status(session) }
        if (showSkeleton) return@LazyColumn
        if (!organizationAccount && !ticketChats && !showingArchived) friendLists(
            session = session,
            pendingExpanded = pendingExpanded,
            onPendingExpandedChange = { pendingExpanded = it },
            outgoingExpanded = outgoingExpanded,
            onOutgoingExpandedChange = { outgoingExpanded = it },
            friendsExpanded = friendsExpanded,
            onFriendsExpandedChange = { friendsExpanded = it },
            onNoteTargets = { noteTargets = it },
        )
        if (showingArchived) item {
            Text(stringResource(R.string.archived_chats), style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() })
        }
        if (organizationAccount) item {
            Text(stringResource(when (supportFilter) {
                SUPPORT_TAG_PLAN_CONSULT -> R.string.support_filter_plan_consults
                SUPPORT_TAG_NEEDS_ADMIN -> R.string.support_filter_needs_admin
                else -> R.string.support_filter_support
            }), style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() })
        }
        if (shownConversations.isEmpty() && (!organizationAccount || showingArchived)) item {
            Text(stringResource(when {
                showingArchived -> R.string.no_archived_chats
                ticketChats -> R.string.support_no_conversations
                else -> R.string.no_conversations_yet
            }), color = Muted)
        }
        items(shownConversations, key = { "conversation-${it.id}" }) { conversation ->
            ConversationRow(
                conversation, currentUid, session.accountRole,
                Modifier.animateItem().fillMaxWidth().testTag("conversation_${conversation.id}"),
                unread = session.messages.isUnread(conversation),
                onOpen = { session.messages.openConversation(conversation) },
                onActions = { conversationActions = conversation },
            )
        }
        item {
            OutlinedButton(
                onClick = { onShowingArchivedChange(!showingArchived) },
                modifier = Modifier.fillMaxWidth().testTag("archived_chats"),
            ) {
                Text(
                    if (showingArchived) stringResource(R.string.back_to_messages)
                    else stringResource(R.string.archived_chats_count, archivedCount)
                )
            }
        }
    }
    conversationActions?.let { conversation ->
        ConversationActionsDialog(
            conversation = conversation,
            archived = isConversationArchived(
                conversation,
                session.messages.archivedConversationIds,
                session.messages.restoredClosedConversationIds,
            ),
            closed = conversation.closedAt > 0L,
            currentUid = currentUid,
            role = session.accountRole,
            friendUids = session.messages.friends.mapTo(mutableSetOf()) { it.uid },
            onArchive = {
                if (
                    session.accountRole in setOf(AccountRole.STAFF, AccountRole.ADMIN) &&
                    conversation.type == "SUPPORT" &&
                    conversation.closedAt == 0L
                ) {
                    // Staff closing a ticket archives the same chat for every participant.
                    session.messages.closeSupportChat(conversation.id)
                } else {
                    val archive = !isConversationArchived(
                        conversation,
                        session.messages.archivedConversationIds,
                        session.messages.restoredClosedConversationIds,
                    )
                    session.messages.setConversationArchived(conversation, archive) {
                        val message = if (archive) R.string.undo_chat_archived else R.string.undo_chat_restored
                        offerUndo(uiText(message)) {
                            session.messages.setConversationArchived(conversation, !archive)
                        }
                    }
                }
                conversationActions = null
            },
            onNotes = {
                conversationActions = null
                noteTargets = it
            },
            onDismiss = { conversationActions = null },
        )
    }
    noteTargets?.let { targets ->
        PrivateContactNoteDialog(session, targets, onDismiss = { noteTargets = null })
    }
}

/**
 * Shared safe app friends and messages screen shows this conversation row view so the user can view its details and use its actions.
 *
 * @param conversation Conversation metadata including participants and ticket status.
 * @param currentUid Current user ID supplied to [ConversationRow].
 * @param viewerRole Viewer role supplied to [ConversationRow].
 * @param modifier Compose modifier applied to the root layout.
 * @param unread Whether to apply unread.
 * @param onOpen Callback invoked when open changes or occurs.
 * @param onActions Callback invoked when actions changes or occurs.
 */
@Composable
private fun ConversationRow(
    conversation: ChatConversation,
    currentUid: String,
    viewerRole: AccountRole,
    modifier: Modifier,
    unread: Boolean,
    onOpen: () -> Unit,
    onActions: () -> Unit,
) {
    val uiText = rememberResourceText()
    val organizationAccount = viewerRole in setOf(AccountRole.STAFF, AccountRole.ADMIN)
    OutlinedCard(modifier.combinedClickable(onClick = onOpen, onLongClick = onActions)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                when {
                    conversation.type == "SUPPORT" -> Icons.Outlined.SupportAgent
                    conversation.type == "GROUP" || conversation.participantIds.size > 2 -> Icons.Outlined.Group
                    else -> Icons.Outlined.PersonOutline
                },
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Column(Modifier.weight(1f)) {
                if (organizationAccount) Text(
                    supportTagLabel(conversation.supportTag),
                    style = MaterialTheme.typography.labelMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                )
                Text(
                    conversation.displayName(
                        currentUid,
                        viewerRole,
                        conversation.anonymousStaffDisplayName(
                            uiText(R.string.support_chat_name),
                            uiText(R.string.support_ticket_consultation),
                            uiText(R.string.support_ticket_support),
                            uiText(R.string.support_ticket_escalation),
                        ),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    when {
                        conversation.lastMessage == "Message unsent" -> uiText(R.string.message_unsent)
                        conversation.lastMessageId.isNotBlank() -> uiText(R.string.secure_message)
                        else -> uiText(R.string.new_conversation)
                    },
                    maxLines = 1,
                    color = Muted,
                )
            }
            if (unread) Badge { Text("1") }
        }
    }
}

/**
 * Formats the support tag label shown by secure messaging.
 *
 * @param tag Tag supplied to [supportTagLabel].
 * @return The localized label for the support ticket category.
 */
@Composable
private fun supportTagLabel(tag: String) = stringResource(
    when (tag) {
        SUPPORT_TAG_PLAN_CONSULT -> R.string.support_filter_plan_consults
        SUPPORT_TAG_NEEDS_ADMIN -> R.string.support_filter_needs_admin
        else -> R.string.support_filter_support
    }
)

// All safe-app roles: shows private notes linked to friends or assigned users.

/**
 * Lists the friends or supported users who may have a private contact note.
 *
 * @receiver The conversation from which to derive the stored or displayed data.
 * @param currentUid Current user ID supplied to [privateNoteTargets].
 * @param role Account role determining workspace permissions.
 * @param friendUids Collection of friend uids values to process.
 * @return List of resulting private note targets items.
 */
internal fun ChatConversation.privateNoteTargets(
    currentUid: String,
    role: AccountRole,
    friendUids: Set<String>,
): List<DirectoryUser> {
    val ids = if (type == "SUPPORT" && role in setOf(
            AccountRole.SAFE_CONTACT,
            AccountRole.STAFF,
            AccountRole.ADMIN,
        ) && ownerUid.isNotBlank()
    ) listOf(ownerUid) else participantIds.filter { it != currentUid }
    val allowedIds = if (role in setOf(AccountRole.STAFF, AccountRole.ADMIN)) ids
    else ids.filter(friendUids::contains)
    return allowedIds.distinct().map { uid ->
        DirectoryUser(uid, participantUsernames[uid].orEmpty().ifBlank { uid })
    }
}
/**
 * Shows archive and private-note actions for the selected conversation.
 *
 * @param conversation Conversation metadata including participants and ticket status.
 * @param archived Whether to apply archived.
 * @param closed Whether to apply closed.
 * @param currentUid Current user ID supplied to [ConversationActionsDialog].
 * @param role Account role determining workspace permissions.
 * @param friendUids Collection of friend uids values to process.
 * @param onArchive Callback invoked when archive changes or occurs.
 * @param onNotes Callback invoked when notes changes or occurs.
 * @param onDismiss Callback invoked when the dialog or sheet is dismissed.
 */
@Composable
internal fun ConversationActionsDialog(
    conversation: ChatConversation,
    archived: Boolean,
    closed: Boolean = false,
    currentUid: String,
    role: AccountRole,
    friendUids: Set<String>,
    onArchive: () -> Unit,
    onNotes: (List<DirectoryUser>) -> Unit,
    onDismiss: () -> Unit,
) {
    val targets = conversation.privateNoteTargets(currentUid, role, friendUids)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                conversation.displayName(
                    currentUid,
                    role,
                    conversation.anonymousStaffDisplayName(
                        stringResource(R.string.support_chat_name),
                        stringResource(R.string.support_ticket_consultation),
                        stringResource(R.string.support_ticket_support),
                        stringResource(R.string.support_ticket_escalation),
                    ),
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (closed) Text(stringResource(R.string.support_chat_closed))
                Button(onClick = onArchive, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(if (archived) R.string.unarchive_chat else R.string.archive_chat))
                }
                if (targets.isNotEmpty()) OutlinedButton(
                    onClick = { onNotes(targets) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.private_note)) }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

/**
 * Shows the private note dialog for a selected contact.
 *
 * @param session Shared session view model owning application state and actions.
 * @param targets Collection of targets values to process.
 * @param onDismiss Callback invoked when the dialog or sheet is dismissed.
 */
@Composable
internal fun PrivateContactNoteDialog(
    session: SessionViewModel,
    targets: List<DirectoryUser>,
    onDismiss: () -> Unit,
) {
    var selected by remember(targets) { mutableStateOf(targets.singleOrNull()) }
    val existingBody = session.messages.privateContactNotes[selected?.uid]?.body.orEmpty()
    var body by remember(selected?.uid) { mutableStateOf(existingBody) }
    val target = selected
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.private_contact_note)) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.private_contact_note_explanation), color = Muted)
                if (target == null) {
                    Text(stringResource(R.string.choose_person), style = MaterialTheme.typography.titleMedium)
                    targets.forEach { person ->
                        OutlinedButton(
                            onClick = { selected = person },
                            modifier = Modifier.fillMaxWidth().testTag("private_note_person_${person.uid}"),
                        ) { Text(person.username) }
                    }
                } else {
                    Text(target.username, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it.take(20_000) },
                        label = { Text(stringResource(R.string.private_note)) },
                        minLines = 3,
                        colors = oliveTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("private_contact_note_text"),
                    )
                }
            }
        },
        confirmButton = {
            if (target != null) Button(
                onClick = { session.messages.savePrivateContactNote(target, body, onDismiss) },
                enabled = body.trim() != existingBody && !session.messages.busy,
                modifier = Modifier.testTag("save_private_contact_note"),
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = if (target != null && targets.size > 1) {
                { selected = null }
            } else onDismiss) {
                Text(stringResource(if (target != null && targets.size > 1) R.string.back else R.string.cancel))
            }
        },
    )
}
