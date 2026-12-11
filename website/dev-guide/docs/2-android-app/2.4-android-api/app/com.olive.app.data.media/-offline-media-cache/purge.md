//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[purge](purge.md)

# purge

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [purge](purge.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Purges only one account. Another account's ciphertext is never touched.

#### Parameters

release

| | |
|---|---|
| uid | Account whose cache and candidate files are deleted. |