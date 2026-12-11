//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[DocumentIndexStore](index.md)

# DocumentIndexStore

[release]\
class [DocumentIndexStore](index.md)(vault: [JsonVault](../../com.olive.app.security/-json-vault/index.md)) : [DocumentIndexDataSource](../-document-index-data-source/index.md)

Keystore encrypted, account scoped metadata index. Bulk ciphertext is stored separately.

## Constructors

| | |
|---|---|
| [DocumentIndexStore](-document-index-store.md) | [release]<br>constructor(vault: [JsonVault](../../com.olive.app.security/-json-vault/index.md))constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) |

## Functions

| Name | Summary |
|---|---|
| [purge](purge.md) | [release]<br>open override fun [purge](purge.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Purges the document index store. |
| [read](read.md) | [release]<br>open override fun [read](read.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [IndexedDocuments](../-indexed-documents/index.md)<br>Reads the document index store. |
| [remove](remove.md) | [release]<br>open override fun [remove](remove.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), documentId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Removes the document index store. |
| [replace](replace.md) | [release]<br>open override fun [replace](replace.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), documents: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[SafetyDocument](../-safety-document/index.md)&gt;, syncedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), preferredDeviceKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null): [IndexedDocuments](../-indexed-documents/index.md)<br>Computes replace. |