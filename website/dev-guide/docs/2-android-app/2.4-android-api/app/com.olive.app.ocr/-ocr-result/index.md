//[app](../../../index.md)/[com.olive.app.ocr](../index.md)/[OcrResult](index.md)

# OcrResult

[release]\
data class [OcrResult](index.md)(val success: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html), val extractedText: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val confidence: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html), val rawResults: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;OCRResult&gt; = emptyList(), val detectedFields: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyMap())

## Constructors

| | |
|---|---|
| [OcrResult](-ocr-result.md) | [release]<br>constructor(success: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html), extractedText: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), confidence: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html), rawResults: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;OCRResult&gt; = emptyList(), detectedFields: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; = emptyMap()) |

## Properties

| Name | Summary |
|---|---|
| [confidence](confidence.md) | [release]<br>val [confidence](confidence.md): [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) |
| [detectedFields](detected-fields.md) | [release]<br>val [detectedFields](detected-fields.md): [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt; |
| [extractedText](extracted-text.md) | [release]<br>val [extractedText](extracted-text.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [rawResults](raw-results.md) | [release]<br>val [rawResults](raw-results.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;OCRResult&gt; |
| [success](success.md) | [release]<br>val [success](success.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |