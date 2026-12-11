//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[retainDownloaded](retain-downloaded.md)

# retainDownloaded

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [retainDownloaded](retain-downloaded.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), document: [SafetyDocument](../../com.olive.app.data.safety/-safety-document/index.md), source: [File](https://developer.android.com/reference/kotlin/java/io/File.html))

Retains downloaded.

#### Parameters

release

| | |
|---|---|
| uid | Account that owns the downloaded copy. |
| document | Document the downloaded ciphertext belongs to. |
| source | Downloaded ciphertext file to keep. |