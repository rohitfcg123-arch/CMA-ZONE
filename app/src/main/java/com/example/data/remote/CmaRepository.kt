package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.BundledDataLoader
import com.example.data.master.ChapterMaster
import com.example.data.model.AnswerKeyDocument
import com.example.data.model.AttemptQuestionReview
import com.example.data.model.ExamTargetRecord
import com.example.data.model.FirestoreQuestionRecord
import com.example.data.model.IcmaiExamRecord
import com.example.data.model.NotificationPreferences
import com.example.data.model.PracticeAttempt
import com.example.data.model.PracticeQuestion
import com.example.data.model.QuestionBookmark
import com.example.data.model.QuestionDraftItem
import com.example.data.model.RevisionTaskRecord
import com.example.data.model.UserProfile
import com.example.data.model.WrongQuestionRecord
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

class CmaRepository(
    private val db: FirebaseFirestore,
    private val bundledLoader: BundledDataLoader,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        bundledLoader = BundledDataLoader(context.applicationContext)
    )

    private val adminEmails = setOf(
        "rohit.fcg123@gmail.com",
        "rohvex1@gmail.com"
    )

    fun isAdminUser(email: String?): Boolean =
        email?.trim()?.lowercase() in adminEmails

    val bundledQuestions: List<PracticeQuestion> by lazy {
        bundledLoader.loadBundledQuestions()
    }

    val answerKeys: List<AnswerKeyDocument> by lazy {
        bundledLoader.loadAnswerKeys()
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun safeDocId(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return bytes.take(16).joinToString("") { "%02x".format(it) }
    }

    suspend fun syncUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            val email = (user.email ?: "").take(200)
            val displayName = (user.displayName ?: email.substringBefore("@").ifBlank { "CMA Student" }).take(120)
            val photoUrl = user.photoUrl?.toString()?.take(500)

            if (snapshot.exists()) {
                val updates = buildMap<String, Any> {
                    put("email", email)
                    put("displayName", displayName)
                    if (!photoUrl.isNullOrBlank()) put("photoUrl", photoUrl)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("email", email)
                    put("displayName", displayName)
                    if (!photoUrl.isNullOrBlank()) put("photoUrl", photoUrl)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID required" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveExamAttemptSelection(
        userId: String,
        examLevel: String,
        examSession: String,
        examYear: Int,
        selectedGroup: String,
        selectedGroupKey: String,
        selectedExamTitle: String,
        selectedExamDateIso: String,
        selectedGroupKeys: List<String> = listOf(selectedGroupKey),
        onboardingCompleted: Boolean = true
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val currentUser = auth.currentUser
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val cleanLevel = examLevel.takeIf {
                it in setOf("CMA Foundation", "CMA Intermediate", "CMA Final")
            } ?: "CMA Final"
            val cleanSession = if (examSession.equals("June", ignoreCase = true)) "June" else "December"
            val cleanYear = examYear.coerceIn(2024, 2035)
            val cleanGroupKeys = ChapterMaster.sanitizeGroupKeysForCourse(cleanLevel, selectedGroupKeys)
            val cleanGroupKey = cleanGroupKeys.first()
            val cleanGroup = selectedGroup.trim().take(60)
                .ifBlank { ChapterMaster.formatSelectedGroupsLabel(cleanLevel, cleanGroupKeys) }
            val cleanTitle = selectedExamTitle.trim().take(120).ifBlank { "CMA Final – Dec 2026" }
            val cleanDateIso = selectedExamDateIso.trim().take(20)

            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "examLevel" to cleanLevel,
                        "examSession" to cleanSession,
                        "examYear" to cleanYear,
                        "selectedGroup" to cleanGroup,
                        "selectedGroupKey" to cleanGroupKey,
                        "selectedGroupKeys" to cleanGroupKeys,
                        "selectedExamTitle" to cleanTitle,
                        "selectedExamDateIso" to cleanDateIso,
                        "onboardingCompleted" to onboardingCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val email = (currentUser?.email ?: "").take(200)
                val displayName = (currentUser?.displayName ?: email.substringBefore("@").ifBlank { "CMA Student" }).take(120)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to email,
                        "displayName" to displayName,
                        "examLevel" to cleanLevel,
                        "examSession" to cleanSession,
                        "examYear" to cleanYear,
                        "selectedGroup" to cleanGroup,
                        "selectedGroupKey" to cleanGroupKey,
                        "selectedGroupKeys" to cleanGroupKeys,
                        "selectedExamTitle" to cleanTitle,
                        "selectedExamDateIso" to cleanDateIso,
                        "onboardingCompleted" to onboardingCompleted,
                        "createdAt" to FieldValue.serverTimestamp(),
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

    suspend fun saveNotificationPreferences(
        userId: String,
        prefs: NotificationPreferences
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val currentUser = auth.currentUser
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val prefsMap = mapOf(
                "examCountdownReminders" to prefs.examCountdownReminders,
                "bookmarkedQuestionRevision" to prefs.bookmarkedQuestionRevision,
                "wrongAnswerRevision" to prefs.wrongAnswerRevision,
                "weakSubjectChapterAlerts" to prefs.weakSubjectChapterAlerts,
                "dailyStudyReminders" to prefs.dailyStudyReminders
            )
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "notificationPrefs" to prefsMap,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val email = (currentUser?.email ?: "").take(200)
                val displayName = (currentUser?.displayName ?: email.substringBefore("@").ifBlank { "CMA Student" }).take(120)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to email,
                        "displayName" to displayName,
                        "notificationPrefs" to prefsMap,
                        "createdAt" to FieldValue.serverTimestamp(),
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

    fun observeBookmarks(userId: String): Flow<List<QuestionBookmark>> = flow {
        require(userId.isNotBlank()) { "User ID required" }
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuestionBookmark::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleBookmark(
        userId: String,
        question: PracticeQuestion,
        currentlyBookmarked: Boolean
    ): Result<Unit> {
        val key = question.uniqueKey().take(300)
        val docId = safeDocId(key)
        val path = "users/$userId/bookmarks/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docId)
            if (currentlyBookmarked) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "questionKey" to key,
                    "subject" to question.subject.take(150),
                    "chapter" to question.chapter.take(200),
                    "questionNo" to question.questionNo.take(40),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeWrongQuestions(userId: String): Flow<List<WrongQuestionRecord>> = flow {
        require(userId.isNotBlank()) { "User ID required" }
        val path = "users/$userId/wrongQuestions"
        emitAll(
            db.collection("users").document(userId).collection("wrongQuestions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WrongQuestionRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordWrongQuestions(
        userId: String,
        wrongQuestions: List<PracticeQuestion>
    ): Result<Unit> {
        if (wrongQuestions.isEmpty()) return Result.success(Unit)
        val path = "users/$userId/wrongQuestions"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val col = db.collection("users").document(uid).collection("wrongQuestions")
            for (q in wrongQuestions) {
                val key = q.uniqueKey().take(300)
                val docId = safeDocId(key)
                val docRef = col.document(docId)
                val snap = docRef.get().await()
                if (snap.exists()) {
                    docRef.update(
                        mapOf(
                            "questionKey" to key,
                            "subject" to q.subject.take(150),
                            "chapter" to q.chapter.take(200),
                            "questionNo" to q.questionNo.take(40),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "questionKey" to key,
                            "subject" to q.subject.take(150),
                            "chapter" to q.chapter.take(200),
                            "questionNo" to q.questionNo.take(40),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWrongQuestion(userId: String, wrongId: String): Result<Unit> {
        val path = "users/$userId/wrongQuestions/$wrongId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(wrongId.isNotBlank()) { "Wrong record ID is required." }
            db.collection("users").document(uid).collection("wrongQuestions").document(wrongId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeAttempts(userId: String): Flow<List<PracticeAttempt>> = flow {
        require(userId.isNotBlank()) { "User ID required" }
        val path = "users/$userId/attempts"
        emitAll(
            db.collection("users").document(userId).collection("attempts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PracticeAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveAttempt(
        userId: String,
        mode: String,
        subject: String,
        chapter: String,
        source: String,
        attemptName: String?,
        totalQuestions: Int,
        answeredCount: Int,
        correctCount: Int,
        percentage: Int,
        reason: String,
        examDateIso: String? = null,
        examSession: String? = null,
        paperCode: String? = null,
        testType: String? = null,
        marksObtained: Int? = null,
        maxMarks: Int? = null,
        timeTakenSeconds: Int? = null,
        resultStatus: String? = null,
        reviewItems: List<AttemptQuestionReview> = emptyList()
    ): Result<Unit> {
        val path = "users/$userId/attempts"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val safeTestType = testType?.takeIf {
                it in setOf("MCQ", "Mock", "MTP", "PYQ", "Subjective")
            }
            val reviewPayload = reviewItems.take(100).map { item ->
                mapOf(
                    "questionNo" to item.questionNo.take(40),
                    "questionText" to item.questionText.take(600),
                    "selectedOptionIndex" to item.selectedOptionIndex,
                    "selectedOptionText" to item.selectedOptionText.take(300),
                    "correctOptionIndex" to item.correctOptionIndex,
                    "correctOptionText" to item.correctOptionText.take(300),
                    "correct" to item.correct,
                    "marks" to item.marks,
                    "explanation" to item.explanation.take(600)
                )
            }
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("mode", mode)
                put("subject", subject.take(150).ifBlank { "General" })
                put("chapter", chapter.take(200).ifBlank { "All Chapters" })
                put("source", source.take(40).ifBlank { "bank" })
                if (!attemptName.isNullOrBlank()) put("attemptName", attemptName.take(80))
                put("totalQuestions", totalQuestions.coerceIn(0, 500))
                put("answeredCount", answeredCount.coerceIn(0, 500))
                put("correctCount", correctCount.coerceIn(0, 500))
                put("percentage", percentage.coerceIn(0, 100))
                put("reason", reason.take(40).ifBlank { "manual" })
                if (!examDateIso.isNullOrBlank()) put("examDateIso", examDateIso.take(20))
                if (!examSession.isNullOrBlank()) put("examSession", examSession.take(80))
                if (!paperCode.isNullOrBlank()) put("paperCode", paperCode.take(30))
                if (safeTestType != null) put("testType", safeTestType)
                if (marksObtained != null) put("marksObtained", marksObtained.coerceIn(0, 1000))
                if (maxMarks != null) put("maxMarks", maxMarks.coerceIn(0, 1000))
                if (timeTakenSeconds != null) put("timeTakenSeconds", timeTakenSeconds.coerceIn(0, 86400))
                if (!resultStatus.isNullOrBlank()) put("resultStatus", resultStatus.take(80))
                if (reviewPayload.isNotEmpty()) put("reviewItems", reviewPayload)
                put("createdAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).collection("attempts").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeIcmaiExamRecords(userId: String): Flow<List<IcmaiExamRecord>> = flow {
        require(userId.isNotBlank()) { "User ID required" }
        val path = "users/$userId/icmaiExamRecords"
        emitAll(
            db.collection("users").document(userId).collection("icmaiExamRecords")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        IcmaiExamRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<IcmaiExamRecord> { it.examYear }
                            .thenByDescending { if (it.examSession == "December") 2 else 1 }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveIcmaiExamRecord(
        userId: String,
        recordId: String?,
        examLevel: String,
        examSession: String,
        examYear: Int,
        groupName: String,
        paperCode: String,
        subject: String,
        marksObtained: Int,
        maxMarks: Int,
        resultStatus: String,
        examDateIso: String,
        remarks: String
    ): Result<Unit> {
        val colPath = "users/$userId/icmaiExamRecords"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val cleanLevel = examLevel.takeIf {
                it in setOf("CMA Foundation", "CMA Intermediate", "CMA Final")
            } ?: "CMA Final"
            val cleanSession = if (examSession.equals("June", ignoreCase = true)) "June" else "December"
            val cleanYear = examYear.coerceIn(2015, 2035)
            val cleanMax = maxMarks.coerceIn(1, 800)
            val cleanObtained = marksObtained.coerceIn(0, cleanMax)
            val cleanStatus = resultStatus.takeIf {
                it in setOf("Passed", "Exemption", "Appeared", "Failed")
            } ?: "Appeared"
            val cleanGroup = groupName.trim().take(60).ifBlank { "General" }
            val cleanPaperCode = paperCode.trim().take(30)
            val cleanSubject = subject.trim().take(150).ifBlank { "CMA Paper" }
            val cleanDateIso = examDateIso.trim().take(20)
            val cleanRemarks = remarks.trim().take(500)

            val col = db.collection("users").document(uid).collection("icmaiExamRecords")
            if (!recordId.isNullOrBlank()) {
                col.document(recordId).update(
                    mapOf(
                        "examLevel" to cleanLevel,
                        "examSession" to cleanSession,
                        "examYear" to cleanYear,
                        "groupName" to cleanGroup,
                        "paperCode" to cleanPaperCode,
                        "subject" to cleanSubject,
                        "marksObtained" to cleanObtained,
                        "maxMarks" to cleanMax,
                        "resultStatus" to cleanStatus,
                        "examDateIso" to cleanDateIso,
                        "remarks" to cleanRemarks,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                col.document().set(
                    mapOf(
                        "userId" to uid,
                        "examLevel" to cleanLevel,
                        "examSession" to cleanSession,
                        "examYear" to cleanYear,
                        "groupName" to cleanGroup,
                        "paperCode" to cleanPaperCode,
                        "subject" to cleanSubject,
                        "marksObtained" to cleanObtained,
                        "maxMarks" to cleanMax,
                        "resultStatus" to cleanStatus,
                        "examDateIso" to cleanDateIso,
                        "remarks" to cleanRemarks,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, colPath)
            Result.failure(e)
        }
    }

    suspend fun deleteIcmaiExamRecord(userId: String, recordId: String): Result<Unit> {
        val path = "users/$userId/icmaiExamRecords/$recordId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(recordId.isNotBlank()) { "Record ID is required." }
            db.collection("users").document(uid).collection("icmaiExamRecords").document(recordId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeExamTarget(userId: String): Flow<ExamTargetRecord?> = flow {
        require(userId.isNotBlank()) { "User ID required" }
        val path = "users/$userId/examTargets/current"
        emitAll(
            db.collection("users").document(userId).collection("examTargets").document("current")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        ExamTargetRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveExamTarget(
        userId: String,
        examTitle: String,
        examDateIso: String,
        targetAttempt: String,
        targetTotalMarks: Int,
        group3TargetMarks: Int,
        group4TargetMarks: Int,
        focusAreas: String,
        dailyStudyHours: Int
    ): Result<Unit> {
        val path = "users/$userId/examTargets/current"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid).collection("examTargets").document("current")
            val snap = docRef.get().await()
            val cleanTitle = examTitle.trim().take(120).ifBlank { "CMA Final – Dec 2026" }
            val cleanDate = examDateIso.trim().take(20)
            val cleanAttempt = targetAttempt.trim().take(60).ifBlank { "Group 3 & 4" }
            val cleanTotal = targetTotalMarks.coerceIn(0, 800)
            val cleanG3 = group3TargetMarks.coerceIn(0, 400)
            val cleanG4 = group4TargetMarks.coerceIn(0, 400)
            val cleanFocus = focusAreas.trim().take(1000)
            val cleanHours = dailyStudyHours.coerceIn(1, 24)

            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "examTitle" to cleanTitle,
                        "examDateIso" to cleanDate,
                        "targetAttempt" to cleanAttempt,
                        "targetTotalMarks" to cleanTotal,
                        "group3TargetMarks" to cleanG3,
                        "group4TargetMarks" to cleanG4,
                        "focusAreas" to cleanFocus,
                        "dailyStudyHours" to cleanHours,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "examTitle" to cleanTitle,
                        "examDateIso" to cleanDate,
                        "targetAttempt" to cleanAttempt,
                        "targetTotalMarks" to cleanTotal,
                        "group3TargetMarks" to cleanG3,
                        "group4TargetMarks" to cleanG4,
                        "focusAreas" to cleanFocus,
                        "dailyStudyHours" to cleanHours,
                        "createdAt" to FieldValue.serverTimestamp(),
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

    fun observeRevisionTasks(userId: String): Flow<List<RevisionTaskRecord>> = flow {
        require(userId.isNotBlank()) { "User ID required" }
        val path = "users/$userId/revisionTasks"
        emitAll(
            db.collection("users").document(userId).collection("revisionTasks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RevisionTaskRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createRevisionTask(
        userId: String,
        title: String,
        subject: String
    ): Result<Unit> {
        val path = "users/$userId/revisionTasks"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val cleanTitle = title.trim().take(250)
            require(cleanTitle.isNotEmpty()) { "Task title is required." }
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "subject" to subject.trim().take(150),
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("revisionTasks").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRevisionTask(
        userId: String,
        taskId: String,
        title: String,
        subject: String,
        completed: Boolean
    ): Result<Unit> {
        val path = "users/$userId/revisionTasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(taskId.isNotBlank()) { "Task ID is required." }
            val cleanTitle = title.trim().take(250)
            require(cleanTitle.isNotEmpty()) { "Task title is required." }
            db.collection("users").document(uid).collection("revisionTasks").document(taskId)
                .update(
                    mapOf(
                        "title" to cleanTitle,
                        "subject" to subject.trim().take(150),
                        "completed" to completed,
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

    suspend fun toggleRevisionTask(
        userId: String,
        taskId: String,
        completed: Boolean
    ): Result<Unit> {
        val path = "users/$userId/revisionTasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(taskId.isNotBlank()) { "Task ID is required." }
            db.collection("users").document(uid).collection("revisionTasks").document(taskId)
                .update(
                    mapOf(
                        "completed" to completed,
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

    suspend fun deleteRevisionTask(userId: String, taskId: String): Result<Unit> {
        val path = "users/$userId/revisionTasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(taskId.isNotBlank()) { "Task ID is required." }
            db.collection("users").document(uid).collection("revisionTasks").document(taskId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observePublishedQuestions(userId: String): Flow<List<PracticeQuestion>> = flow {
        require(userId.isNotBlank()) { "User ID required" }
        val path = "questions"
        emitAll(
            db.collection("questions")
                .whereEqualTo("status", "published")
                .snapshots()
                .map { snapshot ->
                    val cloud = snapshot.toObjects(
                        FirestoreQuestionRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toDomain() }
                    ChapterMaster.deduplicatePublishedQuestions(cloud + bundledQuestions)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAdminQuestions(userId: String): Flow<List<PracticeQuestion>> = flow {
        require(userId.isNotBlank()) { "User ID required" }
        val path = "questions"
        emitAll(
            db.collection("questions")
                .snapshots()
                .map { snapshot ->
                    val cloud = snapshot.toObjects(
                        FirestoreQuestionRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toDomain() }
                    (cloud + bundledQuestions).distinctBy { it.uniqueKey() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun publishQuestions(
        userId: String,
        items: List<QuestionDraftItem>,
        status: String = "published"
    ): Result<Int> {
        val path = "questions"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            var saved = 0
            for (item in items) {
                val identity = listOf(
                    item.course, item.groupName, item.subject,
                    ChapterMaster.normalizeChapterName(item.chapter),
                    item.sourceCategory.uppercase(), item.paperCode.orEmpty(),
                    item.attempt.orEmpty(), item.questionType,
                    item.questionNo, item.question.trim().lowercase()
                ).joinToString("|||") { it.trim().lowercase() }
                val docId = safeDocId(identity)
                val docRef = db.collection("questions").document(docId)
                val payload = buildMap<String, Any> {
                    put("questionNo", item.questionNo.take(40))
                    put("course", item.course.take(60))
                    put("groupName", item.groupName.take(60))
                    put("subject", item.subject.take(150))
                    put("chapter", item.chapter.take(200))
                    put("source", item.source.take(40))
                    if (!item.attempt.isNullOrBlank()) put("attempt", item.attempt.take(80))
                    put("marks", item.marks.coerceIn(0, 100))
                    put("question", item.question.take(20000))
                    if (!item.questionHtml.isNullOrBlank()) put("questionHtml", item.questionHtml.take(25000))
                    put("options", item.options.take(6))
                    put("correctAnswer", item.correctAnswer.coerceIn(-1, 5))
                    if (!item.explanation.isNullOrBlank()) put("explanation", item.explanation.take(10000))
                    if (!item.modelAnswer.isNullOrBlank()) put("modelAnswer", item.modelAnswer.take(20000))
                    put("questionType", item.questionType)
                    put("sourceCategory", item.sourceCategory)
                    if (!item.examSession.isNullOrBlank()) put("examSession", item.examSession)
                    if (item.examYear != null) put("examYear", item.examYear)
                    if (!item.paperCode.isNullOrBlank()) put("paperCode", item.paperCode)
                    put("surfaces", item.surfaces.ifEmpty { listOf(if (item.questionType == "mcq") "mcq-bank" else "subjective-model", "full-exam") }.take(8))
                    put("status", status)
                    put("createdBy", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                val created = db.runTransaction { transaction ->
                    val existing = transaction.get(docRef)
                    if (!existing.exists()) transaction.set(docRef, payload)
                    !existing.exists()
                }.await()
                if (created) saved++
            }
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateQuestion(
        userId: String,
        questionId: String,
        questionNo: String,
        marks: Int,
        subject: String,
        chapter: String,
        content: String,
        status: String
    ): Result<Unit> {
        val path = "questions/$questionId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(questionId.isNotBlank()) { "Question ID is required." }
            val (course, groupName) = ChapterMaster.groupAndCourseForSubject(subject)
            val updates = mapOf(
                "questionNo" to questionNo.trim().take(40).ifBlank { "Q" },
                "course" to course,
                "groupName" to groupName,
                "marks" to marks.coerceIn(0, 100),
                "subject" to subject.take(150),
                "chapter" to chapter.take(200),
                "question" to QuestionJsonValidator.stripHtml(content).take(20000).ifBlank { content.take(20000) },
                "questionHtml" to content.take(25000),
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("questions").document(questionId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuestion(questionId: String): Result<Unit> {
        val path = "questions/$questionId"
        return try {
            requireUserId()
            require(questionId.isNotBlank()) { "Question ID is required." }
            db.collection("questions").document(questionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun FirestoreQuestionRecord.toDomain(): PracticeQuestion = PracticeQuestion(
        id = id,
        questionNo = questionNo,
        course = course,
        groupName = groupName,
        subject = subject,
        chapter = chapter,
        attempt = attempt,
        marks = marks.toInt(),
        questionText = question,
        questionHtml = questionHtml,
        options = options,
        correctAnswerIndex = correctAnswer.toInt(),
        explanation = explanation,
        modelAnswer = modelAnswer,
        answerFileUrl = answerFileUrl,
        answerFileName = answerFileName,
        answerFileType = answerFileType,
        source = source,
        questionType = questionType,
        surfaces = surfaces,
        sourceCategory = when {
            sourceCategory.equals("PYQ", ignoreCase = true) &&
                (source.contains("mtp", ignoreCase = true) || source.contains("mock test", ignoreCase = true)) -> "MTP"
            sourceCategory.equals("PYQ", ignoreCase = true) &&
                source.contains("model", ignoreCase = true) -> "MODEL"
            else -> sourceCategory
        },
        examSession = examSession,
        examYear = examYear,
        paperCode = paperCode,
        status = status,
        isBundled = false
    )
}
