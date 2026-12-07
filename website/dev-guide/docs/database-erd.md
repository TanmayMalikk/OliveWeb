# Database Schema & Entity Relationship Diagram (ERD)

Olive Branch keeps data across four places, **Cloud Firestore** (accounts, encrypted keys, chats, safety plans, and sharing lists), **Firebase Realtime Database** (live locations and voice call status), **Firebase Storage and Cloudflare R2** (profiles, history, encrypted media files, and release APKs), and **Phone Encrypted Storage** (`EncryptedVault` backed by Android Keystore).

---

## Entity Relationship Diagram (Cloud Firestore & Realtime Database)

```mermaid
erDiagram
    USERS ||--o| ACCOUNT_KEYSETS : "owns ARK envelope"
    USERS ||--o| ACCOUNT_KEY_DIRECTORIES : "publishes public wrapping keys"
    USERS ||--o| ACCOUNT_RECOVERY_OPAQUE : "enrolls OPAQUE record"
    USERS ||--o| ACCOUNT_SYNC : "tracks monotonic revision"
    USERS ||--o| MESSAGE_DIRECTORY : "maps username to UID"
    USERS ||--o| SAFETY_PLANS : "owns primary & backup plan"
    USERS ||--o{ PRIVATE_ENTRIES : "owns encrypted notes & incidents"
    USERS ||--o{ FILES : "owns encrypted media metadata"
    USERS ||--o{ EMERGENCY_REPORTS : "triggers emergency alert"
    USERS ||--o{ FITNESS_ENTRIES : "logs cover fitness data"
    USERS ||--o| LIVE_LOCATION_SESSIONS : "starts live sharing"

    MESSAGE_DIRECTORY ||--o{ DIRECTORY_DEVICES : "registers per-device E2EE keys"
    FILES ||--o| MEDIA_ACCESS_KEYS : "stores wrapped DEKs"
    FILES ||--o| MEDIA_UPLOADS : "tracks R2 multipart job"

    USERS ||--o{ FRIEND_REQUESTS : "sends or receives"
    USERS ||--o{ FRIENDSHIPS : "connects accepted peers"
    FRIENDSHIPS ||--o{ FRIEND_LISTS : "denormalizes peer view"
    USERS ||--o| FRIEND_INVITE_OWNERS : "creates 48h invite code"

    CONVERSATIONS ||--o{ MESSAGES : "contains encrypted messages"
    CONVERSATIONS ||--o{ DEVICE_KEYS : "stores per-device room keys"
    CONVERSATIONS ||--o{ MEMBERSHIP_EVENTS : "audits participant changes"
    SAFETY_PLANS ||--o| CONVERSATIONS : "links consultation ticket"

    USERS ||--o| RTDB_LIVE_LOCATIONS : "publishes encrypted coordinates"
    RTDB_LIVE_LOCATIONS ||--o{ RTDB_TRAILS : "appends encrypted trail points"
    USERS ||--o| RTDB_ADMIN_LOCATIONS : "shares org live coords"
    USERS ||--o{ RTDB_CALLS : "initiates or joins VoIP call"

    USERS {
        string uid PK
        string username
        string role
        string email
        boolean disabled
        boolean staffAvailable
    }
    SAFETY_PLANS {
        string ownerUid PK
        string assignedStaffUid
        string consultationStatus
        number ticketNumber
        map sharedWith
        string ciphertext
    }
    CONVERSATIONS {
        string conversationId PK
        string type
        string ownerUid FK
        string staffUid FK
        string adminUid FK
        number ticketNumber
        string[] participantIds
        number closedAt
    }
    MESSAGES {
        string messageId PK
        string senderUid FK
        string ciphertext
        boolean deleted
        number clientSentAt
    }
    FILES {
        string fileId PK
        string ownerUid FK
        string r2ObjectKey
        string ciphertextSha256
        number ciphertextSize
        string[] allowed_users
        boolean evidence
    }
    PRIVATE_ENTRIES {
        string entryId PK
        string ownerUid FK
        string kind
        string ciphertext
        string[] allowed_users
    }
    EMERGENCY_REPORTS {
        string id PK
        string ownerUid FK
        string fileId FK
        string status
        string resolvedByUid
        number createdAt
    }
```

