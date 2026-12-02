// Safe contacts: shows the user’s shared safety information to a safe contact.
package com.olive.app.ui.users.safecontact

import com.olive.app.ui.shared.OliveButton as Button
import com.olive.app.ui.shared.OliveCard as Card
import com.olive.app.ui.shared.OliveIconButton as IconButton
import com.olive.app.ui.shared.OliveOutlinedButton as OutlinedButton
import com.olive.app.ui.shared.OliveTextButton as TextButton
import com.olive.app.ui.shared.*
import com.olive.app.ui.users.shared.navigation.*
import com.olive.app.ui.users.shared.camera.CameraScreen
import com.olive.app.ui.users.shared.messaging.MessagesScreen
import com.olive.app.ui.users.shared.safetyplan.SafeContactSafetyPlansScreen
import com.olive.app.ui.users.shared.walkthrough.SafeWalkthroughScreen
import com.olive.app.ui.users.user.account.SettingsEditor
import com.olive.app.ui.users.user.documents.SafetyDocumentsScreen
import com.olive.app.ui.users.user.documents.SafetyDocumentViewer
import com.olive.app.ui.users.user.documents.SharedEntryAttachmentsSection
import com.olive.app.ui.users.user.location.LocationMapScreen
import com.olive.app.ui.users.user.notes.PrivateNotes
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.olive.app.data.account.UserProfile
import com.olive.app.R
import com.olive.app.ui.shared.LocalizedIcon as Icon
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.ui.graphics.vector.ImageVector
import com.olive.app.data.account.PrivateEntryKind
import com.olive.app.data.safety.SafetyDocument
import java.io.File


/**
 * Safe-contact accounts use a connection-focused dashboard and can open only records explicitly shared with them.
 *
 * @param session Shared session view model owning application state and actions.
 * @param exit Action or callback executed for exit.
 * @param guideTopicId The optional walkthrough topic selected for this screen.
 */
@Composable
internal fun SafeContactArea(session: SessionViewModel, exit: () -> Unit, guideTopicId: String? = null) {
    val profile = session.profile ?: return
    LaunchedEffect(session.coverAccountId, session.coverUsername, session.localMode) {
        session.messages.ensureMessagingObservation()
        if (!session.localMode) {
            session.ensureSharedEntriesObservation()
            session.coverAccountId?.let { uid ->
                session.documents.load(uid, session.coverUsername, false)
            }
        }
    }
    AnimatedContent(
        session.page, label = "safe contact page",
        transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) }) { page ->
        // Opens the selected trusted-contact dashboard section.
        when (page) {
            SafePage.Home -> SafeContactHome(session)
            SafePage.Messages -> MessagesScreen(session, exit)
            SafePage.Notes -> PrivateNotes(session)
            SafePage.Profile -> SafeContactProfile(session, profile)
            SafePage.Settings -> SettingsEditor(session, profile)
            SafePage.Location -> LocationMapScreen(session)
            SafePage.SafetyPlan -> SafeContactSafetyPlansScreen(session)
            SafePage.Documents -> SafetyDocumentsScreen(session)
            SafePage.Camera -> CameraScreen(session)
            SafePage.Walkthrough -> SafeWalkthroughScreen(session, guideTopicId)
            else -> SafeContactHome(session)
        }
    }
    if (session.viewedSharedEntry != null) SharedEntryViewer(session)
}

/**
 * Shows the trusted contact's assigned user, alerts, and Safe App shortcuts.
 *
 * @param session Shared session view model owning application state and actions.
 */
