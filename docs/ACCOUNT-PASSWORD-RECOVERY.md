# Account password and encrypted recovery

Sign-in and OPAQUE recovery continue to use the same user-entered password. Changing
the account password from Android or the web also changes encrypted recovery.

This is not a strict service-wide zero-knowledge password architecture: Firebase
Authentication separately receives the password for authentication. OPAQUE callable
requests contain blinded protocol messages and encrypted key envelopes, never the
plaintext password or account recovery key. The app's recovery help now states this
boundary in every supported language.

## Password changes

1. Read recovery enrollment from the server, rather than trusting a cached UI flag.
2. Authenticate with the existing account password and unlock its ARK through OPAQUE.
3. Prepare a new OPAQUE record and ARK envelope with the new password through
   `opaqueRecoveryPrepareRotation`. The active record remains intact.
4. Update the Firebase sign-in password.
5. Reauthenticate with the new password and call `opaqueRecoveryCompleteRotation`.
   This transaction installs the staged record and envelope and removes the stage.

Preparation failure prevents the Firebase update. A definitive Firebase rejection
discards the stage. An ambiguous transport failure retains it because Firebase may
already have accepted the new password. The app reports uncertainty rather than
claiming that the password is unchanged.

If finalization fails, the app explicitly says that the account password changed
and recovery needs synchronization. The active and staged records remain available
to the authenticated owner. Completing OPAQUE with the new password atomically
promotes the staged record, so recovery remains possible after an app restart or
lost finalization response. The old recovery password is rejected after promotion.
Committing the same record ID again is idempotent.

Android Password settings and the web recovery card provide **Verify and
synchronize recovery**, including when the current device already has encrypted
access. This action first verifies the current Firebase password, then unlocks
OPAQUE recovery. A fresh stage prevents a concurrent password change; an abandoned
stage can be replaced after 15 minutes. When the new password was accepted, verifying
it promotes the stage immediately, without waiting for that period.

The staged change does not replace or regenerate the ARK, account keypair, or file
DEKs. Existing encrypted data and wrappers retain their key material.

## Attempt limits

Every admitted login start consumes one of five reservations before the server
returns a credential response. Abandoned requests and passwords rejected locally
therefore consume the same budget. Firestore transactions enforce this under
concurrent requests. A valid fifth session may complete; successful completion does
not erase other reservations. The cooldown is 15 minutes, and a quiet partial
window expires after 15 minutes. Sessions expire after five minutes and are consumed
atomically once. Their `expiresAt` field is configured for Firestore TTL cleanup.

## Rollout

Deploy the updated Cloud Functions before distributing the client update. The new
staging callable has a separate name and an explicit preparation acknowledgement;
an older backend cannot accidentally treat preparation as immediate rotation.
Keep the existing `OPAQUE_SERVER_SETUP` secret. Replacing it would invalidate
existing recovery records.

The new Firestore TTL configuration is in `firebase/firestore.indexes.json`. If
indexes are managed outside this repository, merge those index definitions before
deploying this manifest. No client read permissions for OPAQUE records or sessions
were added.

Updating an APK alone does not deploy these backend changes. Older installed
clients still use their previous password-change workflow until upgraded. The
updated server's admission-based throttling applies to their login starts too.

Password resets performed outside the app cannot automatically re-encrypt recovery
without the prior recovery password or an unlocked account key. This change covers
the authenticated password-change workflow, not key recovery after forgetting every
secret. Neither staged updates nor password changes can revoke keys or ciphertext
copies that someone already obtained.
