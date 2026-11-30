package com.olive.app.data.messaging

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.json.JSONObject
import java.io.IOException

class VoipManagerTest {
    @Test
    fun missingIdentityIsRefreshedBeforeSendingARequest() = runBlocking {
        val requests = mutableListOf<Request>()
        var refreshes = 0
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            requests += chain.request()
            chain.request().jsonResponse(body = "{\"calls\":[]}")
        }.build()
        val manager = VoipManager("https://voip.test", client,
            bearerTokenProvider = { null }, refreshedBearerTokenProvider = { refreshes++; "fresh" })
        manager.listCalls()
        assertEquals(1, refreshes)
        assertEquals("Bearer fresh", requests.single().header("Authorization"))
    }

    @Test
    fun missingIdentityNeverSendsAnAnonymousRequest() {
        var sent = false
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            sent = true
            chain.request().jsonResponse(body = "{}")
        }.build()
        val manager = VoipManager("https://voip.test", client,
            bearerTokenProvider = { null }, refreshedBearerTokenProvider = { null })
        val failure = assertThrows(VoipApiException::class.java) { runBlocking { manager.listCalls() } }
        assertEquals(401, failure.statusCode)
        assertEquals(false, sent)
    }

    @Test
    fun readTimeoutRetriesButCallCreationDoesNot() = runBlocking {
        var attempts = 0
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            attempts++
            if (attempts == 1 || chain.request().method == "POST") throw java.net.SocketTimeoutException("timeout")
            chain.request().jsonResponse(body = "{\"calls\":[]}")
        }.build()
        val manager = VoipManager("https://voip.test", client, bearerTokenProvider = { "token" })
        manager.listCalls()
        assertEquals(2, attempts)
        attempts = 0
        assertThrows(java.net.SocketTimeoutException::class.java) {
            runBlocking { manager.startCall("Group", "owner", listOf("friend"), conversationId = "group") }
        }
        assertEquals(1, attempts)
    }

    // Checks the start call sends every invitee and uses bearer token step with the test's sample data.
    @Test
    fun startCallSendsEveryInviteeAndUsesBearerToken() = runBlocking {
        val requests = mutableListOf<Request>()
        val manager = managerFor(
            responseBody = CALLRESPONSE,
            requests = requests,
            token = "user-token"
        )

        val call = manager.startCall(
            "  Support  ",
            "caller-1",
            listOf("user-2", "user-3"),
            callerName = "Alice",
            conversationId = "conversation-1",
        )

        assertEquals("call-1", call.callId)
        assertEquals("Support", call.name)
        assertEquals(listOf("user-2", "user-3"), call.participants.drop(1).map { it.userId })
        val createRequest = requests.single { it.url.encodedPath == "/api/calls" }
        assertEquals("Bearer user-token", createRequest.header("Authorization"))
        assertEquals(listOf("/api/calls"), requests.map { it.url.encodedPath })
        val requestBody = JSONObject(Buffer().also { createRequest.body?.writeTo(it) }.readUtf8())
        assertEquals("Support", requestBody.getString("name"))
        assertEquals("caller-1", requestBody.getString("callerId"))
        assertEquals("Alice", requestBody.getString("callerName"))
        assertEquals("conversation-1", requestBody.getString("conversationId"))
        assertEquals(listOf("user-2", "user-3"), requestBody.getJSONArray("participantIds")
            .let { array -> (0 until array.length()).map(array::getString) })
    }

    // Checks the incoming calls can be observed and accepted step with the test's sample data.
    @Test
    fun startCallSurfacesInviteesWithNotificationDeliveryFailures() = runBlocking {
        val requests = mutableListOf<Request>()
        val body = CALLRESPONSE.dropLast(1) + ""","notificationFailures":["user-3"]}"""
        val call = managerFor(
            responseBody = body,
            requests = requests,
            token = "user-token"
        ).startCall(
            "Support",
            "caller-1",
            listOf("user-2", "user-3"),
            conversationId = "conversation-1",
        )

        assertEquals(listOf("user-3"), call.undeliveredInviteeIds)
    }

    @Test
    fun liveKitTokenRequestUsesFirebaseIdentityAndParsesRoomDetails() = runBlocking {
        val requests = mutableListOf<Request>()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                requests += chain.request()
                chain.request().jsonResponse(
                    body = """{"callId":"call-1","serverUrl":"wss://olive-test.livekit.cloud","token":"signed-token","roomName":"olive-call"}"""
                )
            }
            .build()
        val manager = VoipManager(
            apiBaseUrl = "https://voip.test",
            httpClient = client,
            bearerTokenProvider = { "firebase-id-token" },
        )

        val details = manager.getLiveKitConnectionDetails("call-1")

        assertEquals(
            LiveKitConnectionDetails(
                serverUrl = "wss://olive-test.livekit.cloud",
                token = "signed-token",
                roomName = "olive-call"
            ),
            details
        )
        assertEquals("/calls/token", requests.single().url.encodedPath)
        assertTrue(requests.single().header("Authorization")?.startsWith("Bearer ") == true)
        assertEquals("call-1", JSONObject(Buffer().also {
            requests.single().body?.writeTo(it)
        }.readUtf8()).getString("callId"))
    }

    @Test
    fun pushTokenRegistrationUsesAuthenticatedDeviceScopedEndpoints() = runBlocking {
        val requests = mutableListOf<Request>()
        val manager = managerFor(
            responseBody = "{}",
            requests = requests,
            token = "firebase-id-token"
        )

        manager.registerPushToken("install-123", "fcm-token")
        manager.unregisterPushToken("install-123")

        assertEquals(
            listOf(
                "POST /notifications/register",
                "DELETE /notifications/register"
            ),
            requests.map { "${it.method} ${it.url.encodedPath}" }
        )
        assertTrue(requests.all { it.header("Authorization")?.startsWith("Bearer ") == true })
        val registration = JSONObject(Buffer().also { requests.first().body?.writeTo(it) }.readUtf8())
        assertEquals("install-123", registration.getString("deviceId"))
        assertEquals("fcm-token", registration.getString("token"))
        val unregistration = JSONObject(Buffer().also { requests.last().body?.writeTo(it) }.readUtf8())
        assertEquals("install-123", unregistration.getString("deviceId"))
    }

    @Test
    fun incomingCallsCanBeObservedAndAccepted() = runBlocking {
        val requests = mutableListOf<Request>()
        val manager = managerFor(
            responseBody = INVITATIONRESPONSE,
            requests = requests,
            acceptResponseBody = CALLRESPONSE
        )

        val invitations = manager.receiveCalls("user 2", pollingIntervalMillis = 1).first()
        assertEquals("call-1", invitations.single().callId)
        assertEquals("caller-1", invitations.single().callerId)
        assertEquals(VoipState.Ringing("call-1", "Support", "caller-1"), manager.state.value)

        val accepted = manager.acceptCall("call-1", "user 2")
        assertEquals(VoipParticipantStatus.ACCEPTED, accepted.participants[1].status)
        assertEquals("/api/calls/call-1/accept", requests.last().url.encodedPath)
        assertEquals("user 2", requests.first().url.queryParameter("userId"))
    }

    @Test
    fun callHistoryParsesMissedCallConversationAndTimestamps() = runBlocking {
        val manager = managerForResponse(
            body = """{"calls":[{"callId":"call-1","name":"Bob","callerId":"alice","callerName":"Alice","conversationId":"conversation-1","status":"missed","createdAt":1000,"expiresAt":21000,"endedAt":21000,"endReason":"missed","participants":[{"userId":"alice","status":"accepted"},{"userId":"bob","status":"pending"}]}]}"""
        )

        val call = manager.listCalls().single()

        assertEquals(VoipCallStatus.MISSED, call.status)
        assertEquals("conversation-1", call.conversationId)
        assertEquals(1_000L, call.createdAt)
        assertEquals(21_000L, call.endedAt)
    }

    // Checks the api errors are propagated with their status and code step with the test's sample data.
    @Test
    fun apiErrorsArePropagatedWithTheirStatusAndCode() {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                chain.request().jsonResponse(
                    code = 401,
                    body = """{"error":{"code":"unauthorized","message":"Sign in required"}}"""
                )
            }
            .build()
        val manager = VoipManager(
            apiBaseUrl = "https://voip.test",
            httpClient = client,
            bearerTokenProvider = { "firebase-id-token" },
            refreshedBearerTokenProvider = { "refreshed-firebase-id-token" },
        )

        val error = assertThrows(VoipApiException::class.java) {
            runBlocking { manager.getIncomingCalls("user-1") }
        }

        assertEquals(401, error.statusCode)
        assertEquals("unauthorized", error.errorCode)
        assertEquals("Sign in required", error.message)
    }

    // Uses a fresh Firebase token after the server rejects the cached token, then completes the call request.
    @Test
    fun unauthorizedCachedTokenIsRefreshedOnce() = runBlocking {
        val requests = mutableListOf<Request>()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                requests += chain.request()
                if (requests.size == 1) {
                    chain.request().jsonResponse(
                        code = 401,
                        body = """{"error":{"code":"unauthorized","message":"A valid Firebase bearer token is required"}}""",
                    )
                } else {
                    chain.request().jsonResponse(body = INVITATIONRESPONSE)
                }
            }
            .build()
        val manager = VoipManager(
            apiBaseUrl = "https://voip.test",
            httpClient = client,
            bearerTokenProvider = { "expired-token" },
            refreshedBearerTokenProvider = { "fresh-token" },
        )

        val invitations = manager.getIncomingCalls("user-2")

        assertEquals(1, invitations.size)
        assertEquals("Bearer expired-token", requests.first().header("Authorization"))
        assertEquals("Bearer fresh-token", requests.last().header("Authorization"))
    }

    // Checks the server error without json uses status fallback step with the test's sample data.
    @Test
    fun serverErrorWithoutJsonUsesStatusFallback() {
        val manager = managerForResponse(code = 503, body = "maintenance")

        val error = assertThrows(VoipApiException::class.java) {
            runBlocking { manager.getIncomingCalls("user-1") }
        }

        assertEquals(503, error.statusCode)
        assertEquals(null, error.errorCode)
        assertTrue(error.message!!.contains("503"))
    }

    // Checks the network failures are not converted to successful responses step with the test's sample data.
    @Test
    fun networkFailuresAreNotConvertedToSuccessfulResponses() {
        val client = OkHttpClient.Builder()
            .addInterceptor { throw IOException("Connection refused") }
            .build()
        val manager = VoipManager(
            apiBaseUrl = "https://voip.test",
            httpClient = client,
            bearerTokenProvider = { "firebase-id-token" }
        )

        val error = assertThrows(IOException::class.java) {
            runBlocking { manager.getIncomingCalls("user-1") }
        }

        assertEquals("Connection refused", error.message)
    }

    // Checks the malformed successful payload is reported step with the test's sample data.
    @Test
    fun malformedSuccessfulPayloadIsReported() {
        val manager = managerForResponse(body = """{"invitations":""")

        assertThrows(Exception::class.java) {
            runBlocking { manager.getIncomingCalls("user-1") }
        }
    }

    // Checks the unknown participant status is reported instead of accepted as valid step with the test's sample data.
    @Test
    fun unknownParticipantStatusIsReportedInsteadOfAcceptedAsValid() {
        val unknownStatus = """{"invitations":[{"callId":"call-1","callerId":"caller-1","name":"Support","status":"maybe"}]}"""
        val manager = managerForResponse(body = unknownStatus)

        val error = assertThrows(IOException::class.java) {
            runBlocking { manager.getIncomingCalls("user-1") }
        }

        assertTrue(error.message!!.contains("unknown participant status"))
    }

    // Checks the declining invitation uses decline endpoint and body step with the test's sample data.
    @Test
    fun decliningInvitationUsesDeclineEndpointAndBody() = runBlocking {
        val requests = mutableListOf<Request>()
        val manager = managerFor(responseBody = CALLRESPONSE, requests = requests)

        manager.declineCall("call/with space", "user-2")

        assertEquals("/api/calls/call%2Fwith%20space/decline", requests.single().url.encodedPath)
        val body = JSONObject(Buffer().also { requests.single().body?.writeTo(it) }.readUtf8())
        assertEquals("user-2", body.getString("userId"))
    }

    // Checks the invalid call and polling inputs are rejected before network access step with the test's sample data.
    @Test
    fun invalidCallAndPollingInputsAreRejectedBeforeNetworkAccess() {
        val requests = mutableListOf<Request>()
        val manager = managerFor(responseBody = CALLRESPONSE, requests = requests)
        val invalidCalls = listOf(
            Triple("", "caller-1", listOf("user-2")),
            Triple("Support", "", listOf("user-2")),
            Triple("Support", "caller-1", emptyList()),
            Triple("Support", "caller-1", listOf(" ")),
            Triple("Support", "caller-1", listOf("user-2", "user-2")),
            Triple("Support", "caller-1", listOf("caller-1"))
        )

        invalidCalls.forEach { (name, callerId, participants) ->
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking {
                    manager.startCall(
                        name,
                        callerId,
                        participants,
                        conversationId = "conversation-1",
                    )
                }
            }
        }
        assertThrows(IllegalArgumentException::class.java) { manager.receiveCalls(" ", 1) }
        assertThrows(IllegalArgumentException::class.java) { manager.receiveCalls("user-1", 0) }
        assertThrows(IllegalArgumentException::class.java) {
            VoipManager(apiBaseUrl = "http://insecure.example.test")
        }
        assertThrows(IllegalArgumentException::class.java) {
            VoipManager(apiBaseUrl = "http://10.0.2.2.attacker.test")
        }
        assertThrows(IllegalArgumentException::class.java) {
            VoipManager(apiBaseUrl = "https://")
        }
        VoipManager(apiBaseUrl = "http://10.0.2.2:3000")
        assertEquals(emptyList<Request>(), requests)
    }

    // A build without the optional VoIP URL opens normally and rejects only call requests.
    @Test
    fun missingVoipConfigurationDoesNotCrashDuringManagerCreation() {
        val manager = VoipManager(apiBaseUrl = "")

        val error = assertThrows(IllegalStateException::class.java) {
            runBlocking { manager.listCalls() }
        }

        assertTrue(error.message.orEmpty().contains("no VoIP service configured"))
    }

    // Checks the polling clears ringing state when invitations disappear step with the test's sample data.
    @Test
    fun pollingClearsRingingStateWhenInvitationsDisappear() = runBlocking {
        var requestCount = 0
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                requestCount += 1
                val body = if (requestCount == 1) INVITATIONRESPONSE else """{"invitations":[]}"""
                chain.request().jsonResponse(body = body)
            }
            .build()
        val manager = VoipManager(
            apiBaseUrl = "https://voip.test",
            httpClient = client,
            bearerTokenProvider = { "firebase-id-token" }
        )

        val results = manager.receiveCalls("user-2", pollingIntervalMillis = 1)
            .take(2)
            .toList()

        assertEquals(2, results.size)
        assertEquals(1, results.first().size)
        assertEquals(emptyList<VoipInvitation>(), results.last())
        assertEquals(VoipState.Idle, manager.state.value)
    }

    // Checks the manager for step with the test's sample data.
    private fun managerFor(
        responseBody: String,
        requests: MutableList<Request>,
        token: String? = "fixture-token",
        acceptResponseBody: String = responseBody
    ): VoipManager {
        val client = OkHttpClient.Builder()
            .addInterceptor(Interceptor { chain ->
                val request = chain.request()
                requests += request
                val response = when {
                    request.url.encodedPath == "/api/calls/invitations" ->
                        request.jsonResponse(body = INVITATIONRESPONSE)
                    request.url.encodedPath.endsWith("/accept") ->
                        request.jsonResponse(body = acceptResponseBody)
                    else -> request.jsonResponse(body = responseBody)
                }
                response
            })
            .build()
        return VoipManager(
            apiBaseUrl = "https://voip.test",
            httpClient = client,
            bearerTokenProvider = { token }
        )
    }

    // Checks the manager for response step with the test's sample data.
    private fun managerForResponse(
        code: Int = 200,
        body: String
    ): VoipManager {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain -> chain.request().jsonResponse(code = code, body = body) }
            .build()
        return VoipManager(
            apiBaseUrl = "https://voip.test",
            httpClient = client,
            bearerTokenProvider = { "firebase-id-token" }
        )
    }

    // Builds a fake server response so each VoIP test can control the returned JSON.
    private fun Request.jsonResponse(code: Int = 200, body: String): Response =
        Response.Builder()
            .request(this)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(if (code in 200..299) "OK" else "Unauthorized")
            .body(body.toResponseBody("application/json".toMediaType()))
            .build()

    companion object {
        private const val CALLRESPONSE =
            """{"callId":"call-1","name":"Support","callerId":"caller-1","participants":[{"userId":"caller-1","status":"accepted"},{"userId":"user-2","status":"accepted"},{"userId":"user-3","status":"pending"}]}"""
        private const val INVITATIONRESPONSE =
            """{"invitations":[{"callId":"call-1","callerId":"caller-1","name":"Support","status":"pending"}]}"""
    }
}
