# VoIP Architecture

Olive Branch handles voice calls between signed in users and safe contacts through a Firebase authenticated Node.js signaling API (`website/voip-library/`) paired with **LiveKit Cloud** WebRTC rooms and **Firebase Realtime Database** call records.

---

## System Data Flow

```mermaid
flowchart LR
    Android["Android App<br/>VoipManager + LiveKitAudioSession"]
    Api["VoIP API<br/>website/voip-library"]
    FirebaseAuth["Firebase Authentication"]
    Database[("Firebase Realtime Database")]
    FCM["Firebase Cloud Messaging"]
    LiveKit["LiveKit Cloud"]

    Android -- "Firebase ID token; create/respond/end calls" --> Api
    Api -- verify identity --> FirebaseAuth
    Api -- "call membership and status" --> Database
    Api -- "send invitations" --> FCM
    Api -- "create room-scoped access token" --> LiveKit
    Android -- "connect using returned URL and token" --> LiveKit
    FCM -- incoming call notification --> Android
```

> See **Sequence UML Diagram for VoIP Voice Call Signaling** in [UML Diagrams](#/uml-diagrams) for the step by step call sequence.

---

## How Calls Stay Secure

1. **Firebase Login Checks.** Every route except `GET /health` requires `Authorization: Bearer <Firebase ID token>`. The server verifies the token with Firebase Admin SDK instead of keeping any shared API key in the Android app.
2. **Server Only Call Records.** `firebase/database.rules.json` blocks clients from reading or writing `calls/*` and `users/{uid}/fcmTokens/*` directly. Only the VoIP server updates call records using Firebase Admin access.
3. **Private LiveKit Room Tokens.** `LIVEKIT_API_KEY` and `LIVEKIT_API_SECRET` stay only on the Hostinger server (`voip.yourolivebranch.ca`). Callers get a 1 hour token limited to their UID and `call-{callId}`, and only after the server confirms they belong to an `active` call.
4. **Disguised Call Notifications.** Call invites arrive as silent data only FCM pushes. On Android, `OliveNotificationManager.showIncomingCall` shows a neutral lock screen notice from `CoverNotificationIdentity` so caller names stay hidden.

---

## HTTP API Endpoints (`website/voip-library/src/`)

| Method & Route | Request & Behavior | Authorization Check |
| --- | --- | --- |
| `GET /health` | Returns process health status (`200 OK`) | Public (returns no user data) |
| `POST /auth/verify` | Verifies Firebase ID token and returns `{ uid, email }` | Valid Firebase ID token |
| `POST /api/calls` | Creates `calls/{callId}` in RTDB (`active`), marks invitees as `pending`, sends FCM invitations | `callerId` must match verified token UID. Invitees must exist in Firebase Auth |
| `GET /api/calls` | Lists active calls for the signed in user | Caller or accepted participant |
| `GET /api/calls/invitations?userId=...` | Lists pending incoming call invitations | `userId` must match verified token UID |
| `POST /api/calls/{callId}/accept` | Marks a pending participant as `accepted` | `userId` must match verified UID and be `pending` |
| `POST /api/calls/{callId}/decline` | Marks a pending participant as `declined` | `userId` must match verified UID and be `pending` |
| `POST /calls/token` | Returns `{ callId, serverUrl, roomName, token }` (1h LiveKit JWT) | Caller or `accepted` participant on an `active` call |
| `POST /calls/end` (alias `DELETE /api/calls/{callId}`) | Sets call `status` to `ended` and sets `endedAt` | Call owner (`callerId`) only |
| `POST /notifications/send` | Resends an FCM invite to a pending recipient | Call owner only. Target must be `pending` |
| `POST /notifications/register` / `DELETE /notifications/register` | Registers or removes `{ deviceId, token }` under `users/{uid}/fcmTokens/{deviceId}` | Signed in UID only |

---

## How the Android App Handles Calls (`VoipManager` & `LiveKitAudioSession`)

- **Registering for Calls.** `VoipPushTokenRegistration.registerCurrentToken(context)` sends the device FCM token after sign in and whenever the token refreshes. `unregisterCurrentDevice(context)` removes it on sign out.
- **Quick Exit Cleanup.** Pressing Quick Exit or triggering screenshot/recording protection runs `calls.finish(...)`, hanging up any open LiveKit voice call and returning straight to the cover app.
