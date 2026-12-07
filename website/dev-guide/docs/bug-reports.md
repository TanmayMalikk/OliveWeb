# Bug Tracking Reports

This section documents **35 bugs we found and fixed** (Bug 1 through Bug 35) across the Olive Branch Android app, Cloud Functions, Firebase security rules, and test suites.

---

## Summary Index

| ID | Title | Severity | Area / Files |
| --- | --- | --- | --- |
| **Bug 1** | Address suggestions disappeared when closing the keyboard | Medium | Android (`SharedFormFields.kt`) |
| **Bug 2** | Voice call timer reset when minimized, and call requests could hang | High | Android (`VoipAudioSession.kt`, `VoipCallStateAndManager.kt`, `VoiceCallScreen.kt`) |
| **Bug 3** | Users could not cleanly leave a group chat | High | Cloud Functions & Android (`supportGroups.js`, `MessageSendWorker.kt`, `SessionNavigation.kt`, `ChatInfoScreen.kt`) |
| **Bug 4** | Skipping the walkthrough left users stranded on the wrong screen | Medium | Android (`AppScreenNavigation.kt`, `WalkthroughCoachmarkOverlay.kt`) |
| **Bug 5** | Changing an account password could leave encrypted backup recovery out of sync | High | Android & Cloud Functions (`OpaqueRecoveryRepository.kt`, `SessionAccountSettings.kt`, `opaqueRecovery.js`) |
| **Bug 6** | Chat Info buttons failed silently when signed out or when a login token expired | Medium | Android (`ChatInfoScreen.kt`, `MessageSendWorker.kt`, `SessionNavigation.kt`) |
| **Bug 7** | Encryption setup failed for direct chats that had a `type` label | High | Firebase Rules (`firestore.rules`) |
| **Bug 8** | Users could not request staff help from older direct chats | Medium | Cloud Functions (`supportGroups.js`, `friendInvites.js`) |
| **Bug 9** | The "Add people" contact picker did not open cleanly from Chat Info | Medium | Android (`ChatInfoScreen.kt`) |
| **Bug 10** | Staff and admin accounts were restricted from using any email domain to sign in | Medium | Android & Cloud Functions (`UserProfile.kt`, `accountPolicy.js`, `accountStorage.js`, `adminAccounts.js`, `organizationAccounts.js`) |
| **Bug 11** | Device verification errors were hidden during password recovery | Medium | Android (`OpaqueRecoveryRepository.kt`, `SessionPasswordRecovery.kt`) |
| **Bug 12** | Admin account deletion took too long and timed out | High | Cloud Functions & Android (`accountDeletion.js`, `UserProfile.kt`, `SessionOrganizationAccounts.kt`, `SessionInfrastructure.kt`) |
| **Bug 13** | Voice call button stayed enabled in local mode and push service could crash without Firebase | High | Android (`ConversationScreen.kt`, `SessionViewModel.kt`, `OliveFirebaseMessagingService.kt`) |
| **Bug 14** | Restore encrypted access prompt appeared even when password recovery was never set up | Medium | Android (`SessionAccountSettings.kt`, `SessionPasswordRecovery.kt`, `EncryptedAccessRecoveryController.kt`, `AppScreenNavigation.kt`) |
| **Bug 15** | Repeated biometric prompts interrupted encrypted chat recovery | Medium | Android (`AccountRecoveryKeyDeviceProtector.kt`, `SecureChatRepository.kt`, `SessionAccountSettings.kt`) |
| **Bug 16** | Refreshing an account keyset accidentally erased saved password recovery | High | Android & Firebase Rules (`AccountKeysetRepository.kt`, `firestore.rules`) |
| **Bug 17** | Android password recovery bridge called wrong functions and rejected 64 byte keys | High | Android & Cloud Functions (`opaque.js`, `opaqueClientBridge.js`, `AndroidOpaqueClient.kt`, `AccountKeysetEnvelope.kt`) |
| **Bug 18** | Finishing the walkthrough stayed on the last page and tour steps were out of order | Low | Android (`SessionNavigation.kt`, `AppScreenNavigation.kt`, `SafetyPlanScreen.kt`, `WalkthroughTourCatalog.kt`) |
| **Bug 19** | Backup password recovery timed out on slower phones and showed the wrong error code | Medium | Android (`AndroidOpaqueClient.kt`, `SessionPasswordRecovery.kt`, `PasswordRecoverySection.kt`) |
| **Bug 20** | Password recovery server key reset on cold starts, breaking existing recoveries | High | Cloud Functions (`opaqueRecovery.js`) |
| **Bug 21** | Enrolling or rotating password recovery overwrote the account keyset version | High | Cloud Functions & Firebase Rules (`opaqueRecovery.js`, `firestore.rules`) |
| **Bug 22** | Android password recovery bridge did not wait for async JavaScript results | High | Android (`AndroidOpaqueClient.kt`) |
| **Bug 23** | Recovered safety documents opened without their real names or file extensions | Medium | Android (`SafetyDocumentRepository.kt`, `EncryptedMediaTransferController.kt`, `SafetyDocumentController.kt`, `SafetyPlanScreen.kt`) |
| **Bug 24** | Live location alert emails were blocked by database rules and had inaccurate start times | Medium | Firebase Rules, Android & Cloud Functions (`firestore.rules`, `LocationSharingRepository.kt`, `UserLocationController.kt`, `emailNotifications.js`, `emailService.js`) |
| **Bug 25** | Text and buttons on several screens failed readability contrast standards | Medium | Android (`FitnessHistoryCharts.kt`, `ManualFoodEntryDialog.kt`, `DailyDigestCover.kt`, `NewsFeedComponents.kt`, `NewsFeedScreen.kt`) |
| **Bug 26** | Escalated admins could not open shared chat media, voice notes, or private notes | High | Android (`SafetyDocumentRepository.kt`, `SecureDocumentRepository.kt`, `SessionSecureSharing.kt`, `MediaUploadWorker.kt`) |
| **Bug 27** | Live location map markers appeared in the wrong position and jumped during zoom | Medium | Android Assets (`assets/map/map.html`, `assets/map/map.js`) |
| **Bug 28** | Safe App flashed for one frame before the PIN unlock animation played | Low | Android (`SessionInfrastructure.kt`, `SessionState.kt`, `AppScreenNavigation.kt`) |
| **Bug 29** | AI Fitness Coach chat did not scroll above the keyboard and stayed open after sending | Low | Android & Cloud Functions (`FitnessCoachChat.kt`, `FitnessCoachPage.kt`, `fitnessAiKnowledge.js`) |
| **Bug 30** | Local wrong password change showed "update uncertain" instead of a rejection error | High | Android (`SessionAccountSettings.kt`) |
| **Bug 31** | Screen recording blackout cleared right away when capture protection defaulted to off | Medium | Android (`OliveActivity.kt`, `AccessibilityUiTest.kt`) |
| **Bug 32** | Disguised lock screen notification tests failed with old expected titles | Medium | Android (`LocalNotificationEventHandler.kt`, `NotificationPrivacyUiTest.kt`) |
| **Bug 33** | Switching covers quickly left local settings, the app icon, and map places out of sync | High | Android (`OliveActivity.kt`, `SessionAccountSettings.kt`, `DeviceStore.kt`, `UserLocationScreen.kt`) |
| **Bug 34** | Uncaught `SecurityException` in live location updates failed Android Lint | Medium | Android (`UserLocationController.kt`) |
| **Bug 35** | Shared notes and incidents in chat did not show attachment previews | Medium | Android (`DocumentPreviewLoader.kt`, `BlurredDocumentPreviews.kt`) |

