# Implemented Features and User Stories

This page maps the official **F26_D1 User Stories** and **Product Backlog** items to what is actually built and working in the Olive Branch Android app and backend.

---

## 1. Onboarding and Discreet Access

- **Account Setup (User Story 2, Product Backlog Item 5).** Guided sign up covering role choice, username and password checks (blocking passwords that include the username), date of birth (User Story 13), language, city/address lookup, optional affected person names, optional email with opt in consent (User Story 19), situation notes, secret trigger phrase, safe contacts, cover choice, and intake questions.
- **Languages (User Story 20, Product Backlog Item 31).** Full Android screens and translated text in **English**, **French**, **Spanish**, **Arabic** (RTL), and **Simplified Chinese**, plus system default.
- **Disguised Cover Apps (User Stories 21 and 30, Product Backlog Items 2 and 27).** Standard users pick **Olive Fitness** or **Daily Digest** (User Story 33) during setup or in settings. `OliveActivity` and `CoverLauncher` switch the home screen icon, app name, recent apps label, and notification identity to match the chosen cover.
  - **Olive Fitness Cover.** Calorie and macro goals, meal logging, barcode scan and FatSecret food lookup, indoor and GPS workouts, vitals, charts, Health Connect sync, and a paid (`CAD $5.99/week` Stripe) Gemini AI Fitness Coach.
  - **Daily Digest Cover.** Category tabs for live Google News stories, an in app article reader, saved articles, and secret trigger phrase detection.
- **Secret Trigger and Lock Screen (User Stories 24 and 37, Product Backlog Item 20).** Typing the secret trigger phrase (or double tapping the hidden gesture in Daily Digest) opens the PIN or phone biometric/lock screen. Supports 4 to 6 digit PINs plus biometrics while keeping the PIN as a backup.
- **Password Recovery for Encrypted Backups (User Story 25).** Uses OPAQUE password recovery (`@serenity-kit/opaque`), backed by a 5 try limit and safe two step password changes. On a new phone, enrolled users can recover access to encrypted files and chats. The OPAQUE recovery service verifies the recovery exchange without receiving the plaintext password. Firebase Authentication handles sign-in separately.
- **Quick Exit and Auto Lock (User Story 26, Product Backlog Item 1).** The floating **Quick Exit** button clears in memory session data, ends active voice calls, cancels pending tasks, and jumps straight back to the cover app. Leaving the app or staying idle (with a 15 second warning) locks automatically.
- **Screenshot and Recording Blocking (User Story 22).** Per account `ScreenCapturePreferences` turns on `FLAG_SECURE`, hides recent app previews, hides screen reader access during blackout overlays, and listens for Android 14/15 screenshot and screen recording events.
- **Activity History (User Story 35, Product Backlog Item 9).** Logs wrong PIN attempts, trigger opens, settings changes, and screen capture alerts with search and date filters. Five wrong PIN tries in a row lock entry and return to the cover.

---

## 2. Safety Plans, Notes and Encrypted Files

- **Primary and Backup Safety Plans (User Stories 9 and 10, Product Backlog Item 3).** Pre filled from onboarding answers, with primary and backup plans, editable checklists, quick grab lists, and notes.
- **Offline Saving and Sync (User Stories 4 and 5, Product Backlog Items 8 and 16).** Notes, safety plans, chats, and file uploads save locally first in `EncryptedVault` and WorkManager queues (`MessageSendWorker`, `MediaUploadWorker`, `SafetyPlanSyncWorker`) when offline and sync automatically when back online, showing merge choices if staff edited at the same time.
- **Private Notes and Incidents (User Story 41, Product Backlog Items 17 and 21).** Keep style private notes and dated incident logs with search, filter (`All`, `Notes`, `Incidents`), sort (`Newest` or `Oldest`), pinning, edit history, trash with undo, and map pins using the map picker, GPS, or Geoapify search.
- **Encrypted Documents and Camera (User Story 3, Product Backlog Items 14, 15, and 22).** Upload files and media up to 250 MiB with AES-GCM encryption and Cloudflare R2 transfers, take photos or videos inside the app via CameraX without saving to the public gallery, view blurred or decrypted previews, open images, PDFs, audio, and video, and save copies when needed.
- **Sharing and Access Removal (User Story 15, Product Backlog Item 12).** Share safety plans, files, notes, or incidents with chosen Safe Contacts and remove their access anytime with one tap.
- **Canadian Hotlines Directory (User Story 16, Product Backlog Item 13).** Browse built in Canadian crisis lines and shelters filtered by province or territory, city, service type, or phone number, save favorites, call directly, or run a one time GPS search without changing the saved address.
- **Interactive Walkthrough (User Stories 17 and 18).** Step by step app tour with a clickable table of contents, practice sandboxes, and direct links into live tools.

