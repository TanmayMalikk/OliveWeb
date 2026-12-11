//[ppocr-sdk](../../../index.md)/[com.paddle.ocr](../index.md)/[PaddleOCR](index.md)

# PaddleOCR

[release]\
class [PaddleOCR](index.md)

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [coldLoadTimeMs](cold-load-time-ms.md) | [release]<br>val [coldLoadTimeMs](cold-load-time-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html)<br>Time spent loading ONNX models (milliseconds). |

## Functions

| Name | Summary |
|---|---|
| [recognize](recognize.md) | [release]<br>suspend fun [recognize](recognize.md)(bitmap: [Bitmap](https://developer.android.com/reference/kotlin/android/graphics/Bitmap.html)): [OCRRunResult](../../com.paddle.ocr.model/-o-c-r-run-result/index.md)<br>suspend fun [recognize](recognize.md)(imageBytes: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)): [OCRRunResult](../../com.paddle.ocr.model/-o-c-r-run-result/index.md)<br>Runs OCR text recognition on the paddle OCR. |
| [release](release.md) | [release]<br>suspend fun [release](release.md)()<br>Releases the native OCR engine resources on the IO dispatcher. |