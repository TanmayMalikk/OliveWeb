//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipAudioSession](index.md)

# VoipAudioSession

interface [VoipAudioSession](index.md)

Audio session interface for connecting to LiveKit.

#### Inheritors

| |
|---|
| [LiveKitAudioSession](../-live-kit-audio-session/index.md) |

## Functions

| Name | Summary |
|---|---|
| [connect](connect.md) | [release]<br>abstract suspend fun [connect](connect.md)(details: [LiveKitConnectionDetails](../-live-kit-connection-details/index.md))<br>Connects the VoIP audio session. |
| [disconnect](disconnect.md) | [release]<br>abstract suspend fun [disconnect](disconnect.md)()<br>Disconnects the VoIP audio session. |
| [setMicrophoneMuted](set-microphone-muted.md) | [release]<br>abstract suspend fun [setMicrophoneMuted](set-microphone-muted.md)(muted: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html))<br>Sets microphone muted. |
| [setOnDisconnected](set-on-disconnected.md) | [release]<br>abstract fun [setOnDisconnected](set-on-disconnected.md)(listener: ([String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html))<br>Sets on disconnected. |
| [setOnParticipantCountChanged](set-on-participant-count-changed.md) | [release]<br>abstract fun [setOnParticipantCountChanged](set-on-participant-count-changed.md)(listener: ([Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html))<br>Sets on participant count changed. |
| [setSpeakerEnabled](set-speaker-enabled.md) | [release]<br>abstract suspend fun [setSpeakerEnabled](set-speaker-enabled.md)(enabled: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html))<br>Sets speaker enabled. |