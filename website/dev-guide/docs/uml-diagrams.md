# UML Diagrams

This section documents the structural, class, behavioral sequence, and state machine UML diagrams for the implemented Olive Branch Android app (`app/`), Firebase backend (`functions/`, `firebase/`), Cloudflare R2 media storage, and Hostinger VoIP signaling API (`website/voip-library/`).

---

## 1. Structural and Architecture Diagrams

### 1.1 System Component and Deployment Architecture

Maps runtime data flow across the Android client, Firebase and Hostinger backend services, and external cloud providers.

```mermaid
flowchart LR
    subgraph Client["Android Client"]
        AndroidApp["Android App (com.olive.app)"]
        LocalVault[("EncryptedVault & Keystore")]
        AndroidApp --> LocalVault
    end

    subgraph Backend["Backend Services"]
        FirebaseAuth["Firebase Auth & App Check"]
        Firestore[("Cloud Firestore")]
        RTDB[("Realtime Database")]
        FBStorage[("Firebase Storage")]
        CloudFunctions["Cloud Functions (functions/index.js)"]
        FCM["Firebase Cloud Messaging"]
        VoipApi["VoIP Signaling API (voip.yourolivebranch.ca)"]
    end

    subgraph External["External Services"]
        R2[("Cloudflare R2 (Ciphertext Media)")]
        LiveKit["LiveKit Cloud (WebRTC Audio)"]
        Maps["Mapbox & Geoapify"]
        FitnessExt["Stripe, Gemini & FatSecret"]
        SMTP["Hostinger SMTP"]
    end

    AndroidApp -- "Sign in & tokens" --> FirebaseAuth
    AndroidApp -- "Encrypted envelopes & queries" --> Firestore
    AndroidApp -- "Live location feeds" --> RTDB
    AndroidApp -- "Emergency/profile blobs & APK" --> FBStorage
    AndroidApp -- "HTTPS Callables" --> CloudFunctions
    AndroidApp -- "Bearer ID token call control" --> VoipApi
    AndroidApp -- "Presigned PUT/GET ciphertext" --> R2
    AndroidApp -- "Room JWT WebRTC audio" --> LiveKit
    AndroidApp -- "Maps & geocoding" --> Maps

    CloudFunctions --> Firestore
    CloudFunctions --> FCM
    CloudFunctions -- "Presigned R2 URLs" --> R2
    CloudFunctions --> FitnessExt
    CloudFunctions --> SMTP

    VoipApi --> FirebaseAuth
    VoipApi --> RTDB
    VoipApi --> FCM
    VoipApi -- "Mint 1h room tokens" --> LiveKit
    FCM -- "Push sync & call invites" --> AndroidApp
```

### 1.2 Android Package and Module Dependency Diagram

Shows the four layer Android module dependency rules enforced by the `:checkArchitecture` Gradle task.

```mermaid
flowchart TD
    subgraph UILayer["UI Layer"]
        AppShell["OliveActivity & OliveRoot"]
        Covers["ui/covers (fitness, news)"]
        UserScreens["ui/users (user, safecontact, staff, admin, shared)"]
        SharedUI["ui/shared (Theme, Forms, Animations)"]
    end

    subgraph SessionLayer["Session & State Layer"]
        ViewModel["SessionViewModel & SessionRuntime"]
        Controllers["ui/session Feature Controllers"]
    end

    subgraph DataLayer["Data & Service Layer"]
        Repos["data/* Repositories (account, safety, messaging, media, location, news, sync, update)"]
        Workers["WorkManager Workers (Upload, Send, SafetyPlanSync, Reconciliation)"]
        BgServices["location/ & notification/ Services"]
    end

    subgraph SecurityLayer["Security & Persistence Layer"]
        Security["security/ (EncryptedVault, KeyManager, AndroidDeviceLock)"]
        Remote["Firebase SDKs, Cloudflare R2 & LiveKit"]
    end

    AppShell --> ViewModel
    Covers --> ViewModel
    UserScreens --> ViewModel
    AppShell --> SharedUI
    Covers --> SharedUI
    UserScreens --> SharedUI

    ViewModel --> Controllers
    Controllers --> Repos
    Controllers --> Security
    Repos --> Workers
    Repos --> Security
    Repos --> Remote
    Workers --> Repos
    Workers --> Security
    BgServices --> Security
    BgServices --> Remote
```

---

## 2. Class Diagrams

### 2.1 Users, Account Roles and Session Management

Traces control from `OliveActivity` and `SessionViewModel` through session controllers into account repositories, key storage, and role or cover models.

```mermaid
classDiagram
    direction TB

    class OliveActivity {
        +onCreate(savedInstanceState)
        +onDestroy()
        +quickExit()
    }

    class SessionViewModel {
        +StateFlow~SessionState~ state
        +SessionRuntime runtime
        +sendVoiceMessage()
        +sharePrivateEntryWithFriends()
    }

    class SessionRuntime {
        +SessionLocalStorage localStorage
        +SessionDataSources dataSources
        +SessionAccess access
        +Boolean localMode
        +phoneSecure()
    }

    class SessionState {
        +SessionScreen screen
        +AccountIdentity identity
        +CoverType coverType
        +Boolean privacyBlackout
        +enterSafeWithAnimation()
    }

    class AccountSessionController {
        +SessionRuntime runtime
        +load()
        +selectRole()
        +openAccountSetup()
        +purgeLocalSession()
    }

    class SessionSettings {
        +SessionRuntime runtime
        +saveSettings()
        +saveCoverSettings()
        +changeCover()
        +changeTrigger()
    }

    class SessionPasswordRecovery {
        +SessionRuntime runtime
        +enrollAfterAuthentication()
        +rotatePasswordRecovery()
        +unlockWithPasswordRecovery()
    }

    class OrganizationAccounts {
        +SessionRuntime runtime
        +saveOrganizationProfile()
        +refreshAdminSummary()
        +refreshAdminAccounts()
    }

    class AccountRepository {
        <<interface>>
        +create(username, password, role) AccountIdentity
        +authenticate(username, password, role) AccountIdentity
        +profile(identity) UserProfile
        +saveProfile(identity, profile)
        +changePassword(identity, current, next)
    }

    class FirebaseAccountRepository {
        +FirebaseAuth auth
        +FirebaseStorage storage
        +FirebaseFunctions functions
        +create()
        +authenticate()
        +saveProfile()
    }

    class AccountKeysetRepository {
        +FirebaseFirestore firestore
        +FirebaseAuth auth
        +publish()
        +fetch()
        +isPasswordRecoveryEnrolled()
    }

    class OpaqueRecoveryRepository {
        +AccountRecoveryCallable callable
        +OpaqueClientProtocol opaqueClient
        +enroll()
        +unlock()
        +rotate()
        +completeRotation()
    }

    class EncryptedVault {
        -String cachedJson
        +key()
        +purge()
    }

    class AndroidDeviceLock {
        +FragmentActivity activity
        +Boolean awaitingCredential
        +onAuthenticationSucceeded()
        +onAuthenticationError()
    }

    class UserProfile {
        +String username
        +String fullName
        +AccountRole role
        +CoverType coverType
        +toJson()
        +toMap()
    }

    class AccountRole {
        <<enumeration>>
        USER
        SAFE_CONTACT
        STAFF
        ADMIN
    }

    class CoverType {
        <<enumeration>>
        FITNESS
        NEWS
    }

    OliveActivity --> SessionViewModel
    SessionViewModel *-- SessionRuntime
    SessionViewModel *-- SessionState
    SessionViewModel --> AccountSessionController
    SessionViewModel --> SessionSettings
    SessionViewModel --> SessionPasswordRecovery
    SessionViewModel --> OrganizationAccounts

    AccountSessionController --> AccountRepository
    AccountRepository <|.. FirebaseAccountRepository
    SessionPasswordRecovery --> OpaqueRecoveryRepository
    SessionPasswordRecovery --> AccountKeysetRepository
    SessionRuntime --> EncryptedVault
    OliveActivity --> AndroidDeviceLock
    AccountRepository --> UserProfile
    UserProfile --> AccountRole
    UserProfile --> CoverType
```

### 2.2 Encrypted Messaging, Friend Invites and Support Tickets

Covers encrypted chats, friend invites, and support tickets alongside VoIP calling and disguised notifications.

```mermaid
classDiagram
    direction TB

    class SessionMessaging {
        +SessionRuntime runtime
        +startMessaging()
        +reconnectMessaging()
        +stopMessaging()
    }

    class SessionConversations {
        +SessionRuntime runtime
        +openConversation()
        +sendMessage()
        +retryMessage()
        +closeConversation()
    }

    class StaffSupportController {
        +SessionRuntime runtime
        +StateFlow~StaffSupportUiState~ uiState
        +updateUiState()
    }

    class MessagingRepository {
        +FirebaseFirestore firestore
        +registerUser()
        +prepareSupportTickets()
    }

    class SecureChatRepository {
        +FirebaseFirestore firestore
        +observeKeyChanges()
        +readyRoomKey()
        +persistCurrentDeviceRoomKey()
    }

    class SupportRepository {
        +FirebaseFunctions functions
        +requestHelp()
        +updateRequest()
        +cancelRequest()
    }

    class FriendInviteRepository {
        +String expectedUid
        +create() FriendInvite
        +claim(code)
    }

    class MessageSendWorker {
        +Context context
        +doWork() Result
    }

    class EncryptedChatMessage {
        +String id
        +String senderUid
        +String ciphertext
        +Long sentAt
    }

    class StaffSupportTicket {
        +Boolean requested
        +String staffUid
        +String conversationId
    }

    class FriendInvite {
        +String code
        +String link
        +Long expiresAt
    }

    class FriendRequest {
        +String id
        +String senderUid
        +String recipientUid
        +String senderUsername
    }

    class VoipManager {
        +OkHttpClient httpClient
        +StateFlow~VoipState~ state
        +startCall()
        +acceptCall()
        +endCall()
    }

    class VoipAudioSession {
        <<interface>>
        +connect(details)
        +setMicrophoneMuted(muted)
        +setSpeakerEnabled(enabled)
    }

    class LiveKitAudioSession {
        -Room room
        -Job roomEventJob
        +connect(details)
        +setMicrophoneMuted(muted)
    }

    class VoipSessionState {
        +VoipCall call
        +Boolean microphoneMuted
        +Boolean speakerEnabled
        +Int remoteParticipantCount
    }

    class OliveNotificationManager {
        +createNotificationChannels()
        +showIncomingCall()
        +showSafeUpdate()
    }

    class CoverNotificationIdentity {
        +save(coverType)
        +isDisguised() Boolean
    }

    SessionMessaging --> MessagingRepository
    SessionConversations --> SecureChatRepository
    StaffSupportController --> SupportRepository
    MessagingRepository --> FriendInviteRepository
    MessagingRepository --> MessageSendWorker

    SecureChatRepository --> EncryptedChatMessage
    SupportRepository --> StaffSupportTicket
    FriendInviteRepository --> FriendInvite
    SecureChatRepository --> FriendRequest

    VoipManager --> VoipAudioSession
    VoipAudioSession <|.. LiveKitAudioSession
    VoipManager --> VoipSessionState
    OliveNotificationManager --> CoverNotificationIdentity
```

### 2.3 Safety Plans, Private Notes, Documents and Emergency Reports

Covers safety plans, private notes and incidents, encrypted documents, and emergency PDF reports across controllers, repositories, background workers, and domain models.

```mermaid
classDiagram
    direction TB

    class SessionSafetyPlans {
        +SessionRuntime runtime
        +String activeOwner
        +savePlan()
        +resolveConflict()
    }

    class SessionSecureSharing {
        +SessionRuntime runtime
        +roomKey() SecretKey
        +share()
        +sendVoice() Boolean
    }

    class SafetyPlanRepository {
        +FirebaseFunctions functions
        +FirebaseFirestore firestore
        +observe()
        +sync() SafetyPlan
        +consult()
        +shareContacts()
    }

    class SafetyPlanSyncWorker {
        +Context context
        +doWork() Result
        +enqueue()
        +enqueueAttachment()
    }

    class SafetyPlan {
        +String ownerUid
        +String ownerName
        +Map~String,SafetyField~ fields
        +String staffUid
        +toJson()
    }

    class SafetyConsultation {
        +String ownerUid
        +String conversationId
        +String staffUid
        +String staffName
    }

    class SafetyDocumentsController {
        +CoroutineScope scope
        +SafetyDocumentDataSource repository
        +MediaTransferOperations media
        +removeOfflineCopy()
    }

    class MediaTransferController {
        +CoroutineScope scope
        +MediaTicketDataSource repository
        +OfflineMediaCache offlineCache
        +OkHttpClient client
    }

    class SafetyDocumentRepository {
        +FirebaseFirestore firestore
        +FirebaseStorage storage
        +listFor()
        +observeFor()
    }

    class OfflineMediaCache {
        +JsonVault vault
        +File root
        +Long automaticCacheLimitBytes
        +availability()
    }

    class MediaUploadWorker {
        +MediaTicketDataSource repository
        +doWork() Result
    }

    class SafetyDocument {
        +String id
        +String ownerUid
        +String name
        +String mimeType
        +String storagePath
    }

    class PrivateEntry {
        +String id
        +PrivateEntryKind kind
        +String title
        +Long updatedAt
        +toJson()
    }

    class PrivateEntryKind {
        <<enumeration>>
        Note
        Incident
    }

    class EmergencyResponseController {
        +Context context
        +observeAlerts()
    }

    class EmergencyReportPdf {
        +create(context, report) File
    }

    class EmergencyAlert {
        +String id
        +String ownerUid
        +String mediaId
        +Long createdAt
    }

    SessionSafetyPlans --> SafetyPlanRepository
    SessionSecureSharing --> SafetyPlanRepository
    SafetyPlanRepository --> SafetyPlanSyncWorker
    SafetyPlanRepository --> SafetyPlan
    SafetyPlanRepository --> SafetyConsultation

    SafetyDocumentsController --> MediaTransferController
    SafetyDocumentsController --> SafetyDocumentRepository
    MediaTransferController --> OfflineMediaCache
    MediaTransferController --> MediaUploadWorker
    SafetyDocumentRepository --> SafetyDocument
    SafetyDocumentRepository --> PrivateEntry
    PrivateEntry --> PrivateEntryKind

    EmergencyResponseController --> EmergencyReportPdf
    EmergencyResponseController --> EmergencyAlert
    EmergencyReportPdf --> MediaTransferController
```

