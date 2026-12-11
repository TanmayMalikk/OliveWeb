//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[IndexedSafetyDocumentRepository](index.md)/[getFor](get-for.md)

# getFor

[release]\
open suspend override fun [getFor](get-for.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [SafetyDocument](../-safety-document/index.md)

Server reads never silently fall back after an authorization failure.

#### Parameters

release

| | |
|---|---|
| uid | Account requesting the document. |