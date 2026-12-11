//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.engine](../index.md)/[ORTSessionManager](index.md)/[runRecognition](run-recognition.md)

# runRecognition

[release]\
fun [runRecognition](run-recognition.md)(input: [FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), shape: [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html)): [Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html)&gt;

Executes recognition.

#### Return

The resulting [Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html) for run recognition.

#### Parameters

release

| | |
|---|---|
| input | Flattened recognition input tensor values. |
| shape | Dimensions of the recognition input tensor. |