//[ppocr-sdk](../../../index.md)/[com.paddle.ocr](../index.md)/[PaddleOCR](index.md)/[recognize](recognize.md)

# recognize

[release]\
suspend fun [recognize](recognize.md)(bitmap: [Bitmap](https://developer.android.com/reference/kotlin/android/graphics/Bitmap.html)): [OCRRunResult](../../com.paddle.ocr.model/-o-c-r-run-result/index.md)

Runs OCR text recognition on the paddle OCR.

#### Return

The resulting [OCRRunResult](../../com.paddle.ocr.model/-o-c-r-run-result/index.md) instance.

#### Parameters

release

| | |
|---|---|
| bitmap | Bitmap to recognize; it must have non-zero size. |

[release]\
suspend fun [recognize](recognize.md)(imageBytes: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)): [OCRRunResult](../../com.paddle.ocr.model/-o-c-r-run-result/index.md)

Runs OCR text recognition on the paddle OCR.

#### Return

The resulting [OCRRunResult](../../com.paddle.ocr.model/-o-c-r-run-result/index.md) instance.

#### Parameters

release

| | |
|---|---|
| imageBytes | Encoded image file bytes to decode and recognize. |