# Emergency Walkthrough & Coverage (to be completed by product audit)
## Requirements
- Every implemented cover app appears (real name, icon, interface). Every real user type appears with purpose, access, permissions, relations.
- Centrepiece: respectful end-to-end emergency story across users/devices: everyday cover use -> discreet access (demo PIN) ->
  presenter-triggered genuine emergency feature -> recipient device receives it (real sync) -> response/acknowledgement -> quick exit to cover.
- Emergency actions only by deliberate presenter interaction; never automatic. Never contact real people / 911 / hotlines.
  External integrations in test mode; document what is real vs test. Provide a reset procedure for demo accounts/state.
- Animated "signal paths" are illustrative only; real delivery must be verified in the demo environment.

## Audit results
Audit (source-only; details and paths in COVERAGE.md and ASSET_MANIFEST.md).

**Roles** (`data/account/UserProfile.kt:157`): User (cover + Safe app, sends emergencies); Safe Contact ("Olive Branch" shell, `BranchLauncher`, linked via friend invites, `ui/users/safecontact/`); Staff ("Olive Tree", `ui/users/staff/StaffDashboard.kt`, staff help requests); Admin ("Olive Tree", `ui/users/admin/AdminDashboard.kt`, creates accounts via `functions/src/adminAccounts.js`, receives emergencies).

**Covers** (`CoverType`, `UserProfile.kt:176`): Olive Fitness (`FitnessLauncher`, on by default), Daily Digest (`NewsLauncher`, off by default). Olive Branch and Olive Tree are role shells, not user-chosen covers. Little Grove is the public web game cover (`web/site.config.json`). Wear: Olive Fitness.

**Emergency flow (real vs test)**
1. Cover screen (`SessionScreen.Cover`). Long-press the cover olive for 2 s (`ui/covers/DiscreetCoverEntrySettings.kt:84,100`). Only User role, only on cover (`sendCoverEmergency`, L335).
2. App starts admin location sharing, builds the report, calls `emergencyStart` (`functions/src/emergencyReports.js:96`), which writes `emergencyReports/{id}` and lists admin recipients. Cover shows a confirmation for 3.5 s; failure shows a toast.
3. Report PDF includes the user's entries and coordinates (`SafetyDocumentController.kt`, `EmergencyReportPdf.kt`), is queued for upload to the recipients, and appears in Documents.
4. Admin receives: push notice (`notifyEmergency`, `LocalNotificationEventHandler.kt:254`: "Emergency alert. Open Emergency response..."), email (`emailOnEmergencyCreated`, `emailNotifications.js:575`), and an in-app list (`AdminEmergencyResponse.kt`, `AdminPage.Emergencies`, title "Emergency response").
5. Admin response: "Open report PDF", "Track live location", then "Mark as resolved" / "Reopen request" (`emergencyResolve` / `emergencyReopen`, `functions/src/emergencyReports.js:134-135`). No separate acknowledgement step.
6. Quick exit (`SessionNavigation.kt:51`) returns the User to the cover.
- In-app SOS: Safe app support menu > Emergency (`UserDashboard.kt:336-345`).
- External actions: only user-initiated dialer (`ACTION_DIAL`) for hotlines and locations. No automatic call, SMS, or 911 in code.
- **Not real in this flow:** Safe Contacts are not notified of emergencies (no code path). Local mode (`oliveLocalTest` / `FIREBASE_CONFIGURED=false`, `app/build.gradle.kts:13`) cannot deliver cross-user events: admin list is empty and the cloud callable is not reached.
- **Needs test mode / Firebase build:** all steps 1-5 need a Firebase-connected build. Source config is present (`app/google-services.json`) and no `oliveLocalTest` flag is set, so a source build is Firebase-connected. Installed device build was not verified.

**Demo accounts** (`functions/scripts/provision-demo-accounts.js`): demouser (User), demosafe (Safe Contact), demostaff (Staff), demoadmin (Admin). Live provisioning not verified. Credentials are not reproduced here.

## Demo narrative (genuine functionality only)
1. Everyday: User phone (live) on its cover (Daily Digest on emulator-5554).
2. Access (hold user): double-tap the cover olive -> demo PIN -> Olive Branch "Your safe space".
3. Check-in (hold safe): Safe Contact (live 2nd device, Olive Branch) sends "Checking in. Are you safe today?" - real Messages.
4. Reply (hold user): User replies; optional in-app call (Olive Branch VoIP, both devices).
5. Alert (hold user, presenter-only): long-press cover olive 2 s -> `emergencyStart` -> Olive Tree admins (push, EMAIL, in-app "Emergency response").
6. Response: no live admin session in this setup -> described honestly on screen (not live).
7. Exit (hold user): Quick exit -> cover.

## Safety notes / blockers for the live emergency step
- Step 5 writes to the configured Firebase project and emails every admin recipient listed there. Only perform it if that project's admins are
  demo accounts (e.g. demoadmin) - otherwise skip it and narrate. Nothing in the presentation triggers it automatically.
- Safe Contacts are not notified of emergencies in code; the film does not claim they are.
- Hotline screens show real public crisis numbers; never tap call.
- Reset: delete demo messages/emergency docs only via the project's admin tooling on demo accounts (functions/scripts) - not automated here.
