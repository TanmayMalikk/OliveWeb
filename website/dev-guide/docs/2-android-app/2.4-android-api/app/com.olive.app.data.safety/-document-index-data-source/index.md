//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[DocumentIndexDataSource](index.md)

# DocumentIndexDataSource

interface [DocumentIndexDataSource](index.md)

#### Inheritors

| |
|---|
| [DocumentIndexStore](../-document-index-store/index.md) |

## Functions

| Name | Summary |
|---|---|
| [purge](purge.md) | [release]<br>abstract fun [purge](purge.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Purges the document index data source. |
| [read](read.md) | [release]<br>abstract fun [read](read.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [IndexedDocuments](../-indexed-documents/index.md)<br>Reads the document index data source. |
| [remove](remove.md) | [release]<br>abstract fun [remove](remove.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), documentId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Removes the document index data source. |
| [replace](replace.md) | [release]<br>abstract fun [replace](replace.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), documents: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[SafetyDocument](../-safety-document/index.md)&gt;, syncedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), preferredDeviceKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null): [IndexedDocuments](../-indexed-documents/index.md)<br>Computes replace. |