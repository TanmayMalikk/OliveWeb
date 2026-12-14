# Olive feature inventory

Source: repo root `C:\Users\Tanma\StudioProjects\FinalPres`. Paths are relative to the repo root.

## 1. Product naming

- **Olive Branch** (`app/src/main/res/values/strings.xml:256`) is the product name in the README title and the hidden-app name for the Safe Contact role. Recent-app title for Safe Contacts is `olive_branch` (`OliveActivity.kt` ~L582).
- **Olive Tree** (`strings.xml:312`) is the name of the Staff and Administrator workspace (`OliveActivity.kt` ~L582; `ui/users/admin/AdminDashboard.kt:195`). The `wear` module is separate.
- **Olive Fitness** (`olive_fitness` string) is the fitness cover app for Users.
- **Daily Digest** (`ui_daily_digest`) is the news cover app for Users (`CoverType.NEWS` in `data/account/UserProfile.kt:177`).
- **Little Grove** is the public web game cover (`web/`, README "Web portal").
- Each launcher icon is a separate activity-alias, so the displayed name and icon differ from the real package (`com.olive.app`).

## 2. Cover apps (Android)

All aliases target `.OliveActivity` (`app/src/main/AndroidManifest.xml` L117-151).

| Launcher alias | Enabled by default | Cover |
| --- | --- | --- |
| `.FitnessLauncher` | yes | Olive Fitness |
| `.NewsLauncher` | no | Daily Digest |
| `.BranchLauncher` | no | Olive Branch (Safe Contact) |
| `.TreeLauncher` | no | Olive Tree (Staff/Admin) |
| `.OliveLauncher` | exported, no alias | Launcher forwarding activity |

Cover UI: `app/src/main/java/com/olive/app/ui/covers/{news,fitness}`.

**Entry mechanism:** a small olive icon (`ui/covers/DiscreetCoverEntrySettings.kt`) on every cover. A double-tap calls `beginDiscreetEntry()` (`ui/session/SessionInfrastructure.kt:196`), which asks for the app PIN or device-lock grant. A long-press on the olive (User role only) sends a cover emergency (`sendCoverEmergency`, same file L335). Exact entry-gesture settings live in the Cover & entry settings tab.

## 3. Hidden-app features

| Feature | Status | Evidence |
| --- | --- | --- |
| App PIN / device-lock entry | IMPLEMENTED | `security/DeviceStore.kt` (`SafeEntryMethod` L990, `pinVerifier`, `lockedUntil`, `pinLockouts`); `ui/users/shared/navigation/AppScreenNavigation.kt:832` |
| Quick exit | IMPLEMENTED | `ui/session/AccountSessionController.kt:61,318`; `OliveActivity.kt:477`; VoIP quick-exit action in `OliveActivity.kt:139` |
| Failed-attempt history | IMPLEMENTED | `data/account/UserProfile.kt:268` (`FailedAttempt`) |
| Safety contacts (Safe Contact role, friend invites) | IMPLEMENTED | README "Safe Contact"; `ui/session/SessionSafetyPlans.kt` |
| SOS / emergency report | IMPLEMENTED | long-press olive (`DiscreetCoverEntrySettings.kt:253`); `ui/users/user/documents/EmergencyReportPdf.kt`; admin response center (README) |
| Live location sharing | IMPLEMENTED | `data/location/LocationSharingRepository.kt`; `ui/users/user/location/UserLocationScreen.kt` |
| Secure notes | IMPLEMENTED | `ui/users/user/notes/UserNotesScreen.kt`, `UserNoteTrashScreen.kt` |
| Documents / image storage (encrypted) | IMPLEMENTED | `data/safety/SecureDocumentRepository.kt`; `data/media/MediaUploadWorker.kt`; `ui/users/user/documents/` |
| Journaling / evidence (incidents, notes with attachments) | IMPLEMENTED | `data/account/UserProfile.kt`; README "Notes and incidents" |
| Safety plan | IMPLEMENTED | `data/safety/SafetyPlanRepository.kt`; `ui/users/shared/safetyplan/SafetyPlanScreen.kt` |
| Hotlines directory | IMPLEMENTED | `data/safety/HotlineDirectory.kt` |
| Feature walkthrough | IMPLEMENTED | `ui/users/shared/walkthrough/` |
| On-device translation | REMOVED | commit `53b95a00` "Remove on-device translation"; only UI i18n remains (en, fr, es, ar, zh) |
| Screen-capture / recent-app blanking | PARTIAL (off) | `res/values/booleans.xml:4` `screen_capture_protection_enabled=false`; `security/DeviceStore.kt:1055`; `OliveActivity.kt:497` applies `FLAG_SECURE` only when enabled |
| Color-blind filters | PLANNED | README "Languages and accessibility" (backlog) |

