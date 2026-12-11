//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[FirebaseAccountRepository](index.md)/[create](create.md)

# create

[release]\
open suspend override fun [create](create.md)(username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), password: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), role: [AccountRole](../-account-role/index.md)): [AccountIdentity](../-account-identity/index.md)

Change this alias only with an account migration or existing usernames will stop signing in.

#### Parameters

release

| | |
|---|---|
| username | Username to register, validated and normalized before use. |
| password | Password for the new account, checked against the username. |
| role | Role of the new account. Only USER and SAFE_CONTACT are allowed here. |