//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[CameraManager](index.md)/[startVideo](start-video.md)

# startVideo

[release]\
fun [startVideo](start-video.md)(file: [File](https://developer.android.com/reference/kotlin/java/io/File.html), includeAudio: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html), onStarted: () -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html), onFinished: ([Result](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-result/index.html)&lt;[File](https://developer.android.com/reference/kotlin/java/io/File.html)&gt;) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html))

Starts video recording and sends the saved file back to the Safe App.

#### Parameters

release

| | |
|---|---|
| file | Destination file that receives the recorded video. |
| includeAudio | Whether to include audio. |
| onStarted | Called when started is triggered. |
| onFinished | Called when finished is triggered. |