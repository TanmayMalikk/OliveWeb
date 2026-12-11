//[app](../../../index.md)/[com.olive.app.security](../index.md)/[DeviceStore](index.md)/[savePrivateContactNote](save-private-contact-note.md)

# savePrivateContactNote

[release]\
fun [savePrivateContactNote](save-private-contact-note.md)(uid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), targetUid: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), username: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), text: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))

Saves the private contact note so app security can load it again.

#### Parameters

release

| | |
|---|---|
| uid | Account that owns the private contact note. |
| targetUid | Firebase UID of the target account. |
| username | Username stored with the note. |
| text | Note text to save, trimmed before storage. |