---

## Detailed Bug Reports

### Bug 1. Address suggestions disappeared when closing the keyboard
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `ui/shared/SharedFormFields.kt`
- **What the bug was.** When typing an address during setup, closing the phone keyboard immediately hid the dropdown list of address suggestions before the user could tap one.
- **What caused it.** The suggestion list only stayed open while the text box had focus, and closing the keyboard removed focus from the text box.
- **How it was fixed.** Switched from tracking focus to tracking whether suggestions were requested, so the list stays visible after the keyboard closes and only clears when the user picks an address or taps a new **Close** button.

---

### Bug 2. Voice call timer reset when minimized, and call requests could hang
- **Severity.** High | **Status.** Fixed
- **Affected files.** `messaging/VoipAudioSession.kt`, `messaging/VoipCallStateAndManager.kt`, `messaging/VoiceCallScreen.kt`
- **What the bug was.** The call duration timer could reset or stop counting when the call screen was minimized, and voice call network requests could hang forever or fail on a brief connection drop or expired sign in token.
- **What caused it.** The timer was counted inside the screen itself instead of in the active call session, the network client had no timeout limits, and expired tokens or safe read requests were not retried.
- **How it was fixed.** Stored the call start time inside the active call session so elapsed time stays accurate even when minimized, added network timeouts (15 seconds to connect, 30 seconds to read, 45 seconds total), refreshed expired tokens automatically, and added one retry for safe read requests.

