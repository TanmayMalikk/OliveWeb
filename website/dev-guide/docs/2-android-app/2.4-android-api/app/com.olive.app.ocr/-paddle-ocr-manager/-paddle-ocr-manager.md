//[app](../../../index.md)/[com.olive.app.ocr](../index.md)/[PaddleOcrManager](index.md)/[PaddleOcrManager](-paddle-ocr-manager.md)

# PaddleOcrManager

[release]\

@[JvmOverloads](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-jvm-overloads/index.html)

constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), initOpenCv: () -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html) = { check(OpenCVUtils.init()) { &quot;OpenCV initialization failed&quot; } }, straightenerFactory: ([Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) -&gt; [OrientationPreprocessor](../-orientation-preprocessor/index.md) = ::OrientationPreprocessor, ocrFactory: suspend ([Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) -&gt; PaddleOCR = { ctx -&gt;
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