### 2.4 Cover Apps and Fitness Tracking

Shows how `CoverLauncher` connects to **Daily Digest** and the **Olive Fitness** tracking, nutrition, AI coaching, and billing services.

```mermaid
classDiagram
    direction LR

    class CoverLauncher {
        +apply(context, coverType)
        +ensureStudioLauncher(context)
    }

    class CoverType {
        <<enumeration>>
        FITNESS
        NEWS
    }

    class NewsFeedState {
        +String tab
        +NewsScope scope
        +String query
        +List~NewsArticle~ articles
        +List~NewsArticle~ saved
    }

    class GoogleNewsRepository {
        +latest(scope, query)
        +rssLocaleQuery()
    }

    class NewsArticle {
        +String title
        +String summary
        +String link
        +String source
        +String published
    }

    class FitnessAccountSync {
        +String uid
        +SharedPreferences preferences
        +bind(uid)
    }

    class FitnessFoodLibrary {
        +SharedPreferences preferences
        +observeSavedFoods()
        +savedFoods()
    }

    class FitnessWorkoutController {
        +start()
        +pause()
        +resume()
        +finish()
    }

    class FitnessCoachService {
        +String uid
        +membership()
        +paymentSheet()
        +send(turn)
    }

    class FitnessHealthConnect {
        +available(context) Boolean
        +permissionsFor()
    }

    class FitnessSnapshot {
        +FitnessProfile profile
        +Int stepsToday
        +List~FoodLogEntry~ foodsToday
        +HeartRateVitals heartRateVitals
    }

    CoverLauncher --> CoverType
    CoverLauncher --> NewsFeedState
    NewsFeedState --> GoogleNewsRepository
    GoogleNewsRepository --> NewsArticle

    CoverLauncher --> FitnessAccountSync
    CoverLauncher --> FitnessFoodLibrary
    CoverLauncher --> FitnessWorkoutController
    CoverLauncher --> FitnessCoachService
    CoverLauncher --> FitnessHealthConnect
    FitnessAccountSync --> FitnessSnapshot
```

### 2.5 Account Keyset Recovery and Offline Document Persistence

Shows how OPAQUE recovery unlocks `AccountRecoveryKey` and `AccountKeysetEnvelope`, and how `DocumentIndexStore` saves offline document lists in `EncryptedVault`.