---

### Bug 3. Users could not cleanly leave a group chat
- **Severity.** High | **Status.** Fixed
- **Affected files.** `functions/src/supportGroups.js`, `messaging/MessageSendWorker.kt`, `ui/session/SessionNavigation.kt`, `messaging/ChatInfoScreen.kt`
- **What the bug was.** Members of a personal group chat, including the group owner or the last person left, had no reliable way to leave the group and remove their access keys.
- **What caused it.** The server only supported an owner removing someone else, with no self leave action to hand off ownership or clean up the leaving user's encryption keys.
- **How it was fixed.** Added a server side leave action (`conversationLeave`) that removes only the signed in member, passes ownership to another remaining member or closes the group if empty, deletes their room and device keys, and connected it to the **Chat Info** screen.

---

### Bug 4. Skipping the walkthrough left users stranded on the wrong screen
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `navigation/AppScreenNavigation.kt`, `walkthrough/WalkthroughCoachmarkOverlay.kt`
- **What the bug was.** Tapping **Skip** during the guided app tour closed the popup but left the user sitting on whichever screen or open menu the tour was showing instead of returning them to the Safe App home screen.
- **What caused it.** The **Skip** action only cleared the current tour step without resetting the screen or closing open menus.
- **How it was fixed.** Updated **Skip** on Android to close the support menu and return cleanly to Safe App Home.

---

### Bug 5. Changing an account password could leave encrypted backup recovery out of sync
- **Severity.** High | **Status.** Fixed
- **Affected files.** `account/OpaqueRecoveryRepository.kt`, `ui/session/SessionAccountSettings.kt`, `functions/src/opaqueRecovery.js`
- **What the bug was.** If a user changed their password and the internet cut out or timed out partway through, their encrypted recovery backup could stay stuck on the old password, making it hard to recover chats and files later.
- **What caused it.** The app changed the login password first and only tried to update the recovery backup afterward using a local screen status flag, with no safe fallback if the second step failed.
- **How it was fixed.** Checked recovery enrollment directly on the server, switched to a two step prepare and finish update so the new recovery record is saved before changing the login password, allowed unlock to use a pending update if needed, and added limits on recovery attempts.

---

### Bug 6. Chat Info buttons failed silently when signed out or when a login token expired
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `messaging/ChatInfoScreen.kt`, `messaging/MessageSendWorker.kt`, `ui/session/SessionNavigation.kt`
- **What the bug was.** Tapping **Add People** or **Request Staff** in **Chat Info** could do nothing in offline or local mode, fail if the sign in token had just expired, or keep old state when switching between chats.
- **What caused it.** The controller exited silently without showing an error when not signed in, chat actions did not refresh expired tokens before failing, and the screen kept old state across different chats inside a default bottom sheet.
- **How it was fixed.** Added clear sign in error messages, refreshed the user's token and retried once on authentication errors, tied screen state to the current chat ID, and replaced the default bottom sheet with a custom sheet that handles the back button properly.

---

### Bug 7. Encryption setup failed for direct chats that had a `type` label
- **Severity.** High | **Status.** Fixed
- **Affected files.** `firebase/firestore.rules`
- **What the bug was.** Setting up encrypted messaging failed for direct one on one chats that explicitly stored `type` set to `DIRECT` in the database.
- **What caused it.** The Firestore security rule assumed direct chats never had a `type` field and rejected any direct chat document that included one.
- **How it was fixed.** Updated the security rule to allow direct chats whether the `type` field is omitted or explicitly set to `DIRECT`.

---

### Bug 8. Users could not request staff help from older direct chats
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `functions/src/supportGroups.js`, `functions/src/friendInvites.js`
- **What the bug was.** Trying to request staff support from an older direct chat failed with an error saying only open personal chats could request staff.
- **What caused it.** The server checked for `type` being `DIRECT` or `GROUP`, but older direct chats had been created without a `type` field.
- **How it was fixed.** Updated the server to accept valid older two person direct chats that match the friendship ID format, and updated friend invites so all newly created direct chats include `type` set to `DIRECT`.

