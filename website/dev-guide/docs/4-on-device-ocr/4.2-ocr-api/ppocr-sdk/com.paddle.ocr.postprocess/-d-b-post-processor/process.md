//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.postprocess](../index.md)/[DBPostProcessor](index.md)/[process](process.md)

# process

[release]\
fun [process](process.md)(pred: [FloatArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float-array/index.html), predShape: [LongArray](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long-array/index.html), thresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html), boxThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html), unclipRatio: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html), maxCandidates: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), useDilation: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html), scoreMode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), boxType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), originalH: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), originalW: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[OCRBox](../../com.paddle.ocr.model/-o-c-r-box/index.md)&gt;

Processes the DB post processor.

#### Return

List of resulting process items.

#### Parameters

release

| | |
|---|---|
| pred | Numeric array of pred values. |
| predShape | Numeric array of pred shape values. |
| thresh | Thresh supplied to [process](process.md). |
| boxThresh | Box thresh supplied to [process](process.md). |
| unclipRatio | Unclip ratio supplied to [process](process.md). |
| maxCandidates | Maximum candidates supplied to [process](process.md). |
| useDilation | Whether to use dilation. |
| scoreMode | Score mode supplied to [process](process.md). |
| boxType | Box type supplied to [process](process.md). |
| originalH | Original h supplied to [process](process.md). |
| originalW | Original w supplied to [process](process.md). |