---

## 3. Contacts, Chat, Calls, Location and Emergency Alerts

- **Trusted Contacts and 48 Hour Invites (User Story 36, Product Backlog Item 10).** Search exact usernames, send or answer friend requests, and create, refresh, or claim 48 hour friend invite codes (`friendInviteCreate`, `friendInviteClaim`).
- **Encrypted Chats, Voice Notes and Voice Calls (User Story 6, Product Backlog Item 6).** Direct and group chats with per device wrapped room keys, message search, unsending your own messages, archiving chats, per contact private notes, encrypted voice notes, and LiveKit voice calls through `VoipManager`.
- **Staff Help and Consultations (User Story 27, Product Backlog Item 18).** Request a safety plan review or live Staff chat from the dashboard, add accepted friends to chats or tickets, or escalate chats to Admins.
- **Live Location Sharing (User Stories 7, 8, and 14, Product Backlog Item 7).** Share live encrypted GPS coordinates and movement trails with chosen contacts (add/remove people or stop anytime), view shared locations on Mapbox maps, and open turn by turn directions.
- **Emergency Alert and Encrypted PDF (User Stories 23 and 38).** Build and encrypt an emergency report PDF with profile details and current location, upload it, alert active Admins via push notification and opt in email, and show a harmless confirmation on the cover screen.

---

## 4. Safe Contact Role ("Trusted Partner")

- **Safe Contact Setup.** Sign up as a Safe Contact with a shorter setup flow and no cover app.
- **Encrypted Messaging and Calls (User Stories 54 and 55).** Accept friend requests or 48 hour invite codes and send encrypted direct messages, group messages, voice notes, and voice calls.
- **Shared Content Viewer (User Story 58).** View safety plans, files, notes, and incidents shared by connected Users. After the owner revokes a file grant, the server denies new download tickets unless another grant applies. Offline devices apply revocation when they reconnect or their access lease expires. Previously decrypted copies cannot be recalled.
- **Location Sharing and Directions (User Stories 56, 57, and 59).** See a connected User's live or last known shared location on the map, open directions, share location back, and use personal private notes, files, hotlines, and the tour.

---

## 5. Staff and Administrator Roles ("Olive Tree" Workspace)

- **Staff Availability and Consultations (User Stories 42 and 43).** Staff toggle *Available for new requests* so new safety plan tickets go automatically to available staff with the fewest open requests. Staff review and edit assigned safety plans together with users and mark consultations done.
- **Support Ticket Inbox and Escalation.** Reply to assigned support chats, open shared files, close resolved tickets, or escalate hard cases with **Request admin help** (`Needs admin`).
- **Admin Dashboard and Accounts (User Story 52, Product Backlog Item 19).** Live user counts by role, open and closed ticket totals, account search and setup filters, creating staff/admin accounts with temporary passwords, and fast parallel account deletion (`adminDeleteAccount`).
- **Staff Workloads and Consultation Queues.** Check open and finished counts per staff member and browse **Assigned to staff** and **Waiting for staff** safety plan queues.
- **Emergency Response Center and Live Map (User Stories 45, 46, and 47).** Get real time popup alerts for new emergencies, filter **Active** vs. **Resolved** alerts, decrypt and read the emergency PDF report, view `adminLiveLocations` on the map, and mark alerts resolved or reopen them.

---

## 6. Appearance, Updates and Permissions

- **Themes, Contrast and Reduced Motion.** Light, Charcoal Dark, and System themes (with a pull chain theme toggle), checked against WCAG/APCA readability rules, horizontal shake feedback with haptics on bad inputs, and fewer animations when system reduced motion is on.
- **In App Updater and Permissions.** Checks `latest.json` on unmetered networks, verifies APK checksums and signatures, and gives clear controls for Camera, Microphone, Location, Background Location, Notifications, Calls, Activity Recognition, and Health Connect.
- **Neutral Lock Screen Notifications.** Disguised notification titles and neutral wording (`Open the app to view your updates.`) hide sensitive details on lock screens (`CoverNotificationIdentity`).

