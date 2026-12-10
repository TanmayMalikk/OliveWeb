# Olive Branch Developer Guide

**Course.** CMPT 395, Fall 2026 (MacEwan University)  
**Team Olive.** Lars Melax (Scrum Master), David Ademoyo (Back End Developer), Tanmay Malik (Backend, Frontend, UI/UX, QA, Architect), Richy Przybyla (Architect)  
**Group Repository.** [https://github.com/macewanCS/F26_D1](https://github.com/macewanCS/F26_D1)

> **AI Disclaimer.** AI was used to get started on the layout and formatting of these pages, while all content is human written.

---

## Abstract

Olive Branch is an Android personal safety app (**D.E.A.L.S.**, Direct Emergency Access to Local Support) built for people dealing with or planning to leave intimate partner violence, along with trusted contacts and support organization staff. In Canada, 44% of women over age 15 who have had romantic relationships report experiencing intimate partner violence, and many cannot safely look up help if someone checks their phone. To keep users safe, Olive Branch opens as an everyday app called **Olive Fitness** (workouts, food tracking, and vitals) or **Daily Digest** (a news reader). Entering the hidden workspace takes typing a secret trigger phrase or using a hidden cover gesture, followed by an app PIN or the phone's lock screen credential.

Inside the private workspace, signed in users keep encrypted safety plans, private notes and dated incident logs (with map coordinates and encrypted files), encrypted document storage on Cloudflare R2, encrypted direct and group chats with voice notes and LiveKit voice calls, live location sharing, an interactive tour, a Canadian crisis hotline list, and one tap emergency PDF reports. Separate views serve **Safe Contacts** (shared plans, notes, locations, and messaging) and organization **Staff** and **Administrators** (**Olive Tree**, covering safety plan consultations, support tickets, staff workloads, live location maps, and real time emergency alerts). Everything runs across the Android app (`app/`), Firebase Cloud Functions (`functions/`), Firebase security rules (`firebase/`), and a Node.js voice call service (`website/voip-library/`).

---

## Introduction

This guide explains how the Olive Branch Android app and backend work so new developers can set up the project and maintain it. It covers dependencies, local setup, implemented features, code layout, diagrams, database collections, test suites, code coverage, and resolved bugs.

### Objectives

Olive Tree and its branches (**Olive Branch** and the two disguised covers) work together so someone can record evidence, plan next steps, and reach support discreetly on Android.

- **Disguised Cover Apps (`Olive Fitness` and `Daily Digest`).** Give standard users a working everyday app on their home screen and in recent apps so nothing reveals Olive Branch at a glance.
- **Olive Branch (User and Safe Contact Workspace).** Gives users a protected space to store encrypted safety plans, notes, incidents, and documents, share live locations, and talk with trusted Safe Contacts or support staff.
- **Olive Tree (Staff and Administrator Portal).** Gives organization staff and admins tools to handle safety plan consultations, answer support tickets, balance workloads, and respond to emergency alerts and live locations.

### Existing Solutions and Why Olive Branch Helps

Common options leave dangerous gaps for someone in an unsafe home. Calling a hotline leaves a record in phone call history and requires talking out loud, while simple vault apps only hide photos without safety planning, live location sharing, or encrypted support messaging. Olive Branch closes those gaps in three main ways.

- **Quick Exit and Cover Switching.** A **Quick Exit** button on private screens wipes in memory session data and jumps straight back to the active cover app, backed by auto lock timers and `FLAG_SECURE` screenshot blocking.
- **On Device Encryption and File Access.** Private notes, safety plans, messages, and uploaded files are encrypted on the phone with AES-GCM before reaching Firestore or Cloudflare R2. Conversation removal alone does not guarantee file revocation. The backend checks file authorization before issuing a new download ticket, a previously issued URL has its own expiry, and previously decrypted copies cannot be recalled.
- **Offline Queues and Location Sharing.** WorkManager queues (`MessageSendWorker`, `MediaUploadWorker`, `SafetyPlanSyncWorker`) let users save notes, update plans, and queue messages offline until Wi-Fi or mobile data returns, while `LiveLocationService` and `AdminLocationService` share live GPS updates.

### Architecture Choices

1. **Firebase Backend (Auth, Firestore, Realtime Database, Cloud Functions).** Chosen for built in Android sign in, offline data caching, and real time chat and location listeners. Firebase Authentication identifies the caller. App Check attests the calling app. Firestore rules and callable handlers enforce the permissions for the requested operation.
2. **Cloudflare R2 + On Device Compression (`mediaTickets.js`, `OnDeviceMediaPreprocessor.kt`).** Eligible images and videos are compressed on-device before encryption. Standalone audio passes straight through without compression before encryption. All encrypted media bodies upload straight to zero egress R2 storage using short lived Cloud Function upload links, keeping Firestore light.

### Project Components

| Module | Folder | What It Does |
| --- | --- | --- |
| **Android App** | `app/` | Main mobile app with disguised covers (**Olive Fitness** / **Daily Digest**), user workspace, Safe Contact workspace, and Olive Tree Staff/Admin portals. |
| **Cloud Functions** | `functions/` | Firebase Cloud Functions (Node.js 22) handling accounts, OPAQUE password recovery, safety plans, consultations, support tickets, friend invites, R2 upload/download links, emergency PDF alerts, emails, and fitness AI/billing. |
| **Firebase Security Rules** | `firebase/` | Firestore, Realtime Database, and Firebase Storage rules along with emulator tests. |
| **VoIP Signaling API** | `website/voip-library/` | Standalone Node.js service that checks Firebase sign in tokens, saves call state in Realtime Database, sends FCM call invites, and creates LiveKit voice room tokens. |

### Account Roles

| Role | Sign In and Entry | What They Can Use |
| --- | --- | --- |
| **User** | Self sign up. Cover app, secret trigger word or gesture, plus PIN or device lock. | Full private workspace, safety plan and consultations, notes and incidents, encrypted documents and camera, friend invites, encrypted chats, voice notes, VoIP calls, live location sharing, walkthrough, hotlines, emergency PDF report, activity history, and cover apps. |
| **Safe Contact** | Self sign up with a shorter setup flow. | Friend invites and requests, encrypted direct and group chats, voice notes, VoIP calls, read only access to shared safety plans/documents/notes/incidents/locations, personal private notes and files, route navigation, walkthrough, and hotlines. |
| **Staff** | Created by an Admin with a temporary password. Profile finished on first sign in. | **Olive Tree** staff portal, availability toggle, assigned safety plan consultations (review, edit together, mark complete), support ticket inbox (reply, escalate to admin, close), organization live map, and settings. |
| **Administrator** | Created by an existing Admin. | **Olive Tree** admin portal, role and ticket counts, account search/create/delete (with protected account safeguards), staff workload view, assigned and unassigned safety plan queues, escalated ticket inbox, Emergency Response Center (popup alerts, encrypted PDF viewer, resolve/reopen), and organization live map. |

---

## Code Location & Team Contributions

- **GitHub Repository.** [https://github.com/macewanCS/F26_D1](https://github.com/macewanCS/F26_D1)
- **Version Control Strategy.** The code lives in the `macewanCS/F26_D1` GitHub repo. Team members work on separate feature branches (`FriendsRevamp`, `maintesting`, `polish`, `Polish2.0`) and merge into `main` through reviewed pull requests after builds, rules, and tests pass.

### RACI Matrix (Team Olive)

| Member | Role | Frontend (Android UI) | UI / UX Design | Backend (Functions & Firebase) | Security | Testing |
| --- | --- | --- | --- | --- | --- | --- |
| **Lars Melax** | Scrum Master | Informed | Informed | Informed | Informed | Informed |
| **David Ademoyo** | Back End Developer | Informed | Informed | Responsible / Consulted | Responsible / Accountable | Responsible |
| **Tanmay Malik** | Backend, Frontend, UI/UX, QA, Architect | Responsible / Accountable | Responsible / Accountable | Responsible / Accountable | Responsible / Consulted | Responsible / Accountable |
| **Richy Przybyla** | Architect | Informed | Informed | Informed | Informed | Informed |

Under Testing, Tanmay led overall QA, device UI testing, and project wide coverage, while David wrote tests covering the backend and security components he built.

### Guide Sections

- [Setup & Dependencies](#/getting-started)
- [Configuration & Deployment](#/configuration)
- [Implemented Features](#/features)
- [Architecture & Modules](#/project-structure)
- [UML Diagrams](#/uml-diagrams)
- [Database Schema & ERD](#/database-erd)
- [Android App Classes & Functions](#/android-api)
- [Backend & VoIP Classes & Functions](#/backend-api)
- [Testing & Code Coverage](#/testing)
- [Bug Tracking Reports](#/bug-reports)
- [Work Log](#/work-log)
