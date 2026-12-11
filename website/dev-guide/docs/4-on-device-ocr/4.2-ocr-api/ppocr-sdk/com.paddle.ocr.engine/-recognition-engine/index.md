//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.engine](../index.md)/[RecognitionEngine](index.md)

# RecognitionEngine

[release]\
class [RecognitionEngine](index.md)(ortManager: [ORTSessionManager](../-o-r-t-session-manager/index.md), characterList: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;)

## Constructors

| | |
|---|---|
| [RecognitionEngine](-recognition-engine.md) | [release]<br>constructor(ortManager: [ORTSessionManager](../-o-r-t-session-manager/index.md), characterList: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;) |

## Types

| Name | Summary |
|---|---|
| [RecognitionResult](-recognition-result/index.md) | [release]<br>data class [RecognitionResult](-recognition-result/index.md)(val texts: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html)&gt;&gt;, val preprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val inferenceMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val postprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val timeMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val inputShape: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt;) |

## Functions

| Name | Summary |
|---|---|
| [recognize](recognize.md) | [release]<br>fun [recognize](recognize.md)(crops: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;Mat&gt;): [RecognitionEngine.RecognitionResult](-recognition-result/index.md)<br>Runs OCR text recognition on the recognition result. |