package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.StudentNote
import com.example.data.local.StudentPreferencesSnapshot
import com.example.data.local.StudentPreferencesStore
import com.example.data.local.StudyPlanTask
import com.example.data.master.ChapterMaster
import com.example.data.model.AnswerKeyDocument
import com.example.data.model.AttemptQuestionReview
import com.example.data.model.ExamTargetRecord
import com.example.data.model.FullExamSetupConfig
import com.example.data.model.IcmaiExamRecord
import com.example.data.model.McqResult
import com.example.data.model.McqSetupConfig
import com.example.data.model.NotificationPreferences
import com.example.data.model.PracticeAttempt
import com.example.data.model.PracticeQuestion
import com.example.data.model.QuestionBookmark
import com.example.data.model.RevisionTaskRecord
import com.example.data.model.SubjectiveSetupConfig
import com.example.data.model.TimerMode
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WrongQuestionRecord
import com.example.data.remote.CmaRepository
import com.example.notifications.StudyReminderNotifier
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class GroupProgressCardItem(
    val key: String,
    val label: String,
    val percentage: Int,
    val completedChapters: Int,
    val totalChapters: Int
)

data class SyllabusProgressSummary(
    val overallPercent: Int = 0,
    val completedChapters: Int = 0,
    val totalChapters: Int = 1,
    val hasTrackedProgress: Boolean = false,
    val groupCards: List<GroupProgressCardItem> = emptyList(),
    val perGroupPercentages: Map<String, Int> = emptyMap(),
    val subjectPercentages: Map<String, Int> = emptyMap()
)

data class ActiveExamSelectionSummary(
    val examLevel: String = "CMA Final",
    val examSession: String = "December",
    val examYear: Int = 2026,
    val selectedGroup: String = "Group 3",
    val selectedGroupKey: String = "final3",
    val selectedGroupKeys: List<String> = listOf("final3"),
    val examTitle: String = "CMA Final – Dec 2026",
    val examDateIso: String = "2026-12-25"
)

data class StudentDashboardStats(
    val selectedGroupsCount: Int = 1,
    val isFoundation: Boolean = false,
    val paperCount: Int = 4,
    val publishedQuestionCount: Int = 0,
    val syllabusPercent: Int? = null,
    val hasSyllabusTracking: Boolean = false
)

sealed interface PlannerSaveState {
    data object Idle : PlannerSaveState
    data object Saving : PlannerSaveState
    data class Success(val message: String) : PlannerSaveState
    data class Error(val message: String) : PlannerSaveState
}

