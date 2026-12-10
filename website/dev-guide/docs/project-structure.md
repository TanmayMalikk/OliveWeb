# Code Layout and Modules

Olive Branch uses a layered MVVM and controller setup on Android backed by stateless Firebase Cloud Functions and a separate Node.js voice call service.

---

## Code Layers and Boundaries

### Android Layer Rules (`:checkArchitecture`)

UI screens never import storage or network code directly. The `:checkArchitecture` Gradle check enforces these folder boundaries on every build.

| Layer | Main Files & Folders | What It Handles |
| --- | --- | --- |
| **Activity & App Shell** | `OliveActivity`, `OliveRoot`, `CoverLauncher` | Hosts Compose screens, `FLAG_SECURE` screen protection, biometric or PIN prompts, home screen icon switching, and runtime permissions. |
| **State & Controllers** | `SessionViewModel`, `ui/session/` | Holds `StateFlow` state and hands user actions off to focused controllers for accounts, navigation, messaging, safety plans, sharing, and admin tools. |
| **UI Screens** | `ui/covers/`, `ui/users/` | Role based Compose screens for cover apps, Users, Safe Contacts, Staff, and Admins. Calls controllers instead of touching repositories directly. |
| **Data & Security** | `data/`, `security/` | Repositories and `EncryptedVault` owning Firebase calls, Cloudflare R2 media uploads, Android Keystore keys, and input checks. |

### Main Subsystems

| Subsystem | What It Handles |
| --- | --- |
| **Login & Lock Gate** | Firebase Auth, 4 to 6 digit PIN and Android Keystore checks, OPAQUE account recovery, and idle auto lock. |
| **Disguises & Routing** | Active cover UI (**Olive Fitness** or **Daily Digest**), secret trigger phrase or gesture detection, and launcher aliases (`.FitnessLauncher`, `.NewsLauncher`, `.BranchLauncher`, `.TreeLauncher`). |
| **Local Vault & Media Storage** | `EncryptedVault`, on phone image and video shrinking, WorkManager offline sync queues, and Cloudflare R2 encrypted uploads. |
| **Encrypted Messaging & Support** | Encrypted Firestore chats (`DIRECT`, `GROUP`, `SUPPORT`), voice notes, LiveKit voice calls, and Safe Contact sharing. |

### Backend & VoIP Services

| Service | Folder | What It Handles |
| --- | --- | --- |
| **Cloud Functions** | `functions/src/` | Server tasks exported through `functions/index.js`, creating and deleting accounts, custom role claims, ticket numbers, consultation assignment, R2 upload and download links, OPAQUE recovery, emergency PDF alerts, emails, fitness helpers, and Stripe billing. |
| **VoIP Signaling API** | `website/voip-library/` | Standalone Node.js server that checks Firebase login tokens, updates call state in Realtime Database, sends FCM invites, and creates 1 hour LiveKit room tokens. |

