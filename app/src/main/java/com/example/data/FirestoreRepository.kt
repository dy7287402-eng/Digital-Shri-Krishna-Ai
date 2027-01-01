package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun ensureUserProfile(
        preferredLanguage: String,
        themeMode: String,
        dailyGoalMinutes: Int
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val profile = UserProfile(
                    userId = user.uid,
                    displayName = user.displayName?.take(80).orEmpty().ifBlank { "Devotee" },
                    email = user.email?.take(120).orEmpty(),
                    photoUrl = user.photoUrl?.toString()?.take(500),
                    preferredLanguage = preferredLanguage,
                    themeMode = themeMode,
                    dailyGoalMinutes = dailyGoalMinutes.toLong(),
                    notificationsEnabled = false
                )
                docRef.set(profile.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateUserProfilePreferences(
        userId: String,
        displayName: String? = null,
        photoUrl: String? = null,
        preferredLanguage: String? = null,
        themeMode: String? = null,
        dailyGoalMinutes: Long? = null,
        notificationsEnabled: Boolean? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            displayName?.takeIf { it.isNotBlank() }?.let { updates["displayName"] = it.take(80) }
            photoUrl?.takeIf { it.isNotBlank() }?.let { updates["photoUrl"] = it.take(500) }
            preferredLanguage?.let { updates["preferredLanguage"] = if (it == "en") "en" else "hi" }
            themeMode?.let { updates["themeMode"] = if (it in listOf("day", "night", "system")) it else "night" }
            dailyGoalMinutes?.let { updates["dailyGoalMinutes"] = it.coerceIn(1L, 180L) }
            notificationsEnabled?.let { updates["notificationsEnabled"] = it }

            db.collection("users").document(userId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeBookmarks(userId: String): Flow<List<BookmarkedShloka>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BookmarkedShloka::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleBookmark(shloka: GitaShloka, currentlyBookmarked: Boolean): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docId = shloka.key
        val path = "users/$uid/bookmarks/$docId"
        return try {
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docId)
            if (currentlyBookmarked) {
                docRef.delete().await()
            } else {
                val item = BookmarkedShloka(
                    userId = uid,
                    chapterNumber = shloka.chapter.toLong(),
                    verseNumber = shloka.verse.toLong(),
                    sanskrit = shloka.sanskrit,
                    hindiMeaning = shloka.hindiMeaning,
                    note = ""
                )
                docRef.set(item.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlyBookmarked) OperationType.DELETE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeConversations(userId: String): Flow<List<ConversationTurn>> = flow {
        val path = "users/$userId/conversations"
        emitAll(
            db.collection("users").document(userId).collection("conversations")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ConversationTurn::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveConversationTurn(
        topicKey: String,
        mode: String,
        userMessage: String,
        krishnaReply: String,
        citedShloka: String
    ): Result<Unit> {
        var path = "users/unknown/conversations"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("conversations").document()
            path = docRef.path
            val turn = ConversationTurn(
                userId = uid,
                topicKey = topicKey,
                mode = mode,
                userMessage = userMessage,
                krishnaReply = krishnaReply,
                citedShloka = citedShloka
            )
            docRef.set(turn.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeJournalEntries(userId: String): Flow<List<JournalEntry>> = flow {
        val path = "users/$userId/journal"
        emitAll(
            db.collection("users").document(userId).collection("journal")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(JournalEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addJournalEntry(
        title: String,
        reflection: String,
        mood: String,
        promptType: String
    ): Result<Unit> {
        var path = "users/unknown/journal"
        return try {
            val uid = requireUserId()
            require(title.trim().isNotEmpty() && reflection.trim().isNotEmpty()) {
                "Title and reflection must not be empty"
            }
            val docRef = db.collection("users").document(uid).collection("journal").document()
            path = docRef.path
            val entry = JournalEntry(
                userId = uid,
                title = title.trim(),
                reflection = reflection.trim(),
                mood = mood,
                promptType = promptType
            )
            docRef.set(entry.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteJournalEntry(entryId: String): Result<Unit> {
        var path = "users/unknown/journal/$entryId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("journal").document(entryId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // Non-admin queries MUST include .whereEqualTo("active", true) to align with firestore.rules!
    fun observeManagedContent(isAdmin: Boolean): Flow<List<ManagedContent>> = flow {
        val path = "app_content"
        val query: Query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ManagedContent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser != null) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertManagedContent(
        existingId: String?,
        contentType: String,
        titleHi: String,
        titleEn: String,
        bodyHi: String,
        bodyEn: String,
        chapter: Long,
        verse: Long,
        active: Boolean
    ): Result<Unit> {
        var path = "app_content"
        return try {
            val uid = requireUserId()
            val docRef = if (existingId.isNullOrBlank()) {
                db.collection("app_content").document()
            } else {
                db.collection("app_content").document(existingId)
            }
            path = docRef.path
            if (existingId.isNullOrBlank()) {
                val content = ManagedContent(
                    contentType = contentType,
                    titleHi = titleHi.trim(),
                    titleEn = titleEn.trim(),
                    bodyHi = bodyHi.trim(),
                    bodyEn = bodyEn.trim(),
                    chapter = chapter,
                    verse = verse,
                    active = active,
                    updatedBy = uid
                )
                docRef.set(content.toCreateMap()).await()
            } else {
                docRef.update(
                    mapOf(
                        "contentType" to contentType,
                        "titleHi" to titleHi.trim().take(200),
                        "titleEn" to titleEn.trim().take(200),
                        "bodyHi" to bodyHi.trim().take(4000),
                        "bodyEn" to bodyEn.trim().take(4000),
                        "chapter" to chapter.coerceIn(0L, 18L),
                        "verse" to verse.coerceIn(0L, 78L),
                        "active" to active,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitUserReport(category: String, message: String): Result<Unit> {
        var path = "user_reports"
        return try {
            val uid = requireUserId()
            require(message.trim().length >= 5) { "Message must be at least 5 characters." }
            val docRef = db.collection("user_reports").document()
            path = docRef.path
            val report = UserReport(
                userId = uid,
                category = category,
                message = message.trim()
            )
            docRef.set(report.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeReports(userId: String, isAdmin: Boolean): Flow<List<UserReport>> = flow {
        val path = "user_reports"
        val query: Query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("userId", userId)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateReportStatus(reportId: String, status: String, adminNote: String): Result<Unit> {
        val path = "user_reports/$reportId"
        return try {
            requireUserId()
            db.collection("user_reports").document(reportId).update(
                mapOf(
                    "status" to status,
                    "adminNote" to adminNote.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun checkIsAdmin(userId: String, email: String?, emailVerified: Boolean): Boolean {
        if (emailVerified && email == "dy7287402@gmail.com") return true
        return try {
            val doc = db.collection("admins").document(userId).get().await()
            doc.exists()
        } catch (e: Exception) {
            Log.d("FirestoreRepo", "Admin doc check: ${e.message}")
            false
        }
    }

    suspend fun deleteAllUserData(userId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val userRef = db.collection("users").document(uid)
            listOf("bookmarks", "conversations", "journal", "reading_progress").forEach { sub ->
                val docs = userRef.collection(sub).get().await()
                docs.documents.forEach { it.reference.delete().await() }
            }
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId")
            Result.failure(e)
        }
    }
}
