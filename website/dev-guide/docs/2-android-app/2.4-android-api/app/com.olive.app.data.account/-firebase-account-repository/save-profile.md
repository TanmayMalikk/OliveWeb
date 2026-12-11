//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[FirebaseAccountRepository](index.md)/[saveProfile](save-profile.md)

# saveProfile

[release]\
open suspend override fun [saveProfile](save-profile.md)(identity: [AccountIdentity](../-account-identity/index.md), profile: [UserProfile](../-user-profile/index.md))

Uploads the latest account profile to Firebase.

#### Parameters

release

| | |
|---|---|
| identity | Identity whose UID and username must match the current Firebase session. |
| profile | Profile to encode as JSON and upload. |