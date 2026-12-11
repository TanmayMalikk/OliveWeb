//[app](../../../../index.md)/[com.olive.app.security](../../index.md)/[SafeEntryMethod](../index.md)/[Companion](index.md)

# Companion

[release]\
object [Companion](index.md)

## Functions

| Name | Summary |
|---|---|
| [fromStored](from-stored.md) | [release]<br>fun [fromStored](from-stored.md)(value: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [SafeEntryMethod](../index.md)<br>Older enrollments always used a separate app PIN. |
| [recommended](recommended.md) | [release]<br>fun [recommended](recommended.md)(abuserKnowsDevicePin: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)): [SafeEntryMethod](../index.md)<br>Recommends an app PIN when another person may know the phone's lock code. |