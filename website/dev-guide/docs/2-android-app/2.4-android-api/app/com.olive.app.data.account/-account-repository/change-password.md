//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountRepository](index.md)/[changePassword](change-password.md)

# changePassword

[release]\
abstract suspend fun [changePassword](change-password.md)(identity: [AccountIdentity](../-account-identity/index.md), currentPassword: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), newPassword: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Re-encrypts this account after its password changes.

#### Parameters

release

| | |
|---|---|
| identity | Identity whose password is changed. |