---

## 7. Performance, Security and Reliability

- **Fast Local Loading.** Private screens load cached profiles, notes, safety plans, and conversation lists directly from encrypted phone storage (`EncryptedVault`, `OfflineMediaCache`, `ChatCacheStore`) without waiting on the network.
- **Reliable Offline Sync.** Writing notes, editing safety plans, queuing messages, and uploading encrypted files all work offline via WorkManager (`MessageSendWorker`, `MediaUploadWorker`, `SafetyPlanSyncWorker`, `PriorityReconciliationWorker`) and finish automatically once connected.
- **End to End Encryption.** Sensitive text, safety plans, messages, and R2 media files are encrypted on the phone with AES-GCM before upload, using per device wrapped keys protected by Android Keystore and OPAQUE recovery.
- **Server Enforced Rules.** Firebase Authentication identifies the caller, App Check attests the calling app, and Firestore rules, Realtime Database rules, Storage rules, and Cloud Functions enforce permissions using role claims (`USER`, `SAFE_CONTACT`, `STAFF`, `ADMIN`) and sharing lists.
- **Accessibility and Languages.** Screen reader focus order, high contrast colors, haptics, reduced motion, and five languages (`English`, `French`, `Spanish`, `Arabic`, `Simplified Chinese`) are covered by automated tests.

---

## 8. User Experience & App Screenshots

Screens from the Android app grouped by role and feature. Click any image to open it full size.

### Cover Apps, Welcome, and Unlock

#### Olive Fitness Cover

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/olive-fitness.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/olive-fitness.png" alt="Olive Fitness cover home screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Olive Fitness Cover</span><span class="screenshot-desc">Daily summary, calorie and step goals, and quick tabs.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/olive-fitness-activity.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/olive-fitness-activity.png" alt="Olive Fitness activity tracking screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Olive Fitness Activity</span><span class="screenshot-desc">Step goals, workout logs, and active minutes inside the fitness cover.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/olive-fitness-nutrition.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/olive-fitness-nutrition.png" alt="Olive Fitness nutrition logging screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Olive Fitness Nutrition</span><span class="screenshot-desc">Meal logging, daily calorie targets, and macro breakdowns.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/olive-fitness-ai.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/olive-fitness-ai.png" alt="Olive Fitness AI Coach chat" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Olive Fitness AI Coach</span><span class="screenshot-desc">Workout and nutrition questions and answers inside the fitness cover.</span></figcaption>
  </figure>
</div>

#### Daily Digest Cover

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/daily-digest.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/daily-digest.png" alt="Daily Digest news cover" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Daily Digest Cover</span><span class="screenshot-desc">Local and world news reader with search bar trigger entry.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/daily-digest-saved.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/daily-digest-saved.png" alt="Daily Digest saved articles screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Daily Digest Saved</span><span class="screenshot-desc">Bookmarked stories stored locally inside the news cover app.</span></figcaption>
  </figure>
</div>

#### Welcome, Sign In, and Unlock

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/welcome-screen.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/welcome-screen.png" alt="Olive Branch welcome and account type selection screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Welcome and Role Selection</span><span class="screenshot-desc">Choose an account type before creating an account or signing in.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/onboarding-step.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/onboarding-step.png" alt="Olive Branch account creation step 1 with branch progress tracker" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Account Onboarding</span><span class="screenshot-desc">Step 1 of 6 account creation with username rules, password checks, and branch tracker.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/login-screen.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/login-screen.png" alt="Olive Branch username and password sign in screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Account Sign In</span><span class="screenshot-desc">Username and password sign in form with step tracker and Quick Exit.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/pin-unlock.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/pin-unlock.png" alt="PIN unlock gate with Quick Exit" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">PIN Unlock Screen</span><span class="screenshot-desc">Protected entry keypad with top right Quick Exit button.</span></figcaption>
  </figure>
</div>

### User Role (Olive Branch Workspace)

