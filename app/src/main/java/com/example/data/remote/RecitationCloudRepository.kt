package com.example.data.remote

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class RecitationSessionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val surahNumber: Long = 1L,
    val lastAyahNumber: Long = 1L,
    val revealedAyahCount: Long = 0L,
    val lastRuleFlagged: String? = null,
    val lastFaultyWord: String? = null,
    val errorCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class RecitationCloudRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeSessions(): Flow<List<RecitationSessionRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/sessions"
        emitAll(
            db.collection("users").document(uid).collection("sessions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RecitationSessionRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createSession(
        sessionId: String,
        surahNumber: Int,
        lastAyahNumber: Int,
        revealedAyahCount: Int,
        errorCount: Int,
        lastRuleFlagged: String? = null,
        lastFaultyWord: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank() && sessionId.length <= 128) { "Invalid session ID" }
            val safeSurah = surahNumber.coerceIn(1, 114).toLong()
            val safeAyah = lastAyahNumber.coerceIn(1, 286).toLong()
            val safeRevealed = revealedAyahCount.coerceIn(0, 6236).toLong()
            val safeErrors = errorCount.coerceIn(0, 1000).toLong()

            val docRef = db.collection("users").document(uid).collection("sessions").document(sessionId)
            docPath = docRef.path

            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "surahNumber" to safeSurah,
                "lastAyahNumber" to safeAyah,
                "revealedAyahCount" to safeRevealed,
                "errorCount" to safeErrors,
                "lastRuleFlagged" to lastRuleFlagged?.take(120)?.takeIf { it.isNotBlank() },
                "lastFaultyWord" to lastFaultyWord?.take(120)?.takeIf { it.isNotBlank() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSession(
        sessionId: String,
        surahNumber: Int,
        lastAyahNumber: Int,
        revealedAyahCount: Int,
        errorCount: Int,
        lastRuleFlagged: String? = null,
        lastFaultyWord: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank() && sessionId.length <= 128) { "Invalid session ID" }
            val safeSurah = surahNumber.coerceIn(1, 114).toLong()
            val safeAyah = lastAyahNumber.coerceIn(1, 286).toLong()
            val safeRevealed = revealedAyahCount.coerceIn(0, 6236).toLong()
            val safeErrors = errorCount.coerceIn(0, 1000).toLong()

            val docRef = db.collection("users").document(uid).collection("sessions").document(sessionId)
            docPath = docRef.path

            val payload = mutableMapOf<String, Any?>(
                "surahNumber" to safeSurah,
                "lastAyahNumber" to safeAyah,
                "revealedAyahCount" to safeRevealed,
                "errorCount" to safeErrors,
                "lastRuleFlagged" to lastRuleFlagged?.take(120)?.takeIf { it.isNotBlank() },
                "lastFaultyWord" to lastFaultyWord?.take(120)?.takeIf { it.isNotBlank() },
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSession(sessionId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("sessions").document(sessionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
