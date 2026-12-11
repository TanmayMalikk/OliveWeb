//[ppocr-sdk](../../../index.md)/[com.paddle.ocr.engine](../index.md)/[DetectionEngine](index.md)/[detect](detect.md)

# detect

[release]\
fun [detect](detect.md)(bitmap: [Bitmap](https://developer.android.com/reference/kotlin/android/graphics/Bitmap.html)): [DetectionEngine.DetectionResult](-detection-result/index.md)

Detects text regions in a bitmap.

#### Return

Detected text boxes with timing information.

#### Parameters

release

| | |
|---|---|
| bitmap | Bitmap to run text detection on. |

[release]\
fun [detect](detect.md)(src: Mat): [DetectionEngine.DetectionResult](-detection-result/index.md)

Detects text regions in a BGR matrix.

#### Return

Detected text boxes with timing information.

#### Parameters

release

| | |
|---|---|
| src | Src supplied to [detect](detect.md). |