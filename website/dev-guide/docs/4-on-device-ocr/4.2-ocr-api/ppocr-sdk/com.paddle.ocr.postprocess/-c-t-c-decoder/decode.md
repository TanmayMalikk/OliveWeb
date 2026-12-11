//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.postprocess](../index.md)/[CTCDecoder](index.md)/[decode](decode.md)

# decode

[release]\
fun [decode](decode.md)(output: [FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), shape: [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html), characterList: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[Pair](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-pair/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html)&gt;&gt;

Decodes the CTC decoder.

#### Return

List of resulting decode items.

#### Parameters

release

| | |
|---|---|
| output | Flattened model output in batch, time and class order. |
| shape | Dimensions of the output as batch, time steps and classes. |
| characterList | Collection of character list values to process. |