```mermaid
classDiagram
    direction TB

    class AccountRecoveryKey {
        +SecretKey value
        +encodedCopy() ByteArray
        +generate() AccountRecoveryKey
    }

    class AccountKeysetEnvelope {
        +Int version
        +String accountId
        +String keyId
        +Long epoch
        +String publicKeyBase64
        +String ivBase64
        +String ciphertextBase64
        +unlock(expectedAccountId, recoveryKey) UnlockedAccountKeyset
    }

    class AccountKeysetWrappedKey {
        +String keyId
        +Long epoch
        +String algorithm
        +String wrappedKey
        +unwrap(keyset) SecretKey
        +toJson() JSONObject
    }

    class UnlockedAccountKeyset {
        +String accountId
        +String keyId
        +Long epoch
        +PublicKey publicKey
        +PrivateKey privateKey
    }

    class OpaqueRecoveryRepository {
        +enroll(accountId, password, envelope)
        +unlock(accountId, password)
        +rotate(accountId, oldPassword, newPassword)
        +completeRotation(accountId, recordId, firebasePassword)
    }

    class ChatAccountAccessRecovery {
        +candidates(conversations, currentUid)
    }

    class SafetyDocumentDataSource {
        <<interface>>
        +listFor(uid) DocumentListSnapshot
        +observeFor(uid, onUpdate, onError) ChatSubscription
    }

    class IndexedSafetyDocumentRepository {
        +listFor(uid) DocumentListSnapshot
        +observeFor(uid, onUpdate, onError) ChatSubscription
        +setEvidence(document, ownerUid, evidence)
    }

    class SafetyDocumentRepository {
        +listFor(uid) DocumentListSnapshot
        +observeFor(uid, onUpdate, onError) ChatSubscription
    }

    class DocumentIndexDataSource {
        <<interface>>
        +read(uid) IndexedDocuments
        +replace(uid, documents, syncedAt, preferredDeviceKey) IndexedDocuments
    }

    class DocumentIndexStore {
        +read(uid) IndexedDocuments
        +replace(uid, documents, syncedAt, preferredDeviceKey) IndexedDocuments
    }

    class JsonVault {
        <<interface>>
        +read() JSONObject
        +update(change)
        +clear()
    }

    class EncryptedVault {
        +AtomicFile file
        +read() JSONObject
        +update(change)
        +clear()
    }

    OpaqueRecoveryRepository ..> AccountKeysetEnvelope : "unlocks and rotates"
    AccountKeysetEnvelope ..> AccountRecoveryKey : "decrypted by"
    AccountKeysetEnvelope --> UnlockedAccountKeyset : "returns"
    AccountKeysetWrappedKey ..> UnlockedAccountKeyset : "unwraps DEK"
    ChatAccountAccessRecovery ..> AccountKeysetWrappedKey : "restores chat access"

    SafetyDocumentRepository ..|> SafetyDocumentDataSource
    IndexedSafetyDocumentRepository ..|> SafetyDocumentDataSource
    IndexedSafetyDocumentRepository --> SafetyDocumentDataSource : "remote records"
    IndexedSafetyDocumentRepository --> DocumentIndexDataSource : "local index"
    IndexedSafetyDocumentRepository ..> AccountKeysetWrappedKey : "unwraps file DEK"
    DocumentIndexStore ..|> DocumentIndexDataSource
    EncryptedVault ..|> JsonVault
    DocumentIndexStore --> JsonVault : "persists index"
```

### 2.6 Encrypted Media Transfer and On Device Preprocessing

Shows how `OnDeviceMediaPreprocessor` shrinks images and videos before upload, how `MediaTransferStore` tracks background upload jobs, and how `OfflineMediaCache` manages offline files and R2 upload links.

```mermaid
classDiagram
    direction TB

    class MediaTransferController {
        +queueDocument(uri, ownerUid, displayName, kind)
        +downloadFile(document, viewerUid) OpenedMedia
        +makeAvailableOffline(document, viewerUid)
        +removeOfflineCopy(document, viewerUid)
    }

    class MediaUploadWorker {
        +doWork() Result
    }

    class MediaTransferStore {
        +get(id) MediaUploadJob
        +all() List~MediaUploadJob~
        +write(job)
    }

    class OfflineMediaCache {
        +Long AUTOMATIC_CACHE_LIMIT_BYTES
        +Long SHARED_REVALIDATION_LEASE_MS
        +Long UPLOAD_REUSE_WINDOW_MS
        +availability(uid, document) OfflineMediaAvailability
        +verifiedCiphertext(uid, document) File
    }

    class MediaTicketDataSource {
        <<interface>>
        +createUpload(job) MediaUploadSession
        +uploadTicket(jobId, partNumber) MediaUploadTicket
        +completeUpload(jobId, parts) CloudMediaRecord
    }

    class MediaRepository {
        +createUpload(job) MediaUploadSession
        +uploadTicket(jobId, partNumber) MediaUploadTicket
        +completeUpload(jobId, parts) CloudMediaRecord
    }

    class MediaPreprocessor {
        <<interface>>
        +process(input, mimeType, kind) ProcessedMedia
    }

    class OnDeviceMediaPreprocessor {
        +Long MAX_IMAGE_SOURCE_BYTES
        +Long MAX_VIDEO_SOURCE_BYTES
        +process(input, mimeType, kind) ProcessedMedia
    }

    class ImageMediaCompressor {
        +compress(source, outputFolder, declaredMimeType) Result
    }

    class VideoMediaCompressor {
        +Int MAX_LONG_SIDE
        +Int MAX_SHORT_SIDE
        +Int MAX_VIDEO_BITRATE
        +compress(source, outputFolder, declaredMimeType) Result
    }

    class ProcessedMedia {
        +InputStream input
        +String mimeType
        +displayName(original) String
        +close()
    }

    MediaTransferController --> MediaPreprocessor : "prepares input"
    MediaTransferController --> MediaTransferStore : "queues job"
    MediaTransferController --> MediaTicketDataSource : "requests tickets"
    MediaTransferController --> OfflineMediaCache : "pins and reads cache"
    MediaUploadWorker --> MediaTransferStore : "resumes job"
    MediaUploadWorker --> MediaTicketDataSource : "requests tickets"
    MediaUploadWorker --> OfflineMediaCache : "records 24h reuse"
    MediaRepository ..|> MediaTicketDataSource
    OnDeviceMediaPreprocessor ..|> MediaPreprocessor
    OnDeviceMediaPreprocessor ..> ImageMediaCompressor : "compresses images"
    OnDeviceMediaPreprocessor ..> VideoMediaCompressor : "transcodes videos"
    OnDeviceMediaPreprocessor ..> ProcessedMedia : "returns output"
```

