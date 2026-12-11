//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[LocalAccountRepository](index.md)/[create](create.md)

# create

[release]\
open suspend override fun [create](create.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)

Creates an encrypted local account for emulator or offline testing.

#### Parameters

release

| | |
|---|---|
| username | Username for the new local account. |
| password | Password that is verified and stored only as a verifier. |
| role | Role stored as part of the local account key. |