---

## 1. Cloud Firestore Collections (`firebase/firestore.rules`)

All Firestore collections are protected by a default deny catch all rule (`match /{document=**} { allow read, write: if false; }`). Staff and administrator permissions check server managed Firebase Auth custom claims (`request.auth.token.role`).

### Identity, Keys and Recovery Collections

| Collection / Path | Key / Document ID | Purpose & Access Control |
| --- | --- | --- |
| `users/{uid}` | Firebase `uid` | Account directory summary (`username`, `role`, `disabled`, `staffAvailable`, setup status). Owner readable. Bounded field updates. Role and protected status enforced on the server. |
| `accountKeysets/{uid}` | `uid` | Owner only Account Recovery Key (ARK) encrypted envelope (`3072`-bit / AES-GCM keyset). |
| `accountKeyDirectories/{uid}` | `uid` | Public wrapping keys exposed for exact UID lookups without allowing collection listing. |
| `accountRecoveryOpaqueRecords/{uid}` | `uid` | Server side OPAQUE registration record and recovery envelope. Readable/writable only by Cloud Functions. |
| `accountRecoveryOpaqueSessions/{sessionId}` | `sessionId` | Single use OPAQUE unlock session record with a `5` minute TTL. Server only via Cloud Functions. |
| `accountRecoveryOpaqueThrottle/{uid}` | `uid` | 5 attempt cooldown and unlock session reservation state. Cloud Functions only. |
| `accountSync/{uid}` | `uid` | Revision numbers that count up whenever account data changes across devices. |
| `syncInvalidations/{uid}` | `uid` | Server markers telling devices to refresh cached plans, chats, or shared files. |
| `notificationTokens/{uid}/devices/{deviceId}` | `uid`, `deviceId` | FCM push tokens for sync reminders, support tickets, and emergency alerts. |
| `accountLoginDevices/{uid}/{document=**}` | `uid`, device ID | Known login devices used to spot new device sign ins. Server only (`allow read, write: if false`). |

### Social, Messaging and Support Collections

| Collection / Path | Key / Document ID | Purpose & Access Control |
| --- | --- | --- |
| `messageDirectory/{username}` | Lowercase `username` | Maps an exact username to its `uid` and public encryption key. |
| `messageDirectory/{username}/devices/{deviceId}` | `username`, `deviceId` | Per device public keys used to lock chat room keys and media keys for recipients. |
| `friendInviteOwners/{uid}` | `uid` | Active 48 hour invite code and expiry managed by `friendInviteCreate` and `friendInviteClaim`. |
| `friendRequests/{requestId}` | Pair ID | Pending friend request (`fromUid`, `toUid`, `status`). |
| `friendships/{friendshipId}` | Pair ID | Accepted friendship allowing direct chats and item sharing. |
| `friendLists/{ownerUid}/friends/{friendshipId}` | `ownerUid`, `friendshipId` | Owner's friend list with peer username and role. |
| `conversations/{conversationId}` | `conversationId` | Direct (`DIRECT`), Group (`GROUP`), and Support (`SUPPORT`) chats (`ownerUid`, `staffUid`, `adminUid`, `ticketNumber`, `supportOrigin`, `supportTag`, `participantIds`, `closedAt`, `updatedAt`). |
| `conversations/{conversationId}/messages/{messageId}` | `messageId` | Encrypted chat messages (`ciphertext`, `senderUid`, `clientSentAt`, `deleted` flag, shared record links). |
| `conversations/{conversationId}/deviceKeys/{deviceKeyId}` | `{uid}_{deviceId}` | Chat room key encrypted for each member's registered device. |
| `conversations/{conversationId}/membershipEvents/{eventId}` | `eventId` | Server log of chat changes (member added/removed, admin help requested, ticket closed). |

### Safety Plans, Private Content, Location and Fitness Collections