---

## 3. Behavioral and Sequence Diagrams

These diagrams trace how the Android app, backend services, and external APIs talk to each other step by step.

### 3.1 Discreet Entry, PIN / Device lock Unlock and Quick Exit

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Cover as Cover UI (Fitness / Daily Digest)
    participant Gate as AndroidDeviceLock / PIN Gate
    participant Vault as EncryptedVault & ARK

    User->>Cover: Enter secret trigger phrase or hidden gesture
    Cover->>Gate: Navigate to SessionScreen.Pin
    User->>Gate: Submit 4 to 6 digit PIN or system biometric

    alt Credential verified
        Gate->>Vault: Unlock device vault and load ARK
        Vault-->>User: Transition to Safe Workspace (SessionScreen.Safe)
    else Invalid PIN (up to 5 tries)
        Gate->>Vault: Record FailedAttempt in private history
        alt 5th consecutive failed attempt
            Gate->>Cover: Clear memory and run quickExit()
        end
    end

    opt Quick Exit, app backgrounded, or idle timeout
        User->>Cover: Purge in-memory state and close active VoIP calls
    end
```

### 3.2 Encrypted Document Upload, Cloudflare R2 Storage and Sharing

```mermaid
sequenceDiagram
    autonumber
    participant App as Android App
    participant Worker as MediaUploadWorker
    participant CF as Cloud Functions
    participant R2 as Cloudflare R2
    participant FS as Cloud Firestore

    App->>App: Compress media and generate random file DEK
    App->>App: Encrypt file with AES-GCM and compute SHA-256
    App->>Worker: Enqueue durable upload work
    Worker->>CF: mediaCreateUpload(size, sha256)
    CF-->>Worker: Return presigned R2 PUT URLs

    opt Multipart upload over 16 MiB
        Worker->>CF: mediaUploadPartTicket(uploadId, partNumber)
        CF-->>Worker: Return part presigned URL
    end

    Worker->>R2: PUT encrypted ciphertext chunks
    R2-->>Worker: Part ETags / completion response
    Worker->>CF: mediaCompleteUpload(fileId, parts)
    Worker->>App: Wrap file DEK for owner ARK & authorized devices
    Worker->>FS: Write files/{fileId} & mediaAccessKeys/{fileId}

    opt Share or revoke access later
        App->>CF: mediaUpdateAccess(fileId, recipientUids)
        CF->>FS: Update allowed_users and wrapped keys
    end
```

### 3.3 OPAQUE Password Recovery and ARK Rotation

Separates zero knowledge OPAQUE recovery unlock from two phase password rotation.

#### Recovery Unlock

```mermaid
sequenceDiagram
    autonumber
    participant App as Android App
    participant Repo as OpaqueRecoveryRepository
    participant CF as Cloud Functions
    participant Store as Auth & Firestore

    App->>Repo: Request encrypted backup recovery with password
    Repo->>CF: opaqueRecoveryBeginUnlock(OPRF request)
    CF->>Store: Check 5-attempt budget in accountRecoveryOpaqueThrottle
    CF-->>Repo: Return OPRF evaluation
    Repo->>CF: opaqueRecoveryFinishUnlock(client proof)
    CF->>Store: Verify proof and return encrypted ARK envelope
    Repo->>Repo: Derive export key locally and decrypt accountKeysets/{uid}
    Repo-->>App: Restore ARK in EncryptedVault
```

#### Two Phase Password Rotation

```mermaid
sequenceDiagram
    autonumber
    participant App as Android App
    participant Repo as OpaqueRecoveryRepository
    participant CF as Cloud Functions
    participant Store as Firebase Auth & Firestore

    App->>Repo: User submits new account password
    Repo->>CF: opaqueRecoveryPrepareRotation(new OPAQUE record)
    CF->>Store: Stage pending recovery record alongside active record
    Repo->>Store: Firebase Auth updatePassword(newPassword)

    alt Auth password update succeeds
        Repo->>CF: opaqueRecoveryCompleteRotation()
        CF->>Store: Promote staged record as active OPAQUE record
    else Auth password update fails or times out
        Repo-->>App: Active recovery record remains intact for safe unlock
    end
