//[ppocr-sdk](../../../../index.md)/[com.paddle.ocr.engine](../../index.md)/[DetectionEngine](../index.md)/[DetectionResult](index.md)

# DetectionResult

[release]\
data class [DetectionResult](index.md)(val boxes: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OCRBox](../../../com.paddle.ocr.model/-o-c-r-box/index.md)&gt;, val preprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val inferenceMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val postprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val timeMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val inputShape: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt;)

## Constructors

| | |
|---|---|
| [DetectionResult](-detection-result.md) | [release]<br>constructor(boxes: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OCRBox](../../../com.paddle.ocr.model/-o-c-r-box/index.md)&gt;, preprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), inferenceMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), postprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), timeMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), inputShape: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt;) |

## Properties

| Name | Summary |
|---|---|
| [boxes](boxes.md) | [release]<br>val [boxes](boxes.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OCRBox](../../../com.paddle.ocr.model/-o-c-r-box/index.md)&gt; |
| [inferenceMs](inference-ms.md) | [release]<br>val [inferenceMs](inference-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [inputShape](input-shape.md) | [release]<br>val [inputShape](input-shape.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt; |
| [postprocessMs](postprocess-ms.md) | [release]<br>val [postprocessMs](postprocess-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [preprocessMs](preprocess-ms.md) | [release]<br>val [preprocessMs](preprocess-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |
| [timeMs](time-ms.md) | [release]<br>val [timeMs](time-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |