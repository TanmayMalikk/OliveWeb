# Coverage matrix

Audit of source only (repo root `C:\Users\Tanma\StudioProjects\FinalPres`). Paths are relative to the repo root. Timeline beat column is intentionally blank for the storyboard owner.

Status key: IMPLEMENTED = code path exists; PARTIAL = exists but not wired end to end; ASSET ONLY = file exists, nothing ships it; NEEDS FIREBASE = works only in a Firebase-connected build (not local mode).

## Roles (account types)

`AccountRole` enum: `data/account/UserProfile.kt:157` (values USER, SAFE_CONTACT, STAFF, ADMIN). Routing: `ui/session/SessionNavigation.kt:81-82`. Server role check: `functions/src/accountPolicy.js:5`.

| item | type | status | evidence path | timeline beat |
| --- | --- | --- | --- | --- |
| User ("User") | role | IMPLEMENTED, NEEDS FIREBASE for sync | `data/account/UserProfile.kt:157`; `ui/users/user/`; `functions/src/publicAccounts.js:12` | |
| Safe Contact ("Safe Contact") | role | IMPLEMENTED, NEEDS FIREBASE | `ui/users/safecontact/SafeContactDashboard.kt`; `ui/users/shared/messaging/FriendLists.kt`; `functions/src/publicAccounts.js:12` | |
| Staff ("Staff") | role | IMPLEMENTED, NEEDS FIREBASE | `ui/users/staff/StaffDashboard.kt:48` (`StaffPage`); `functions/src/organizationAccounts.js:7` | |
| Admin ("Admin") | role | IMPLEMENTED, NEEDS FIREBASE | `ui/users/admin/AdminDashboard.kt:47` (`AdminPage`); `functions/src/adminAccounts.js:92` (`adminCreateAccount`, requireAdmin) | |
| Demo accounts demouser / demosafe / demostaff / demoadmin | test data | PARTIAL (script exists, live provisioning not verified) | `functions/scripts/provision-demo-accounts.js:33-45`; README "Demo accounts" | |
| Admin creates Staff/Admin/other accounts | admin action | IMPLEMENTED | `functions/src/adminAccounts.js:92` | |

## Cover apps and launchers

`CoverType` enum: `data/account/UserProfile.kt:176` (NEWS, FITNESS only). Launcher switching: `ui/covers/DiscreetCoverEntrySettings.kt:268-300` (`CoverLauncher.apply`). Aliases: `app/src/main/AndroidManifest.xml:120-151`.

| item | type | status | evidence path | timeline beat |
| --- | --- | --- | --- | --- |
| Olive Fitness (`FitnessLauncher`, CoverType.FITNESS; enabled by default; User role) | cover | IMPLEMENTED | `AndroidManifest.xml:128`; `ui/covers/fitness/FitnessCover.kt:105`; `values/strings.xml:13` | |
| Daily Digest (`NewsLauncher`, CoverType.NEWS; disabled by default; User role) | cover | IMPLEMENTED | `AndroidManifest.xml:120`; `values/ui_text_*.xml` (`ui_daily_digest`); `ui/covers/news/` | |
| Olive Branch (`BranchLauncher`; applied for Safe Contact role) | cover / role shell | IMPLEMENTED | `AndroidManifest.xml:136`; `DiscreetCoverEntrySettings.kt:294`; `strings.xml:256` | |
| Olive Tree (`TreeLauncher`; applied for Staff and Admin) | cover / role shell | IMPLEMENTED | `AndroidManifest.xml:144`; `DiscreetCoverEntrySettings.kt:295`; `strings.xml:312` | |
| Launcher forwarder (`OliveLauncher`, Android Studio entry, no icon) | entry point | IMPLEMENTED (not a cover) | `AndroidManifest.xml:117`; `OliveActivity.kt:636` | |
| Olive Game / Little Grove Android launcher icon (`ic_launcher_game`) | cover icon | ASSET ONLY (no activity-alias in manifest) | `app/src/main/res/mipmap-anydpi/ic_launcher_game.xml`; `drawable/ic_launcher_game_foreground.xml` | |
| Little Grove (public web game cover, slug `game`) | web cover | IMPLEMENTED | `web/site.config.json` (`webCover`); `web/src/sites/SiteRouting.ts`; `web/src/public/covers/OliveGamesCover.tsx`; `web/src/public/PublicCoverPage.tsx` | |
| Olive Fitness on Wear OS (tile, watch screens) | wear app | IMPLEMENTED | `wear/src/main/AndroidManifest.xml:17-18`; `wear/src/main/java/com/olive/app/wear/WatchFitnessScreen.kt`; `WatchFitnessTiles.kt` | |

## Emergency and safety features

| item | type | status | evidence path | timeline beat |
| --- | --- | --- | --- | --- |
| Cover emergency: 2-second long-press on the cover olive (User only) | feature | IMPLEMENTED, NEEDS FIREBASE to deliver | `ui/covers/DiscreetCoverEntrySettings.kt:84,100,106-108`; `ui/covers/DiscreetCoverEntrySettings.kt:335` (`sendCoverEmergency`) | |
| In-app SOS: Safe app support menu > Emergency | feature | IMPLEMENTED, NEEDS FIREBASE | `ui/users/user/dashboard/UserDashboard.kt:336-345,237-240` | |
| Emergency report PDF (encrypted, added to Documents, uploaded to admins) | feature | IMPLEMENTED, NEEDS FIREBASE | `ui/users/user/documents/SafetyDocumentController.kt` (`createEmergencyReport`); `ui/users/user/documents/EmergencyReportPdf.kt` | |
| Backend emergency record and admin recipient list | backend | IMPLEMENTED (deployed state not verified) | `functions/src/emergencyReports.js:96` (`emergencyStart`), `:30-60` (`collectEmergencyAdminRecipients`, ADMIN only) | |
| Push notice to admins | backend + app | IMPLEMENTED (device token needed) | `functions/src/emergencyReports.js:183` (`notifyEmergency`); `notification/LocalNotificationEventHandler.kt:254` | |
| Email to admins ("URGENT ... Emergency response needed") | backend | IMPLEMENTED (needs email secrets) | `functions/src/emailNotifications.js:575-578` (`emailOnEmergencyCreated`) | |
| Admin Emergency response screen (active/resolved list, PDF, live location) | admin screen | IMPLEMENTED | `ui/users/admin/AdminEmergencyResponse.kt:92`; `ui/users/admin/AdminDashboard.kt:108` (`AdminPage.Emergencies`) | |
| Live location sharing to admins | feature | IMPLEMENTED, NEEDS FIREBASE | `location/AdminLocationService` (`location/` package); `ui/users/user/location/UserLocationScreen.kt`; `data/location/LocationSharingRepository.kt` | |
| Admin mark resolved / reopen | feature | IMPLEMENTED | `functions/src/emergencyReports.js:134-135`; `ui/session/SessionOrganizationAccounts.kt:729` | |
| Safe Contact receives emergency alerts | feature | NOT IMPLEMENTED (no code path; recipients are ADMIN only) | `functions/src/emergencyReports.js:30-60` | |
| Staff help request (human support, not emergency) | feature | IMPLEMENTED | `ui/users/user/dashboard/UserDashboard.kt:139-162`; `functions/src/safetyPlanAccess.js:25` | |
| Hotlines directory (user-initiated dialer, `ACTION_DIAL`) | feature | IMPLEMENTED; no automatic dialling; no 911 call or SMS in code | `data/safety/HotlineDirectory.kt`; `ui/users/user/dashboard/UserSupportResources.kt:428-442`; `ui/users/user/location/UserLocationScreen.kt:337` | |
| Quick exit (returns to cover, or role home) | feature | IMPLEMENTED | `ui/session/SessionNavigation.kt:51`; `values/strings.xml:143` | |
| Local test mode (`BuildConfig.FIREBASE_CONFIGURED=false`) | build mode | PARTIAL: emergency and admin alerts do not reach other users | `app/build.gradle.kts:13`; `ui/session/SessionInfrastructure.kt:63`; `ui/users/admin/AdminEmergencyResponse.kt:60-70` | |
| Screen-capture protection | feature | PARTIAL (off by default) | `res/values/booleans.xml:4`; `ui/session/SessionInfrastructure.kt` (see FEATURES.md) | |
