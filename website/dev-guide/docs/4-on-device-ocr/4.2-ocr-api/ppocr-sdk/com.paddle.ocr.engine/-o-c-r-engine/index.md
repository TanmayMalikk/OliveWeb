//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.engine](../index.md)/[OCREngine](index.md)

# OCREngine

[release]\
class [OCREngine](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), config: [PaddleOCRConfig](../../com.paddle.ocr/-paddle-o-c-r-config/index.md), engineConfig: [EngineConfig](../../com.paddle.ocr/-engine-config/index.md), detModelAsset: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;models/det/inference.onnx&quot;, recModelAsset: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;models/rec/inference.onnx&quot;, recConfigAsset: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;models/rec/inference.yml&quot;)

## Constructors

| | |
|---|---|
| [OCREngine](-o-c-r-engine.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), config: [PaddleOCRConfig](../../com.paddle.ocr/-paddle-o-c-r-config/index.md), engineConfig: [EngineConfig](../../com.paddle.ocr/-engine-config/index.md), detModelAsset: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;models/det/inference.onnx&quot;, recModelAsset: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;models/rec/inference.onnx&quot;, recConfigAsset: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;models/rec/inference.yml&quot;) |

## Properties

| Name | Summary |
|---|---|
| [coldLoadTimeMs](cold-load-time-ms.md) | [release]<br>val [coldLoadTimeMs](cold-load-time-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |

## Functions

| Name | Summary |
|---|---|
| [release](release.md) | [release]<br>fun [release](release.md)()<br>Closes the detection and recognition sessions. |
| [run](run.md) | [release]<br>fun [run](run.md)(bitmap: [Bitmap](https://developer.android.com/reference/kotlin/android/graphics/Bitmap.html)): [OCREngineResult](../-o-c-r-engine-result/index.md)<br>Runs OCR on a bitmap and returns the recognized lines.<br>[release]<br>fun [run](run.md)(imageBytes: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)): [OCREngineResult](../-o-c-r-engine-result/index.md)<br>Decodes encoded image bytes and runs OCR on them. |