---

### Bug 9. The "Add people" contact picker did not open cleanly from Chat Info
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `messaging/ChatInfoScreen.kt`
- **What the bug was.** Opening the contact picker to add friends to a chat from the **Chat Info** screen behaved unreliably and had layout glitches.
- **What caused it.** The picker opened a separate scrollable popup dialog on top of an already open bottom sheet, and did not reset when switching conversations.
- **How it was fixed.** Removed the nested popup dialog, displayed the contact list directly inside the **Chat Info** sheet with a **Cancel** button in the header, and reset the picker state per conversation.

---

### Bug 10. Staff and admin accounts were restricted from using any email domain to sign in
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `account/UserProfile.kt`, `functions/src/accountPolicy.js`, `functions/src/accountStorage.js`, `functions/src/adminAccounts.js`, `functions/src/organizationAccounts.js`
- **What the bug was.** Staff and admin accounts defaulted to `@yourolivebranch.ca` emails and had inconsistent validation or display when using other email domains.
- **What caused it.** Android and Cloud Functions both hardcoded `@yourolivebranch.ca` as the default login domain, and the admin account list could display internal placeholder emails.
- **How it was fixed.** Switched username only fallbacks to internal placeholder domains (`staff.olive.invalid` and `admin.olive.invalid`), allowed any valid email address for staff and admin sign in, hid placeholder emails in the admin list, and updated the setup help text.

---

### Bug 11. Device verification errors were hidden during password recovery
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `account/OpaqueRecoveryRepository.kt`, `ui/session/SessionPasswordRecovery.kt`
- **What the bug was.** When Firebase App Check failed to verify the user's device during password recovery, the app showed a vague generic error instead of explaining that device verification failed.
- **What caused it.** The recovery client called the server without checking the App Check token first or turning verification errors into a specific error type.
- **How it was fixed.** Checked the App Check token before calling recovery endpoints, turned failures into a clear device verification error, and showed a helpful message to the user.

---

### Bug 12. Admin account deletion took too long and timed out
- **Severity.** High | **Status.** Fixed
- **Affected files.** `functions/src/accountDeletion.js`, `account/UserProfile.kt`, `ui/session/SessionOrganizationAccounts.kt`, `ui/session/SessionInfrastructure.kt`
- **What the bug was.** When an admin deleted an active user account, the request frequently timed out after 25 seconds and displayed a confusing timeout message meant for account creation.
- **What caused it.** The server deleted dozens of database collections one by one in sequence, the timeout was too short, and the app reused one hardcoded timeout message for all operations.
- **How it was fixed.** Ran independent database cleanups in parallel batches, increased both server and Android timeouts to 120 seconds, refreshed the admin list and counts in parallel after deletion, and allowed each action to show its own timeout message.

---

### Bug 13. Voice call button stayed enabled in local mode and push service could crash without Firebase
- **Severity.** High | **Status.** Fixed
- **Affected files.** `messaging/ConversationScreen.kt`, `navigation/SessionViewModel.kt`, `messaging/OliveFirebaseMessagingService.kt`
- **What the bug was.** In local or offline mode, chats still showed the voice call button and attempted to listen for call invites, and the push notification service could crash if triggered when Firebase was not initialized.
- **What caused it.** Calling availability did not check whether the app was in local mode, the chat screen ignored the availability flag, and the messaging service did not verify that a Firebase app instance existed.
- **How it was fixed.** Disabled calling availability in local mode, passed the availability flag to the chat screen, stopped listening for call invites when unavailable, and returned early in the push service if Firebase is not initialized.

---

### Bug 14. Restore encrypted access prompt appeared even when password recovery was never set up
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `ui/session/SessionAccountSettings.kt`, `ui/session/SessionPasswordRecovery.kt`, `navigation/EncryptedAccessRecoveryController.kt`, `navigation/AppScreenNavigation.kt`
- **What the bug was.** Users signing in on a new device without password recovery enabled still saw a prompt to restore encrypted chats and files, and trying to restore showed a misleading `"corrupted recovery package"` error.
- **What caused it.** The app checked only whether encrypted chats or files existed, without checking if password recovery was actually enrolled, and treated all `"not found"` server errors as corrupted data.
- **How it was fixed.** Added a readiness check (`canRecoverAccountKeyset`) before showing the restore prompt, mapped `"not enrolled"` and `"session expired"` errors to accurate messages, and displayed the specific error text in the result popup.

