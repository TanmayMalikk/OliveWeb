//[app](../../../index.md)/[com.olive.app.data.safety](../index.md)/[CameraManager](index.md)

# CameraManager

[release]\
class [CameraManager](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))

CameraX adapter that writes only to app private files supplied by the caller.

## Constructors

| | |
|---|---|
| [CameraManager](-camera-manager.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) |

## Functions

| Name | Summary |
|---|---|
| [bindCamera](bind-camera.md) | [release]<br>suspend fun [bindCamera](bind-camera.md)(lifecycleOwner: [LifecycleOwner](https://developer.android.com/reference/kotlin/androidx/lifecycle/LifecycleOwner.html), previewView: [PreviewView](https://developer.android.com/reference/kotlin/androidx/camera/view/PreviewView.html), frontFacing: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html) = false)<br>Connects CameraX to the selected lens and the Safe App preview. |
| [cancelVideo](cancel-video.md) | [release]<br>fun [cancelVideo](cancel-video.md)()<br>Stops the current video recording without keeping an unfinished capture. |
| [capturePhoto](capture-photo.md) | [release]<br>suspend fun [capturePhoto](capture-photo.md)(file: [File](https://developer.android.com/reference/kotlin/java/io/File.html)): [File](https://developer.android.com/reference/kotlin/java/io/File.html)<br>Takes a photo and saves it to the private capture file. |
| [changeZoom](change-zoom.md) | [release]<br>fun [changeZoom](change-zoom.md)(multiplier: [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html)): [Float](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-float/index.html)<br>Changes the live preview zoom and keeps the requested value inside the camera's supported range. |
| [release](release.md) | [release]<br>fun [release](release.md)()<br>Safety. Releases the resources used by the feature. |
| [startVideo](start-video.md) | [release]<br>fun [startVideo](start-video.md)(file: [File](https://developer.android.com/reference/kotlin/java/io/File.html), includeAudio: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html), onStarted: () -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html), onFinished: ([Result](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-result/index.html)&lt;[File](https://developer.android.com/reference/kotlin/java/io/File.html)&gt;) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html))<br>Starts video recording and sends the saved file back to the Safe App. |
| [stopVideo](stop-video.md) | [release]<br>fun [stopVideo](stop-video.md)()<br>Safety. Stops video. |
| [unbind](unbind.md) | [release]<br>fun [unbind](unbind.md)()<br>Stops camera recording and releases CameraX resources. |