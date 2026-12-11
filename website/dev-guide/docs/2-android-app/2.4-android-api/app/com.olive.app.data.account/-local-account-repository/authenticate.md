//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[LocalAccountRepository](index.md)/[authenticate](authenticate.md)

# authenticate

[release]\
open suspend override fun [authenticate](authenticate.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)

Authenticates the account.

#### Parameters

release

| | |
|---|---|
| username | Username entered for sign in. |
| password | Password checked against the stored verifier. |
| role | Role used to find the local account record. |