//[app](../../../index.md)/[com.olive.app.ocr](../index.md)/[PaddleOcrManager](index.md)/[recognizeDocument](recognize-document.md)

# recognizeDocument

[release]\
suspend fun [recognizeDocument](recognize-document.md)(imageBytes: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)): [OcrResult](../-ocr-result/index.md)

Paddle ocr manager: Reads text from the selected document image. It prepares the picture before the app reads or saves it.

#### Return

Recognized text and status for the document.

#### Parameters

release

| | |
|---|---|
| imageBytes | Encoded image bytes of the document to read. |