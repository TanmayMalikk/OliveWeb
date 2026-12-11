//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[OfflineMediaCache](index.md)/[reconcile](reconcile.md)

# reconcile

[release]\

@[Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/index.html)

fun [reconcile](reconcile.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), documents: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[SafetyDocument](../../com.olive.app.data.safety/-safety-document/index.md)&gt;)

Called only with a server confirmed list. Absent documents are treated as revoked.

#### Parameters

release

| | |
|---|---|
| uid | Account whose cached entries are reconciled against the server list. |