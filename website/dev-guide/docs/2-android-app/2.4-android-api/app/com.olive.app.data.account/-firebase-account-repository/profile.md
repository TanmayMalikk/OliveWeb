//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[FirebaseAccountRepository](index.md)/[profile](profile.md)

# profile

[release]\
open suspend override fun [profile](profile.md)(identity: [AccountIdentity](../-account-identity/index.md)): [UserProfile](../-user-profile/index.md)?

Loads the stored profile for this identity, or returns null when none exists.

#### Parameters

release

| | |
|---|---|
| identity | Identity whose UID must match the signed in Firebase user. |