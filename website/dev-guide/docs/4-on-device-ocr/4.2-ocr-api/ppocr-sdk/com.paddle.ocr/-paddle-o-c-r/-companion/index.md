//[ppocr-sdk](../../../../index.md)/[com.paddle.ocr](../../index.md)/[PaddleOCR](../index.md)/[Companion](index.md)

# Companion

[release]\
object [Companion](index.md)

## Functions

| Name | Summary |
|---|---|
| [create](create.md) | [release]<br>suspend fun [create](create.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)): [PaddleOCR](../index.md)<br>Creates an OCR instance with the default models and settings.<br>[release]<br>suspend fun [create](create.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), config: [PaddleOCRConfig](../../-paddle-o-c-r-config/index.md), engineConfig: [EngineConfig](../../-engine-config/index.md) = EngineConfig()): [PaddleOCR](../index.md)<br>Creates an OCR instance with the given configuration.<br>[release]<br>suspend fun [create](create.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), config: [PaddleOCRConfig](../../-paddle-o-c-r-config/index.md), engineConfig: [EngineConfig](../../-engine-config/index.md), detModelAssetPath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recModelAssetPath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recConfigAssetPath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [PaddleOCR](../index.md)<br>Creates an OCR instance from explicit model asset paths. |