Notes: no hard-coded secrets were read or copied. `FLAG_SECURE` is referenced in `OliveActivity.kt` (L80, L366, L497-498) and in androidTest checks, but it is gated by the disabled toggle above.

## 4. Wear OS app (`wear/`)

- Package `com.olive.app.wear`, applicationId `com.olive.app` (`wear/build.gradle.kts`).
- Fitness companion screen (`wear/src/main/java/com/olive/app/wear/WatchFitnessScreen.kt`).
- Watch sensors: heart-rate and steps via SensorManager and Health Services (`WatchFitnessRepository.kt`).
- Tile service: `OliveActivityTileService` (`WatchFitnessTiles.kt`).
- Background sync with the phone: `WatchBackgroundSync.kt`, `DataClient` listener.
- Tests: `wear/src/test/...` and `wear/src/androidTest/...`.

## 5. Web companion (`web/`, `website/`)

- `web/`: React + TypeScript + Vite portal. Dev server: `npm run dev` in `web/` (`web/package.json`), serves at http://127.0.0.1:5173 (`web/vite.config.ts`). Production preview: `npm start` on port 4173. Setup in `web/README.md`.
- Routes (`web/src/main.tsx` ~L111-125): `/` public Little Grove games, `/get` download page, `/account*` auth page. Site modes `user`, `download`, `admin` (`web/src/sites/SiteRouting.ts`).
- `website/dev-guide/`: static developer docs (`index.html`, `docs/*.md`). It is a starter template with placeholder text. `website/voip-library/`: Firebase-authenticated LiveKit token API.

## 6. Brand tokens

Android (`app/src/main/java/com/olive/app/ui/shared/OliveColors.kt`):
- `OliveGreen #354E2C`, `Ink #253322`, `Cream #FAF9F5`, `Muted #39492D`, `PaleOlive #E3EEDB`, `SageGreen #CDE0C3`, `OliveBrown #7A5326`, `OliveError #7A221E`.
- Dark theme (`ui/shared/OliveDesignSystem.kt` ~L235): primary `#B4D5A1`, background `#17181A`, surface `#272A2E`.
- Leaf/bark drawing colors in `OliveDesignSystem.kt` L177-187 (`LeafBodyMid #6E8B3D`, `BranchBarkDark #5D4037`).
- Typography: Material default family (`OliveDesignSystem.kt` L189-192). No custom font files in `app/src/main/res/font`.

Web (`web/src/styles/base.css`):
- `--olive #354e2c`, `--ink #243321`, `--paper #f5f6ee`, `--line #d6dfd0`.
- Sans stack: "Avenir Next", "SF Pro Text", "Segoe UI Variable", system-ui. Serif (headings): "Charter", "Iowan Old Style", Georgia.
- `website/dev-guide/styles.css`: DM Sans, DM Mono, Newsreader (Google Fonts).

Logo and icon assets (best first):
- `app/src/main/res/drawable-nodpi/welcome_olive_logo.png` (134 KB, in-app welcome logo)
- `web/public/icons/olive-512.png` (15 KB), `olive-192.png`, `web/public/icons/olive.svg`
- Launcher vectors: `app/src/main/res/drawable/ic_launcher_{branch,tree,news,fitness,game}_foreground.xml`
- `web/public/icons/{daily-digest,fitness,game}.svg` and `-512/-192.png`
- `public/assets/aistudio/image_a569e234.png` (71 KB, root)

## 7. Demo media (`demo-recordings/`)

| File | Type | Size |
| --- | --- | --- |
| `duo2_safe.webm` | WebM video | 122 MB |
| `duo2_user.webm` | WebM video | 114 MB |
| `duo_safe_contact.webm` | WebM video | 184 MB |
| `safe_contact.webm` | WebM video | 37 MB |
| `user_entry_tour.webm` | WebM video | 77 MB |
| `web/*.mp4` (5 files: same names) | MP4 video | 0.4 to 1.0 MB each |
| `web-src.tgz` | source archive | 504 KB |

## 8. Demo and debug flags

- `app/build.gradle.kts` L13: `firebaseConfigured` is false when `google-services.json` is missing or `oliveLocalTest=true`. This sets `BuildConfig.FIREBASE_CONFIGURED`. Local mode then uses the `"demo"` encrypted vault (`ui/session/SessionInfrastructure.kt:63`) and `"demo-activity"`. `data/safety/SafetyPlanSyncWorker.kt:408` uses `safety-demo`.
- `functions/scripts/`: `provision-load-test-accounts.js`, `load-test-account-fixtures.js`, `load-test-location-simulation.js`, `delete-load-test-accounts.js` create synthetic accounts and locations.
- README "Demo accounts": provisioned user `demosafe` (Safe Contact).
- `docs/LOAD_TESTING.md`: load-test data flow.
- `docs/DISTRIBUTION.md` L90-99: Wear install uses `adb pair` / `adb connect` / `adb install`.
- App Check debug token: README "Firebase App Check debug token".