> See [UML Diagrams](#/uml-diagrams) and [Database Schema & ERD](#/database-erd) for charts and database collections, and [Android App Classes & Functions](#/android-api) and [Backend & VoIP Classes & Functions](#/backend-api) for the full code reference.

---

## Main Inputs and Outputs

| Feature | Inputs | What Happens & Outputs |
| --- | --- | --- |
| **Account & Setup** | Role, username, password, DOB, language, address, optional contacts, email consent, trigger phrase, PIN, and intake answers. | Creates a local `EncryptedVault` or Firebase account, builds primary and backup safety plans, and opens the chosen cover or workspace. |
| **Cover Apps** | Food logs, barcodes, GPS workouts, Health Connect sync, AI coach prompts, news tabs, bookmarks, trigger phrase, or double tap gesture. | Runs **Olive Fitness** or **Daily Digest**. Matching the trigger hash opens the PIN screen without saving the trigger word in history. |
| **Private Lock Screen** | Trigger entry, 4 to 6 digit PIN or biometric prompt, Quick Exit tap, idle timer, app backgrounding, or screenshot/recording alert. | Unlocks `EncryptedVault` into the safe workspace, or wipes in memory state, ends active voice calls, blanks recents, and logs failed PIN or capture alerts. |
| **Safety Plans, Notes & Files** | Checklist edits, notes/incidents, Geoapify or Mapbox coordinates, and picked or CameraX photos and videos. | Encrypts data locally with AES-GCM, queues WorkManager sync and compression jobs, uploads ciphertext to R2, saves metadata in Firestore, and decrypts previews in isolated `FileProvider` storage. |
| **Friends, Chat & Calls** | Exact username search, 48 hour invite codes, messages, voice notes, shared files, and call buttons. | Updates `friendRequests` and `friendships`, wraps per device room keys, sends encrypted messages and FCM alerts, and joins LiveKit voice rooms. |
| **Olive Tree (Staff / Admin)** | Availability toggle, consultation edits, support replies, admin escalation, account create/delete, and emergency resolve/reopen actions. | Picks available staff with fewest open tickets, merges consultation edits, deletes allowed accounts in parallel, tracks `adminLiveLocations`, and decrypts emergency PDFs. |

---

## Color Palette (`Theme.kt`)

The Olive Branch Android app defines its Material 3 light and dark appearance tokens in `app/src/main/java/com/olive/app/ui/shared/Theme.kt`.

### OliveLight (Default Light Mode)

<div class="palette-grid">
  <div class="palette-card"><div class="palette-chip" style="background:#253322"></div><div class="palette-info"><span class="palette-name">Ink</span><span class="palette-hex">#253322</span><span class="palette-usage">Primary headings, body text, and high contrast icons</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#354E2C"></div><div class="palette-info"><span class="palette-name">OliveGreen</span><span class="palette-hex">#354E2C</span><span class="palette-usage">Primary brand actions, active indicators, and sent chat bubbles</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#39492D"></div><div class="palette-info"><span class="palette-name">Muted</span><span class="palette-hex">#39492D</span><span class="palette-usage">Secondary labels and subtle descriptions</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#D6D9CD"></div><div class="palette-info"><span class="palette-name">SoftGray</span><span class="palette-hex">#D6D9CD</span><span class="palette-usage">Dividers and inactive borders</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#CDE0C3"></div><div class="palette-info"><span class="palette-name">SageGreen</span><span class="palette-hex">#CDE0C3</span><span class="palette-usage">Selected containers and accent washes</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#DBE8D4"></div><div class="palette-info"><span class="palette-name">LightSage</span><span class="palette-hex">#DBE8D4</span><span class="palette-usage">Secondary card highlights</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#E3EEDB"></div><div class="palette-info"><span class="palette-name">PaleOlive</span><span class="palette-hex">#E3EEDB</span><span class="palette-usage">Soft surface accents and tonal fills</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#EEF2E8"></div><div class="palette-info"><span class="palette-name">WarmWhite</span><span class="palette-hex">#EEF2E8</span><span class="palette-usage">Elevated neutral cards and incoming chat bubbles</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#FAF9F5"></div><div class="palette-info"><span class="palette-name">Cream</span><span class="palette-hex">#FAF9F5</span><span class="palette-usage">Default app canvas background</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#FFFFFF"></div><div class="palette-info"><span class="palette-name">Paper</span><span class="palette-hex">#FFFFFF</span><span class="palette-usage">Clean content surfaces and input fields</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#7A221E"></div><div class="palette-info"><span class="palette-name">OliveError</span><span class="palette-hex">#7A221E</span><span class="palette-usage">Validation error text and destructive indicators</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#FFE8E5"></div><div class="palette-info"><span class="palette-name">OliveErrorContainer</span><span class="palette-hex">#FFE8E5</span><span class="palette-usage">Error banner and warning container backgrounds</span></div></div>
</div>

### Charcoal Dark (Dark Mode)

<div class="palette-grid">
  <div class="palette-card"><div class="palette-chip" style="background:#17181A"></div><div class="palette-info"><span class="palette-name">DarkBackground</span><span class="palette-hex">#17181A</span><span class="palette-usage">Default dark canvas and scaffold surface</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#202225"></div><div class="palette-info"><span class="palette-name">DarkSurface</span><span class="palette-hex">#202225</span><span class="palette-usage">Elevated cards and modal containers</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#B4D5A1"></div><div class="palette-info"><span class="palette-name">DarkPrimary</span><span class="palette-hex">#B4D5A1</span><span class="palette-usage">Primary interactive accents and highlights</span></div></div>
  <div class="palette-card"><div class="palette-chip" style="background:#ECEDEE"></div><div class="palette-info"><span class="palette-name">DarkInk</span><span class="palette-hex">#ECEDEE</span><span class="palette-usage">Primary dark mode headings and body text</span></div></div>
</div>

---

## Safety Notes and Known Limits

- **Physical Safety Model.** Risk of serious harm often rises both while planning to leave an abusive home and for up to two years afterward. The app avoids saving plaintext photos or videos to the phone gallery, returns to a disguised cover screen on Quick Exit or app switch, and logs failed PIN tries and screen capture alerts locally so the user knows.
- **On Device Encryption & Key Formats.** Vault files, chat text, and private notes/incidents use local AES-256-GCM encryption with a random `12` byte IV and `16` byte authentication tag (`IV || ciphertext || tag`). Private RSA keys stay inside Android Keystore and cannot be exported, while the key reader handles `SHA-256/MGF1-SHA-1`, `SHA-256/MGF1-SHA-256`, and legacy `SHA-1/MGF1-SHA-1` wrappers.
- **Shrinking Photos and Videos on Phone.** Before encryption, `OnDeviceMediaPreprocessor` resizes images up to `2048 px` (keeping PNG transparency) and converts video to H.264/AAC MP4 up to `1920 x 1080` at `30 fps` and `10 Mbps`, keeping temporary files in app private no backup storage until they are deleted.
- **Sharing, Leaving Groups & File Access.** Client side encryption protects stored Firestore items and Cloudflare R2 files, and removing a Safe Contact or closing a Staff consultation deletes their wrapped keys. However, conversation removal alone does not guarantee file revocation. The backend checks `files/{fileId}.allowed_users` before issuing a new download ticket, a previously issued URL has its own expiry, and previously decrypted copies cannot be recalled. Leaving a group chat removes the member and their device room keys (passing ownership or closing an empty chat), though it does not rotate future room text keys.
- **Non E2EE Backend Data.** Account profile and history JSON (`accounts/{uid}/profile.json` and `accounts/{uid}/history/*`) can be read by our trusted backend, and the Olive Fitness AI coach sends questions and fitness context to Cloud Functions and Gemini.
- **Password Recovery Limits.** Enrolling OPAQUE password recovery (`opaqueRecovery.js`) verifies the recovery exchange without receiving the plaintext password or raw recovery keys, while Firebase Authentication handles sign-in separately. It locks unlock attempts after `5` tries in `15` minutes (`5` minute single use sessions), and uses a two step update (`15` minute window for stale edits) so losing connection mid password change does not lock out backups.

---

## Top Level Repository Modules

| Path | Language / Stack | Purpose |
| --- | --- | --- |
| `app/` | Kotlin, Jetpack Compose | Android mobile app (covers, User/Safe Contact/Staff/Admin workspaces, security, media, location, VoIP) |
| `functions/` | Node.js 22, Firebase Admin SDK, AWS S3 SDK, Stripe | Firebase Cloud Functions for auth claims, R2 media tickets, OPAQUE recovery, safety plans, support tickets, emails, and fitness AI |
| `firebase/` | Firestore/RTDB/Storage Rules, Node test | Server authorization rules, indexes, emulator config, and rule test suites |
| `website/voip-library/` | Node.js, Firebase Admin, LiveKit SDK | Firebase authenticated VoIP signaling and LiveKit token service |
| `website/dev-guide/` | HTML, CSS, Vanilla JS, Markdown | This developer guide website |
| `scripts/` | PowerShell, Python, Node | Release signing/publishing, combined test script (`Test-All.ps1`), coverage checks, and HTML coverage report |
| `docs/` | Markdown | Internal guides for testing, distribution, recovery, appearance, and load testing |

---

## Android Package Layout (`app/src/main/java/com/olive/app/`)

See [Android App Classes & Functions](#/android-api) for the complete per file class and function breakdown.

### UI and Session Packages (`ui/`)

| Package | Responsibility |
| --- | --- |
| `ui/covers/` | Shared cover switching and launcher alias selection (`CoverLauncher`) |
| `ui/covers/fitness/` | **Olive Fitness** cover screens, nutrition, workouts, vitals, charts, Health Connect, and AI coach |
| `ui/covers/news/` | **Daily Digest** news feed, article reader, bookmarks, and trigger interception |
| `ui/session/` | Session runtime state and domain controllers for account, navigation, messaging, safety, sharing, and admin |
| `ui/shared/` | Shared Olive design system, themes, localization, form shake feedback, and branch animations |
| `ui/users/shared/` | Cross role auth/PIN entry, CameraX capture, encrypted chat/VoIP screens, app navigation, onboarding, safety plans, and walkthrough |
| `ui/users/user/` | Primary User workspaces, settings/recovery, dashboard, encrypted documents/PDF alerts, Mapbox live location, and notes/incidents |
| `ui/users/safecontact/` | Safe Contact dashboard and shared content viewer |
| `ui/users/staff/` | Olive Tree Staff portal, support inbox, and safety plan consultations |
| `ui/users/admin/` | Olive Tree Administrator portal, managed accounts, staff workloads, and emergency response center |

### Data, Security, Location, and Notification Packages

| Package | Responsibility |
| --- | --- |
| `data/account/` | Firebase and local account repositories, keyset envelopes, OPAQUE recovery, and activity history |
| `data/location/` | Location repositories, map point models, saved places, and Geoapify/Mapbox helpers |
| `data/media/` | WorkManager background uploads, image/video compression, and Cloudflare R2 transfers |
| `data/messaging/` | Encrypted chat repository, message queue worker, FCM messaging service, and LiveKit VoIP manager |
| `data/network/` | Installation ID persistence and network connectivity helpers |
| `data/news/` | Daily Digest RSS/article fetching and offline news cache |
| `data/safety/` | Safety plan, document, secure sharing, and emergency PDF report repositories |
| `data/sync/` | Offline queue reconciliation and sync invalidation observers |
| `data/update/` | In app APK manifest polling, SHA-256 checksum verification, and installer launch |
| `location/` | Foreground services for User (`LiveLocationService`) and Administrator (`AdminLocationService`) tracking |
| `notification/` | Neutral lock screen notifications, cover identities, and update reminders |
| `security/` | `EncryptedVault`, Android Keystore AES-GCM, device lock, OPAQUE envelopes, and screen capture flags |

---

## Naming & Code Conventions

- **Kotlin source files.** `PascalCase.kt` (such as `SessionViewModel.kt`, `LocalNotificationEventHandler.kt`).
- **Android XML resources.** `snake_case.xml` (such as `safe_contact.xml`, `ui_text_1.xml`, `fitness_cover.xml`).
- **Cloud Functions and VoIP Modules.** Feature scoped CommonJS modules under `functions/src/` re exported with stable names in `functions/index.js`, and modular handlers under `website/voip-library/src/`.
