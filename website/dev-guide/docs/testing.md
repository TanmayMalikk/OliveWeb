# Testing Strategy & Code Coverage

Olive Branch runs unit tests, instrumentation UI tests, Cloud Functions unit tests, and Firebase security rule emulator tests against an `85%` line coverage gate, combined into an HTML coverage report.

---

## 1. Levels of Testing

| Level | Component / Scope | Framework & Tooling | Test Volume | What It Verifies |
| --- | --- | --- | --- | --- |
| **Unit and Component Tests** | Android (`app/`) | JUnit 4, Robolectric `4.18.1`, Mockito, Compose UI Test | **1,150** tests | Crypto/keysets, OPAQUE recovery flows, `EncryptedVault`, input/password policies, repositories, ViewModel/session controllers, Compose screen interactions |
| **Unit Tests** | Cloud Functions (`functions/`) | Node.js `node:test`, `c8` | **192** tests (`185` pass standalone + `7` emulator gated) | Account creation/deletion, custom claims, R2 presigned upload tickets, safety plan merges, consultation routing, ticket numbers, emails, fitness AI/Stripe, OPAQUE validation |
| **Unit Tests** | VoIP API (`website/voip-library/`) | Node.js `node:test` | Route unit suite | Firebase ID token verification, call creation/accept/decline/end, LiveKit room JWT issuance, FCM token registration |
| **Integration and Security Rules** | Firebase Backend (`firebase/`) | Firebase Emulator Suite (`auth`, `firestore`, `database`, `storage`), `@firebase/rules-unit-testing` | **64** tests | Default deny rules, role based access, file/media sharing grants, friend invite concurrency, consultation ticket flows, RTDB call/location isolation, OPAQUE callables |
| **Instrumented Device UI Tests** | Android (`app/src/androidTest/`) | AndroidJUnitRunner, Compose UI Test, Espresso (isolated per method) | **224** test methods | Real emulator flows, permissions, TalkBack accessibility, blackout, biometric/PIN lock, camera/PDF, onboarding, keyboard visibility, password/PIN rotation, maps, fitness |
| **Static Analysis and Security** | Repo wide | Gradle `:checkArchitecture`, Android Lint (`:app:lintDebug`), `npm audit --omit=dev` | Every run | Feature folder boundaries, UI to data isolation, Android Lint checks, production npm dependency vulnerabilities |

---

## 2. Devices and Screen Privacy Checks

Following our project test plan.

- **Phones and Emulators.** Automated UI suites run on a **Google Pixel 10** emulator (Android 37), along with manual checks for layout, keyboard behavior, back gestures, Wi-Fi and cellular switching, and notifications on physical **Pixel 9 and Pixel 9a** phones.
- **Screen Capture and Recording Privacy (`FLAG_SECURE`).** Both manual and automated checks confirm that screenshots and screen recordings on private screens show only black pixels, recent app previews stay blank, and Android `"Screenshot detected"` / `"Screen recording detected"` events lock back to the cover right away and log into private Activity History.

---

## 3. Code Coverage Results (85% Minimum Gate)

Every component is checked by `scripts/check_coverage.py` against an **85.00% line coverage threshold** and combined into `build/reports/coverage/index.html` by `scripts/coverage_dashboard.py`.

| Component | Coverage Tool & Format | Lines Covered / Total | Line Coverage | Threshold | Status |
| --- | --- | --- | ---: | ---: | --- |
| **Android (`app/`)** | JaCoCo (Unit + Device combined) | `42,521 / 46,534` | **91.38%** | 85.00% | **PASS** |
| **Cloud Functions (`functions/`)** | `c8` (LCOV) | `5,229 / 5,561` | **94.03%** | 85.00% | **PASS** |

> **Coverage Reports**
> - Combined Project Dashboard at `build/reports/coverage/index.html`
> - Android Combined and Unit Reports at `app/build/reports/coverage/combinedDebug/html/index.html` and `app/build/reports/coverage/test/debug/index.html`
> - Cloud Functions Report at `functions/coverage/index.html`

---

## 4. Running the Test Suites

### Full Suite Scripts (`test-all.bat` / `test-all.sh`)

Run all Android and backend checks, or attach a disposable emulator for device UI tests and combined coverage.

```powershell
# Windows (standard suite)
.\test-all.bat

# Windows (with coverage, phone emulator, and continue-on-failure)
powershell -ExecutionPolicy Bypass -File .\scripts\Test-All.ps1 -WithCoverage -WithDeviceTests -DeviceSerial emulator-5554 -KeepGoing

# Re-run only device UI tests + combined coverage merge
powershell -ExecutionPolicy Bypass -File .\scripts\Test-All.ps1 -WithCoverage -WithDeviceTests -DeviceTestsOnly -DeviceSerial emulator-5554 -KeepGoing
```

```bash
# macOS / Linux
./test-all.sh
./test-all.sh --with-device-tests --device-serial emulator-5554
```

### Individual Suite Commands

```bash
# Android architecture, compilation, unit tests, and lint
./gradlew checkArchitecture :app:testDebugUnitTest :app:lintDebug

# Cloud Functions tests & audit
npm --prefix functions run test:coverage
npm --prefix functions audit --omit=dev

# Firebase Emulator rules + callable integration tests
npm --prefix firebase run test:all
```

### Running Each Device Test Separately

Android 17 can crash its activity handler when many Compose screens replace one another in one long test run. To keep test state clean and spot any failing test fast, `scripts/Test-All.ps1` runs **each `@Test` method in its own `am instrument` run** with `-e clearPackageData true`, blocks running on physical phones (`ro.kernel.qemu == 1`), grants needed permissions first, sets a temporary test PIN `246810` for lock tests, and always clears that PIN in a `finally` block.

### Continuous Integration (`.github/workflows/ci.yml`)

GitHub Actions runs parallel CI jobs on pull requests (`android-unit`, `functions-unit`, `android-build-and-lint`, `functions-audit`, `firebase-rules`), uploads coverage reports as 14 day artifacts, and opens or updates a `CI failure on default branch` GitHub issue if a default branch run fails.
