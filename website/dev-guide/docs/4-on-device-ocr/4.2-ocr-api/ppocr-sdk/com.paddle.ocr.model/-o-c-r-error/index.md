//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.model](../index.md)/[OCRError](index.md)

# OCRError

sealed class [OCRError](index.md) : [Exception](https://developer.android.com/reference/kotlin/java/lang/Exception.html)

#### Inheritors

| |
|---|
| [ModelNotFound](-model-not-found/index.md) |
| [ModelLoadFailed](-model-load-failed/index.md) |
| [ConfigParseFailed](-config-parse-failed/index.md) |
| [InvalidImage](-invalid-image/index.md) |
| [InferenceFailed](-inference-failed/index.md) |
| [DecodeError](-decode-error/index.md) |

## Types

| Name | Summary |
|---|---|
| [ConfigParseFailed](-config-parse-failed/index.md) | [release]<br>class [ConfigParseFailed](-config-parse-failed/index.md)(path: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), cause: [Throwable](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-throwable/index.html)? = null) : [OCRError](index.md) |
| [DecodeError](-decode-error/index.md) | [release]<br>class [DecodeError](-decode-error/index.md)(message: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), cause: [Throwable](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-throwable/index.html)? = null) : [OCRError](index.md) |
| [InferenceFailed](-inference-failed/index.md) | [release]<br>class [InferenceFailed](-inference-failed/index.md)(stage: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), cause: [Throwable](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-throwable/index.html)) : [OCRError](index.md) |
| [InvalidImage](-invalid-image/index.md) | [release]<br>class [InvalidImage](-invalid-image/index.md) : [OCRError](index.md) |
| [ModelLoadFailed](-model-load-failed/index.md) | [release]<br>class [ModelLoadFailed](-model-load-failed/index.md)(modelName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), cause: [Throwable](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-throwable/index.html)) : [OCRError](index.md) |
| [ModelNotFound](-model-not-found/index.md) | [release]<br>class [ModelNotFound](-model-not-found/index.md)(modelPath: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), cause: [Throwable](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-throwable/index.html)? = null) : [OCRError](index.md) |