//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[LiveKitAudioSession](index.md)

# LiveKitAudioSession

[release]\
class [LiveKitAudioSession](index.md) : [VoipAudioSession](../-voip-audio-session/index.md)

LiveKit-backed implementation of [VoipAudioSession](../-voip-audio-session/index.md).

## Constructors

| | |
|---|---|
| [LiveKitAudioSession](-live-kit-audio-session.md) | [release]<br>constructor(context: [Context](https://developer.android.com/reference/kotlin/android/content/Context.html)) |

## Functions

| Name | Summary |
|---|---|
| [connect](connect.md) | [release]<br>open suspend override fun [connect](connect.md)(details: [LiveKitConnectionDetails](../-live-kit-connection-details/index.md))<br>Connects the live kit audio session. |
| [disconnect](disconnect.md) | [release]<br>open suspend override fun [disconnect](disconnect.md)()<br>Disconnects the live kit audio session. |
| [setMicrophoneMuted](set-microphone-muted.md) | [release]<br>open suspend override fun [setMicrophoneMuted](set-microphone-muted.md)(muted: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html))<br>Sets microphone muted. |
| [setOnDisconnected](set-on-disconnected.md) | [release]<br>open override fun [setOnDisconnected](set-on-disconnected.md)(listener: ([String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)?) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html))<br>Sets on disconnected. |
| [setOnParticipantCountChanged](set-on-participant-count-changed.md) | [release]<br>open override fun [setOnParticipantCountChanged](set-on-participant-count-changed.md)(listener: ([Int](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-int/index.html)) -&gt; [Unit](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-unit/index.html))<br>Sets on participant count changed. |
| [setSpeakerEnabled](set-speaker-enabled.md) | [release]<br>open suspend override fun [setSpeakerEnabled](set-speaker-enabled.md)(enabled: [Boolean](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-boolean/index.html))<br>Sets speaker enabled. |