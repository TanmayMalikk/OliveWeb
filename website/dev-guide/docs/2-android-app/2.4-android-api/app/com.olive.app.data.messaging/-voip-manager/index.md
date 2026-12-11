//[app](../../../index.md)/[com.olive.app.data.messaging](../index.md)/[VoipManager](index.md)

# VoipManager

[release]\
class [VoipManager](index.md)(apiBaseUrl: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = BuildConfig.VOIP_API_BASE_URL, httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .callTimeout(45, java.util.concurrent.TimeUnit.SECONDS)
        .build(), bearerTokenProvider: suspend () -&gt; [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = {
        FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.await()?.token
    }, refreshedBearerTokenProvider: suspend () -&gt; [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = {
        FirebaseAuth.getInstance().currentUser?.getIdToken(true)?.await()?.token
    })

## Constructors

| | |
|---|---|
| [VoipManager](-voip-manager.md) | [release]<br>constructor(apiBaseUrl: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = BuildConfig.VOIP_API_BASE_URL, httpClient: OkHttpClient = OkHttpClient.Builder()         .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)         .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)         .callTimeout(45, java.util.concurrent.TimeUnit.SECONDS)         .build(), bearerTokenProvider: suspend () -&gt; [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = {         FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.await()?.token     }, refreshedBearerTokenProvider: suspend () -&gt; [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)? = {         FirebaseAuth.getInstance().currentUser?.getIdToken(true)?.await()?.token     }) |

## Types

| Name | Summary |
|---|---|
| [Companion](-companion/index.md) | [release]<br>object [Companion](-companion/index.md) |

## Properties

| Name | Summary |
|---|---|
| [state](state.md) | [release]<br>val [state](state.md): StateFlow&lt;[VoipState](../-voip-state/index.md)&gt; |

## Functions

| Name | Summary |
|---|---|
| [acceptCall](accept-call.md) | [release]<br>suspend fun [acceptCall](accept-call.md)(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), userId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [VoipCall](../-voip-call/index.md)<br>Accepts the incoming VoIP call and starts its audio session. |
| [declineCall](decline-call.md) | [release]<br>suspend fun [declineCall](decline-call.md)(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), userId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [VoipCall](../-voip-call/index.md)<br>Declines the incoming VoIP call and closes its session. |
| [endCall](end-call.md) | [release]<br>suspend fun [endCall](end-call.md)(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Deletes the server call record after the call has ended. |
| [getIncomingCalls](get-incoming-calls.md) | [release]<br>suspend fun [getIncomingCalls](get-incoming-calls.md)(userId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[VoipInvitation](../-voip-invitation/index.md)&gt;<br>Loads the unanswered call invitations for one user. |
| [getLiveKitConnectionDetails](get-live-kit-connection-details.md) | [release]<br>suspend fun [getLiveKitConnectionDetails](get-live-kit-connection-details.md)(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [LiveKitConnectionDetails](../-live-kit-connection-details/index.md)<br>Returns live kit connection details. |
| [leaveCall](leave-call.md) | [release]<br>suspend fun [leaveCall](leave-call.md)(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Removes this phone from a group call without disconnecting everyone else. |
| [listCalls](list-calls.md) | [release]<br>suspend fun [listCalls](list-calls.md)(): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[VoipCall](../-voip-call/index.md)&gt;<br>Loads every call record currently visible to the signed in client. |
| [receiveCalls](receive-calls.md) | [release]<br>fun [receiveCalls](receive-calls.md)(userId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), pollingIntervalMillis: [Long](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-long/index.html) = DEFAULT_POLLING_INTERVAL_MILLIS): Flow&lt;[List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[VoipInvitation](../-voip-invitation/index.md)&gt;&gt;<br>Polls the server and updates the ringing state until the collector stops. |
| [registerPushToken](register-push-token.md) | [release]<br>suspend fun [registerPushToken](register-push-token.md)(deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), token: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Registers push token. |
| [rejoinCall](rejoin-call.md) | [release]<br>suspend fun [rejoinCall](rejoin-call.md)(callId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [VoipCall](../-voip-call/index.md)<br>Restores a previous member while at least two people are still in the group call. |
| [startCall](start-call.md) | [release]<br>suspend fun [startCall](start-call.md)(name: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), callerId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html), participantIds: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)&gt;, callerName: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html) = name, conversationId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html)): [VoipCall](../-voip-call/index.md)<br>Creates a new call record and invites each selected participant. |
| [unregisterPushToken](unregister-push-token.md) | [release]<br>suspend fun [unregisterPushToken](unregister-push-token.md)(deviceId: [String](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-string/index.html))<br>Unregisters push token. |