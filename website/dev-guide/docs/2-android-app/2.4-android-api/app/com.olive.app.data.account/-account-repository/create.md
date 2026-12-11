//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountRepository](index.md)/[create](create.md)

# create

[release]\
abstract suspend fun [create](create.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)

Creates a new account with the selected role.

#### Parameters

release

| | |
|---|---|
| username | Username for the new account. |
| password | Password for the new account. |
| role | Role assigned to the new account. |