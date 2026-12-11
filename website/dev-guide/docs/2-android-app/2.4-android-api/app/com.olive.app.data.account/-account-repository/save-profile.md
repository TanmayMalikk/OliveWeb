//[app](../../../index.md)/[com.olive.app.data.account](../index.md)/[AccountRepository](index.md)/[saveProfile](save-profile.md)

# saveProfile

[release]\
abstract suspend fun [saveProfile](save-profile.md)(identity: [AccountIdentity](../-account-identity/index.md), profile: [UserProfile](../-user-profile/index.md))

Saves the account profile in the selected account repository.

#### Parameters

release

| | |
|---|---|
| identity | Identity that owns the profile being saved. |
| profile | Profile to save. Its username must match the identity. |