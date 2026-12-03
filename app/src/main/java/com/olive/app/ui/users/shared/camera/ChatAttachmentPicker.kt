// All safe-app roles: lets chat participants choose a photo, video, or document.
package com.olive.app.ui.users.shared.camera

import com.olive.app.ui.shared.OliveIconButton as IconButton
import com.olive.app.ui.shared.OliveOutlinedCard as OutlinedCard
import com.olive.app.ui.shared.SkeletonLayout
import com.olive.app.ui.shared.requestFocusSafely
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.olive.app.R
import com.olive.app.data.account.AccountRole
import com.olive.app.data.account.PrivateEntryKind
import com.olive.app.data.messaging.isDurableChatAttachment
import com.olive.app.ui.users.shared.navigation.*
import com.olive.app.ui.users.user.dashboard.LocalLocationPermissionRequest
import com.olive.app.ui.users.user.documents.BlurredDocumentPreviewSurface
import com.olive.app.ui.users.user.documents.NoteAttachmentPreviewStrip
import com.olive.app.ui.users.user.location.ShareDurationDialog


private enum class AttachmentCategory { Notes, Incidents, Media, SafetyPlan, Location }

/**
 * Shows photo, video, document, and camera choices for a chat attachment.
 *
 * @param session Shared session view model owning application state and actions.
 * @param onDismiss Callback invoked when the dialog or sheet is dismissed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AttachmentPicker(
    session: SessionViewModel,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<AttachmentCategory?>(null) }
    val uid = session.coverAccountId
    val documentState = session.documents.state
    val requestLocationPermission = LocalLocationPermissionRequest.current
    var locationDuration by remember { mutableStateOf(false) }
    val titleFocus = remember { FocusRequester() }
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val sheetTitle = if (selectedCategory == null) stringResource(R.string.share_attachment) else stringResource(
        R.string.select_attachment_category,
        stringResource(
            //TODO: This when branch is unreachable

            // Opens the selected photo, video, document, or camera source.
            when (selectedCategory) {
                AttachmentCategory.Notes -> R.string.private_notes
                AttachmentCategory.Incidents -> R.string.incident_reports
                AttachmentCategory.Media -> R.string.saved_media
                AttachmentCategory.SafetyPlan -> R.string.shared_safety_plan
                AttachmentCategory.Location -> R.string.share_live_location_with
                null -> R.string.share_attachment
            }
        )
    )
    // Move TalkBack focus to the heading when a new attachment section opens.
    LaunchedEffect(selectedCategory) {
        // The sheet takes focus while its opening animation creates the dialog window. Wait until
        // that transition finishes, then move focus to the heading for the newly displayed step.
        while (sheetState.currentValue != SheetValue.Expanded) withFrameNanos { }
        withFrameNanos { }
        titleFocus.requestFocusSafely()
    }
    LaunchedEffect(selectedCategory, uid) {
        if (selectedCategory !in setOf(
                AttachmentCategory.Media,
                AttachmentCategory.Notes,
                AttachmentCategory.Incidents,
            ) || uid == null || session.localMode
        ) return@LaunchedEffect
        session.documents.load(uid, session.coverUsername, false)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetGesturesEnabled = true,
    ) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp).semantics { paneTitle = sheetTitle }) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                if (selectedCategory != null) {
                    IconButton(onClick = { selectedCategory = null }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
                Text(
                    text = sheetTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.focusRequester(titleFocus).focusable()
                        .semantics { heading() }.testTag("attachment_picker_title")
                )
            }
            HorizontalDivider()

            // STEP 1: Show Categories
            if (selectedCategory == null) {
                ListItem(
                    content = { Text(stringResource(R.string.private_notes)) },
                    leadingContent = { Icon(Icons.Outlined.Edit, null) },
                    modifier = Modifier.testTag("attachment_category_notes")
                        .clickable { selectedCategory = AttachmentCategory.Notes }
                )
                ListItem(
                    content = { Text(stringResource(R.string.incident_reports)) },
                    leadingContent = { Icon(Icons.Outlined.Warning, null) },
                    modifier = Modifier.clickable { selectedCategory = AttachmentCategory.Incidents }
                )
                ListItem(
                    content = { Text(stringResource(R.string.saved_media)) },
                    leadingContent = { Icon(Icons.Outlined.PhotoCamera, null) },
                    modifier = Modifier.clickable { selectedCategory = AttachmentCategory.Media }
                )
                if (session.accountRole == AccountRole.USER &&
                    session.messages.activeConversation?.type == "SUPPORT") ListItem(
                    content = { Text(stringResource(R.string.shared_safety_plan)) },
                    supportingContent = { Text(stringResource(R.string.share_safety_plan_support_chat)) },
                    leadingContent = { Icon(Icons.Outlined.HealthAndSafety, null) },
                    modifier = Modifier.clickable { session.messages.shareSafetyPlanInChat(); onDismiss() },
                )
                if (session.accountRole == AccountRole.USER) ListItem(
                    content = { Text(stringResource(R.string.start_sharing_location)) },
                    supportingContent = { Text(stringResource(R.string.location_share_in_chat_help)) },
                    leadingContent = { Icon(Icons.Outlined.LocationOn, null) },
                    modifier = Modifier.clickable { locationDuration = true }
                )
            } else if (selectedCategory == AttachmentCategory.Media) {
                val media = (if (documentState.loading) emptyList() else documentState.files).filter {
                    isDurableChatAttachment(it, uid)
                }
                if (documentState.loading) {
                    com.olive.app.ui.shared.LoadingSkeleton(SkeletonLayout.Documents)
                } else if (documentState.error != null) {
                    Text(
                        stringResource(R.string.documents_load_failed),
                        Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.error,
                    )
                } else if (media.isEmpty()) {
                    Text(
                        stringResource(if (session.localMode) R.string.documents_account_required else R.string.documents_empty),
                        Modifier.padding(16.dp),
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        gridItems(media, key = { it.id }) { document ->
                            LaunchedEffect(document.id, document.objectKey) {
                                session.documents.requestPreview(document)
                            }
                            OutlinedCard(
                                Modifier.fillMaxWidth().testTag("chat_picker_media_${document.id}")
                                    .clickable {
                                        session.messages.shareSafetyDocumentInChat(document)
                                        onDismiss()
                                    },
                            ) {
                                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BlurredDocumentPreviewSurface(
                                        document = document,
                                        preview = session.documents.previewFor(document.id),
                                        loading = session.documents.isPreviewLoading(document.id),
                                        showEvidenceBadge = true,
                                        modifier = Modifier.fillMaxWidth().aspectRatio(1.1f),
                                    )
                                    Text(
                                        text = document.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Opens the selected photo, video, document, or camera source.
                    when (selectedCategory) {
                        AttachmentCategory.Notes -> {
                            val notes = session.privateEntries.filter { it.deletedAt == null && it.kind == PrivateEntryKind.Note }
                            if (notes.isEmpty()) item {
                                Text(stringResource(R.string.no_private_notes_found), Modifier.padding(8.dp))
                            }
                            items(notes, key = { it.id }) { note ->
                                OutlinedCard(
                                    Modifier.fillMaxWidth().clickable {
                                        session.messages.sharePrivateEntryInChat(note)
                                        onDismiss()
                                    },
                                ) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            note.title.ifBlank { stringResource(R.string.untitled_note) },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        if (note.body.isNotBlank()) {
                                            Text(
                                                note.body,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        if (note.attachmentIds.isNotEmpty()) {
                                            NoteAttachmentPreviewStrip(
                                                attachmentIds = note.attachmentIds,
                                                viewerUid = uid,
                                                controller = session.documents,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AttachmentCategory.Incidents -> {
                            val incidents = session.privateEntries.filter { it.deletedAt == null && it.kind == PrivateEntryKind.Incident }
                            if (incidents.isEmpty()) item {
                                Text(stringResource(R.string.no_incident_reports_found), Modifier.padding(8.dp))
                            }
                            items(incidents, key = { it.id }) { incident ->
                                OutlinedCard(
                                    Modifier.fillMaxWidth().clickable {
                                        session.messages.sharePrivateEntryInChat(incident)
                                        onDismiss()
                                    },
                                ) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            incident.title.ifBlank { stringResource(R.string.incident) },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        if (incident.body.isNotBlank()) {
                                            Text(
                                                incident.body,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        if (incident.attachmentIds.isNotEmpty()) {
                                            NoteAttachmentPreviewStrip(
                                                attachmentIds = incident.attachmentIds,
                                                viewerUid = uid,
                                                controller = session.documents,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AttachmentCategory.Media, AttachmentCategory.Location, AttachmentCategory.SafetyPlan, null -> Unit
                    }
                }
            }
        }
    }
    // Show duration choices only when the user is sharing live location.
    if (locationDuration) ShareDurationDialog(onDismiss = { locationDuration = false }) { duration ->
        locationDuration = false
        session.shareLiveLocationInChat(duration, requestLocationPermission)
        onDismiss()
    }
}
