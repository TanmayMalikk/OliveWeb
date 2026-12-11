//[app](../../../index.md)/[com.olive.app.ocr](../index.md)/[PaddleOcrManager](index.md)

# PaddleOcrManager

[release]\
class [PaddleOcrManager](index.md)@[JvmOverloads](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-jvm-overloads/index.html)constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), initOpenCv: () -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html) = { check(OpenCVUtils.init()) { &quot;OpenCV initialization failed&quot; } }, straightenerFactory: ([Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) -&gt; [OrientationPreprocessor](../-orientation-preprocessor/index.md) = ::OrientationPreprocessor, ocrFactory: suspend ([Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) -&gt; PaddleOCR = { ctx -&gt;
        PaddleOCR.create(
            context = ctx,
            config = PaddleOCRConfig(
                detImgMode = &quot;BGR&quot;,
                detLimitSideLen = 960,
                detLimitType = &quot;max&quot;,
                detMaxSideLimit = 960,
                detThresh = 0.3f,
                detBoxThresh = 0.6f,
                detUnclipRatio = 1.5f,
                detMaxCandidates = 3000,
                detUseDilation = false,
                detScoreMode = &quot;fast&quot;,
                detBoxType = &quot;quad&quot;,
                recScoreThresh = 0.0f,
                recBatchSize = 1,
            ),
            engineConfig = EngineConfig(
                numThreads = 4
            ),
            detModelAssetPath = &quot;models/det/inference.onnx&quot;,
            recModelAssetPath = &quot;models/rec/inference.onnx&quot;,
            recConfigAssetPath = &quot;models/rec/inference.yml&quot;
        )
    })

## Constructors

| | |
|---|---|
| [PaddleOcrManager](-paddle-ocr-manager.md) | [release]<br>@[JvmOverloads](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-jvm-overloads/index.html)<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), initOpenCv: () -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html) = { check(OpenCVUtils.init()) { &quot;OpenCV initialization failed&quot; } }, straightenerFactory: ([Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) -&gt; [OrientationPreprocessor](../-orientation-preprocessor/index.md) = ::OrientationPreprocessor, ocrFactory: suspend ([Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) -&gt; PaddleOCR = { ctx -&gt;         PaddleOCR.create(             context = ctx,             config = PaddleOCRConfig(                 detImgMode = &quot;BGR&quot;,                 detLimitSideLen = 960,                 detLimitType = &quot;max&quot;,                 detMaxSideLimit = 960,                 detThresh = 0.3f,                 detBoxThresh = 0.6f,                 detUnclipRatio = 1.5f,                 detMaxCandidates = 3000,                 detUseDilation = false,                 detScoreMode = &quot;fast&quot;,                 detBoxType = &quot;quad&quot;,                 recScoreThresh = 0.0f,                 recBatchSize = 1,             ),             engineConfig = EngineConfig(                 numThreads = 4             ),             detModelAssetPath = &quot;models/det/inference.onnx&quot;,             recModelAssetPath = &quot;models/rec/inference.onnx&quot;,             recConfigAssetPath = &quot;models/rec/inference.yml&quot;         )     }) |

## Functions

| Name | Summary |
|---|---|
| [recognizeDocument](recognize-document.md) | [release]<br>suspend fun [recognizeDocument](recognize-document.md)(imageBytes: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)): [OcrResult](../-ocr-result/index.md)<br>Paddle ocr manager: Reads text from the selected document image. It prepares the picture before the app reads or saves it. |
| [recognizeDocumentWithPreview](recognize-document-with-preview.md) | [release]<br>suspend fun [recognizeDocumentWithPreview](recognize-document-with-preview.md)(imageBytes: [ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html)): [Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[ByteArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-byte-array/index.html), [OcrResult](../-ocr-result/index.md)&gt;<br>Paddle ocr manager: Reads text and builds a preview for the selected document image. It prepares the picture before the app reads or saves it. |
| [release](release.md) | [release]<br>suspend fun [release](release.md)()<br>Releases the resources used by the feature for paddle ocr manager. It prepares the picture before the app reads or saves it. |