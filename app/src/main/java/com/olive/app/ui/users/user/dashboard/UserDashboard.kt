// Safe-app users: shows the user’s main safe-app actions.
package com.olive.app.ui.users.user.dashboard

import com.olive.app.ui.shared.OliveFloatingActionButton as FloatingActionButton
import com.olive.app.ui.shared.OliveButton as Button
import com.olive.app.ui.shared.OliveFilledTonalIconButton as FilledTonalIconButton
import com.olive.app.ui.shared.OliveIconButton as IconButton
import com.olive.app.ui.shared.OliveOutlinedButton as OutlinedButton
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.olive.app.R
import com.olive.app.data.account.AccountIdentity
import com.olive.app.data.account.AccountRole
import com.olive.app.data.account.UserProfile
import com.olive.app.data.location.DeviceLocation
import com.olive.app.ui.shared.*
import com.olive.app.ui.shared.LocalizedIcon as Icon
import com.olive.app.ui.users.safecontact.SharedEntryViewer
import com.olive.app.ui.users.shared.camera.CameraScreen
import com.olive.app.ui.users.shared.messaging.MessagesScreen
import com.olive.app.ui.users.shared.navigation.*
import com.olive.app.ui.users.shared.safetyplan.*
import com.olive.app.ui.users.shared.walkthrough.SafeWalkthroughScreen
import com.olive.app.ui.users.user.account.*
import com.olive.app.ui.users.user.documents.EmergencyReportLocation
import com.olive.app.ui.users.user.documents.SafetyDocumentsScreen
import com.olive.app.ui.users.user.location.LocationMapScreen
import com.olive.app.ui.users.user.notes.PrivateNotes
import kotlinx.coroutines.launch

/**
 * Route account-owner pages to focused screen files; Safe Contacts use their separate workspace. SafeHomeScreen owns the feature tiles; individual screens own their layout and accessibility semantics.
 *
 * @param session Shared session view model owning application state and actions.
 * @param exit Action or callback executed for exit.
 * @param guideTopicId The optional walkthrough topic selected for this screen.
 */
@Composable
internal fun SafeArea(session: SessionViewModel, exit: () -> Unit, guideTopicId: String? = null) {
    val profile = session.profile ?: return
    val uid = session.coverAccountId ?: return
    val context = LocalContext.current
    LaunchedEffect(uid) {
        val username = session.coverUsername
        val localMode = session.localMode
        session.messages.ensureMessagingObservation()
        launch { session.documents.load(uid, username, localMode) }
        launch { session.runtime.history.refreshHistory(uid) }
        val defaults = safetyDefaults(context, !profile.affectedNames.isNullOrBlank(), profile.safetyIntake)
        launch { session.safetyPlans.open(uid, profile.fullName.ifBlank { profile.username }, defaults, "safe_area_warmup") }
        launch(kotlinx.coroutines.Dispatchers.IO) { runCatching { com.olive.app.data.safety.HotlineDirectory.readBundled(context) } }
        launch { runCatching { android.webkit.WebView(context).destroy() } }
    }
    AnimatedContent(
        targetState = session.page, label = "safe page",
        transitionSpec = {
            (fadeIn(tween(180)) + slideInHorizontally(tween(180)) { it / 12 })
                .togetherWith(fadeOut(tween(120)) + slideOutHorizontally(tween(120)) { -it / 16 })
        }) { targetPage ->
        // Opens the selected user Safe App feature.
        when (targetPage) {
            SafePage.Home -> SafeHomeScreen(session, profile)
            SafePage.Profile -> SafeProfileScreen(session, profile)
            SafePage.Notes -> PrivateNotes(session)
            SafePage.Messages -> MessagesScreen(session, exit)
            SafePage.Settings -> SettingsEditor(session, profile)
            SafePage.Contacts -> ContactEditor(session, profile)
            SafePage.Activity -> ActivityHistory(session)
            SafePage.Hotlines -> SafeResourcesScreen(session, profile)
            SafePage.SafetyPlan -> SafetyPlanScreen(session)
            SafePage.StaffHelp -> StaffHelpScreen(session)
            SafePage.Documents -> SafetyDocumentsScreen(session)
            SafePage.Camera -> CameraScreen(session)
            SafePage.Location -> LocationMapScreen(session)
            SafePage.Walkthrough -> SafeWalkthroughScreen(session, guideTopicId)
        }
    }
    if (session.viewedSharedEntry != null) SharedEntryViewer(session)
}

