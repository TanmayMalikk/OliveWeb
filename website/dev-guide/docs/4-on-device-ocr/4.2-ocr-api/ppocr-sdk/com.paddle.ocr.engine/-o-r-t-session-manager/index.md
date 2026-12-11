//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.engine](../index.md)/[ORTSessionManager](index.md)

# ORTSessionManager

[release]\
class [ORTSessionManager](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), config: [EngineConfig](../../com.paddle.ocr/-engine-config/index.md))

## Constructors

| | |
|---|---|
| [ORTSessionManager](-o-r-t-session-manager.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html), config: [EngineConfig](../../com.paddle.ocr/-engine-config/index.md)) |

## Properties

| Name | Summary |
|---|---|
| [coldLoadTimeMs](cold-load-time-ms.md) | [release]<br>var [coldLoadTimeMs](cold-load-time-ms.md): [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) |

## Functions

| Name | Summary |
|---|---|
| [loadModels](load-models.md) | [release]<br>fun [loadModels](load-models.md)(detAssetPath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), recAssetPath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Loads models. |
| [release](release.md) | [release]<br>fun [release](release.md)()<br>Closes the detection and recognition sessions and the ONNX environment. |
| [runDetection](run-detection.md) | [release]<br>fun [runDetection](run-detection.md)(input: [FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), shape: [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html)): [Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html)&gt;<br>Executes detection. |
| [runRecognition](run-recognition.md) | [release]<br>fun [runRecognition](run-recognition.md)(input: [FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), shape: [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html)): [Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html)&gt;<br>Executes recognition. |