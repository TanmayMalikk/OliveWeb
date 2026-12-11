//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.engine](../index.md)/[OCREngine](index.md)/[run](run.md)

# run

[release]\
fun [run](run.md)(bitmap: [Bitmap](https://developer.android.com/reference/kotlin/android/graphics/Bitmap.html)): [OCREngineResult](../-o-c-r-engine-result/index.md)

Runs OCR on a bitmap and returns the recognized lines.

#### Return

Recognized lines with detection and recognition timings.

#### Parameters

release

| | |
|---|---|
| bitmap | Bitmap to run OCR on. |

[release]\
fun [run](run.md)(imageBytes: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)): [OCREngineResult](../-o-c-r-engine-result/index.md)

Decodes encoded image bytes and runs OCR on them.

#### Return

Recognized lines with detection and recognition timings.

#### Parameters

release

| | |
|---|---|
| imageBytes | Encoded image file bytes to decode and recognize. |