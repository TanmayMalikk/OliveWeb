//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[FirebaseAccountRepository](index.md)

# FirebaseAccountRepository

[release]\
class [FirebaseAccountRepository](index.md)(auth: FirebaseAuth = FirebaseAuth.getInstance(), storage: FirebaseStorage = FirebaseStorage.getInstance(), functions: FirebaseFunctions = FirebaseFunctions.getInstance(&quot;northamerica-northeast1&quot;)) : [AccountRepository](../-account-repository/index.md)

## Constructors

| | |
|---|---|
| [FirebaseAccountRepository](-firebase-account-repository.md) | [release]<br>constructor(auth: FirebaseAuth = FirebaseAuth.getInstance(), storage: FirebaseStorage = FirebaseStorage.getInstance(), functions: FirebaseFunctions = FirebaseFunctions.getInstance(&quot;northamerica-northeast1&quot;)) |

## Functions

| Name | Summary |
|---|---|
| [authenticate](authenticate.md) | [release]<br>open suspend override fun [authenticate](authenticate.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)<br>Authenticates the account. |
| [authenticatedRole](authenticated-role.md) | [release]<br>open suspend override fun [authenticatedRole](authenticated-role.md)(): [AccountRole](../-account-role/index.md)?<br>Returns the authenticated role. |
| [authenticatedUid](authenticated-uid.md) | [release]<br>open override fun [authenticatedUid](authenticated-uid.md)(): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?<br>Returns the authenticated account UID. |
| [authenticatedUsername](authenticated-username.md) | [release]<br>open override fun [authenticatedUsername](authenticated-username.md)(): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?<br>Checks the username and password, then returns the matching account. |
| [changePassword](change-password.md) | [release]<br>open suspend override fun [changePassword](change-password.md)(identity: [AccountIdentity](../-account-identity/index.md), currentPassword: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), newPassword: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Replaces the Firebase password after the current password is confirmed. |
| [create](create.md) | [release]<br>open suspend override fun [create](create.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)<br>Change this alias only with an account migration or existing usernames will stop signing in. |
| [historyRecords](history-records.md) | [release]<br>open suspend override fun [historyRecords](history-records.md)(identity: [AccountIdentity](../-account-identity/index.md)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[HistoryRecord](../-history-record/index.md)&gt;<br>Loads private activity history records for this account. |
| [profile](profile.md) | [release]<br>open suspend override fun [profile](profile.md)(identity: [AccountIdentity](../-account-identity/index.md)): [UserProfile](../-user-profile/index.md)?<br>Loads the stored profile for this identity, or returns null when none exists. |
| [recordDeviceSignIn](record-device-sign-in.md) | [release]<br>open suspend override fun [recordDeviceSignIn](record-device-sign-in.md)(deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), registerOnly: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)<br>Records this Android installation for cross device sign in notifications. |
| [saveHistoryRecord](save-history-record.md) | [release]<br>open suspend override fun [saveHistoryRecord](save-history-record.md)(identity: [AccountIdentity](../-account-identity/index.md), record: [HistoryRecord](../-history-record/index.md))<br>One object per event avoids overwriting another device's history. |
| [saveProfile](save-profile.md) | [release]<br>open suspend override fun [saveProfile](save-profile.md)(identity: [AccountIdentity](../-account-identity/index.md), profile: [UserProfile](../-user-profile/index.md))<br>Uploads the latest account profile to Firebase. |
| [signOut](sign-out.md) | [release]<br>open override fun [signOut](sign-out.md)()<br>Signs out the current account. |