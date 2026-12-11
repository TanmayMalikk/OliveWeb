//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.postprocess](../index.md)/[DBPostProcessor](index.md)

# DBPostProcessor

[release]\
object [DBPostProcessor](index.md)

## Functions

| Name | Summary |
|---|---|
| [process](process.md) | [release]<br>fun [process](process.md)(pred: [FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), predShape: [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html), thresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html), boxThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html), unclipRatio: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html), maxCandidates: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), useDilation: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html), scoreMode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), boxType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), originalH: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), originalW: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OCRBox](../../com.paddle.ocr.model/-o-c-r-box/index.md)&gt;<br>Processes the DB post processor. |