package com.olive.app.security

import com.olive.app.data.account.AccountRecoveryAuthenticator
import com.olive.app.data.account.AccountRecoveryCallable
import com.olive.app.data.account.OpaqueClientProtocol
import com.olive.app.data.account.OpaqueRecoveryRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64
import java.util.UUID

class OpaqueRecoveryRepositoryTest {

    private val accountId = "test-uid-123"
    private val password = "test-password-456"
    private val exportKey = ByteArray(32) { 7 }
    private val recoveryKey = AccountRecoveryKey.generate()

    @Test
    fun `enrollment performs complete OPAQUE registration exchange and publishes envelope`() = runBlocking {
        val calls = mutableListOf<Pair<String, Map<String, Any?>>>()
        val fakeCallable = AccountRecoveryCallable { name, data ->
            calls += name to data
            when (name) {
                "opaqueRecoveryBeginRegistration" -> mapOf("registrationResponse" to "server-reg-resp")
                "opaqueRecoveryFinishRegistration" -> mapOf("success" to true, "opaqueRecordId" to data["opaqueRecordId"])
                else -> error("Unexpected call: $name")
            }
        }

        var reauthenticated = false
        val fakeAuthenticator = AccountRecoveryAuthenticator { _, _ -> reauthenticated = true }

        val fakeOpaqueClient = object : OpaqueClientProtocol {
            override suspend fun startRegistration(password: String) =
                OpaqueClientProtocol.RegistrationStart("state-1", "client-reg-req")

            override suspend fun finishRegistration(state: String, response: String, password: String) =
                OpaqueClientProtocol.RegistrationFinish("reg-record-string", exportKey)

            override suspend fun startLogin(password: String) = error("Not called")
            override suspend fun finishLogin(state: String, response: String, password: String) = error("Not called")
        }

        val repository = OpaqueRecoveryRepository(
            callable = fakeCallable,
            authenticator = fakeAuthenticator,
            opaqueClient = fakeOpaqueClient,
        )

        val envelope = repository.enroll(accountId, password, recoveryKey)

        assertTrue(reauthenticated)
        assertEquals(accountId, envelope.accountId)
        assertEquals("OPAQUE-3DH-HKDF-SHA256-AES-256-GCM", envelope.algorithm)
        assertEquals(listOf("opaqueRecoveryBeginRegistration", "opaqueRecoveryFinishRegistration"), calls.map { it.first })
        assertEquals("client-reg-req", calls[0].second["registrationRequest"])
        assertEquals("reg-record-string", calls[1].second["registrationRecord"])
    }

    @Test
    fun `unlock performs OPAQUE login exchange and recovers original ARK`() = runBlocking {
        val recordId = "rec_" + UUID.randomUUID().toString().replace("-", "")
        val envelope = OpaquePasswordRecoveryEnvelope.create(
            accountId = accountId,
            opaqueRecordId = recordId,
            exportKey = exportKey,
            recoveryKey = recoveryKey,
        )

        val calls = mutableListOf<String>()
        val fakeCallable = AccountRecoveryCallable { name, _ ->
            calls += name
            when (name) {
                "opaqueRecoveryBeginUnlock" -> mapOf("sessionId" to "sess-123", "loginResponse" to "server-login-resp")
                "opaqueRecoveryFinishUnlock" -> mapOf("envelope" to envelope.toMap())
                else -> error("Unexpected call: $name")
            }
        }

        val fakeOpaqueClient = object : OpaqueClientProtocol {
            override suspend fun startRegistration(password: String) = error("Not called")
            override suspend fun finishRegistration(state: String, response: String, password: String) = error("Not called")

            override suspend fun startLogin(password: String) =
                OpaqueClientProtocol.LoginStart("login-state-1", "start-login-req")

            override suspend fun finishLogin(state: String, response: String, password: String) =
                if (password == "test-password-456") {
                    OpaqueClientProtocol.LoginFinish("finish-login-req", exportKey)
                } else null
        }

        val repository = OpaqueRecoveryRepository(
            callable = fakeCallable,
            opaqueClient = fakeOpaqueClient,
        )

        val recoveredArk = repository.unlock(accountId, password)

        assertEquals(
            Base64.getEncoder().encodeToString(recoveryKey.encodedCopy()),
            Base64.getEncoder().encodeToString(recoveredArk.encodedCopy()),
        )
        assertEquals(listOf("opaqueRecoveryBeginUnlock", "opaqueRecoveryFinishUnlock"), calls)
    }

