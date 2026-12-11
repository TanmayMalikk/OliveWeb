//[app](../../../index.md)/[com.olive.app.security](../index.md)/[JsonVault](index.md)

# JsonVault

interface [JsonVault](index.md)

Small JSON persistence contract that keeps cache/index tests independent from Android Keystore.

#### Inheritors

| |
|---|
| [EncryptedVault](../-encrypted-vault/index.md) |

## Functions

| Name | Summary |
|---|---|
| [clear](clear.md) | [release]<br>abstract fun [clear](clear.md)()<br>Clears the JSON vault. |
| [read](read.md) | [release]<br>abstract fun [read](read.md)(): [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)<br>Reads the JSON vault. |
| [update](update.md) | [release]<br>abstract fun [update](update.md)(change: ([JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html))<br>Updates the JSON vault. |