//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.engine](../index.md)/[DetectionEngine](index.md)

# DetectionEngine

[release]\
class [DetectionEngine](index.md)(ortManager: [ORTSessionManager](../-o-r-t-session-manager/index.md), config: [PaddleOCRConfig](../../com.paddle.ocr/-paddle-o-c-r-config/index.md))

## Constructors

| | |
|---|---|
| [DetectionEngine](-detection-engine.md) | [release]<br>constructor(ortManager: [ORTSessionManager](../-o-r-t-session-manager/index.md), config: [PaddleOCRConfig](../../com.paddle.ocr/-paddle-o-c-r-config/index.md)) |

## Types

| Name | Summary |
|---|---|
| [DetectionResult](-detection-result/index.md) | [release]<br>data class [DetectionResult](-detection-result/index.md)(val boxes: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OCRBox](../../com.paddle.ocr.model/-o-c-r-box/index.md)&gt;, val preprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val inferenceMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val postprocessMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val timeMs: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html), val inputShape: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)&gt;) |

## Functions

| Name | Summary |
|---|---|
| [detect](detect.md) | [release]<br>fun [detect](detect.md)(bitmap: [Bitmap](https://developer.android.com/reference/kotlin/android/graphics/Bitmap.html)): [DetectionEngine.DetectionResult](-detection-result/index.md)<br>Detects text regions in a bitmap.<br>[release]<br>fun [detect](detect.md)(src: Mat): [DetectionEngine.DetectionResult](-detection-result/index.md)<br>Detects text regions in a BGR matrix. |