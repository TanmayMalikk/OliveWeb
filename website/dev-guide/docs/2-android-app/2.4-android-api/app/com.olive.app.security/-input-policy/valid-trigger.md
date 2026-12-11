//[app](../../../index.md)/[com.olive.app.security](../index.md)/[InputPolicy](index.md)/[validTrigger](valid-trigger.md)

# validTrigger

[release]\
fun [validTrigger](valid-trigger.md)(value: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)

Checks whether text is an acceptable length for a discreet trigger phrase.

#### Return

True when the trimmed trigger text is between 3 and 64 characters long.

#### Parameters

release

| | |
|---|---|
| value | The proposed trigger phrase before trimming. |