/**
 * Requests a staff assignment, keeps the user informed, then opens the assigned support chat.
 *
 * @param session Shared session view model owning application state and actions.
 */
@Composable
private fun StaffHelpScreen(session: SessionViewModel) {
    val controller = session.staffSupport
    LaunchedEffect(session.coverAccountId) {
        session.messages.ensureMessagingObservation()
        controller.requestHelp()
    }
    // Watch the support request until staff are assigned or the user cancels.
    LaunchedEffect(controller.conversationId, session.messages.conversations) {
        val chat = session.messages.conversations.firstOrNull {
            it.id == controller.conversationId
        } ?: session.messages.findRequestedConversation(controller.conversationId) ?: return@LaunchedEffect
        if (chat.staffUid.isBlank() || chat.closedAt > 0L) return@LaunchedEffect
        session.navigation.back()
        session.navigation.openSafePage(SafePage.Messages)
        session.messages.openConversation(chat)
    }
    FormColumn {
        IconButton(onClick = session.navigation::back, modifier = Modifier.testTag("staff_help_back")) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.ui_previous_safe_page))
        }
        Heading(
            stringResource(R.string.support_staff_help),
            stringResource(R.string.support_staff_search_help)
        )
        if (controller.staffUid.isBlank()) {
            LoadingSkeleton(SkeletonLayout.SupportAssignment, Modifier.fillMaxWidth().padding(16.dp))
        }
        Text(
            if (controller.staffUid.isBlank()) stringResource(R.string.support_looking_for_staff)
            else stringResource(R.string.support_staff_ready),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        controller.error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        // Show the matching status after the user requests staff help.
        if (controller.requested) {
            OutlinedButton(
                onClick = {
                    controller.cancelRequest()
                    session.navigation.back()
                },
                enabled = controller.saving == 0,
                modifier = Modifier.fillMaxWidth().testTag("cancel_staff_help")
            ) { Text(stringResource(R.string.support_cancel_staff_request)) }
        }
    }
}

/**
 * The overlay owns both corners so an expanded menu never blocks the real Quick exit control.
 *
 * @param session Shared session view model owning application state and actions.
 * @param exit Action or callback executed for exit.
 * @param showExit Whether to show exit.
 * @param showSupport Whether to show support.
 * @param expanded Whether the expandable section is currently open.
 * @param onExpanded Callback invoked when expanded changes or occurs.
 */
