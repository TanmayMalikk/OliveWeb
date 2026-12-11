//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.model](../index.md)/[OCRResult](index.md)

# OCRResult

[release]\
data class [OCRResult](index.md)(val box: [OCRBox](../-o-c-r-box/index.md), val text: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), val confidence: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html), val wordBoxes: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OCRBox](../-o-c-r-box/index.md)&gt;? = null)

## Constructors

| | |
|---|---|
| [OCRResult](-o-c-r-result.md) | [release]<br>constructor(box: [OCRBox](../-o-c-r-box/index.md), text: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), confidence: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html), wordBoxes: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OCRBox](../-o-c-r-box/index.md)&gt;? = null) |

## Properties

| Name | Summary |
|---|---|
| [box](box.md) | [release]<br>val [box](box.md): [OCRBox](../-o-c-r-box/index.md) |
| [confidence](confidence.md) | [release]<br>val [confidence](confidence.md): [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) |
| [text](text.md) | [release]<br>val [text](text.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [wordBoxes](word-boxes.md) | [release]<br>val [wordBoxes](word-boxes.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OCRBox](../-o-c-r-box/index.md)&gt;? |