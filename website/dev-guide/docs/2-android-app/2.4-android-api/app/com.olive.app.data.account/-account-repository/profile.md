//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountRepository](index.md)/[profile](profile.md)

# profile

[release]\
abstract suspend fun [profile](profile.md)(identity: [AccountIdentity](../-account-identity/index.md)): [UserProfile](../-user-profile/index.md)?

Loads the stored profile for the signed in account.

#### Parameters

release

| | |
|---|---|
| identity | Identity whose UID must match the signed in Firebase user. |