//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[IndexedSafetyDocumentRepository](index.md)/[IndexedSafetyDocumentRepository](-indexed-safety-document-repository.md)

# IndexedSafetyDocumentRepository

[release]\
constructor(remote: [SafetyDocumentDataSource](../-safety-document-data-source/index.md), index: [DocumentIndexDataSource](../-document-index-data-source/index.md), deviceId: () -&gt; [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = { KeyManager.deviceId() }, clock: () -&gt; [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = System::currentTimeMillis)