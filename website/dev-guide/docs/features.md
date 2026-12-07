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
- **Password Recovery for Encrypted Backups (User Story 25).** Uses OPAQUE password recovery (`@serenity-kit/opaque`) so users can recover encrypted files and chats on a new phone without sending their plaintext password to the server, backed by a 5 try limit and safe two step password changes.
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
- **Shared Content Viewer (User Story 58).** View safety plans, files, notes, and incidents shared by connected Users (access stops right away if the owner removes them).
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
