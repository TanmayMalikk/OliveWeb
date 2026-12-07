# Setup & Technologies

This page lists the languages, libraries, versions, and hardware requirements used in the Olive Branch Android app and backend services, plus steps to set up a local development environment.

---

## Technologies & Dependencies

### 1. Android Mobile App (`app/`)

| Category | Technology / Library | Version / Target | Purpose |
| --- | --- | --- | --- |
| **Language and Build** | Kotlin, Android Gradle Plugin, Gradle | Kotlin / AGP / Gradle `9.9.2` | Android codebase and build scripts |
| **Android SDK** | `compileSdk` / `targetSdk` / `minSdk` | `37.2` / `37` / `28` (Android 9+) | OS compatibility, `FLAG_SECURE`, and API 34/35 capture callbacks |
| **JDK** | Java Toolchain | JDK `17` (Android Studio JBR) | Kotlin/Java compilation and unit test runs |
| **UI Toolkit** | Jetpack Compose BOM, Material 3, Material Icons Extended | `2026.11.01` | Declarative UI, adaptive layouts, and accessibility semantics |
| **Lifecycle and State** | `activity-compose`, `lifecycle-viewmodel-compose`, `lifecycle-viewmodel-ktx` | `1.13.0`, `2.11.1` | Activity hosting, ViewModel state flows, and coroutine scopes |
| **Navigation and Media** | `appcompat`, CameraX (`camera-*`), Media3 (`common`, `effect`, `transformer`), Coil 3 | `1.8.0`, `1.7.0`, `1.11.1`, `3.6.3` | Locale switching, photo/video capture, media compression, image loading |
| **Firebase Client** | Firebase BOM (`auth`, `firestore`, `database`, `storage`, `functions`, `messaging`, `installations`, `appcheck-playintegrity`, `appcheck-debug`) | `35.2.0` | Authentication, cloud data, realtime signaling, push notifications, and Play Integrity App Check |
| **Security and Crypto** | `androidx.biometric`, Android Keystore, `kotlinx-serialization-json` | `1.1.0`, `1.13.0` | Biometric/device lock prompts, AES-GCM local vault, keyset/OPAQUE serialization |
| **Networking and VoIP** | OkHttp, LiveKit Android SDK | `5.5.1`, `2.30.0` | Cloudflare R2 presigned transfers, HTTP calls, and WebRTC voice rooms |
| **Fitness, Maps and Billing** | Health Connect, Play Services Location, Stripe Android, ML Kit Barcode, Apache Commons Math, Jsoup | `1.1.0`, `21.4.0`, `23.26.0`, `17.3.0`, `3.6.1`, `1.24.1` | Step/vitals sync, GPS tracking, AI subscription checkout, barcode scan, nutrition math, RSS/article parsing |
| **Background Work** | WorkManager | `2.12.0` | Offline message retries, history sync, upload recovery, and coalesced notifications |
| **Testing** | JUnit 4, Robolectric, Mockito, Compose UI Test JUnit4, Espresso | `4.13.2`, `4.18.1`, `5.24.0`, `1.3.0` / `3.7.0` | JVM unit tests, Robolectric UI tests, and isolated emulator Compose tests |

### 2. Backend Services (`functions/`, `firebase/`, `website/voip-library/`)

| Service | Technology / Library | Version | Purpose |
| --- | --- | --- | --- |
| **Cloud Functions (`functions/`)** | Node.js `22`, `firebase-functions`, `firebase-admin`, `@aws-sdk/client-s3`, `@aws-sdk/s3-request-presigner`, `@serenity-kit/opaque`, `nodemailer`, `stripe`, `c8` | Node `22`, `7.4.0`, `14.5.1`, `3.1185.0`, `1.1.0`, `10.6.3`, `23.2.0`, `12.0.0` | Auth role claims, R2 presigned uploads, OPAQUE recovery, safety plans, email alerts, fitness AI, and Stripe billing |
| **Firebase Rules (`firebase/`)** | `firebase-tools`, `@firebase/rules-unit-testing`, `firebase`, Node test runner | `15.38.1`, `6.0.0`, `13.4.0` | Firestore, RTDB, and Storage emulator rules and callable integration tests |
| **VoIP API (`website/voip-library/`)** | Node.js `>=22.16.0`, `firebase-admin`, `livekit-server-sdk` | `14.5.1`, `2.20.1` | Firebase ID token verification, RTDB call records, FCM invites, LiveKit room JWT signing |

