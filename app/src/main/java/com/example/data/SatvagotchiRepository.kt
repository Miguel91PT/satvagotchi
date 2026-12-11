package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class SatvagotchiRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        createConfiguredFirestore(context.applicationContext)
    )

    companion object {
        private const val TAG = "SatvagotchiRepo"

        fun createConfiguredFirestore(appContext: Context): FirebaseFirestore {
            val databaseId = appContext.getString(R.string.firestore_database_id)
            val instance = FirebaseFirestore.getInstance(databaseId)
            try {
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
                instance.firestoreSettings = settings
            } catch (e: IllegalStateException) {
                // Already configured on an earlier call in this process; offline cache remains active.
                Log.d(TAG, "Firestore settings already initialized: ${e.message}")
            }
            return instance
        }
    }

    private fun requireUserId(expectedUid: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUid) { "Signed-in user changed; refusing cross-user operation." }
        return uid
    }

    /**
     * Real-time profile stream backed by Firestore offline persistent cache.
     * Emits null if the user document has not been created yet.
     */
    fun observeProfile(userId: String): Flow<CompanionProfile?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            CompanionProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Real-time Past Lives / Samskara journal ordered newest-first.
     */
    fun observePastLives(userId: String): Flow<List<PastLifeRecord>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/pastLives"
        emitAll(
            db.collection("users").document(uid).collection("pastLives")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PastLifeRecord::class.java,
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

    /**
     * Creates the initial CompanionProfile document.
     * Uses non-blocking offline-first Firestore cache write so users can complete onboarding even offline.
     */
    fun createInitialProfile(userId: String, profile: CompanionProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val payload = profile.toCreateMap(uid)
            db.collection("users").document(uid)
                .set(payload)
                .addOnFailureListener { e ->
                    handleFirestoreError(e, OperationType.CREATE, path)
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    /**
     * Partial update for onboarding & settings fields (offline-first cached write).
     */
    fun updateSettings(userId: String, profile: CompanionProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid)
                .update(profile.toSettingsUpdateMap())
                .addOnFailureListener { e ->
                    handleFirestoreError(e, OperationType.UPDATE, path)
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Partial update for daily practices, vitality, radius, and rollover state (offline-first cached write).
     */
    fun updatePracticeState(userId: String, profile: CompanionProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid)
                .update(profile.toPracticeUpdateMap())
                .addOnFailureListener { e ->
                    handleFirestoreError(e, OperationType.UPDATE, path)
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically archives the completed incarnation to /users/{uid}/pastLives/{lifeId}
     * and resets the user's active CompanionProfile for the next life / Sadvipra cycle.
     */
    fun archiveLifeAndReset(
        userId: String,
        nextProfile: CompanionProfile,
        archivedLife: PastLifeRecord
    ): Result<Unit> {
        val path = "users/$userId/pastLives"
        return try {
            val uid = requireUserId(userId)
            val userRef = db.collection("users").document(uid)
            val lifeRef = userRef.collection("pastLives").document()
            val batch = db.batch()
            batch.set(lifeRef, archivedLife.toCreateMap(uid))
            batch.update(userRef, nextProfile.toPracticeUpdateMap())
            batch.commit().addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.WRITE, path)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