#### Core Safety Workspace

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/safe-home.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/safe-home.png" alt="Olive Branch User workspace home" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">User Workspace Home</span><span class="screenshot-desc">Quick Exit bar, private camera shortcut, and private tools.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/safety-plan.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/safety-plan.png" alt="Safety plan checklists and upload buttons" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Safety Plan</span><span class="screenshot-desc">Primary and backup checklists, quick grab list, and document uploads.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/notes-incidents.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/notes-incidents.png" alt="Private notes and incident log" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Notes and Incidents</span><span class="screenshot-desc">Searchable private notes, dated incident logs, and edit history.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/documents.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/documents.png" alt="Encrypted documents vault with blurred PDF previews" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Encrypted Documents</span><span class="screenshot-desc">Blurred local previews, evidence flags, sharing, and offline retention.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/live-map.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/live-map.png" alt="Live location sharing Mapbox map" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Live Location Map</span><span class="screenshot-desc">Mapbox live coordinates and saved safe places filter.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/walkthrough.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/walkthrough.png" alt="Interactive walkthrough table of contents" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Interactive Walkthrough</span><span class="screenshot-desc">Guided tour table of contents jumping into live screens.</span></figcaption>
  </figure>
</div>

#### Messaging, Calls, and Support

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/encrypted-chat.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/encrypted-chat.png" alt="Encrypted conversation with attachments and voice button" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Encrypted Chat</span><span class="screenshot-desc">End to end encrypted chat with attachments, voice notes, and calling.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/voice-call.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/voice-call.png" alt="Active LiveKit VoIP voice call screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">LiveKit Voice Call</span><span class="screenshot-desc">Active voice call with live timer, mute, speaker, and Quick Exit.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/support-ticket.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/support-ticket.png" alt="Support ticket conversation with staff" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Support Ticket Chat</span><span class="screenshot-desc">Numbered support conversation connected to organization staff.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/hotlines.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/hotlines.png" alt="Canadian crisis hotlines and shelters directory" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Hotlines Directory</span><span class="screenshot-desc">Searchable Canadian crisis lines with province and 24/7 filters.</span></figcaption>
  </figure>
</div>

#### Settings, Privacy, and Recovery

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/settings-light.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/settings-light.png" alt="Settings screen in Light mode with pull chain theme toggle" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Settings and Light Theme</span><span class="screenshot-desc">Cover switcher, unlock method, and pull chain theme toggle.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/user-profile.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/user-profile.png" alt="User profile and identity details screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">User Profile</span><span class="screenshot-desc">Signed in account details, cover mode, and role summary.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/user-activity.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/user-activity.png" alt="User activity history screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Activity History</span><span class="screenshot-desc">Recent workspace events and security audit trail entries.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/user-privacy.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/user-privacy.png" alt="User privacy controls screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Privacy Controls</span><span class="screenshot-desc">Screen lock timeout, blurred previews, and discreet unlock rules.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/user-password.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/user-password.png" alt="Password and OPAQUE recovery settings screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Password and Recovery</span><span class="screenshot-desc">Password updates and OPAQUE encrypted key recovery setup.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/user-permissions.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/user-permissions.png" alt="Android app permissions status screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">App Permissions</span><span class="screenshot-desc">Camera, microphone, location, and notification permission status.</span></figcaption>
  </figure>
</div>

### Safe Contact Role

#### Shared Safety Tools

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/safecontact-home.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/safecontact-home.png" alt="Safe Contact dashboard in Olive Branch" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Safe Contact Dashboard</span><span class="screenshot-desc">Trusted contact view with Map view, shared plans, files, and chats.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/safecontact-plan.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/safecontact-plan.png" alt="Safe Contact shared safety plan screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Shared Safety Plans</span><span class="screenshot-desc">Safety plans shared by connected users for quick support reference.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/safecontact-documents.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/safecontact-documents.png" alt="Safe Contact documents screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Safe Contact Documents</span><span class="screenshot-desc">Personal encrypted storage and documents shared with this contact.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/safecontact-map.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/safecontact-map.png" alt="Safe Contact Mapbox location and navigation view" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Safe Contact Map View</span><span class="screenshot-desc">Shared Mapbox location view with route lookup and saved place toggle.</span></figcaption>
  </figure>
</div>