@Composable
private fun SafeContactHome(session: SessionViewModel) {
    val uiText = rememberResourceText()
    FormColumn {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.olive_branch),
                    fontFamily = FontFamily.Serif,
                    fontSize = 30.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                )
                Text(
                    stringResource(R.string.safe_contact),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() })
                Text(stringResource(R.string.safe_contact_home_help), color = Muted)
            }
            Row {
                SafeAppUpdateReminder()
                IconButton(
                    onClick = { session.navigation.openSafePage(SafePage.Camera) }, enabled = !session.localMode,
                    modifier = Modifier.testTag("safe_contact_camera")
                ) {
                    Icon(Icons.Outlined.PhotoCamera, stringResource(R.string.camera_title))
                }
                IconButton(
                    onClick = { session.navigation.openSafePage(SafePage.Settings) },
                    modifier = Modifier.testTag("safe_contact_settings")
                ) {
                    Icon(Icons.Outlined.Settings, uiText(R.string.account_settings))
                }
            }
        }
        SafeAppUpdateError()
        ModeNotice(session)
        Button(
            onClick = { session.navigation.openSafePage(SafePage.Profile) },
            modifier = Modifier.fillMaxWidth().testTag("safe_contact_profile")
        ) {
            Icon(Icons.Outlined.PersonOutline, null)
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.my_profile)
            )
        }
        OutlinedButton(
            onClick = { session.navigation.openSafePage(SafePage.Location) },
            modifier = Modifier.fillMaxWidth().testTag("safe_contact_location")
        ) {
            Icon(
                Icons.Outlined.LocationOn,
                null
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.location_map))
        }
        Text(
            stringResource(R.string.private_features), style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() })
        SafeContactActionCard(
            stringResource(R.string.notes_incidents),
            stringResource(R.string.safe_contact_notes_help),
            Icons.Outlined.Description,
            "safe_contact_notes",
            session.sharedPrivateEntries.size,
            { session.navigation.openSafePage(SafePage.Notes) })
        SafeContactActionCard(
            stringResource(R.string.messages),
            stringResource(R.string.safe_contact_messages_help),
            Icons.Outlined.ChatBubbleOutline,
            "safe_contact_messages",
            session.messages.pendingActionCount,
            { session.navigation.openSafePage(SafePage.Messages) })
        SafeContactActionCard(
            stringResource(R.string.support_safety_plan),
            stringResource(R.string.safe_contact_safety_plan_help),
            Icons.Outlined.HealthAndSafety,
            "safe_contact_safety_plan",
            0,
            { session.navigation.openSafePage(SafePage.SafetyPlan) })
        SafeContactActionCard(
            stringResource(R.string.support_documents),
            stringResource(R.string.safe_contact_documents_help),
            Icons.Outlined.FolderOpen,
            "safe_contact_documents",
            session.documents.state.files.count { it.ownerUid != session.coverAccountId },
            { session.navigation.openSafePage(SafePage.Documents) })
        SafeContactActionCard(
            stringResource(R.string.support_walkthrough),
            stringResource(R.string.walkthrough_subtitle),
            Icons.Outlined.Description,
            "safe_contact_walkthrough",
            0,
            { session.navigation.openSafePage(SafePage.Walkthrough) })
        if (session.pendingSync) Surface(
            Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(
                Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Outlined.CloudUpload, null)
                Text(
                    stringResource(R.string.safe_contact_changes_waiting),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(
                    onClick = session::sync,
                    enabled = !session.busy
                ) { Text(stringResource(R.string.sync_changes)) }
            }
        }
        Status(session)
        OutlinedButton(
            onClick = session::signOut,
            enabled = !session.busy,
            modifier = Modifier.fillMaxWidth().testTag("sign_out"),
        ) { Text(stringResource(R.string.sign_out_on_this_device)) }
    }
}

/**
 * Shows the trusted contact's own profile and account actions.
 *
 * @param session Shared session view model owning application state and actions.
 * @param profile Account profile details.
 */
@Composable
private fun SafeContactProfile(session: SessionViewModel, profile: UserProfile) {
    val uiText = rememberResourceText()
    FormColumn {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = session.navigation::back,
                modifier = Modifier.testTag("safe_contact_profile_back")
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, uiText(R.string.ui_previous_safe_page))
            }
            Text(
                stringResource(R.string.my_profile),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() })
        }
        Text(stringResource(R.string.safe_contact_profile_intro), color = Muted)
        SafeContactIdentityCard(profile) { session.navigation.openSafePage(SafePage.Settings) }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SafeContactProfileRow(
                    uiText(R.string.username),
                    profile.username,
                    Icons.Outlined.AlternateEmail
                )
                HorizontalDivider()
                SafeContactProfileRow(
                    uiText(R.string.date_of_birth),
                    profile.dob,
                    Icons.Outlined.Cake
                )
                HorizontalDivider()
                SafeContactProfileRow(
                    uiText(R.string.region_city_state),
                    profile.region,
                    Icons.Outlined.LocationOn
                )
            }
        }
        Button(
            onClick = { session.navigation.openSafePage(SafePage.Settings) },
            modifier = Modifier.fillMaxWidth().testTag("safe_contact_edit_profile")
        ) {
            Icon(
                Icons.Outlined.Edit,
                null
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.safe_contact_edit_profile))
        }
    }
}

/**
 * Safe contact dashboard shows this shared entry viewer view so the user can view its details and use its actions.
 *
 * @param session Shared session view model owning application state and actions.
 */