```

### 3.4 Safety Plan Consultation and Admin Emergency Response

Covers staff safety plan consultations and administrator emergency response workflows.

#### Safety Plan Consultation

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant CF as Cloud Functions
    participant FS as Cloud Firestore
    actor Staff

    User->>CF: safetyPlanConsult(action = request)
    CF->>FS: Assign least-loaded available Staff and create consultation ticket
    FS-->>Staff: Consultation appears in Assigned queue
    Staff->>FS: Collaborate on shared SafetyPlan fields

    opt Concurrent User edit detected
        FS-->>User: Show SafetyConflict field-merge prompt
    end

    Staff->>CF: Mark consultation complete
    CF->>FS: Revoke Staff plan access and update ticket status
```

#### Admin Emergency Response

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant App as Android App
    participant CF as Cloud Functions
    participant Storage as R2 & Firestore
    actor Admin

    User->>App: Confirm Emergency alert
    App->>App: EmergencyReportPdf encrypts location & profile PDF
    App->>CF: emergencyStart()
    App->>Storage: Upload encrypted PDF to R2 and attach metadata
    App->>CF: notifyEmergency()
    CF-->>Admin: Send FCM push alerts and consent-gated email
    Admin->>Storage: Decrypt emergency PDF and view adminLiveLocations
    Admin->>CF: emergencyResolve(reportId)
```

### 3.5 VoIP Voice Call Signaling (Android, VoIP API and LiveKit)

```mermaid
sequenceDiagram
    autonumber
    participant Caller as Caller App (VoipManager)
    participant API as VoIP Signaling API
    participant FB as RTDB & FCM
    participant Callee as Callee App
    participant LK as LiveKit Cloud

    Caller->>API: POST /api/calls (Bearer Firebase ID token)
    API->>FB: Write calls/{callId} active & pending invitee
    API->>FB: Send data-only FCM invite
    FB-->>Callee: Render disguised call notification (CoverNotificationIdentity)

    Callee->>API: POST /api/calls/{callId}/accept
    Caller->>API: POST /calls/token
    Callee->>API: POST /calls/token
    API-->>Caller: Return serverUrl & 1-hour LiveKit JWT
    API-->>Callee: Return serverUrl & 1-hour LiveKit JWT

    Caller->>LK: Connect LiveKitAudioSession to call-{callId}
    Callee->>LK: Connect LiveKitAudioSession to call-{callId}

    Caller->>API: POST /calls/end
    API->>FB: Mark calls/{callId} ended
    Caller->>LK: Disconnect audio session
```

### 3.6 Personal Group Membership and Historical Share Reconciliation

Shows how clients reconcile room key wrappers for group members, request backend grants for historical shared items when allowed, and leave a personal group without rotating future room text keys.

```mermaid
sequenceDiagram
    autonumber
    participant Client as Authorized Client
    participant FS as Cloud Firestore
    participant Fn as Membership Function

    Client->>FS: Reconcile room-key wrappers for current participants
    Note over Client,FS: Existing usable room key can be wrapped for a new member

    Client->>Client: Inspect loaded historical shares
    opt Client can grant item access
        Client->>Fn: Request applicable item access update
        Fn->>FS: Update allowed_users and wrapped DEKs
        Note over Client,Fn: Item access keeps its own authorization and keys
    end

    Client->>Fn: Leave personal group
    Fn->>FS: Update roster and delete leaver device keys
    Note over FS,Fn: Does not rotate or replace future room text keys
```

### 3.7 Offline Attachment Delivery via mediaShareInChat

Shows how encrypted messages that attach an already uploaded file wait in order per chat and commit the file permissions, key wrappers, and message together in one update.

```mermaid
sequenceDiagram
    autonumber
    participant Outbox as MessageOutboxStore
    participant Worker as MessageSendWorker
    participant Fn as mediaShareInChat Callable
    participant FS as Cloud Firestore

    Outbox-->>Worker: Queued ciphertext and existing media ID
    Worker->>Worker: Resume sequential clientSequence drain
    Worker->>FS: Read membership and resolve current recipients
    Worker->>Worker: Prepare recipient file-key wrappers locally
    Worker->>Fn: Submit deterministic messageId, ciphertext, mediaId, wrappers
    Fn->>FS: Atomically commit file grants, R2 wrappers, message, preview
    FS-->>Fn: Committed or deduplicated
    Fn-->>Worker: Acknowledge delivery
    Worker->>Outbox: Clear sent entry and advance queue head
