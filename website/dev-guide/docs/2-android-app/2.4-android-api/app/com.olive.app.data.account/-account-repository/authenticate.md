//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountRepository](index.md)/[authenticate](authenticate.md)

# authenticate

[release]\
abstract suspend fun [authenticate](authenticate.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)

Signs in with the supplied username and password.

#### Parameters

release

| | |
|---|---|
| username | Username or login identifier entered for sign in. |
| password | Password entered for sign in. |
| role | Role the account must have. |