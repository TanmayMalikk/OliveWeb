//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaTransferStore](index.md)

# MediaTransferStore

[release]\
class [MediaTransferStore](index.md)(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html))

Keystore encrypted persistence adapter for restartable [MediaUploadJob](../-media-upload-job/index.md) state.

`MediaTransferController` creates jobs here before scheduling work. [MediaUploadWorker](../-media-upload-worker/index.md) then reads and atomically rewrites the same records as parts complete. Only paths, encrypted metadata, wrapped keys, and transfer bookkeeping live in the vault. Bulk ciphertext remains in app private files.

This class is the process-death boundary, neither Compose state nor a ViewModel is required for an upload to resume after Android recreates the application.

## Constructors

| | |
|---|---|
| [MediaTransferStore](-media-transfer-store.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) |

## Functions

| Name | Summary |
|---|---|
| [all](all.md) | [release]<br>fun [all](all.md)(): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[MediaUploadJob](../-media-upload-job/index.md)&gt;<br>Returns all durable jobs, including completed/failed records available for diagnostics. |
| [get](get.md) | [release]<br>fun [get](get.md)(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [MediaUploadJob](../-media-upload-job/index.md)?<br>Reads one job by its client generated idempotency key. |
| [remove](remove.md) | [release]<br>fun [remove](remove.md)(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Removes bookkeeping only. Callers must separately decide whether ciphertext should be deleted. |
| [update](update.md) | [release]<br>fun [update](update.md)(id: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), change: ([MediaUploadJob](../-media-upload-job/index.md)) -&gt; [MediaUploadJob](../-media-upload-job/index.md)): [MediaUploadJob](../-media-upload-job/index.md)<br>Atomically derives and persists the next state from the current state. |
| [write](write.md) | [release]<br>fun [write](write.md)(job: [MediaUploadJob](../-media-upload-job/index.md))<br>Inserts or replaces one complete job snapshot in a single encrypted-vault update. |