---

### Bug 15. Repeated biometric prompts interrupted encrypted chat recovery
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `security/AccountRecoveryKeyDeviceProtector.kt`, `messaging/SecureChatRepository.kt`, `ui/session/SessionAccountSettings.kt`
- **What the bug was.** Opening recovered encrypted chats repeatedly triggered phone biometric or lock screen prompts, and devices without biometrics struggled to unlock the local recovery key.
- **What caused it.** The local Account Recovery Key always required biometric or device lock authentication, and recovered chat room keys were not saved to the current device's key list, forcing recovery again each time.
- **How it was fixed.** Added an app managed Android Keystore option for the local recovery key so biometric prompts are not required, and saved recovered chat room keys per device so future opens work smoothly without repeating recovery.

---

### Bug 16. Refreshing an account keyset accidentally erased saved password recovery
- **Severity.** High | **Status.** Fixed
- **Affected files.** `account/AccountKeysetRepository.kt`, `firebase/firestore.rules`
- **What the bug was.** Resaving or refreshing an account's encryption keyset in Firestore wiped out the user's stored `passwordRecovery` field, breaking their ability to recover encrypted data with their password.
- **What caused it.** The Android client wrote the keyset using a full document overwrite instead of merging fields, which deleted the server managed `passwordRecovery` field.
- **How it was fixed.** Switched the Firestore write to merge fields instead of overwriting, and updated the security rules to allow timestamp only merge refreshes without touching `passwordRecovery`.

---

### Bug 17. Android password recovery bridge called wrong functions and rejected 64 byte keys
- **Severity.** High | **Status.** Fixed
- **Affected files.** `assets/opaque/opaque.js`, `functions/src/opaqueClientBridge.js`, `account/AndroidOpaqueClient.kt`, `security/AccountKeysetEnvelope.kt`
- **What the bug was.** Setting up or unlocking OPAQUE password recovery on Android failed during registration or login and rejected valid export keys.
- **What caused it.** The JavaScript bridge called outdated library function names (`createRegistrationRequest` and `finalizeRegistrationRequest`), formatted the base64url export key as a byte array, and the envelope validator only accepted 32 byte keys even though OPAQUE produces 64 byte keys.
- **How it was fixed.** Updated the bridge to call `startRegistration` and `finishRegistration`, passed the export key directly as base64url, decoded it properly on Android, and updated the envelope to accept both 32 byte and 64 byte keys.

---

### Bug 18. Finishing the walkthrough stayed on the last page and tour steps were out of order
- **Severity.** Low | **Status.** Fixed
- **Affected files.** `ui/session/SessionNavigation.kt`, `navigation/AppScreenNavigation.kt`, `safetyplan/SafetyPlanScreen.kt`, `walkthrough/WalkthroughTourCatalog.kt`
- **What the bug was.** Completing the guided walkthrough left users on the final toured page instead of taking them home, several tour steps appeared out of natural order, and scrolling in the Safety Plan tour unexpectedly switched tabs.
- **What caused it.** Finishing the tour only dismissed the popup instead of navigating home, the step list placed items like Quick Exit and Safety Plan tabs out of sequence, and scroll actions forced the Primary tab back on.
- **How it was fixed.** Added `completeWalkthroughTour()` to return users cleanly to Safe App Home on completion, reordered the Android tour items to match the screen layout, and stopped scroll steps from changing the active Safety Plan tab.

---

### Bug 19. Backup password recovery timed out on slower phones and showed the wrong error code
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `account/AndroidOpaqueClient.kt`, `ui/session/SessionPasswordRecovery.kt`, `account/PasswordRecoverySection.kt`
- **What the bug was.** Starting password recovery on slower devices failed before the local crypto module finished loading, and common problems like a dropped connection or wrong password showed an `"unsupported device (OPK-01)"` message.
- **What caused it.** The app only waited 2.5 seconds for the WebAssembly crypto runtime to start, and network, expired session, and runtime failures fell through to the generic `OPK-01` error.
- **How it was fixed.** Increased the startup wait time to 5 seconds, mapped network, invalid user, expired session, and crypto runtime errors to clear messages, and reworded the setup prompts so users know to enter their account password.

---

