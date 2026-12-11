//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[pin](pin.md)

# pin

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [pin](pin.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), documentId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Promotes an evictable recent copy to an explicit user-selected offline copy.

#### Parameters

release

| | |
|---|---|
| uid | Account that owns the copy to pin. |
| documentId | Document to keep as a manually pinned offline copy. |