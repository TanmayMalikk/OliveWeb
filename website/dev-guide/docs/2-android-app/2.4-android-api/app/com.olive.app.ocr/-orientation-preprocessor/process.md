//[app](../../../index.md)/[com.olive.app.ocr](../index.md)/[OrientationPreprocessor](index.md)/[process](process.md)

# process

[release]\
fun [process](process.md)(imageBytes: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)): [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)

Inspects document orientation, rotates pixels if needed, and returns clean, right-side-up image bytes.

#### Return

Upright JPEG bytes, or the original bytes when no change is made or decoding fails.

#### Parameters

release

| | |
|---|---|
| imageBytes | Encoded image bytes to straighten. |