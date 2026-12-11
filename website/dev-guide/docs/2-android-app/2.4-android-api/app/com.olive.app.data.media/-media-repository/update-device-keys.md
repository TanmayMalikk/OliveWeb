//[app](../../../index.md)/[com.olive.app.data.media](../index.md)/[MediaRepository](index.md)/[updateDeviceKeys](update-device-keys.md)

# updateDeviceKeys

[release]\
open suspend override fun [updateDeviceKeys](update-device-keys.md)(mediaId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), deviceWrappedKeys: [Map](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-map/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;): [CloudMediaRecord](../-cloud-media-record/index.md)

Adds the wrapped file keys needed by newly authorized devices.

#### Parameters

release

| | |
|---|---|
| mediaId | ID of the media object gaining device access. |
| deviceWrappedKeys | Key copies wrapped for the newly authorized devices. |