class CmaViewModel(
    private val repository: CmaRepository,
    private val preferencesStore: StudentPreferencesStore,
    val currentUserId: String,
    val userEmail: String?,
    val userDisplayName: String?
) : ViewModel() {

    val answerKeys: List<AnswerKeyDocument> = repository.answerKeys

    val preferencesState: StateFlow<StudentPreferencesSnapshot> =
        preferencesStore.preferencesFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = StudentPreferencesSnapshot()
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing user profile", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load user profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val publishedQuestionsState: StateFlow<UiState<List<PracticeQuestion>>> =
        repository.observePublishedQuestions(currentUserId)
            .map<List<PracticeQuestion>, UiState<List<PracticeQuestion>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing published questions", rootError)
                emit(UiState.Success(repository.bundledQuestions))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(repository.bundledQuestions)
            )

    val bookmarksState: StateFlow<UiState<List<QuestionBookmark>>> =
        repository.observeBookmarks(currentUserId)
            .map<List<QuestionBookmark>, UiState<List<QuestionBookmark>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing bookmarks", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load bookmarks"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val wrongQuestionsState: StateFlow<UiState<List<WrongQuestionRecord>>> =
        repository.observeWrongQuestions(currentUserId)
            .map<List<WrongQuestionRecord>, UiState<List<WrongQuestionRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing wrong questions", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load wrong questions"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val attemptsState: StateFlow<UiState<List<PracticeAttempt>>> =
        repository.observeAttempts(currentUserId)
            .map<List<PracticeAttempt>, UiState<List<PracticeAttempt>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing attempts", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load attempts"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val icmaiRecordsState: StateFlow<UiState<List<IcmaiExamRecord>>> =
        repository.observeIcmaiExamRecords(currentUserId)
            .map<List<IcmaiExamRecord>, UiState<List<IcmaiExamRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing ICMAI exam records", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load ICMAI exam records"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val examTargetState: StateFlow<UiState<ExamTargetRecord?>> =
        repository.observeExamTarget(currentUserId)
            .map<ExamTargetRecord?, UiState<ExamTargetRecord?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing exam target", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load saved exam target"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val activeExamSelectionState: StateFlow<ActiveExamSelectionSummary> =
        combine(userProfileState, examTargetState, preferencesState) { profileUi, targetUi, prefs ->
            val profile = (profileUi as? UiState.Success)?.data
            val target = (targetUi as? UiState.Success)?.data
            val (course, resolvedGroupKeys) = ChapterMaster.resolveCourseAndGroups(
                examLevel = profile?.examLevel,
                selectedGroup = profile?.selectedGroup ?: target?.targetAttempt,
                selectedGroupKey = profile?.selectedGroupKey ?: prefs.selectedGroupKey,
                selectedGroupKeys = profile?.selectedGroupKeys ?: prefs.selectedGroupKeys,
                fallbackGroupKeys = prefs.selectedGroupKeys
            )
            val displayGroup = ChapterMaster.formatSelectedGroupsLabel(course, resolvedGroupKeys)
            val session = profile?.examSession?.takeIf { it.isNotBlank() } ?: "December"
            val year = (profile?.examYear?.toInt() ?: 2026).coerceIn(2024, 2035)
            val title = profile?.selectedExamTitle?.takeIf { it.isNotBlank() }
                ?: target?.examTitle?.takeIf { it.isNotBlank() }
                ?: ChapterMaster.formatSessionTitle(course, session, year)
            val dateIso = profile?.selectedExamDateIso?.takeIf { it.isNotBlank() }
                ?: target?.examDateIso?.takeIf { it.isNotBlank() }
                ?: ChapterMaster.computeExamDateIso(session, year, course)
            ActiveExamSelectionSummary(
                examLevel = course,
                examSession = session,
                examYear = year,
                selectedGroup = displayGroup,
                selectedGroupKey = resolvedGroupKeys.first(),
                selectedGroupKeys = resolvedGroupKeys,
                examTitle = title,
                examDateIso = dateIso
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ActiveExamSelectionSummary()
        )

    val needsOnboardingState: StateFlow<Boolean> =
        combine(userProfileState, examTargetState, preferencesState) { profileUi, targetUi, prefs ->
            val profileLoaded = profileUi is UiState.Success
            if (!profileLoaded) {
                false
            } else {
                val profile = (profileUi as UiState.Success).data
                val hasProfileSelection = profile?.onboardingCompleted == true ||
                    !profile?.examLevel.isNullOrBlank() ||
                    !profile?.selectedGroupKey.isNullOrBlank() ||
                    !profile?.selectedGroupKeys.isNullOrEmpty()
                val hasTarget = (targetUi as? UiState.Success)?.data != null
                !hasProfileSelection && !hasTarget && !prefs.onboardingCompletedLocally
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = false
        )

    val notificationPrefsState: StateFlow<NotificationPreferences> =
        userProfileState.map { ui ->
            (ui as? UiState.Success)?.data?.notificationPrefs ?: NotificationPreferences()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = NotificationPreferences()
        )

    val weakTopicsState: StateFlow<List<String>> =
        combine(attemptsState, wrongQuestionsState) { attemptsUi, wrongUi ->
            val attempts = (attemptsUi as? UiState.Success)?.data.orEmpty()
            val wrongs = (wrongUi as? UiState.Success)?.data.orEmpty()
            computeWeakTopics(attempts, wrongs)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val syllabusProgressState: StateFlow<SyllabusProgressSummary> =
        combine(attemptsState, activeExamSelectionState, preferencesState) { attemptsUi, activeExam, prefs ->
            val attempts = (attemptsUi as? UiState.Success)?.data.orEmpty()
            computeSyllabusProgress(
                attempts = attempts,
                selectedGroupKeys = activeExam.selectedGroupKeys,
                trackedChapterTokens = prefs.trackedChapters
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = computeSyllabusProgress(emptyList(), listOf("final3"), emptySet())
        )

    val dashboardStatsState: StateFlow<StudentDashboardStats> =
        combine(
            publishedQuestionsState,
            activeExamSelectionState,
            syllabusProgressState
        ) { questionsUi, activeExam, progress ->
            val allQuestions = (questionsUi as? UiState.Success)?.data.orEmpty()
            val filteredQuestions = ChapterMaster.publishedQuestionsForGroupKeys(
                questions = allQuestions,
                groupKeys = activeExam.selectedGroupKeys
            )
            val isFoundation = activeExam.examLevel == ChapterMaster.COURSE_FOUNDATION
            val groupCount = ChapterMaster.selectedGroupsCountForCourse(
                course = activeExam.examLevel,
                groupKeys = activeExam.selectedGroupKeys
            )
            val paperCount = ChapterMaster.uniquePaperCountForGroupKeys(activeExam.selectedGroupKeys)
            StudentDashboardStats(
                selectedGroupsCount = groupCount,
                isFoundation = isFoundation,
                paperCount = paperCount,
                publishedQuestionCount = filteredQuestions.size,
                syllabusPercent = if (progress.hasTrackedProgress) progress.overallPercent else null,
                hasSyllabusTracking = progress.hasTrackedProgress
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StudentDashboardStats()
        )

    val revisionTasksState: StateFlow<UiState<List<RevisionTaskRecord>>> =
        repository.observeRevisionTasks(currentUserId)
            .map<List<RevisionTaskRecord>, UiState<List<RevisionTaskRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing revision tasks", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load revision checklist"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _plannerSaveState = MutableStateFlow<PlannerSaveState>(PlannerSaveState.Idle)
    val plannerSaveState = _plannerSaveState.asStateFlow()

    private val _examSelectionSaveState = MutableStateFlow<PlannerSaveState>(PlannerSaveState.Idle)
    val examSelectionSaveState = _examSelectionSaveState.asStateFlow()

    private val _selectedMcqSubject = MutableStateFlow<Pair<String, String>?>(null)
    val selectedMcqSubject = _selectedMcqSubject.asStateFlow()

    private val _activeMcqSetup = MutableStateFlow<McqSetupConfig?>(null)
    val activeMcqSetup = _activeMcqSetup.asStateFlow()

    private val _lastMcqResult = MutableStateFlow<McqResult?>(null)
    val lastMcqResult = _lastMcqResult.asStateFlow()

    private val _activeSubjectiveSetup = MutableStateFlow<SubjectiveSetupConfig?>(null)
    val activeSubjectiveSetup = _activeSubjectiveSetup.asStateFlow()

    private val _activeFullExamSetup = MutableStateFlow<FullExamSetupConfig?>(null)
    val activeFullExamSetup = _activeFullExamSetup.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage = _actionMessage.asStateFlow()

    private var remindersCheckedThisSession = false

    fun syncProfile(user: FirebaseUser) {
        viewModelScope.launch {
            repository.syncUserProfile(user)
        }
    }

    fun selectActiveGroup(groupKey: String) {
        val level = ChapterMaster.courseForGroupKeys(listOf(groupKey))
        saveCourseAndGroupSelection(
            examLevel = level,
            groupKeys = listOf(groupKey)
        )
    }

    fun saveCourseAndGroupSelection(
        examLevel: String,
        groupKeys: List<String>,
        examSession: String? = null,
        examYear: Int? = null
    ) {
        viewModelScope.launch {
            val currentExam = activeExamSelectionState.value
            val cleanKeys = ChapterMaster.sanitizeGroupKeysForCourse(examLevel, groupKeys)
            val session = examSession ?: currentExam.examSession
            val year = examYear ?: currentExam.examYear
            val groupLabel = ChapterMaster.formatSelectedGroupsLabel(examLevel, cleanKeys)
            val title = ChapterMaster.formatSessionTitle(examLevel, session, year)
            val dateIso = ChapterMaster.computeExamDateIso(session, year, examLevel)
            preferencesStore.setSelectedGroupKeys(cleanKeys, markOnboarded = true)
            preferencesStore.saveExamTarget(title, dateIso)
            repository.saveExamAttemptSelection(
                userId = currentUserId,
                examLevel = examLevel,
                examSession = session,
                examYear = year,
                selectedGroup = groupLabel,
                selectedGroupKey = cleanKeys.first(),
                selectedExamTitle = title,
                selectedExamDateIso = dateIso,
                selectedGroupKeys = cleanKeys,
                onboardingCompleted = true
            ).onSuccess {
                _actionMessage.value = "Updated: $examLevel ($groupLabel)"
            }.onFailure { err ->
                _actionMessage.value = "Saved locally; cloud sync error: ${err.message}"
            }
        }
    }

    fun saveExamAttemptSelection(
        examLevel: String,
        examSession: String,
        examYear: Int,
        selectedGroup: String,
        selectedGroupKeys: List<String>? = null
    ) {
        viewModelScope.launch {
            _examSelectionSaveState.value = PlannerSaveState.Saving
            val resolvedKeys = ChapterMaster.sanitizeGroupKeysForCourse(
                examLevel,
                selectedGroupKeys ?: ChapterMaster.groupKeysForSelection(examLevel, selectedGroup)
            )
            val cleanLabel = ChapterMaster.formatSelectedGroupsLabel(examLevel, resolvedKeys)
            val title = ChapterMaster.formatSessionTitle(examLevel, examSession, examYear)
            val dateIso = ChapterMaster.computeExamDateIso(examSession, examYear, examLevel)
            preferencesStore.setSelectedGroupKeys(resolvedKeys, markOnboarded = true)
            preferencesStore.saveExamTarget(title, dateIso)
            repository.saveExamAttemptSelection(
                userId = currentUserId,
                examLevel = examLevel,
                examSession = examSession,
                examYear = examYear,
                selectedGroup = cleanLabel,
                selectedGroupKey = resolvedKeys.first(),
                selectedExamTitle = title,
                selectedExamDateIso = dateIso,
                selectedGroupKeys = resolvedKeys,
                onboardingCompleted = true
            ).onSuccess {
                _examSelectionSaveState.value = PlannerSaveState.Success("Course & exam saved: $title ($cleanLabel)")
                _actionMessage.value = "Course & exam selection saved."
            }.onFailure { err ->
                _examSelectionSaveState.value = PlannerSaveState.Error(
                    err.message ?: "Unable to save exam attempt."
                )
            }
        }
    }

    fun toggleTrackedChapter(subject: String, chapter: String) {
        viewModelScope.launch {
            preferencesStore.toggleTrackedChapter(StudentPreferencesStore.chapterToken(subject, chapter))
        }
    }

    fun clearExamSelectionSaveState() {
        _examSelectionSaveState.value = PlannerSaveState.Idle
    }

    fun saveNotificationPreferences(prefs: NotificationPreferences) {
        viewModelScope.launch {
            repository.saveNotificationPreferences(currentUserId, prefs)
                .onSuccess { _actionMessage.value = "Notification preferences saved." }
                .onFailure { _actionMessage.value = "Could not save notification settings: ${it.message}" }
        }
    }

    fun dispatchOptInRemindersIfNeeded(context: Context) {
        if (remindersCheckedThisSession) return
        val profileState = userProfileState.value
        if (profileState !is UiState.Success) return
        remindersCheckedThisSession = true

        val notifPrefs = profileState.data?.notificationPrefs ?: NotificationPreferences()
        val exam = activeExamSelectionState.value
        val daysToExam = runCatching {
            val target = LocalDate.parse(exam.examDateIso)
            ChronoUnit.DAYS.between(LocalDate.now(), target)
        }.getOrDefault(999L)
        val bookmarks = (bookmarksState.value as? UiState.Success)?.data.orEmpty()
        val wrongs = (wrongQuestionsState.value as? UiState.Success)?.data.orEmpty()
        val attempts = (attemptsState.value as? UiState.Success)?.data.orEmpty()
        val todayIso = LocalDate.now().toString()
        val practicedToday = attempts.any { it.examDateIso == todayIso }

        StudyReminderNotifier.dispatchOptInReminders(
            context = context,
            prefs = notifPrefs,
            lastNotifiedDates = preferencesState.value.lastNotifiedDates,
            examTitle = exam.examTitle,
            daysToExam = daysToExam,
            bookmarkCount = bookmarks.size,
            wrongCount = wrongs.size,
            weakTopics = weakTopicsState.value,
            practicedToday = practicedToday,
            onCategoryNotified = { category, dateIso ->
                viewModelScope.launch {
                    preferencesStore.markCategoryNotifiedToday(category, dateIso)
                }
            }
        )
    }

    fun savePracticeDefaults(order: String, mcqCount: Int) {
        viewModelScope.launch {
            preferencesStore.savePracticeDefaults(order, mcqCount)
            _actionMessage.value = "Practice defaults updated."
        }
    }

    fun deleteWrongQuestion(wrongId: String) {
        viewModelScope.launch {
            repository.deleteWrongQuestion(currentUserId, wrongId)
                .onSuccess { _actionMessage.value = "Removed from wrong questions list." }
                .onFailure { _actionMessage.value = "Could not remove question: ${it.message}" }
        }
    }

    fun saveIcmaiExamRecord(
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
        remarks: String,
        onComplete: (Result<Unit>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.saveIcmaiExamRecord(
                userId = currentUserId,
                recordId = recordId,
                examLevel = examLevel,
                examSession = examSession,
                examYear = examYear,
                groupName = groupName,
                paperCode = paperCode,
                subject = subject,
                marksObtained = marksObtained,
                maxMarks = maxMarks,
                resultStatus = resultStatus,
                examDateIso = examDateIso,
                remarks = remarks
            )
            res.onSuccess {
                _actionMessage.value = if (recordId == null) "ICMAI exam record added." else "ICMAI exam record updated."
            }.onFailure {
                _actionMessage.value = "Could not save ICMAI record: ${it.message}"
            }
            onComplete(res)
        }
    }

    fun deleteIcmaiExamRecord(recordId: String) {
        viewModelScope.launch {
            repository.deleteIcmaiExamRecord(currentUserId, recordId)
                .onSuccess { _actionMessage.value = "ICMAI exam record deleted." }
                .onFailure { _actionMessage.value = "Could not delete ICMAI record: ${it.message}" }
        }
    }

    fun clearPlannerSaveState() {
        _plannerSaveState.value = PlannerSaveState.Idle
    }

    fun saveExamTargetToFirestore(
        examTitle: String,
        examDateIso: String,
        targetAttempt: String,
        targetTotalMarks: Int,
        group3TargetMarks: Int,
        group4TargetMarks: Int,
        focusAreas: String,
        dailyStudyHours: Int
    ) {
        viewModelScope.launch {
            _plannerSaveState.value = PlannerSaveState.Saving
            repository.saveExamTarget(
                userId = currentUserId,
                examTitle = examTitle,
                examDateIso = examDateIso,
                targetAttempt = targetAttempt,
                targetTotalMarks = targetTotalMarks,
                group3TargetMarks = group3TargetMarks,
                group4TargetMarks = group4TargetMarks,
                focusAreas = focusAreas,
                dailyStudyHours = dailyStudyHours
            ).onSuccess {
                preferencesStore.saveExamTarget(examTitle, examDateIso)
                val inferredLevel = when {
                    examTitle.contains("Foundation", ignoreCase = true) -> "CMA Foundation"
                    examTitle.contains("Inter", ignoreCase = true) -> "CMA Intermediate"
                    else -> "CMA Final"
                }
                val inferredSession = if (examTitle.contains("Jun", ignoreCase = true)) "June" else "December"
                val inferredYear = Regex("20\\d{2}").find(examTitle)?.value?.toIntOrNull() ?: 2026
                val inferredGroupKeys = ChapterMaster.groupKeysForSelection(inferredLevel, targetAttempt)
                preferencesStore.setSelectedGroupKeys(inferredGroupKeys, markOnboarded = true)
                repository.saveExamAttemptSelection(
                    userId = currentUserId,
                    examLevel = inferredLevel,
                    examSession = inferredSession,
                    examYear = inferredYear,
                    selectedGroup = ChapterMaster.formatSelectedGroupsLabel(inferredLevel, inferredGroupKeys),
                    selectedGroupKey = inferredGroupKeys.first(),
                    selectedExamTitle = examTitle,
                    selectedExamDateIso = examDateIso,
                    selectedGroupKeys = inferredGroupKeys,
                    onboardingCompleted = true
                )
                _plannerSaveState.value = PlannerSaveState.Success("Exam target saved to your CMA profile.")
                _actionMessage.value = "Exam target saved."
            }.onFailure { err ->
                _plannerSaveState.value = PlannerSaveState.Error(
                    err.message ?: "Unable to save exam target. Please check your connection."
                )
            }
        }
    }

    fun createRevisionTask(title: String, subject: String) {
        val clean = title.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            repository.createRevisionTask(currentUserId, clean, subject)
                .onSuccess { _actionMessage.value = "Revision task added." }
                .onFailure { _actionMessage.value = "Could not add task: ${it.message}" }
        }
    }

    fun updateRevisionTask(taskId: String, title: String, subject: String, completed: Boolean) {
        val clean = title.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            repository.updateRevisionTask(currentUserId, taskId, clean, subject, completed)
                .onSuccess { _actionMessage.value = "Revision task updated." }
                .onFailure { _actionMessage.value = "Could not update task: ${it.message}" }
        }
    }

    fun toggleRevisionTask(task: RevisionTaskRecord) {
        viewModelScope.launch {
            repository.toggleRevisionTask(currentUserId, task.id, !task.completed)
                .onFailure { _actionMessage.value = "Could not update task status: ${it.message}" }
        }
    }

    fun deleteRevisionTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteRevisionTask(currentUserId, taskId)
                .onSuccess { _actionMessage.value = "Task removed." }
                .onFailure { _actionMessage.value = "Could not remove task: ${it.message}" }
        }
    }

    fun addOrUpdateNote(id: String?, title: String, subject: String, body: String) {
        val trimmedTitle = title.trim()
        val trimmedBody = body.trim()
        if (trimmedTitle.isBlank() && trimmedBody.isBlank()) return
        viewModelScope.launch {
            val current = preferencesState.value.notes.toMutableList()
            val now = System.currentTimeMillis()
            if (id != null) {
                val idx = current.indexOfFirst { it.id == id }
                if (idx >= 0) {
                    current[idx] = current[idx].copy(
                        title = trimmedTitle.ifBlank { "Study Note" },
                        subject = subject,
                        body = trimmedBody,
                        updatedAtMillis = now
                    )
                }
            } else {
                current.add(
                    0,
                    StudentNote(
                        id = "note_$now",
                        title = trimmedTitle.ifBlank { "Study Note" },
                        subject = subject,
                        body = trimmedBody,
                        updatedAtMillis = now
                    )
                )
            }
            preferencesStore.saveNotes(current)
            _actionMessage.value = "Note saved."
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            val remaining = preferencesState.value.notes.filterNot { it.id == noteId }
            preferencesStore.saveNotes(remaining)
            _actionMessage.value = "Note deleted."
        }
    }

    fun addPlannerTask(title: String, subject: String) {
        val clean = title.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            val updated = listOf(
                StudyPlanTask(
                    id = "task_${System.currentTimeMillis()}",
                    title = clean,
                    subject = subject,
                    isCompleted = false
                )
            ) + preferencesState.value.plannerTasks
            preferencesStore.savePlannerTasks(updated)
        }
    }

    fun togglePlannerTask(taskId: String) {
        viewModelScope.launch {
            val updated = preferencesState.value.plannerTasks.map { task ->
                if (task.id == taskId) task.copy(isCompleted = !task.isCompleted) else task
            }
            preferencesStore.savePlannerTasks(updated)
        }
    }

    fun deletePlannerTask(taskId: String) {
        viewModelScope.launch {
            val updated = preferencesState.value.plannerTasks.filterNot { it.id == taskId }
            preferencesStore.savePlannerTasks(updated)
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            preferencesStore.markNotificationsRead()
        }
    }

    fun selectMcqSubject(groupKey: String, subject: String) {
        _selectedMcqSubject.value = groupKey to subject
    }

    fun startMcqRound(config: McqSetupConfig) {
        _lastMcqResult.value = null
        _activeMcqSetup.value = config
    }

    fun startSubjectivePractice(config: SubjectiveSetupConfig) {
        _activeSubjectiveSetup.value = config
    }

    fun startFullExam(config: FullExamSetupConfig) {
        _activeFullExamSetup.value = config
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun toggleBookmark(question: PracticeQuestion, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(currentUserId, question, currentlyBookmarked)
                .onFailure { _actionMessage.value = "Could not update bookmark: ${it.message}" }
        }
    }

    fun removeBookmarkByRecord(bookmark: QuestionBookmark) {
        val synthetic = PracticeQuestion(
            id = bookmark.questionKey,
            questionNo = bookmark.questionNo,
            subject = bookmark.subject,
            chapter = bookmark.chapter,
            questionText = bookmark.questionKey
        )
        viewModelScope.launch {
            repository.toggleBookmark(currentUserId, synthetic, currentlyBookmarked = true)
                .onFailure { _actionMessage.value = "Could not remove bookmark: ${it.message}" }
        }
    }

    fun submitMcqRound(
        setup: McqSetupConfig,
        questions: List<PracticeQuestion>,
        answers: Map<Int, Int>,
        reason: String,
        timeTakenSeconds: Int = 0
    ) {
        val correctQuestions = mutableListOf<PracticeQuestion>()
        val wrongList = mutableListOf<PracticeQuestion>()
        val reviews = mutableListOf<AttemptQuestionReview>()

        questions.forEachIndexed { idx, q ->
            val selected = answers[idx]
            val isCorrect = selected != null && selected == q.correctAnswerIndex
            if (isCorrect) {
                correctQuestions += q
            } else if (selected != null) {
                wrongList += q
            }
            reviews += AttemptQuestionReview(
                questionNo = q.questionNo.ifBlank { "${idx + 1}" },
                questionText = q.questionText,
                selectedOptionIndex = (selected ?: -1).toLong(),
                selectedOptionText = selected?.let { q.options.getOrNull(it) }.orEmpty(),
                correctOptionIndex = q.correctAnswerIndex.toLong(),
                correctOptionText = q.options.getOrNull(q.correctAnswerIndex).orEmpty(),
                correct = isCorrect,
                marks = q.marks.coerceAtLeast(1).toLong(),
                explanation = q.explanation.orEmpty()
            )
        }

        val total = questions.size
        val answered = answers.size
        val correct = correctQuestions.size
        val wrongCount = total - correct
        val percentage = if (total > 0) ((correct * 100.0) / total).toInt() else 0
        val marksObtained = correctQuestions.sumOf { it.marks.coerceAtLeast(1) }
        val maxMarks = questions.sumOf { it.marks.coerceAtLeast(1) }
        val attempts = if (!setup.attempt.isNullOrBlank() && setup.attempt != "all") {
            listOf(setup.attempt)
        } else {
            questions.mapNotNull { it.attempt }.distinct()
        }

        _lastMcqResult.value = McqResult(
            setup = setup,
            total = total,
            answered = answered,
            correct = correct,
            wrong = wrongCount,
            percentage = percentage,
            reason = reason,
            attemptNames = attempts
        )

        val examSessionLabel = setup.attempt?.takeIf { it != "all" }
            ?: activeExamSelectionState.value.examTitle
        val paperCode = ChapterMaster.paperCodeForSubject(setup.subject).ifBlank { null }
        val testType = if (setup.source == "pyq") "PYQ" else "MCQ"
        val resultStatus = if (percentage >= 40) "Passed ($percentage%)" else "Needs Revision ($percentage%)"

        viewModelScope.launch {
            repository.recordWrongQuestions(currentUserId, wrongList)
            repository.saveAttempt(
                userId = currentUserId,
                mode = "mcq",
                subject = setup.subject,
                chapter = if (setup.chapter == "all") "All Chapters" else setup.chapter,
                source = setup.source,
                attemptName = setup.attempt?.takeIf { it != "all" },
                totalQuestions = total,
                answeredCount = answered,
                correctCount = correct,
                percentage = percentage,
                reason = reason,
                examDateIso = LocalDate.now().toString(),
                examSession = examSessionLabel,
                paperCode = paperCode,
                testType = testType,
                marksObtained = marksObtained,
                maxMarks = maxMarks,
                timeTakenSeconds = timeTakenSeconds.coerceAtLeast(0),
                resultStatus = resultStatus,
                reviewItems = reviews
            )
        }
    }

    fun submitSubjectivePaper(
        setup: SubjectiveSetupConfig,
        questions: List<PracticeQuestion>,
        reason: String,
        timeTakenSeconds: Int = 0
    ) {
        val totalQuestions = questions.size
        val maxMarks = questions.sumOf { it.marks.coerceAtLeast(0) }
        val examSessionLabel = setup.attempt?.takeIf { it != "all" }
            ?: activeExamSelectionState.value.examTitle
        val paperCode = ChapterMaster.paperCodeForSubject(setup.subject).ifBlank { null }
        val testType = if (setup.mode == "mtp") "MTP" else "Subjective"
        val reviews = questions.take(40).mapIndexed { idx, q ->
            AttemptQuestionReview(
                questionNo = q.questionNo.ifBlank { "${idx + 1}" },
                questionText = q.questionText,
                selectedOptionIndex = -1L,
                selectedOptionText = "Solved on paper",
                correctOptionIndex = -1L,
                correctOptionText = q.modelAnswer?.take(250).orEmpty(),
                correct = true,
                marks = q.marks.coerceAtLeast(0).toLong(),
                explanation = q.modelAnswer?.take(500).orEmpty()
            )
        }

        viewModelScope.launch {
            repository.saveAttempt(
                userId = currentUserId,
                mode = "subjective",
                subject = setup.subject,
                chapter = if (setup.chapter == "all") "All Chapters" else setup.chapter,
                source = setup.mode,
                attemptName = setup.attempt?.takeIf { it != "all" },
                totalQuestions = totalQuestions,
                answeredCount = totalQuestions,
                correctCount = 0,
                percentage = 0,
                reason = reason,
                examDateIso = LocalDate.now().toString(),
                examSession = examSessionLabel,
                paperCode = paperCode,
                testType = testType,
                marksObtained = null,
                maxMarks = maxMarks.takeIf { it > 0 },
                timeTakenSeconds = timeTakenSeconds.coerceAtLeast(0),
                resultStatus = "Self-Evaluated ($totalQuestions Qs)",
                reviewItems = reviews
            )
        }
    }

    fun submitFullExam(
        setup: FullExamSetupConfig,
        mcqQuestions: List<PracticeQuestion>,
        subjectiveQuestions: List<PracticeQuestion>,
        totalQuestions: Int,
        answers: Map<Int, Int>,
        reason: String,
        timeTakenSeconds: Int = 0
    ) {
        val wrongList = mutableListOf<PracticeQuestion>()
        val reviews = mutableListOf<AttemptQuestionReview>()
        var correct = 0
        var marksObtained = 0
        mcqQuestions.forEachIndexed { idx, q ->
            val selected = answers[idx]
            val isCorrect = selected != null && selected == q.correctAnswerIndex
            if (isCorrect) {
                correct++
                marksObtained += q.marks.coerceAtLeast(1)
            } else if (selected != null) {
                wrongList += q
            }
            reviews += AttemptQuestionReview(
                questionNo = q.questionNo.ifBlank { "${idx + 1}" },
                questionText = q.questionText,
                selectedOptionIndex = (selected ?: -1).toLong(),
                selectedOptionText = selected?.let { q.options.getOrNull(it) }.orEmpty(),
                correctOptionIndex = q.correctAnswerIndex.toLong(),
                correctOptionText = q.options.getOrNull(q.correctAnswerIndex).orEmpty(),
                correct = isCorrect,
                marks = q.marks.coerceAtLeast(1).toLong(),
                explanation = q.explanation.orEmpty()
            )
        }
        val mcqMaxMarks = mcqQuestions.sumOf { it.marks.coerceAtLeast(1) }
        val subjMaxMarks = subjectiveQuestions.sumOf { it.marks.coerceAtLeast(0) }
        val totalMaxMarks = mcqMaxMarks + subjMaxMarks
        val pct = if (mcqQuestions.isNotEmpty()) ((correct * 100.0) / mcqQuestions.size).toInt() else 0
        val examSessionLabel = setup.attempt.takeIf { it != "suggested" }
            ?: activeExamSelectionState.value.examTitle
        val paperCode = ChapterMaster.paperCodeForSubject(setup.subject).ifBlank { null }
        val testType = if (setup.attempt == "suggested") "Mock" else "PYQ"
        val resultStatus = "MCQ $correct/${mcqQuestions.size} ($pct%)"

        viewModelScope.launch {
            repository.recordWrongQuestions(currentUserId, wrongList)
            repository.saveAttempt(
                userId = currentUserId,
                mode = "full_exam",
                subject = setup.subject,
                chapter = if (setup.chapter == "all") "All Chapters" else setup.chapter,
                source = if (setup.attempt == "suggested") "suggested" else "attempt",
                attemptName = setup.attempt.takeIf { it != "suggested" },
                totalQuestions = totalQuestions,
                answeredCount = answers.size,
                correctCount = correct,
                percentage = pct,
                reason = reason,
                examDateIso = LocalDate.now().toString(),
                examSession = examSessionLabel,
                paperCode = paperCode,
                testType = testType,
                marksObtained = marksObtained,
                maxMarks = totalMaxMarks.takeIf { it > 0 },
                timeTakenSeconds = timeTakenSeconds.coerceAtLeast(0),
                resultStatus = resultStatus,
                reviewItems = reviews
            )
        }
    }

    fun filterMcqQuestions(
        allQuestions: List<PracticeQuestion>,
        setup: McqSetupConfig,
        bookmarks: List<QuestionBookmark>,
        wrongList: List<WrongQuestionRecord>
    ): List<PracticeQuestion> {
        val targetSurface = if (setup.source == "pyq") "mcq-pyq" else "mcq-bank"
        var list = allQuestions.filter { q ->
            q.questionType == "mcq" &&
                q.subject == setup.subject &&
                q.surfaces.contains(targetSurface) &&
                (setup.chapter == "all" || q.chapter == setup.chapter) &&
                (setup.source != "pyq" || setup.attempt.isNullOrBlank() || setup.attempt == "all" || q.attempt == setup.attempt)
        }
        if (setup.specialFilter == "bookmark") {
            val keys = bookmarks.map { it.questionKey }.toSet()
            list = list.filter { it.uniqueKey() in keys }
        } else if (setup.specialFilter == "wrong") {
            val keys = wrongList.map { it.questionKey }.toSet()
            list = list.filter { it.uniqueKey() in keys }
        }
        if (setup.order == "random") {
            list = list.shuffled()
        }
        return list.take(setup.questionCount)
    }

    fun filterSubjectiveQuestions(
        allQuestions: List<PracticeQuestion>,
        setup: SubjectiveSetupConfig
    ): List<PracticeQuestion> {
        val targetSurface = if (setup.mode == "mtp") "subjective-mtp" else "subjective-pyq"
        return allQuestions.filter { q ->
            q.questionType != "mcq" &&
                q.subject == setup.subject &&
                q.surfaces.contains(targetSurface) &&
                (setup.chapter == "all" || q.chapter == setup.chapter) &&
                (setup.mode != "pyq" || setup.attempt.isNullOrBlank() || setup.attempt == "all" || q.attempt == setup.attempt)
        }
    }

    fun filterFullExamQuestions(
        allQuestions: List<PracticeQuestion>,
        setup: FullExamSetupConfig
    ): Pair<List<PracticeQuestion>, List<PracticeQuestion>> {
        val rows = allQuestions.filter { q ->
            q.subject == setup.subject &&
                q.groupName == setup.masterGroup &&
                (setup.chapter == "all" || q.chapter == setup.chapter) &&
                q.surfaces.contains("full-exam") &&
                q.sourceCategory.equals(setup.sourceCategory, ignoreCase = true) &&
                (setup.sourceCategory != "PYQ" || setup.attempt == "suggested" || q.attempt == setup.attempt)
        }
        val mcqs = rows.filter { it.questionType == "mcq" }.take(setup.mcqCount)
        val subs = rows.filter { it.questionType != "mcq" }
        return mcqs to subs
    }

    private fun computeWeakTopics(
        attempts: List<PracticeAttempt>,
        wrongList: List<WrongQuestionRecord>
    ): List<String> {
        val weak = linkedSetOf<String>()
        val groupedWrong = wrongList.groupBy {
            if (it.chapter.isNotBlank() && it.chapter != "All Chapters") "${it.subject} — ${it.chapter}" else it.subject
        }
        groupedWrong.entries
            .sortedByDescending { it.value.size }
            .forEach { (topic, list) ->
                if (list.size >= 2) weak += topic
            }

        val scoredAttempts = attempts.filter { it.mode == "mcq" || it.mode == "full_exam" }
        scoredAttempts.groupBy {
            if (it.chapter.isNotBlank() && it.chapter != "All Chapters") "${it.subject} — ${it.chapter}" else it.subject
        }.forEach { (topic, list) ->
            val avg = list.map { it.percentage.toInt() }.average()
            if (avg < 60.0) weak += topic
        }
        return weak.take(6).toList()
    }

    private fun computeSyllabusProgress(
        attempts: List<PracticeAttempt>,
        selectedGroupKeys: List<String>,
        trackedChapterTokens: Set<String>
    ): SyllabusProgressSummary {
        val subjectCoverage = mutableMapOf<String, Pair<Int, Int>>() // subject -> (completed, total)

        ChapterMaster.syllabusByGroup.values.forEach { subjects ->
            subjects.forEach { (subjectName, chapters) ->
                val officialName = ChapterMaster.officialSubjectName(subjectName)
                val totalChapters = chapters.size.coerceAtLeast(1)
                val subjectAttempts = attempts.filter {
                    it.subject.equals(subjectName, ignoreCase = true) ||
                        it.subject.equals(officialName, ignoreCase = true)
                }
                val attemptChapters = subjectAttempts
                    .mapNotNull { it.chapter.takeIf { ch -> ch.isNotBlank() && ch != "All Chapters" } }
                    .map { ChapterMaster.normalizeChapterName(it) }
                    .toSet()

                val manuallyTrackedCount = chapters.count { ch ->
                    val normCh = ChapterMaster.normalizeChapterName(ch)
                    val token = StudentPreferencesStore.chapterToken(subjectName, ch)
                    token in trackedChapterTokens || normCh in attemptChapters
                }

                val fullSubjectAttempts = subjectAttempts.filter { it.chapter == "All Chapters" || it.chapter.isBlank() }
                val inferredFromAllChapters = if (fullSubjectAttempts.isEmpty()) 0 else {
                    val answeredUnits = fullSubjectAttempts.sumOf { it.answeredCount.toInt().coerceAtLeast(1) }
                    (answeredUnits / 3.0).roundToInt().coerceAtLeast(1)
                }
                val covered = (manuallyTrackedCount + inferredFromAllChapters).coerceIn(0, totalChapters)
                subjectCoverage[subjectName] = covered to totalChapters
                if (!officialName.equals(subjectName, ignoreCase = true)) {
                    subjectCoverage[officialName] = covered to totalChapters
                }
            }
        }

        val perGroupPercentages = mutableMapOf<String, Int>()
        val perGroupTotals = mutableMapOf<String, Pair<Int, Int>>()

        ChapterMaster.groups.forEach { group ->
            val subjects = ChapterMaster.syllabusByGroup[group.masterName].orEmpty()
            var coveredSum = 0
            var totalSum = 0
            subjects.keys.forEach { subjectName ->
                val (cov, tot) = subjectCoverage[subjectName] ?: (0 to 1)
                coveredSum += cov
                totalSum += tot
            }
            val safeTotal = totalSum.coerceAtLeast(1)
            perGroupTotals[group.key] = coveredSum to safeTotal
            perGroupPercentages[group.key] = ((coveredSum * 100.0) / safeTotal).roundToInt().coerceIn(0, 100)
        }

        val activeKeys = selectedGroupKeys.distinct().ifEmpty { listOf("final3") }
        val activeCovered = activeKeys.sumOf { perGroupTotals[it]?.first ?: 0 }
        val activeTotal = activeKeys.sumOf { perGroupTotals[it]?.second ?: 0 }.coerceAtLeast(1)
        val hasTrackedProgress = activeCovered > 0
        val overallPct = if (hasTrackedProgress) {
            ((activeCovered * 100.0) / activeTotal).roundToInt().coerceIn(1, 100)
        } else {
            0
        }

        val cards = activeKeys.map { key ->
            val shortLabel = when (key) {
                "foundation" -> "Foundation"
                "inter1" -> "Group 1"
                "inter2" -> "Group 2"
                "final3" -> "Group 3"
                "final4" -> "Group 4"
                else -> ChapterMaster.masterNameForGroupKey(key)
            }
            GroupProgressCardItem(
                key = key,
                label = shortLabel,
                percentage = perGroupPercentages[key] ?: 0,
                completedChapters = perGroupTotals[key]?.first ?: 0,
                totalChapters = perGroupTotals[key]?.second ?: 1
            )
        }

        val subjectPcts = subjectCoverage.mapValues { (_, pair) ->
            ((pair.first * 100.0) / pair.second.coerceAtLeast(1)).roundToInt().coerceIn(0, 100)
        }

        return SyllabusProgressSummary(
            overallPercent = overallPct,
            completedChapters = activeCovered,
            totalChapters = activeTotal,
            hasTrackedProgress = hasTrackedProgress,
            groupCards = cards,
            perGroupPercentages = perGroupPercentages,
            subjectPercentages = subjectPcts
        )
    }

    companion object {
        private const val TAG = "CmaViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
