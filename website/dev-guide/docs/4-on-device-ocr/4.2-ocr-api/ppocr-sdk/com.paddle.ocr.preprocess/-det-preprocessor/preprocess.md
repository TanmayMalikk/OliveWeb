//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.preprocess](../index.md)/[DetPreprocessor](index.md)/[preprocess](preprocess.md)

# preprocess

[release]\
fun [preprocess](preprocess.md)(bitmap: [Bitmap](https://developer.android.com/reference/kotlin/android/graphics/Bitmap.html), limitSideLen: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), limitType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), maxSideLimit: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), imgMode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [DetPreprocessResult](../-det-preprocess-result/index.md)

Computes preprocess.

#### Return

Resized tensor data with its shape and original dimensions.

#### Parameters

release

| | |
|---|---|
| bitmap | Bitmap to resize and normalize for detection. |
| limitSideLen | Limit side len supplied to [preprocess](preprocess.md). |
| limitType | Limit type supplied to [preprocess](preprocess.md). |
| maxSideLimit | Maximum side limit supplied to [preprocess](preprocess.md). |
| imgMode | Img mode supplied to [preprocess](preprocess.md). |

[release]\
fun [preprocess](preprocess.md)(src: Mat, limitSideLen: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), limitType: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), maxSideLimit: [Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html), imgMode: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [DetPreprocessResult](../-det-preprocess-result/index.md)

Computes preprocess.

#### Return

The resulting [DetPreprocessResult](../-det-preprocess-result/index.md) instance.

#### Parameters

release

| | |
|---|---|
| src | Src supplied to [preprocess](preprocess.md). |
| limitSideLen | Limit side len supplied to [preprocess](preprocess.md). |
| limitType | Limit type supplied to [preprocess](preprocess.md). |
| maxSideLimit | Maximum side limit supplied to [preprocess](preprocess.md). |
| imgMode | Img mode supplied to [preprocess](preprocess.md). |