@Composable
internal fun SafeSupportControls(
    session: SessionViewModel, exit: () -> Unit, showExit: Boolean,
    showSupport: Boolean, expanded: Boolean, onExpanded: (Boolean) -> Unit
) {
    if (!showExit && !showSupport) return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var emergencyExportBusy by remember { mutableStateOf(false) }
    val emergencySavedMessage = stringResource(R.string.emergency_report_saved)
    val emergencyFailureMessage = stringResource(R.string.emergency_report_failed)
    val emergencyVerificationFailureMessage = stringResource(R.string.emergency_report_device_verification_failed)

    /**
     * The emergency action adds the completed report to the user's encrypted Documents list.
     */
    fun createEmergencyReport() {
        if (emergencyExportBusy) return
        val profile = session.profile ?: return
        val ownerUid = session.coverAccountId ?: return
        emergencyExportBusy = true
        scope.launch {
            if (!session.localMode) {
                runCatching {
                    com.olive.app.location.AdminLocationService.start(context, ownerUid, profile.fullName)
                }
            }
            session.documents.createEmergencyReport(
                identity = AccountIdentity(ownerUid, session.coverUsername),
                profile = profile,
                entries = session.privateEntries,
                location = {
                    DeviceLocation.currentCoordinates(context)?.let {
                        EmergencyReportLocation(it.latitude, it.longitude, it.accuracy, it.timestamp)
                    }
                },
            ) { result ->
                emergencyExportBusy = false
                result.onSuccess {
                    Toast.makeText(
                        context,
                        emergencySavedMessage,
                        Toast.LENGTH_LONG,
                    ).show()
                }.onFailure { error ->
                    Toast.makeText(
                        context,
                        if (error is com.olive.app.data.media.MediaDeviceVerificationException)
                            emergencyVerificationFailureMessage else emergencyFailureMessage,
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    val requestLocationPermission = LocalLocationPermissionRequest.current
    /**
     * Starts emergency report.
     */
    fun beginEmergencyReport() {
        scope.launch {
            requestLocationPermission()
            if (session.screen == SessionScreen.Safe) createEmergencyReport()
        }
    }
    val firstActionFocus = remember { FocusRequester() }
    // Keep support-menu focus and expanded state in sync for TalkBack when opened outside the Walkthrough.
    LaunchedEffect(expanded, session.runtime.state.walkthroughTourStepId) {
        if (expanded && session.runtime.state.walkthroughTourStepId == null) {
            withFrameNanos { }
            firstActionFocus.requestFocusSafely()
        }
    }
    BackHandler(enabled = expanded) { onExpanded(false) }
    val menuTitle = stringResource(R.string.support_menu)
    val iconRotation by animateFloatAsState(
        if (expanded) 45f else 0f,
        animationSpec = tween(240, easing = FastOutSlowInEasing), label = "support button rotation"
    )
    BoxWithConstraints(
        Modifier.fillMaxSize().testTag("safe_support_controls")
            .accessibilityTraversal(AccessibilityTraversalOrder.PersistentActions)
            .accessibilityTraversalGroup()
            .then(if (expanded) Modifier.semantics { paneTitle = menuTitle } else Modifier)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140))
        ) {
            val scrimAlpha = if (LocalOliveDark.current) .68f else .28f
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = scrimAlpha))
                    .clickable(enabled = expanded) { onExpanded(false) }.clearAndSetSemantics {})
        }
        // Grow from the trigger, then reveal the nearest option first. Compose respects the system animation scale.
        AnimatedVisibility(
            visible = expanded,
            modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding()
                .padding(start = 12.dp, end = 12.dp, bottom = 92.dp)
                .widthIn(max = 360.dp).heightIn(max = (maxHeight - 116.dp).coerceAtLeast(0.dp))
                .walkthroughTarget("support_action_list")
                .testTag("support_action_list")
                .accessibilityTraversal(AccessibilityTraversalOrder.OverlayContent),
            enter = fadeIn(tween(160)) + scaleIn(
                tween(260, easing = FastOutSlowInEasing), initialScale = .92f,
                transformOrigin = TransformOrigin(0f, 1f)
            ),
            exit = fadeOut(tween(120)) + scaleOut(
                tween(140),
                targetScale = .96f,
                transformOrigin = TransformOrigin(0f, 1f)
            )
        ) {
            // Closing options immediately leave the accessibility tree even while their visual exit finishes.
            Column(
                Modifier.then(if (expanded) Modifier else Modifier.clearAndSetSemantics {})
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SupportAction(
                    R.string.location_map,
                    Icons.Outlined.LocationOn,
                    "support_location",
                    true,
                    150,
                    Modifier.focusRequester(firstActionFocus)
                ) {
                    if (expanded) {
                        onExpanded(false)
                        session.navigation.openSafePage(SafePage.Location)
                    }
                }
                SupportAction(
                    R.string.support_walkthrough,
                    Icons.AutoMirrored.Outlined.MenuBook,
                    "support_walkthrough",
                    true,
                    120
                ) {
                    if (expanded) {
                        onExpanded(false)
                        session.navigation.openSafePage(SafePage.Walkthrough)
                    }
                }
                SupportAction(
                    R.string.support_staff_help,
                    Icons.Outlined.SupportAgent,
                    "support_staff_help",
                    true,
                    90
                ) {
                    if (expanded) {
                        onExpanded(false)
                        session.navigation.openSafePage(SafePage.StaffHelp)
                    }
                }
                SupportAction(
                    if (emergencyExportBusy) R.string.emergency_report_creating else R.string.support_emergency,
                    Icons.Outlined.WarningAmber,
                    "support_emergency",
                    true,
                    60,
                    emergency = true,
                ) {
                    if (expanded && !emergencyExportBusy) {
                        onExpanded(false)
                        beginEmergencyReport()
                    }
                }
                SupportAction(
                    R.string.support_hotlines,
                    Icons.Outlined.PhoneInTalk,
                    "support_hotlines",
                    true,
                    30
                ) {
                    if (expanded) {
                        onExpanded(false)
                        session.navigation.openSafePage(SafePage.Hotlines)
                    }
                }
                SupportAction(
                    R.string.safe_contacts,
                    Icons.Outlined.Contacts,
                    "support_contacts",
                    true,
                    0
                ) {
                    if (expanded) {
                        onExpanded(false)
                        session.navigation.openSafePage(SafePage.Contacts)
                    }
                }
            }
        }
        Box(
            Modifier.fillMaxSize().testTag("support_persistent_actions")
                .accessibilityTraversal(AccessibilityTraversalOrder.PersistentActions)
        ) {
            if (showSupport) {
                val label = stringResource(if (expanded) R.string.support_close_menu else R.string.support_open_menu)
                val state = stringResource(if (expanded) R.string.support_expanded else R.string.support_collapsed)
                val shape = MaterialTheme.shapes.large
                val dark = LocalOliveDark.current
                FloatingActionButton(
                    onClick = { onExpanded(!expanded) },
                    shape = shape,
                    containerColor = if (dark) Color(0xFF2B4224) else OliveGreen,
                    contentColor = Paper,
                    modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(12.dp)
                        .border(1.dp, if (dark) MaterialTheme.colorScheme.outline else SageGreen, shape)
                        .testTag("support_menu_toggle").semantics {
                            contentDescription = label
                            stateDescription = state
                        },
                ) { Icon(Icons.Outlined.Add, null, Modifier.rotate(iconRotation)) }
            }
            if (showExit || expanded) {
                val topExit = session.screen != SessionScreen.Safe
                FloatingQuickExit(
                    onClick = {
                        onExpanded(false)
                        exit()
                    },
                    modifier = if (topExit) Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp)
                    else Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(12.dp),
                    compact = topExit,
                )
            }
        }
    }
}

