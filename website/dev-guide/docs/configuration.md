# Configuration & Deployment

Olive Branch keeps public Android app keys separate from server secrets across the Android build, Cloud Functions, Firebase security rules, and the VoIP server.

---

## Android Build Settings

### `local.properties` (Not Tracked in Git)

Lives in the repo root and is read by `app/build.gradle.kts`.

| Property | Needed For | What It Sets | Example |
| --- | --- | --- | --- |
| `sdk.dir` | All builds | Path to your local Android SDK (use forward slashes on Windows) | `C:/Users/<name>/AppData/Local/Android/Sdk` |
| `GEOAPIFY_API_KEY` | Release builds | Geoapify key for address search and reverse lookup | `""` (leave blank locally if unused) |
| `MAPBOX_ACCESS_TOKEN` | Release builds | Mapbox public token for the map and turn by turn directions | `""` |
| `REALTIME_DATABASE_URL` | Cloud RTDB | Firebase Realtime Database URL | `https://olive-21239-default-rtdb.firebaseio.com` |
| `VOIP_API_BASE_URL` | Voice calls | Live VoIP server URL (or `http://10.0.2.2:3000` on an emulator) | `https://voip.yourolivebranch.ca` |
| `UPDATE_MANIFEST_URL` | Optional | HTTPS endpoint for signed APK update checks | `https://yourolivebranch.ca/api/android/releases/latest` |

### `keystore.properties` (Release Signing, Not Tracked in Git)

Checked by `:app:verifyReleaseConfiguration` before `:app:assembleRelease` builds a release APK.

| Property | What It Sets |
| --- | --- |
| `storeFile` | Path to the `.jks` signing keystore |
| `storePassword` | Password for the keystore |
| `keyAlias` | Signing key name (`olive-release`) |
| `keyPassword` | Password for that key |

### Gradle Flags and App Resources

| Flag / Setting | What It Does |
| --- | --- |
| `-PoliveLocalTest=true` | Skips `google-services.json` so unit tests run locally offline. |
| `-PoliveDeviceCoverage=true` | Turns on JaCoCo code coverage when running tests on an Android emulator. |
| `OLIVE_VERSION_CODE` / `OLIVE_VERSION_NAME` | Overrides the Android app version code and name (`vMajor.Minor.Revision.Build`, such as `v1.0.0.0` = `100000000`). |
| `screen_capture_protection_enabled` (`res/values/booleans.xml`) | Default screenshot and screen recording toggle (defaults to `false`, and users can turn it on or off per account in Settings). |

---

## Hostinger VoIP Server Hosting

The Node.js 22 VoIP call server runs on Hostinger.

| Domain | Folder | Build Step | Start File | Routes |
| --- | --- | --- | --- | --- |
| `voip.yourolivebranch.ca` | `website/voip-library` | None | `src/start.js` | `/health`, `/auth/verify`, `/api/calls*`, `/calls/token`, `/calls/end`, `/notifications/*` |

---

## Cloud Functions & Firebase Secrets (`functions/`, `firebase/`)

### Server Secrets and Environment Settings

Stored in Firebase Functions secrets and environment settings (never checked into Git).

| Secret / Variable | Used In | What It Does |
| --- | --- | --- |
| `OPAQUE_SERVER_SETUP` | `opaqueRecovery.js` | Saved OPAQUE server key for password recovery (keep this fixed so existing recovery backups keep working) |
| Cloudflare R2 Keys (`R2_ACCOUNT_ID`, `R2_ACCESS_KEY_ID`, `R2_SECRET_ACCESS_KEY`, `R2_BUCKET_NAME`) | `mediaTickets.js`, `accountDeletion.js` | Used to create short lived R2 upload/download links and delete files when an account is removed |
| `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASS`, `EMAIL_FROM` | `emailService.js`, `emailNotifications.js` | Hostinger email server login and sender address for opt in email alerts (skipped safely if not set) |
| `FITNESS_STRIPE_SECRET_KEY` | `fitnessAiBilling.js` | Stripe key for the `CAD $5.99/week` Fitness AI Coach subscription and billing portal |
| `FITNESS_GEMINI_API_KEY` | `fitnessAi.js` | Server key for Gemini replies inside the Olive Fitness AI coach |
| `FATSECRET_CLIENT_ID`, `FATSECRET_CLIENT_SECRET` | `nutritionFoods.js` | Credentials for food and nutrition search in the fitness cover |

### Deploying Cloud Functions Safely

Deploy one Cloud Function at a time so you do not overwrite a teammate's changes.

```bash
firebase deploy --only functions:<functionName>
```

---

## VoIP Server Settings (`website/voip-library/`)

| Variable | Needed? | What It Sets |
| --- | --- | --- |
| `FIREBASE_DATABASE_URL` | Yes | Firebase Realtime Database URL for `calls` and `users/{uid}/fcmTokens` |
| `FIREBASE_SERVICE_ACCOUNT_JSON` | On Hostinger | Full Firebase Admin service account JSON (`GOOGLE_APPLICATION_CREDENTIALS` works locally) |
| `LIVEKIT_URL` | Yes | LiveKit Cloud WebSocket URL (`wss://...`) |
| `LIVEKIT_API_KEY` | Yes | LiveKit project API key |
| `LIVEKIT_API_SECRET` | Yes | LiveKit secret used by the server to create 1 hour call room tokens |
| `VOIP_API_PORT` / `VOIP_API_HOST` | No | Local port and host (defaults to `3000` and `0.0.0.0`. Hostinger passes `PORT` on its own) |
| `FIREBASE_CALLS_PATH` / `FIREBASE_USERS_PATH` | No | Optional Realtime Database folder names (default to `calls` and `users`) |

---

## Local Testing vs. Live App Behavior

| Area | Local / Test Mode | Live Production Mode |
| --- | --- | --- |
| **Accounts and Vaults** | Runs locally with `EncryptedVault` and no `google-services.json` (`-PoliveLocalTest=true`). | Uses Firebase Auth, Storage, Firestore, and Cloud Functions across real devices. |
| **Firebase Emulators** | Rule and backend tests in `firebase/` run against local Firestore (`8180`), RTDB (`9100`), and Storage (`9199`) emulators. | Runs against the live Firebase project (`olive-21239`) with Android Play Integrity checks. |
| **Trash Retention** | Automated test runs clear trashed notes after short test delays. | Cloud synced notes and incidents follow normal account trash rules. |
| **Email and Push Alerts** | Missing email settings log `"skipped"` without breaking sign ups or alerts. Push tests need real FCM tokens. | Hostinger SMTP sends opt in emails, and FCM sends silent call invites and sync alerts. |

---

## Common Setup Fixes

- **App Check errors on a debug phone or emulator.** Look for `Firebase App Check debug token` in Logcat and add that token in the Firebase Console. Every new emulator gets a fresh debug token.
- **Windows PowerShell blocks `npm` or `npx`.** Run `npm.cmd` or `npx.cmd` instead, or run `powershell -ExecutionPolicy Bypass -File .\scripts\Test-All.ps1 ...`.
- **Windows Store `python.exe` stub exits with code `9009`.** Put a real Python 3 install before `%LOCALAPPDATA%\Microsoft\WindowsApps` in your `PATH` (`scripts/Test-All.ps1` does this automatically).
