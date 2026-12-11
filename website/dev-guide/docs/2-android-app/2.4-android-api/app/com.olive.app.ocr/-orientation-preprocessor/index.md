//[app](../../../index.md)/[com.olive.app.ocr](../index.md)/[OrientationPreprocessor](index.md)

# OrientationPreprocessor

[release]\
class [OrientationPreprocessor](index.md) : [AutoCloseable](https://developer.android.com/reference/kotlin/java/lang/AutoCloseable.html)

## Constructors

| | |
|---|---|
| [OrientationPreprocessor](-orientation-preprocessor.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) |

## Functions

| Name | Summary |
|---|---|
| [close](close.md) | [release]<br>open override fun [close](close.md)()<br>Closes the active feature for orientation preprocessor. |
| [process](process.md) | [release]<br>fun [process](process.md)(imageBytes: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)): [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)<br>Inspects document orientation, rotates pixels if needed, and returns clean, right-side-up image bytes. |