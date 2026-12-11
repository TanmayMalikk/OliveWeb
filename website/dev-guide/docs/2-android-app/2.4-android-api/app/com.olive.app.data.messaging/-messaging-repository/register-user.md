//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[MessagingRepository](index.md)/[registerUser](register-user.md)

# registerUser

[release]\
suspend fun [registerUser](register-user.md)(identity: [AccountIdentity](../../com.olive.app.data.account/-account-identity/index.md), publicKey: [PublicKey](https://developer.android.com/reference/kotlin/java/security/PublicKey.html) = KeyManager.getOrCreatePublicKey())

Publishes this account's messaging key and device details to Firebase.

#### Parameters

release

| | |
|---|---|
| identity | Signed-in account whose username and public key are published. |