| Collection / Path | Key / Document ID | Purpose & Access Control |
| --- | --- | --- |
| `safetyPlans/{ownerUid}` | `ownerUid` | Encrypted safety plan checklists, quick grab items, notes, field revisions, `sharedWith` Safe Contact UIDs, `assignedStaffUid`, and consultation ticket metadata. |
| `privateEntries/{entryId}` | `entryId` | Encrypted private notes and incident records (`ownerUid`, `kind`, `ciphertext`, `allowed_users` for explicit peer sharing, attachment IDs). |
| `files/{fileId}` | `fileId` | Encrypted document metadata (`ownerUid`, `r2ObjectKey`, `ciphertextSize`, `ciphertextSha256`, `allowed_users`, `evidence` flag, `wrappedKeys`). |
| `mediaAccessKeys/{fileId}` | `fileId` | Per recipient and account keyset wrapped data encryption keys (DEKs) synced with `files/{fileId}` access grants. |
| `mediaUploads/{jobId}` | `jobId` | In flight single/multipart Cloudflare R2 upload state. Server only. |
| `emergencyReports/{id}` | `id` | Emergency alert record linking `ownerUid`, encrypted PDF `fileId`, resolution `status`, and resolving admin UID. |
| `sharedLocations/{ownerUid}/recipients/{recipientUid}` | `ownerUid`, `recipientUid` | Encrypted saved/shared location grants between a User and accepted Safe Contact. |
| `liveLocationShares/{ownerUid}/recipients/{recipientUid}` | `ownerUid`, `recipientUid` | Active live location sharing recipient authorizations. |
| `liveLocationSessions/{ownerUid}` | `ownerUid` | Active live location session metadata and expiry timer for email alerts. |
| `users/{uid}/fitness/{entryId}` | `uid`, `entryId` | Owner only Olive Fitness diary, meal, workout, and goal entries with deletion tombstones. |
| `emailNotificationLogs`, `emailCooldowns`, `appReleases` | Record IDs | Server only deduplication logs, cooldown windows, and release tracking. |

---

## 2. Firebase Realtime Database (`firebase/database.rules.json`)

| RTDB Path | Read Access | Write Access | Schema / Validation |
| --- | --- | --- | --- |
| `adminLiveLocations/{ownerUid}` | Authenticated `ADMIN` or `STAFF` claims only | Owner (`USER` role) only | `{ name, latitude (-90..90), longitude (-180..180), accuracy (0..100000), updatedAt, active }` |
| `liveLocations/{ownerUid}` | Owner or `authorized/{auth.uid} === true` | Owner only | `{ ciphertext (<=4096), updatedAt, active, authorized: { $contactUid: true } }` |
| `liveLocationTrails/{ownerUid}/{pointId}` | Owner or authorized recipient in `liveLocations` | Owner only (`.indexOn: ["updatedAt"]`) | `{ ciphertext (<=2048), updatedAt }` |
| `calls/{callId}` | Denied (`false`), Admin SDK only via VoIP API | Denied (`false`), Admin SDK only | `{ callerId, name, status ("active"\ | "ended"), endedAt?, participants, { $uid, { status, "pending"\ | "accepted"\ | "declined" } } }` |
| `users/{userId}/fcmTokens/{deviceId}` | Denied (`false`), Admin SDK only via VoIP API | Denied (`false`), Admin SDK only | VoIP FCM invitation tokens registered through `POST /notifications/register` |

---

## 3. Firebase Storage & Cloudflare R2

### Firebase Storage Paths (`firebase/storage.rules`)

