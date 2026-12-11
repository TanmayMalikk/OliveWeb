//[app](../../../index.md)/[com.olive.app.ocr](../index.md)/[PaddleOcrManager](index.md)/[recognizeDocumentWithPreview](recognize-document-with-preview.md)

# recognizeDocumentWithPreview

[release]\
suspend fun [recognizeDocumentWithPreview](recognize-document-with-preview.md)(imageBytes: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)): [Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html), [OcrResult](../-ocr-result/index.md)&gt;

Paddle ocr manager: Reads text and builds a preview for the selected document image. It prepares the picture before the app reads or saves it.

#### Return

Upright image bytes paired with the OCR result.

#### Parameters

release

| | |
|---|---|
| imageBytes | Encoded image bytes of the document to read. |