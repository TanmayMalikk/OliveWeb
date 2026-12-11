//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.engine](../index.md)/[ORTSessionManager](index.md)/[runDetection](run-detection.md)

# runDetection

[release]\
fun [runDetection](run-detection.md)(input: [FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), shape: [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html)): [Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html)&gt;

Executes detection.

#### Return

The resulting [Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html) for run detection.

#### Parameters

release

| | |
|---|---|
| input | Flattened detection input tensor values. |
| shape | Dimensions of the detection input tensor. |