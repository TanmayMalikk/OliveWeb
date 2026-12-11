//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[DocumentIndexDataSource](index.md)/[replace](replace.md)

# replace

[release]\
abstract fun [replace](replace.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), documents: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[SafetyDocument](../-safety-document/index.md)&gt;, syncedAt: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), preferredDeviceKey: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = null): [IndexedDocuments](../-indexed-documents/index.md)

Computes replace.

#### Parameters

release

| | |
|---|---|
| uid | Account whose document index is replaced. |
| preferredDeviceKey | Device wrapper key kept first when device keys are capped. |