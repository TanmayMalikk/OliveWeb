// Safe-app PIN setup and lock prompt screens.
package com.olive.app.ui.users.shared.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.olive.app.R
import com.olive.app.security.InputPolicy
import com.olive.app.ui.shared.Muted
import com.olive.app.ui.shared.OliveButton as Button
import com.olive.app.ui.shared.oliveErrorShake
import com.olive.app.ui.shared.rememberResourceText
import com.olive.app.ui.shared.requestFocusSafely
import com.olive.app.ui.users.shared.navigation.Field
import com.olive.app.ui.users.shared.navigation.FormColumn
import com.olive.app.ui.users.shared.navigation.Heading
import com.olive.app.ui.users.shared.navigation.SessionScreen
import com.olive.app.ui.users.shared.navigation.SessionViewModel
import com.olive.app.ui.users.shared.navigation.Status
import com.olive.app.ui.users.shared.onboarding.OnboardingNavigation
import com.olive.app.ui.users.shared.onboarding.OnboardingProgress
import com.olive.app.ui.users.shared.onboarding.RequirementBullet
import com.olive.app.ui.users.user.account.DeviceLockPrompt
import com.olive.app.ui.users.user.account.SafeEntrySetup
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * USER ONLY: enrollment chooses a separate app PIN or Android device authentication.
 *
 * @param session Shared session view model owning application state and actions.
 */
@Composable
internal fun DevicePin(session: SessionViewModel) = SafeEntrySetup(session)

/**
 * UI sizing/text: PIN setup uses the shared form spacing and full-width fields; warning copy uses the Muted color.
 *
 * @param session Shared session view model owning application state and actions.
 * @param onBack Callback invoked when the user navigates back.
 */
@Composable
internal fun AppPinSetup(session: SessionViewModel, onBack: () -> Unit) {
    val uiText = rememberResourceText()
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var shakeAttempt by rememberSaveable { mutableIntStateOf(0) }
    val pinValid = InputPolicy.validPin(pin)
    val confirmationValid = confirm.isNotEmpty() && confirm == pin
    val stages = if (session.account.creatingAccount) 7 else 2
    val page = stages - 1
    val completedBeforePin = if (session.account.creatingAccount) 7 else 2
    val totalRequired = completedBeforePin + 2
    FormColumn {
        Heading(uiText(R.string.entry_setup_title), uiText(R.string.entry_new_pin_description))
        OnboardingProgress(
            completedBeforePin + listOf(pinValid, confirmationValid).count { it },
            totalRequired,
            page,
            stages,
            List(stages) { index -> index < page || (index == page && pinValid && confirmationValid) })
        Field(
            uiText(R.string.str_4_6_digit_pin),
            pin,
            "new_pin",
            secret = true,
            numeric = true,
            showSecretToggle = true,
            enabled = !session.account.busy,
            error = if (showErrors && !pinValid) uiText(R.string.ui_invalid_pin) else null,
            shakeTrigger = shakeAttempt
        ) {
            pin = it.filter(Char::isDigit).take(6)
            showErrors = false
        }
        RequirementBullet(uiText(R.string.ui_4_6_digits), pinValid, pin.isNotEmpty())
        Field(
            uiText(R.string.confirm_pin),
            confirm,
            "confirm_pin",
            secret = true,
            numeric = true,
            showSecretToggle = true,
            enabled = !session.account.busy,
            error = if (showErrors && !confirmationValid) uiText(R.string.ui_pins_differ) else null,
            shakeTrigger = shakeAttempt
        ) {
            confirm = it.filter(Char::isDigit).take(6)
            showErrors = false
        }
        RequirementBullet(
            uiText(R.string.ui_pins_match),
            confirmationValid,
            pin.isNotEmpty() || confirm.isNotEmpty()
        )
        Status(session)
        OnboardingNavigation(
            onBack,
            {
                showErrors = true
                if (pinValid && confirmationValid) {
                    session.account.createDevicePin(pin, confirm)
                } else {
                    shakeAttempt += 1
                }
            },
            last = true,
            nextTag = "pin_setup_submit",
            enabled = !session.account.busy
        )
    }
}

/**
 * USER ONLY: a cover trigger opens this local PIN challenge before private content is available. App PIN entry uses the system numeric password keyboard for every user.
 *
 * @param session Shared session view model owning application state and actions.
 */
@Composable
internal fun PinPrompt(session: SessionViewModel) {
    val challenge = session.pinChallengeVersion
    var useBackupPin by remember(challenge) { mutableStateOf(false) }
    // Open Android authentication when device lock is preferred and the user did not choose the backup PIN.
    if (session.account.usesDeviceLock && !useBackupPin) {
        DeviceLockPrompt(
            session = session,
            onUseBackupPin = if (session.account.hasAppPin) {
                { useBackupPin = true }
            } else null,
        )
        return
    }
    if (!session.account.canUseAppPin) {
        FormColumn {
            Heading(
                stringResource(R.string.entry_device_lock),
                stringResource(R.string.entry_restore_lock)
            )
            Text(
                stringResource(R.string.entry_missing_backup_pin),
                color = Muted,
                modifier = Modifier.testTag("missing_backup_pin"),
            )
            Status(session)
        }
        return
    }
    SystemPinPrompt(session, challenge)
}