---

## Target Android Hardware Requirements

Olive Branch runs on standard Android smartphones (Android 9 / API 28 or newer) with no custom hardware required.

- **Network.** Wi-Fi or mobile data for Firebase sync, encrypted chat, Cloudflare R2 media uploads, and VoIP calls (core notes and safety plan edits also work offline).
- **Location / GPS.** Optional runtime location permission for incident map coordinates, live location sharing, route navigation, and outdoor fitness tracking.
- **Internal Storage.** Device storage for `EncryptedVault`, temporary encrypted media upload chunks (`cacheDir`), and offline safety plans.
- **Camera and Microphone.** Used when recording voice notes, taking protected in app photos/videos, scanning barcodes, or joining VoIP calls.
- **Touchscreen.** Standard touch interaction with Quick Exit and accessibility semantics support.

---

## Prerequisites for Local Setup

Install these developer tools before cloning and running the project.

1. **Android Studio** (with Android SDK Platform `37.2`, Android SDK Platform Tools, and bundled **JDK 17**).
2. **Java 21** (recommended for the Firebase Storage rules emulator via `OLIVE_FIREBASE_JAVA_HOME`, avoiding Java 25 warnings).
3. **Node.js 22** (or Node 24 for Firebase CLI tooling. `functions` targets Node `22`) and **npm**.
4. **Python 3** (standard library only. Used by `scripts/coverage_dashboard.py`, `scripts/check_coverage.py`, and `test-all.sh`).
5. **Git** (`git clone`).

---

## Step by Step Local Setup

### Step 1. Clone the Repository

```bash
git clone https://github.com/macewanCS/F26_D1.git
cd F26_D1
```

### Step 2. Configure the Android App (`app/`)

1. Open the repository root in **Android Studio** and let Gradle fill in `sdk.dir` inside `local.properties`.
2. Copy the keys from `local.properties.example` into your git ignored `local.properties` file.
  - `GEOAPIFY_API_KEY` (address search and reverse geocoding)
  - `MAPBOX_ACCESS_TOKEN` (live map and turn by turn directions)
  - `REALTIME_DATABASE_URL` (Firebase Realtime Database URL)
  - `VOIP_API_BASE_URL` (HTTPS URL of the VoIP server, or `http://10.0.2.2:3000` for local emulator testing)
  - `UPDATE_MANIFEST_URL` (defaults to `https://yourolivebranch.ca/api/android/releases/latest`)
3. **Firebase vs. Local Mode**
  - **Connected mode.** Put the project's `google-services.json` file at `app/google-services.json`. On debug builds, launch the app, look for `debug token` in Logcat, and add that App Check debug token in the Firebase Console.
  - **Local only mode.** If `app/google-services.json` is missing or you pass `-PoliveLocalTest=true` to Gradle, the `google-services` plugin is skipped and the app runs offline with local encrypted accounts.
4. Build and run the `:app` configuration on an emulator (API 28+) or an Android phone.

### Step 3. Set Up Cloud Functions and Firebase Emulators (`functions/` and `firebase/`)

```bash
cd functions
npm ci

cd ../firebase
npm ci
```

Run the Firebase Emulator Suite tests (Firestore, Realtime Database, and Storage rules plus OPAQUE recovery callables).

```bash
npm run test:all
```

### Step 4. Set Up the VoIP Server (`website/voip-library/`)

```bash
cd website/voip-library
npm install
```

Set `GOOGLE_APPLICATION_CREDENTIALS` (pointing to a test project service account JSON outside the repo), `FIREBASE_DATABASE_URL`, `LIVEKIT_URL`, `LIVEKIT_API_KEY`, and `LIVEKIT_API_SECRET`, then run.

```bash
npm test    # Run route tests with Firebase and LiveKit fakes
npm start   # Start the HTTP server (default port 3000)
```

### Step 5. Run a Quick Check

From the repository root, run the Android and backend test suites (see [Testing & Code Coverage](#/testing) for all options).

```powershell
# Android architecture, unit tests, and lint
.\gradlew.bat checkArchitecture :app:testDebugUnitTest :app:lintDebug

# Cloud Functions and Firebase Emulator rules
npm.cmd --prefix functions run test:coverage
npm.cmd --prefix firebase run test:all
```

```bash
# macOS / Linux
./gradlew checkArchitecture :app:testDebugUnitTest :app:lintDebug
npm --prefix functions run test:coverage
npm --prefix firebase run test:all
```
