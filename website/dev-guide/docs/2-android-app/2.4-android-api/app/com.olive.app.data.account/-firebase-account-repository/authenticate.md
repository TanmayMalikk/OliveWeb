//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[FirebaseAccountRepository](index.md)/[authenticate](authenticate.md)

# authenticate

[release]\
open suspend override fun [authenticate](authenticate.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)

Authenticates the account.

#### Parameters

release

| | |
|---|---|
| username | Username or organization login identifier entered for sign in. |
| password | Password entered for sign in. |
| role | Role the account must have. It selects the sign in email. |