### Bug 20. Password recovery server key reset on cold starts, breaking existing recoveries
- **Severity.** High | **Status.** Fixed
- **Affected files.** `functions/src/opaqueRecovery.js`
- **What the bug was.** Previously set up OPAQUE password recoveries stopped working after Cloud Function restarts.
- **What caused it.** When no server setup secret was loaded in memory, the function generated a brand new random setup key on the fly, invalidating older user recovery records.
- **How it was fixed.** Loaded a persistent `OPAQUE_SERVER_SETUP` secret from Firebase Secret Manager and made the function fail safely if that secret is missing instead of generating a new key.

---

### Bug 21. Enrolling or rotating password recovery overwrote the account keyset version
- **Severity.** High | **Status.** Fixed
- **Affected files.** `functions/src/opaqueRecovery.js`, `firebase/firestore.rules`
- **What the bug was.** Adding or updating password recovery changed the account's keyset version from `1` to `2` and wrote an unexpected `ownerUid` field, which conflicted with client expectations and database rules.
- **What caused it.** The registration and rotation Cloud Functions wrote version `2` and `ownerUid` onto `accountKeysets` without first confirming that a valid version 1 keyset already existed.
- **How it was fixed.** Added a server check requiring an existing valid version 1 keyset before attaching `passwordRecovery`, stopped overwriting the version or adding `ownerUid`, and tightened Firestore rules to validate the version 1 keyset and recovery envelope fields.

---

### Bug 22. Android password recovery bridge did not wait for async JavaScript results
- **Severity.** High | **Status.** Fixed
- **Affected files.** `account/AndroidOpaqueClient.kt`
- **What the bug was.** Running OPAQUE cryptographic operations inside Android's hidden `WebView` failed because the native app received an empty or unresolved result before the calculation finished.
- **What caused it.** Android's `evaluateJavascript` returns right away and does not automatically wait for background JavaScript promises to finish.
- **How it was fixed.** Updated the bridge to run each async call under a unique request ID, save the finished result in `WebView` memory, poll until it resolves or times out, and delete the temporary result immediately afterward.

---

### Bug 23. Recovered safety documents opened without their real names or file extensions
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `safety/SafetyDocumentRepository.kt`, `documents/EncryptedMediaTransferController.kt`, `documents/SafetyDocumentController.kt`, `safetyplan/SafetyPlanScreen.kt`
- **What the bug was.** After restoring encrypted access on a new device, opening a recovered document could fail to preview properly or display a generic placeholder name instead of its real filename and type.
- **What caused it.** The download flow decrypted the file contents using the outer placeholder name and returned only the raw file without decrypting the document's private `encryptedMetadata`.
- **How it was fixed.** Decrypted `encryptedMetadata` during download, applied the real filename, file type, and tags to the document copy, named the temporary preview file with the real extension, and passed both the resolved document and file to the viewer.

---

### Bug 24. Live location alert emails were blocked by database rules and had inaccurate start times
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `firebase/firestore.rules`, `location/LocationSharingRepository.kt`, `location/UserLocationController.kt`, `functions/src/emailNotifications.js`, `functions/src/emailService.js`
- **What the bug was.** Standard users sharing their live location could fail to save their session marker, stopping alert emails from being sent, and session duration labels could be off with no logs to explain why.
- **What caused it.** Firestore rules required a custom user role claim in the sign in token that regular accounts did not always have, the session write ignored the real start timestamp, and client or server failures were not logged.
- **How it was fixed.** Updated Firestore rules to also recognize standard `@users.olive.invalid` user accounts, passed the actual `startedAt` time when saving a session, and added clear error logs on Android and Cloud Functions.

---

### Bug 25. Text and buttons on several screens failed readability contrast standards
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `fitness/FitnessHistoryCharts.kt`, `fitness/ManualFoodEntryDialog.kt`, `news/DailyDigestCover.kt`, `news/NewsFeedComponents.kt`, `news/NewsFeedScreen.kt`
- **What the bug was.** Several labels, news filter buttons, food entry hints, and dark card fitness metrics had poor color contrast or tiny text, making them difficult to read and failing WCAG/APCA accessibility standards.
- **What caused it.** Dark plum text was placed on dark fitness cards, low contrast `DarkOlive` and hardcoded gray colors were used on light chips and inputs, and some toggles used small `11sp` to `12sp` text inside short `28dp` buttons.
- **How it was fixed.** Added a lighter `FatPlumLight` color for dark fitness cards, switched unselected news chips and toggles to high contrast `Ink`, used the accessible `Muted` hint color, increased small label sizes to `13sp` and toggle heights to `34dp`, and added automated contrast tests.

