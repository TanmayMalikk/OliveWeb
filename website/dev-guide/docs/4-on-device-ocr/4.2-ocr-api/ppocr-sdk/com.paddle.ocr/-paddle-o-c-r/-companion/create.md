//[ppocr-sdk](../../../../index.md)/[com.paddle.ocr](../../index.md)/[PaddleOCR](../index.md)/[Companion](index.md)/[create](create.md)

# create

[release]\
suspend fun [create](create.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)): [PaddleOCR](../index.md)

Creates an OCR instance with the default models and settings.

#### Return

OCR instance backed by a new engine.

#### Parameters

release

| | |
|---|---|
| context | Context whose application instance supplies the model assets. |

[release]\
suspend fun [create](create.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), config: [PaddleOCRConfig](../../-paddle-o-c-r-config/index.md), engineConfig: [EngineConfig](../../-engine-config/index.md) = EngineConfig()): [PaddleOCR](../index.md)

Creates an OCR instance with the given configuration.

#### Return

OCR instance built from the given configuration.

#### Parameters

release

| | |
|---|---|
| context | Context whose application instance supplies the model assets. |
| config | Configuration options governing behavior and thresholds. |
| engineConfig | ONNX Runtime execution configuration options. |

[release]\
suspend fun [create](create.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), config: [PaddleOCRConfig](../../-paddle-o-c-r-config/index.md), engineConfig: [EngineConfig](../../-engine-config/index.md), detModelAssetPath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recModelAssetPath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recConfigAssetPath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [PaddleOCR](../index.md)

Creates an OCR instance from explicit model asset paths.

#### Return

OCR instance that uses the supplied model paths.

#### Parameters

release

| | |
|---|---|
| context | Context whose application instance supplies the model assets. |
| config | Configuration options governing behavior and thresholds. |
| engineConfig | ONNX Runtime execution configuration options. |
| detModelAssetPath | Text detection model asset path supplied to [create](create.md). |
| recModelAssetPath | Text recognition model asset path supplied to [create](create.md). |
| recConfigAssetPath | Text recognition config asset path supplied to [create](create.md). |