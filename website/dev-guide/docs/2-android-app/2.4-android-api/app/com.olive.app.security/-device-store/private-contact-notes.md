//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[privateContactNotes](private-contact-notes.md)

# privateContactNotes

[release]\
fun [privateContactNotes](private-contact-notes.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [PrivateContactNote](../../com.olive.app.data.messaging/-private-contact-note/index.md)&gt;

Loads the private contact notes needed by app security.

#### Return

Private contact notes keyed by target UID.

#### Parameters

release

| | |
|---|---|
| uid | Account whose private contact notes are read. |