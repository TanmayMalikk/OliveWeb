//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[SafetyDocumentDataSource](index.md)/[download](download.md)

# download

[release]\
abstract suspend fun [download](download.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), document: [SafetyDocument](../-safety-document/index.md)): [File](https://developer.android.com/reference/kotlin/java/io/File.html)

Downloads and decrypts a safety document for in app viewing.

#### Parameters

release

| | |
|---|---|
| context | Context whose cache directory receives the decrypted copy. |
| document | Document to download and decrypt. |