/**
 * Draws one support-menu button and delays its entrance so the list opens smoothly.
 *
 * @receiver The visibility animation scope that owns this action.
 * @param labelId String resource ID for the accessible display label.
 * @param icon Icon supplied to [SupportAction].
 * @param tag Tag supplied to [SupportAction].
 * @param enabled Whether this feature or control is currently enabled.
 * @param delayMillis Delay duration before running or animating, in milliseconds.
 * @param modifier Compose modifier applied to the root layout.
 * @param emergency Whether to apply high-emphasis emergency alert styling.
 * @param onClick Callback invoked when the control is activated.
 */
@Composable
private fun AnimatedVisibilityScope.SupportAction(
    labelId: Int, icon: ImageVector, tag: String, enabled: Boolean,
    delayMillis: Int, modifier: Modifier = Modifier, emergency: Boolean = false, onClick: () -> Unit
) {
    val label = stringResource(labelId)
    val title = if (enabled) label else stringResource(R.string.support_coming_soon, label)
    val dark = LocalOliveDark.current
    val colors = MaterialTheme.colorScheme
    val container = when {
        emergency -> colors.errorContainer
        dark -> Color(0xFF242D23)
        else -> Paper
    }
    val content = if (emergency) colors.onErrorContainer else colors.onSurface
    val iconContainer = when {
        emergency && dark -> Color(0xFF642925)
        emergency -> Color(0xFFFAD3CE)
        dark -> Color(0xFF313E2E)
        else -> OliveLight.PaleOlive
    }
    val iconTint = if (emergency) colors.onErrorContainer else colors.primary
    val borderColor = when {
        emergency -> colors.error
        dark -> colors.outline
        else -> colors.outlineVariant
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp).walkthroughTarget(tag).testTag(tag)
            .animateEnterExit(
                enter = fadeIn(tween(160, delayMillis)) + slideInVertically(
                    tween(
                        220,
                        delayMillis,
                        FastOutSlowInEasing
                    )
                ) { it / 3 },
                exit = fadeOut(tween(90))
            ),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, borderColor),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = colors.surfaceVariant,
            disabledContentColor = colors.onSurfaceVariant,
        )
    ) {
        Surface(
            shape = CircleShape,
            color = iconContainer,
            contentColor = iconTint,
        ) {
            Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            title,
            Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * The safe home screen owns feature discovery and pending activity.
 *
 * @param session Shared session view model owning application state and actions.
 * @param profile Account profile details.
 */
@Composable
private fun SafeHomeScreen(session: SessionViewModel, profile: UserProfile) {
    OlivePrivateDesign {
        val uiText = rememberResourceText()
        val scroll = rememberScrollState()
        var headingHeight by remember { mutableIntStateOf(Int.MAX_VALUE) }
        val compact by remember { derivedStateOf { scroll.value >= headingHeight } }
        val title = uiText(
            if (profile.role == AccountRole.SAFE_CONTACT) R.string.safe_contact_space else R.string.your_safe_space
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SafeHomeBar(session, title, compact)
                Box(
                    Modifier.weight(1f).widthIn(max = 640.dp).fillMaxWidth()
                ) {
                    Column(
                        Modifier.fillMaxSize().testTag("safe_home_content").oliveScrollbar(scroll).verticalScroll(scroll)
                            .padding(horizontal = OlivePrivateLayout.ScreenPadding)
                            .padding(top = 4.dp, bottom = OlivePrivateLayout.FloatingActionClearance),
                        verticalArrangement = Arrangement.spacedBy(OlivePrivateLayout.SectionSpacing)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().onSizeChanged { headingHeight = it.height },
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                title,
                                style = MaterialTheme.typography.displaySmall,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                if (profile.role == AccountRole.SAFE_CONTACT)
                                    uiText(R.string.ui_use_quick_exit_from_any_page_to_lock_olive_branch)
                                else uiText(R.string.use_quick_exit_from_any_page_to_lock_this_area_and_return_to_your_cover_app),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        ModeNotice(session)
                        if (profile.role == AccountRole.USER && session.screen == SessionScreen.Safe &&
                            session.page == SafePage.Home
                        ) {
                            session.coverAccountId?.let { EmergencyReadinessCard(it, session.localMode) }
                        }
                        SafeHomeShortcuts(session)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                stringResource(R.string.private_features),
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.semantics { heading() }
                            )
                            SafeFeatureGrid(session)
                        }
                        val dark = LocalOliveDark.current
                        val colors = MaterialTheme.colorScheme
                        val secondaryColors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (dark) colors.surfaceContainer else Color.Transparent,
                            contentColor = colors.onSurface,
                        )
                        val secondaryBorder = BorderStroke(1.dp, colors.outline)
                        if (session.pendingSync) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.profile_changes_are_saved_on_this_device_and_awaiting_cloud_sync))
                                OutlinedButton(
                                    onClick = session::sync,
                                    enabled = !session.busy,
                                    colors = secondaryColors,
                                    border = secondaryBorder,
                                ) {
                                    Text(stringResource(R.string.sync_changes))
                                }
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                if (profile.role == AccountRole.SAFE_CONTACT)
                                    uiText(R.string.ui_leaving_the_app_locks_olive_branch)
                                else uiText(R.string.leaving_the_app_locks_this_area_a_cover_app_does_not_make_olive_branch_impossible_to_discover),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                            Status(session)
                            OutlinedButton(
                                onClick = session::signOut,
                                enabled = !session.busy,
                                colors = secondaryColors,
                                border = secondaryBorder,
                                modifier = Modifier.testTag("sign_out")
                                    .fillMaxWidth()
                            ) { Text(stringResource(R.string.sign_out_on_this_device)) }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renders the safe home bar composable.
 *
 * @param session Shared session view model owning application state and actions.
 * @param title Primary display title text.
 * @param compact Whether the layout should render in compact phone sizing.
 */
@Composable
private fun SafeHomeBar(session: SessionViewModel, title: String, compact: Boolean) {
    val color by animateColorAsState(
        if (compact) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.background,
        label = "Safe Home bar color"
    )
    Surface(color = color, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = OlivePrivateLayout.ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) {
                    if (compact) Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.clearAndSetSemantics {}
                    ) else Text(
                        stringResource(R.string.olive_branch),
                        fontFamily = FontFamily.Serif,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Row(
                    modifier = Modifier.walkthroughTarget("home_camera_settings"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SafeAppUpdateReminder(tonal = true)
                    FilledTonalIconButton(
                        onClick = { session.navigation.openSafePage(SafePage.Camera) },
                        enabled = !session.localMode,
                        modifier = Modifier.size(OlivePrivateLayout.HeaderActionSize).testTag("safe_camera")
                    ) { Icon(Icons.Outlined.PhotoCamera, stringResource(R.string.camera_title)) }
                    FilledTonalIconButton(
                        onClick = { session.navigation.openSafePage(SafePage.Settings) },
                        modifier = Modifier.size(OlivePrivateLayout.HeaderActionSize).testTag("safe_settings")
                    ) { Icon(Icons.Outlined.Settings, stringResource(R.string.settings)) }
                }
            }
            SafeAppUpdateError()
        }
    }
}

private enum class SafeHomeFeature(val page: SafePage, val label: Int, val icon: ImageVector, val tag: String) {
    Notes(SafePage.Notes, R.string.notes_incidents, Icons.Outlined.Description, "safe_notes"),
    Messages(SafePage.Messages, R.string.messages, Icons.Outlined.ChatBubbleOutline, "safe_messages"),
    SafetyPlan(SafePage.SafetyPlan, R.string.support_safety_plan, Icons.Outlined.HealthAndSafety, "safe_safety_plan"),
    Documents(SafePage.Documents, R.string.support_documents, Icons.Outlined.FolderOpen, "safe_documents")
}

/**
 * Arranges the private feature cards in a layout that adapts to the current font scale.
 *
 * @param session Shared session view model owning application state and actions.
 */
@Composable
private fun SafeFeatureGrid(session: SessionViewModel) {
    val uiText = rememberResourceText()
    val fontScale = LocalDensity.current.fontScale
    val cardGap = 12.dp
    BoxWithConstraints(Modifier.fillMaxWidth().walkthroughTarget("home_feature_grid")) {
        val columns = if (maxWidth >= 300.dp && fontScale < 1.4f) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(cardGap)) {
            SafeHomeFeature.entries.chunked(columns).forEach { features ->
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(cardGap)
                ) {
                    features.forEach { feature ->
                        SafeFeatureCard(
                            label = uiText(feature.label),
                            feature = feature,
                            pendingMessages = session.messages.pendingActionCount,
                            enabled = session.accountRole == AccountRole.USER ||
                                feature == SafeHomeFeature.Notes || feature == SafeHomeFeature.Messages,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { session.navigation.openSafePage(feature.page) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Renders the safe feature card composable.
 *
 * @param label Accessible label or display caption.
 * @param feature Feature supplied to [SafeFeatureCard].
 * @param pendingMessages Pending messages supplied to [SafeFeatureCard].
 * @param enabled Whether this feature or control is currently enabled.
 * @param modifier Compose modifier applied to the root layout.
 * @param onClick Callback invoked when the control is activated.
 */
@Composable
private fun SafeFeatureCard(
    label: String,
    feature: SafeHomeFeature,
    pendingMessages: Int,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val dark = LocalOliveDark.current
    val colors = MaterialTheme.colorScheme
    OliveActionSurface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.testTag(feature.tag).semantics { role = Role.Button },
        shape = MaterialTheme.shapes.extraLarge,
        color = if (enabled) PaleOlive else colors.surfaceContainer,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceVariant,
        border = BorderStroke(1.dp, if (dark) colors.outlineVariant.copy(alpha = .55f) else colors.outlineVariant)
    ) {
        Column(
            Modifier.heightIn(min = 124.dp).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val icon: @Composable () -> Unit = {
                Surface(
                    shape = CircleShape,
                    color = if (enabled) (if (dark) Color(0xFF2F3E2C) else SageGreen) else colors.surfaceVariant,
                    contentColor = if (enabled) (if (dark) Color(0xFFB7DC9F) else DarkOlive) else colors.onSurfaceVariant
                ) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(feature.icon, null, Modifier.size(26.dp))
                    }
                }
            }
            if (feature == SafeHomeFeature.Messages && pendingMessages > 0) {
                BadgedBox(
                    badge = { Badge { Text(if (pendingMessages > 99) "99+" else pendingMessages.toString()) } },
                    content = { icon() }
                )
            } else icon()
            Text(
                label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Arranges the profile and account activity shortcuts for the available width and font scale.
 *
 * @param session Shared session view model owning application state and actions.
 */
@Composable
private fun SafeHomeShortcuts(session: SessionViewModel) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val sideBySide = maxWidth >= 280.dp && fontScale < 1.4f
        FlowRow(
            modifier = Modifier.fillMaxWidth().walkthroughTarget("home_profile_activity"),
            maxItemsInEachRow = if (sideBySide) 2 else 1,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SafeHomeShortcut(
                label = stringResource(R.string.my_profile),
                icon = Icons.Outlined.PersonOutline,
                modifier = Modifier.weight(1f).testTag("safe_profile"),
                onClick = { session.navigation.openSafePage(SafePage.Profile) }
            )
            SafeHomeShortcut(
                label = stringResource(R.string.account_activity),
                icon = Icons.Outlined.History,
                modifier = Modifier.weight(1f).testTag("safe_activity"),
                onClick = { session.navigation.openSafePage(SafePage.Activity) }
            )
        }
    }
}

/**
 * Displays an outlined shortcut button and runs its action when selected.
 *
 * @param label Accessible label or display caption.
 * @param icon Icon supplied to [SafeHomeShortcut].
 * @param modifier Compose modifier applied to the root layout.
 * @param onClick Callback invoked when the control is activated.
 */
@Composable
private fun SafeHomeShortcut(
    label: String,
    icon: ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val dark = LocalOliveDark.current
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 50.dp),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (dark) colors.surfaceContainerHigh else colors.surfaceContainer,
            contentColor = colors.onSurface,
        ),
        border = BorderStroke(1.dp, if (dark) colors.outline else colors.outlineVariant),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = colors.primary)
        Spacer(Modifier.width(8.dp))
        Text(label, textAlign = TextAlign.Center)
    }
}

