//[app](../../../index.md)/[com.olive.app.security](../index.md)/[InputPolicy](index.md)/[validExistingUsername](valid-existing-username.md)

# validExistingUsername

[release]\
fun [validExistingUsername](valid-existing-username.md)(value: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html)

Existing accounts created under the former four-character minimum remain able to sign in.

#### Return

True when the normalized username has 4 to 24 allowed characters.