---

### Bug 26. Escalated admins could not open shared chat media, voice notes, or private notes
- **Severity.** High | **Status.** Fixed
- **Affected files.** `safety/SafetyDocumentRepository.kt`, `safety/SecureDocumentRepository.kt`, `ui/session/SessionSecureSharing.kt`, `media/MediaUploadWorker.kt`
- **What the bug was.** When a support chat was escalated to an admin, the admin could see messages referencing shared documents, voice notes, or private notes, but could not decrypt or open them.
- **What caused it.** Key sharing checks only allowed the original owner to rewrap keys for new chat participants, skipped `SHARED_VOICE` attachments, and required an exact keyset match in `MediaRepository` that rejected partial updates.
- **How it was fixed.** Allowed any already authorized participant in the chat to wrap keys for newly added members, included `SHARED_VOICE` in chat share syncing, and relaxed the `MediaRepository` key check so escalated admins receive access cleanly.

---

### Bug 27. Live location map markers appeared in the wrong position and jumped during zoom
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `assets/map/map.html`, `assets/map/map.js`
- **What the bug was.** Pins on the Mapbox live location map were offset from their actual GPS coordinates and jittered or jumped while the user pinched to zoom.
- **What caused it.** Marker styles used relative or missing positioning instead of absolute positioning at top `0` and left `0`, which conflicted with Mapbox's coordinate placement, and marker dot styles were recalculated on every single zoom frame.
- **How it was fixed.** Set `position` to `absolute` with `top: 0`, `left: 0`, and zero margin and padding on live and service markers in `map.html`, and switched the dot resizing listener in `map.js` from `zoom` to `zoomend`.

---

### Bug 28. Safe App flashed for one frame before the PIN unlock animation played
- **Severity.** Low | **Status.** Fixed
- **Affected files.** `ui/session/SessionInfrastructure.kt`, `ui/session/SessionState.kt`, `navigation/AppScreenNavigation.kt`
- **What the bug was.** After entering the secret PIN, the private Safe App briefly flashed on screen for a single frame before the olive reveal animation covered it.
- **What caused it.** The app switched the screen to `Safe` and incremented `unlockAnimationVersion` in separate steps, and a background effect only turned on the reveal animation after the first frame of Safe App had already drawn.
- **How it was fixed.** Updated `enterSafeWithAnimation()` to switch to `Safe` and bump the animation version in one step, and checked `showPinAnimation` directly when drawing the screen so the reveal animation starts on the very first frame.

---

### Bug 29. AI Fitness Coach chat did not scroll above the keyboard and stayed open after sending
- **Severity.** Low | **Status.** Fixed
- **Affected files.** `fitness/FitnessCoachChat.kt`, `fitness/FitnessCoachPage.kt`, `functions/src/fitnessAiKnowledge.js`
- **What the bug was.** When tapping the input box in the AI Fitness Coach chat, the keyboard covered the latest messages instead of scrolling them into view, the keyboard stayed open after receiving a reply, and the AI disclaimer repeated inside individual replies.
- **What caused it.** The chat list did not listen for keyboard height changes, did not clear focus or hide the keyboard once a reply finished, and both the app and AI prompt injected the disclaimer into every workout or meal reply.
- **How it was fixed.** Added a keyboard height effect to autoscroll to the latest message when the keyboard opens, dismissed the keyboard when a reply completes, moved the disclaimer to a fixed notice at the top of the chat, and stopped duplicating it in replies.

---

### Bug 30. Wrong current password in local mode showed "update uncertain" instead of rejecting it
- **Severity.** High | **Status.** Fixed
- **Affected files.** `ui/session/SessionAccountSettings.kt`
- **What the bug was.** Entering the wrong current password in **Settings > Change Password** while in local mode showed the `"update uncertain"` message (`R.string.password_update_uncertain`) instead of telling the user to check their current password.
- **What caused it.** `SessionAccountSettings.kt` only recognized four Firebase Auth exceptions as known rejections. `LocalAccountRepository.changePassword` throws `IllegalStateException("Current password is incorrect")`, which fell into the fallback branch and set `passwordUpdatedOrUncertain` to `true`.
- **How it was fixed.** Added `localMode`, `IllegalArgumentException`, and `IllegalStateException` to the known rejection check in `SessionAccountSettings.kt`.

