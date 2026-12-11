//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[LocalAccountRepository](index.md)

# LocalAccountRepository

[release]\
class [LocalAccountRepository](index.md)(vault: [EncryptedVault](../../com.olive.app.security/-encrypted-vault/index.md)) : [AccountRepository](../-account-repository/index.md)

## Constructors

| | |
|---|---|
| [LocalAccountRepository](-local-account-repository.md) | [release]<br>constructor(vault: [EncryptedVault](../../com.olive.app.security/-encrypted-vault/index.md)) |

## Functions

| Name | Summary |
|---|---|
| [authenticate](authenticate.md) | [release]<br>open suspend override fun [authenticate](authenticate.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)<br>Authenticates the account. |
| [authenticatedUid](authenticated-uid.md) | [release]<br>open override fun [authenticatedUid](authenticated-uid.md)(): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?<br>Returns the authenticated account UID. |
| [authenticatedUsername](authenticated-username.md) | [release]<br>open override fun [authenticatedUsername](authenticated-username.md)(): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?<br>Checks the username and password, then returns the matching account. |
| [changePassword](change-password.md) | [release]<br>open suspend override fun [changePassword](change-password.md)(identity: [AccountIdentity](../-account-identity/index.md), currentPassword: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), newPassword: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Re-encrypts this account after its password changes. |
| [create](create.md) | [release]<br>open suspend override fun [create](create.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)<br>Creates an encrypted local account for emulator or offline testing. |
| [historyRecords](history-records.md) | [release]<br>open suspend override fun [historyRecords](history-records.md)(identity: [AccountIdentity](../-account-identity/index.md)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[HistoryRecord](../-history-record/index.md)&gt;<br>Loads private activity history records for this account. |
| [profile](profile.md) | [release]<br>open suspend override fun [profile](profile.md)(identity: [AccountIdentity](../-account-identity/index.md)): [UserProfile](../-user-profile/index.md)?<br>Loads the stored profile for the signed in account from the local vault. |
| [saveHistoryRecord](save-history-record.md) | [release]<br>open suspend override fun [saveHistoryRecord](save-history-record.md)(identity: [AccountIdentity](../-account-identity/index.md), record: [HistoryRecord](../-history-record/index.md))<br>Adds one account activity record to storage. |
| [saveProfile](save-profile.md) | [release]<br>open suspend override fun [saveProfile](save-profile.md)(identity: [AccountIdentity](../-account-identity/index.md), profile: [UserProfile](../-user-profile/index.md))<br>Saves the account profile in the selected account repository. |
| [signOut](sign-out.md) | [release]<br>open override fun [signOut](sign-out.md)()<br>Signs out the current account. |