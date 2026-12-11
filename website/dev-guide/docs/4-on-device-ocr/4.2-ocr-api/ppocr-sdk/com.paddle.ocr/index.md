//[ppocr-sdk](../../index.md)/[com.paddle.ocr](index.md)

# Package-level declarations

## Types

| Name | Summary |
|---|---|
| [EngineConfig](-engine-config/index.md) | [release]<br>data class [EngineConfig](-engine-config/index.md)(val numThreads: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 4) |
| [PaddleOCR](-paddle-o-c-r/index.md) | [release]<br>class [PaddleOCR](-paddle-o-c-r/index.md) |
| [PaddleOCRConfig](-paddle-o-c-r-config/index.md) | [release]<br>data class [PaddleOCRConfig](-paddle-o-c-r-config/index.md)(val detImgMode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;BGR&quot;, val detLimitSideLen: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 64, val detLimitType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;min&quot;, val detMaxSideLimit: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 4000, val detThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 0.3f, val detBoxThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 0.6f, val detUnclipRatio: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 1.5f, val detMaxCandidates: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 3000, val detUseDilation: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, val detScoreMode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;fast&quot;, val detBoxType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;quad&quot;, val recScoreThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 0.0f, val recBatchSize: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 1) |