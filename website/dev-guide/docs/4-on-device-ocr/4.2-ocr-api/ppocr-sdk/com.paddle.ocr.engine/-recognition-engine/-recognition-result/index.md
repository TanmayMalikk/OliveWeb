//[ppocr-sdk](../../../../index.md)/[com.paddle.ocr.engine](../../index.md)/[RecognitionEngine](../index.md)/[RecognitionResult](index.md)

# RecognitionResult

[release]\
data class [RecognitionResult](index.md)(val texts: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html)&gt;&gt;, val preprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val inferenceMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val postprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val timeMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val inputShape: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt;)

## Constructors

| | |
|---|---|
| [RecognitionResult](-recognition-result.md) | [release]<br>constructor(texts: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html)&gt;&gt;, preprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), inferenceMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), postprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), timeMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), inputShape: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt;) |

## Properties

| Name | Summary |
|---|---|
| [inferenceMs](inference-ms.md) | [release]<br>val [inferenceMs](inference-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [inputShape](input-shape.md) | [release]<br>val [inputShape](input-shape.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt; |
| [postprocessMs](postprocess-ms.md) | [release]<br>val [postprocessMs](postprocess-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [preprocessMs](preprocess-ms.md) | [release]<br>val [preprocessMs](preprocess-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [texts](texts.md) | [release]<br>val [texts](texts.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html)&gt;&gt; |
| [timeMs](time-ms.md) | [release]<br>val [timeMs](time-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |