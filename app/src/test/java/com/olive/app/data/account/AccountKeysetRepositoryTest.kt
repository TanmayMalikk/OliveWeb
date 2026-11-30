package com.olive.app.data.account

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.WriteBatch
import com.olive.app.security.AccountKeysetEnvelope
import com.olive.app.security.AccountKeysetException
import com.olive.app.security.AccountRecoveryKey
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.ArgumentMatchers.anyMap
import org.mockito.ArgumentMatchers.eq
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

/** Tests [AccountKeysetRepository] persistence behavior against Firestore write batches. */
class AccountKeysetRepositoryTest {

    /** Verifies keyset publishing merges into accountKeysets so server-managed fields survive. */
    @Test
    fun publishMergesAccountKeysetEnvelopeToPreservePasswordRecovery() = runBlocking {
        val uid = "user-keyset-publish"
        val recoveryKey = AccountRecoveryKey.generate()
        val envelope = AccountKeysetEnvelope.create(uid, recoveryKey)

        val auth = mock(FirebaseAuth::class.java)
        val user = mock(FirebaseUser::class.java)
        `when`(user.uid).thenReturn(uid)
        `when`(auth.currentUser).thenReturn(user)

        val firestore = mock(FirebaseFirestore::class.java)
        val keysetsCollection = mock(CollectionReference::class.java)
        val directoryCollection = mock(CollectionReference::class.java)
        val keysetDoc = mock(DocumentReference::class.java)
        val directoryDoc = mock(DocumentReference::class.java)
        val batch = mock(WriteBatch::class.java)

        `when`(firestore.collection("accountKeysets")).thenReturn(keysetsCollection)
        `when`(firestore.collection("accountKeyDirectories")).thenReturn(directoryCollection)
        `when`(keysetsCollection.document(uid)).thenReturn(keysetDoc)
        `when`(directoryCollection.document(uid)).thenReturn(directoryDoc)
        `when`(firestore.batch()).thenReturn(batch)
        `when`(batch.commit()).thenReturn(Tasks.forResult(null))

        val repository = AccountKeysetRepository(firestore = firestore, auth = auth)
        repository.publish(envelope)

        verify(batch).set(eq(keysetDoc), anyMap<String, Any>(), eq(SetOptions.merge()))
        verify(batch).commit()
        Unit
    }

    @Test
    fun recoveryReadsOnlyTheAuthenticatedAccountsCurrentServerEnvelope() {
        val uid = "user-keyset-recovery"
        val envelope = AccountKeysetEnvelope.create(uid, AccountRecoveryKey.generate())
        val document = mock(DocumentReference::class.java)
        val snapshot = mock(DocumentSnapshot::class.java)
        val collection = mock(CollectionReference::class.java)
        val firestore = mock(FirebaseFirestore::class.java)
        val auth = mock(FirebaseAuth::class.java)
        val user = mock(FirebaseUser::class.java)
        `when`(user.uid).thenReturn(uid)
        `when`(auth.currentUser).thenReturn(user)
        `when`(firestore.collection("accountKeysets")).thenReturn(collection)
        `when`(collection.document(uid)).thenReturn(document)
        `when`(document.get(Source.SERVER)).thenReturn(Tasks.forResult(snapshot))
        val repository = AccountKeysetRepository(firestore = firestore, auth = auth)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.fetch("different-account") }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.isPasswordRecoveryEnrolled("different-account") }
        }

        runBlocking {
            `when`(snapshot.exists()).thenReturn(false)
            assertNull(repository.fetch(uid))
            assertFalse(repository.isPasswordRecoveryEnrolled(uid))

            `when`(snapshot.exists()).thenReturn(true)
            `when`(snapshot.data).thenReturn(null)
            assertFalse(repository.isPasswordRecoveryEnrolled(uid))
        }
        assertThrows(AccountKeysetException::class.java) {
            runBlocking { repository.fetch(uid) }
        }

        val json = envelope.toJson()
        val payload = json.keys().asSequence().associateWith { json.get(it) }
        runBlocking {
            `when`(snapshot.data).thenReturn(payload + ("updatedAt" to Any()))
            assertEquals(envelope, repository.fetch(uid))
            assertFalse(repository.isPasswordRecoveryEnrolled(uid))
            `when`(snapshot.data).thenReturn(payload + ("passwordRecovery" to mapOf("version" to 1)))
            assertTrue(repository.isPasswordRecoveryEnrolled(uid))
        }
        verify(collection, times(7)).document(uid)
        verify(document, times(7)).get(Source.SERVER)
    }
}
