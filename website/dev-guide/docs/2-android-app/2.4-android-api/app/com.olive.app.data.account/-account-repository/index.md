//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountRepository](index.md)

# AccountRepository

interface [AccountRepository](index.md)

#### Inheritors

| |
|---|
| [FirebaseAccountRepository](../-firebase-account-repository/index.md) |
| [LocalAccountRepository](../-local-account-repository/index.md) |

## Functions

| Name | Summary |
|---|---|
| [authenticate](authenticate.md) | [release]<br>abstract suspend fun [authenticate](authenticate.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)<br>Signs in with the supplied username and password. |
| [authenticatedRole](authenticated-role.md) | [release]<br>open suspend fun [authenticatedRole](authenticated-role.md)(): [AccountRole](../-account-role/index.md)?<br>Returns the authenticated role. |
| [authenticatedUid](authenticated-uid.md) | [release]<br>abstract fun [authenticatedUid](authenticated-uid.md)(): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?<br>Confirms that the supplied password belongs to this account ID. |
| [authenticatedUsername](authenticated-username.md) | [release]<br>abstract fun [authenticatedUsername](authenticated-username.md)(): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?<br>Returns the normalized username of the signed in account. |
| [changePassword](change-password.md) | [release]<br>abstract suspend fun [changePassword](change-password.md)(identity: [AccountIdentity](../-account-identity/index.md), currentPassword: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), newPassword: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Re-encrypts this account after its password changes. |
| [create](create.md) | [release]<br>abstract suspend fun [create](create.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)<br>Creates a new account with the selected role. |
| [historyRecords](history-records.md) | [release]<br>abstract suspend fun [historyRecords](history-records.md)(identity: [AccountIdentity](../-account-identity/index.md)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[HistoryRecord](../-history-record/index.md)&gt;<br>Loads the private activity history saved for this account. |
| [profile](profile.md) | [release]<br>abstract suspend fun [profile](profile.md)(identity: [AccountIdentity](../-account-identity/index.md)): [UserProfile](../-user-profile/index.md)?<br>Loads the stored profile for the signed in account. |
| [recordDeviceSignIn](record-device-sign-in.md) | [release]<br>open suspend fun [recordDeviceSignIn](record-device-sign-in.md)(deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), registerOnly: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)<br>Records one device sign in for cross device security alerts. |
| [saveHistoryRecord](save-history-record.md) | [release]<br>abstract suspend fun [saveHistoryRecord](save-history-record.md)(identity: [AccountIdentity](../-account-identity/index.md), record: [HistoryRecord](../-history-record/index.md))<br>Adds one account activity record to storage. |
| [saveProfile](save-profile.md) | [release]<br>abstract suspend fun [saveProfile](save-profile.md)(identity: [AccountIdentity](../-account-identity/index.md), profile: [UserProfile](../-user-profile/index.md))<br>Saves the account profile in the selected account repository. |
| [signOut](sign-out.md) | [release]<br>abstract fun [signOut](sign-out.md)()<br>Signs out the current account and clears its repository session. |