---

### Bug 31. Screen recording blackout cleared right away when capture protection defaulted to off
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `OliveActivity.kt`, `androidTest/java/com/olive/app/users/shared/accessibility/AccessibilityUiTest.kt`
- **What the bug was.** When a screen recording was detected (`session.captureDetected("Screen recording")`), the app jumped back to the cover screen and turned `privacyBlackout` off right away before the blackout screen could hide anything.
- **What caused it.** Moving to `Cover` triggers `OliveActivity.syncScreenCaptureCallbacks()`, which saw `ScreenCapturePreferences.enabled(...)` was `false` (the default) and immediately ran `session.recordingStopped()`.
- **How it was fixed.** Turned on `ScreenCapturePreferences` for the active account in `AccessibilityUiTest` before triggering `captureDetected("Screen recording")`, so the blackout screen stays active until `recordingStopped()` runs.

---

### Bug 32. Disguised lock screen notification tests failed with old expected titles
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `notification/LocalNotificationEventHandler.kt`, `androidTest/java/com/olive/app/ui/NotificationPrivacyUiTest.kt`
- **What the bug was.** Notification privacy tests failed (`expected:<[Incoming call]> but was:<[Daily Digest]>` and `expected:<[New App Update]> but was:<[Open the app to view your updates.]>`).
- **What caused it.** `OliveNotificationManager` was updated to show disguised cover titles and neutral body text for `AccountRole.USER` through `CoverNotificationIdentity`, while the old tests still checked for plain unhidden strings.
- **How it was fixed.** Updated `NotificationPrivacyUiTest.kt` to set `CoverNotificationIdentity` explicitly and check both disguised `USER` copy and normal `SAFE_CONTACT` copy while confirming caller names never show up.

---

### Bug 33. Switching covers quickly left local settings, the app icon, and map places out of sync
- **Severity.** High | **Status.** Fixed
- **Affected files.** `OliveActivity.kt`, `ui/session/SessionAccountSettings.kt`, `security/DeviceStore.kt`, `ui/users/user/location/UserLocationScreen.kt`
- **What the bug was.** Switching covers quickly (or tapping Quick Exit right after switching) caused UI state, local vault storage, and the home screen icon (`Olive Fitness` vs `Daily Digest`) to fall out of sync, and the regional map list could show nothing when no regional filter matched.
- **What caused it.** `changeCover` updated UI state before confirming the `EncryptedVault` write without any lock ordering, and `UserLocationScreen` had no fallback when a region filter had no matches.
- **How it was fixed.** Added `coverChangeInProgress` and `coverChangeVersion` ordering in `SessionAccountSettings.kt`, kept launcher alias updates in sync inside `OliveActivity.kt`, and added fallback rendering to show all mapped places in `UserLocationScreen.kt`.

---

### Bug 34. Uncaught `SecurityException` in live location updates failed Android Lint
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `ui/users/user/location/UserLocationController.kt`
- **What the bug was.** Running Android Lint (`:app:lintDebug`) failed with a missing permission error where `UserLocationController` called `DeviceLocation.startUpdates`.
- **What caused it.** If location permission was revoked right after the permission check, `DeviceLocation.startUpdates` could throw an uncaught `SecurityException`.
- **How it was fixed.** Caught `SecurityException` explicitly in `UserLocationController.kt` so `:app:lintDebug` passes and permission changes at runtime are handled safely.

---

### Bug 35. Shared notes and incidents in chat did not show attachment previews
- **Severity.** Medium | **Status.** Fixed
- **Affected files.** `ui/users/user/documents/DocumentPreviewLoader.kt`, `ui/users/user/documents/BlurredDocumentPreviews.kt`
- **What the bug was.** Notes and incidents shared into chats showed text without any blurred or decrypted preview thumbnails for their attached files.
- **What caused it.** Shared entry chat cards were not wired up to `BlurredDocumentPreviews` or `DocumentPreviewLoader`.
- **How it was fixed.** Added `NoteAttachmentPreviewStrip` and `SharedEntryAttachmentsSection` in `BlurredDocumentPreviews.kt` backed by `DocumentPreviewLoader.kt` so authorized chat members see attachment previews properly.
