//[ppocr-sdk](../../../index.md)/[com.paddle.ocr](../index.md)/[PaddleOCRConfig](index.md)

# PaddleOCRConfig

[release]\
data class [PaddleOCRConfig](index.md)(val detImgMode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;BGR&quot;, val detLimitSideLen: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 64, val detLimitType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;min&quot;, val detMaxSideLimit: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 4000, val detThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 0.3f, val detBoxThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 0.6f, val detUnclipRatio: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 1.5f, val detMaxCandidates: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 3000, val detUseDilation: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, val detScoreMode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;fast&quot;, val detBoxType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;quad&quot;, val recScoreThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 0.0f, val recBatchSize: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 1)

## Constructors

| | |
|---|---|
| [PaddleOCRConfig](-paddle-o-c-r-config.md) | [release]<br>constructor(detImgMode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;BGR&quot;, detLimitSideLen: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 64, detLimitType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;min&quot;, detMaxSideLimit: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 4000, detThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 0.3f, detBoxThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 0.6f, detUnclipRatio: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 1.5f, detMaxCandidates: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 3000, detUseDilation: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false, detScoreMode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;fast&quot;, detBoxType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = &quot;quad&quot;, recScoreThresh: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) = 0.0f, recBatchSize: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) = 1) |

## Properties

| Name | Summary |
|---|---|
| [detBoxThresh](det-box-thresh.md) | [release]<br>val [detBoxThresh](det-box-thresh.md): [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) |
| [detBoxType](det-box-type.md) | [release]<br>val [detBoxType](det-box-type.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [detImgMode](det-img-mode.md) | [release]<br>val [detImgMode](det-img-mode.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [detLimitSideLen](det-limit-side-len.md) | [release]<br>val [detLimitSideLen](det-limit-side-len.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) |
| [detLimitType](det-limit-type.md) | [release]<br>val [detLimitType](det-limit-type.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [detMaxCandidates](det-max-candidates.md) | [release]<br>val [detMaxCandidates](det-max-candidates.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) |
| [detMaxSideLimit](det-max-side-limit.md) | [release]<br>val [detMaxSideLimit](det-max-side-limit.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) |
| [detScoreMode](det-score-mode.md) | [release]<br>val [detScoreMode](det-score-mode.md): [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) |
| [detThresh](det-thresh.md) | [release]<br>val [detThresh](det-thresh.md): [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) |
| [detUnclipRatio](det-unclip-ratio.md) | [release]<br>val [detUnclipRatio](det-unclip-ratio.md): [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) |
| [detUseDilation](det-use-dilation.md) | [release]<br>val [detUseDilation](det-use-dilation.md): [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) |
| [recBatchSize](rec-batch-size.md) | [release]<br>val [recBatchSize](rec-batch-size.md): [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html) |
| [recScoreThresh](rec-score-thresh.md) | [release]<br>val [recScoreThresh](rec-score-thresh.md): [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html) |