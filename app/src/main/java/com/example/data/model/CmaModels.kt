package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.serialization.Serializable

@Keep
@IgnoreExtraProperties
data class NotificationPreferences(
    val examCountdownReminders: Boolean = true,
    val bookmarkedQuestionRevision: Boolean = true,
    val wrongAnswerRevision: Boolean = true,
    val weakSubjectChapterAlerts: Boolean = true,
    val dailyStudyReminders: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val examLevel: String? = null,
    val examSession: String? = null,
    val examYear: Long? = null,
    val selectedGroup: String? = null,
    val selectedGroupKey: String? = null,
    val selectedGroupKeys: List<String>? = null,
    val selectedExamTitle: String? = null,
    val selectedExamDateIso: String? = null,
    val onboardingCompleted: Boolean? = null,
    val notificationPrefs: NotificationPreferences? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestionBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionKey: String = "",
    val subject: String = "",
    val chapter: String = "",
    val questionNo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WrongQuestionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionKey: String = "",
    val subject: String = "",
    val chapter: String = "",
    val questionNo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttemptQuestionReview(
    val questionNo: String = "",
    val questionText: String = "",
    val selectedOptionIndex: Long = -1L,
    val selectedOptionText: String = "",
    val correctOptionIndex: Long = -1L,
    val correctOptionText: String = "",
    val correct: Boolean = false,
    val marks: Long = 0L,
    val explanation: String = ""
)

@Keep
@IgnoreExtraProperties
data class PracticeAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mode: String = "mcq",
    val subject: String = "",
    val chapter: String = "",
    val source: String = "bank",
    val attemptName: String? = null,
    val totalQuestions: Long = 0L,
    val answeredCount: Long = 0L,
    val correctCount: Long = 0L,
    val percentage: Long = 0L,
    val reason: String = "manual",
    val examDateIso: String? = null,
    val examSession: String? = null,
    val paperCode: String? = null,
    val testType: String? = null,
    val marksObtained: Long? = null,
    val maxMarks: Long? = null,
    val timeTakenSeconds: Long? = null,
    val resultStatus: String? = null,
    val reviewItems: List<AttemptQuestionReview> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IcmaiExamRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examLevel: String = "CMA Final",
    val examSession: String = "June",
    val examYear: Long = 2026L,
    val groupName: String = "Final Group 3",
    val paperCode: String = "",
    val subject: String = "",
    val marksObtained: Long = 0L,
    val maxMarks: Long = 100L,
    val resultStatus: String = "Passed",
    val examDateIso: String = "",
    val remarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamTargetRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examTitle: String = "",
    val examDateIso: String = "",
    val targetAttempt: String = "Group 3 & 4",
    val targetTotalMarks: Long = 400L,
    val group3TargetMarks: Long = 200L,
    val group4TargetMarks: Long = 200L,
    val focusAreas: String = "",
    val dailyStudyHours: Long = 4L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RevisionTaskRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreQuestionRecord(
    @DocumentId val id: String = "",
    val questionNo: String = "",
    val course: String = "CMA Final",
    val groupName: String = "Final Group 3",
    val subject: String = "",
    val chapter: String = "",
    val source: String = "MCQ Bank",
    val attempt: String? = null,
    val marks: Long = 0L,
    val question: String = "",
    val questionHtml: String? = null,
    val options: List<String> = emptyList(),
    val correctAnswer: Long = -1L,
    val explanation: String? = null,
    val modelAnswer: String? = null,
    val answerFileUrl: String? = null,
    val answerFilePath: String? = null,
    val answerFileName: String? = null,
    val answerFileType: String? = null,
    val questionType: String = "mcq",
    val surfaces: List<String> = listOf("mcq-bank", "full-exam"),
    val sourceCategory: String = "PYQ",
    val examSession: String? = null,
    val examYear: Long? = null,
    val paperCode: String? = null,
    val status: String = "published",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CmaGroup(
    val key: String,
    val label: String,
    val masterName: String
)

data class CataloguePaper(
    val groupKey: String,
    val levelLabel: String,
    val paperNumber: String,
    val subjectName: String
)

data class PracticeQuestion(
    val id: String,
    val questionNo: String,
    val course: String = "CMA Final",
    val groupName: String = "Final Group 3",
    val subject: String,
    val chapter: String,
    val attempt: String? = null,
    val marks: Int = 2,
    val questionText: String,
    val questionHtml: String? = null,
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = -1,
    val explanation: String? = null,
    val modelAnswer: String? = null,
    val source: String = "PYQ",
    val questionType: String = "mcq",
    val surfaces: List<String> = emptyList(),
    val sourceCategory: String = "PYQ",
    val examSession: String? = null,
    val examYear: Long? = null,
    val paperCode: String? = null,
    val status: String = "published",
    val suggestedAnswerSource: String? = null,
    val answerFileUrl: String? = null,
    val answerFileName: String? = null,
    val answerFileType: String? = null,
    val isBundled: Boolean = false
) {
    fun uniqueKey(): String = id.ifBlank {
        listOf(subject, chapter, attempt.orEmpty(), questionNo, questionText).joinToString("|")
    }
}

data class AnswerKeyRow(
    val questionNo: String,
    val optionLetter: String,
    val answerText: String
)

data class AnswerKeyDocument(
    val id: String,
    val attempt: String,
    val title: String,
    val subtitle: String,
    val sourceNote: String,
    val rows: List<AnswerKeyRow>
)

@Serializable
data class BundledPaperFile(
    val schemaVersion: Int = 1,
    val group: String = "",
    val subject: String = "",
    val paper: String = "",
    val attempt: String = "",
    val questions: List<BundledQuestionJson> = emptyList(),
    val note: String? = null
)

@Serializable
data class BundledQuestionJson(
    val id: String = "",
    val questionNo: String = "",
    val question: String = "",
    val questionHtml: String? = null,
    val options: List<String> = emptyList(),
    val correctAnswer: Int = -1,
    val chapter: String = "",
    val marks: Int = 0,
    val subject: String = "",
    val attempt: String? = null,
    val source: String = "PYQ",
    val questionType: String = "mcq",
    val surfaces: List<String> = emptyList(),
    val suggestedAnswerSource: String? = null
)

enum class TimerMode { NONE, WHOLE, PER_QUESTION }

data class McqSetupConfig(
    val groupKey: String,
    val masterGroup: String,
    val subject: String,
    val source: String, // "bank" or "pyq"
    val chapter: String, // "all" or chapter name
    val attempt: String?, // null or "all" or attempt name
    val questionCount: Int,
    val order: String, // "random" or "same"
    val timerMode: TimerMode,
    val wholeDurationMinutes: Int,
    val perQuestionSeconds: Int,
    val specialFilter: String? // null, "wrong", "bookmark"
)

data class McqResult(
    val setup: McqSetupConfig,
    val total: Int,
    val answered: Int,
    val correct: Int,
    val wrong: Int,
    val percentage: Int,
    val reason: String,
    val attemptNames: List<String>
)

data class SubjectiveSetupConfig(
    val mode: String, // "pyq" or "mtp"
    val groupKey: String,
    val masterGroup: String,
    val subject: String,
    val chapter: String,
    val attempt: String?,
    val durationMinutes: Int
)

data class FullExamSetupConfig(
    val groupKey: String,
    val masterGroup: String,
    val subject: String,
    val chapter: String,
    val attempt: String, // "suggested" or attempt name
    val durationMinutes: Int,
    val mcqCount: Int = 15,
    val sourceCategory: String = "PYQ"
)

data class QuestionDraftItem(
    val tempId: String,
    val questionNo: String,
    val course: String,
    val groupName: String,
    val subject: String,
    val chapter: String,
    val source: String,
    val attempt: String?,
    val marks: Int,
    val question: String,
    val questionHtml: String?,
    val options: List<String>,
    val correctAnswer: Int,
    val explanation: String?,
    val modelAnswer: String?,
    val questionType: String,
    val surfaces: List<String>,
    val sourceCategory: String = "PYQ",
    val examSession: String? = null,
    val examYear: Int? = null,
    val paperCode: String? = null
)

data class JsonValidationReport(
    val fileName: String,
    val errors: List<String>,
    val items: List<QuestionDraftItem>
) {
    val isValid: Boolean get() = errors.isEmpty() && items.isNotEmpty()
    val mcqCount: Int get() = items.count { it.questionType == "mcq" }
    val subjectiveCount: Int get() = items.count { it.questionType != "mcq" }
    val pyqCount: Int get() = items.count { it.surfaces.contains("mcq-pyq") || it.surfaces.contains("subjective-pyq") }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
