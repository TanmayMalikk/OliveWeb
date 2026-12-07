# Configuration & Deployment

Olive Branch separates build time public configuration from runtime server secrets across the Android app, Cloud Functions, Firebase security rules, and the VoIP signaling API.

---

## Android Build Configuration

### `local.properties` (Git Ignored)

Stored at the repository root and read by `app/build.gradle.kts`.

| Property | Required | Description | Default / Example |
| --- | --- | --- | --- |
| `sdk.dir` | Yes | Local Android SDK path (forward slashes on Windows) | `C:/Users/<name>/AppData/Local/Android/Sdk` |
| `GEOAPIFY_API_KEY` | Release | Geoapify key for address autocomplete and reverse geocoding (`[A-Za-z0-9_-]*`) | `""` (empty in local dev if unused) |
| `MAPBOX_ACCESS_TOKEN` | Release | Mapbox public token for live map and navigation (`[A-Za-z0-9._-]*`) | `""` |
| `REALTIME_DATABASE_URL` | Cloud RTDB | HTTPS Firebase Realtime Database URL | `https://olive-21239-default-rtdb.firebaseio.com` |
| `VOIP_API_BASE_URL` | VoIP | HTTPS VoIP API origin (or `http://10.0.2.2:3000` for emulator) | `https://voip.yourolivebranch.ca` |
| `UPDATE_MANIFEST_URL` | No | HTTPS endpoint for signed APK update checks | `https://yourolivebranch.ca/api/android/releases/latest` |

### `keystore.properties` (Release Signing, Git Ignored)

Required by `:app:verifyReleaseConfiguration` before running `:app:assembleRelease`.

| Property | Description |
| --- | --- |
| `storeFile` | Path to the `.jks` release keystore |
| `storePassword` | Keystore password |
| `keyAlias` | Signing key alias (`olive-release`) |
| `keyPassword` | Key alias password |

### Gradle Build Properties and Environment Variables

| Flag / Env Var | Description |
| --- | --- |
| `-PoliveLocalTest=true` | Skips `com.google.gms.google-services` so tests run locally without `google-services.json`. |
| `-PoliveDeviceCoverage=true` | Turns on JaCoCo device coverage instrumentation on `debug` APK builds. |
| `OLIVE_VERSION_CODE` / `OLIVE_VERSION_NAME` | Overrides Android `versionCode` and `versionName` (`vMajor.Minor.Revision.Build`, for example `v1.0.0.0` = `100000000`). |
| `screen_capture_protection_enabled` (`res/values/booleans.xml`) | Default resource toggle for screen capture blocking and recent app preview blanking (defaults to `false`. Users can toggle it per account in Privacy settings). |

---

## Hostinger VoIP Service Deployment

Olive Branch hosts the Node.js 22 VoIP token and signaling service on Hostinger.

| Public Domain | Root Directory | Build Command | Entry File | Routes Served |
| --- | --- | --- | --- | --- |
| `voip.yourolivebranch.ca` | `website/voip-library` | None | `src/start.js` | `/health`, `/auth/verify`, `/api/calls*`, `/calls/token`, `/calls/end`, `/notifications/*` |

---

## Cloud Functions & Firebase Configuration (`functions/`, `firebase/`)

### Server Secrets and Environment

Configured via Firebase Functions secrets and environment variables (never committed to Git).

| Secret / Variable | Used By | Purpose |
| --- | --- | --- |
| Cloudflare R2 Credentials (`R2_ACCOUNT_ID`, `R2_ACCESS_KEY_ID`, `R2_SECRET_ACCESS_KEY`, `R2_BUCKET`) | `mediaTickets.js`, `accountDeletion.js` | Short lived R2 upload and download links and object cleanup |
| `SMTP_USER` / `SMTP_PASS` (+ SMTP host/port) | `emailService.js`, `emailNotifications.js` | Hostinger SMTP credentials for opt in email alerts (skipped cleanly if absent) |
| `STRIPE_SECRET_KEY` / Webhook / Price Config | `fitnessAiBilling.js` | CAD `$5.99/week` Fitness AI Coach subscription checkout and customer portal |
| `GEMINI_API_KEY` | `fitnessAi.js` | Server side Gemini API calls for the Olive Fitness AI coach |
| FatSecret API Credentials | `nutritionFoods.js` | Server side food and nutrition search proxy |

### Deployment Rule for Cloud Functions

Deploy Cloud Functions individually by function name so teammates' parallel changes are not overwritten.

```bash
firebase deploy --only functions:<functionName>
```

---

## VoIP API Configuration (`website/voip-library/`)

| Variable | Required | Description |
| --- | --- | --- |
| `FIREBASE_DATABASE_URL` | Yes | Firebase Realtime Database URL for `calls` and `users/{uid}/fcmTokens` |
| `FIREBASE_SERVICE_ACCOUNT_JSON` | Hostinger | Full Firebase Admin SDK service account JSON stored in secret settings (`GOOGLE_APPLICATION_CREDENTIALS` supported locally) |
| `LIVEKIT_URL` | Yes | LiveKit Cloud WebSocket URL (`wss://...`) |
| `LIVEKIT_API_KEY` | Yes | LiveKit project API key |
| `LIVEKIT_API_SECRET` | Yes | LiveKit API secret used to sign 1 hour room scoped JWTs on the server |
| `VOIP_API_PORT` / `VOIP_API_HOST` | No | Local listener overrides (defaults to `3000` / `0.0.0.0`. Hostinger injects `PORT` automatically) |

---

## Local vs. Production Behavior

| Aspect | Local / Test Mode | Production Mode |
| --- | --- | --- |
| **Accounts and Vaults** | Android runs local `EncryptedVault` without `google-services.json` (`-PoliveLocalTest=true`). | Firebase Auth, Storage, Firestore, and Cloud Functions across Android clients. |
| **Firebase Emulators** | Rule and callable tests in `firebase/` run against local Firestore (`8180`), RTDB (`9100`), and Storage (`9199`) emulators. | Live Firebase project (`olive-21239`) with Android Play Integrity App Check. |
| **Trash Retention** | Local and automated test runs expire trashed notes after short test windows. | Cloud synced private entries follow account retention rules. |
| **Email and Push Delivery** | Missing SMTP settings log `"skipped"` without failing account actions. FCM needs real Firebase tokens. | Hostinger SMTP sends opt in emails. FCM sends data only call invites and sync alerts. |

---

## Troubleshooting

- **App Check errors on Android debug builds.** Check Logcat for the current emulator's `Firebase App Check debug token` and register it in the Firebase Console. New emulator instances generate new tokens.
- **Windows PowerShell blocks `npm` / `npx` `.ps1` shims.** Call `npm.cmd` / `npx.cmd`, or run `powershell -ExecutionPolicy Bypass -File .\scripts\Test-All.ps1 ...`.
- **Windows Store `python.exe` stub exits with code `9009`.** Put a full Python 3 installation ahead of `%LOCALAPPDATA%\Microsoft\WindowsApps` on `PATH` (handled automatically in `scripts/Test-All.ps1`).
