//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[retainRecentDownloaded](retain-recent-downloaded.md)

# retainRecentDownloaded

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [retainRecentDownloaded](retain-recent-downloaded.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), document: [SafetyDocument](../../com.olive.app.data.safety/-safety-document/index.md), source: [File](https://developer.android.com/reference/kotlin/java/io/File.html)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)

Retains an authenticated online opening only when this account opted into recent caching.

#### Return

True when retain recent downloaded.

#### Parameters

release

| | |
|---|---|
| uid | Account that opened the document online. |
| document | Document opened online. |
| source | Downloaded ciphertext file to keep as a recent copy. |