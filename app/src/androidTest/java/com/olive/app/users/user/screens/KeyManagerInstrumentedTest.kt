// Tests Android key wrapping for encrypted user documents.
package com.olive.app.users.user.screens

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.olive.app.data.account.AndroidOpaqueClient
import com.olive.app.security.EncryptionUtils
import com.olive.app.security.KeyManager
import org.junit.Assert.assertArrayEquals
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.security.SecureRandom

/** Verifies the real Android Keystore provider, which host-side JVM tests cannot emulate. */
@RunWith(AndroidJUnit4::class)
class KeyManagerInstrumentedTest {
    // Checks the current oaep contract wraps and unwraps aes key step with the test's sample data.
    @Test
    fun currentOaepContractWrapsAndUnwrapsAesKey() {
        val original = EncryptionUtils.generateSymmetricKey()

        val wrapped = KeyManager.wrapKey(original, KeyManager.getOrCreatePublicKey())
        val restored = KeyManager.unwrapKey(wrapped, KeyManager.CURRENT_KEY_WRAP_VERSION)

        assertArrayEquals(original.encoded, restored.encoded)
    }

    @Test
    fun legacyRecordCanOpenKeyRewrappedWithCurrentProfile() {
        val original = EncryptionUtils.generateSymmetricKey()
        val wrapped = KeyManager.wrapKey(original, KeyManager.getOrCreatePublicKey())

        val restored = KeyManager.unwrapKey(wrapped, 1)

        assertArrayEquals(original.encoded, restored.encoded)
    }

    @Test
    fun incompatibleDeviceCopyFallsBackToAccountWrappedKey() {
        val original = EncryptionUtils.generateSymmetricKey()
        val accountWrapped = KeyManager.wrapKey(original, KeyManager.getOrCreatePublicKey())
        val invalidDeviceCopy = ByteArray(256).also(SecureRandom()::nextBytes).let {
            android.util.Base64.encodeToString(it, android.util.Base64.NO_WRAP)
        }

        val restored = KeyManager.unwrapFirstWithEnvelope(
            listOf(invalidDeviceCopy, accountWrapped),
            KeyManager.CURRENT_KEY_WRAP_VERSION,
        )

        assertEquals(accountWrapped, restored.wrappedKeyBase64)
        assertArrayEquals(original.encoded, restored.secretKey.encoded)
    }

    @Test
    fun bundledOpaqueWebViewBuildsFreshRequestsAndRejectsInvalidServerResponses() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val client = AndroidOpaqueClient(context)
        val password = "Synthetic fixture 'phrase' with unicode ñ"
        withTimeout(60_000) {
            val registration = client.startRegistration(password)
            val firstLogin = client.startLogin(password)
            val secondLogin = client.startLogin(password)
            assertTrue(registration.clientRegistrationState.isNotBlank())
            assertTrue(registration.registrationRequest.isNotBlank())
            assertTrue(firstLogin.clientLoginState.isNotBlank())
            assertNotEquals(firstLogin.startLoginRequest, secondLogin.startLoginRequest)
            assertNull(client.finishLogin(firstLogin.clientLoginState, "invalid-response", password))
        }
    }
}