```

### 3.8 Priority Sync Reconciliation

Shows how quiet FCM sync markers trigger `PriorityReconciliationWorker` to refresh `ACCOUNT`, `SAFETY`, `MEDIA`, and `CONVERSATION` data in order while checking the active account at each step.

```mermaid
sequenceDiagram
    autonumber
    participant Backend as Backend (FCM / syncInvalidations)
    participant Worker as PriorityReconciliationWorker
    participant Runner as PriorityReconciliationRunner
    participant Store as SyncCheckpointStore

    Backend-->>Worker: Content-free FCM invalidation schedules sync
    Worker->>Backend: Fetch target SyncRevisions for UID
    Worker->>Runner: reconcile(uid, target)
    Runner->>Store: Read applied UID-scoped SyncCheckpoint

    loop Each domain in ACCOUNT, SAFETY, MEDIA, CONVERSATION with pending work
        Runner->>Backend: Read authorized remote state for domain
        Runner->>Runner: Apply domain update and recheck active UID
        Runner->>Store: Persist updated domain revision checkpoint
    end
```

---

## 4. State Machine Diagrams

### 4.1 Session Screens, Support Tickets and Media Uploads

Covers the Android `SessionScreen` states (startup, setup, cover lock cycle, and blackout screens), support ticket states, and `MediaTransferStatus` states during encrypted R2 uploads.

#### Android Session Screen Lifecycle

```mermaid
stateDiagram-v2
    direction TB

    [*] --> Loading
    Loading --> Welcome : Signed out
    Loading --> DevicePin : Enrolling pin
    Loading --> Cover : Disguised User ready
    Loading --> Safe : Returning Safe Contact
    Loading --> Portal : Staff or Admin session
    Loading --> StorageError : Vault read failed

    Welcome --> NewCredentials : Create account
    Welcome --> ReturningCredentials : Sign in
    NewCredentials --> ProfileSetup : User or Safe Contact
    NewCredentials --> OrganizationProfileSetup : Staff or Admin
    ReturningCredentials --> DevicePin : Missing local PIN
    ReturningCredentials --> Cover : Disguised User
    ReturningCredentials --> Portal : Staff or Admin

    ProfileSetup --> TriggerSetup : User cover setup
    ProfileSetup --> Safe : Safe Contact ready
    OrganizationProfileSetup --> Portal : Org ready
    TriggerSetup --> DevicePin
    DevicePin --> Cover : Disguised User
    DevicePin --> Safe : Non-cover User

    Cover --> Pin : Secret trigger entered
    Pin --> Safe : Credential verified
    Pin --> Portal : Org credential verified
    Pin --> Cover : Quick Exit or 5th failure
    Safe --> Cover : Quick Exit, idle timeout, or background
    Portal --> Cover : Quick Exit or lock
    Safe --> Safe : privacyBlackout overlay active
```

#### Support Ticket & Consultation Lifecycle

```mermaid
stateDiagram-v2
    direction LR

    state "Waiting for Staff" as WaitingForStaff
    state "Assigned to Staff" as AssignedToStaff
    state "Escalated (Needs Admin)" as EscalatedNeedsAdmin
    state "Closed / Archived" as ClosedArchived

    [*] --> WaitingForStaff : Ticket created
    WaitingForStaff --> AssignedToStaff : Staff assigned
    AssignedToStaff --> EscalatedNeedsAdmin : Escalated to Admin
    AssignedToStaff --> ClosedArchived : Resolved
    EscalatedNeedsAdmin --> ClosedArchived : Resolved by Admin
    ClosedArchived --> [*]
```

#### Encrypted Media Upload Lifecycle

```mermaid
stateDiagram-v2
    direction TB

    [*] --> QUEUED : Encrypt local ciphertext job
    QUEUED --> CREATING_SESSION : No saved mediaId
    QUEUED --> UPLOADING : Resume saved upload session
    CREATING_SESSION --> UPLOADING : Persist session before PUT
    UPLOADING --> FINALIZING : Ciphertext transferred to R2
    FINALIZING --> COMPLETE : Verify remote size and publish file record
    COMPLETE --> [*]

    CREATING_SESSION --> FAILED : Network or auth error
    UPLOADING --> FAILED : Transfer interrupted
    FINALIZING --> FAILED : Byte count or hash mismatch
    FAILED --> QUEUED : Retry reusing stored job

    QUEUED --> CANCELLED : User cancels upload
    UPLOADING --> CANCELLED : User cancels upload
    CANCELLED --> [*]

    note right of UPLOADING
        Up to 16 MiB uses one PUT and restarts on failure.
        Above 16 MiB uses 8 MiB multipart parts and skips completed parts.
    end note
```
