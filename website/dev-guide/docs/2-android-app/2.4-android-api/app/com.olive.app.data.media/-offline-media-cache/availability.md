//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[availability](availability.md)

# availability

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [availability](availability.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), document: [SafetyDocument](../../com.olive.app.data.safety/-safety-document/index.md)): [OfflineMediaAvailability](../-offline-media-availability/index.md)

Computes availability.

#### Parameters

release

| | |
|---|---|
| uid | Account whose cached copy is checked. |
| document | Document whose cached copy is compared with its current metadata. |