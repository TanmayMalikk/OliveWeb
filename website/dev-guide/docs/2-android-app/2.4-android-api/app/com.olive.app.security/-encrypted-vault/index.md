//[app](../../../index.md)/[com.olive.app.security](../index.md)/[EncryptedVault](index.md)

# EncryptedVault

[release]\
class [EncryptedVault](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), mode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) : [JsonVault](../-json-vault/index.md)

## Constructors

| | |
|---|---|
| [EncryptedVault](-encrypted-vault.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), mode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Functions

| Name | Summary |
|---|---|
| [clear](clear.md) | [release]<br>open override fun [clear](clear.md)()<br>Deletes a disposable encrypted store without removing its Android Keystore key. |
| [purge](purge.md) | [release]<br>fun [purge](purge.md)()<br>Purges decrypted memory cache. Called on quick exit or app backgrounding. |
| [read](read.md) | [release]<br>open override fun [read](read.md)(): [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)<br>Decrypts and reads the complete private file. |
| [update](update.md) | [release]<br>open override fun [update](update.md)(change: ([JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html))<br>Changes the private data, encrypts it again, and replaces the file safely. |