@Composable
internal fun SharedEntryViewer(session: SessionViewModel) {
    val entry = session.viewedSharedEntry ?: return
    val quickExit = LocalQuickExit.current
    val uid = session.coverAccountId
    var openedAttachment by remember(entry.id) { mutableStateOf<Pair<SafetyDocument, File>?>(null) }

    LaunchedEffect(uid, entry.id) {
        if (uid != null && !session.localMode && entry.attachmentIds.isNotEmpty()) {
            session.documents.load(uid, session.coverUsername, false)
        }
    }

    // Immediately clear the opened viewer or entry state when using system back
    BackHandler {
        val current = openedAttachment
        if (current != null) {
            current.second.delete()
            openedAttachment = null
        } else {
            session.messages.closeSharedPrivateEntry()
        }
    }

    Dialog(
        onDismissRequest = {
            openedAttachment?.second?.delete()
            openedAttachment = null
            session.messages.closeSharedPrivateEntry()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false) // Allows full-screen
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(Modifier.fillMaxSize()) {
                val activeAttachment = openedAttachment
                if (activeAttachment != null) {
                    SafetyDocumentViewer(activeAttachment.first, activeAttachment.second) {
                        activeAttachment.second.delete()
                        openedAttachment = null
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header Toolbar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.secure_shared_entry),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(start = 12.dp).semantics { heading() },
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { session.messages.closeSharedPrivateEntry() }) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.close_shared_entry)
                                    )
                                }
                            }
                        }

                        HorizontalDivider()

                        // Decrypted Content Payload
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = if (quickExit != null) 92.dp else 24.dp)
                        ) {
                            if (entry.kind == PrivateEntryKind.Incident) {
                                SharedIncidentField(stringResource(R.string.title), entry.title)
                                SharedIncidentField(stringResource(R.string.incident_date), entry.incidentDate)
                                SharedIncidentField(stringResource(R.string.incident_time), entry.incidentTime)
                                SharedIncidentField(stringResource(R.string.incident_location), entry.incidentLocation)
                                SharedIncidentField(stringResource(R.string.incident_body), entry.body, minLines = 5)
                            } else {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = entry.body,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                                )
                            }
                            if (entry.attachmentIds.isNotEmpty()) {
                                SharedEntryAttachmentsSection(
                                    attachmentIds = entry.attachmentIds,
                                    viewerUid = uid,
                                    controller = session.documents,
                                    onOpenMedia = { document, file -> openedAttachment = document to file },
                                )
                            }
                        }
                    }
                }
                if (quickExit != null) FloatingQuickExit(quickExit, Modifier.align(Alignment.BottomEnd).padding(12.dp))
            }
        }
    }
}

/**
 * Shows one decrypted incident value as a familiar read-only form field inside chat.
 *
 * @param label Accessible label or display caption.
 * @param value Input value to store, parse, or format.
 * @param minLines Minimum lines supplied to [SharedIncidentField].
 */
@Composable
private fun SharedIncidentField(label: String, value: String, minLines: Int = 1) {
    OutlinedTextField(
        value = value.ifBlank { stringResource(R.string.not_provided) },
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        minLines = minLines,
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
    )
}

// Safe contacts: shows shared user details on safe-contact cards.


/**
 * Shows the trusted contact's profile summary on their dashboard.
 *
 * @param profile Account profile details.
 * @param onClick Callback invoked when the control is activated.
 */
@Composable
internal fun SafeContactIdentityCard(profile: UserProfile, onClick: () -> Unit) {
    OliveActionSurface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("safe_contact_identity"),
        shape = MaterialTheme.shapes.extraLarge,
        color = CardSoftMint,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                    Text(
                        profile.fullName.trim().firstOrNull()?.uppercase() ?: "?",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    profile.fullName.ifBlank { profile.username },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "@${profile.username}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted
                )
                Text(
                    stringResource(R.string.safe_contact),
                    style = MaterialTheme.typography.labelLarge,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                )
            }
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                stringResource(R.string.my_profile)
            )
        }
    }
}

/**
 * Safe contact dashboard cards shows this safe contact action card view so the user can view its details and use its actions.
 *
 * @param label Accessible label or display caption.
 * @param description Description supplied to [SafeContactActionCard].
 * @param icon Icon supplied to [SafeContactActionCard].
 * @param tag Tag supplied to [SafeContactActionCard].
 * @param badgeCount Badge count supplied to [SafeContactActionCard].
 * @param onClick Callback invoked when the control is activated.
 * @param modifier Compose modifier applied to the root layout.
 */
@Composable
internal fun SafeContactActionCard(
    label: String, description: String, icon: ImageVector, tag: String, badgeCount: Int,
    onClick: () -> Unit, modifier: Modifier = Modifier
) {
    OliveActionSurface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 104.dp).testTag(tag),
        shape = MaterialTheme.shapes.extraLarge,
        color = CardTintEnabled,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Row(
            Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BadgedBox(badge = { if (badgeCount > 0) Badge { Text(if (badgeCount > 99) "99+" else badgeCount.toString()) } }) {
                Surface(shape = CircleShape, color = IconBadgeEnabled, contentColor = MaterialTheme.colorScheme.primary) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            icon,
                            null,
                            Modifier.size(25.dp)
                        )
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    maxLines = 2
                )
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
        }
    }
}

/**
 * Safe contact dashboard cards shows this safe contact profile row view so the user can view its details and use its actions.
 *
 * @param label Accessible label or display caption.
 * @param value Input value to store, parse, or format.
 * @param icon Icon supplied to [SafeContactProfileRow].
 */
@Composable
internal fun SafeContactProfileRow(label: String, value: String, icon: ImageVector) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = Muted)
            Text(
                value.ifBlank { stringResource(R.string.not_provided) },
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