| Path Pattern | Max Size & Type | Access Policy |
| --- | --- | --- |
| `public/android/{releaseFile=**}` | Public APK and `latest.json` | Public read (`allow read: if true`), client write denied (written by Admin SDK release publisher only). |
| `accounts/{uid}/profile.json` | `<= 64 KiB`, `application/json` | Owner (`request.auth.uid == uid`) read/write/delete only. |
| `accounts/{uid}/history/{kind}/{entry}` | `private_entries <= 5 MiB`. `settings`/`triggers <= 64 KiB`, `application/json` | Owner only. Filenames constrained to `[A-Za-z0-9-]{8,64}.json`. |
| `accounts/{uid}/fitness/summary.json` | `<= 128 KiB`, `application/json` | Owner only synced fitness summary snapshot. |
| `users/{userId}/media/{fileId}` | `<= 250 MiB` | Owner, or authenticated user authorized via storage metadata (`access_{uid} == 'true'`) or Firestore `files/{fileId}.data.allowed_users`. |

### Cloudflare R2 Encrypted Media Bucket

- Bucket access is **private**. Clients never receive R2 credentials.
- Cloud Functions (`mediaCreateUpload`, `mediaUploadPartTicket`, `mediaCompleteUpload`, and download ticket endpoints) check Firestore ownership or recipient access and issue short lived presigned S3 URLs directly against R2.
- Only **client encrypted ciphertext** is stored in R2. Filenames, MIME types, and content keys remain encrypted inside Firestore `files` and `mediaAccessKeys`.

---

## 4. On Device Client Storage

| Platform | Store | Encryption & Contents |
| --- | --- | --- |
| **Android** | `EncryptedVault` (internal files + `.bak`/`.new` atomic rotation) | AES-GCM keys protected by Android Keystore across account isolated vaults (`chat-cache`, `document-index`, `media-transfers`, `offline-media`, `sync-checkpoints`), plus local account verifiers, offline profile/notes/plans, and cached device wrapping keys. |
| **Android** | `ScreenCapturePreferences` & `CoverNotificationIdentity` (`SharedPreferences`) | Per UID screen capture toggle and non sensitive cover presentation metadata (`FITNESS` vs `NEWS` + role) for disguised notifications. |

---

## 5. Size Limits, Caches and Quotas

### Cache, Sync and Password Recovery Limits

| Feature | Limit or Timer | How It Works |
| --- | --- | --- |
| **Chat Offline Cache** | `250` messages per chat, `25 MiB` per account | Keeps encrypted chat history and wrapped room keys on the phone for offline reading with a `24` hour server check. Wiped when signing out. |
| **Document Offline Cache** | `250 MiB` per account, `16 MiB` minimum free disk space | Holds pinned and recent encrypted files separately from chats. Shared offline files check server access every `24` hours, and newly uploaded ciphertext can be reused locally for `24` hours. |
| **OPAQUE Password Recovery** | `5` unlock tries per `15` minutes | Unlock sessions expire in `5` minutes, password changes require fresh sign in within `5` minutes, and stale pending updates can be replaced after `15` minutes. |

### Media, Cloudflare R2 and Database Rules Limits

| Component | Limit | Details |
| --- | --- | --- |
| **Media Upload & Compression** | `250 MiB` encrypted file, `500,000,000` bytes temp video input | `OnDeviceMediaPreprocessor` resizes images up to `2048 px` (`250 MiB` source cap) and encodes video up to `1920 x 1080` at `30 fps` and `10 Mbps` (`500 MB` temp source cap) in no backup storage before deleting temp files. |
| **Cloudflare R2 Uploads** | `16 MiB` single PUT, `8 MiB` parts, `10` min upload links | Files up to `16 MiB` upload in one PUT (restarting on error). Larger files upload in `8 MiB` parts and skip parts already done when retrying. |
| **Firestore & RTDB Rules** | `12,000` char chat text, `4,000` char shared location | Firestore caps chat `ciphertext` at `12,000` chars and `sharedLocations` at `4,000` chars. RTDB caps `liveLocations` at `4,096` chars and `liveLocationTrails` at `2,048` chars. Firebase Storage caps media at `250 MiB`. |
| **Cloudflare R2 Plan Reference** | `10 GB-month` free storage, `1M` Class A and `10M` Class B ops/month | Holds about `38` max size `250 MiB` files inside free storage. Overages cost `$0.015/GB-month` storage, `$4.50/million` Class A ops, and `$0.36/million` Class B ops. |