    @Test
    fun `wrong password fails unlock without unwrap`() {
        val fakeCallable = AccountRecoveryCallable { name, _ ->
            when (name) {
                "opaqueRecoveryBeginUnlock" -> mapOf("sessionId" to "sess-123", "loginResponse" to "server-login-resp")
                else -> error("Unexpected call: $name")
            }
        }

        val fakeOpaqueClient = object : OpaqueClientProtocol {
            override suspend fun startRegistration(password: String) = error("Not called")
            override suspend fun finishRegistration(state: String, response: String, password: String) = error("Not called")
            override suspend fun startLogin(password: String) =
                OpaqueClientProtocol.LoginStart("login-state-1", "start-login-req")
            override suspend fun finishLogin(state: String, response: String, password: String) = null
        }

        val repository = OpaqueRecoveryRepository(
            callable = fakeCallable,
            opaqueClient = fakeOpaqueClient,
        )

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                repository.unlock(accountId, "wrong-password")
            }
        }
    }

    @Test
    fun `pending password recovery uses its proof and clears export keys on completion failure`() = runBlocking<Unit> {
        for (failCompletion in listOf(false, true)) {
            var deliveredKey: ByteArray? = null
            val envelope = OpaquePasswordRecoveryEnvelope.create(
                accountId, "rec_pending_123456789", exportKey.copyOf(), recoveryKey,
            )
            val client = object : OpaqueClientProtocol {
                override suspend fun startRegistration(password: String) = error("Unused")
                override suspend fun finishRegistration(state: String, response: String, password: String) = error("Unused")
                override suspend fun startLogin(password: String) = OpaqueClientProtocol.LoginStart("state", "request")
                override suspend fun finishLogin(state: String, response: String, password: String): OpaqueClientProtocol.LoginFinish? {
                    if (response != "pending-response") return null
                    val key = exportKey.copyOf()
                    deliveredKey = key
                    return OpaqueClientProtocol.LoginFinish("pending-proof", key)
                }
            }
            val repository = OpaqueRecoveryRepository(opaqueClient = client,
                callable = AccountRecoveryCallable { name, data ->
                    when (name) {
                        "opaqueRecoveryBeginUnlock" -> mapOf("sessionId" to "session", "loginResponse" to "old-response", "pendingLoginResponse" to "pending-response")
                        "opaqueRecoveryFinishUnlock" -> {
                            assertEquals(true, data["usePending"])
                            assertEquals("pending-proof", data["finishLoginRequest"])
                            if (failCompletion) error("Disconnected")
                            mapOf("envelope" to envelope.toMap())
                        }
                        else -> error("Unexpected callable")
                    }
                })
            val result = runCatching { repository.unlock(accountId, "NewAccountPassword456!") }
            if (failCompletion) assertTrue(result.isFailure) else assertTrue(
                recoveryKey.encodedCopy().contentEquals(result.getOrThrow().encodedCopy())
            )
            assertTrue(checkNotNull(deliveredKey).all { it == 0.toByte() })
        }
    }

    @Test
    fun `password change rotates OPAQUE record and recovery envelope`() = runBlocking {
        val calls = mutableListOf<Pair<String, Map<String, Any?>>>()
        val fakeCallable = AccountRecoveryCallable { name, data ->
            calls += name to data
            when (name) {
                "opaqueRecoveryBeginRegistration" -> mapOf("registrationResponse" to "new-reg-resp")
                "opaqueRecoveryRotate" -> mapOf("success" to true, "opaqueRecordId" to data["opaqueRecordId"])
                else -> error("Unexpected call: $name")
            }
        }

        var reauthenticated = false
        val fakeAuthenticator = AccountRecoveryAuthenticator { _, _ -> reauthenticated = true }

        val newExportKey = ByteArray(32) { 9 }
        val fakeOpaqueClient = object : OpaqueClientProtocol {
            override suspend fun startRegistration(password: String) =
                OpaqueClientProtocol.RegistrationStart("new-state-1", "new-reg-req")

            override suspend fun finishRegistration(state: String, response: String, password: String) =
                OpaqueClientProtocol.RegistrationFinish("new-reg-record", newExportKey)

            override suspend fun startLogin(password: String) = error("Not called")
            override suspend fun finishLogin(state: String, response: String, password: String) = error("Not called")
        }

        val repository = OpaqueRecoveryRepository(
            callable = fakeCallable,
            authenticator = fakeAuthenticator,
            opaqueClient = fakeOpaqueClient,
        )

        val newEnvelope = repository.rotate(accountId, "old-password", "new-password", recoveryKey)

        assertTrue(reauthenticated)
        assertEquals(accountId, newEnvelope.accountId)
        assertEquals(listOf("opaqueRecoveryBeginRegistration", "opaqueRecoveryRotate"), calls.map { it.first })
        assertEquals("new-reg-req", calls[0].second["registrationRequest"])
        assertEquals("new-reg-record", calls[1].second["registrationRecord"])

        // Verify that the repository cleared the mutable exportKey buffer
        assertTrue(newExportKey.all { it == 0.toByte() })

        val recoveredArk = newEnvelope.open(accountId, newEnvelope.opaqueRecordId, ByteArray(32) { 9 })
        assertEquals(
            Base64.getEncoder().encodeToString(recoveryKey.encodedCopy()),
            Base64.getEncoder().encodeToString(recoveredArk.encodedCopy()),
        )
    }

    @Test
    fun `unlock clears the export key even if the recovery response is missing or malformed`() {
        val replies = listOf(null, emptyMap<String, Any?>(), mapOf("envelope" to emptyMap<String, Any?>()))
        replies.forEach { finishReply ->
            val key = ByteArray(32) { 7 }
            val opaque = object : OpaqueClientProtocol {
                override suspend fun startRegistration(password: String) = error("Not called")
                override suspend fun finishRegistration(state: String, response: String, password: String) = error("Not called")
                override suspend fun startLogin(password: String) =
                    OpaqueClientProtocol.LoginStart("login-state", "login-request")
                override suspend fun finishLogin(state: String, response: String, password: String) =
                    OpaqueClientProtocol.LoginFinish("finish-request", key)
            }
            val repository = OpaqueRecoveryRepository(
                callable = AccountRecoveryCallable { name, _ ->
                    when (name) {
                        "opaqueRecoveryBeginUnlock" -> mapOf("sessionId" to "test-session", "loginResponse" to "login-response")
                        "opaqueRecoveryFinishUnlock" -> finishReply
                        else -> throw AssertionError("Unexpected call: $name")
                    }
                },
                authenticator = AccountRecoveryAuthenticator { _, _ -> throw AssertionError("Unlock should not reauthenticate") },
                opaqueClient = opaque,
            )

            assertThrows(RuntimeException::class.java) { runBlocking { repository.unlock(accountId, password) } }
            assertTrue("OPAQUE export key must be cleared after a failed recovery response", key.all { it == 0.toByte() })
        }
    }
}