#### Messages, Notes, and Settings

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/safecontact-messages.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/safecontact-messages.png" alt="Safe Contact friends and messages screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Friends and Messages</span><span class="screenshot-desc">Invite code claiming, friend requests, DM threads, and ticket chats.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/safecontact-notes.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/safecontact-notes.png" alt="Safe Contact private notes and incidents screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Safe Contact Notes</span><span class="screenshot-desc">Private notes and incident records inside the Safe Contact workspace.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/safecontact-settings.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/safecontact-settings.png" alt="Safe Contact settings screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Safe Contact Settings</span><span class="screenshot-desc">Cover disguise, unlock method, and privacy controls for safe contacts.</span></figcaption>
  </figure>
</div>

### Staff Portal (Olive Tree)

#### Consultations, Support, and Live Map

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/staff-home.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/staff-home.png" alt="Olive Tree Staff portal dashboard" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Staff Dashboard</span><span class="screenshot-desc">Quick access to assigned safety plans, support chats, and live map.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/staff-consultations.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/staff-consultations.png" alt="Staff safety plan consultations screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Safety Plan Consultations</span><span class="screenshot-desc">Availability toggle and assigned user safety plan list.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/staff-inbox.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/staff-inbox.png" alt="Staff support ticket inbox" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Support Inbox</span><span class="screenshot-desc">Filtered tabs for Plan Consults, active Support tickets, and Need Admins.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/staff-ticket-chat.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/staff-ticket-chat.png" alt="Staff decrypted support ticket conversation" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Assigned Ticket Chat</span><span class="screenshot-desc">Decrypted support ticket thread handled by an Olive Tree staff member.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/staff-map.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/staff-map.png" alt="Staff organization live Mapbox map" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Staff Live Map</span><span class="screenshot-desc">Organization Mapbox map displaying shared user locations and status.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/staff-settings.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/staff-settings.png" alt="Staff portal settings screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Staff Settings</span><span class="screenshot-desc">Cover disguise, security preferences, and account controls for staff.</span></figcaption>
  </figure>
</div>

### Administrator Portal (Olive Tree)

#### Accounts, Workloads, and Escalations

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/admin-home.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/admin-home.png" alt="Olive Tree Admin panel dashboard" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Admin Dashboard</span><span class="screenshot-desc">Live role and ticket metrics, emergency center, accounts, and staff queues.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/admin-accounts.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/admin-accounts.png" alt="Admin managed accounts screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Managed Accounts</span><span class="screenshot-desc">Role grouped accounts with search, setup filters, creation, and deletion.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/admin-create-account.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/admin-create-account.png" alt="Admin create staff or admin account form" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Create Staff Account</span><span class="screenshot-desc">Provisioning form for new Olive Tree staff and administrator logins.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/admin-consultations.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/admin-consultations.png" alt="Admin safety plan consultations overview" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Admin Consultations</span><span class="screenshot-desc">Organization wide safety plan consultation assignments and status.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/admin-workloads.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/admin-workloads.png" alt="Admin staff workloads management screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Staff Workloads</span><span class="screenshot-desc">Per staff counts for open and completed safety plans and support chats.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/admin-escalations.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/admin-escalations.png" alt="Admin escalated tickets queue screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Escalated Tickets</span><span class="screenshot-desc">Support conversations flagged for administrator review and response.</span></figcaption>
  </figure>
</div>

#### Emergency Response and Controls

<div class="screenshot-grid">
  <figure class="screenshot-card">
    <a href="./assets/screenshots/admin-emergency-popup.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/admin-emergency-popup.png" alt="Admin real time emergency alert popup with live map" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Emergency Alert Popup</span><span class="screenshot-desc">Real time alert modal with live Mapbox coordinates and response actions.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/admin-emergency.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/admin-emergency.png" alt="Admin Emergency Response Center active queue" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Emergency Response Center</span><span class="screenshot-desc">Active and resolved alert queues with encrypted PDF reports and live tracking.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/admin-map.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/admin-map.png" alt="Admin organization live Mapbox map" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Admin Live Map</span><span class="screenshot-desc">Organization wide Mapbox map tracking active users and alerts.</span></figcaption>
  </figure>
  <figure class="screenshot-card">
    <a href="./assets/screenshots/admin-settings.png" target="_blank" rel="noopener noreferrer"><img src="./assets/screenshots/admin-settings.png" alt="Admin portal settings screen" loading="lazy" /></a>
    <figcaption class="screenshot-caption"><span class="screenshot-title">Admin Settings</span><span class="screenshot-desc">Administrator security controls, cover app toggle, and account options.</span></figcaption>
  </figure>
</div>