/**
 * The same PIN verifier and lockout rules, with Android's numeric password keyboard for everyone.
 *
 * @param session Shared session view model owning application state and actions.
 * @param challenge Challenge supplied to [SystemPinPrompt].
 */
@Composable
internal fun SystemPinPrompt(session: SessionViewModel, challenge: Int) {
    val uiText = rememberResourceText()
    val expectedLength = session.account.appPinLength
    val pinLabel = stringResource(R.string.a11y_pin)
    val digitsEntered = stringResource(R.string.a11y_digits_entered)
    val pinField = remember(challenge) { TextFieldState() }
    val enteredLength = pinField.text.length
    var localShake by remember(challenge) { mutableIntStateOf(0) }
    var pinError by remember(challenge) { mutableStateOf(false) }
    val sessionErrorVersion = session.account.inputErrorVersion
    var lastSeenErrorVersion by remember(challenge) { mutableIntStateOf(sessionErrorVersion) }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    val imeInsets = WindowInsets.ime
    val density = LocalDensity.current
    var pinFieldPlaced by remember(challenge) { mutableStateOf(false) }
    var openedKeyboard by remember(challenge) { mutableStateOf(false) }
    LaunchedEffect(pinField.text) {
        if (pinField.text.isNotEmpty()) pinError = false
    }
    LaunchedEffect(sessionErrorVersion) {
        if (sessionErrorVersion > lastSeenErrorVersion) {
            lastSeenErrorVersion = sessionErrorVersion
            pinError = true
            localShake += 1
        }
    }
    /**
     * Submits the entered PIN or shows feedback if digits are missing.
     */
    fun submit() {
        if (session.account.busy || session.privacyBlackout || session.screen != SessionScreen.Pin ||
            session.pinChallengeVersion != challenge) return
        val attempt = pinField.text.toString()
        if (!InputPolicy.validPin(attempt) || (expectedLength != null && attempt.length != expectedLength)) {
            pinError = true
            localShake += 1
            session.account.showError(uiText(if (expectedLength == null) R.string.enter_your_4_6_digit_pin else R.string.enter_your_pin))
            return
        }
        pinError = false
        pinField.edit { replace(0, length, "") }
        session.account.submitPin(attempt, challenge)
    }
    val readyForKeyboard = pinFieldPlaced && windowFocused && !session.account.busy &&
        session.screen == SessionScreen.Pin && !session.privacyBlackout
    LaunchedEffect(challenge, readyForKeyboard, keyboard) {
        if (!readyForKeyboard || openedKeyboard || keyboard == null) return@LaunchedEffect
        // The cover editor can finish hiding its IME after the PIN editor has taken focus.
        for (attempt in 0 until 4) {
            if (attempt > 0 && imeInsets.getBottom(density) > 0) break
            if (focus.requestFocusSafely()) {
                withFrameNanos { }
                keyboard.show()
            }
            delay(180.milliseconds)
        }
        openedKeyboard = true
    }
    FormColumn {
        Column(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 320.dp)
                .fillMaxWidth().padding(top = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Lock, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Text(
                stringResource(R.string.enter_pin),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
            BasicSecureTextField(
                state = pinField,
                inputTransformation = InputTransformation {
                    if (length > (expectedLength ?: 6) || asCharSequence().any { it !in '0'..'9' }) revertAllChanges()
                },
                enabled = !session.account.busy,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Transparent),
                cursorBrush = SolidColor(Color.Unspecified),
                textObfuscationMode = TextObfuscationMode.Hidden,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done,
                    autoCorrectEnabled = false, showKeyboardOnFocus = true),
                onKeyboardAction = { submit() },
                modifier = Modifier.fillMaxWidth().focusRequester(focus).testTag("unlock_pin")
                    .onGloballyPositioned { pinFieldPlaced = true }
                    .oliveErrorShake(localShake)
                    .semantics {
                        contentDescription = pinLabel
                        stateDescription = "$digitsEntered: " +
                            if (expectedLength != null) "$enteredLength/$expectedLength" else enteredLength.toString()
                    },
                decorator = { innerField ->
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 64.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) { innerField() }
                        PinDots(expectedLength, enteredLength, pinError)
                    }
                },
            )
            Status(session)
            Button(onClick = ::submit, enabled = !session.account.busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("unlock_submit")) {
                Text(stringResource(R.string.a11y_unlock))
            }
        }
    }
}

/**
 * Draws the PIN indicators and shows the accepted length when the saved PIN length is unknown.
 *
 * @param expectedLength The configured PIN length, or null when it is unknown.
 * @param enteredLength The number of digits currently entered.
 * @param isError Whether to draw the indicators in their error state.
 */
@Composable
private fun PinDots(expectedLength: Int?, enteredLength: Int, isError: Boolean) {
    if (expectedLength == null && enteredLength == 0) {
        Text(stringResource(R.string.ui_4_6_digits), color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    val outline = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
    val fill = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        repeat(expectedLength ?: enteredLength) { index ->
            Box(
                Modifier.size(18.dp)
                    .testTag("unlock_pin_dot_$index")
                    .background(if (index < enteredLength) fill else Color.Transparent, CircleShape)
                    .border(1.5.dp, if (index < enteredLength) fill else outline, CircleShape),
            )
        }
    }
}
