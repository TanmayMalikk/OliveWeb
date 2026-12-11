//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[FirebaseAccountRepository](index.md)/[changePassword](change-password.md)

# changePassword

[release]\
open suspend override fun [changePassword](change-password.md)(identity: [AccountIdentity](../-account-identity/index.md), currentPassword: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), newPassword: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Replaces the Firebase password after the current password is confirmed.

#### Parameters

release

| | |
|---|---|
| identity | Identity whose password is changed. Its UID must match the current user. |